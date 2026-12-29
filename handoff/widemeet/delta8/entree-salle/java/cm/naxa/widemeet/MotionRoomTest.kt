package cm.naxa.widemeet
import android.os.*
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
    check(a.startVisible)
    check(a.window.attributes.flags and android.view.WindowManager.LayoutParams.FLAG_SECURE!=0)
    a.window.addOnFrameMetricsAvailableListener(listener,Handler(Looper.getMainLooper()))
   }
   ui.onNodeWithTag("wm-login").performScrollTo().assertIsDisplayed()
   ui.onNodeWithTag("wm-intro").assertDoesNotExist()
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
   sc.onActivity {check(!it.startVisible)}
   sc.recreate()
   sc.onActivity {check(!it.startVisible)}
   ui.onNodeWithTag("wm-login").assertExists()
  }
  ActivityScenario.launch(MainActivity::class.java).use {sc->
   sc.onActivity {check(!it.startVisible)}
   ui.onNodeWithTag("wm-login").assertExists()
   ui.onNodeWithTag("wm-intro").assertDoesNotExist()
  }
 }
}
class MotionRoomTest {
 @get:Rule val ui=createAndroidComposeRule<ComponentActivity>()
 @Before fun guard(){isolated()}
 private fun id()=UUID.randomUUID().toString()
 private fun waitText(label:String){
  ui.waitUntil(6000){ui.onAllNodesWithText(label).fetchSemanticsNodes().isNotEmpty()}
 }
 private fun reply(line:String)=JSONObject().put("status","ready").put("ttl_ms",10000)
    .put("source_language","fr").put("language","en").put("fallback",false)
    .put("uncertain",true).put("text",line).put("original","Source")
 @Test fun captionsSuspendAndRequireFreshConsent(){
  val life=ui.activity.lifecycle
  val first=CompletableDeferred<JSONObject>()
  val second=CompletableDeferred<JSONObject>()
  var calls=0
  ui.setContent {MaterialTheme { Column {MeetingCaptionLine(true,"en",life){
    if(++calls==1)first.await() else second.await()
  }}}}
  ui.waitUntil(4000){calls==1}
  ui.activityRule.scenario.moveToState(Lifecycle.State.CREATED)
  first.complete(reply("Obsolete"))
  SystemClock.sleep(1650)
  check(calls==1)
  ui.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
  ui.waitUntil(5000){calls>=2}
  ui.onNodeWithText("Obsolete").assertDoesNotExist()
  second.complete(JSONObject().put("status","unavailable"))
  waitText("Captions unavailable or consent missing.")
  ui.onNodeWithText("Obsolete").assertDoesNotExist()
 }
 @Test fun captionRevokeAndReconnect(){
  val life=ui.activity.lifecycle
  var status by mutableStateOf("connected")
  var pending=CompletableDeferred<JSONObject>()
  ui.setContent { MaterialTheme {Column {
    MeetingConnectionHeading(status,true)
    if(status=="connected")MeetingCaptionLine(true,"en",life){pending.await()}
  }}}
  pending.complete(reply("Translation"))
  waitText("Translation")
  ui.onNodeWithText("Text needs review.").assertExists()
  ui.onNodeWithText("Source").assertExists()
  ui.runOnIdle {status="reconnecting"}
  ui.onNodeWithText("Translation").assertDoesNotExist()
  ui.onNodeWithText("Source").assertDoesNotExist()
  ui.runOnIdle {pending=CompletableDeferred();status="connected"}
  pending.complete(JSONObject().put("status","unavailable"))
  waitText("Captions unavailable or consent missing.")
  ui.onNodeWithText("Translation").assertDoesNotExist()
 }
 @Test fun captionLanguageAndExpiry(){
  val c=reply("Lab")
  check(captionLifetime(c,"en",210)==9790L)
  check(captionLifetime(c,"en",10000)==0L)
  check(captionLifetime(c,"original",0)==0L)
  check(captionLifetime(c,"ar",0)==0L)
  check(captionLifetime(c.put("original","x\u0000z"),"en",0)==0L)
  check(captionLifetime(reply("Lab").put("fallback","false"),"en",0)==0L)
  val source=reply("Source").put("language","fr").put("fallback",true)
  check(captionLifetime(source,"ar",5)==9995L)
  check(captionLifetime(source,"fr",5)==0L)
 }
 @Test fun rtlReconnectInterruptedAndReduced(){
  var status by mutableStateOf("idle")
  var motion by mutableStateOf(true)
  ui.setContent { CompositionLocalProvider(LocalArabic provides true,LocalMeetingMotion provides motion,LocalLayoutDirection provides LayoutDirection.Rtl){
    MaterialTheme {MeetingConnectionHeading(status,false)}
  }}
  fun x()=ui.onNodeWithTag("wm-call-status",true).fetchSemanticsNode().boundsInWindow.right
  val at=x()
  ui.mainClock.autoAdvance=false
  ui.runOnIdle {status="reconnecting"}
  ui.mainClock.advanceTimeBy(64)
  check(x()<at)
  ui.onNodeWithText("جارٍ إعادة الاتصال…",true,true).assertExists()
  ui.runOnIdle {status="connected"}
  ui.mainClock.advanceTimeBy(250)
  check(x()==at)
  ui.onNodeWithText("جارٍ إعادة الاتصال…").assertDoesNotExist()
  ui.runOnIdle {status="disconnected";motion=false}
  ui.mainClock.advanceTimeBy(32)
  check(x()==at)
  ui.onNodeWithText("انتهى الاتصال").assertExists()
  ui.mainClock.autoAdvance=true
 }
 @Test fun refuseUnknownAndEndBeforeAck(){
  val session=syntheticPushLease()
  val peer=id()
  val call=id()
  val created=Instant.now()
  var state="requested"
  var visible by mutableStateOf(false)
  val gate=CompletableDeferred<Unit>()
  var posted=0;var mounted=0
  fun row()=JSONObject().put("id",call).put("peer_id",peer).put("kind","video")
    .put("created_at",created.toString()).put("deadline",created.plusSeconds(120).toString())
    .put("direction","incoming").put("state",state)
  ui.setContent {MaterialTheme {Column(Modifier.verticalScroll(rememberScrollState())){
   DirectCallPanel(true,session,peer,if(visible)mapOf(peer to "Lab")else emptyMap(),{op,b->
     when(op){
      "call-list"->JSONObject().put("items",JSONArray().put(row()))
      "call-accept"->{check(visible&&b.getString("call_id")==call);posted++;state="accepted";row()}
      "call-end"->{posted++;gate.await();state="ended";row()}
      else->error("unplanned")
     }
   }){DisposableEffect(Unit){mounted++;onDispose{mounted--}};Text("Synthetic panel")}
  }}}
  ui.onNodeWithText("Call requests and history").performClick()
  waitText("Accept request")
  ui.onNodeWithText("Accept request").assertIsNotEnabled()
  ui.runOnIdle {check(mounted==0&&posted==0);visible=true}
  ui.onNodeWithText("Accept request").performScrollTo().performClick()
  waitText("Synthetic panel")
  ui.runOnIdle {check(mounted==1&&posted==1)}
  ui.onNodeWithText("End request").performScrollTo().performClick()
  ui.onNodeWithText("Synthetic panel").assertDoesNotExist()
  ui.runOnIdle {check(mounted==0&&posted==2)}
  gate.complete(Unit)
  waitText("Close requests")
 }
 @Test fun directGrantInterruptedAndWrongPeer(){
  val session=syntheticPushLease()
  val now=Instant.now()
  val call=DirectCall(id(),id(),"incoming","audio","accepted",now,now.plusSeconds(120))
  var asks=0;var stopped=0
  ui.setContent {MaterialTheme {Column {
   DirectMediaSession(true,session,call){
    check(it==call.id)
    if(++asks==1){try{awaitCancellation()}finally{stopped++}}
    JSONObject().put("call_id",call.id).put("kind","audio").put("identity",session.memberId).put("peer_id",id())
   }
  }}}
  val join=ui.onNodeWithText("Join with microphone and camera off")
  join.performClick()
  ui.waitUntil(5000){asks==1}
  ui.activityRule.scenario.moveToState(Lifecycle.State.CREATED)
  ui.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
  ui.waitUntil(5000){stopped==1}
  join.assertIsEnabled().performClick()
  waitText("Call unavailable. Microphone and camera are off.")
  ui.onNodeWithText("Private room open").assertDoesNotExist()
  ui.onNodeWithTag("wm-control-microphone").assertDoesNotExist()
  ui.onNodeWithTag("wm-control-camera").assertDoesNotExist()
  ui.runOnIdle {check(asks==2)}
 }
 @Test fun muteAndRevokeWhileSignalling(){
  var enabled by mutableStateOf(true)
  var active by mutableStateOf(true)
  var request by mutableStateOf(false)
  ui.setContent {CompositionLocalProvider(LocalMeetingMotion provides true){
   MaterialTheme {MediaSwitch("microphone",active,enabled&&!request,{request=true}){Text(if(active)"Mute" else "Unmute")}}
  }}
  val mic=ui.onNodeWithTag("wm-control-microphone")
  mic.assertIsOn().performClick()
  mic.assertIsNotEnabled().assertIsOn()
  ui.runOnIdle {active=false;request=false}
  mic.assertIsEnabled().assertIsOff().performClick()
  ui.runOnIdle {enabled=false;request=false}
  mic.assertIsOff().assertIsNotEnabled()
  ui.runOnIdle {enabled=true}
  mic.assertIsEnabled().assertIsOff()
 }
}