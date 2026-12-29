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
        lateinit var root:android.view.View
        ui.setContent{root=androidx.compose.ui.platform.LocalView.current.rootView;CompositionLocalProvider(LocalJiaBench provides assets, LocalJiaBenchTime provides clock.value){
            AlphaDesignTheme("dark",motion=allowMotion.value){JoblyDesk(session){}}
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
        fun observe(v:JiaStage){
            assertIsolated()
            check(ui.runOnIdle{v.isShown && !v.lastError && find(root)===v})
            val tag=v.lookId
            val api=android.os.Build.VERSION.SDK_INT
            ui.onNodeWithTag("jia-live").assertIsDisplayed()
            val stamp=java.time.Instant.now()
            // Only the unprotected, offline instrumentation window is eligible.
            val itn=androidx.test.platform.app.InstrumentationRegistry.getInstrumentation()
            val picture=itn.uiAutomation.takeScreenshot() ?: run {
                // One later attempt on the same authorised instrumentation window.
                Thread.sleep(400)
                assertIsolated()
                itn.uiAutomation.takeScreenshot()
            }
            if(picture==null){
                android.util.Log.i("JiaQa","JU_WINDOW api=$api look=$tag unavailable")
                check(api==26)
                return
            }
            try{
                val dest=java.io.File(context.filesDir,tag+".png")
                dest.outputStream().use{check(picture.compress(android.graphics.Bitmap.CompressFormat.PNG,100,it))}
                android.util.Log.i("JiaQa","JU_MAYAK look=$tag captured=$stamp api=$api px="+picture.width+"x"+picture.height)
            }finally{picture.recycle()}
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
        val start=android.os.SystemClock.elapsedRealtime()
        val frames=stage.frames
        val first=ui.runOnIdle{checkNotNull(stage.getBitmap(128,128))}
        ui.runOnIdle{stage.greet()}
        Thread.sleep(840)
        val second=ui.runOnIdle{checkNotNull(stage.getBitmap(128,128))}
        val ms=android.os.SystemClock.elapsedRealtime()-start
        var delta=0
        val palette=mutableSetOf<Int>()
        for(x in 0..127)for(y in 0..127){
            val c=first.getPixel(x,y);palette.add(c)
            if(c!=second.getPixel(x,y))delta++
        }
        android.util.Log.i("JiaQa","JIA_FRAME ms=$ms submissions=${stage.frames-frames} changed=$delta palette=${palette.size}")
        val rendered=ready && palette.size>24 && delta>20

        check(rendered && stage.lookId=="C01")
        observe(stage)
        val loaded=pss()
        ui.runOnIdle{allowMotion.value=false}
        ui.waitUntil(45000){stage.stillReady || stage.lastError}
        check(!stage.lastError)
        val count=stage.frames
        Thread.sleep(850)
        ui.runOnIdle{
            check(stage.frames==count)
            android.util.Log.i("JiaQa","JIA_C01 beforeKb=$before loadedKb=$loaded pauseFrames="+(stage.frames-count))
        }
    }
}
