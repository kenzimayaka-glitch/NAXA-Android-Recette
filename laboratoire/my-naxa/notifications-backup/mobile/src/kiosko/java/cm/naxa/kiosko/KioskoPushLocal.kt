package cm.naxa.kiosko

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import java.util.Locale

/** Persist only an opaque consent epoch and hashes. No session, token, user identity or business content. */
internal object KioskoPushLocal {
    private fun prefs(c:Context)=c.applicationContext.getSharedPreferences("kiosko_push_consent_v1",Context.MODE_PRIVATE)
    private const val duration=7L*24*60*60*1000
    private const val channel="kiosko_attention"
    private const val updateChannel="kiosko_official_updates"
    fun permission(c:Context):Boolean = (Build.VERSION.SDK_INT<33 ||
        c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)==PackageManager.PERMISSION_GRANTED) &&
        c.getSystemService(NotificationManager::class.java).areNotificationsEnabled()
    @Synchronized fun ensureActor(c:Context,actor:String) {
        val p=prefs(c); val owner=p.getString("actor_hash",null)
        if(owner!=null && owner!=KioskoPushContract.digest(actor))clear(c)
    }
    private fun scopeHash(actor:String,org:String,site:String)=KioskoPushContract.digest("$actor:$org:$site")
    @Synchronized fun hasConsent(c:Context):Boolean {
        val p=prefs(c);val n=System.currentTimeMillis()
        return BuildConfig.KIOSKO_FIREBASE_PUSH && p.getStringSet("scopes",emptySet()).orEmpty().isNotEmpty()
            && n>=p.getLong("from",Long.MAX_VALUE) && n<p.getLong("until",0)
    }
    @Synchronized fun consentFor(c:Context,actor:String,org:String,site:String):Boolean {
        ensureActor(c,actor)
        return hasConsent(c) && scopeHash(actor,org,site) in prefs(c).getStringSet("scopes",emptySet()).orEmpty()
    }
    @Synchronized fun set(c:Context,actor:String,org:String,site:String,token:String,epoch:String) {
        check(BuildConfig.KIOSKO_FIREBASE_PUSH && permission(c) && KioskoPushContract.validId(epoch)
                && KioskoPushContract.validId(actor) && KioskoPushContract.validId(org) && KioskoPushContract.validId(site) && KioskoPushContract.validToken(token))
        ensureActor(c,actor)
        val p=prefs(c);val now=System.currentTimeMillis()
        val existing=if(hasConsent(c))p.getStringSet("scopes",emptySet()).orEmpty().toSet() else emptySet()
        val consent=existing+scopeHash(actor,org,site)
        val edit=p.edit().putString("epoch",epoch.lowercase()).putString("actor_hash",KioskoPushContract.digest(actor))
            .putStringSet("scopes",consent).putString("token_hash",KioskoPushContract.digest(token))
            .putLong("from",now).putLong("until",now+duration)
        if(p.getString("epoch",null)!=epoch.lowercase())edit.remove("seen")
        check(edit.commit())
    }
    @Synchronized fun remove(c:Context,actor:String,org:String,site:String) {
        ensureActor(c,actor)
        val p=prefs(c);val left=p.getStringSet("scopes",emptySet()).orEmpty().toSet()-scopeHash(actor,org,site)
        if(left.isEmpty())clear(c) else p.edit().putStringSet("scopes",left).commit()
    }
    @Synchronized fun clear(c:Context) {
        prefs(c).edit().clear().commit()
        c.getSystemService(NotificationManager::class.java).cancel("kiosko_attention",1)
        c.getSystemService(NotificationManager::class.java).cancel(updateChannel,1)
    }
    @Synchronized fun tokenChanged(c:Context,token:String) {
        val p=prefs(c); val old=p.getString("token_hash",null)
        if(old!=null && old!=KioskoPushContract.digest(token)) {
            // Rotation revokes local delivery until the next verified session re-registers consented scopes.
            p.edit().remove("epoch").remove("token_hash").remove("seen").commit()
            c.getSystemService(NotificationManager::class.java).cancel("kiosko_attention",1)
        c.getSystemService(NotificationManager::class.java).cancel(updateChannel,1)
        }
    }
    @Synchronized fun receive(c:Context,data:Map<String,String>) {
        if(!BuildConfig.KIOSKO_FIREBASE_PUSH||!permission(c))return
        val update=KioskoPushContract.parseUpdateMessage(data,BuildConfig.VERSION_CODE)
        val (epoch,id)=if(update!=null) update.epoch to update.delivery else KioskoPushContract.parseMessage(data)?:return
        val p=prefs(c);val now=System.currentTimeMillis()
        if(p.getString("epoch",null)!=epoch || now<p.getLong("from",Long.MAX_VALUE)
            || now>=p.getLong("until",0))return
        val seen=p.getString("seen","")!!.split(',').filter(KioskoPushContract::validId)
        if(id in seen)return
        if(!p.edit().putString("seen",(seen+id).takeLast(32).joinToString(",")).commit())return
        val nm=c.getSystemService(NotificationManager::class.java)
        val language=KioskoAppearancePreferences(c).read().language.code
        fun notificationCopy(fr:String,en:String)=when(language){"ar"->KioskoArabicCopy.translate(fr);"en"->en;else->fr}
        if(update!=null){
            fun tr(fr:String,en:String,ar:String)=when(language){"en"->en;"ar"->ar;else->fr}
            nm.createNotificationChannel(NotificationChannel(updateChannel,tr("Mises à jour Kiosko","Kiosko updates","تحديثات كيوسكو"),NotificationManager.IMPORTANCE_DEFAULT))
            fun action(name:String,requestCode:Int)=PendingIntent.getActivity(c,requestCode,
                Intent(c,MainActivity::class.java).setAction(name).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
            val detail=action(KioskoUpdateActions.VIEW,991)
            val install=action(KioskoUpdateActions.INSTALL,992)
            val summary=update.summaries[language]?:checkNotNull(update.summaries["fr"])
            val title=tr("Nouvelle version Kiosko","New Kiosko version","إصدار جديد من كيوسكو")+" "+update.version
            val n=Notification.Builder(c,updateChannel).setSmallIcon(android.R.drawable.stat_sys_download_done)
                .setContentTitle(title).setContentText(summary).setStyle(Notification.BigTextStyle().bigText(summary))
                .setContentIntent(detail).setVisibility(Notification.VISIBILITY_SECRET)
                .addAction(Notification.Action.Builder(null,tr("Voir nouveautés","See what's new","عرض الجديد"),detail).build())
                .addAction(Notification.Action.Builder(null,tr("Mettre à jour","Update","تحديث"),install).build())
                .setOnlyAlertOnce(true).setAutoCancel(true).build()
            nm.notify(updateChannel,1,n)
            return
        }
        nm.createNotificationChannel(NotificationChannel(channel,notificationCopy("Alertes Kiosko", "Kiosko alerts"),NotificationManager.IMPORTANCE_DEFAULT))
        val open=PendingIntent.getActivity(c,0,Intent(c,MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val notification=Notification.Builder(c,channel)
            .setSmallIcon(android.R.drawable.stat_notify_more).setContentTitle("Kiosko")
            .setContentText(notificationCopy("Ouvrez Kiosko pour consulter votre espace.", "Open Kiosko to check your workspace."))
            .setVisibility(Notification.VISIBILITY_SECRET).setContentIntent(open)
            .setAutoCancel(true).setOnlyAlertOnce(true).build()
        nm.notify("kiosko_attention",1,notification)
    }
}
