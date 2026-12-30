package cm.naxa.finance

import android.os.*
import android.view.WindowManager
import android.view.Window
import android.view.FrameMetrics
import android.provider.Settings
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.*
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.unit.*
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import java.util.UUID

import org.json.JSONObject
import org.json.JSONArray

class FinanceTerms39Test {
    private val ctx get()=InstrumentationRegistry.getInstrumentation().targetContext
    @OptIn(androidx.compose.ui.test.ExperimentalTestApi::class)
    @get:Rule val ui=createEmptyComposeRule(effectContext=object:androidx.compose.ui.MotionDurationScale{
        override val scaleFactor=Settings.Global.getFloat(ctx.contentResolver,Settings.Global.ANIMATOR_DURATION_SCALE,1f)
    })
    private fun t(tag:String)=ui.onNodeWithTag(tag)
    private fun shown(tag:String):SemanticsNodeInteraction{
        ui.waitUntil(20000){ui.onAllNodesWithTag(tag).fetchSemanticsNodes().size==1}
        return if(tag=="mandateSignIn" || tag=="businessConfirm")t(tag).assertIsDisplayed() else t(tag).performScrollTo().assertIsDisplayed()
    }
    private fun account()=AccountSpace(ctx,DraftSession.resume(listOf("http://127.0.0.1:54321","QA","QA",
        UUID.randomUUID().toString(),UUID.randomUUID().toString())))
    private val languages=listOf("fr","en","ar")
    private fun variants(run:(MainActivity,FinanceAppearance,Int,Boolean)->Unit){
        check(BuildConfig.DEBUG)
        ActivityScenario.launch(MainActivity::class.java).use{scenario->
            lateinit var host:MainActivity
            scenario.onActivity{
                host=it
                check(it.window.attributes.flags and WindowManager.LayoutParams.FLAG_SECURE!=0)
                check(it.resources.configuration.fontScale==2f)
            }
            for((i,locale) in languages.withIndex())for(dark in listOf(false,true)){
                val prefs=FinanceAppearance(ctx,UUID.randomUUID().toString())
                prefs.setLocale(locale)
                prefs.select(dark)
                run(host,prefs,i,dark)
            }
        }
    }
    private fun mount(a:MainActivity,p:FinanceAppearance,body:@Composable ()->Unit){
        ui.runOnUiThread{
            a.setContent{
                key(p){CompositionLocalProvider(LocalFinanceAppearance provides p,LocalLayoutDirection provides p.direction){
                    MaterialTheme(colorScheme=financeColors(p.dark())){
                        Surface(Modifier.safeDrawingPadding().fillMaxSize()){body()}
                    }
                }}
            }
        }
    }
    @Test fun terms(){
        val who=account()
        val server=okhttp3.mockwebserver.MockWebServer()
        val replies=java.util.concurrent.LinkedBlockingQueue<okhttp3.mockwebserver.MockResponse>()
        val reads=java.util.concurrent.atomic.AtomicInteger()
        server.dispatcher=object:okhttp3.mockwebserver.Dispatcher(){
            override fun dispatch(request:okhttp3.mockwebserver.RecordedRequest):okhttp3.mockwebserver.MockResponse{
                fun denied()=okhttp3.mockwebserver.MockResponse().setResponseCode(403)
                if(request.path!="/rest/v1/rpc/finance_scope")return denied()
                reads.incrementAndGet()
                val q=JSONObject(request.body.readUtf8())
                if(request.getHeader("Authorization")!="Bearer QA" || q.length()!=2 ||
                    q.optString("kind")!="plan" || q.optString("s")!=who.session.site)return denied()
                return replies.poll()?:denied()
            }
        }
        server.start(java.net.InetAddress.getByName("127.0.0.1"),54321)
        try{
            fun basic(kind:String)=JSONObject().put("site",who.session.site).put("actor",who.session.actor)
                .put("kind",kind).put("revision",12).put("state","ACTIVE").put("ttl_ms",59000)
            fun reply(name:String,price:Int,limit:Int,state:String){
                val firm=name=="CABINET"
                val data=basic("plan").put("plan",name).put("monthly_base_xaf",price)
                    .put("allowance",limit).put("unit",if(firm)"independent_files" else "users_per_file")
                    .put("starting_price",firm).put("state",state)
                replies.add(okhttp3.mockwebserver.MockResponse().setBody(data.toString()))
            }
            variants{host,p,i,dark->
                mount(host,p){App(who.local,who,true){}}
                t("drawerButton").performClick()
                shown("drawerRoute42").performClick()
                val j=(i+(if(dark)1 else 0))%3
                val code=listOf("ACCESS","PREMIUM","CABINET")[j]
                val limit=listOf(2,5,5)[j]
                val price=listOf(7500,15000,35000)[j]
                val state=listOf("EXPIRED","SUSPENDED","ACTIVE")[j]
                reply(code,price,limit,state)
                shown("scopePlan").performClick()
                shown("scopeState").assertTextContains(listOf(
                    listOf("Expiré","Suspendu","Actif"),listOf("Expired","Suspended","Active"),
                    listOf("منتهي","معلّق","نشط"))[i][j]+" · v12")
                shown("scopeName").assertTextEquals(when(j){0->listOf("Accès","Access","الوصول")[i];1->"Premium";else->"Cabinet"})
                val prefix=if(j==2)listOf("Dès ","From ","ابتداءً من ")[i] else ""
                shown("scopePrice").assertTextEquals(prefix+listOf("7 500","15 000","35 000")[j]+
                    listOf(" FCFA / mois"," FCFA / month"," فرنك إفريقي شهريًا")[i])
                shown("scopeLimit").assertTextEquals(if(j==2)listOf("5 dossiers indépendants sous mandat","5 separate files under mandate","خمسة ملفات منفصلة بتفويض")[i]
                    else listOf("Par dossier · $limit utilisateurs","Per file · $limit users","لكل ملف · $limit مستخدمين")[i])
                if(dark)reply(code,price,limit+1,state)
                else replies.add(okhttp3.mockwebserver.MockResponse().setResponseCode(403))
                shown("scopePlan").performClick()
                shown("scopeFailure").assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion,LiveRegionMode.Assertive))
                for(k in listOf("scopeState","scopeName","scopePrice","scopeLimit"))t(k).assertDoesNotExist()
                shown("price-"+code).assertTextContains(listOf("7 500","15 000","35 000")[j],substring=true)
                Espresso.pressBack()
                ui.waitUntil(20000){ui.onAllNodesWithTag("planGuide").fetchSemanticsNodes().isEmpty()}
            }
            check(reads.get()==12 && replies.isEmpty())
        }finally{server.shutdown()}
    }
}
