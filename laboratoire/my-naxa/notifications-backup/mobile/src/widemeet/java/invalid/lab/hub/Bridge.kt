package invalid.lab.hub

import android.content.*
import android.os.SystemClock
import cm.naxa.widemeet.*
import org.json.JSONObject
import java.util.UUID

object Bridge {
    @JvmStatic fun id(data:JSONObject):String=data.optString("notification_id")
    @JvmStatic fun valid(meta:JSONObject,data:JSONObject):Boolean =
        data.length()==2 && data.optString("app_id")=="WIDEMEET" && data.has("notification_id")
    @JvmStatic fun setup(c:Context,local:JSONObject) {
        val wall=System.currentTimeMillis()
        val key="v2:"+UUID.randomUUID().toString()
        check(c.getSharedPreferences("wm-push-consent",Context.MODE_PRIVATE).edit()
          .putBoolean("device-enabled",true).putBoolean(key,true).putString("bound",key)
          .putLong("server",wall).putLong("since",wall).putLong("expires",wall+300000L)
          .putLong("mono",SystemClock.elapsedRealtime()).putLong("wall",wall).commit())
    }
    @JvmStatic fun post(c:Context,data:JSONObject) {
        val sent=c.getSharedPreferences("wm-push-consent",Context.MODE_PRIVATE).getLong("since",0)
        postPrivateNotice(c,data.keys().asSequence().associateWith { data.getString(it) },sent,115)
    }
    @JvmStatic fun change(c:Context)=leave(c)
    @JvmStatic fun target(c:Context)=Intent(c,MainActivity::class.java)
}
