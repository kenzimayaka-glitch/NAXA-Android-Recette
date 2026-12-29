package cm.naxa.naxasecurity

import androidx.compose.runtime.*
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.material3.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import org.junit.*
import org.json.JSONObject
import org.json.JSONArray
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger

class VigilReportLocaleTest {
    @get:Rule val ui=createAndroidComposeRule<androidx.activity.ComponentActivity>()
    private val state=SecurityNativeState()
    @After fun cleanup(){VigilReadFixture.loopback=false;VigilReadFixture.reply=null}

    @Test fun light()=exercise(false)
    @Test fun dark()=exercise(true)
    private fun exercise(dark:Boolean) {
        check(ui.activity.resources.configuration.fontScale>=1.99f)
        fun id(i:Int)="00000000-0000-4000-8000-00000000000"+i
        val a=SecurityNativeSite(id(1),id(2),"A")
        state.session=SecurityNativeSession(VigilReadFixture.TOKEN,id(3),System.currentTimeMillis()+3600000,listOf(a))
        state.select(a)
        val data=JSONObject().put("site_id",a.id).put("organization_id",a.organization)
            .put("incidents",JSONObject().put("closed",3).put("total",4))
            .put("patrols",JSONObject().put("reviewed",0).put("total",0))
            .put("attendance",JSONObject().put("reviewed",1).put("total",2))
            .put("work",JSONObject().put("completed",1).put("total",1))
            .put("pending",JSONObject.NULL).put("alerts",true).put("events",false)
        var lang by mutableStateOf(VigilLocale.AR)
        var revised by mutableStateOf(false)
        var allowed by mutableStateOf(true)
        val wrong=JSONObject(data.toString()).put("organization_id",id(6))
        val theme=mutableStateOf(if(dark)SecurityAppearance.DARK else SecurityAppearance.LIGHT)
        val host=ui.activity
        ui.setContent {
            CompositionLocalProvider(LocalVigilWords provides lang,LocalAppearance provides theme,
                LocalLayoutDirection provides lang.direction,LocalSecurityNative provides state,
                LocalSecurityDisconnect provides { _:SecurityNativeSession->error("unexpected") }) {
                MaterialTheme(colorScheme=if(dark)darkColorScheme() else lightColorScheme()){
                    VigilSessionGuard(host) { Column(Modifier.verticalScroll(rememberScrollState())) {
                        if(revised) VigilReportRows(if(allowed)data else wrong) else LegacyReportRows(data)
                    } }
                }
            }
        }
        fun visible(s:String){ui.onAllNodesWithText(s,useUnmergedTree=true)[0].performScrollTo().assertIsDisplayed()}
        visible("Incidents clôturés")
        visible("Clôturés")
        ui.onNodeWithText("الحوادث المغلقة",useUnmergedTree=true).assertDoesNotExist()
        ui.runOnIdle {revised=true}
        val items=listOf(
            VigilLocale.FR to listOf("Incidents clôturés","Rondes vérifiées","Interventions terminées","Pointages vérifiés","Aucune activité","Clôturés","Non renseigné","Oui","Non"),
            VigilLocale.EN to listOf("Closed incidents","Reviewed patrols","Completed work","Reviewed check-ins","No activity","Closed","Not provided","Yes","No"),
            VigilLocale.FF to listOf("Caɗeele uddaaɗe","Dille ƴeewtaaɗe","Golleeji gasɗi","Naatgol ƴeewtaangol","Alaa golle","Udduɗaama","Humpitaaka","Eey","Alaa"),
            VigilLocale.AR to listOf("الحوادث المغلقة","الدوريات التي تمت مراجعتها","التدخلات المكتملة","سجلات الحضور التي تمت مراجعتها","لا يوجد نشاط","مغلق","غير محدد","نعم","لا"))
        for((language,labels) in items) {
            ui.runOnIdle {lang=language}
            labels.forEach {visible(it)}
            if(language!=VigilLocale.FR) {
                ui.onNodeWithText("Clôturés",useUnmergedTree=true).assertDoesNotExist()
                ui.onNodeWithText("Incidents clôturés",useUnmergedTree=true).assertDoesNotExist()
            }
            check(vigilMetrics(data,emptyList(),language).isEmpty())
            check(vigilMetrics(wrong,listOf(a),language).isEmpty())
            check(vigilMetrics(data,listOf(a),language).size==11)
            android.util.Log.i("VigilDelta","REPORT_OK "+language.tag+" "+dark)
        }
        check(verifiedShare("x",-1,2)==null&&verifiedShare("x",3,2)==null)
        check(verifiedShare("x",1,2)?.total==2L)
        ui.runOnIdle {allowed=false}
        visible("لا تتوفر مؤشرات لهذه الفترة.")
        ui.onNodeWithText("الحوادث المغلقة",useUnmergedTree=true).assertDoesNotExist()
    }
}
