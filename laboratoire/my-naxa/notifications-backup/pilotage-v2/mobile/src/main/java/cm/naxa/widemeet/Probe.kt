package cm.naxa.widemeet
import android.app.*
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.content.pm.PackageManager
import android.Manifest.permission.POST_NOTIFICATIONS
import android.widget.TextView
import java.util.UUID

class Probe:Activity(){
    private val manager get()=getSystemService(NotificationManager::class.java)
    private fun active()=manager.activeNotifications.filter{it.notification.channelId=="widemeet-notices"}
    private fun single(id:String):PendingIntent {
        repeat(30){if(active().size!=1)Thread.sleep(45)}
        val n=active().single()
        check(n.tag==id && n.packageName==packageName)
        check(n.notification.icon==android.R.drawable.ic_dialog_info && n.notification.extras.getString(Notification.EXTRA_TITLE)=="WideMeet")
        return n.notification.contentIntent.also { check(it.creatorPackage==packageName) }
    }
    private fun drain(){
        Adapter.revoke(this)
        repeat(30){if(active().isNotEmpty())Thread.sleep(45)}
        check(active().isEmpty())
    }
    private fun attempt(block:()->Unit){
        try{block()}catch(e:Throwable){
            val loc=e.stackTrace.firstOrNull{it.className.startsWith("cm.naxa")||it.className.startsWith("invalid.lab")}
            signal("failed_"+e.javaClass.simpleName+"_"+(loc?.fileName?:"unknown")+"_"+(loc?.lineNumber?:0))
        }
    }
    override fun onCreate(state:Bundle?){
        super.onCreate(state)
        check(BuildConfig.DEBUG&&packageName=="invalid.lab.widemeet")
        setContentView(TextView(this).also{it.text="WideMeet • local"})
        val mode=intent.getStringExtra("mode")
        attempt{
            if(mode=="start"||mode=="route"){
                // Android 8 can recreate the probe in response to configuration
                // changes. The process must not generate either event twice.
                if(!entered.compareAndSet(false,true)){
                    signal("probe_recreated")
                    return@attempt
                }
                signal("waiting")
                if(Build.VERSION.SDK_INT>=33 && checkSelfPermission(POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED){
                    requestPermissions(arrayOf(POST_NOTIFICATIONS),5)
                }else Handler(android.os.Looper.getMainLooper()).postDelayed({attempt{runLab()}},300)
            }else error("mode")
        }
    }
    override fun onRequestPermissionsResult(code:Int,permissions:Array<out String>,out:IntArray){
        super.onRequestPermissionsResult(code,permissions,out)
        attempt{check(code==5 && out.single()==PackageManager.PERMISSION_GRANTED)
            Handler(android.os.Looper.getMainLooper()).postDelayed({attempt{runLab()}},300)}
    }
    private fun runLab(){
        if(intent.getStringExtra("mode")!="route"){
        if(Build.VERSION.SDK_INT==26){
            invalid.lab.drive.verifyKiosko()
            signal("kiosko_ok")
        }
        invalid.lab.plus.verifyPlus()
        signal("plus_ok")
        }
        manager.createNotificationChannel(NotificationChannel("widemeet-notices","WideMeet",NotificationManager.IMPORTANCE_DEFAULT))
        // Baseline: two real service presentation calls in the reconstructed receiver.
        fun original(who:String,pos:Int):PendingIntent{
            Adapter.bind(this,who)
            val e=Adapter.register(this,pos)
            postPrivateNotice(this,mapOf("app_id" to "WIDEMEET","notification_id" to e.id),e.sent,e.ttl)
            return single(e.id)
        }
        if(intent.getStringExtra("mode")!="route"){
        val old=original("A",0)
        drain()
        val next=original("B",1)
        check(old==next)
        drain()
        signal("generic_handle_reused")
        }
        Adapter.bind(this,"A")
        val a=Adapter.register(this,0)
        check(!Adapter.post(this,a.copy(pkg="invalid.lab.other")))
        check(!Adapter.post(this,a.copy(project="other")))
        check(!Adapter.post(this,a.copy(workspace="other")))
        check(!Adapter.post(this,a.copy(sent=a.sent-121000)))
        check(!Adapter.post(this,a.copy(ttl=121)))
        check(Adapter.post(this,a) && !Adapter.post(this,a))
        val stale=single(a.id)
        val earlier=Adapter.testCopy(this,a)
        drain()
        Adapter.bind(this,"B")
        val b=Adapter.register(this,1)
        check(!Adapter.post(this,a))
        Adapter.enabled=false
        check(!Adapter.post(this,b))
        Adapter.enabled=true
        check(Adapter.post(this,b) && !Adapter.post(this,b))
        last=single(b.id)
        check(stale!=last)
        signal("distinct_handles")
        // Deliberately exercise the stale PendingIntent after the replacement notice.
        Handler(android.os.Looper.getMainLooper()).postDelayed({attempt{
            try {
                stale.send()
                signal("previous_action_dispatched")
            } catch(cancelled:PendingIntent.CanceledException) {
                // Even if Android cancelled the handle, the adapter must independently
                // reject a duplicate of the private delivery intent in this test app.
                signal("previous_action_cancelled")
                startActivity(earlier)
            }
        }},350)
    }
    companion object {
        private var last:PendingIntent?=null
        private val entered=java.util.concurrent.atomic.AtomicBoolean()
    }
}
