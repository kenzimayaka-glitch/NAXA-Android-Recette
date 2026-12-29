package cm.naxa.widemeet

import android.os.*
import androidx.activity.ComponentActivity
import androidx.activity.compose.PredictiveBackHandler
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.*
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import kotlinx.coroutines.flow.collect
import org.junit.*
import kotlin.math.*

@OptIn(ExperimentalMaterial3Api::class)
class ShapeBoundaryTest {
 @get:Rule val ui=createAndroidComposeRule<ComponentActivity>()
 private val device get()=UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
 private fun metric(code:Int,vararg x:Number){
  android.util.Log.i("WMDELTA","WM_METRIC "+code+" "+x.joinToString(" "){it.toInt().toString()})
 }
 private val dp get()=ui.activity.resources.displayMetrics.density
 @Before fun isolated(){
  check(BuildConfig.WIDEMEET_AUTH_URL=="https://127.0.0.1:1/functions/v1/widemeet-auth")
  check(Build.HARDWARE in setOf("ranchu","goldfish"))
  // Only an empty Compose test host. Never sample a protected activity.
  check(ui.activity.window.attributes.flags and android.view.WindowManager.LayoutParams.FLAG_SECURE==0)
 }
 private fun mount(block:@Composable ()->Unit){
  val scheme=lightColorScheme(primary=Color.Black,onSurface=Color.Black,primaryContainer=Color.White,
    onPrimaryContainer=Color.Black,surface=Color.White,outline=Color.White)
  ui.setContent{
   MaterialTheme(colorScheme=scheme){
    CompositionLocalProvider(LocalMeetingMotion provides true, LocalRippleConfiguration provides null){
     Column(Modifier.fillMaxSize().background(Color.White).padding(28.dp)){block()}
    }
   }
  }
  ui.waitForIdle()
 }
 private fun shape(tag:String,offset:Float=0f,limit:Float=.4f):Pair<Float,Float>{
  val p=ui.onNodeWithTag(tag).captureToImage().toPixelMap()
  val row=(p.height/2f+offset*dp).roundToInt().coerceIn(0,p.height-1)
  var count=0;var sum=0L
  for(x in 0 until p.width)if(p[x,row].red<limit){count++;sum+=x}
  return (if(count>0)sum.toFloat()/count/dp else -1f) to (count/dp)
 }
 @Test fun switchGeometryReversesAndSettles(){
  val state=mutableStateOf(false)
  mount{MediaSwitch("test",state.value,true,{}){}}
  val tag="wm-control-test"
  ui.mainClock.autoAdvance=false
  try{
   val start=shape(tag)
   ui.runOnUiThread{state.value=true}
   ui.mainClock.advanceTimeBy(144)
   val mid=shape(tag)
   ui.mainClock.advanceTimeBy(320)
   val end=shape(tag)
   ui.runOnUiThread{state.value=false}
   ui.mainClock.advanceTimeBy(144)
   val returning=shape(tag)
   ui.mainClock.advanceTimeBy(320)
   val rest=shape(tag)
   metric(2,start.first*10,mid.first*10,end.first*10,returning.first*10,rest.first*10,
     start.second*10,mid.second*10,end.second*10)
   check(start.first<mid.first && mid.first<end.first && end.first>returning.first && returning.first>rest.first)
   check(mid.second>start.second+1f && abs(start.second-end.second)<1f && abs(start.first-rest.first)<1f)
  }finally{ui.mainClock.autoAdvance=true}
 }
 @Test fun holdFillMirrorsAndClearsOnCancel(){
  val rtl=mutableStateOf(false)
  var reviews=0
  mount{CompositionLocalProvider(LocalLayoutDirection provides if(rtl.value)LayoutDirection.Rtl else LayoutDirection.Ltr){
    ResetReview("Review",true){reviews++}
  }}
  val tag="wm-reset-review"
  val button=ui.onNodeWithTag(tag)
  ui.mainClock.autoAdvance=false
  try{
   for(reverse in listOf(false,true)){
    ui.runOnUiThread{rtl.value=reverse}
    ui.mainClock.advanceTimeBy(96)
    val width=button.fetchSemanticsNode().size.width/dp
    button.performTouchInput{down(center)}
    ui.mainClock.advanceTimeBy(400)
    val a=shape(tag,-17f,.94f)
    ui.mainClock.advanceTimeBy(420)
    val b=shape(tag,-17f,.94f)
    button.performTouchInput{cancel()}
    ui.mainClock.advanceTimeBy(150)
    val c=shape(tag,-17f,.94f)
    metric(if(reverse)81 else 80,width*10,a.first*10,a.second*10,b.first*10,b.second*10,c.second*10,reviews)
    check(a.second>0 && b.second>a.second && b.second<width && c.second<1f)
    check(if(reverse)b.first<a.first else b.first>a.first)
    check(reviews==0)
   }
  }finally{ui.mainClock.autoAdvance=true}
 }
 @Test fun movingThumbTiltsThenReturns(){
  val current=mutableStateOf("0.75")
  mount{PlaybackRateControl("Speed",current.value,true,false){current.value=it}}
  val tag="wm-playback-rate"
  val slider=ui.onNodeWithTag(tag)
  fun skew():Float{
    val top=shape(tag,-9.5f)
    val bottom=shape(tag,9.5f)
    check(top.second>0f && bottom.second>0f)
    return top.first-bottom.first
  }
  ui.mainClock.autoAdvance=false
  try{
   val idle=skew()
   slider.performTouchInput{
    down(Offset(width*.04f,center.y))
    moveTo(Offset(width*.21f,center.y),32)
    moveTo(Offset(width*.66f,center.y),24)
   }
   ui.mainClock.advanceTimeBy(160)
   val moving=skew()
   slider.performTouchInput{up()}
   ui.mainClock.advanceTimeBy(850)
   val rest=skew()
   metric(10,idle*10,moving*10,rest*10)
   check(abs(idle)<1f && abs(moving)>1.5f && abs(rest)<1f)
  }finally{ui.mainClock.autoAdvance=true}
 }
 @Test fun systemEdgesRemainBackAndInnerDragIsLocal(){
  check(Build.VERSION.SDK_INT>=35)
  val rate=mutableStateOf("0.75")
  var frames=0
  var backs=0
  ui.runOnUiThread{ui.activity.enableEdgeToEdge()}
  ui.setContent{
   MaterialTheme{
    PredictiveBackHandler { flow->flow.collect{frames++};backs++ }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl){
     Column(Modifier.fillMaxSize().padding(16.dp),verticalArrangement=Arrangement.Center){
      Card(Modifier.fillMaxWidth()){
       Column(Modifier.padding(12.dp)){PlaybackRateControl("السرعة",rate.value,true,true){rate.value=it}}
      }
     }
    }
   }
  }
  ui.waitForIdle()
  val decor=ui.activity.window.decorView
  val sys=ui.runOnUiThread{checkNotNull(ViewCompat.getRootWindowInsets(decor)).getInsets(WindowInsetsCompat.Type.systemGestures())}
  val box=ui.onNodeWithTag("wm-playback-rate").fetchSemanticsNode().boundsInWindow
  val w=device.displayWidth
  val y=box.center.y.roundToInt()
  metric(100,sys.left,sys.right,box.left,w-box.right,w)
  check(sys.left>0&&sys.right>0)
  check(ui.runOnUiThread{decor.systemGestureExclusionRects.isEmpty()})
  for(i in 1..2){
   val from=if(i==1)1 else w-2
   val to=if(i==1)w/3 else w*2/3
   device.swipe(from,y,to,y,32)
   ui.waitUntil(6500){backs==i}
   ui.waitForIdle()
   check(rate.value=="0.75")
  }
  device.swipe((box.right-12*dp).toInt(),y,(box.left+12*dp).toInt(),y,65)
  ui.waitForIdle()
  metric(101,backs,frames,(rate.value.toFloat()*100).roundToInt())
  check(backs==2 && frames>0 && rate.value=="1.5")
 }
}
