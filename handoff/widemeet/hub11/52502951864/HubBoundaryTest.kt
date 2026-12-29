package cm.naxa.widemeet

import android.Manifest
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.os.Build
import android.os.SystemClock
import androidx.test.platform.app.InstrumentationRegistry
import cm.naxa.widemeet.auth.Session
import cm.naxa.widemeet.auth.Workspace
import com.google.firebase.messaging.RemoteMessage
import org.junit.Test
import java.util.UUID

import org.json.JSONArray
import org.json.JSONObject
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.material3.MaterialTheme
import org.junit.Rule
import java.util.concurrent.atomic.AtomicInteger

private fun packets(c:Context)=JSONArray(c.assets.open("receipts.json").bufferedReader().use{it.readText()})
class HubBoundaryTest {
 private val app=InstrumentationRegistry.getInstrumentation().targetContext
 private val manager=app.getSystemService(NotificationManager::class.java)
 private val p=app.getSharedPreferences("wm-push-consent",Context.MODE_PRIVATE)
 private fun notices()=manager.activeNotifications.filter{it.notification.channelId=="widemeet-notices"}
 private fun waitUntil(block:()->Boolean){
  val stop=SystemClock.elapsedRealtime()+5000
  while(SystemClock.elapsedRealtime()<stop&&!block()) SystemClock.sleep(55)
  check(block())
 }
 private fun isolate(action:(Session)->Unit){
  check(BuildConfig.DEBUG && Build.HARDWARE in setOf("ranchu","goldfish"))
  check(BuildConfig.WIDEMEET_AUTH_URL=="https://127.0.0.1:1/functions/v1/widemeet-auth")
  check(BuildConfig.WIDEMEET_PUSH_ENABLED && BuildConfig.WIDEMEET_NOTICES_ENABLED)
  val s=syntheticPushLease()
  clearWideMeetNotices(app,s)
  waitUntil{notices().isEmpty()}
  try{action(s)}finally{clearWideMeetNotices(app,s);waitUntil{notices().isEmpty()}}
 }
 private fun inject(idx:Int,sent:Long,from:String=BuildConfig.WM_FIREBASE_SENDER_ID){
  val msg=packets(app).getJSONObject(idx).getJSONObject("envelope")
  val data=msg.getJSONObject("data")
  check(data.length()==2 && msg.getInt("ttl")==110)
  val svc=WideMeetMessagingService()
  ContextWrapper::class.java.getDeclaredMethod("attachBaseContext",Context::class.java).apply{isAccessible=true;invoke(svc,app)}
  svc.onMessageReceived(RemoteMessage.Builder("local@example.invalid").addData("from",from)
    .addData("google.sent_time",sent.toString()).setTtl(msg.getInt("ttl"))
    .addData("app_id",data.getString("app_id")).addData("notification_id",data.getString("notification_id")).build())
 }
 private fun quiet(){SystemClock.sleep(400);check(notices().isEmpty())}
 private fun id(i:Int)=packets(app).getJSONObject(i).getJSONObject("envelope").getJSONObject("data").getString("notification_id")
 private fun inspect(i:Int):Notification{
  waitUntil{notices().any{it.tag==id(i)}}
  val n=notices().single().notification
  check(n.visibility==Notification.VISIBILITY_PRIVATE&&n.timeoutAfter in 1..110000L)
  check(n.extras.getCharSequence(Notification.EXTRA_TITLE).toString()=="WideMeet")
  check(n.extras.getCharSequence(Notification.EXTRA_TEXT).toString()=="Nouvelle notification / New notification")
  check(n.smallIcon.resId==android.R.drawable.ic_dialog_info)
  check(app.applicationInfo.icon==R.drawable.widemeet_icon)
  check(app.packageManager.getApplicationLabel(app.applicationInfo).toString()=="WideMeet")
  check(manager.getNotificationChannel(n.channelId).name.toString()=="WideMeet")
  check(n.contentIntent.creatorPackage==app.packageName)
  if(Build.VERSION.SDK_INT>=31)check(n.contentIntent.isImmutable)
  check(!n.extras.toString().contains(id(i))&&!n.extras.toString().contains("minutes:"))
  return n
 }
 @get:Rule val screen=androidx.compose.ui.test.junit4.createAndroidComposeRule<androidx.activity.ComponentActivity>()
 @Test fun oldActionAfterReplacementAndWithdrawal()=isolate{a->
  val s=app.getSharedPreferences("test-hub-grant",Context.MODE_PRIVATE)
  check(s.edit().clear().commit())
  check(bindWideMeetNotices(app,a,pushEpoch()))
  LabReceipt.grant(app,id(0))
  inject(0,p.getLong("since",0))
  val old=inspect(0).contentIntent
  val b=syntheticPushLease()
  reconcileWideMeetNoticeLease(app,b)
  waitUntil{notices().isEmpty()}
  check(bindWideMeetNotices(app,b,pushEpoch()))
  LabReceipt.grant(app,id(1))
  val ts=p.getLong("since",0)
  inject(1,ts)
  val fresh=inspect(1).contentIntent
  check(old!=fresh)
  fun send(pi:android.app.PendingIntent){
   screen.runOnUiThread{pi.send(screen.activity,0,null)}
  }
  send(old)
  waitUntil{s.getInt("denied",0)==1}
  check(!s.contains("listed")&&!s.contains("opened"))
  waitUntil{screen.activity.hasWindowFocus()}
  manager.cancel(id(1),1)
  waitUntil{notices().isEmpty()}
  inject(1,ts);quiet()
  send(fresh)
  waitUntil{s.getString("listed",null)==id(1)}
  check(s.getInt("opened",0)==1&&!s.contains("handle"))
  check(runCatching{fresh.send()}.exceptionOrNull() is android.app.PendingIntent.CanceledException)
  androidx.test.uiautomator.UiDevice.getInstance(InstrumentationRegistry.getInstrumentation()).pressBack()
  waitUntil{screen.activity.hasWindowFocus()}
  check(s.getInt("opened",0)==1)
  LabReceipt.grant(app,id(2))
  inject(2,ts)
  val revoked=inspect(2).contentIntent
  LabReceipt.revoke(app,true)
  clearWideMeetNotices(app,b)
  waitUntil{notices().isEmpty()}
  send(revoked)
  waitUntil{s.getInt("denied",0)==2}
  check(s.getInt("opened",0)==1&&s.getString("listed",null)==id(1))
  check(s.edit().clear().commit())
 }
}
