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
 @Test fun blockedBeforeOptIn()=isolate{s->
  check(Build.VERSION.SDK_INT>=33&&app.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)
  check(!bindWideMeetNotices(app,s,pushEpoch()))
  inject(0,s.serverNow);quiet()
 }
 @Test fun noticeIsolationAndLegacyReplayProbe()=isolate{s->
  check(bindWideMeetNotices(app,s,pushEpoch()))
  val sent=p.getLong("since",0);check(sent>0)
  inject(0,sent,"fixture-foreign");quiet()
  inject(0,sent)
  val old=inspect(0).contentIntent
  val prior=pushEpoch()
  val b=syntheticPushLease()
  reconcileWideMeetNoticeLease(app,b)
  waitUntil{notices().isEmpty()}
  check(!bindWideMeetNotices(app,s,prior))
  check(bindWideMeetNotices(app,b,pushEpoch()))
  val later=p.getLong("since",0);check(later>sent)
  inject(0,sent);quiet()
  inject(1,later)
  val next=inspect(1).contentIntent
  manager.cancel(id(1),1);waitUntil{notices().isEmpty()}
  inject(1,later)
  SystemClock.sleep(750)
  val duplicate=notices().any{it.tag==id(1)}
  android.util.Log.i("WMDELTA","WM_METRIC 404 "+(if(old==next)1 else 0)+" "+(if(duplicate)1 else 0))
  clearWideMeetNotices(app,b);waitUntil{notices().isEmpty()}
  inject(1,later);quiet()
 }
}

class HubInboxTest {
 @get:Rule val ui=createComposeRule()
 @Test fun openOnlyAfterScopedMinutesReceipt(){
  val app=InstrumentationRegistry.getInstrumentation().targetContext
  check(BuildConfig.DEBUG && Build.HARDWARE in setOf("ranchu","goldfish"))
  val x=packets(app).getJSONObject(2)
  val raw=x.getJSONObject("envelope").getJSONObject("data").getString("notification_id")
  val key=x.getString("key")
  check(key!=raw&&x.getString("kind")=="minutes_published"&&x.getString("route")=="inbox")
  val member=syntheticPushLease()
  var seen=false
  val reads=AtomicInteger()
  val opened=AtomicInteger()
  ui.setContent{MaterialTheme{
   val nav=rememberWideMeetNavigation(true)
   ScopedNoticeInbox(false,member,{action,data,s->
    check(s==member&&action=="notices")
    if(data.has("read")){
     check(!seen&&data.getString("read")==key)
     seen=true;JSONObject().put("read",true)
    }else{
     reads.incrementAndGet()
     val item=JSONObject().put("k",key).put("kind",x.getString("kind")).put("title","Synthetic minutes")
     if(seen)item.put("read_at","2026-12-29")
     JSONObject().put("items",JSONArray().put(item))
    }
   }){kind->
    check(kind=="minutes_published"&&seen&&reads.get()==2)
    nav.select(3,true)
    check(nav.selected==3);opened.incrementAndGet()
   }
  }}
  ui.waitUntil(10000){ui.onAllNodesWithText("Ouvrir").fetchSemanticsNodes().size==1}
  check(opened.get()==0)
  ui.onNodeWithText("Ouvrir").performClick()
  ui.waitUntil(7000){opened.get()==1}
  check(seen&&reads.get()==2)
 }
}
