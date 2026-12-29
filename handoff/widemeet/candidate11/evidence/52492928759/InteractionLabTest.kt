package cm.naxa.widemeet

import android.os.Build
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.*
import org.junit.*

class InteractionLabTest {
 @get:Rule val ui=createAndroidComposeRule<ComponentActivity>()
 @Before fun lab(){
  check(Build.HARDWARE in setOf("ranchu","goldfish"))
  check(BuildConfig.WIDEMEET_AUTH_URL=="https://127.0.0.1:1/functions/v1/widemeet-auth")
 }
 @Test fun onlyConfirmedToggleChangesAndRoleRemainsStable(){
  val confirmed=mutableStateOf(false)
  val busy=mutableStateOf(false)
  val rtl=mutableStateOf(false)
  var requests=0
  ui.setContent{MaterialTheme{CompositionLocalProvider(LocalMeetingMotion provides !rtl.value,
    LocalLayoutDirection provides if(rtl.value)LayoutDirection.Rtl else LayoutDirection.Ltr){
    MediaSwitch("microphone",confirmed.value,!busy.value,{requests++;busy.value=true}){Text("Mic")}
  }}}
  val button=ui.onNodeWithTag("wm-control-microphone")
  button.assertIsOff().assertHeightIsAtLeast(48.dp).performClick()
  button.assertIsNotEnabled().assertIsOff()
  ui.runOnIdle{busy.value=false}
  button.assertIsOff().performClick()
  ui.runOnIdle{busy.value=false;confirmed.value=true}
  button.assertIsOn()
  check(requests==2)
  ui.runOnIdle{rtl.value=true;confirmed.value=false;busy.value=true}
  button.assertIsNotEnabled().assertIsOff()
  check(button.fetchSemanticsNode().config[SemanticsProperties.Role]==androidx.compose.ui.semantics.Role.Switch)
 }
 @Test fun rateStepsAccessibleInRtlAndReducedMotion(){
  val rate=mutableStateOf("1")
  val editable=mutableStateOf(true)
  ui.setContent{MaterialTheme{
   val d=LocalDensity.current
   val input=LocalInputModeManager.current
   SideEffect{input.requestInputMode(InputMode.Keyboard)}
   CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl,LocalMeetingMotion provides false,LocalDensity provides Density(d.density,2f)){
    Column { PlaybackRateControl("سرعة التشغيل",rate.value,editable.value,true){rate.value=it} }
   }
  }}
  val slider=ui.onNodeWithTag("wm-playback-rate")
  fun select(v:Float){slider.performSemanticsAction(SemanticsActions.SetProgress){check(it(v))};ui.waitForIdle()}
  select(3f);check(rate.value=="1.5")
  select(0f);check(rate.value=="0.75")
  slider.performTouchInput{
   swipe(androidx.compose.ui.geometry.Offset(width*.94f,center.y),androidx.compose.ui.geometry.Offset(width*.06f,center.y),550)
  }
  ui.waitForIdle()
  Assert.assertEquals(3,listOf("0.75","1","1.25","1.5").indexOf(rate.value))
  val box=ui.onNodeWithText("\u20661.5×\u2069")
  box.performClick()
  ui.onNodeWithText("\u20661.25×\u2069").performClick()
  ui.waitForIdle()
  check(rate.value=="1.25")
  ui.onNodeWithText("\u20661.25×\u2069").assertIsFocused()
  ui.runOnIdle{editable.value=false}
  slider.assertIsNotEnabled()
 }
 @Test fun resetHoldCancelsOrOpensOnlyReview(){
  var reviews=0
  ui.setContent{MaterialTheme{ResetReview("Review",true){reviews++}}}
  val reset=ui.onNodeWithTag("wm-reset-review")
  ui.mainClock.autoAdvance=false
  try{
   reset.performTouchInput{down(center)}
   ui.mainClock.advanceTimeBy(700)
   reset.performTouchInput{up()}
   ui.mainClock.advanceTimeBy(100)
   check(reviews==0)
   reset.performTouchInput{down(center)}
   ui.mainClock.advanceTimeBy(1150)
   check(reviews==0)
   ui.mainClock.advanceTimeBy(400)
   check(reviews==1)
   reset.performTouchInput{up()}
   ui.mainClock.advanceTimeBy(120)
   check(reviews==1)
  }finally{ui.mainClock.autoAdvance=true}
  reset.performSemanticsAction(SemanticsActions.OnClick){check(it())}
  check(reviews==2)
 }
 @Test fun guideReturnsToExactPositionAfterReverseGesture(){
  val page=mutableIntStateOf(0)
  ui.setContent{MaterialTheme{
   val d=LocalDensity.current
   CompositionLocalProvider(LocalDensity provides Density(d.density,2f)){
    WideMeetTour(page.intValue,listOf("First","Next page","Chat","File","End"),true,true,
      {page.intValue=it},{error("closed")},{error("completed")})
   }
  }}
  val host=ui.onNodeWithTag("wm-tour-swipe")
  fun position()=host.fetchSemanticsNode().config[SemanticsProperties.VerticalScrollAxisRange].value()
  ui.onNodeWithTag("wm-tour-close").performScrollTo()
  ui.waitForIdle()
  val previous=position()
  check(previous>0f)
  host.performTouchInput{swipeLeft(startX=width*.90f,endX=width*.10f)}
  ui.waitForIdle()
  check(page.intValue==1 && position()==0f)
  host.performTouchInput{swipeRight(startX=width*.10f,endX=width*.90f)}
  ui.waitForIdle()
  check(page.intValue==0 && kotlin.math.abs(position()-previous)<=1f)
 }

  fun commonDenominatorAndExhaustivePartition(){
  val sample=org.json.JSONObject().put("total",5).put("scheduled",1).put("open",2).put("paused",0).put("ended",1).put("cancelled",1)
   .put("by_organizer",org.json.JSONArray().put(org.json.JSONObject().put("organizer","A").put("meetings",2)).put(org.json.JSONObject().put("organizer","B").put("meetings",3)))
  check(meetingPartition(sample)==listOf(1L,2L,0L,1L,1L))
  fun changed()=org.json.JSONObject(sample.toString())
  for(v in listOf(changed().put("total",0),changed().put("open",1),changed().put("ended",2),changed().put("open",-1),changed().put("paused",org.json.JSONObject.NULL)))check(meetingPartition(v)==null)
  val payload=mutableStateOf(sample)
  ui.setContent{MaterialTheme{Column{
   MeetingDistribution(payload.value,true)
   MeetingBreakdown(payload.value,"by_organizer","organizer",true)
  }}}
  val bar=ui.onNodeWithContentDescription("Meeting breakdown")
  check(bar.fetchSemanticsNode().config[SemanticsProperties.StateDescription]=="5 · Scheduled 1 · Open 2 · Paused 0 · Ended 1 · Cancelled 1")
  fun value(name:String)=ui.onNodeWithContentDescription(name+" · meetings").fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo].current
  check(value("A")==.4f&&value("B")==.6f)
  ui.runOnIdle{payload.value=changed().put("paused",org.json.JSONObject.NULL)}
  bar.assertDoesNotExist()
  check(value("A")==.4f)
 }
}
