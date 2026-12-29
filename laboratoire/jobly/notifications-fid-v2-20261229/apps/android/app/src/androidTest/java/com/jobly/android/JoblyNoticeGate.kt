package com.jobly.android

import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import java.util.UUID

// Lab transport boundary. Only the authenticated Jobly port may issue a grant.
// Never fill it from RemoteMessage, an Intent, a URL, or saved UI preferences.
internal class JoblyNoticeGrant(
    val owner:String, val role:String, val installation:String, val session:String,
    val generation:Long, val event:String, val lease:String, val untilElapsed:Long,
    val project:String, val allowed:Boolean
){
    fun same(other:JoblyNoticeGrant)=owner==other.owner && role==other.role &&
        installation==other.installation && session==other.session && generation==other.generation &&
        event==other.event && lease==other.lease && project==other.project
}
internal class JoblyNoticeGate(
    private val context:Context,private val live:JoblySession,
    private val fid:()->String?,private val permission:()->Boolean,
    private val authorize:suspend(String)->JoblyNoticeGrant?,
    private val elapsed:()->Long={SystemClock.elapsedRealtime()}
){
    private val eventId=Regex("[0-9a-f]{8}-(?:[0-9a-f]{4}-){3}[0-9a-f]{12}")
    private val lock=Any()
    private var serial=0L
    private var pending:Pair<String,JoblyNoticeGrant>?=null
    private var revoked=false
    // The existing session replaces this object at login and logout, including
    // login again with the same account. It is never serialized into an intent.
    private val epoch=live.serverTime
    private val seen=mutableSetOf<String>()
    private fun valid(g:JoblyNoticeGrant)=!revoked && epoch===live.serverTime &&
        live.owner.isNotBlank() && g.owner==live.owner && g.role==live.role &&
        live.role in setOf("talent","recruiter") && !live.institutionOnly &&
        Desk.ALERTS in Desk.allowed(live.role) && g.allowed && permission() &&
        g.project=="jobly-276db" && context.packageName=="com.jobly.android" &&
        g.installation.matches(Regex("[A-Za-z0-9_-]{22}")) && g.installation==fid() &&
        g.session.isNotBlank() && g.generation>0 && g.lease.isNotBlank() && elapsed()<g.untilElapsed
    fun revoke()=synchronized(lock){revoked=true;serial++;pending=null;seen.clear()}
    // No mutation on the inbox. Missing, duplicated, already read and filtered
    // entries fail closed. A new read check is mandatory at tap.
    private suspend fun verify(id:String):JoblyNoticeGrant?=try{resolve(id)}
        catch(e:kotlinx.coroutines.CancellationException){throw e}
        catch(_:Exception){null}
    private suspend fun resolve(id:String):JoblyNoticeGrant?{
        val initial=authorize(id)?:return null
        if(initial.event!=id || !synchronized(lock){valid(initial)})return null
        val item=live.call(Desk.ALERTS.api).rows("notifications").singleOrNull{it.field("id")==id}?:return null
        if(!item.has("readAt")||!item.isNull("readAt"))return null
        val refreshed=authorize(id)?:return null
        if(!initial.same(refreshed)||!synchronized(lock){valid(initial)&&valid(refreshed)})return null
        return if(initial.untilElapsed<refreshed.untilElapsed)initial else refreshed
    }
    suspend fun issue(id:String):String?{
        if(!eventId.matches(id))return null
        val slot=synchronized(lock){
            if(revoked || !permission() || epoch!==live.serverTime || id in seen || seen.size>=256)return null
            serial
        }
        val grant=verify(id)?:return null
        return synchronized(lock){
            if(serial!=slot || !valid(grant) || !seen.add(id))return@synchronized null
            val opaque="com.jobly.android.ALERT_V2."+UUID.randomUUID()
            serial++;pending=opaque to grant;opaque
        }
    }
    fun build(opaque:String):Notification?=synchronized(lock){
        val grant=pending?.takeIf{it.first==opaque}?.second?:return@synchronized null
        if(!valid(grant))return@synchronized null
        val target=Intent(context,JoblyDeskActivity::class.java).setAction(opaque)
        val tap=PendingIntent.getActivity(context,0,target,PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE)
        val body=when(context.resources.configuration.locales[0].language){
            "fr"->"Une nouvelle notification vous attend."
            "ar"->"لديك إشعار جديد."
            else->"You have a new notification."
        }
        if(!valid(grant)){tap.cancel();return@synchronized null}
        Notification.Builder(context,"jobly-account-notifications")
            .setSmallIcon(context.applicationInfo.icon).setContentTitle("Jobly").setContentText(body)
            .setContentIntent(tap).setVisibility(Notification.VISIBILITY_PRIVATE)
            .setTimeoutAfter((grant.untilElapsed-elapsed()).coerceAtLeast(1)).setAutoCancel(true).build()
    }
    suspend fun open(action:String?):Desk?{
        val (prior,ticket)=synchronized(lock){
            val grant=pending?.takeIf{it.first==action}?.second?:return null
            pending=null;serial++
            if(!valid(grant))return null
            grant to serial
        }
        val renewed=verify(prior.event)?:return null
        return synchronized(lock){
            if(serial==ticket && prior.same(renewed)&&valid(prior)&&valid(renewed))Desk.ALERTS else null
        }
    }
}
