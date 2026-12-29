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
import cm.naxa.widemeet.auth.serverTime
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import cm.naxa.widemeet.auth.AuthGateway
import cm.naxa.widemeet.auth.Session
import com.google.android.gms.tasks.Tasks
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

private const val Channel="widemeet-notices"
private fun prefs(context:Context)=context.getSharedPreferences("wm-push-consent",Context.MODE_PRIVATE)
private fun oldScope(s:Session)=s.memberId+":"+s.activeWorkspaceId
private fun scopeKey(s:Session):String {
 val member=s.workspaces.singleOrNull{it.id==s.activeWorkspaceId}
 return "v2:"+listOf(s.memberId,s.activeWorkspaceId,s.deviceId,member?.role,member?.kind).joinToString(":")
}
private fun noticesAllowed(c:Context):Boolean {
 val manager=c.getSystemService(NotificationManager::class.java)
 return permission(c)&&manager.areNotificationsEnabled()&&
  manager.getNotificationChannel(Channel)?.importance!=NotificationManager.IMPORTANCE_NONE
}
private fun permission(context:Context)=Build.VERSION.SDK_INT<33||ContextCompat.checkSelfPermission(context,Manifest.permission.POST_NOTIFICATIONS)==PackageManager.PERMISSION_GRANTED
private fun configured()=BuildConfig.WIDEMEET_PUSH_ENABLED&&BuildConfig.WM_FIREBASE_PROJECT_ID=="naxameet"&&BuildConfig.WM_FIREBASE_SENDER_ID=="404923635551"&&BuildConfig.WM_FIREBASE_APP_ID=="1:404923635551:android:6d8d1bc318ef1c72ab88ea"&&BuildConfig.WM_FIREBASE_API_KEY.isNotBlank()
private fun channel(context:Context){context.getSystemService(NotificationManager::class.java).createNotificationChannel(NotificationChannel(Channel,"WideMeet",NotificationManager.IMPORTANCE_DEFAULT))}
internal fun messaging(context:Context):FirebaseMessaging{
 require(configured())
 val app=FirebaseApp.getApps(context).firstOrNull{it.name==FirebaseApp.DEFAULT_APP_NAME}?:FirebaseApp.initializeApp(context,FirebaseOptions.Builder().setApiKey(BuildConfig.WM_FIREBASE_API_KEY).setApplicationId(BuildConfig.WM_FIREBASE_APP_ID).setProjectId(BuildConfig.WM_FIREBASE_PROJECT_ID).setGcmSenderId(BuildConfig.WM_FIREBASE_SENDER_ID).build())
 require(app.options.projectId==BuildConfig.WM_FIREBASE_PROJECT_ID&&app.options.applicationId==BuildConfig.WM_FIREBASE_APP_ID)
 channel(context);return FirebaseMessaging.getInstance()
}
@Composable fun PushPreferences(english:Boolean,gateway:AuthGateway,session:Session){
 val arabic=LocalArabic.current
 fun tr(fr:String,en:String,ar:String)=if(arabic)ar else if(english)en else fr
 val context=LocalContext.current.applicationContext;val scope=rememberCoroutineScope();val store=prefs(context);val k=scopeKey(session)
 var enabled by remember(k){mutableStateOf(false)};var busy by remember{mutableStateOf(false)};var error by remember{mutableStateOf(false)}
 var renew by remember(k){mutableStateOf(false)}
 suspend fun register(){
  require(noticesAllowed(context)&&configured())
  val attempt=pushEpoch()
  val token=withContext(Dispatchers.IO){Tasks.await(messaging(context).token,15,TimeUnit.SECONDS)}
  require(gateway.push(session,"register",token).optBoolean("enabled"))
  kotlinx.coroutines.currentCoroutineContext().ensureActive()
  enabled=bindWideMeetNotices(context,session,attempt)
  check(enabled);renew=false
 }
 fun enable(){if(busy)return;busy=true;error=false;scope.launch{try{register()}catch(e:CancellationException){throw e}catch(e:Exception){error=true}finally{busy=false}}}
 val ask=rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()){granted->if(granted)enable()else error=true}
 LaunchedEffect(session.accessToken){
  val epoch=pushEpoch()
  try{
   val confirmed=gateway.push(session,"status").optBoolean("enabled")
   if(epoch!=pushEpoch())return@LaunchedEffect
   // Migrate an old local opt-in only after status for the current authenticated device.
   val requested=store.getBoolean("device-enabled",false)&&
       (store.getBoolean(k,false)||store.getBoolean(oldScope(session),false))
   enabled=confirmed&&requested&&bindWideMeetNotices(context,session,epoch)
   renew=!enabled&&(confirmed||requested)
   if(requested&&!enabled){
    clearWideMeetNotices(context,session)
    if(confirmed&&!noticesAllowed(context))gateway.push(session,"revoke")
   }
   while(true){
   if(!busy&&store.getBoolean(k,false)){
    if(noticesAllowed(context)&&configured()){try{register();error=false}catch(e:CancellationException){throw e}catch(e:Exception){enabled=false;error=true}}
    else{clearWideMeetNotices(context,session);enabled=false;gateway.push(session,"revoke")}
   };delay(60000)
  }}catch(e:CancellationException){throw e}catch(e:Exception){error=true}
 }
 Card(Modifier.fillMaxWidth()){Column(Modifier.padding(12.dp)){
  Text(tr("Notifications push","Push notifications","الإشعارات الفورية"),style=MaterialTheme.typography.titleMedium)
  Text(if(enabled)tr("Activées pour cette session","Enabled for this session","مفعّلة لهذه الجلسة")else tr("Désactivées","Disabled","معطّلة"))
  if(renew&&!enabled)Text(tr("Confirmez à nouveau les notifications sur cet appareil.","Confirm notifications again on this device.","أكّد الإشعارات من جديد على هذا الجهاز."))
  if(!configured())Text(tr("Les notifications sont momentanément indisponibles.","Notifications are temporarily unavailable.","الإشعارات غير متاحة مؤقتًا."))
  if(error)Text(tr("Activation ou révocation non confirmée.","Activation or revocation unconfirmed.","لم يتأكد تفعيل الإشعارات أو تعطيلها."),color=MaterialTheme.colorScheme.error)
  Button(enabled=!busy&&configured()&&!enabled,onClick={if(permission(context))enable()else ask.launch(Manifest.permission.POST_NOTIFICATIONS)}){Text(tr("Activer","Enable","تفعيل"))}
  TextButton(enabled=!busy,onClick={busy=true;scope.launch{try{
    clearWideMeetNotices(context,session);enabled=false;renew=false
    require(gateway.push(session,"revoke").optBoolean("revoked"));enabled=false
    if(configured())withContext(Dispatchers.IO){runCatching{Tasks.await(messaging(context).deleteToken(),15,TimeUnit.SECONDS)}}
   }catch(e:CancellationException){throw e}catch(e:Exception){error=true}finally{busy=false}}}){Text(tr("Désactiver","Disable","تعطيل"))}
 }}
}
private val pushLock=Any()
private val pushGeneration=java.util.concurrent.atomic.AtomicLong()
internal fun pushEpoch()=pushGeneration.get()

private fun drainNotices(context:Context) {
 pushGeneration.incrementAndGet()
 // Dedicated preference file. Carry no consent into a different account.
 prefs(context).edit().clear().putBoolean("device-enabled",false).commit()
 val manager=context.getSystemService(NotificationManager::class.java)
 manager.activeNotifications.filter { it.notification.channelId==Channel }.forEach {
  manager.cancel(it.tag,it.id)
 }
}
internal fun clearWideMeetNotices(context:Context,session:Session) {
 synchronized(pushLock){drainNotices(context)}
}

// Persist only the scope and conservative clock anchors, never credentials or payloads.
internal fun bindWideMeetNotices(context:Context,s:Session,attempt:Long):Boolean=synchronized(pushLock){
 if(attempt!=pushEpoch()||!configured()||!noticesAllowed(context)||s.requirePasswordChange)return@synchronized false
 val now=serverTime(s,System.currentTimeMillis(),SystemClock.elapsedRealtime())?:return@synchronized false
 if(s.expiresAt-s.serverNow>1800000L)return@synchronized false
 val p=prefs(context)
 val key=scopeKey(s)
 val bound=p.getString("bound",null)
 if(bound!=null&&bound!=key)return@synchronized false
 val since=if(bound==key&&p.getBoolean("device-enabled",false)&&p.getLong("expires",0)>now)
  p.getLong("since",now) else now
 if(since>now||since<1)return@synchronized false
 val wrote=p.edit().clear().putBoolean("device-enabled",true).putBoolean(key,true).putString("bound",key)
  .putLong("since",since).putLong("expires",s.expiresAt).putLong("server",s.serverNow)
  .putLong("wall",s.observedWall).putLong("mono",s.observedMono).commit()
 if(!wrote)drainNotices(context)
 wrote
}

internal fun reconcileWideMeetNoticeLease(context:Context,session:Session) {
 synchronized(pushLock){
  val p=prefs(context)
  if(!p.getBoolean("device-enabled",false))return
  val previous=p.getString("bound",null)
  if(previous==null&&p.getBoolean(oldScope(session),false))return // wait for a confirmed migration
  if(previous==null||previous!=scopeKey(session)||!p.getBoolean(previous,false)||
     !bindWideMeetNotices(context,session,pushEpoch()))drainNotices(context)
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
class WideMeetMessagingService:FirebaseMessagingService(){
 override fun onMessageReceived(message:RemoteMessage){
  if(configured()&&message.from==BuildConfig.WM_FIREBASE_SENDER_ID)
   postPrivateNotice(this,message.data,message.sentTime,message.ttl)
 }
}
