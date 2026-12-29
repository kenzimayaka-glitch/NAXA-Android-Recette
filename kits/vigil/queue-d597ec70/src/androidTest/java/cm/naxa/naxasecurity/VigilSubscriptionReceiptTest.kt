package cm.naxa.naxasecurity

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.*
import org.json.JSONObject
import org.junit.*
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

class VigilSubscriptionReceiptTest {
    @get:Rule val rule=createComposeRule()
    @Before fun enable() { VigilReadFixture.loopback=true }
    @After fun disable() { VigilReadFixture.loopback=false }

    private suspend fun fixture(path:String,data:JSONObject):JSONObject=withContext(Dispatchers.IO) {
        val c=URL("http://127.0.0.1:18763/lab/"+path).openConnection() as HttpURLConnection
        try {
            c.connectTimeout=5000
            c.readTimeout=10000
            c.doOutput=true
            c.requestMethod="POST"
            c.setRequestProperty("Content-Type","application/json")
            c.outputStream.use { it.write(data.toString().toByteArray()) }
            JSONObject(c.inputStream.bufferedReader().use { it.readText() })
        } finally { c.disconnect() }
    }

    @Test fun subscriptionPeriodAndRetry() {
        val api=SecurityNativeApi
        runBlocking {
            val data=fixture("start",JSONObject().put("locale","fr"))
            suspend fun actor(role:String):SecurityNativeSession {
                val x=data.getJSONObject(role)
                return api.login(x.getString("email"),x.getString("password"))
            }
            val manager=actor("supervisor")
            val viewer=actor("observer")
            val site=viewer.sites.single()
            val other=manager.sites.single { it.id!=site.id }
            fun id()=UUID.randomUUID().toString()
            fun ref(number:Long)=UUID(0L,number).toString()
            suspend fun allocate(number:Long, p:String="Business", event:String=id(),
                actor:SecurityNativeSession=manager,where:SecurityNativeSite=site) =
                api.allocateSubscription(actor,where,event,ref(number),p,"annual")
            check(api.billingStatus(manager,site).getJSONArray("history").length()==0)
            // The exact previous response validator is included below only in androidTest.
            val bad=api.previousValidator(manager,site,id(),ref(4),"Business","annual")
            check(bad.getString("period")=="monthly")
            android.util.Log.i("VigilSite","CHECK OLD_ACCEPTED_PERIOD_MISMATCH")
            for (target in 4L..7L) {
                val result=runCatching { allocate(target) }
                check(result.exceptionOrNull() is IllegalStateException)
            }
            android.util.Log.i("VigilSite","CHECK WRONG_PERIOD_MISSING_SCOPE_DATES_REJECTED")
            check(runCatching { allocate(3) }.isFailure)
            check(runCatching { allocate(1,actor=viewer) }.isFailure)
            check(runCatching { allocate(1,where=other) }.isFailure)
            check(api.billingStatus(manager,site).getJSONArray("history").length()==0)
            val event=id()
            check(runCatching { allocate(1,event=event) }.isFailure)
            check(api.billingStatus(manager,site).getJSONArray("history").length()==1)
            check(runCatching { allocate(2,"Professional",event) }.isFailure)
            val first=allocate(1,event=event)
            check(runCatching { allocate(1) }.isFailure)
            val next=allocate(2,"Professional")
            check(first.getString("ends_at")==next.getString("starts_at"))
            val fresh=actor("supervisor")
            val status=api.billingStatus(fresh,other)
            check(status.getString("current_plan")=="Business" && status.getString("next_plan")=="Professional")
            check(!status.getBoolean("erp_entitled") && status.getBoolean("multisite_entitled"))
            check(status.getJSONArray("history").length()==2)
            android.util.Log.i("VigilSite","CHECK NO_EARLY_ERP_OR_DUPLICATE")
        }
    }
}

private suspend fun SecurityNativeApi.previousValidator(s:SecurityNativeSession,site:SecurityNativeSite,id:String,target:String,plan:String,period:String):JSONObject=withContext(Dispatchers.IO){
  checkScope(s,site);require(plan in setOf("Essentiel","Business","Professional")&&period in setOf("monthly","annual"));val p=JSONObject().put("p_org",site.organization).put("p_site",site.id).put("p_event",SecurityNativeContract.uuid(id)).put("p_operation","subscription").put("p_target",SecurityNativeContract.uuid(target)).put("p_detail",JSONObject().put("plan",plan).put("period",period));val v=JSONObject(call("/rest/v1/rpc/sec_service_action",s.token,p));check(v.optString("organization_id")==site.organization&&v.optString("site_id")==site.id&&v.optString("actor_id")==s.user&&v.optString("event_id")==id&&v.optString("target_id")==target&&v.optString("operation")=="subscription"&&v.optString("state")=="allocated"&&v.optString("plan")==plan);check(java.time.Instant.parse(v.getString("ends_at")).isAfter(java.time.Instant.parse(v.getString("starts_at"))));v
 }
