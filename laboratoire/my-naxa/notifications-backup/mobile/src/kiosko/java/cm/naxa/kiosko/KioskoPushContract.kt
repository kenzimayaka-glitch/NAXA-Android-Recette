package cm.naxa.kiosko

import java.security.MessageDigest
import org.json.JSONObject

internal val pushOperations = setOf("push_state","push_register","push_disable","push_logout")
internal object KioskoPushContract {
    private val uuid = Regex("^[a-fA-F0-9]{8}-[a-fA-F0-9]{4}-[a-fA-F0-9]{4}-[a-fA-F0-9]{4}-[a-fA-F0-9]{12}$")
    private val token = Regex("^[A-Za-z0-9_:-]{20,4096}$")
    fun validToken(value:String) = token.matches(value)
    fun validId(value:String) = uuid.matches(value)
    fun digest(value:String) = MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8))
        .joinToString("") { "%02x".format(it) }
    data class ReleaseNotice(val epoch:String,val delivery:String,val code:Int,val version:String,val summaries:Map<String,String>)
    fun parseUpdateMessage(data:Map<String,String>,installed:Int):ReleaseNotice? {
        if(data.keys != setOf("event","epoch","delivery","code","version","fr","en","ar") ||
            data["event"]!="kiosko_release_update") return null
        val epoch=data["epoch"]?:return null
        val delivery=data["delivery"]?:return null
        val codeString=data["code"]?:return null
        val code=codeString.toIntOrNull()?:return null
        val version=data["version"]?:return null
        if(!validId(epoch)||!validId(delivery)||code<=installed||code.toString()!=codeString||
           !version.matches(Regex("^[0-9]+[.][0-9]+[.][0-9]+$"))||version.length>32)return null
        val summaries=linkedMapOf<String,String>()
        for(language in listOf("fr","en","ar")) {
            val v=data[language]?:return null
            if(v.length !in 1..120||v.any{it.isISOControl()})return null
            summaries[language]=v
        }
        return ReleaseNotice(epoch.lowercase(),delivery.lowercase(),code,version,summaries)
    }
    fun parseMessage(data:Map<String,String>): Pair<String,String>? {
        if(data.keys != setOf("event","epoch","delivery") || data["event"]!="kiosko_attention") return null
        val epoch=data["epoch"] ?: return null
        val id=data["delivery"] ?: return null
        if(!validId(epoch)||!validId(id))return null
        return epoch.lowercase() to id.lowercase()
    }
}
