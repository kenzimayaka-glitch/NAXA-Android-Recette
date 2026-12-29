package com.jobly.android.partners

import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicLong

private val H=Source.HIMALAYAS
private val R=Source.REMOWORK
private val W=Source.WWR
private const val BASE=1800000000000L
private fun grant(s:Source,until:Long=BASE+86400000L,terms:String=s.terms,
    country:String="CM",decision:String="synthetic",scope:Set<Use> = if(s==W)setOf(Use.DISPLAY) else setOf(Use.DISPLAY,Use.MEMORY_TTL))=
    Permit(s,terms,country,decision,until,scope)

private fun row(s:Source,n:Int=1):Map<String,Any>{
    val m=mutableMapOf<String,Any>("title" to "Poste témoin $n","company" to "Organisation fictive",
        "kind" to "EMPLOI","state" to "OPEN","mode" to "REMOTE","id" to "test-$n")
    when(s){
        Source.HIMALAYAS->{
            m["applicationLink"]="https://himalayas.app/companies/test/jobs/fixture-$n?utm_source=api"
            m["locationRestrictions"]=listOf("Cameroon")
            m["expiresAt"]=BASE+7200000L
        }
        Source.REMOWORK->{
            m["link"]="https://remowork.life/jobs/demo$n/role%20demo?utm_source=test"
            m["where"]=listOf("CM")
            m["summary"]="Extrait synthétique"
        }
        Source.WWR->{
            m["link"]="https://weworkremotely.com/remote-jobs/fixture-$n"
            m["region"]=listOf("Cameroun")
        }
    }
    return m
}
private class Bench:AutoCloseable{
    var time:Long?=BASE
    val owner=Any()
    var session:Any?=owner
    val rights=Source.values().associateWith{grant(it)}.toMutableMap()
    var seq=0L
    val view=PartnerDisplay({time},owner,{session},{rights[it]},{})
    fun update(s:Source,vararg data:Map<String,Any>,at:Long=BASE,full:Boolean=true)=
        view.replace(s,Snapshot(++seq,at,full,data.toList()))
    override fun close()=view.close()
}
private fun Frame.none()=check(cards.isEmpty() && remoteVisible==0 && localStock==null && localContribution==0)
private var passed=0
private fun trial(label:String,run:Bench.()->Unit){
    Bench().use{it.run()}
    println("PASS "+label)
    passed++
}
fun main(){
    trial("source and capability matrix"){
        check(listOf("jobspipe_cm","JobsPipe","fne","other","WWR","").all{partnerSource(it)==null})
        check(listOf("himalayas","remowork","weworkremotely").map(::partnerSource)==listOf(H,R,W))
        for(s in Source.values()){
            check(permits(s,Use.DISPLAY))
            check(permits(s,Use.MEMORY_TTL)==(s!=W))
            for(u in listOf(Use.JOB,Use.AI,Use.APPLY,Use.API,Use.JOB_POSTING,Use.SYNDICATION))check(!permits(s,u))
        }
    }
    trial("authority and scope fail closed"){
        rights.clear()
        update(H,row(H)).none()
        for(invalid in listOf(grant(R),grant(H,terms=""),grant(H,decision=""),grant(H,country="SN"),
            grant(H,until=BASE),grant(H,scope=setOf(Use.DISPLAY,Use.AI)),grant(H,scope=emptySet()))){
            rights[H]=invalid
            update(H,row(H)).none()
        }
        rights[W]=grant(W,scope=setOf(Use.DISPLAY,Use.MEMORY_TTL))
        update(W,row(W)).none()
    }
    trial("geography and remote employment only"){
        for((s,key) in listOf(H to "locationRestrictions",R to "where",W to "region")){
            for(v in listOf<Any>(emptyList<String>(),"CM",listOf("Worldwide"),listOf("Africa"),
                listOf("Not Cameroon"),listOf("CM","Not Cameroon"),listOf("CM","Worldwide"),listOf("SN"),listOf("CM",1)))update(s,row(s)+(key to v)).none()
            update(s,row(s)-key).none()
            check(update(s,row(s)+(key to listOf("SN","CM"))).remoteVisible==1)
            update(s).none()
            for(v in listOf("kind" to "STAGE","mode" to "HYBRID","mode" to "LOCAL","state" to "CLOSED"))
                update(s,row(s)+v).none()
        }
    }
    trial("source attribution and exact original destination"){
        for(s in Source.values()){
            val raw=row(s)
            val x=update(s,raw)
            val card=x.cards.single()
            check(card.sourceLabel==s.label && card.remote && !card.applicationReady && card.country=="CM")
            check(view.destination(card)==(raw["applicationLink"]?:raw["link"]))
            check(card.toString().contains("https://").not())
            check(x.localStock==null && x.localContribution==0 && x.remoteVisible==1)
            update(s).none()
            check(view.destination(card)==null)
        }
    }
    trial("deny new fields and private data"){
        for(s in Source.values()){
            for(field in listOf("html","description","body","salary","applicationReady","contact","email","jobPosting","ai","sourceUrl","applyUrl","countryOverride"))
                update(s,row(s)+(field to "no")).none()
            for(v in listOf("","<b>x</b>","x@example.invalid","https://example.invalid","a\u202Eb","a\nB","1234567890"))
                update(s,row(s)+("title" to v)).none()
        }
        update(H,row(H)+("summary" to "extrait")).none()
        update(W,row(W)+("summary" to "extrait")).none()
    }
    trial("RemoWork Unicode summary 300 accepted 301 denied"){
        val text="é".repeat(299)+"💼"
        check(update(R,row(R)+("summary" to text)).cards.single().excerpt==text)
        update(R,row(R)+("summary" to text+"!")).none()
        update(R,row(R)-"summary").none()
    }
    trial("reject redirects and non-canonical links"){
        for(s in Source.values()){
            val key=if(s==H)"applicationLink" else "link"
            val link=row(s).getValue(key) as String
            val host=link.substringAfter("//").substringBefore("/")
            for(bad in listOf(link.replace("https:","http:"),link.replace(host,host+".invalid"),
                link.replace(host,host+":443"),link.replace(host,"user@"+host),link.replace(host,host+"/../x"),
                link+"#abc",link+"?redirect=evil",link.replace(host,host+"/%2f"),"javascript:invalid"))
                update(s,row(s)+(key to bad)).none()
        }
    }
    trial("provider expiry and trusted observed time"){
        update(H,row(H)-"expiresAt").none()
        update(H,row(H)+("expiresAt" to BASE)).none()
        update(H,row(H),at=BASE+1).none()
        update(H,row(H),at=BASE-3600000L).none()
        val card=update(H,row(H)+("expiresAt" to BASE+500)).cards.single()
        time=BASE+500
        check(view.destination(card)==null)
        view.resume().none()
    }
    trial("different TTL and no read extension"){
        val h=update(H,row(H)).cards.single()
        val r=update(R,row(R)).cards.last()
        check(h.validUntil==BASE+3600000 && r.validUntil==BASE+900000)
        time=BASE+899999
        check(view.resume().cards.size==2)
        time=BASE+900000
        check(view.resume().cards.single()===h && view.destination(r)==null)
        time=BASE+3600000
        view.resume().none()
    }
    trial("current WWR frame only"){
        val card=update(W,row(W)).cards.single()
        check(card.validUntil==BASE+60000)
        view.resume().none()
        check(view.destination(card)==null)
    }
    trial("withdrawal replaces full set, partial fails closed, stale replay refused"){
        val two=update(R,row(R),row(R,2))
        val old=two.cards.first()
        check(update(R,row(R,2)).remoteVisible==1 && view.destination(old)==null)
        update(R,row(R,2),full=false).none()
        view.replace(R,Snapshot(1,BASE,true,listOf(row(R)))).none()
        update(R,row(R),at=BASE-1).none()
        update(R).none()
    }
    trial("revoke and screen owner change invalidate links"){
        val card=update(H,row(H)).cards.single()
        rights.remove(H)
        check(view.destination(card)==null)
        rights[H]=grant(H)
        view.resume().none()
        val next=update(H,row(H)).cards.single()
        session=Any()
        check(view.destination(next)==null)
        session=owner
        view.resume().none()
        update(H,row(H))
        view.close()
        view.resume().none()
    }
    trial("deduplicate identity, URL and verified employer requisition"){
        val ref=mapOf("employerRef" to "issuer","requisitionRef" to "ref-one")
        val copy=row(H)+ref
        val x=update(H,copy,copy,row(H,2)+("id" to "test-1"),copy+("id" to "alternate"))
        check(x.remoteVisible==1)
        val y=update(R,row(R)+ref,row(R,2)+ref+("requisitionRef" to "ref-two"))
        check(y.remoteVisible==2 && y.localContribution==0)
        check(y.cards.first().sourceLabel=="Himalayas")
        check(update(H).remoteVisible==2)
    }
    trial("oversize and expired contract"){
        view.replace(H,Snapshot(1,BASE,true,List(21){row(H,it)})).none()
        rights[R]=grant(R,until=BASE+200)
        val card=update(R,row(R)).cards.single()
        check(card.validUntil==BASE+200)
        time=BASE+200
        view.resume().none()
    }
    trial("loss or rollback of trusted clock"){
        update(H,row(H))
        time=BASE-1
        view.resume().none()
        time=BASE
        view.resume().none()
        update(R,row(R))
        time=null
        view.resume().none()
    }
    trial("automatic expiry wake without a click"){
        val t=AtomicLong(BASE)
        val who=Any()
        val alarm=CountDownLatch(1)
        PartnerDisplay(t::get,who,{who},{grant(it)},{alarm.countDown()}).use{v->
            val x=v.replace(H,Snapshot(1,BASE,true,listOf(row(H)+("expiresAt" to BASE+80))))
            t.addAndGet(81)
            check(alarm.await(3,TimeUnit.SECONDS))
            check(v.destination(x.cards.single())==null)
            v.resume().none()
        }
    }
    check(passed==16)
    println("JOBLY_PARTNERS_TESTS="+passed)
}
