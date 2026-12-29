package cm.naxa.widemeet
import android.app.UiAutomation
import android.os.*
import android.view.accessibility.*
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Test
import android.util.Log
class ReaderWideTest{
 @Test fun french(){probe(0)}
 @Test fun english(){probe(1)}
 @Test fun arabic(){probe(2)}
 private fun probe(lang:Int){
  val ins=InstrumentationRegistry.getInstrumentation()
  check(Build.VERSION.SDK_INT==35 && Build.HARDWARE in setOf("ranchu","goldfish"))
  check(BuildConfig.WIDEMEET_AUTH_URL=="https://127.0.0.1:1/functions/v1/widemeet-auth")
  val ctx=ins.targetContext
  val prefs=ctx.getSharedPreferences("widemeet.appearance.v1",0)
  check(prefs.edit().putBoolean("arabic",lang==2).putBoolean("english",lang==1).putBoolean("dark",false).putBoolean("motion",true).commit())
  val labels=listOf("Mode nuit","Mode clair","Dark mode","Light mode","الوضع الداكن","الوضع الفاتح","Langue","Language","اللغة")
  val ui=ins.getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)
  fun step(n:Int)=Log.i("WmLabStep","WM_STEP_"+lang+"_"+n)
  fun count(k:Int):Int{
    val fd=ui.executeShellCommand("logcat -d -v raw -s WmLabCode:I")
    return ParcelFileDescriptor.AutoCloseInputStream(fd).bufferedReader().useLines {seq->seq.count{it.trim()=="WM_WORD_"+k}}
  }
  fun find(n:AccessibilityNodeInfo?,k:Int):AccessibilityNodeInfo? {
    if(n==null)return null
    if(n.packageName?.toString()=="cm.naxa.widemeet"&&n.isVisibleToUser && n.contentDescription?.toString()==labels[k])return n
    for(i in 0 until n.childCount){val a=find(n.getChild(i),k);if(a!=null)return a}
    return null
  }
  fun seek(k:Int):AccessibilityNodeInfo{
    repeat(90){find(ui.rootInActiveWindow,k)?.let{return it};SystemClock.sleep(110)}
    error("absent")
  }
  fun focus(k:Int) {
    val n=seek(k)
    step(50+k)
    if(n.isAccessibilityFocused){
      check(n.performAction(AccessibilityNodeInfo.ACTION_CLEAR_ACCESSIBILITY_FOCUS))
      SystemClock.sleep(350)
    }
    val before=count(k)
    check(seek(k).performAction(AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS))
    repeat(45){
      SystemClock.sleep(135)
      val focused=find(ui.rootInActiveWindow,k)?.let{it.refresh() && it.isAccessibilityFocused}==true
      if(focused&&it==1)step(70+k)
      if(focused&&count(k)>before){step(20+k);return}
    }
    error("focus or label missing")
  }
  step(1)
  ActivityScenario.launch(MainActivity::class.java).use {scenario->
    scenario.onActivity {a->
     check(a.resources.configuration.fontScale>=1.99f)
     val m=a.getSystemService(AccessibilityManager::class.java)
     check(m.isEnabled && m.isTouchExplorationEnabled)
     check(!StartTicket.allowed(a))
     check(a.launchTicket?.active!=true)
     check(a.window.attributes.flags and android.view.WindowManager.LayoutParams.FLAG_SECURE!=0)
    }
    step(2)
    val dark=lang*2
    val language=6+lang
    seek(dark);SystemClock.sleep(1150)
    seek(language).performAction(AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS)
    SystemClock.sleep(1000)
    focus(dark)
    check(seek(dark).performAction(AccessibilityNodeInfo.ACTION_CLICK))
    step(3)
    seek(dark+1)
    focus(language)
    focus(dark+1)
    check(prefs.getBoolean("dark",false))
    check(seek(dark+1).performAction(AccessibilityNodeInfo.ACTION_CLICK))
    seek(dark)
    step(4)
  }
 }
}