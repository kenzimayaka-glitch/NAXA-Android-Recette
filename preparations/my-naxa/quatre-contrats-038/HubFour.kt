package cm.naxa.mynaxa
import cm.naxa.session.*
import cm.naxa.collect.*
import cm.naxa.logistics.MyNaxaContract
import cm.naxa.logistics.MyNaxaContract.Scope as LogisticsScope
import cm.naxa.logistics.MyNaxaContract.Action
import cm.naxa.logistics.MyNaxaContract.Role
import cm.naxa.logistics.MyNaxaContract.Plan
import cm.naxa.logistics.MyNaxaContract.Stage
import cm.naxa.logistics.MyNaxaContract.Grant
import cm.naxa.logistics.MyNaxaContract.Request as LogisticsRequest
import cm.naxa.logistics.MyNaxaContract.RequestState
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant
import java.security.KeyFactory
import java.security.interfaces.RSAPublicKey
import java.security.spec.X509EncodedKeySpec
import java.lang.reflect.Proxy
import java.util.UUID
import java.util.Base64
import java.net.Socket
import org.junit.Test

/** Qualification only. The four independently granted mandates are never inferred from a catalogue flag. */
class HubFour {
    private fun id()=UUID.randomUUID().toString()
    private fun denied(block:()->Unit){check(runCatching { block() }.isFailure)}
    private val products=listOf("naxa360","naxa_services","naxa_collect","naxa_logistics").associateWith{id()}
    private fun access(role:String,absent:String?=null):Scope {
        val rows=JSONArray()
        for((code,key) in products) if(code!=absent)rows.put(JSONObject().put("id",key).put("code",code).put("status","active"))
        return Scope.read(JSONObject().put("applications",rows).put("role",role).put("scope_revision",1))
    }

    @Test fun admissionAndWithdrawal() {
        val admin=access("administrator")
        check(admin.mayManage360() && admin.mayCreateServices())
        check(!access("administrator","naxa360").mayManage360() && !access("administrator","naxa_services").mayCreateServices())
        val support=access("support")
        check(!support.mayCreateServices() && !support.mayManage360())
        val desk=Desk360Lab()
        val ns=ReceiptTransport()
        var elapsed=0L
        val now=Instant.now().minusSeconds(1).truncatedTo(java.time.temporal.ChronoUnit.SECONDS)
        val date=java.time.format.DateTimeFormatter.ofPattern("EEE, dd MMM uuuu HH:mm:ss 'GMT'",java.util.Locale.US).withZone(java.time.ZoneOffset.UTC).format(now)
        val clock=ServerTime.fromResponse(listOf(date),emptyList(),0L,0L){elapsed}
        val port=N360Desk(clock,300000L,desk::control)
        val order=port.available().single()
        val ref=Ref360(order.id,id())
        val nsRequest=ServicesDraft(id(),"Laboratoire","Entreprise fictive",true,true).body()
        val nsId=nsRequest.getString("request_id")
        denied { check360Body(nsRequest) }
        val capabilities=ns.reply(JSONObject().put("action","capabilities"))
        check(servicesAvailable(capabilities))
        denied { orders360(capabilities) }
        denied { servicesAvailable(desk.capability()) }
        val v11=JSONObject(capabilities.toString())
        v11.getJSONArray("applications").getJSONObject(0).remove("services_activation_version")
        check(!servicesAvailable(v11))
        val journal=ServicesJournal()
        journal.start(nsId)
        val result=ns.reply(nsRequest)
        val delivery=checkNotNull(servicesReceipt(nsId,result,Instant.now()))
        check(!result.has("activation_code") && delivery.code==ns.digits && delivery.login.startsWith("NS-"))
        check(servicesReceipt(nsId,result,Instant.now())==null)
        val trace=servicesTrace(nsId,ns.reply(servicesQuery(nsId)))
        check(trace.login==delivery.login && trace.phase==ServicesPhase.CONFIRMED)
        journal.trace.set(trace)
        journal.close(nsId)
        denied { journal.start(nsId) }

        Socket("127.0.0.1",18642).use { pipe ->
            pipe.soTimeout=20000
            val input=pipe.getInputStream().bufferedReader()
            val output=pipe.getOutputStream().bufferedWriter()
            val hello=JSONObject(input.readLine())
            fun key(k:String)=KeyFactory.getInstance("RSA").generatePublic(
                X509EncodedKeySpec(Base64.getDecoder().decode(hello.getString(k)))) as RSAPublicKey
            val join=key("join")
            val notice=key("notice")
            check(!join.encoded.contentEquals(notice.encoded))
            fun rpc(o:JSONObject):JSONObject {
                output.write(o.toString());output.newLine();output.flush()
                return JSONObject(input.readLine())
            }
            val auth=JoinService(join, JoinPort { data ->
                val r=rpc(JSONObject().put("op","JOIN").put("body",data.decodeToString()))
                Receipt(r.getString("body").toByteArray(),r.getString("sig"))
            })
            val referral=id()
            check(auth.fetch(referral,true)==null)
            val assignment=checkNotNull(auth.fetch(referral,false))
            val site=assignment.target.site
            check(assignment.matches(assignment.target.url,assignment.target.key,site,assignment.actor))
            check(!assignment.matches(assignment.target.url,assignment.target.key,desk.site1,assignment.actor))
            ActiveJoin.enter(assignment)
            check(ActiveJoin.get()===assignment)
            val challenge=id()
            val signed=rpc(JSONObject().put("op","NOTICE").put("nonce",challenge))
            val body=signed.getString("body").toByteArray()
            val signature=signed.getString("sig")
            check(parseNotice(body,signature,notice,challenge,36,35).code==36)
            denied { parseNotice(body,signature,join,challenge,36,35) }
            denied { parseNotice(body,signature,notice,id(),36,35) }
            denied { port.create(order,ref,setOf(site),true,true,false) }
            check(desk.creates==0)
            val sites=setOf(desk.site1,desk.site2)
            val issued=port.create(order,ref,sites,true,true,false)
            val ticket=checkNotNull(issued.delivery)
            check(ticket.code==desk.digits && issued.state.sites==sites && issued.state.login!=delivery.login)
            denied { port.create(order,ref,sites,true,true,false) }
            check(desk.creates==1)
            denied { servicesTrace(nsId,desk.control(JSONObject().put("app","naxa360").put("version",1).put("action","status")
                .put("request_id",ref.request).put("order_id",ref.order))) }
            logistics(assignment,sites)
            check(rpc(JSONObject().put("op","WITHDRAW").put("ref",referral)).getBoolean("closed"))
            check(runCatching{auth.fetch(referral,false)}.exceptionOrNull() is Withdrawn)
            ActiveJoin.leave(assignment)
            check(ActiveJoin.get()==null)
            check(rpc(JSONObject().put("op","FINISH")).getBoolean("clean"))
            check(port.review(order,ref)==issued.state)
            check(port.revoke(issued.state,true).status=="revoked" && desk.revokes==1)
            elapsed=300001L
            check(port.remaining(ticket)<=0L)
            denied { port.available() }
            ns.revoked=true
            check(servicesTrace(nsId,ns.reply(servicesQuery(nsId))).phase==ServicesPhase.ENDED)
        }
    }

    private fun logistics(assignment:Assignment,sites:Set<String>) {
        val operator=LogisticsScope(id(),id(),id(),id(),1L)
        val auditor=operator.copy(actor=id())
        val now=Instant.now()
        fun grant(s:LogisticsScope,r:Role,a:Action)=Grant(s,r.code,false,setOf(a),now.minusSeconds(1),now.plusSeconds(120),null,1L)
        val sales=grant(operator,Role.COMMERCIAL,Action.REQUEST_ACTIVATION)
        val review=grant(auditor,Role.ADMIN,Action.REVIEW_ACTIVATION)
        val rights=mutableMapOf(operator to sales,auditor to review)
        val orders=mutableMapOf<String,LogisticsRequest>()
        val stages=mutableListOf<Stage>()
        val plan=Plan(operator,"ACCESS",44L,5L,10000L,"XAF",id(),true,now.minusSeconds(5),now.plusSeconds(120))
        var withdrawn=false
        val contract=MyNaxaContract.Source::class.java
        val store=Proxy.newProxyInstance(contract.classLoader,arrayOf(contract)){_,m,args->
            val s=args!![0] as LogisticsScope
            when(m.name) {
                "authority" -> rights[s]
                "eligiblePlan" -> plan
                "request" -> {
                    check(s==operator && args[2]==plan.code && args[3]==plan.version)
                    val key=args[1] as String
                    orders.getOrPut(key){LogisticsRequest(s,key,plan.code,plan.version,s.actor,RequestState.REQUESTED,id())}
                }
                "status" -> {
                    val row=orders.getValue(args[1] as String)
                    check(s==auditor && row.scope.copy(actor=s.actor)==s)
                    if(withdrawn) rights.remove(auditor)
                    row.copy(scope=s,state=RequestState.UNDER_REVIEW)
                }
                else -> error("invalid projection")
            }
        } as MyNaxaContract.Source
        val hub=MyNaxaContract(store,MyNaxaContract.Audit{stages.add(it.stage);true}){now}
        val ref=id()
        fun request(s:LogisticsScope)=hub.requestActivation(s,ref,plan.code,plan.version)
        denied { request(operator.copy(site=assignment.target.site,organisation=assignment.org)) }
        for(site in sites)denied { request(operator.copy(site=site)) }
        denied { request(auditor) }
        check(orders.isEmpty())
        val pending=request(operator)
        check(pending.state==RequestState.REQUESTED && request(operator)==pending && orders.size==1)
        denied { hub.activationStatus(operator,ref) }
        check(hub.activationStatus(auditor,ref).state==RequestState.UNDER_REVIEW)
        denied { hub.activationStatus(auditor.copy(tenant=id()),ref) }
        withdrawn=true
        denied { hub.activationStatus(auditor,ref) }
        check(stages.last()==Stage.DENIED && !rights.containsKey(auditor))
        rights.clear()
        denied { request(operator) }
        check(orders.size==1 && stages.count{it==Stage.RELEASED}==3)
    }
}
