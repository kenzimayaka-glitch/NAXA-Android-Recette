package invalid.lab.hub

import android.content.*
import cm.naxa.kiosko.*
import org.json.JSONObject
import java.util.UUID

object Bridge {
    private fun uid()=UUID.randomUUID().toString()
    @JvmStatic fun id(data:JSONObject):String=data.optString("delivery")
    @JvmStatic fun valid(meta:JSONObject,data:JSONObject):Boolean {
        if(data.length()!=3 || !data.has("delivery") || !data.has("epoch"))return false
        val parsed=KioskoPushContract.parseMessage(data.keys().asSequence().associateWith { data.getString(it) })
        return parsed!=null && parsed.first==meta.optString("binding") && parsed.second==id(data)
    }
    @JvmStatic fun setup(c:Context,local:JSONObject) {
        KioskoPushLocal.set(c,uid(),uid(),uid(),uid(),local.getString("binding"))
    }
    @JvmStatic fun post(c:Context,data:JSONObject) {
        KioskoPushLocal.receive(c,data.keys().asSequence().associateWith { data.getString(it) })
    }
    @JvmStatic fun change(c:Context)=KioskoPushLocal.ensureActor(c,uid())
    @JvmStatic fun target(c:Context)=Intent(c,MainActivity::class.java)
}
