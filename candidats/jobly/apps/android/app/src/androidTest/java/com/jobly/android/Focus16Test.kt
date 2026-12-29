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
import androidx.compose.ui.semantics.SemanticsProperties

class Focus16Test {
    @get:Rule val ui=createComposeRule()
    private val context get()=androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().targetContext
    private lateinit var root:android.view.View
    private lateinit var hostContext:android.content.Context
    private val version="2026-12-29T06:30:00.210Z"
    private val row=JSONObject().put("id","rcp-401").put("candidateName","Profil test").put("jobTitle","Gestion de stock")
        .put("job",JSONObject().put("title","Gestion de stock").put("companyName","Atelier test"))
        .put("createdAt","2026-12-27T11:30:00Z").put("submittedAt","2026-12-27T11:35:00Z")
        .put("viewedAt","2026-12-28T11:40:00Z").put("updatedAt",version).put("status","WITHDRAWN")
    @Volatile private var decisions=0
    private var receiptMode=0
    private val after="2026-12-29T06:30:01.310Z"
    private fun account(role:String):JoblySession{
        val wire=object:JoblyTransport{
            override suspend fun request(path:String,method:String,body:JSONObject?,bearer:String):JSONObject{
                if(path=="/auth/username/login")return JSONObject().put("access_token","test")
                check(bearer=="test")
                if(path=="/me")return JSONObject().put("user",JSONObject().put("authUserId","u1").put("role",role).put("firstName","QA"))
                if(path=="/jia/conversations?ecosystem=RECRUITER" && role=="recruiter" && method=="GET")return JSONObject().put("messages",org.json.JSONArray())
                if(path=="/recruiter/applications/rcp-402" && role=="recruiter" && method=="PATCH"){
                    check(body?.getString("expectedUpdatedAt")==version && body.getString("status")=="INTERVIEW")
                    decisions++
                    val saved=JSONObject().put("id","rcp-402").put("status","INTERVIEW")
                      .put("updatedAt",when(receiptMode){1->version;2->"2026-12-29T06:30:00.209Z";else->after})
                      .put("statusSource",if(receiptMode==3)"CANDIDATE" else "RECRUITER")
                    if(receiptMode==4)throw JoblyFailure(409)
                    if(row.optString("id")=="rcp-402" && receiptMode==0)row.put("status","INTERVIEW").put("updatedAt",after)
                    return JSONObject().put("application",saved)
                }
                check(method=="GET" && path==(if(role=="talent")Desk.FILES.api else Desk.INBOX.api))
                return JSONObject().put("applications",org.json.JSONArray().put(row))
            }
        }
        return JoblySession(wire).also{runBlocking{it.login("fixture","local",role)}}
    }
    @Composable private fun Host(content:@Composable ()->Unit){
        root=LocalView.current.rootView
        hostContext=LocalContext.current
        AlphaDesignTheme("light",motion=true){Surface(Modifier.fillMaxSize()){content()}}
    }
    private fun report(s:String)=android.util.Log.i("JiaQa","JU_FOCUS "+s)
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

            android.util.Log.i("OfferLab","CAPTURE "+tag+" "+stamp)
            screenshot.recycle()
        }


    @Test fun focus(){
        val t=DeskLanguage(false)
        val recruiter=account("recruiter")
        val talent=account("talent")
        val page=mutableStateOf(Desk.FILES)
        for(d in listOf(Desk.FILES,Desk.ATS,Desk.INBOX)){
            check(matchesDeskRow(d,row,"rcp-401","",t))
            check(!matchesDeskRow(d,row,"rcp-401","OFFER",t))
        }
        check(historyKeys(listOf(row,row))==null && historyKeys(listOf(row))?.invoke(row)=="application/rcp-401")
        runBlocking{
            check(runCatching{talent.changeApplication("rcp-402","INTERVIEW",version)}.isFailure)
            check(runCatching{recruiter.changeApplication("rcp-402","INTERVIEW","")}.isFailure)
            recruiter.changeApplication("rcp-402","INTERVIEW",version)
        }
        check(decisions==1)
        report("roles version reference duplicateKey ok")
        val mask=android.graphics.Bitmap.createBitmap(240,300,android.graphics.Bitmap.Config.ARGB_8888)
        android.graphics.Canvas(mask).drawRoundRect(36f,42f,201f,278f,21f,21f,android.graphics.Paint().apply{color=android.graphics.Color.rgb(60,96,130)})
        val marker=mask.asImageBitmap()
        ui.setContent{Host{key(page.value){
            if(page.value==Desk.HOME)NativeTalentHomeScreen(NativeTalentHomeData(firstName="QA",portrait=marker,cutout=true,completion=74,offers=12,applications=2),"fr",{},{},{})
            else DeskContent(if(page.value==Desk.FILES)talent else recruiter,t,page.value,{},{error("expired")})
        }}}
        fun read(d:Desk,title:String){
            val tag="ready"+d.route
            ui.waitUntil(12000){ui.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()}
            ui.onNodeWithTag(tag).performScrollToNode(hasText(title))
            ui.onNodeWithText(title).performClick()
            ui.waitUntil(12000){ui.onAllNodesWithText("Référence · rcp-401").fetchSemanticsNodes().isNotEmpty()}
            ui.onNodeWithText("Référence · rcp-401").performScrollTo().assertIsDisplayed()
            report("read "+d.name)
        }
        read(Desk.FILES,"Gestion de stock")
        capture("history")
        ui.runOnIdle{page.value=Desk.INBOX}
        read(Desk.INBOX,"Profil test")
        ui.onNodeWithText("Cette candidature a été retirée.").performScrollTo().assertIsDisplayed()
        check(decisions==1)
        capture("inbox")
        ui.runOnIdle{page.value=Desk.HOME}
        ui.onNodeWithTag("portrait-layer").assertExists()
        ui.mainClock.advanceTimeBy(1100L)
        val sc=ui.onNodeWithTag("talent-home-scroll")
        fun offset()=sc.fetchSemanticsNode().config[SemanticsProperties.VerticalScrollAxisRange].value()
        val start=offset()
        sc.performTouchInput{swipeUp()}
        ui.waitForIdle()
        val end=offset()
        check(end>start)
        sc.performTouchInput{swipeDown()}
        ui.waitForIdle()
        check(offset()<end)
        report("mask scroll "+start+" "+end+" "+offset())
    }

    @Test fun decision(){
        val recruiter=account("recruiter")
        runBlocking{
            for(mode in 1..4){
                receiptMode=mode
                val result=runCatching{recruiter.changeApplication("rcp-402","INTERVIEW",version)}
                check(result.isFailure)
                if(mode==4)check((result.exceptionOrNull() as? JoblyFailure)?.status==409)
            }
        }
        check(decisions==4)
        report("unchanged stale candidate conflict rejected")
        receiptMode=0
        row.put("id","rcp-402").put("status","ACKNOWLEDGED")
        ui.setContent{Host{DeskContent(recruiter,DeskLanguage(false),Desk.INBOX,{},{error("expired")})}}
        val tag="ready"+Desk.INBOX.route
        ui.waitUntil(15000){ui.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()}
        ui.onNodeWithTag(tag).performScrollToNode(hasText("Profil test"))
        ui.onNodeWithText("Profil test").performClick()
        ui.waitUntil(12000){ui.onAllNodesWithText("Référence · rcp-402").fetchSemanticsNodes().isNotEmpty()}
        ui.onNodeWithText("Entretien").performScrollTo().performClick()
        ui.onNodeWithText("Annuler").performClick()
        check(decisions==4)
        ui.onNodeWithText("Entretien").performScrollTo().performClick()
        ui.onNodeWithText("Confirmer").performClick()
        ui.waitUntil(15000){ui.onAllNodesWithText("Enregistrement confirmé.").fetchSemanticsNodes().isNotEmpty()}
        check(decisions==5 && row.getString("updatedAt")==after)
        // The stage chip has the same label. Verify the returned status inside the applicant's row.
        val receivedRow=hasText("Profil test") and hasText("Entretien") and hasClickAction()
        ui.onNodeWithTag(tag).performScrollToNode(receivedRow)
        ui.onNode(receivedRow).assertIsDisplayed()
        ui.onNode(hasText("Entretien") and hasAnyAncestor(hasClickAction() and hasAnyDescendant(hasText("Profil test"))),useUnmergedTree=true).assertIsDisplayed()
        capture("decision")
        report("recruiter canceled=0 validated=1 confirmed refreshed")
    }

    @Test fun favorite(){
        val t=DeskLanguage(false,true)
        val talent=account("talent")
        val feed=JobFeedOptions()
        val motion=mutableStateOf(true)
        val record=JSONObject().put("title","اختبار").put("applicationReady",false)
        ui.setContent{Host{CompositionLocalProvider(LocalJobFeed provides feed,LocalAlphaMotion provides motion.value,
            LocalLayoutDirection provides LayoutDirection.Rtl){
            Column{OfferActions(talent,t,"discovery","qa-01",record,null,false,{error("expired")})}
        }}}
        val chip=ui.onNodeWithTag("job-favorite")
        chip.assertIsNotSelected().performClick()
        chip.assertIsSelected()
        ui.runOnIdle{
            check(feed.choices.favorites["discovery:qa-01"]?.title=="اختبار")
            check(feed.choices.basket.isEmpty())
            motion.value=false
        }
        chip.performClick()
        chip.assertIsNotSelected()
        ui.runOnIdle{check(feed.choices.favorites.isEmpty() && decisions==0)}
        report("favorite rtl selected cleared motion-off no-submit")
    }
    @Test fun adviser(){
        val session=account("recruiter")
        val file=java.io.File(context.filesDir,"bench.glb")
        val digest=java.security.MessageDigest.getInstance("SHA-256").digest(file.readBytes()).joinToString(""){"%02x".format(it)}
        val assets=listOf(JiaAsset("C01",digest){file.inputStream()})
        ui.setContent{Host{CompositionLocalProvider(LocalJiaBench provides assets,LocalJiaBenchTime provides 0L){
            RecruiterJia(session,DeskLanguage(false),{},{error("expired")})
        }}}
        ui.waitUntil(30000){ui.onAllNodesWithTag("jia-live").fetchSemanticsNodes().isNotEmpty()}
        ui.onNodeWithTag("jia-live").assertIsDisplayed()
        fun find(v:android.view.View):JiaStage?{
            if(v is JiaStage)return v
            if(v is android.view.ViewGroup)for(i in 0 until v.childCount)find(v.getChildAt(i))?.let{return it}
            return null
        }
        val stage=ui.runOnIdle{checkNotNull(find(root))}
        ui.waitUntil(50000){stage.lastError || stage.frames>14 && stage.presented>=5}
        check(!stage.lastError)
        val sample=ui.runOnIdle{checkNotNull(stage.getBitmap(96,96))}
        val pixels=IntArray(96*96)
        sample.getPixels(pixels,0,96,0,0,96,96);sample.recycle()
        val colors=pixels.filter{it ushr 24>128}.distinct().size
        val clear=pixels.count{it ushr 24==0}
        report("recruiter frames="+stage.frames+" buffers="+stage.presented+" colors="+colors+" clear="+clear)
        check(colors>24 && clear>128)
        capture("recruit")
    }
}
