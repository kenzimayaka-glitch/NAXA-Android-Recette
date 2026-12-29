package com.jobly.android

import android.graphics.Bitmap
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.platform.app.InstrumentationRegistry
import com.jobly.android.partners.*
import java.io.ByteArrayOutputStream
import java.security.MessageDigest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class PartnerIntegrationTest {
    @get:Rule val ui=createAndroidComposeRule<ComponentActivity>()
    private val who=Any()
    private var session:Any?=who
    private val start=1800000000000L
    private var now=start
    private val denied=mutableSetOf<Source>()
    private val taps=mutableListOf<String>()
    private val routes=mutableListOf<String>()
    private val nativeActions=mutableListOf<String>()
    private lateinit var panel:CMPanel
    private val h=Source.HIMALAYAS
    private val r=Source.REMOWORK
    private val w=Source.WWR
    private val origin="https://himalayas.app/companies/test/jobs/fixture?utm_source=api"
    private fun demo(s:Source)=buildMap<String,Any>{
        put("id","fixture")
        put("title",when(s){h->"Kotlin";r->"Design";else->"Support"})
        put("company","Studio test")
        put("state","OPEN");put("kind","EMPLOI");put("mode","REMOTE")
        when(s){
            Source.HIMALAYAS->{
                put("locationRestrictions",listOf("CM"));put("applicationLink",origin)
                put("expiresAt",start+86400000L)
            }
            Source.REMOWORK->{
                put("where",listOf("Cameroon"));put("link","https://remowork.life/jobs/demo")
                put("summary","UX · UI")
            }
            Source.WWR->{
                put("region",listOf("Cameroun"));put("link","https://weworkremotely.com/remote-jobs/demo")
            }
        }
    }
    private fun boot(lang:String){
        val local=when(lang){"fr"->"Sur site";"ar"->"في مقر العمل";else->"On site"}
        val job=NativeJobsOffer("local-1","discovery","Local QA","Studio test","Douala",remote=local,expired=false)
        var detail by mutableStateOf<NativeJobDetailData?>(null)
        ui.runOnUiThread{
            panel=CMPanel({now},who,{session},{s->if(s in denied)null else
                Permit(s,s.terms,"CM","fixture",start+172800000,
                    if(s==w)setOf(Use.DISPLAY)else setOf(Use.DISPLAY,Use.MEMORY_TTL))},
                {when(it.sourceLabel){h.label->CMTopic.TECH;r.label->CMTopic.DESIGN;else->CMTopic.OTHER}},
                {taps.add(it)})
            for(s in listOf(h,r,w)){
                val fixture=demo(s)
                val excluded=when(s){
                    Source.HIMALAYAS->fixture+("locationRestrictions" to listOf("Worldwide"))
                    Source.REMOWORK->fixture+("where" to listOf("SN"))
                    Source.WWR->fixture+("region" to listOf("Africa"))
                }
                panel.submit(s,Snapshot(1,start,true,listOf(excluded+("id" to "x")+("title" to "Excluded"),fixture,fixture)))
            }
        }
        ui.setContent{
            AlphaDesignTheme(if(lang=="en")"dark" else "light",false){
                Box(Modifier.fillMaxSize().safeDrawingPadding()){
                    PartnerJobs(panel,lang,detail,{detail=null},{nativeActions.add("full")},{nativeActions.add(it)}){
                        NativeJobsScreen(NativeJobsData(listOf(job),1),lang,{
                            routes.add(it);detail=NativeJobDetailData(job)
                        },{nativeActions.add("more")},{nativeActions.add("full")},onAction={action,_->nativeActions.add(action)})
                    }
                }
            }
        }
        tag("native-jobs-list").assertIsDisplayed()
        tag("cm-partners").performClick()
        tag("cm-count").assertTextContains("3",substring=true)
        ui.onNodeWithText("Excluded").assertDoesNotExist()
    }
    private fun tag(name:String)=ui.onNodeWithTag(name)
    private fun reveal(target:String){
        tag("cm-results").performScrollToNode(hasTestTag(target))
        tag(target).performScrollTo().assertIsDisplayed()
    }
    private fun proof(lang:String,kind:String){
        ui.waitForIdle()
        ui.runOnUiThread{check(ui.activity.window.attributes.flags and WindowManager.LayoutParams.FLAG_SECURE==0)}
        val bitmap=ui.onRoot().captureToImage().asAndroidBitmap()
        check(bitmap.width>300 && bitmap.height>500)
        val colors=mutableSetOf<Int>()
        for(y in 10 until bitmap.height step 9)for(x in 10 until bitmap.width step 9)colors+=bitmap.getPixel(x,y)
        check(colors.size>12)
        val stream=ByteArrayOutputStream()
        check(bitmap.compress(Bitmap.CompressFormat.PNG,100,stream))
        val sha=MessageDigest.getInstance("SHA-256").digest(stream.toByteArray()).joinToString(""){"%02x".format(it.toInt() and 255)}
        InstrumentationRegistry.getInstrumentation().sendStatus(2,Bundle().apply{
            putString("joblyproof",lang+"-"+kind+" "+bitmap.width+"x"+bitmap.height+" "+sha)
        })
    }
    private fun journey(lang:String,remote:String,expired:String,empty:String){
        boot(lang)
        val dir=if(lang=="ar")LayoutDirection.Rtl else LayoutDirection.Ltr
        assertEquals(dir,tag("cm-results").fetchSemanticsNode().layoutInfo.layoutDirection)
        ui.onNodeWithText(remote).assertIsDisplayed()
        tag("cm-topic-TECH").performClick()
        tag("cm-count").assertTextContains("1",substring=true)
        tag("cm-query").performTextReplacement("absent")
        tag("cm-empty").assertTextEquals(empty)
        tag("cm-clear").performScrollTo().performClick()
        tag("cm-source-Himalayas").performClick()
        tag("cm-query").performTextReplacement("kOtLin")
        tag("cm-count").assertTextContains("1",substring=true)
        reveal("cm-read-Himalayas")
        proof(lang,"list")
        tag("cm-read-Himalayas").performClick()
        tag("cm-detail").assertIsDisplayed()
        assertEquals(dir,tag("cm-detail").fetchSemanticsNode().layoutInfo.layoutDirection)
        tag("cm-expiry").assertTextContains(expired,substring=true).assertTextContains("2027",substring=true)
        tag("native-job-detail-apply").assertDoesNotExist()
        tag("native-jobs-list").assertDoesNotExist()
        tag("cm-link-Himalayas").performScrollTo().assertIsDisplayed()
        proof(lang,"detail")
        tag("cm-link-Himalayas").performClick()
        ui.runOnIdle{
            assertEquals(listOf(origin),taps)
            assertTrue(nativeActions.isEmpty()&&routes.isEmpty())
            ui.activity.onBackPressedDispatcher.onBackPressed()
        }
        tag("cm-query").assertTextContains("kOtLin")
        tag("cm-jobly").performClick()
        tag("native-jobs-list").performScrollToIndex(2)
        ui.onNodeWithText("Douala",substring=true).assertIsDisplayed()
        ui.onNodeWithText(NativeJobsCopy.text("open",lang)).performScrollTo().performClick()
        tag("native-job-detail").assertIsDisplayed()
        tag("cm-detail").assertDoesNotExist()
        ui.runOnIdle{
            assertEquals(listOf("/jobs/local-1?source=discovery"),routes)
            check(nativeActions.isEmpty()&&taps.size==1)
        }
    }
    @Test fun french()=journey("fr","À distance depuis le Cameroun","Clôture","Aucune offre partenaire pour cette sélection")
    @Test fun english()=journey("en","Remote from Cameroon","Closes","No partner jobs match this selection")
    @Test fun arabic()=journey("ar","عن بُعد من الكاميرون","الإغلاق","لا توجد وظائف شريكة تطابق الاختيار")
    @Test fun retire(){
        boot("fr")
        reveal("cm-read-RemoWork")
        tag("cm-read-RemoWork").performClick()
        tag("cm-expiry").assertTextEquals("Clôture non précisée")
        ui.onNodeWithText("UX · UI").assertIsDisplayed()
        tag("cm-link-RemoWork").performScrollTo().performClick()
        ui.runOnIdle{
            val stale=panel.selected!!
            panel.submit(r,Snapshot(2,start,true,emptyList()))
            panel.open(stale)
            assertEquals(listOf("https://remowork.life/jobs/demo"),taps)
        }
        tag("cm-detail").assertDoesNotExist()
        ui.runOnIdle{
            panel.submit(w,Snapshot(2,start,true,listOf(demo(w))))
        }
        reveal("cm-read-We Work Remotely")
        tag("cm-read-We Work Remotely").performClick()
        tag("cm-link-We Work Remotely").performScrollTo().performClick()
        tag("cm-back").performClick()
        ui.runOnIdle{
            assertEquals("https://weworkremotely.com/remote-jobs/demo",taps.last())
            panel.hide();panel.resume()
            check(panel.cards.single().sourceLabel==h.label)
        }
        reveal("cm-read-Himalayas")
        tag("cm-read-Himalayas").performClick()
        ui.runOnIdle{denied+=h}
        tag("cm-link-Himalayas").performScrollTo().performClick()
        tag("cm-empty").assertIsDisplayed()
        ui.runOnIdle{
            denied.clear()
            panel.submit(h,Snapshot(2,start,true,listOf(demo(h)+("expiresAt" to start+30000L))))
            panel.detail(panel.cards.single())
            now=start+30000L
        }
        tag("cm-link-Himalayas").performScrollTo().performClick()
        tag("cm-empty").assertIsDisplayed()
        ui.runOnIdle{
            assertTrue(nativeActions.isEmpty()&&routes.isEmpty()&&taps.size==2)
            panel.submit(h,Snapshot(3,now,true,listOf(demo(h))))
            val old=panel.cards.single()
            session=null
            panel.open(old)
            check(panel.cards.isEmpty()&&taps.size==2)
        }
    }
}
