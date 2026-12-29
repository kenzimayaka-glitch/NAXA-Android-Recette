package cm.naxa.widemeet
import android.Manifest
import android.app.*
import android.content.*
import android.content.pm.PackageManager
import android.os.*
import cm.naxa.widemeet.auth.*
import com.google.firebase.messaging.RemoteMessage
import java.util.UUID

/** One isolated process posts the local fixture, never the production application. */
class ColdSeed:Activity(){
 override fun onCreate(state:Bundle?){
  super.onCreate(state)
  window.addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
  check(BuildConfig.DEBUG && Build.HARDWARE in setOf("ranchu","goldfish"))
  check(BuildConfig.WIDEMEET_AUTH_URL=="https://127.0.0.1:1/functions/v1/widemeet-auth")
  if(Build.VERSION.SDK_INT>=33)check(checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)==PackageManager.PERMISSION_GRANTED)
  val app=applicationContext
  val w=Workspace(UUID.randomUUID().toString(),"enterprise","Local","staff",true)
  val now=System.currentTimeMillis()
  val s=Session("WIDEMEET","z".repeat(48),UUID.randomUUID().toString(),UUID.randomUUID().toString(),
    now+300000L,now,now,SystemClock.elapsedRealtime(),false,w.id,listOf(w))
  check(bindWideMeetNotices(app,s,pushEpoch()))
  val ts=getSharedPreferences("wm-push-consent",MODE_PRIVATE).getLong("since",0L)
  check(ts>0)
  val service=WideMeetMessagingService()
  ContextWrapper::class.java.getDeclaredMethod("attachBaseContext",Context::class.java).apply{
   isAccessible=true;invoke(service,app)
  }
  val packet=org.json.JSONArray(assets.open("receipts.json").bufferedReader().use{it.readText()}).getJSONObject(2).getJSONObject("envelope")
  val id=packet.getJSONObject("data").getString("notification_id")
  check(getSharedPreferences("test-hub-grant",MODE_PRIVATE).edit().clear().commit())
  LabReceipt.grant(app,id)
  service.onMessageReceived(RemoteMessage.Builder("local@example.invalid")
   .addData("from",BuildConfig.WM_FIREBASE_SENDER_ID).addData("google.sent_time",ts.toString())
   .setTtl(packet.getInt("ttl")).addData("app_id",packet.getJSONObject("data").getString("app_id")).addData("notification_id",id).build())
  Handler(Looper.getMainLooper()).postDelayed({
    val n=getSystemService(NotificationManager::class.java).activeNotifications.single().notification
    if(Build.VERSION.SDK_INT>=31) check(n.contentIntent.isImmutable)
    check(n.smallIcon.resId==android.R.drawable.ic_dialog_info && n.visibility==Notification.VISIBILITY_PRIVATE)
    check(!n.extras.toString().contains(id))
    check(!n.extras.toString().contains("PRIVATE-LAB"))
    finishAndRemoveTask()
    if(Build.VERSION.SDK_INT==26) Handler(Looper.getMainLooper()).postDelayed({
      val self=android.os.Process.myPid()
      val name=java.io.File("/proc/self/cmdline").readText().substringBefore('\u0000')
      check(name==packageName+":noticeLab")
      android.os.Process.killProcess(self)
    },550)
  },1200)
 }
}
