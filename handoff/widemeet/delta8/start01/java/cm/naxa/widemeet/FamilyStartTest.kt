package cm.naxa.widemeet
import android.os.*
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import cm.naxa.widemeet.auth.AccessControls
import java.io.File
import android.graphics.Bitmap
import androidx.compose.ui.Alignment
import android.view.Window
import android.view.FrameMetrics
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.*
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import java.time.Instant
import java.util.UUID
import kotlinx.coroutines.*
import org.json.*
import org.junit.*

private fun isolated() {
 check(Build.HARDWARE in setOf("ranchu","goldfish"))
 check(BuildConfig.WIDEMEET_AUTH_URL=="https://127.0.0.1:1/functions/v1/widemeet-auth")
}
class StartSlotTest {
 @get:Rule val ui=createEmptyComposeRule()
 @Test fun coldResumeRecreateAndWarmEntry(){
  isolated()
  val frames=java.util.concurrent.CopyOnWriteArrayList<Long>()
  val drops=java.util.concurrent.atomic.AtomicInteger(0)
  val listener=Window.OnFrameMetricsAvailableListener { _,m,d ->
    drops.addAndGet(d)
    val v=m.getMetric(FrameMetrics.TOTAL_DURATION)
    if(v>0)frames.add(v)
  }
  ActivityScenario.launch(MainActivity::class.java).use {sc->
   sc.onActivity {a->
    check(a.launchTicket!=null)
    check(a.window.attributes.flags and android.view.WindowManager.LayoutParams.FLAG_SECURE!=0)
    a.window.addOnFrameMetricsAvailableListener(listener,Handler(Looper.getMainLooper()))
   }
   ui.onNodeWithTag("wm-login").performScrollTo().assertIsDisplayed()
   ui.waitUntil(10000){ui.onAllNodesWithTag("start01-family").fetchSemanticsNodes().isEmpty()}
   ui.onNodeWithTag("wm-entry-photo-join",true).assertExists()
   ui.onNodeWithTag("start01-family").assertDoesNotExist()
   ui.onNodeWithTag("wm-login").performClick()
   ui.onNodeWithTag("wm-signin-title",true).assertExists()
   ui.onNodeWithTag("wm-signin-back").performScrollTo().performClick()
   ui.onNodeWithTag("wm-login").assertExists()
   ui.waitUntil(6000){frames.size>2}
   sc.onActivity {it.window.removeOnFrameMetricsAvailableListener(listener)}
   val f=frames.sorted()
   Log.i("WmFrame","WM_FRAME "+f.size+" "+(f[(f.size*9-1)/10]/1000)+" "+drops.get())
   sc.moveToState(Lifecycle.State.CREATED)
   sc.moveToState(Lifecycle.State.RESUMED)
   sc.onActivity {check(it.launchTicket?.active!=true)}
   sc.recreate()
   sc.onActivity {check(it.launchTicket?.active!=true)}
   ui.onNodeWithTag("wm-login").assertExists()
  }
  ActivityScenario.launch(MainActivity::class.java).use {sc->
   sc.onActivity {check(it.launchTicket?.active!=true)}
   ui.onNodeWithTag("wm-login").assertExists()
   ui.onNodeWithTag("start01-family").assertDoesNotExist()
  }
 }
}

class FamilyStartTest {
 @get:Rule val ui=createAndroidComposeRule<ComponentActivity>()
 private val ctx get()=InstrumentationRegistry.getInstrumentation().targetContext
 private fun orbit()=ui.onNodeWithTag("start01-family",true)
 private fun enter(name:String,dark:Boolean,rtl:Boolean,motion:Boolean=true,load:Boolean=true):StartTicket {
  isolated()
  check(ui.activity.window.attributes.flags and android.view.WindowManager.LayoutParams.FLAG_SECURE==0)
  val ticket=StartTicket()
  if(load) { ticket.prepare(ctx);check(ticket.peek()!=null) }
  ui.runOnUiThread {ui.activity.lifecycle.addObserver(ticket)}
  ui.mainClock.autoAdvance=false
  ui.setContent {
   CompositionLocalProvider(LocalArabic provides rtl,LocalLayoutDirection provides
    (if(rtl)LayoutDirection.Rtl else LayoutDirection.Ltr)) {
    MaterialTheme(colorScheme=meetingPalette(dark)) {
     Box(Modifier.fillMaxSize()){
      WideMeetSignInBackground(Modifier.matchParentSize(),if(dark)"home" else "join")
      Box(Modifier.fillMaxWidth().height(156.dp).background(androidx.compose.ui.graphics.Brush.verticalGradient(
       listOf(Color.White.copy(alpha=.96f),Color.White.copy(alpha=.76f),Color.Transparent))))
      CompositionLocalProvider(LocalStartTicket provides ticket){
       AccessControls(name.startsWith("En"),dark,{}, {},menu={})
       FamilyLaunch(ticket,dark,motion,Modifier.matchParentSize())
      }
     }
    }
   }
  }
  ui.mainClock.advanceTimeBy(48)
  ui.waitForIdle()
  return ticket
 }
 private fun frame(name:String):Bitmap {
  val bmp=ui.onRoot().captureToImage().asAndroidBitmap()
  val dir=File(ctx.cacheDir,"labviews").apply{mkdirs()}
  val mini=Bitmap.createScaledBitmap(bmp,432,432*bmp.height/bmp.width,true)
  File(dir,name+".jpg").outputStream().use{check(mini.compress(Bitmap.CompressFormat.JPEG,94,it))}
  return mini
 }
 private fun timeline(name:String,dark:Boolean,rtl:Boolean) {
  try{
   val t=enter(name,dark,rtl)
   orbit().assertIsDisplayed()
   check(FAMILY_LIMIT_MS==1500L)
   val a=checkNotNull(t.anchor)
   check(a.width>0 && a.height>0)
   val first=frame(name+"-0")
   ui.mainClock.advanceTimeBy(496)
   val family=frame(name+"-1")
   check(!first.sameAs(family))
   ui.mainClock.advanceTimeBy(256)
   val planes=frame(name+"-2")
   check(!planes.sameAs(family))
   ui.mainClock.advanceTimeBy(272)
   val focus=frame(name+"-3")
   check(!focus.sameAs(planes))
   ui.mainClock.advanceTimeBy(224)
   val landing=frame(name+"-4")
   check(!focus.sameAs(landing))
   ui.mainClock.advanceTimeBy(176)
   orbit().assertIsDisplayed()
   check(t.active && t.anchor==a)
   ui.mainClock.advanceTimeBy(112)
   orbit().assertDoesNotExist()
   check(!t.active && t.peek()==null)
   ui.onNodeWithTag("wm-signin-logo",true).assertIsDisplayed()
   check(!landing.sameAs(frame(name+"-5")))
  }finally{ui.mainClock.autoAdvance=true}
 }
 @Test fun dayFrench()=timeline("FrDay",false,false)
 @Test fun nightEnglish()=timeline("EnNight",true,false)
 @Test fun nightArabic()=timeline("ArNight",true,true)
 @Test fun dayArabic()=timeline("ArDay",false,true)
 @Test fun interruptedBeforeReveal() {
  try {
   val t=enter("FrDay",false,false)
   orbit().assertIsDisplayed()
   ui.activityRule.scenario.moveToState(Lifecycle.State.STARTED)
   check(!t.active && t.peek()==null)
   ui.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
   ui.mainClock.advanceTimeBy(96)
   orbit().assertDoesNotExist()
   ui.onNodeWithTag("wm-signin-logo",true).assertIsDisplayed()
  }finally{ui.mainClock.autoAdvance=true}
 }
 @Test fun readyDoesNotWait(){
  try{
   val t=enter("FrDay",false,false)
   orbit().assertIsDisplayed()
   val now=ui.mainClock.currentTime
   ui.runOnUiThread{t.finish()}
   check(!t.active && t.peek()==null && ui.mainClock.currentTime==now)
   ui.mainClock.advanceTimeBy(48)
   orbit().assertDoesNotExist()
   ui.onNodeWithTag("wm-auth-language").assertIsEnabled()
  }finally{ui.mainClock.autoAdvance=true}
 }
 @Test fun reducedHasNoOverlay(){
  try{
   val t=enter("ArNight",true,true,motion=false)
   check(!t.active)
   orbit().assertDoesNotExist()
   ui.onNodeWithTag("wm-signin-logo",true).assertIsDisplayed()
  }finally{ui.mainClock.autoAdvance=true}
 }
 @Test fun unavailableArtNeverPopsIn(){
  try{
   val t=enter("FrDay",false,false,load=false)
   check(!t.active)
   t.prepare(ctx)
   check(t.peek()==null)
   orbit().assertDoesNotExist()
   ui.onNodeWithTag("wm-auth-language").assertIsEnabled()
  }finally{ui.mainClock.autoAdvance=true}
 }
}
