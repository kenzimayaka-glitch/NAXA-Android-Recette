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

class VigilSiteOfferTest {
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

    @Test fun oneSiteFromQuoteToRevocation() {
        val api=SecurityNativeApi
        val context=InstrumentationRegistry.getInstrumentation().targetContext
        runBlocking {
            val data=fixture("start",JSONObject().put("locale","fr"))
            fun id()=UUID.randomUUID().toString()
            suspend fun login(role:String):SecurityNativeSession {
                val x=data.getJSONObject(role)
                return api.login(x.getString("email"),x.getString("password")).also { check(it.user==x.getString("id")) }
            }
            val lead=login("supervisor")
            val agent=login("operator")
            val reader=login("observer")
            val site=reader.sites.single()
            val other=lead.sites.single { it.id!=site.id }
            suspend fun tx(s:SecurityNativeSession,op:String,ref:String="",where:SecurityNativeSite=site,event:String=id()) =
                api.transaction(s,where,op,event,"fr",ref)
            val roles=api.siteMembers(lead,site).associate { it.user to it.role }
            check(roles[lead.user]=="manager" && roles[agent.user]=="agent" && roles[reader.user]=="viewer")
            check(!api.billingStatus(lead,site).getBoolean("can_allocate"))
            check(runCatching { api.billingStatus(reader,site) }.isFailure)
            val plans=tx(lead,"offers").getJSONObject("plans")
            check(plans.length()==3)
            for(plan in listOf("Essentiel","Business","Professional")) {
                for(annual in listOf(false,true)) {
                    val period=if(annual) "annual" else "monthly"
                    val count=if(plan=="Essentiel") 1 else 2
                    val quote=tx(lead,"estimate","$plan/$period/$count")
                    check(quote.getString("currency")=="XAF" && !quote.getBoolean("charged"))
                    check(quote.getInt("total")==SecurityDomain.quote(plan,annual))
                    check(quote.getInt("total")==plans.getJSONArray(plan).getInt(if(annual)1 else 0))
                }
            }
            check(runCatching { tx(lead,"estimate","Essentiel/monthly/2") }.isFailure)
            check(runCatching { tx(lead,"estimate","Enterprise/annual/1") }.isFailure)
            check(runCatching { tx(reader,"estimate","Business/annual/1") }.isFailure)
            check(tx(reader,"accept_terms","LAB-1/yes").getString("state")=="accepted")
            val detail=JSONObject().put("kind","camera").put("reference","LAB-01").put("label","Mire")
                .put("manufacturer","Lab").put("model","Mire").put("firmware","1")
            check(runCatching { api.deviceProvision(agent,site,id(),"register",detail) }.isFailure)
            val device=api.deviceProvision(lead,site,id(),"register",detail)
            check(!device.getBoolean("transport_configured") && !device.getBoolean("compatibility_verified"))
            val grant=tx(lead,"media_allow",reader.user).getString("event_id")
            val mark=tx(reader,"media_read",grant)
            check(mark.getBoolean("synthetic") && mark.getString("png").startsWith("iVBOR"))
            check(tx(lead,"media_remove",grant).getString("state")=="removed")
            check(runCatching { tx(reader,"media_read",grant) }.isFailure)
            val route=data.getString("patrol")
            check(runCatching { VigilPatrolReceipt(context).start(agent,site,route,"fr") }.isFailure)
            check(VigilPatrolReceipt(context).start(agent,site,route,"fr").getString("id")==route)
            val incident=tx(agent,"incident_receive","EXERCISE").getString("event_id")
            check(tx(agent,"incident_ack",incident).getString("state")=="acknowledged")
            check(runCatching { tx(agent,"incident_close",incident) }.isFailure)
            check(runCatching { tx(lead,"case_status",incident,other) }.isFailure)
            check(tx(lead,"incident_close",incident).getString("state")=="closed")
            val ticket=id()
            check(runCatching { tx(agent,"report_ticket",incident,event=ticket) }.isFailure)
            check(tx(agent,"report_ticket",incident,event=ticket).getString("state")=="open")
            val review=tx(lead,"ticket_status",ticket)
            check(review.getLong("due")-review.getLong("created")==3600L)
            check(tx(lead,"ticket_resolve",ticket).getString("state")=="resolved")
            val report=tx(lead,"private_export",ticket).getJSONObject("report")
            check(report.getBoolean("synthetic") && report.getString("incident")==incident && report.getString("ticket")==ticket)
            check(tx(lead,"revoke",agent.user).getString("state")=="revoked")
            check(runCatching { tx(agent,"case_status",incident) }.isFailure)
            check(api.siteMembers(lead,site).none { it.user==agent.user })
            check(api.siteMembers(lead,other).any { it.user==agent.user })
        }
    }

    @Test fun publishedPlansAndCalculatorAgreeAtDoubleFont() {
        val site=SecurityNativeSite(UUID(0,901).toString(),UUID(0,902).toString(),"Laboratoire")
        val state=SecurityNativeState().apply {
            session=SecurityNativeSession(VigilReadFixture.TOKEN,UUID(0,903).toString(),System.currentTimeMillis()+3600000,listOf(site))
            select(site)
        }
        val languages=listOf(VigilLocale.FR,VigilLocale.EN,VigilLocale.FF,VigilLocale.AR)
        val position=mutableStateOf(0)
        rule.setContent {
            val locale=languages[position.value/2]
            val dir=if(locale==VigilLocale.AR) androidx.compose.ui.unit.LayoutDirection.Rtl else androidx.compose.ui.unit.LayoutDirection.Ltr
            val colors=if(position.value%2==0) androidx.compose.material3.lightColorScheme() else androidx.compose.material3.darkColorScheme()
            val target=if(position.value%2==0) "B1.17" else "B1.18"
            CompositionLocalProvider(LocalSecurityNative provides state, LocalVigilWords provides locale,
                androidx.compose.ui.platform.LocalLayoutDirection provides dir) {
                MaterialTheme(colorScheme=colors) { key(position.value) {
                    Column(Modifier.verticalScroll(rememberScrollState())) {
                        SecurityBusinessPanel(securityScreens.single { it.id==target })
                    }
                } }
            }
        }
        fun visible(t:String)=rule.onNodeWithText(t).performScrollTo().assertIsDisplayed()
        for(i in 0..7) {
            rule.runOnIdle { position.value=i }
            val locale=languages[i/2]
            val month=locale.choose("mois","month","lewru")
            val year=locale.choose("an","year","hitaande")
            val annual=locale.choose("Annuel","Annual","Kala hitaande")
            for(label in listOf(month,year,annual,locale.eligibilityLabel(false),locale.eligibilityLabel(true))) check(!label.contains("EN ·"))
            visible("Essentiel — 5 000 FCFA / $month · 60 000 FCFA / $year")
            visible("Business — 20 000 FCFA / $month · 200 000 FCFA / $year")
            visible("Professional — 50 000 FCFA / $month · 500 000 FCFA / $year")
            val scope=locale.panel("Essentiel : un site. Business/Professional : multisite. Aucun impact sur les alarmes locales.")
            check(scope.contains("ERP") && scope.contains("Vigil") && !scope.contains("EN ·"))
            visible(scope)
            visible("5000 FCFA")
            rule.onAllNodes(hasSetTextAction()).onFirst().performScrollTo().performTextReplacement("2")
            visible(locale.eligibilityLabel(false))
            visible("Business").performClick()
            visible(locale.eligibilityLabel(true))
            visible("20000 FCFA")
            visible(annual).performClick()
            visible("200000 FCFA")
            visible("Professional").performClick()
            visible("500000 FCFA")
            visible(annual).performClick()
            visible("50000 FCFA")
            visible("Essentiel").performClick()
            visible(annual).performClick()
            visible("60000 FCFA")
            android.util.Log.i("VigilSite","OFFER_OK "+locale.tag+" "+(if(i%2==0)"light" else "dark"))
        }
    }
}
