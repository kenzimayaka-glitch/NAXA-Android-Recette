package cm.naxa.finance

import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import cm.naxa.shared.backup.ArchiveTransfer
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.json.JSONArray
import org.junit.*
import java.io.*
import java.security.KeyStore
import java.security.MessageDigest
import java.util.UUID
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

// Instrumentation only. No URI, user-selected destination, external provider or active import.
class FinanceInstitutionArchiveTest {
    @get:Rule val ui=createEmptyComposeRule()
    private val ctx get()=InstrumentationRegistry.getInstrumentation().targetContext
    private fun id()=UUID.randomUUID().toString()
    private val home=JournalScope(id(),id())
    private val base="sync-archivelab-"+home.actor+"-"+home.site+"-local"
    private val trial="sync-trial-"+home.actor+"-"+home.site+"-local"
    private val file get()=ctx.noBackupFilesDir.resolve("lab-"+home.site)
    private val active get()=Vault(ctx,partition=base)
    private val original get()=FinancePrivateArchive(ctx,home,base)
    private val isolated get()=FinancePrivateArchive(ctx,home,trial)
    private val alias=base+"-archive-v1"
    private val limit=10*1024*1024
    private val line=listOf("SYNTHETIC-ONLY","411","701","100","100","2026-02-01","A","Archive","D1","1","2026-02-02T00:00:00Z")
    private lateinit var approved:ArchiveSummary
    private lateinit var source:ByteArray
    private lateinit var live:ByteArray
    private var role="owner"
    private var current=home
    private var valid=true
    private var selectedKey=alias
    private fun requireOwner(){
        archiveRequire(valid,"access")
        FinanceArchiveFormat.access(home,current,role)
        archiveRequire(role=="owner","access")
    }
    @Before fun prepare(){
        check(BuildConfig.DEBUG)
        requireOwner()
        active.saveChecked(emptyList(),listOf(line))
        approved=original.capture(null)
        source=ctx.filesDir.resolve(alias).readBytes()
        check(!String(source,Charsets.ISO_8859_1).contains(line.first()))
        check(approved.schema==3 && approved.entries==1)
        val changed=line.toMutableList().apply{set(0,"LATER");set(3,"105");set(4,"105")}
        active.saveChecked(listOf(line),listOf(changed))
        live=ctx.filesDir.resolve(base).readBytes()
    }
    @After fun clean(){
        try{
            check(source.contentEquals(ctx.filesDir.resolve(alias).readBytes()))
            check(live.contentEquals(ctx.filesDir.resolve(base).readBytes()))
            check(active.read().single()[3]=="105")
            check(original.summary()==approved)
            for(s in listOf(base,trial)) check(!ctx.filesDir.resolve(s+"-archive-check-v1").exists())
            check(!ctx.filesDir.resolve(trial+"-archive-v1").exists())
        }finally{
            isolated.erase()
            original.erase()
            active.erase()
            check(!file.exists() || file.delete())
        }
    }
    private fun decode(value:ByteArray):Journal{
        requireOwner()
        val ks=KeyStore.getInstance("AndroidKeyStore").apply{load(null)}
        val key=ks.getKey(selectedKey,null) as SecretKey
        check(key.encoded==null)
        val cipher=Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE,key,GCMParameterSpec(128,value,0,12))
        val clear=cipher.doFinal(value,12,value.size-12)
        return try{
            val rows=JSONArray(String(clear,Charsets.UTF_8))
            val data=List(rows.length()){i->val row=rows.getJSONArray(i);List(row.length()){row.getString(it)}}
            val verified=FinanceArchiveFormat.unpack(current,data)
            archiveRequire(verified.summary==approved,"stale")
            check(verified.sections.keys==FinanceArchiveFormat.names.toSet())
            check(verified.sections.getValue("journal")==listOf(line))
            data
        }finally{clear.fill(0)}
    }
    private val guard=ArchiveTransfer.Guard{decode(it);Unit}
    private fun deposit(cancel:Boolean=false):ByteArray{
        requireOwner()
        return ArchiveTransfer.exportNew(source,limit,guard,object:ArchiveTransfer.NewDocument{
            override fun openNew():OutputStream{
                if(cancel)throw InterruptedIOException()
                requireOwner()
                check(file.createNewFile())
                return file.outputStream()
            }
            override fun reopen():InputStream=file.inputStream()
        })
    }
    private fun restore(confirm:()->Boolean):ArchiveSummary?{
        requireOwner()
        val bytes=ArchiveTransfer.readForPreview({file.inputStream()},limit,guard)
        try{
            if(!confirm())return null
            val data=decode(bytes)
            val partition=Vault(ctx,partition=trial+"-archive-v1")
            try{
                partition.saveChecked(emptyList(),data){requireOwner()}
                requireOwner()
                return isolated.rehearse(approved.digest)
            }finally{isolated.erase()}
        }finally{bytes.fill(0)}
    }
    private fun refused(code:String,operation:()->Unit){
        val error=runCatching{operation()}.exceptionOrNull()
        check(error is ArchiveIssue && error.code==code)
    }
    @Test fun encryptedRoundTrip(){
        check(deposit().contentEquals(MessageDigest.getInstance("SHA-256").digest(source)))
        check(file.readBytes().contentEquals(source))
        check(restore{true}==approved)
        check(isolated.summary()==null)
    }
    @Test fun damagedKeyAndTenant(){
        deposit()
        fun rejectsCipher(bytes:ByteArray){
            val error=runCatching{ArchiveTransfer.readForPreview({bytes.inputStream()},limit,guard)}.exceptionOrNull()
            check(error is javax.crypto.BadPaddingException || error is javax.crypto.IllegalBlockSizeException)
        }
        rejectsCipher(source.clone().apply{this[lastIndex]=(last().toInt() xor 1).toByte()})
        rejectsCipher(source.copyOf(source.size-1))
        selectedKey=base // independent non-exportable key of synthetic journal
        rejectsCipher(file.readBytes())
        selectedKey=alias
        for(other in listOf(JournalScope(id(),home.site),JournalScope(home.actor,id()))){
            // Authenticate a real V3 envelope of a different identity with the SAME test key.
            val ks=KeyStore.getInstance("AndroidKeyStore").apply{load(null)}
            val cipher=Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE,ks.getKey(alias,null) as SecretKey)
            val sections=FinanceArchiveFormat.names.associateWith{if(it=="journal")listOf(line) else emptyList()}
            val data=FinanceArchiveFormat.pack(other,sections)
            val wrong=cipher.iv+cipher.doFinal(JSONArray(data).toString().toByteArray())
            refused("access"){ArchiveTransfer.readForPreview({wrong.inputStream()},limit,guard)}
        }
    }
    @Test fun roleChangeAndCancellation(){
        for(denied in listOf("member","company","personal")){
            role=denied
            refused("access"){deposit()}
        }
        role="owner"
        check(runCatching{deposit(true)}.exceptionOrNull() is InterruptedIOException)
        check(!file.exists())
        deposit()
        check(restore{false}==null)
        refused("access"){restore{role="member";true}}
        role="owner"
        refused("access"){restore{valid=false;true}}
        valid=true
        refused("access"){restore{current=JournalScope(home.actor,id());true}}
        check(file.readBytes().contentEquals(source))
    }
    @Test fun unconfiguredOrganisationDenied(){
        val server=MockWebServer()
        server.start(java.net.InetAddress.getByName("127.0.0.1"),54321)
        try{
            server.enqueue(MockResponse().setBody("true"))
            val account=AccountSpace(ctx,DraftSession.resume(listOf("http://127.0.0.1:54321","QA","QA",home.actor,home.site)))
            var entered=false
            refused("access"){account.authorizedArchive{entered=true;summary()}}
            check(!entered && server.requestCount==1)
            check(server.takeRequest().path=="/rest/v1/rpc/finance_access_check")
        }finally{server.shutdown()}
    }
    @Test fun previewCancelReduced(){
        var reads=0
        var operations=0
        ActivityScenario.launch(MainActivity::class.java).use{scenario->
            scenario.onActivity{activity->activity.setContent{
                MaterialTheme{ArchiveReview(home.site,false,{} ){mode,_->
                    requireOwner()
                    if(mode!=0)operations++ else reads++
                    original.summary()
                }}
            }}
            fun shown(tag:String):SemanticsNodeInteraction{
                ui.waitUntil(20000){ui.onAllNodesWithTag(tag).fetchSemanticsNodes().size==1}
                return ui.onNodeWithTag(tag)
            }
            for(action in listOf("archive.create","archive.verify")){
                shown(action).performScrollTo().assertIsEnabled().performClick()
                if(action=="archive.verify")shown("archive.expected").assertTextContains(approved.digest,substring=true)
                shown("archive.cancel").performClick()
                ui.waitForIdle()
                ui.onNodeWithTag("archive.confirm").assertDoesNotExist()
            }
            check(reads==1 && operations==0)
        }
    }
}
