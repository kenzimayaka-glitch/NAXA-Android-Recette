package com.jobly.android.partners

import java.net.URI
import java.util.concurrent.ScheduledThreadPoolExecutor
import java.util.concurrent.TimeUnit

// Presentation only. No transport, persistence or autostart. Android 8+.
// The trusted host supplies its server clock and an independent rights decision.
// These decisions must NEVER be deserialized from an item or supplied by a user.
internal enum class Source(val label:String, val terms:String, val ttlMs:Long, val maxRows:Int) {
    HIMALAYAS("Himalayas","https://himalayas.app/terms#113",3_600_000,20),
    REMOWORK("RemoWork","https://remowork.life/job-feeds",900_000,100),
    WWR("We Work Remotely","https://weworkremotely.com/remote-job-rss-feed",0,100)
}
internal enum class Use { DISPLAY, MEMORY_TTL, JOB, AI, APPLY, API, JOB_POSTING, SYNDICATION }
internal fun permits(source:Source,use:Use):Boolean = when(use) {
    Use.DISPLAY -> true
    Use.MEMORY_TTL -> source.ttlMs>0
    else -> false
}
internal class Permit(val source:Source,val terms:String,val country:String,
    val decision:String,val until:Long,val scope:Set<Use>)

// A complete replacement of the approved CM projection for one source.
// A trusted reducer must first check source closure, raw location restrictions,
// any contrary residency clauses, and provenance of the employer reference.
// Unknown fields, including raw bodies, never enter the presentation cache.
internal class Snapshot(val sequence:Long,val observedAt:Long,val complete:Boolean,
    val rows:List<Map<String,Any>>)

internal class PartnerCard internal constructor(
    val sourceLabel:String,val title:String,val company:String,val excerpt:String?,
    internal val originalLink:String,val validUntil:Long,
    val providerExpiresAt:Long?
) {
    val country="CM"
    val remote=true
    val applicationReady=false
}
internal class Frame internal constructor(val cards:List<PartnerCard>,val refreshAt:Long?) {
    // These are screen counts, never receipts of first publication.
    val remoteVisible=cards.size
    val localContribution=0
    val localStock:Int?=null
}

internal fun partnerSource(key:String):Source?=when(key){
    "himalayas"->Source.HIMALAYAS
    "remowork"->Source.REMOWORK
    "weworkremotely"->Source.WWR
    else->null
}
private val plainId=Regex("[A-Za-z0-9_-]{1,128}")
private val invalidText=Regex("""[<>@\p{Cc}\p{Cf}]|https?://|www\.|(?:\d[ .()-]?){8}""",RegexOption.IGNORE_CASE)
private val unsafeEncoding=Regex("""%(?:2f|5c|00|0d|0a|2e|25)""",RegexOption.IGNORE_CASE)
private val commonFields=setOf("id","title","company","mode","state","kind","employerRef","requisitionRef")
private val optionalFields=setOf("employerRef","requisitionRef","expiresAt")

private fun sourceLink(source:Source,value:String):Boolean {
    if(value.length !in 10..768 || value.any{it.code !in 33..126} || unsafeEncoding.containsMatchIn(value))return false
    val url=runCatching{URI(value)}.getOrNull()?:return false
    if(url.scheme!="https" || url.rawUserInfo!=null || url.port != -1 || url.rawFragment!=null ||
        url.rawAuthority!=url.host || url.rawPath==null || url.normalize()!=url)return false
    return when(source){
        Source.HIMALAYAS->url.host=="himalayas.app" &&
            Regex("/companies/[A-Za-z0-9_-]+/jobs/[A-Za-z0-9_-]+").matches(url.rawPath) &&
            (url.rawQuery==null || url.rawQuery=="utm_source=api")
        Source.REMOWORK->url.host=="remowork.life" &&
            Regex("/jobs/[A-Za-z0-9_-]{1,128}(/[A-Za-z0-9_%-]{1,360})?/?").matches(url.rawPath) &&
            (url.rawQuery==null || Regex("utm_source=[a-zA-Z0-9_-]{1,80}").matches(url.rawQuery))
        Source.WWR->url.host=="weworkremotely.com" &&
            Regex("/remote-jobs/[A-Za-z0-9_-]{1,360}").matches(url.rawPath) && url.rawQuery==null
    }
}

private fun clean(s:String,max:Int)=s.isNotBlank() && s==s.trim() && s.length<=2*max &&
    s.codePointCount(0,s.length)<=max && !invalidText.containsMatchIn(s) &&
    s.toByteArray(Charsets.UTF_8).toString(Charsets.UTF_8)==s
private fun allowsCM(v:Any?):Boolean {
    val countries=v as? List<*> ?:return false
    // Reduced CM projection. Mixed lists must use normalized country codes.
    // Reject free-text exclusions, regions and worldwide fallback even alongside CM.
    return countries.size in 1..250 && countries.all{
        it=="Cameroon" || it=="Cameroun" || (it is String && it.length==2 && it.all{ch->ch in 'A'..'Z'})
    } && countries.any{it=="CM" || it=="Cameroon" || it=="Cameroun"}
}
private class Entry(val source:Source,val id:String,val ref:Pair<String,String>?,val card:PartnerCard)
private fun project(source:Source,raw:Map<String,Any>,limit:Long,now:Long):Entry?{
    val (location,link)=when(source){
        Source.HIMALAYAS->"locationRestrictions" to "applicationLink"
        Source.REMOWORK->"where" to "link"
        Source.WWR->"region" to "link"
    }
    val keys=commonFields+setOf(location,link,"expiresAt")+
        if(source==Source.REMOWORK)setOf("summary") else emptySet()
    if(raw.size>keys.size || !keys.containsAll(raw.keys) || !raw.keys.containsAll(keys-optionalFields))return null
    if(!allowsCM(raw[location]) || raw["mode"]!="REMOTE" || raw["state"]!="OPEN" || raw["kind"]!="EMPLOI")return null
    val url=raw[link] as? String ?:return null
    if(!sourceLink(source,url))return null
    val title=raw["title"] as? String ?:return null
    val company=raw["company"] as? String ?:return null
    val id=raw["id"] as? String ?:return null
    if(!plainId.matches(id) || !clean(title,180) || !clean(company,180))return null
    val text=if(source==Source.REMOWORK)raw["summary"] as? String ?:return null else null
    if(text!=null&&!clean(text,300))return null
    val expiry=if("expiresAt" in raw || source==Source.HIMALAYAS)raw["expiresAt"] as? Long ?:return null else limit
    val end=minOf(limit,expiry)
    if(end<=now)return null
    val ref=if(raw.containsKey("employerRef")||raw.containsKey("requisitionRef")){
        val employer=raw["employerRef"] as? String ?:return null
        val job=raw["requisitionRef"] as? String ?:return null
        if(!plainId.matches(employer)||!plainId.matches(job))return null
        employer to job
    }else null
    return Entry(source,id,ref,PartnerCard(source.label,title,company,text,url,end,raw["expiresAt"] as? Long))
}

// Only one instance per authenticated Talent screen. No saved state or process cache.
// The scheduler wakes the host even without interaction. Foreground and click
// guards check the clock again, including after Android deep sleep.
internal class PartnerDisplay(
    private val serverNow:()->Long?,
    private val owner:Any,
    private val activeTalentCM:()->Any?,
    private val permit:(Source)->Permit?,
    private val invalidate:()->Unit
):AutoCloseable{
    private val scheduler=ScheduledThreadPoolExecutor(1){task->
        Thread(task,"jobly-partner-expiry").apply{isDaemon=true}
    }.apply{removeOnCancelPolicy=true}
    private var wake:java.util.concurrent.ScheduledFuture<*>?=null
    private var closed=false
    private var previous=0L
    private var generation=0L
    private val cache=mutableMapOf<Source,List<Entry>>()
    private val revision=mutableMapOf<Source,Long>()
    private val seenTime=mutableMapOf<Source,Long>()
    private val decisions=mutableMapOf<Source,String>()
    // Keep only weak references to cards in the current view. In particular
    // the WWR payload is owned solely by the screen displaying this frame.
    private val visible=java.util.WeakHashMap<PartnerCard,Source>()
    private fun clear(){
        generation++
        wake?.cancel(false)
        wake=null
        cache.clear()
        visible.clear()
        decisions.clear()
    }
    private fun now():Long? {
        if(closed)return null
        val t=runCatching{serverNow()?.takeIf{activeTalentCM()===owner}}.getOrNull()
        if(t==null || t<previous || t<=0 || t>253402300799000L){
            clear()
            return null
        }
        previous=t
        return t
    }
    private fun right(s:Source,t:Long):Permit? {
        val p=runCatching{permit(s)}.getOrNull() ?:return null
        if(p.source!=s || p.terms!=s.terms || p.country!="CM" || p.until<=t ||
            !plainId.matches(p.decision) || p.scope!=Use.values().filter{permits(s,it)}.toSet())return null
        return p
    }
    private fun purge(t:Long){
        for(s in Source.values()){
            val grant=right(s,t)
            if(grant==null || decisions[s]!=grant.decision){
                cache.remove(s)
                decisions.remove(s)
                visible.entries.removeAll{it.value==s}
                continue
            }
            cache[s]?.let{rows->cache[s]=rows.filter{it.card.validUntil in (t+1)..grant.until}}
            visible.entries.removeAll{it.value==s && it.key.validUntil !in (t+1)..grant.until}
        }
    }
    private fun frame(t:Long,once:List<Entry> = emptyList()):Frame{
        purge(t)
        visible.clear()
        val ids=mutableSetOf<Pair<Source,String>>()
        val links=mutableSetOf<String>()
        val refs=mutableSetOf<Pair<String,String>>()
        val cards=mutableListOf<PartnerCard>()
        for(s in Source.values()){
            val grant=right(s,t)?:continue
            if(decisions[s]!=grant.decision)continue
            for(e in if(s==Source.WWR)once else cache[s].orEmpty()){
                val c=e.card
                if(c.validUntil !in (t+1)..grant.until)continue
                val identity=s to e.id
                val address=c.originalLink.substringBefore('?').trimEnd('/')
                val newId=ids.add(identity)
                val newLink=links.add(address)
                val newRef=e.ref?.let{refs.add(it)}?:true
                if(!newId||!newLink||!newRef)continue
                cards.add(c)
                visible[c]=s
            }
        }
        val at=(cards.asSequence()+cache.values.asSequence().flatten().map{it.card}).minOfOrNull{it.validUntil}
        val marker=++generation
        wake?.cancel(false)
        wake=at?.let{scheduler.schedule({
            val update=synchronized(this){
                if(marker!=generation||closed)false else{
                    now()?.let{frame(it)}
                    true
                }
            }
            if(update)invalidate()
        },it-t,TimeUnit.MILLISECONDS)}
        return Frame(cards.toList(),at)
    }
    @Synchronized fun replace(s:Source,snapshot:Snapshot):Frame{
        val t=now()?:return Frame(emptyList(),null)
        val seq=snapshot.sequence
        if(seq<=(revision[s]?:0L))return frame(t)
        revision[s]=seq
        cache.remove(s)
        decisions.remove(s)
        val grant=right(s,t)?:return frame(t)
        val stamp=snapshot.observedAt
        if(!snapshot.complete || snapshot.rows.size>s.maxRows || stamp<=0 || stamp>t ||
            stamp<(seenTime[s]?:0L))return frame(t)
        seenTime[s]=stamp
        // 60 s is a local display lifetime for the live RSS frame, not a WWR cache.
        val limit=minOf(grant.until,stamp+if(s==Source.WWR)60_000L else s.ttlMs)
        if(limit<=t)return frame(t)
        val accepted=snapshot.rows.mapNotNull{project(s,it,limit,t)}
        decisions[s]=grant.decision
        if(s==Source.WWR)return frame(t,accepted)
        cache[s]=accepted
        return frame(t)
    }
    @Synchronized fun resume():Frame=now()?.let{frame(it)}?:Frame(emptyList(),null)
    @Synchronized fun destination(card:PartnerCard):String? {
        val t=now()?:return null
        purge(t)
        val s=visible[card]?:return null
        val grant=right(s,t)?:return null
        return card.originalLink.takeIf{decisions[s]==grant.decision && card.validUntil in (t+1)..grant.until}
    }
    @Synchronized override fun close(){
        closed=true
        clear()
        revision.clear()
        seenTime.clear()
        scheduler.shutdownNow()
    }
}
