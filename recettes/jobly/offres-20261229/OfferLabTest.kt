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

class OfferLabTest {
    @get:Rule val ui=createComposeRule()
    private val sent=java.util.concurrent.CopyOnWriteArrayList<String>()
    private var lost=false
    private val wire=object:JoblyTransport {
        override suspend fun request(path:String,method:String,body:JSONObject?,bearer:String):JSONObject{
            if(path=="/auth/username/login")return JSONObject().put("access_token","test")
            check(bearer=="test" || bearer=="employer")
            if(path=="/me")return JSONObject().put("user",JSONObject().put("authUserId","u1").put("role","talent").put("firstName","QA"))
            return withContext(Dispatchers.IO){
                val c=java.net.URL("http://127.0.0.1:8787/api"+path).openConnection() as java.net.HttpURLConnection
                try{
                    c.requestMethod=method;c.instanceFollowRedirects=false;c.useCaches=false
                    c.connectTimeout=4000;c.readTimeout=6000
                    c.setRequestProperty("Authorization","Bearer "+bearer)
                    if(body!=null){
                        if(body.optString("action")=="apply"){
                            sent.add(path)
                            if(path=="/jobs/retry" && !lost){lost=true;c.setRequestProperty("X-Fixture-Drop","after-commit")}
                        }
                        val data=body.toString().toByteArray()
                        c.doOutput=true;c.setFixedLengthStreamingMode(data.size)
                        c.setRequestProperty("Content-Type","application/json")
                        c.outputStream.use{it.write(data)}
                    }
                    val code=c.responseCode
                    if(code !in 200..299 && !(method=="POST" && path.startsWith("/jobs/") && code in setOf(409,410,422,429)))throw JoblyFailure(code)
                    val response=if(code>=400)c.errorStream else c.inputStream
                    JSONObject(checkNotNull(response).bufferedReader().use{it.readText()})
                }finally{c.disconnect()}
            }
        }
    }
    private fun node(tag:String)=ui.onNodeWithTag(tag)
    private fun present(tag:String)=ui.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
    private fun see(tag:String){
        android.util.Log.i("OfferLab","STEP "+tag)
        ui.waitUntil(14000){present(tag)}
    }
    private fun click(tag:String){see(tag);node(tag).assertIsEnabled().performClick();ui.waitForIdle()}
    private fun job(id:String,source:String="recruiter")=JobBookmark(source,id,"Offre "+id,null)
    private fun history(expected:Int){
        runBlocking{
            val a=wire.request("/applications","GET",null,"test").rows("applications")
            val b=wire.request("/recruiter/applications?markViewed=0","GET",null,"employer").rows("applications")
            assertEquals(expected,a.size);assertEquals(expected,b.size)
            assertEquals(expected,a.map{it.field("recruiterJobId")}.toSet().size)
            assertEquals(a.map{it.getString("id")}.toSet(),b.map{it.getString("id")}.toSet())
            check(b.all{it.getBoolean("directCvAvailable")})
        }
        android.util.Log.i("OfferLab","VERIFIED twoSides="+expected)
    }
    @Test fun lab(){
        val session=JoblySession(wire)
        runBlocking{session.login("fixture","local","talent")}
        val clock=session.serverTime
        val tick=clock.tick()
        check(clock.observe(tick,tick,java.time.Instant.now().epochSecond*1000L,null,"no-store",null))
        val uiPage=mutableStateOf("before")
        val feed=JobFeedOptions()
        val title="Responsable des opérations"
        val long=JSONObject().put("title",title).put("companyName","Atelier démo").put("location","Douala")
            .put("contractType","CDI").put("remoteMode","HYBRID").put("sourceUrl","https://example.org/jobs/qa")
            .put("description","Vous coordonnez les activités de deux équipes à Douala. Le poste associe planification et accompagnement sur le terrain.")
            .put("detailSections",JSONObject()
                .put("missions",org.json.JSONArray(listOf("Planifier les interventions","Analyser les indicateurs de qualité","Former les nouveaux membres")))
                .put("profile","Expérience de coordination et maîtrise du français.")
                .put("benefits","Transport pris en charge.")
                .put("application","Joindre un CV."))
        val context=androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().targetContext
        lateinit var hostContext:android.content.Context
        lateinit var root:android.view.View
        val three=listOf("first","second","third").map{job(it)}
        val demo=mutableStateOf<List<JobBookmark>>(emptyList())
        val opened=java.util.concurrent.CopyOnWriteArrayList<String>()
        ui.setContent{
            hostContext=LocalContext.current;root=LocalView.current.rootView
            val page=uiPage.value
            val ar=page=="arabic"
            val en=page=="english"
            val t=DeskLanguage(en,ar)
            val scale=LocalDensity.current.density
            CompositionLocalProvider(LocalJobFeed provides feed,
                LocalDensity provides Density(scale,if(ar)2f else 1f),
                LocalLayoutDirection provides (if(ar) LayoutDirection.Rtl else LayoutDirection.Ltr),
                LocalUriHandler provides object:UriHandler{override fun openUri(uri:String){opened.add(uri)}}){
                AlphaDesignTheme(if(en || ar)"dark" else "light",motion=!ar){
                    Surface(Modifier.fillMaxSize()){
                        key(page){
                            when(page){
                                "before","after","arabic","english","expired","partner","long"->Column(Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(18.dp)){
                                    if(page=="before")Legacy.TalentOfferContent(long,long,t,"discovery",false){true}
                                    else{
                                        val content=when(page){
                                            "long"->JSONObject().put("title",title).put("detailSections",JSONObject().put("description",org.json.JSONArray((1..9).map{"Étape "+it+" de la mission."})))
                                            "english"->JSONObject().put("title","Store manager").put("description","Manage the team.")
                                            "partner"->JSONObject(long.toString()).put("applicationReady",true)
                                                .put("applicationProfile",JSONObject().put("channel","EXTERNAL").put("applicationUrl","https://example.org/jobs/42/apply"))
                                            else->long
                                        }
                                        TalentOfferContent(content,content,t,"discovery",page=="expired"){page!="expired"}
                                    }
                                }
                                "shelf"->Column(Modifier.fillMaxSize().safeDrawingPadding()){TalentShelf(session,t,{error("unexpected open")},{error("expired")})}
                                "review","again","rights","retry","mixed"->ReviewApplications(session,t,demo.value,{error("expired")},{_,_->},{})
                                "list"->Text("Liste",Modifier.testTag("list"))
                                else->DetailOffer(session,t,job(page).reference(),{error("expired")},{uiPage.value="list"})
                            }
                        }
                    }
                }
            }
        }
        fun go(page:String){ui.runOnIdle{uiPage.value=page};ui.waitForIdle()}
        fun review(page:String,jobs:List<JobBookmark>){ui.runOnIdle{demo.value=jobs;uiPage.value=page};ui.waitForIdle()}
        fun capture(tag:String){
            ui.waitForIdle();Thread.sleep(400)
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
        see("talent-offer-content");capture("before")
        go("after");see("offer-headline");capture("after")
        node("offer-source").performScrollTo().assertIsDisplayed()
        check(!present("offer-external-apply"))
        go("long");see("offer-more-description")
        ui.onNodeWithText("Étape 9 de la mission.").assertDoesNotExist()
        node("offer-more-description").performScrollTo().performClick()
        ui.onNodeWithText("Étape 9 de la mission.").performScrollTo().assertIsDisplayed()
        go("english");see("offer-headline");capture("short")
        go("arabic");see("offer-headline");capture("rtl")
        node("offer-source").performScrollTo().assertIsDisplayed()
        go("expired");see("offer-headline")
        if(present("offer-source"))node("offer-source").assertIsNotEnabled()
        check(!present("desk-apply"))
        go("partner")
        see("offer-external-apply")
        node("offer-external-apply").performScrollTo().performClick()
        ui.onNodeWithText("Ouvrir").performClick()
        ui.waitForIdle()
        assertEquals(listOf("https://example.org/jobs/42/apply"),opened.toList())
        check(sent.isEmpty());history(0)
        go("solo");see("desk-apply")
        node("desk-apply").assertIsDisplayed()
        capture("solo")
        click("desk-apply");see("confirm-apply");check(sent.isEmpty())
        click("confirm-apply");see("application-receipt")
        history(1);click("offer-back");see("list")
        go("solo");see("application-receipt");check(!present("desk-apply"))
        for(id in listOf("first","second","third")){
            go(id);see("desk-apply")
            node("job-basket").performScrollTo().performClick()
            ui.waitUntil(9000){feed.choices.basket.containsKey("recruiter:"+id)}
            click("offer-back");see("list")
        }
        go("shelf");click("job-choices")
        see("review-selection")
        node("review-selection").performScrollTo().performClick()
        see("confirm-apply");check(sent.size==1)
        click("confirm-apply");see("review-finished")
        for(id in listOf("first","second"))see("result-"+id+"-RECEIVED")
        see("result-third-CLOSED")
        history(3);check(sent.size==4)
        review("again",three);see("result-third-CLOSED");see("result-first-RECEIVED");see("result-second-RECEIVED")
        check(!present("confirm-apply"));history(3)
        review("mixed",listOf(job("classic"),job("external","discovery")))
        see("result-classic-CLASSIC");see("result-external-EXTERNAL");check(!present("confirm-apply"))
        review("retry",listOf(job("retry")))
        click("confirm-apply");see("review-finished");see("confirm-apply");history(4)
        click("confirm-apply");see("result-retry-RECEIVED")
        assertEquals(1,sent.count{it=="/jobs/retry"})
        history(4)
        review("rights",listOf(job("rights")))
        click("confirm-apply");see("result-rights-DENIED")
        history(4)
        check(sent.size==6)
        android.util.Log.i("OfferLab","VERIFIED success=4 closed=1 denied=1 externalSent=0 replaySent=0")
    }
}
