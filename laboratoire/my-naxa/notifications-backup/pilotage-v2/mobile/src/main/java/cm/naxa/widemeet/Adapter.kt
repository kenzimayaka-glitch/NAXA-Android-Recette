package cm.naxa.widemeet

import android.content.Context
import android.content.Intent
import android.app.NotificationManager
import android.os.SystemClock
import cm.naxa.widemeet.auth.*
import java.util.UUID
import org.json.JSONObject
import org.json.JSONArray

/** One disposable process, no endpoints. A cold process has no authority.
 * Installation and mailbox credentials below are synthetic and in memory only.
 */
internal object Adapter {
    data class Delivery(val id:String,val sent:Long,val ttl:Int,val project:String,val pkg:String,
                        val member:String,val workspace:String,val device:String,val generation:Long)
    data class Permit(val session:Session,val generation:Long,val binding:String,val event:Delivery)
    private var generation=0L
    private var current:Session?=null
    private var bound=""
    private var since=0L
    private val actions=mutableMapOf<String,Permit>()
    // Process-long replay guard, complementing the durable server claim in hub.py.
    private val seen=mutableSetOf<String>()
    private val delivered=mutableMapOf<String,Delivery>()
    var enabled=true
    var reads=0
    var loads=0
    var permits=0
    private var read=false
    private var selectedKey=""
    private fun opaque()=UUID.randomUUID().toString()
    @Synchronized fun revoke(c:Context) {
        ++generation
        current=null
        actions.clear()
        delivered.clear()
        bound=""
        leave(c)
    }
    @Synchronized fun bind(c:Context,who:String) {
        revoke(c)
        val workspace="lab-workspace-"+who
        current=Session(who,workspace,"lab-install",opaque(),listOf(Grant(workspace)))
        bound="v2:"+opaque()
        since=System.currentTimeMillis()
        enabled=true
        read=false
        selectedKey="notice-"+opaque()
        check(c.getSharedPreferences("wm-push-consent",Context.MODE_PRIVATE).edit()
            .putBoolean("device-enabled",true).putBoolean(bound,true).putString("bound",bound)
            .putLong("server",since).putLong("since",since).putLong("expires",since+300000L)
            .putLong("mono",SystemClock.elapsedRealtime()).putLong("wall",since).commit())
    }
    // Fixture for the product-local authority. No owner information in the push body.
    @Synchronized fun register(c:Context,index:Int):Delivery {
        val session=checkNotNull(current)
        val packet=c.assets.open("notices.json").bufferedReader().use { JSONArray(it.readText()).getJSONObject(index) }
        val msg=packet.getJSONObject("data")
        check(msg.length()==2 && msg.getString("app_id")=="WIDEMEET")
        val id=msg.getString("notification_id")
        check(UUID.fromString(id).toString()==id && id!=selectedKey)
        check(packet.getString("actor")==session.memberId)
        return Delivery(id,since,packet.getInt("ttl"),packet.getString("project"),packet.getString("package"),
            session.memberId,session.activeWorkspaceId,session.deviceId,generation).also { delivered[id]=it }
    }
    @Synchronized fun valid(c:Context,p:Permit):Boolean {
        val s=current?:return false
        val e=p.event
        return enabled && p.session==s && p.binding==bound && p.generation==generation &&
            e.generation==generation && e.member==s.memberId && e.workspace==s.activeWorkspaceId &&
            e.device==s.deviceId && !s.requirePasswordChange &&
            s.workspaces.singleOrNull { it.id==s.activeWorkspaceId }?.enabled==true &&
            delivered[e.id]==e && e.project=="fixture-lab-widemeet-project" &&
            e.pkg==c.packageName && e.pkg=="invalid.lab.widemeet" && leaseOK(c,bound,e.sent,e.ttl)
    }
    @Synchronized fun post(c:Context,e:Delivery):Boolean {
        val p=Permit(current?:return false,generation,bound,e)
        if(!valid(c,p)||!seen.add(e.id))return false
        val localAction="invalid.lab.widemeet.open."+opaque()
        actions[localAction]=p
        postBoundNotice(localAction,c,mapOf("app_id" to "WIDEMEET","notification_id" to e.id),e.sent,e.ttl)
        return true
    }
    // Probe-only copy. Nothing is persisted, exported or logged.
    @Synchronized fun testCopy(c:Context,e:Delivery):Intent {
        val key=actions.entries.single { it.value.event==e }.key
        return Intent(c,MainActivity::class.java).setAction(key)
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
    }
    @Synchronized fun claim(c:Context,intent:Intent):Permit? {
        if(intent.data!=null||intent.extras?.isEmpty==false||intent.component?.className!=MainActivity::class.java.name)return null
        val permit=actions.remove(intent.action?:return null)?:return null
        if(!valid(c,permit))return null
        permits++
        return permit
    }
    @Synchronized fun request(c:Context,p:Permit,s:Session,operation:String,params:JSONObject):JSONObject {
        check(operation=="notices" && valid(c,p) && s==p.session)
        if(params.length()>0){
            check(params.length()==1 && params.getString("read")==selectedKey && !read)
            reads++
            read=true
            return JSONObject().put("read",true)
        }
        loads++
        return JSONObject().put("items",JSONArray().put(JSONObject()
            .put("k",selectedKey).put("kind","task_assigned")
            .put("read_at",if(read)"fixture" else JSONObject.NULL)))
    }
}
