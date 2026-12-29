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
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import android.app.PendingIntent
import java.util.concurrent.atomic.AtomicInteger

private fun packets(c:Context)=JSONArray(c.assets.open("receipts.json").bufferedReader().use{it.readText()})
class MeetingDeliveryTest {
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
  check(data.length()==2 && msg.getInt("ttl")==120)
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
  check(n.visibility==Notification.VISIBILITY_PRIVATE&&n.timeoutAfter in 1..120000L)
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
 private fun fixture()=packets(app).getJSONObject(0)
 private fun syntheticPushLease():Session{
  val d=fixture()
  val w=Workspace(d.getString("workspace"),"enterprise","Synthetic","staff",true)
  val now=System.currentTimeMillis()
  return Session("WIDEMEET","z".repeat(48),d.getString("member"),UUID.randomUUID().toString(),now+300000L,now,now,
        SystemClock.elapsedRealtime(),false,w.id,listOf(w))
 }
 @get:Rule val ui=androidx.compose.ui.test.junit4.createAndroidComposeRule<androidx.activity.ComponentActivity>()
 @Test fun fromMeetingToNotificationAndCaption()=isolate{s->
  check(BuildConfig.VERSION_CODE==14)
  check(app.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)==PackageManager.PERMISSION_GRANTED)
  check(bindWideMeetNotices(app,s,pushEpoch()))
  val stamp=p.getLong("since",0L)
  inject(0,stamp)
  inspect(0)
  val data=fixture().getJSONObject("cue")
  val life=data.getLong("ttl_ms")
  check(data.getString("source_language")=="fr"&&data.getString("language")=="en")
  check(captionLifetime(data,"en",life)==0L)
  check(captionLifetime(data,"en",0L)==life)
  ui.runOnUiThread{ui.activity.window.addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)}
  var language by mutableStateOf("en")
  val activityLifecycle=ui.activity.lifecycle
  ui.setContent{
   MaterialTheme{
    androidx.compose.foundation.layout.Column {
     MeetingCaptionLine(true,language,activityLifecycle){data}
    }
   }
  }
  val text=data.getString("text")
  ui.waitUntil(10000){ui.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()}
  ui.onNodeWithText(text).assertIsDisplayed()
  ui.onNodeWithText(data.getString("original")).assertExists()
  if(data.getBoolean("uncertain"))ui.onNodeWithText("Text needs review.").assertExists()
  ui.runOnIdle{language="off"}
  ui.onNodeWithText(text).assertDoesNotExist()
  check(fixture().getBoolean("revoked"))
  clearWideMeetNotices(app,s)
  waitUntil{notices().isEmpty()}
  inject(0,stamp)
  quiet()
 }
}
