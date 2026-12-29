package cm.naxa.widemeet
import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.SystemClock
import androidx.core.content.ContextCompat
private val pushLock=Any()
private val pushGeneration=java.util.concurrent.atomic.AtomicLong()
private const val Channel="widemeet-notices"
private fun prefs(context:Context)=context.getSharedPreferences("wm-push-consent",Context.MODE_PRIVATE)
private fun noticesAllowed(c:Context):Boolean {
 val manager=c.getSystemService(NotificationManager::class.java)
 return permission(c)&&manager.areNotificationsEnabled()&&
  manager.getNotificationChannel(Channel)?.importance!=NotificationManager.IMPORTANCE_NONE
}
private fun permission(context:Context)=Build.VERSION.SDK_INT<33||ContextCompat.checkSelfPermission(context,Manifest.permission.POST_NOTIFICATIONS)==PackageManager.PERMISSION_GRANTED
private fun channel(context:Context){context.getSystemService(NotificationManager::class.java).createNotificationChannel(NotificationChannel(Channel,"WideMeet",NotificationManager.IMPORTANCE_DEFAULT))}
private fun drainNotices(context:Context) {
 pushGeneration.incrementAndGet()
 // Dedicated preference file. Carry no consent into a different account.
 prefs(context).edit().clear().putBoolean("device-enabled",false).commit()
 val manager=context.getSystemService(NotificationManager::class.java)
 manager.activeNotifications.filter { it.notification.channelId==Channel }.forEach {
  manager.cancel(it.tag,it.id)
 }
}
private fun remainingLease(context:Context,sent:Long,ttl:Int):Long {
 val p=prefs(context)
 if(!p.getBoolean("device-enabled",false)||sent<=0||ttl !in 1..120)return 0
 val bound=p.getString("bound",null)?:return 0
 if(!bound.startsWith("v2:")||!p.getBoolean(bound,false))return 0
 val server=p.getLong("server",0L)
 val expires=p.getLong("expires",0L)
 val since=p.getLong("since",0L)
 val observed=p.getLong("mono",-1L)
 val wall=p.getLong("wall",-1L)
 val elapsed=SystemClock.elapsedRealtime()-observed
 val delta=System.currentTimeMillis()-wall
 if(server<=0L||since<=0L||wall<0L||observed<0L||elapsed<0L||expires<=server||
    expires-server>1800000L||elapsed>=expires-server||delta<elapsed-5000L||delta-5000L>elapsed)return 0
 val now=server+elapsed
 if(sent<since||sent>now)return 0
 return minOf(expires-now,ttl*1000L-(now-sent))
}

internal fun postPrivateNotice(context:Context,data:Map<String,String>,sent:Long,ttl:Int) {
 synchronized(pushLock){
  if(!noticesAllowed(context)){
   if(prefs(context).getBoolean("device-enabled",false))drainNotices(context)
   return
  }
  if(data["app_id"]!="WIDEMEET")return
  val remaining=remainingLease(context,sent,ttl)
  if(remaining<=0)return
  val id=data["notification_id"]?:return
  if(!id.matches(Regex("^[0-9a-f]{8}(?:-[0-9a-f]{4}){3}-[0-9a-f]{12}$")))return
  channel(context)
  val intent=PendingIntent.getActivity(context,0,Intent(context,MainActivity::class.java)
   .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
  val n=Notification.Builder(context,Channel).setSmallIcon(android.R.drawable.ic_dialog_info)
   .setContentTitle("WideMeet").setContentText(if(context.getSharedPreferences("widemeet.appearance.v1",Context.MODE_PRIVATE).getBoolean("arabic",false))"إشعار جديد" else "Nouvelle notification / New notification")
   .setTimeoutAfter(remaining)
   .setContentIntent(intent).setAutoCancel(true).setVisibility(Notification.VISIBILITY_PRIVATE).build()
  context.getSystemService(NotificationManager::class.java).notify(id,1,n)
 }
}

internal fun leave(c:Context) = drainNotices(c)

// Pilot delta. The action is an opaque local reference, not an outside URI or business ID.
internal fun postBoundNotice(actionId:String,context:Context,data:Map<String,String>,sent:Long,ttl:Int) {
 synchronized(pushLock){
  if(!noticesAllowed(context)){
   if(prefs(context).getBoolean("device-enabled",false))drainNotices(context)
   return
  }
  if(data["app_id"]!="WIDEMEET")return
  val remaining=remainingLease(context,sent,ttl)
  if(remaining<=0)return
  val id=data["notification_id"]?:return
  if(!id.matches(Regex("^[0-9a-f]{8}(?:-[0-9a-f]{4}){3}-[0-9a-f]{12}$")))return
  channel(context)
  val intent=PendingIntent.getActivity(context,0,Intent(context,MainActivity::class.java)
   .setAction(actionId).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP), PendingIntent.FLAG_IMMUTABLE)
  val n=Notification.Builder(context,Channel).setSmallIcon(android.R.drawable.ic_dialog_info)
   .setContentTitle("WideMeet").setContentText(if(context.getSharedPreferences("widemeet.appearance.v1",Context.MODE_PRIVATE).getBoolean("arabic",false))"إشعار جديد" else "Nouvelle notification / New notification")
   .setTimeoutAfter(remaining)
   .setContentIntent(intent).setAutoCancel(true).setVisibility(Notification.VISIBILITY_PRIVATE).build()
  context.getSystemService(NotificationManager::class.java).notify(id,1,n)
 }
}


internal fun leaseOK(c:Context,binding:String,sent:Long,ttl:Int):Boolean =
    prefs(c).getString("bound",null)==binding && remainingLease(c,sent,ttl)>0 && noticesAllowed(c)
