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
        check(ready && stage.lookId=="C01" && digest=="f9b669ecb1442fbccdc9f6f9c02a5d522b0dd17f928ce5a1bf10b5425d1c8958")
        val lock=ui.runOnIdle{stage.reviewMs=2400L;stage.presented}
        ui.waitUntil(24000){stage.frames>=44 && stage.presented>=lock+16}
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