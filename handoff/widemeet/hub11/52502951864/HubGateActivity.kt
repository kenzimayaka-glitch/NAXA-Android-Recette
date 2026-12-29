package cm.naxa.widemeet
import android.app.*
import android.content.*
import android.os.*
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import java.util.UUID
import org.json.*
import cm.naxa.widemeet.auth.*

// Debug-only synthetic authority. Never loaded into a release.
object LabReceipt {
 private fun p(c:Context)=c.getSharedPreferences("test-hub-grant",Context.MODE_PRIVATE)
 private fun local(c:Context)=c.getSharedPreferences("wm-push-consent",Context.MODE_PRIVATE)
 private fun bound(c:Context)=local(c).getString("bound",null)
 private fun valid(c:Context,id:String):Boolean{
  val s=p(c)
  val l=local(c)
  val b=bound(c)?:return false
  val age=SystemClock.elapsedRealtime()-l.getLong("mono",-1L)
  return BuildConfig.DEBUG && BuildConfig.WIDEMEET_AUTH_URL=="https://127.0.0.1:1/functions/v1/widemeet-auth" &&
   Build.HARDWARE in setOf("ranchu","goldfish") && s.getBoolean("online",false) &&
   s.getBoolean("access",false)&&s.getString("id",null)==id&&s.getString("binding",null)==b&&
   s.getString("current",null)!=null&&s.getString("current",null)==s.getString("issued",null)&&
   l.getBoolean("device-enabled",false)&&l.getBoolean(b,false)&&age>=0L&&
   l.getLong("server",0L)+age<l.getLong("expires",0L)&&
   c.getSystemService(NotificationManager::class.java).areNotificationsEnabled()&&
   c.getSystemService(NotificationManager::class.java).getNotificationChannel("widemeet-notices")?.importance!=NotificationManager.IMPORTANCE_NONE
 }
 fun grant(c:Context,id:String){
  val g=UUID.randomUUID().toString()
  check(p(c).edit().putString("issued",g).putString("current",g).putString("id",id)
    .putString("binding",checkNotNull(bound(c))).putBoolean("online",true).putBoolean("access",true).commit())
 }
 fun revoke(c:Context,offline:Boolean){
  check(p(c).edit().putBoolean("online",!offline).putBoolean("access",false).commit())
 }
 @Synchronized fun ticket(c:Context,id:String,remaining:Long):PendingIntent?{
  val s=p(c)
  if(!valid(c,id)||s.contains("sent:"+id))return null
  val handle=UUID.randomUUID().toString()
  check(s.edit().putBoolean("sent:"+id,true).putString("handle",handle)
   .putLong("deadline",SystemClock.elapsedRealtime()+remaining).commit())
  return PendingIntent.getActivity(c,0,Intent(c,HubGateActivity::class.java).setAction(handle),
   PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_ONE_SHOT)
 }
 @Synchronized fun enter(c:Context,handle:String?):String?{
  val s=p(c)
  val id=s.getString("id",null)?:return null
  val valid=handle!=null&&handle==s.getString("handle",null)&&valid(c,id)&&
   SystemClock.elapsedRealtime()<s.getLong("deadline",0L)
  if(!valid){
   check(s.edit().putInt("denied",s.getInt("denied",0)+1).commit())
   return null
  }
  check(s.edit().remove("handle").putInt("opened",s.getInt("opened",0)+1).commit())
  return id
 }
 fun allow(c:Context,id:String)=valid(c,id)&&SystemClock.elapsedRealtime()<p(c).getLong("deadline",0L)
}

class HubGateActivity:ComponentActivity(){
 override fun onCreate(state:Bundle?){
  super.onCreate(state)
  window.addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
  val id=LabReceipt.enter(this,intent.action)
  if(id==null){finish();return}
  val docs=JSONArray(assets.open("receipts.json").bufferedReader().use{it.readText()})
  val item=(0 until docs.length()).map{docs.getJSONObject(it)}.single{it.getJSONObject("envelope").getJSONObject("data").getString("notification_id")==id}
  check(item.getString("route")=="inbox"&&item.getString("kind")=="minutes_published")
  val b=getSharedPreferences("wm-push-consent",MODE_PRIVATE).getString("bound","")!!.split(":")
  val w=Workspace(b[2],b[5],"Demo",b[4],true)
  val now=System.currentTimeMillis()
  val who=Session("WIDEMEET","z".repeat(48),b[1],b[3],now+300000L,now,now,SystemClock.elapsedRealtime(),false,w.id,listOf(w))
  val p=getSharedPreferences("test-hub-grant",MODE_PRIVATE)
  setContent{
   MaterialTheme{
    ScopedNoticeInbox(false,who,{op,body,s->
     check(op=="notices"&&s==who&&LabReceipt.allow(this,id))
     check(!body.has("read"))
     check(p.edit().putString("listed",id).commit())
     val row=JSONObject().put("kind",item.getString("kind")).put("k",item.getString("key")).put("title","Demo")
     JSONObject().put("items",JSONArray().put(row))
    }){error("no auto-navigation")}
   }
  }
 }
}
