package cm.naxa.widemeet
import android.app.*
import android.os.*
import android.view.WindowManager

class ColdObserver:Application(),Application.ActivityLifecycleCallbacks {
 override fun onCreate(){
  super.onCreate()
  check(BuildConfig.DEBUG&&Build.HARDWARE in setOf("ranchu","goldfish"))
  check(BuildConfig.WIDEMEET_AUTH_URL=="https://127.0.0.1:1/functions/v1/widemeet-auth")
  registerActivityLifecycleCallbacks(this)
 }
 override fun onActivityResumed(a:Activity){
  if(a.javaClass!=MainActivity::class.java)return
  val i=a.intent
  check(i.component?.className==NoticeEntry && i.data==null && i.action?.length==36)
  check((a.window.attributes.flags and WindowManager.LayoutParams.FLAG_SECURE)!=0)
  check(getSharedPreferences("observer",MODE_PRIVATE).edit().putBoolean("target",true)
   .putInt("pid",android.os.Process.myPid()).commit())
 }
 override fun onActivityCreated(a:Activity,b:Bundle?){}
 override fun onActivityPaused(a:Activity){}
 override fun onActivityStopped(a:Activity){}
 override fun onActivityStarted(a:Activity){}
 override fun onActivitySaveInstanceState(a:Activity,b:Bundle){}
 override fun onActivityDestroyed(a:Activity){}
}
