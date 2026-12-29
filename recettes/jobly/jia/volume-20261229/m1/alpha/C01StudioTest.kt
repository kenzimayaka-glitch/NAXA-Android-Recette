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
        // Let shader compilation finish, then sample motion without GPU readbacks.
        ui.waitUntil(30000){stage.frames>=34}
        val begin=android.os.SystemClock.elapsedRealtime()
        val initial=stage.presented
        val firstSubmission=stage.frames
        Thread.sleep(3600)
        ui.runOnIdle{
            val span=android.os.SystemClock.elapsedRealtime()-begin
            android.util.Log.i("JiaQa","JIA_PRESENT elapsed=$span consumed=${stage.presented-initial} submitted=${stage.frames-firstSubmission}")
        }
        check(ready && stage.lookId=="C01" && digest=="f9b669ecb1442fbccdc9f6f9c02a5d522b0dd17f928ce5a1bf10b5425d1c8958")
        fun log(msg:String)=android.util.Log.i("JiaQa","JU_M1 "+msg)
        val loaded=pss()
        val controller=MotionR2()
        controller.request(0L)
        check(controller.level(0L)==0f && controller.level(1000L)==1f && controller.level(2400L)==0f)
        for(t in 0L..2300L step 10L){
            val c=MotionR2()
            c.request(0L)
            val a=c.level(t)
            c.request(t,true)
            check(kotlin.math.abs(c.level(t)-a)<.0001f && c.level(t+700)==0f)
            c.request(t+200)
            check(c.level(t+1100)==1f)
        }
        controller.frame(710L,true)
        check(controller.gazeX>3.9f && controller.lids==0f)
        controller.frame(1550L,true)
        check(controller.lids>.99f)
        controller.frame(4120L,true)
        check(controller.gazeX< -2.9f)
        controller.frame(4210L,false)
        check(controller.lids==0f && controller.gazeX==0f && controller.strength==0f)
        val zero=FloatArray(4)
        val speech=JiaAudio(ByteArray(96000),16000,listOf(
            0f to zero, 350f to floatArrayOf(.77f,.08f,0f,0f),
            700f to floatArrayOf(.36f,.86f,.7f,0f),
            1350f to floatArrayOf(.42f,.7f,.8f,.42f),
            1800f to zero, 3000f to zero))
        val out=FloatArray(4)
        for(t in 0..3000){
            speech.sample(t.toFloat(),out)
            MotionR2.mix(out)
            check(out.all{it.isFinite() && it in 0f..1f} && out[3]<=out[0])
            if(t<350 || t>=1800)check(out.all{it==0f})
            if(t==350)check(out[0]>.76f)
            if(t in 1350..1750)check(out[0]==out[3] && out[1]==0f && out[2]==0f)
        }
        log("interrupt=231 silent=3001 independentTarget=true iris=false")
        assertIsolated()
        val grid=android.graphics.Bitmap.createBitmap(768,512,android.graphics.Bitmap.Config.ARGB_8888)
        val pen=android.graphics.Canvas(grid)
        val samples=ArrayList<android.graphics.Bitmap>()
        val instants=longArrayOf(0,430,995,1550,1880,2400)
        ui.runOnIdle{stage.greet();stage.reviewMs=0L;stage.silentTrack=speech}
        for((idx,ms) in instants.withIndex()){
            assertIsolated()
            val base=ui.runOnIdle{
                stage.reviewMs=ms
                if(idx==1)stage.firstCue=android.os.SystemClock.elapsedRealtime()
                stage.presented
            }
            ui.waitUntil(22000){stage.presented>=base+5 || stage.lastError}
            assertFalse(stage.lastError)
            val tile=ui.runOnIdle{checkNotNull(stage.getBitmap(256,256))}
            samples.add(tile)
            pen.drawBitmap(tile,256f*(idx%3),256f*(idx/3),null)
            ui.runOnIdle{
                val k=stage.kinetics
                log("pose=$ms strength="+k.strength+" jaw="+stage.jawValue+" blink="+k.lids+" surface="+stage.presented)
                if(idx==0 || idx==5)check(k.strength==0f && stage.jawValue==0f)
                if(idx==2)check(k.strength>.99f && stage.jawValue>.3f)
                if(idx==3)check(k.lids>.99f && stage.jawValue==0f)
            }
        }
        fun diff(i:Int,j:Int):Int{
            var n=0
            for(x in 0..255)for(y in 0..255){
                if(kotlin.math.abs(android.graphics.Color.red(samples[i].getPixel(x,y))-android.graphics.Color.red(samples[j].getPixel(x,y)))>24)n++
            }
            return n
        }
        val delta=diff(0,2)
        log("changed=$delta return="+diff(0,5)+" commandToSubmitMs="+(stage.firstCueSubmit-stage.firstCue)+" nextObservedBufferMs="+(stage.firstCueObserved-stage.firstCue))
        check(delta>200 && stage.firstCueSubmit>=stage.firstCue && stage.firstCueObserved>=stage.firstCueSubmit)
        java.io.File(context.filesDir,"poses.png").outputStream().use{check(grid.compress(android.graphics.Bitmap.CompressFormat.PNG,100,it))}
        for((idx,bitmap) in samples.withIndex()){
            var outside=0;var edge=0;var covered=0;var corners=0
            for(y in 0..255)for(x in 0..255){
                val alpha=android.graphics.Color.alpha(bitmap.getPixel(x,y))
                when(alpha){0->outside++;255->covered++;else->edge++}
                if((x<9 || x>246) && (y<9 || y>246) && alpha!=0)corners++
            }
            log("alpha idx=$idx clear=$outside edge=$edge solid=$covered corners=$corners")
            check(outside>8500 && covered>7000 && corners==0 && edge>0)
        }
        samples.forEach{it.recycle()};grid.recycle()
        val dark=capture(stage,"C01")
        val flip=ui.runOnIdle{theme.value="light";stage.presented}
        ui.waitUntil(26000){stage.daylight && stage.presented>=flip+3}
        check(capture(stage,"light")!=dark)
        ui.runOnIdle{stage.silentTrack=null;stage.reviewMs=-1L;stage.greet()}
        Thread.sleep(420)
        ui.runOnIdle{stage.interruptC01()}
        Thread.sleep(800)
        ui.waitUntil(20000){stage.kinetics.strength==0f}
        val end=pss()
        ui.runOnIdle{stage.greet();allowMotion.value=false}
        ui.waitUntil(45000){stage.stillReady || stage.lastError}
        check(!stage.lastError)
        val count=stage.frames
        Thread.sleep(850)
        ui.runOnIdle{
            check(stage.frames==count && stage.kinetics.strength==0f && stage.kinetics.lids==0f && stage.jawValue==0f)
            log("PSS before=$before loaded=$loaded after=$end pauseFrames="+(stage.frames-count))
        }
    }
}