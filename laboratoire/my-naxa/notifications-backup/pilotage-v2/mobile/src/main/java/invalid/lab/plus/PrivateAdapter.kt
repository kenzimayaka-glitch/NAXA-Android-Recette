package invalid.lab.plus
import java.net.URI
// Only the two private guards and the resolver prefix through Notifications.
// Unrelated modules and invitations stay unavailable.
internal fun acceptPush(owner:String?, session:String?, recipient:String?, permitted:Boolean) =
    permitted && !owner.isNullOrBlank() && owner == session && owner == recipient

internal fun pushChannelId(category: String?) = when (category) {
    "call" -> "naxa_fcm_calls"
    "message" -> "naxa_fcm_messages"
    "reminder" -> "naxa_fcm_reminders"
    "delivery" -> "naxa_fcm_delivery"
    "reservation", "billing", "availability", "general" -> "naxa_fcm_general"
    else -> "naxa_fcm_alerts" // compatibility with earlier server versions
}


private sealed interface NaxaNativeDeepLink {
    object Notifications:NaxaNativeDeepLink
    data class Unsupported(val label:String):NaxaNativeDeepLink
    data class AccessInvitation(val value:String):NaxaNativeDeepLink
    data class Module(val name:String,val section:String):NaxaNativeDeepLink
}
private object BuildConfig { const val NAXA_BASE_URL="https://invalid.example" }
private object NativeAccessInvitationPolicy { fun inbound(uri:URI):String?=null }
private fun resolve(rawPath: String?, activeWorkspace: String, invitationBaseUrl: String = BuildConfig.NAXA_BASE_URL): NaxaNativeDeepLink {
        if (rawPath.isNullOrBlank()) {
            return NaxaNativeDeepLink.Unsupported("Aucune destination n’a été fournie.")
        }
        if (
            rawPath.length > 2048 ||
            !rawPath.startsWith("/") ||
            rawPath.startsWith("//") ||
            rawPath.contains("://") ||
            rawPath.contains('\\') ||
            rawPath.any { it.isISOControl() }
        ) {
            return NaxaNativeDeepLink.Unsupported("Lien NAXA invalide.")
        }

        val uri = try {
            URI(rawPath)
        } catch (_: Exception) {
            return NaxaNativeDeepLink.Unsupported("Lien NAXA invalide.")
        }
        if (uri.scheme != null || uri.rawAuthority != null) {
            return NaxaNativeDeepLink.Unsupported("Les liens externes ne sont pas ouverts dans l’espace natif.")
        }

        val path = uri.path.orEmpty()
        val segments = path.split('/')
        if (
            path.isBlank() ||
            path.contains("//") ||
            path.contains('\\') ||
            segments.any { it == "." || it == ".." } ||
            path.length > 512
        ) {
            return NaxaNativeDeepLink.Unsupported("Chemin NAXA non autorisé.")
        }

        if (path=="/invitation/acces") {
            val token=NativeAccessInvitationPolicy.inbound(uri)
            return if(token!=null) NaxaNativeDeepLink.AccessInvitation(token)
            else NaxaNativeDeepLink.Unsupported("Lien d’invitation invalide.")
        }
        if (uri.rawPath == path && activeWorkspace in setOf("pharmacy","partner","medical_exams","client")) {
            val section = when (path) {
                "/suivi/professionnel" -> ""
                "/suivi/professionnel/demande" -> "APPLICATION"
                "/suivi/professionnel/disponibilites" -> "AVAILABILITY"
                "/suivi/professionnel/patients" -> "PATIENTS"
                "/partenaire/prestations/convention" -> if (activeWorkspace=="partner") "AGREEMENT" else null
                else -> null
            }
            if (section != null) return NaxaNativeDeepLink.Module("follow",section)
            if (activeWorkspace == "partner" && path == "/partenaire/prestations/parametres")
                return NaxaNativeDeepLink.Module("reminders","")
        }
        if (path == "/notifications") return NaxaNativeDeepLink.Notifications
        return NaxaNativeDeepLink.Unsupported("fixture")
    }

internal fun verifyPlus(){
    val a="lab-synthetic-a"
    val b="lab-synthetic-b"
    check(acceptPush(a,a,a,true))
    check(!acceptPush(a,a,a,false)&&!acceptPush(a,b,a,true)&&!acceptPush(a,a,b,true)&&!acceptPush(null,null,null,true))
    val channels=mapOf("call" to "calls","message" to "messages","delivery" to "delivery","reminder" to "reminders",
        "reservation" to "general","billing" to "general","availability" to "general","general" to "general")
    for((k,v) in channels) check(pushChannelId(k)=="naxa_fcm_"+v)
    check(pushChannelId(null)=="naxa_fcm_alerts")
    // No sender-selected path, no public release, no partner or medical destination.
    fun permit(owner:String?,session:String?,user:String?,path:String,category:String)=
        category in channels && path=="/notifications" && acceptPush(owner,session,user,true) &&
        resolve(path,"client")==NaxaNativeDeepLink.Notifications
    check(permit(a,a,a,"/notifications","message"))
    check(!permit(a,b,a,"/notifications","message"))
    for(path in listOf("/notifications?x","//test","/assistance","/notifications#x","/client/messages"))
        check(!permit(a,a,a,path,"message"))
    check(!permit(a,a,a,"/notifications","android_release"))
}
