package invalid.lab.drive
import java.util.Base64
import java.util.UUID
import java.time.Instant
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec
import java.security.SecureRandom
import org.json.JSONObject
import java.security.MessageDigest

// Only envelope and pre-restore checks. No ledger conversion, no business database.
internal const val kioskoDriveScope="https://www.googleapis.com/auth/drive.file"
internal fun validateKioskoDriveGrant(needsResolution:Boolean,scopes:Collection<String>,accessToken:String?):String {
    require(!needsResolution && scopes.contains(kioskoDriveScope)) { "Google Drive consent required" }
    return requireNotNull(accessToken).also { require(it.isNotBlank()&&it.length<=8192&&!it.any{c->c.isWhitespace()}) }
}
private fun b64(bytes: ByteArray) = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
private fun decode(text: String) = Base64.getUrlDecoder().decode(text).also { require(b64(it) == text) }
private fun hash(s: String) = b64(MessageDigest.getInstance("SHA-256").digest(s.toByteArray()))
internal const val MAX_PORTABLE_BYTES = 512 * 1024
private data class Live(val digest:String,val at:Instant,val sessionHash:String)
private fun uuid(id:String)=runCatching{UUID.fromString(id).toString()==id}.getOrDefault(false)
private class Local(val name:String){
    val slots=mapOf("cash" to name)
    private val aad = ("KIOSKO:transfer:v1:" + slots.getValue("cash")).toByteArray()
    var session="new-lab"
    var digest=hash("fixture-ledger")
    fun point()=Live(digest,Instant.now(),session)
    fun create():Pair<String,ByteArray>{
        val ref=point()
        val transferKey = SecretKeySpec(ByteArray(32).also { SecureRandom().nextBytes(it) }, "AES")
        val entries = JSONObject()
        val body = JSONObject().put("id", UUID.randomUUID().toString()).put("at", ref.at.toString())
            .put("digest", ref.digest).put("source", ref.sessionHash).put("journals", entries)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, transferKey)
        cipher.updateAAD(aad)
        val bytes = cipher.iv + cipher.doFinal(body.toString().toByteArray())
        check(bytes.size <= MAX_PORTABLE_BYTES)
        return b64(transferKey.encoded) to bytes
    }
    fun inspect(code:String,bytes:ByteArray):String{
        require(bytes.size in 29..MAX_PORTABLE_BYTES && code.length == 43)
        val secret = SecretKeySpec(decode(code).also { require(it.size == 32) }, "AES")
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, secret, GCMParameterSpec(128, bytes, 0, 12))
        cipher.updateAAD(aad)
        val body = JSONObject(cipher.doFinal(bytes, 12, bytes.size - 12).toString(Charsets.UTF_8))
        val id = body.getString("id")
        val at = Instant.parse(body.getString("at"))
        val entries = body.getJSONObject("journals")
        val types = entries.keys().asSequence().toList()
        check(uuid(id) && slots.keys.containsAll(types))
        check("capture" !in types || types.none { it in listOf("business", "cash", "stock", "purchase", "cart", "inventory", "loyalty") })
        val live = point()
        check(live.digest == body.getString("digest") && live.sessionHash != body.getString("source"))
        check(types.isEmpty())
        return id
    }
}
internal fun verifyKiosko(){
    val offline=UUID.randomUUID().toString()
    val grant=listOf(kioskoDriveScope)
    check(validateKioskoDriveGrant(false,grant,offline)==offline)
    check(runCatching{validateKioskoDriveGrant(true,grant,offline)}.isFailure)
    check(runCatching{validateKioskoDriveGrant(false,listOf("drive.appdata"),offline)}.isFailure)
    val context="lab/kiosko/org/site/owner"
    val a=Local(context)
    val (key,payload)=a.create()
    check(runCatching{a.inspect(key,payload)}.isFailure)
    a.session="after-reconnect"
    check(uuid(a.inspect(key,payload)))
    a.digest=hash("changed")
    check(runCatching{a.inspect(key,payload)}.isFailure)
    a.digest=hash("fixture-ledger")
    for(field in listOf("kiosko","org","site","owner")){
        val other=Local(context.replace(field,"other"))
        other.session="after-reconnect"
        check(runCatching{other.inspect(key,payload)}.isFailure)
    }
    val altered=payload.copyOf()
    altered[altered.lastIndex]=(altered.last().toInt() xor 1).toByte()
    check(runCatching{a.inspect(key,altered)}.isFailure)
}
