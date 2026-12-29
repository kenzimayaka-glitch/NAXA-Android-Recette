package cm.naxa.naxa360

import android.graphics.Bitmap
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.lifecycle.Lifecycle
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.*
import androidx.compose.ui.unit.*
import androidx.compose.ui.semantics.SemanticsProperties
import java.time.*
import java.util.UUID
import org.json.JSONObject
import org.json.JSONArray

class ScopeProofTest {
    @get:Rule val ui=createAndroidComposeRule<ComponentActivity>()
    private fun node(tag:String)=ui.onNodeWithTag(tag,useUnmergedTree=true)
    private fun record(label:String) {
        ui.waitForIdle()
        val host=ui.activity
        check(host.javaClass==ComponentActivity::class.java)
        check(host.window.attributes.flags and WindowManager.LayoutParams.FLAG_SECURE==0)
        val image=ui.onRoot().captureToImage().asAndroidBitmap()
        val sample=Bitmap.createScaledBitmap(image,540,540*image.height/image.width,true)
        java.io.File(host.cacheDir,"n360-"+android.os.Build.VERSION.SDK_INT+"-"+label+".png")
            .outputStream().use { check(sample.compress(Bitmap.CompressFormat.PNG,100,it)) }
    }

    private val host get()=ui.activity
    private val enlarged=mutableStateOf(false)
    private val epoch=mutableIntStateOf(0)
    private fun show(lang:String,theme:String,content:@Composable ()->Unit) {
        val a=host
        ui.runOnUiThread {Appearance(lang,theme).save(a)}
        ui.setContent {AppAppearance(a) {
            check((LocalLayoutDirection.current==LayoutDirection.Rtl)==(lang=="ar"))
            check(LocalConfiguration.current.locales[0].language==lang)
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density,if(enlarged.value)2f else 1f)){
                key(epoch.intValue){content()}
            }
        }}
    }
    private fun glow(tag:String)=node(tag).performScrollTo().assertIsDisplayed()
    private fun await(tag:String){
        ui.waitUntil(10000){ui.onAllNodesWithTag(tag,useUnmergedTree=true).fetchSemanticsNodes().isNotEmpty()}
    }
    private fun id()=UUID.randomUUID().toString()
    private val endpoint="http://127.0.0.1:17863"
    private val ctx get()=InstrumentationRegistry.getInstrumentation().targetContext
    private val onScreen=mutableStateOf<WorkspaceLink?>(null)
    private fun mount(link:WorkspaceLink){
        ui.runOnIdle {onScreen.value=link}
        ui.waitForIdle()
    }
    private fun click(tag:String){await(tag);glow(tag).assertIsEnabled().performClick()}
    private inner class Fixture(mode:String){
        private val now=System.currentTimeMillis()
        private val setup=ReadSession(endpoint,"lab-only",now+30000)
            .post("/lab/new",JSONObject().put("mode",mode)).second!!
        val data=setup.getJSONObject("profile")
        private val form=data.getJSONObject("field").getJSONObject("form")
        private val author=form.getString("author")
        private val owner=form.getString("authorMandate")
        private val actor=data.getString("actor")
        private val site=data.getString("site")
        private val org=data.getString("organization")
        private val grant=data.getString("id")
        private val scope=OrgScope(org,site)
        private val stamp=java.time.format.DateTimeFormatterBuilder().appendInstant(3).toFormatter().format(Instant.ofEpochMilli(now))
        private val body=JSONObject().put("actor",actor).put("organization",org).put("site",site)
            .put("subject","member").put("edition",ORG_EDITION).put("role","indicator-reader")
            .put("acceptedAt",stamp).put("expiresAt",now+540000L).put("asOf",stamp).put("indicators",JSONArray().put("score"))
        private val access=OrganizationAccess.from(body,actor,site,setup.getString("token"),now+540000L,now)
        val session=ReadSession(endpoint,access.token,access.expires,hosted=true,receipt=access)
        private val source=WorkspaceSource(access,session)
        val m=OrgMandate(scope,actor,OrgRole.SUPERVISOR,Instant.ofEpochMilli(access.expires),setOf(OrgRight.REVIEW))
        private val domain=org+"/"+site
        private val bytes=java.nio.ByteBuffer.wrap(java.security.MessageDigest.getInstance("SHA-256").digest(
            "workspace.form.v1|$domain|$author|$owner|1".toByteArray()))
        private val record=UUID(bytes.long,bytes.long)
        val store=FieldFormStore(ctx,domain,record,author,1){who,ref,action->
            source.current() && ref.record==record && ref.scope==domain &&
                when(action){
                    FieldAction.EDIT -> who==author
                    FieldAction.READ -> who==author || who==actor
                    else -> who==actor
                }
        }
        val page=store.save(author,0,listOf(FieldInput("unit34","2","5")),true)
        fun link(profile:JSONObject=data)=workspaceField(ctx,m,1,grant,source::current,profile,source.clock){
            source.deliver(profile,it)
        }.single()
        fun approve()=store.approve(actor,page.generation)
        fun delivery(post:(JSONObject)->Pair<Int,JSONObject?> = { source.deliver(data,it) })=
            FieldDelivery(ctx,m,grant,1,author,owner,1,source::current,post)
        fun remote(q:JSONObject)=source.deliver(data,q)
        fun count(events:String,n:Int) {
            val state=session.post("/lab/state",JSONObject()).second!!
            val list=state.getJSONArray("events")
            check((0 until list.length()).joinToString(","){list.getString(it)}==events && state.getInt("count")==n)
        }
    }
    private fun journey(lang:String,theme:String){
        val f=Fixture("lost")
        enlarged.value=true
        show(lang,theme){Box(Modifier.safeDrawingPadding().fillMaxSize()){onScreen.value?.let{link->key(link){link.render {}}}}}
        val local=JSONObject(f.data.toString()).put("modules",JSONObject())
        mount(f.link(local))
        await("field-approve")
        node("field-deliver").assertDoesNotExist()
        click("field-approve")
        await("field-export")
        node("field-deliver").assertDoesNotExist()
        val old=JSONObject(f.data.toString())
        old.getJSONObject("modules").getJSONObject("fieldDelivery").put("version",2)
        mount(f.link(old))
        await("field-export")
        node("field-deliver").assertDoesNotExist()
        mount(f.link())
        await("field-deliver")
        val before=ctx.noBackupFilesDir.list().orEmpty().toSet()
        click("field-deliver")
        await("field-delivery-PENDING")
        glow("field-deliver")
        record("$lang-$theme-pending")
        f.count("STATUS,SUBMIT",1)
        val name=ctx.noBackupFilesDir.list().orEmpty().single{it !in before && it.startsWith("field.queue.v1.") && it.endsWith(".bin")}
        val checkpoint=java.io.File(ctx.noBackupFilesDir,name).readBytes()
        check(!String(checkpoint).contains("unit34") && !String(checkpoint).contains("receipt"))
        mount(f.link())
        await("field-delivery-PENDING")
        click("field-deliver")
        await("field-delivery-CONFIRMED")
        glow("field-delivery-CONFIRMED")
        record("$lang-$theme-confirmed")
        node("field-deliver").assertDoesNotExist()
        mount(f.link())
        await("field-delivery-CONFIRMED")
        f.count("STATUS,SUBMIT,STATUS",1)
        f.session.revoke()
        check(!f.linkOrNull())
    }
    private fun Fixture.linkOrNull()=runCatching{link().visible(m)}.getOrDefault(false)
    @Test fun rejectAlteredReceipt(){
        for(mode in listOf("nonce","digest","ticket","reviewer","site","activity","receipt","scope")){
            val f=Fixture(mode)
            val gen=f.approve().generation
            check(f.delivery().inspect(f.store,gen,true)==FieldSendState.PENDING)
            check(f.delivery().inspect(f.store,gen)==FieldSendState.PENDING)
            check(f.delivery().inspect(f.store,gen,true)==FieldSendState.CONFIRMED)
            f.count("STATUS,SUBMIT,STATUS",1)
        }
    }
    @Test fun rejectConflictAndExpiry(){
        val f=Fixture("conflict")
        check(f.delivery().inspect(f.store,f.approve().generation,true)==FieldSendState.CONFLICT)
        f.count("STATUS",0)
        val e=Fixture("expired")
        check(e.delivery().inspect(e.store,e.approve().generation,true)==FieldSendState.DENIED)
        val late=Fixture("ok")
        val gen=late.approve().generation
        val port=late.delivery { req ->
            val r=late.remote(req)
            if(req.getString("action")=="SUBMIT")late.session.revoke()
            r
        }
        check(port.inspect(late.store,gen,true)==FieldSendState.DENIED)
    }
    @Test fun serverBoundary(){
        for(field in listOf("site","organization","mandate","author","owner","reviewer","record","epoch")){
            val f=Fixture("ok")
            val d=f.delivery{q-> f.remote(q.put(field,if(field=="epoch") 2 else id()))}
            check(d.inspect(f.store,f.approve().generation,true)==FieldSendState.DENIED)
            f.count("",0)
        }
    }
    @Test fun deliveryfrlight()=journey("fr","light")
    @Test fun deliveryfrdark()=journey("fr","dark")
    @Test fun deliveryenlight()=journey("en","light")
    @Test fun deliveryendark()=journey("en","dark")
    @Test fun deliveryarlight()=journey("ar","light")
    @Test fun deliveryardark()=journey("ar","dark")
}
