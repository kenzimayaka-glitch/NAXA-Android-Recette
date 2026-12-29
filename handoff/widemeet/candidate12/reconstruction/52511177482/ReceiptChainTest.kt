package cm.naxa.widemeet
import android.os.Build
import android.os.SystemClock
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.*
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.*
import androidx.test.platform.app.InstrumentationRegistry
import cm.naxa.widemeet.auth.*
import java.util.concurrent.atomic.AtomicReference
import java.util.UUID
import org.json.*
import org.junit.*
import kotlinx.coroutines.runBlocking

class ReceiptChainTest {
 @get:Rule val ui=createComposeRule()
 private lateinit var d:JSONObject
 @Before fun checkLab(){
  check(BuildConfig.DEBUG&&BuildConfig.VERSION_CODE==12&&Build.HARDWARE in setOf("ranchu","goldfish"))
  check(BuildConfig.WIDEMEET_AUTH_URL=="https://127.0.0.1:1/functions/v1/widemeet-auth")
  d=JSONObject(InstrumentationRegistry.getInstrumentation().targetContext.assets.open("local_admission.json").bufferedReader().use{it.readText()})
 }
 private fun member():Session{
  val w=Workspace(d.getString("workspace"),"enterprise","Lab","staff",true)
  val now=d.getLong("epoch")
  return Session("WIDEMEET","a".repeat(64),d.getString("member"),UUID.randomUUID().toString(),
   now+300000L,now,System.currentTimeMillis(),SystemClock.elapsedRealtime(),false,w.id,listOf(w))
 }
 @Test fun admissionFromReferenceIssuerThroughPolicyChanges()=runBlocking{
  val s=member()
  val roomId=d.getString("roomId")
  val waits=mutableListOf<Long>()
  val a=MediaReadmission{waits.add(it)}
  val consumed=mutableListOf<String>()
  suspend fun join(k:String){
   val g=d.getJSONObject(k)
   connectAuthorized(s,roomId,a,{true},{body->
    check(body.length()==1&&body.getString("room_id")==roomId)
    g
   }){uri,token->
    check(uri.toString()=="wss://media.invalid"&&token==g.getString("token"))
    check(token !in consumed)
    consumed.add(token)
    ConnectedIdentity("wm-"+roomId,s.memberId,true)
   }
  }
  join("first")
  a.recover({true}){join("reduced")}
  a.recover({true}){join("share")}
  check(waits==listOf(1200L,2400L)&&consumed.size==3)
  val result=runCatching{a.recover({true}){join("first")}}
  check(result.exceptionOrNull() is IllegalArgumentException && consumed.size==3)
  check(waits.last()==4800L)
 }
 @Test fun rtlLobbyLockAdmissionPause(){
  val s=member()
  val state=AtomicReference("waiting")
  val g=RoomGateway("https://127.0.0.1:1/functions/v1/widemeet-auth")
  fun read()=JSONObject(d.getJSONObject(state.get()).toString())
  ui.setContent{
   CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density,2f),
    LocalArabic provides true,LocalLayoutDirection provides LayoutDirection.Rtl,
    LocalMeetingMotion provides false){
    MaterialTheme(colorScheme=darkColorScheme()){
     Column(Modifier.verticalScroll(rememberScrollState())){
      RoomPanelContent(false,g,s,s.workspaces.single(),request={op,body,who->
       check(who==s)
       when(op){
        "contacts"->JSONArray()
        "list"->JSONArray().put(read())
        "read"->{check(body.getString("room_id")==d.getString("roomId"));read()}
        else->error("unexpected action")
       }
      })
     }
    }
   }
  }
  fun waitFor(t:String){ui.waitUntil(15000){ui.onAllNodesWithText(t).fetchSemanticsNodes().isNotEmpty()}}
  fun tap(t:String){waitFor(t);ui.onNodeWithText(t).performScrollTo().performClick()}
  val join="الانضمام إلى المكالمة"
  val request="طلب الانضمام"
  tap("Orbite — مفتوح")
  waitFor("بانتظار المنظّم")
  ui.onNodeWithText(request).assertIsNotEnabled()
  ui.onNodeWithText(join).assertDoesNotExist()
  state.set("blocked")
  tap("تحديث")
  waitFor("رُفض الانضمام")
  ui.onNodeWithText(request).assertIsNotEnabled()
  ui.onNodeWithText(join).assertDoesNotExist()
  state.set("open")
  tap("تحديث")
  waitFor(join)
  ui.onNodeWithText(join).performScrollTo().assertIsDisplayed().assertIsEnabled()
  ui.onNodeWithText(request).assertDoesNotExist()
  state.set("paused")
  tap("تحديث")
  waitFor("متوقف مؤقتًا")
  ui.onNodeWithText(join).assertDoesNotExist()
 }
 @Test fun denominatorChangeDuringMotionKeepsArabicReading(){
  var value by mutableStateOf<Long?>(2L)
  var total by mutableStateOf<Long?>(8L)
  var enabled by mutableStateOf(true)
  val frames=mutableListOf<Float>()
  ui.setContent{
   CompositionLocalProvider(LocalArabic provides true,LocalLayoutDirection provides LayoutDirection.Rtl,
    LocalDensity provides Density(LocalDensity.current.density,2f),
    LocalMeetingMotion provides enabled,LocalFigureFrame provides { frames.add(it) }){
    MaterialTheme(colorScheme=darkColorScheme()){MeetingFigure("Orbite",value,total,false)}
   }
  }
  fun gauge()=ui.onNodeWithContentDescription("Orbite").fetchSemanticsNode().config
  val info=SemanticsProperties.ProgressBarRangeInfo
  val spoken=SemanticsProperties.StateDescription
  check(gauge()[info].current==.25f)
  ui.mainClock.autoAdvance=false
  try{
   ui.runOnIdle{value=6L}
   ui.mainClock.advanceTimeBy(160)
   check(gauge()[info].current==.75f&&frames.last()>.25f&&frames.last()<.75f)
   ui.runOnIdle{total=12L}
   ui.mainClock.advanceTimeBy(32)
   check(gauge()[info].current==.5f&&frames.last()==.5f)
   check(gauge()[spoken]=="\u20666\u2069 من \u206612\u2069")
   ui.runOnIdle{total=null}
   ui.mainClock.advanceTimeBy(32)
   check(!gauge().contains(info)&&gauge()[spoken]=="6")
   ui.runOnIdle{enabled=false;total=10L;value=0L}
   ui.mainClock.advanceTimeBy(32)
   check(gauge()[info].current==0f&&frames.last()==0f)
   ui.runOnIdle{value=null}
   ui.mainClock.advanceTimeBy(32)
   check(!gauge().contains(info)&&gauge()[spoken]=="غير متاح")
  }finally{ui.mainClock.autoAdvance=true}
 }
}