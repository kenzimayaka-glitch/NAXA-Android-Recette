package com.jobly.android

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.async
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

/** Isolated rendering only. No assertion of parity, backend availability or production data. */
class C01StudioTest {
    @get:Rule val ui=createComposeRule()

    private class ReadOnly(val role:String):JoblyTransport {
        val hold=kotlinx.coroutines.CompletableDeferred<Unit>()
        var offline=false
        var denied=false
        val requests=java.util.concurrent.CopyOnWriteArrayList<String>()
        override suspend fun request(path:String,method:String,body:JSONObject?,bearer:String):JSONObject {
            if(path=="/auth/username/login")return JSONObject().put("access_token","test")
            check(bearer=="test")
            if(path=="/jia/brain"){
                check(role=="recruiter" && !denied && method=="POST" && body?.optString("ecosystem")=="RECRUITER" &&
                    body.optString("message")=="test" && !body.has("action"))
                requests.add(path)
                return JSONObject().put("ok",true).put("message","Préparez votre entretien.")
            }
            if(path=="/ai/CAREER_COMPANION"){
                check(method=="POST" && body?.getString("goal")=="test")
                requests.add(path)
                return JSONObject().put("ok",true).put("operation","CAREER_COMPANION").put("output","Bonjour, préparons votre prochaine candidature. Nous pouvons commencer par votre profil, puis vérifier vos compétences.").put("remaining","5")
            }
            if(path=="/jia/timed-voice"){
                check(method=="POST" && body?.getString("lang")=="fr")
                requests.add(path)
                return JSONObject(java.io.File(androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().targetContext.filesDir,"voice.json").readText())
            }
            check(method=="GET")
            requests.add(path)
            if(path.startsWith("/jia/conversations")){
                check(path=="/jia/conversations?ecosystem="+role.uppercase())
                if(denied)throw JoblyFailure(403)
                hold.await()
                if(offline)throw java.net.UnknownHostException()
            }
            if(path=="/partner/native-referral?view=/partner/payment&page=1")return JSONObject("""{"route":"/partner/payment","history":[],"totals":{"payable":0,"pending":0,"paid":0},"page":1,"hasNext":false,"hasPrevious":false}""")
            val response=JSONObject().put("user",JSONObject().put("authUserId","u1").put("role",role).put("firstName","QA"))
            for(name in listOf("jobs","events","communities","items","programs","topMatches","goals","recruitments","applications","reports","promoCodes","submissions","configs","opportunities","talents","tickets","devices","notifications","accounts","workspaces","layers","expenses","messages","roadmap","experiences","commissions","skills","education","gap"))
                response.put(name,org.json.JSONArray())
            return response.put("publicDiscoverable",false).put("profile",JSONObject()).put("readiness",70)
        }
    }

    @Test fun c01(){
        fun pss()=android.os.Debug.getPss()
        val before=pss()
        val context=androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().targetContext
        val file=java.io.File(context.filesDir,"bench.glb")
        val digest=java.security.MessageDigest.getInstance("SHA-256").digest(file.readBytes()).joinToString(""){"%02x".format(it)}
        val allowMotion=mutableStateOf(true)
        val clock=mutableStateOf(17999999L)
        val assets=listOf(JiaAsset("C01",digest){file.inputStream()})
        val fake=ReadOnly("talent")
        fake.hold.complete(Unit)
        val session=JoblySession(fake)
        runBlocking{session.login("fixture","local")}
        val theme=mutableStateOf("dark")
        lateinit var hostContext:android.content.Context
        lateinit var root:android.view.View
        ui.setContent{hostContext=androidx.compose.ui.platform.LocalContext.current;root=androidx.compose.ui.platform.LocalView.current.rootView;CompositionLocalProvider(LocalJiaBench provides assets, LocalJiaBenchTime provides clock.value){
            AlphaDesignTheme(theme.value,motion=allowMotion.value){JoblyDesk(session){}}
        }}
        ui.onNodeWithContentDescription("J’IA").assertIsDisplayed().performClick()
        ui.waitUntil(30000){ui.onAllNodesWithTag("jia-live").fetchSemanticsNodes().isNotEmpty()}
        ui.onNodeWithTag("jia-live").assertIsDisplayed()
        fun find(v:android.view.View):JiaStage?{
            if(v is JiaStage)return v
            if(v is android.view.ViewGroup)for(i in 0 until v.childCount)find(v.getChildAt(i))?.let{return it}
            return null
        }

        fun assertIsolated(){
            ui.runOnIdle{
                val flags=(root.layoutParams as android.view.WindowManager.LayoutParams).flags
                check(BuildConfig.DEBUG && (flags and android.view.WindowManager.LayoutParams.FLAG_SECURE)==0)
                check(session.role=="talent" && !session.institutionOnly)
            }
        }
        fun capture(v:JiaStage,tag:String):Int {
            assertIsolated()
            val api=android.os.Build.VERSION.SDK_INT
            val window=ui.runOnIdle{
                check(v.isShown && !v.lastError && find(root)===v && !v.isOpaque)
                var c:android.content.Context=hostContext
                while(c is android.content.ContextWrapper && c !is android.app.Activity)c=c.baseContext
                val win=(c as android.app.Activity).window
                check(win.decorView===root && (win.attributes.flags and android.view.WindowManager.LayoutParams.FLAG_SECURE)==0)
                win
            }
            val pos=IntArray(2)
            val size=ui.runOnIdle{v.getLocationInWindow(pos);v.width to v.height}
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
            val bg=screenshot.getPixel(pos[0]+6,pos[1]+6)
            val bg2=screenshot.getPixel(pos[0]-6,pos[1]+6)
            val bg3=screenshot.getPixel(pos[0]+size.first-7,pos[1]+6)
            android.util.Log.i("JiaQa","JU_WINDOW api=$api $tag $stamp x=${pos[0]} y=${pos[1]} w=${size.first} h=${size.second} bg=$bg adj=$bg2 far=$bg3")
            screenshot.recycle()
            check(bg==bg2 && bg==bg3)
            return bg
        }
        val stage=ui.runOnIdle{checkNotNull(find(root))}
        assertIsolated()
        ui.waitUntil(30000){stage.frames>14 || stage.lastError}
        assertFalse(stage.lastError)
        // Resource upload, GPU compilation and first swap can finish after initial submissions.
        var ready=false
        for(attempt in 0 until 160){
            val frame=ui.runOnIdle{stage.getBitmap(64,64)}
            if(frame!=null){
                val pixels=IntArray(4096)
                frame.getPixels(pixels,0,64,0,0,64,64)
                frame.recycle()
                if(pixels.toSet().size>24){ready=true;break}
                if(attempt%25==0)android.util.Log.i("JiaQa","JIA_WARMUP $attempt colors=${pixels.toSet().size} corner=${pixels.first()}")
            }
            Thread.sleep(150)
        }
        check(ready && stage.lookId=="C01" && digest=="27de08815669a03de9af8502dc8daeaada8e7a09d6a907fbbd839e46815db6c1")
        val lock=ui.runOnIdle{stage.reviewMs=2400L;stage.presented}
        ui.waitUntil(24000){stage.frames>=44 && stage.presented>=lock+16}
        val started=android.os.SystemClock.elapsedRealtime()
        fun settle(ms:Long){
            val frame=ui.runOnIdle{stage.reviewMs=ms;stage.wake();stage.presented}
            ui.waitUntil(26000){stage.presented>=frame+4 || stage.lastError}
            check(!stage.lastError)
        }
        fun pose(s:String)=ui.runOnIdle{stage.localPose("JIA_"+s)}
        fun change(a:FloatArray,b:FloatArray)=a.indices.maxOf{kotlin.math.abs(a[it]-b[it])}
        fun pixels():IntArray {
            assertIsolated()
            return ui.runOnIdle{
                val frame=checkNotNull(stage.getBitmap(432,432))
                val buffer=IntArray(432*432)
                frame.getPixels(buffer,0,432,0,0,432,432)
                frame.recycle()
                buffer
            }
        }
        fun checkMotion(){
            ui.runOnIdle{stage.kinetics.frame(0,false)}
            settle(0L)
            val head=pose("HEAD")
            val left=pose("EYE_L")
            val wrist=pose("WRIST_R")
            val finger=pose("INDEX_R")
            var matched=false
            for(pair in 0..2){
                settle(0L)
                val limit=stage.currentBudget
                val a=pixels()
                settle(780L)
                val b=pixels()
                if(limit!=stage.currentBudget)continue
                val right=pose("EYE_R")
                val x=change(left,pose("EYE_L"))
                val diff=change(right,pose("EYE_L"))
                val fixed=change(head,pose("HEAD"))
                val count=a.indices.count{a[it]!=b[it]}
                android.util.Log.i("JiaQa","JU_EYES api="+android.os.Build.VERSION.SDK_INT+" head="+fixed+" gaze="+x+" delta="+diff+" pixels="+count+" limit="+limit)
                check(fixed<.00001f && x>.04f && diff>.001f && count>0)
                matched=true
                break
            }
            check(matched)
            settle(1550L)
            check(stage.kinetics.lids>.98f)
            ui.runOnIdle{
                stage.silentTrack=JiaAudio(ByteArray(80000),16000,listOf(
                    0f to FloatArray(4),430f to floatArrayOf(.72f,.3f,0f,0f),
                    995f to floatArrayOf(.4f,.1f,.18f,.4f),1200f to FloatArray(4),2400f to FloatArray(4)))
                stage.greet()
            }
            settle(430L)
            check(stage.jawValue>.69f && change(finger,pose("INDEX_R"))>.02f)
            settle(995L)
            check(stage.jawValue==0f && change(wrist,pose("WRIST_R"))>.3f)
            settle(2400L)
            check(change(wrist,pose("WRIST_R"))<.0001f && change(finger,pose("INDEX_R"))<.0001f)
            ui.runOnIdle{stage.interruptC01();stage.silentTrack=null}
            settle(2400L)
            val local=MotionR2()
            local.request(0)
            local.frame(500,true)
            val strength=local.strength
            local.request(500,true)
            check(local.level(500)==strength && local.level(1180)==0f)
            local.frame(700,false)
            check(local.gazeX==0f && local.lids==0f && local.strength==0f)
            android.util.Log.i("JiaQa","JU_POSE finger wrist idle blink cue430 closure995 reduced interrupt OK presented="+stage.presented+" frames="+stage.frames+" duration="+(android.os.SystemClock.elapsedRealtime()-started)+" pss="+pss()+" before="+before)
        }
        checkMotion()
        // Only matched resolution pairs can measure alpha. A real budget transition
        // invalidates the entire pair. The renderer has exactly two downward steps.
        for (pair in 0..2) {
            val settled=ui.runOnIdle{theme.value="dark";stage.presented}
            ui.waitUntil(26000){!stage.daylight && stage.presented>=settled+9}
            val resolution=ui.runOnIdle{stage.currentBudget}
            val dark=capture(stage,"C01")
            val flip=ui.runOnIdle{theme.value="light";stage.presented}
            ui.waitUntil(26000){stage.daylight && stage.presented>=flip+6}
            check(capture(stage,"light")!=dark)
            val after=ui.runOnIdle{
                check(stage.reviewMs==2400L && !stage.lastError)
                android.util.Log.i("JiaQa","JU_STABLE pair=$pair before=$resolution after="+stage.currentBudget+" ms="+stage.reviewMs)
                stage.currentBudget
            }
            if(after==resolution) return
            check(after<resolution && after in listOf(540,432))
        }
        error("No matching resolution pair")
    }
}