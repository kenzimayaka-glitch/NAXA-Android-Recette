package com.jobly.android

import android.graphics.Bitmap
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.lifecycle.Lifecycle
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import java.io.File

class JoblyStartTest {
    @get:Rule val ui=createAndroidComposeRule<ComponentActivity>()
    private val ctx get()=InstrumentationRegistry.getInstrumentation().targetContext
    private fun orbit()=ui.onNodeWithTag("start01-family")
    private fun tag(s:String){android.util.Log.i("StartQA","START01 "+s)}
    private fun capture(id:String):Bitmap{
        check(BuildConfig.DEBUG)
        ui.runOnUiThread{check((ui.activity.window.attributes.flags and WindowManager.LayoutParams.FLAG_SECURE)==0)}
        val b=ui.onRoot().captureToImage().asAndroidBitmap()
        File(ctx.filesDir,"start-"+id+".png").outputStream().use{check(b.compress(Bitmap.CompressFormat.PNG,100,it))}
        return b
    }
    private fun setup(lang:String="fr",dark:Boolean=false,reduce:Boolean=false,resolve:Boolean=false):StartTicket{
        val ticket=StartTicket()
        val artStart=android.os.SystemClock.elapsedRealtime()
        ticket.prepare(ctx)
        checkNotNull(ticket.peek())
        val artMs=android.os.SystemClock.elapsedRealtime()-artStart
        tag("prep="+artMs)
        val appearance=IdentityAppearance(ctx)
        appearance.choose(lang)
        if(appearance.mode!=(if(dark)"dark" else "light"))appearance.flip(!dark)
        ui.runOnUiThread{ui.activity.lifecycle.addObserver(ticket)}
        ui.mainClock.autoAdvance=false
        ui.setContent{
            CompositionLocalProvider(LocalAppearance provides appearance,LocalStartTicket provides if(resolve)ticket else null){
                AlphaDesignTheme(appearance.mode,motion=!reduce){
                    JoblyStartHost(ticket,dark){JoblyDesk(session=remember{JoblySession(object:JoblyTransport {
                        override suspend fun request(path:String,method:String,body:org.json.JSONObject?,bearer:String):org.json.JSONObject=error("Unexpected request")
                    })}){}}
                }
            }
        }
        ui.mainClock.advanceTimeBy(48)
        return ticket
    }
    private fun sampled(key:String,lang:String,dark:Boolean){
        try{
            val ticket=setup(lang,dark)
            orbit().assertIsDisplayed()
            val box=ui.onNodeWithTag("auth-sheet").fetchSemanticsNode().boundsInRoot
            val logo=ui.onNodeWithTag("auth-logo").fetchSemanticsNode().boundsInRoot
            checkNotNull(ticket.anchor)
            check(kotlin.math.abs(ticket.anchor!!.left-logo.left)<2f)
            val a=capture(key+"0")
            ui.mainClock.advanceTimeBy(496)
            val b=capture(key+"1");assertFalse(a.sameAs(b))
            ui.mainClock.advanceTimeBy(480)
            val c=capture(key+"2");assertFalse(b.sameAs(c))
            ui.mainClock.advanceTimeBy(208)
            capture(key+"3")
            ui.mainClock.advanceTimeBy(208)
            orbit().assertIsDisplayed()
            check(ticket.active)
            ui.mainClock.advanceTimeBy(128)
            orbit().assertDoesNotExist()
            check(!ticket.active && ticket.peek()==null)
            check(ticket.lastFrameMs in 1500L..1516L)
            ui.onNodeWithTag("auth-logo").assertIsDisplayed()
            assertEquals(box,ui.onNodeWithTag("auth-sheet").fetchSemanticsNode().boundsInRoot)
            capture(key+"4")
            tag("sample="+key+" lang="+lang+" firstFrameAtLimit="+ticket.lastFrameMs+" stable=true")
        }finally{ui.mainClock.autoAdvance=true}
    }
    @Test fun light()=sampled("fr","fr",false)
    @Test fun dark()=sampled("ar","ar",true)
    @Test fun immediatelyReady(){
        try{
            val ticket=setup(lang="en",resolve=true)
            val before=ui.mainClock.currentTime
            ui.waitUntil(6000){!ticket.active}
            assertEquals(before,ui.mainClock.currentTime)
            ui.mainClock.advanceTimeBy(48)
            orbit().assertDoesNotExist()
            ui.onNodeWithTag("auth-logo").assertIsDisplayed()
            tag("ready=immediate")
        }finally{ui.mainClock.autoAdvance=true}
    }
    @Test fun reduce(){
        try{
            val ticket=setup(lang="ar",reduce=true)
            orbit().assertDoesNotExist();check(!ticket.active && ticket.peek()==null)
            ui.onNodeWithTag("auth-logo").assertIsDisplayed()
        }finally{ui.mainClock.autoAdvance=true}
    }
    @Test fun interrupt(){
        try{
            val ticket=setup()
            orbit().assertIsDisplayed()
            ui.activityRule.scenario.moveToState(Lifecycle.State.STARTED)
            check(!ticket.active)
            ui.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
            ui.mainClock.advanceTimeBy(96)
            orbit().assertDoesNotExist()
            assertNull(ticket.peek())
        }finally{ui.mainClock.autoAdvance=true}
    }
    @Test fun touch(){
        try{
            val ticket=setup()
            orbit().assertIsDisplayed()
            ui.onNodeWithTag("auth-logo").performTouchInput{click()}
            ui.mainClock.advanceTimeBy(64)
            check(!ticket.active)
            orbit().assertDoesNotExist()
        }finally{ui.mainClock.autoAdvance=true}
    }
    @Test fun freshProcessOnly(){
        assertNotNull(StartTicket.claim(false))
        assertNull(StartTicket.claim(false))
        assertNull(StartTicket.claim(true))
    }
}
