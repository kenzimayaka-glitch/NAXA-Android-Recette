package cm.naxa.finance

import android.security.keystore.*
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.core.app.ActivityScenario
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import java.security.KeyStore
import javax.crypto.spec.SecretKeySpec
import org.junit.*

class FinanceDrive38Test {
 @get:Rule val ui=createEmptyComposeRule()
 private val ctx get()=InstrumentationRegistry.getInstrumentation().targetContext
 private val scope=JournalScope("ec02c020-62af-4f43-a18f-7929ce6fa501","ec02c020-62af-4f43-a18f-7929ce6fa502")
 private val folder="sync-lab-"+scope.actor+"-"+scope.site+"-local"
 private val alias=folder+"-archive-v1"
 private val book get()=Vault(ctx,partition=folder)
 private val vault get()=Vault(ctx,partition=alias)
 private val file get()=ctx.filesDir.resolve(alias)
 private val store get()=FinancePrivateArchive(ctx,scope,folder)
 private val rows=listOf(2,1).map{n->listOf("Pièce été","411","701","125","125","2026-02-01","A","Révision "+n,"D1",n.toString(),"2026-02-02T00:00:00Z")}
 private val links=listOf(listOf("D1","2","1","2026-02-02T00:00:00","Référence")+List(prompts.size){"Fictif"})
 private fun tag(name:String):SemanticsNodeInteraction{
  ui.waitUntil(30000){ui.onAllNodesWithTag(name).fetchSemanticsNodes().size==1}
  val node=ui.onNodeWithTag(name)
  return if(name=="archive.confirm") node.assertIsDisplayed() else node.performScrollTo()
 }
 private fun provision(){
  check(BuildConfig.DEBUG && !file.exists() && book.read().isEmpty() && book.related().read().isEmpty())
  val ks=KeyStore.getInstance("AndroidKeyStore").apply{load(null)}
  check(!ks.containsAlias(alias))
  val input=ctx.cacheDir.resolve("provision")
  val bytes=input.readBytes()
  check(input.delete() && bytes.size==32)
  try{
   ks.setEntry(alias,KeyStore.SecretKeyEntry(SecretKeySpec(bytes,"AES")),
    KeyProtection.Builder(KeyProperties.PURPOSE_DECRYPT or KeyProperties.PURPOSE_ENCRYPT)
     .setBlockModes("GCM").setEncryptionPaddings("NoPadding").build())
  }finally{bytes.fill(0)}
  check(ks.getKey(alias,null).encoded==null)
 }
 private fun review(mode:Int,expected:String?):ArchiveSummary?{
  FinanceArchiveFormat.access(scope,scope,"owner")
  return when(mode){
   0->store.summary()
   1->store.capture(expected)
   2->store.rehearse(requireNotNull(expected))
   else->error("mode")
  }
 }
 private fun read():VerifiedArchive{
  val snap=FinanceArchiveFormat.unpack(scope,vault.read())
  check(snap.summary.schema==3 && snap.sections.getValue("journal")==rows && snap.sections.getValue("links")==links)
  return snap
 }
 @Test fun exportDrive(){
  provision()
  book.saveChecked(emptyList(),rows)
  book.related().saveChecked(emptyList(),links)
  ActivityScenario.launch(MainActivity::class.java).use{sc->
   sc.onActivity{it.setContent{MaterialTheme{ArchiveReview(scope.site,false,{},::review)}}}
   tag("archive.create").performClick()
   tag("archive.confirm").performClick()
   tag("archive.digest").assertTextEquals(read().summary.digest)
   check(!String(file.readBytes(),Charsets.ISO_8859_1).contains("Fictif"))
   ctx.cacheDir.resolve("source").writeBytes(file.readBytes())
   ctx.cacheDir.resolve("stamp").writeText(read().summary.digest)
  }
 }
 @Test fun importDrive(){
  provision()
  val witness=Vault(ctx,partition="sync-lab-witness")
  witness.saveChecked(emptyList(),listOf(listOf("Préservé")))
  val remote=ctx.cacheDir.resolve("returned")
  file.parentFile!!.mkdirs()
  check(remote.renameTo(file))
  val stamp=ctx.cacheDir.resolve("stamp").readText()
  val data=vault.read()
  for(wrong in listOf(JournalScope(scope.site,scope.site),JournalScope(scope.actor,scope.actor))){
   check((runCatching{FinanceArchiveFormat.unpack(wrong,data)}.exceptionOrNull() as? ArchiveIssue)?.code=="access")
  }
  val before=read()
  check(before.summary.digest==stamp)
  val restored=java.util.concurrent.atomic.AtomicBoolean()
  ActivityScenario.launch(MainActivity::class.java).use{sc->
   sc.onActivity{it.setContent{MaterialTheme{ArchiveReview(scope.site,false,{}){mode,expected->
    check(mode!=1)
    val r=review(mode,expected)
    if(mode==2){
     check(r==before.summary)
     book.saveChecked(emptyList(),before.sections.getValue("journal"))
     book.related().saveChecked(emptyList(),before.sections.getValue("links"))
     restored.set(true)
    }
    r
   }}}}
   tag("archive.verify").performClick()
   tag("archive.expected").assertTextContains(stamp,substring=true)
   check(!restored.get() && book.read().isEmpty() && book.related().read().isEmpty())
   tag("archive.confirm").performClick()
   ui.waitUntil(30000){restored.get()}
   check(book.read()==rows && book.related().read()==links)
   check(store.capture(stamp).schema==3 && read().sections==before.sections)
   check(witness.read()==listOf(listOf("Préservé")))
   check(!ctx.filesDir.resolve(folder+"-archive-check-v1").exists())
  }
 }
}
