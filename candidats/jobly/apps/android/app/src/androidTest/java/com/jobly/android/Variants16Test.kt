package com.jobly.android
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.*
import androidx.compose.ui.unit.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import kotlinx.coroutines.*
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.semantics.SemanticsProperties

class Variants16Test {
    @get:Rule val ui=createComposeRule()
    private val context get()=androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().targetContext
    private lateinit var root:android.view.View
    private lateinit var hostContext:android.content.Context
    private fun capture(tag:String){
            check(BuildConfig.DEBUG);ui.waitForIdle();Thread.sleep(400)
            val api=android.os.Build.VERSION.SDK_INT
            val window=ui.runOnIdle{

                var c:android.content.Context=hostContext
                while(c is android.content.ContextWrapper && c !is android.app.Activity)c=c.baseContext
                val win=(c as android.app.Activity).window
                check(win.decorView===root && (win.attributes.flags and android.view.WindowManager.LayoutParams.FLAG_SECURE)==0)
                win
            }
            val pos=IntArray(2)

            val screenshot=android.graphics.Bitmap.createBitmap(root.width,root.height,android.graphics.Bitmap.Config.ARGB_8888)
            val latch=java.util.concurrent.CountDownLatch(1)
            var result=-1
            val stamp=java.time.Instant.now()
            ui.runOnIdle{
                check((window.attributes.flags and android.view.WindowManager.LayoutParams.FLAG_SECURE)==0)
                android.view.PixelCopy.request(window,screenshot,{code->result=code;latch.countDown()},android.os.Handler(android.os.Looper.getMainLooper()))
            }
            check(latch.await(10,java.util.concurrent.TimeUnit.SECONDS))
            check(result==android.view.PixelCopy.SUCCESS)
            val dest=java.io.File(context.filesDir,tag+".png")
            dest.outputStream().use{check(screenshot.compress(android.graphics.Bitmap.CompressFormat.PNG,100,it))}

            log("capture "+tag+" "+stamp)
            screenshot.recycle()
        }


    private fun log(s:String){android.util.Log.i("JiaQa","JU_V16 "+s)}
    private val dark=mutableStateOf(false)
    private val scale=mutableStateOf(1f)
    private val move=mutableStateOf(true)
    private val lang=mutableStateOf("fr")
    private val opened=mutableListOf<String>()
    @Composable private fun Scene(content:@Composable (DeskLanguage)->Unit){
        root=LocalView.current.rootView
        hostContext=LocalContext.current
        val density=LocalDensity.current.density
        val t=DeskLanguage(lang.value=="en",lang.value=="ar")
        val sink=remember{object:UriHandler{override fun openUri(uri:String){opened.add(uri)}}}
        CompositionLocalProvider(LocalLayoutDirection provides if(t.arabic)LayoutDirection.Rtl else LayoutDirection.Ltr,
            LocalDensity provides Density(density,scale.value), LocalUriHandler provides sink){
            AlphaDesignTheme(if(dark.value)"dark" else "light",motion=move.value){
                Surface(Modifier.fillMaxSize()){content(t)}
            }
        }
    }
    private fun back(){
        ui.runOnIdle{
            var c:android.content.Context=hostContext
            while(c is android.content.ContextWrapper && c !is androidx.activity.ComponentActivity)c=c.baseContext
            (c as androidx.activity.ComponentActivity).onBackPressedDispatcher.onBackPressed()
        }
        ui.waitForIdle()
    }
    @Test fun sourceCard(){
        val link="https://jobicy.com/jobs/test-role"
        val item=JSONObject().put("title","Contrôle de stock").put("companyName","Atelier test")
            .put("sourcePlatform","Jobicy").put("sourceUrl",link).put("countryCode","CM")
            .put("location","Cameroun").put("remoteMode","REMOTE").put("applicationReady",false)
            .put("sourcePublishedAt","2026-12-28T12:00:00Z").put("deadline","2027-01-01T00:00:00Z")
        val closed=mutableStateOf(false)
        ui.setContent{Scene{t->
            Column(Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(18.dp)){
                TalentOfferContent(item,item,t,"discovery",closed.value){!closed.value}
            }
        }}
        for(l in listOf("fr","en","ar")){
            ui.runOnIdle{lang.value=l;dark.value=l!="fr";scale.value=if(l=="ar")2f else 1f}
            val origin=if(l=="ar")"المصدر" else "Source"
            ui.onNodeWithText(origin+" · Jobicy").performScrollTo().assertIsDisplayed()
            ui.onNodeWithTag("offer-external-apply").assertDoesNotExist()
            ui.onNodeWithTag("desk-apply").assertDoesNotExist()
            val action=ui.onNodeWithTag("offer-source")
            action.performScrollTo().assertIsDisplayed()
            if(l=="fr")capture("source")
            if(l=="ar")capture("sourceRTL")
            action.performClick()
            ui.onNodeWithText(when(l){"ar"->"إلغاء";"en"->"Cancel";else->"Annuler"}).performClick()
            check(opened.isEmpty())
            log("attribution "+l+" cancel noNativeApply")
        }
        ui.onNodeWithTag("offer-source").performClick()
        ui.onNodeWithText("فتح").performClick()
        ui.runOnIdle{check(opened==listOf(link));closed.value=true}
        ui.onNodeWithTag("offer-source").assertIsNotEnabled()
        log("exact partner URL intercepted locally; expired disabled")
    }
    @Test fun depth(){
        val phase=mutableStateOf(0)
        val stack=mutableStateOf(listOf(Desk.HOME))
        val ink=android.graphics.Bitmap.createBitmap(180,240,android.graphics.Bitmap.Config.ARGB_8888)
        val canvas=android.graphics.Canvas(ink)
        val paint=android.graphics.Paint().apply{color=android.graphics.Color.rgb(255,208,0)}
        canvas.drawCircle(90f,122f,68f,paint)
        paint.color=android.graphics.Color.rgb(10,50,106)
        canvas.drawRoundRect(48f,80f,132f,164f,14f,14f,paint)
        paint.color=android.graphics.Color.WHITE
        canvas.drawCircle(90f,122f,16f,paint)
        val probe=ink.asImageBitmap()
        var hits=0
        lang.value="en"
        ui.setContent{Scene{
            WorkspaceNavigation(stack.value,{stack.value=stack.value.dropLast(1)}){desk->
                if(desk==Desk.HOME)NativeTalentHomeScreen(NativeTalentHomeData(firstName="QA",completion=73,applications=2,offers=4,
                    portraitLoading=phase.value==1,portraitFailed=phase.value==0,
                    portrait=if(phase.value==2)probe else null,cutout=phase.value==2),lang.value,
                    {route->check(route=="/jobs");hits++;stack.value=listOf(Desk.HOME,Desk.JOBS)},{},{},
                    onRetry={phase.value=1})
                else Text("QA",Modifier.testTag("destination"))
            }
        }}
        ui.onNodeWithText("Retry loading portrait").performScrollTo().performClick()
        ui.onNodeWithText("Loading portrait…").assertExists()
        ui.onNodeWithTag("portrait-layer").assertDoesNotExist()
        ui.runOnIdle{phase.value=2}
        ui.mainClock.advanceTimeBy(1200)
        val portrait=ui.onNodeWithTag("portrait-layer")
        portrait.assertIsDisplayed()
        val b=portrait.fetchSemanticsNode().boundsInRoot
        val text=ui.onNodeWithTag("talent-explore").fetchSemanticsNode().boundsInRoot
        check(b.left>=text.right-1f && b.width>0f)
        log("retry loading LTR right portrait x="+b.left+" buttonRight="+text.right)
        capture("mask")
        ui.runOnIdle{move.value=false;lang.value="ar";dark.value=true;scale.value=2f}
        portrait.performScrollTo().assertIsDisplayed()
        ui.onNodeWithContentDescription("صورتك الشخصية").assertExists()
        capture("maskRTL")
        ui.onNodeWithTag("talent-explore").performScrollTo().performClick()
        ui.onNodeWithTag("destination").assertExists()
        back()
        ui.onNodeWithTag("portrait-layer").assertExists()
        ui.runOnIdle{check(hits==1);move.value=true;scale.value=1f}
        ui.onNodeWithTag("talent-explore").performScrollTo().performClick()
        ui.onNodeWithTag("destination").assertExists()
        back()
        ui.onNodeWithTag("portrait-layer").assertExists()
        ui.runOnIdle{check(hits==2);phase.value=3}
        ui.onNodeWithTag("portrait-layer").assertDoesNotExist()
        log("rtl 200 reduced; animated RTL push pop; absent ok")
    }
    @Test fun coach(){
        val wire=object:JoblyTransport{
            override suspend fun request(path:String,method:String,body:JSONObject?,bearer:String):JSONObject{
                if(path=="/auth/username/login")return JSONObject().put("access_token","test")
                check(bearer=="test" && method=="GET")
                if(path=="/me")return JSONObject().put("user",JSONObject().put("authUserId","u1").put("role","recruiter"))
                check(path=="/jia/conversations?ecosystem=RECRUITER")
                return JSONObject().put("messages",org.json.JSONArray())
            }
        }
        val session=JoblySession(wire)
        runBlocking{session.login("fixture","local","recruiter")}
        val file=java.io.File(context.filesDir,"bench.glb")
        val digest=java.security.MessageDigest.getInstance("SHA-256").digest(file.readBytes()).joinToString(""){"%02x".format(it)}
        val assets=listOf(JiaAsset("C01",digest){file.inputStream()})
        val show=mutableStateOf(true)
        lang.value="ar";dark.value=true
        ui.setContent{Scene{t->CompositionLocalProvider(LocalJiaBench provides assets,LocalJiaBenchTime provides 2400L){
            if(show.value)RecruiterJia(session,t,{show.value=false},{error("expired")})
        }}}
        ui.waitUntil(30000){ui.onAllNodesWithTag("jia-live").fetchSemanticsNodes().isNotEmpty()}
        ui.onNodeWithContentDescription("J’IA، مستشارة التوظيف").assertIsDisplayed()
        fun find(v:android.view.View):JiaStage?{
            if(v is JiaStage)return v
            if(v is android.view.ViewGroup)for(i in 0 until v.childCount)find(v.getChildAt(i))?.let{return it}
            return null
        }
        val stage=ui.runOnIdle{checkNotNull(find(root))}
        ui.waitUntil(45000){stage.lastError || stage.frames>14 && stage.presented>=6}
        check(!stage.lastError && !stage.daylight)
        val sample=ui.runOnIdle{checkNotNull(stage.getBitmap(96,96))}
        val pixels=IntArray(96*96)
        sample.getPixels(pixels,0,96,0,0,96,96);sample.recycle()
        val colors=pixels.filter{it ushr 24>128}.distinct().size
        val clear=pixels.count{it ushr 24==0}
        log("dark recruiter rtl frames="+stage.frames+" buffers="+stage.presented+" colors="+colors+" clear="+clear)
        check(colors>24 && clear>128)
        capture("coachRTL")
        ui.runOnIdle{move.value=false;scale.value=2f}
        ui.onNodeWithTag("recruiter-question").performScrollTo().assertIsDisplayed()
        ui.onNodeWithTag("jia-ask").performScrollTo().assertIsNotEnabled()
        ui.runOnIdle{check(!stage.motion)}
        back()
        ui.onNodeWithTag("jia-live").assertDoesNotExist()
        ui.runOnIdle{check(!show.value && !stage.isAttachedToWindow)}
        log("200 reduced send disabled no prompt back detached")
    }

    @Test fun navInsets(){
        val ink=android.graphics.Bitmap.createBitmap(180,240,android.graphics.Bitmap.Config.ARGB_8888)
        val canvas=android.graphics.Canvas(ink)
        val paint=android.graphics.Paint().apply{color=android.graphics.Color.rgb(255,208,0)}
        canvas.drawCircle(90f,122f,68f,paint)
        paint.color=android.graphics.Color.rgb(10,50,106)
        canvas.drawRoundRect(48f,80f,132f,164f,14f,14f,paint)
        paint.color=android.graphics.Color.WHITE
        canvas.drawCircle(90f,122f,16f,paint)
        val probe=ink.asImageBitmap()

        lateinit var owner:android.view.View
        move.value=false
        lang.value="en"
        ui.setContent{Scene{
            owner=LocalView.current
            WorkspaceNavigation(listOf(Desk.HOME),{}){
                NativeTalentHomeScreen(NativeTalentHomeData(firstName="QA",completion=73,applications=2,offers=4,
                    portrait=probe,cutout=true),lang.value,{},{},{},
                    modifier=Modifier.safeDrawingPadding().imePadding().clipToBounds().testTag("native-talent-direct"),onClose={})
            }
        }}
        for(locale in listOf("en","ar")){
            ui.runOnIdle{lang.value=locale;dark.value=locale=="ar";scale.value=if(locale=="ar")2f else 1f}
            ui.onNodeWithTag("portrait-layer").performScrollTo().assertIsDisplayed()
            val tabs=ui.onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.Role,androidx.compose.ui.semantics.Role.Tab))
            tabs.assertCountEquals(5)
            val rects=tabs.fetchSemanticsNodes().map{it.boundsInRoot}
            val max=rects.maxOf{it.bottom}
            val low=rects.minOf{it.top}
            val range=ui.runOnIdle{
                val offset=IntArray(2)
                owner.getLocationInWindow(offset)
                val bottom=checkNotNull(androidx.core.view.ViewCompat.getRootWindowInsets(root))
                    .getInsets(androidx.core.view.WindowInsetsCompat.Type.navigationBars()).bottom
                Triple(offset[1],bottom,root.height)
            }
            log("insets "+locale+" tabs="+rects.size+" root="+range.third+" origin="+range.first+
                " bar="+range.second+" top="+low+" last="+max)
            check(rects.all{it.width>0f && it.height>0f} && max+range.first<=range.third-range.second+1)
            check(rects.sortedBy{it.left}.zipWithNext().all{(a,b)->a.right<=b.left+1})
            capture(if(locale=="en")"bounds" else "boundsRTL")
        }
    }
}
