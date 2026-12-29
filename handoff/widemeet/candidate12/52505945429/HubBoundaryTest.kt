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

 @get:Rule val screen=androidx.compose.ui.test.junit4.createAndroidComposeRule<MainActivity>()
 @Test fun onlyInboxThenTaskOnVerifiedRead()=isolate{a->
  val activity=screen.activity
  val alias=app.packageManager.getActivityInfo(android.content.ComponentName(app,NoticeEntry),0)
  check(!alias.exported&&alias.targetActivity==MainActivity::class.java.name)
  check(BuildConfig.VERSION_CODE==12&&BuildConfig.VERSION_NAME=="0.1.11")
  val user=mutableStateOf(a)
  val delivery=id(1)
  val key="task:"+UUID.randomUUID()
  val nav=WideMeetNavigator()
  val list=AtomicInteger()
  val writes=AtomicInteger()
  val inbox=AtomicInteger()
  val dest=AtomicInteger()
  val approved=java.util.concurrent.atomic.AtomicBoolean()
  val b=syntheticPushLease().copy(deviceId=a.deviceId,accessToken="b".repeat(48))
  screen.runOnUiThread{
   activity.setContent{
    MaterialTheme{
     ObserveNoticeActions(activity,user.value,nav){inbox.incrementAndGet()}
     if(nav.stacks[nav.selected].last()==NoticeBoxRoute){
      ScopedNoticeInbox(false,user.value,{op,data,s->
       check(s==b&&op=="notices")
       if(data.has("read")){
        check(data.getString("read")==key&&key!=delivery)
        writes.incrementAndGet()
        JSONObject().put("read",true)
       }else{
        list.incrementAndGet()
        val items=JSONArray()
        if(writes.get()==0||approved.get()){
         val row=JSONObject().put("kind","task_assigned").put("k",key).put("title","Synthetic task")
         if(approved.get()&&writes.get()==2)row.put("read_at","2026-12-29")
         items.put(row)
        }
        JSONObject().put("items",items)
       }
      }){kind->
       check(kind=="task_assigned"&&writes.get()==2&&list.get()==4)
       followConfirmedNotice(nav,false,kind)
       dest.incrementAndGet()
      }
     }
    }
   }
  }
  screen.waitForIdle()
  check(bindWideMeetNotices(app,a,pushEpoch()))
  inject(0,p.getLong("since",0))
  val old=inspect(0).contentIntent
  val epoch=pushEpoch()
  reconcileWideMeetNoticeLease(app,b)
  waitUntil{notices().isEmpty()}
  screen.runOnUiThread{user.value=b}
  screen.waitForIdle()
  check(!bindWideMeetNotices(app,a,epoch))
  check(bindWideMeetNotices(app,b,pushEpoch()))
  val ts=p.getLong("since",0)
  inject(1,ts)
  val fresh=inspect(1).contentIntent
  check(old!=fresh)
  check(runCatching{old.send()}.exceptionOrNull() is PendingIntent.CanceledException)
  check(inbox.get()==0&&writes.get()==0&&list.get()==0&&dest.get()==0)
  screen.runOnUiThread{fresh.send(activity,0,null)}
  screen.waitUntil(9000){inbox.get()==1&&list.get()==1}
  screen.waitForIdle()
  check(writes.get()==0&&dest.get()==0&&nav.stacks[nav.selected].last()==NoticeBoxRoute)
  check(runCatching{fresh.send()}.exceptionOrNull() is PendingIntent.CanceledException)
  manager.cancel(delivery,1);waitUntil{notices().isEmpty()}
  inject(1,ts);quiet()
  screen.onNodeWithText("Ouvrir").performClick()
  screen.waitUntil(6500){list.get()==2}
  screen.waitForIdle()
  check(writes.get()==1&&dest.get()==0&&nav.stacks[nav.selected].last()==NoticeBoxRoute)
  // A subsequent explicit refresh must give back an unread item; simulated server grants access again.
  screen.runOnUiThread{approved.set(true)}
  screen.onNodeWithText("Actualiser").performClick()
  screen.waitUntil(6500){list.get()==3}
  screen.waitForIdle()
  screen.onNodeWithText("Ouvrir").performClick()
  screen.waitUntil(6500){dest.get()==1}
  check(inbox.get()==1&&writes.get()==2&&list.get()==4&&nav.stacks[nav.selected].last()=="Décisions et tâches")
  screen.runOnUiThread{nav.back()}
  screen.waitForIdle()
  check(nav.stacks[nav.selected].last()==NoticeBoxRoute)
  check(runCatching{fresh.send()}.exceptionOrNull() is PendingIntent.CanceledException)
  check(writes.get()==2&&dest.get()==1)
 }
 @Test fun withdrawalCancelsActionAndDuplicate()=isolate{s->
  check(bindWideMeetNotices(app,s,pushEpoch()))
  val ts=p.getLong("since",0)
  inject(2,ts)
  val pi=inspect(2).contentIntent
  clearWideMeetNotices(app,s)
  waitUntil{notices().isEmpty()}
  check(runCatching{pi.send()}.exceptionOrNull() is PendingIntent.CanceledException)
  check(bindWideMeetNotices(app,s,pushEpoch()))
  inject(2,p.getLong("since",0));quiet()
  check(!consumeNoticeAction(app,UUID.randomUUID().toString(),s))
 }
}
