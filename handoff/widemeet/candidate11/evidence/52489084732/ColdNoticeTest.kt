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

class ColdNoticeTest {
    private val app=InstrumentationRegistry.getInstrumentation().targetContext
    private val store=app.getSharedPreferences("wm-push-consent",Context.MODE_PRIVATE)
    private val manager=app.getSystemService(NotificationManager::class.java)
    private fun notices()=manager.activeNotifications.filter { it.notification.channelId=="widemeet-notices" }
    private fun waitFor(condition:()->Boolean) {
        val deadline=SystemClock.elapsedRealtime()+6000
        while(!condition() && SystemClock.elapsedRealtime()<deadline)SystemClock.sleep(75)
        check(condition())
    }
    private fun inject(sent:Long,ttl:Int=120,sender:String=BuildConfig.WM_FIREBASE_SENDER_ID,appId:String="WIDEMEET",id:String=UUID.randomUUID().toString()):String {
        val service=WideMeetMessagingService()
        ContextWrapper::class.java.getDeclaredMethod("attachBaseContext",Context::class.java).apply {
            isAccessible=true
            invoke(service,app)
        }
        val message=RemoteMessage.Builder("local@example.invalid")
            .addData("from",sender).addData("google.sent_time",sent.toString()).setTtl(ttl)
            .addData("app_id",appId).addData("notification_id",id)
            .addData("body","PRIVATE-LAB").build()
        check(message.from==sender && message.sentTime==sent && message.ttl==ttl)
        service.onMessageReceived(message)
        return id
    }

    @Test fun armPrivateColdStart(){
        check(Build.HARDWARE in setOf("ranchu","goldfish"))
        check(BuildConfig.WIDEMEET_AUTH_URL=="https://127.0.0.1:1/functions/v1/widemeet-auth")
        check(app.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)==PackageManager.PERMISSION_GRANTED)
        val s=syntheticPushLease()
        clearWideMeetNotices(app,s)
        check(bindWideMeetNotices(app,s,pushEpoch()))
        val ts=store.getLong("since",0L)
        check(ts>0)
        inject(ts,appId="OTHER")
        inject(ts,id="invalid-id")
        inject(ts+90000)
        SystemClock.sleep(550)
        check(notices().isEmpty())
        val id=inject(ts)
        waitFor { notices().any { it.tag==id } }
        val n=notices().single().notification
        check(n.contentIntent.isImmutable && n.contentIntent.creatorPackage==app.packageName)
        check(!n.extras.toString().contains("PRIVATE-LAB") && n.visibility==Notification.VISIBILITY_PRIVATE)
        check(n.flags and Notification.FLAG_AUTO_CANCEL !=0)
    }
}
