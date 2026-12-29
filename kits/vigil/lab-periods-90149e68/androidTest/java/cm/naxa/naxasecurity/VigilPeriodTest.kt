package cm.naxa.naxasecurity

import androidx.compose.runtime.*
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.geometry.Size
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

class VigilPeriodTest {
    @get:Rule val ui=createAndroidComposeRule<androidx.activity.ComponentActivity>()
    private val state=SecurityNativeState()
    @After fun cleanup(){VigilReadFixture.loopback=false;VigilReadFixture.reply=null}

    // Pure drawing input only, no window or session pixels. Snippet copied from VigilReportRows.kt.
    @Test fun geometry() {
        val i=0
        val colors=listOf(Color.Red)
        for(dir in listOf(LayoutDirection.Rtl,LayoutDirection.Ltr))for(fraction in listOf(0f,0.25f,0.75f,1f)){
            val bitmap=android.graphics.Bitmap.createBitmap(100,7,android.graphics.Bitmap.Config.ARGB_8888)
            val canvas=androidx.compose.ui.graphics.Canvas(bitmap.asImageBitmap())
            CanvasDrawScope().draw(Density(1f),dir,canvas,Size(100f,7f)){
                        val width = size.width * fraction.coerceIn(0f, 1f)
                        val start = if (layoutDirection == androidx.compose.ui.unit.LayoutDirection.Rtl) size.width - width else 0f
                        drawRect(colors[i], topLeft=androidx.compose.ui.geometry.Offset(start,0f), size=size.copy(width=width))
            }
            for(x in 0..99){
                val filled=if(dir==LayoutDirection.Rtl) x>=100-100*fraction else x<100*fraction
                check(bitmap.getPixel(x,3)==if(filled) Color.Red.toArgb() else 0)
            }
        }
        android.util.Log.i("VigilNewQA","GEOMETRY_OK "+android.os.Build.VERSION.SDK_INT)
    }
    @Test fun light()=exercise(false)
    @Test fun dark()=exercise(true)
    private fun exercise(dark:Boolean) {
        val host=ui.activity
        check(BuildConfig.DEBUG && host.resources.configuration.fontScale>=1.99f)
        fun id(i:Int)="00000000-0000-4000-8000-00000000000"+i
        val a=SecurityNativeSite(id(1),id(2),"A")
        val b=SecurityNativeSite(id(4),id(2),"B")
        state.session=SecurityNativeSession(VigilReadFixture.TOKEN,id(3),System.currentTimeMillis()+3600000,listOf(a,b))
        state.select(a)
        val wrong=AtomicBoolean(false)
        val days=AtomicInteger(0)
        val calls=AtomicInteger(0)
        VigilReadFixture.reply={path,body->
            check(path=="/rest/v1/rpc/sec_site_report")
            val req=checkNotNull(body)
            check(req.getString("p_org")==a.organization && req.getString("p_site")==a.id)
            days.set(java.time.Duration.between(java.time.Instant.parse(req.getString("p_start")),java.time.Instant.parse(req.getString("p_end"))).toDays().toInt())
            calls.incrementAndGet()
            JSONObject().put("site_id",if(wrong.get()) b.id else a.id).put("organization_id",a.organization)
                .put("generated_at","2026-12-28T10:00:00Z")
                .put("incidents",JSONObject().put("closed",3).put("total",4))
                .put("patrols",JSONObject().put("reviewed",0).put("total",0)).toString()
        }
        val theme=mutableStateOf(if(dark)SecurityAppearance.DARK else SecurityAppearance.LIGHT)
        val lang=VigilLocale.AR
        ui.setContent {
            CompositionLocalProvider(LocalVigilWords provides lang,LocalAppearance provides theme,
                LocalLayoutDirection provides lang.direction,LocalSecurityNative provides state,
                LocalSecurityDisconnect provides { _:SecurityNativeSession->error("unexpected") }) {
                MaterialTheme(colorScheme=if(dark)darkColorScheme() else lightColorScheme()){
                    VigilSessionGuard(host) { Column(Modifier.verticalScroll(rememberScrollState())) {
                        SecurityBusinessPanel(securityScreens.single {it.id=="B5.28"})
                    } }
                }
            }
        }
        fun shown(label:String)=ui.onAllNodesWithText(label,useUnmergedTree=true)[0].performScrollTo().assertIsDisplayed()
        fun missing(label:String)=ui.onAllNodesWithText(label,useUnmergedTree=true).assertCountEquals(0)
        fun refresh(status:String){
            ui.onNodeWithTag("dossier-refresh").performScrollTo().assertIsEnabled().performClick()
            ui.waitUntil(15000L){ui.onAllNodes(hasTestTag("dossier-status") and hasText(status),useUnmergedTree=true).fetchSemanticsNodes().isNotEmpty()}
            ui.onNodeWithTag("dossier-status",true).performScrollTo().assertIsDisplayed()
        }
        val ok="حُمّلت البيانات المصرح بها."
        val name="الحوادث المغلقة"
        val export="تصدير بصيغة CSV"
        val entries=listOf(1 to "يوم واحد",7 to "٧ أيام",30 to "٣٠ يومًا",90 to "٩٠ يومًا",365 to "٣٦٥ يومًا")
        for((d,caption) in entries){
            val node=ui.onNodeWithText(caption).performScrollTo().assertIsDisplayed()
            node.performClick()
            ui.onNodeWithText(caption).assertIsSelected()
            missing("EN · "+d+" days")
            missing(name)
            refresh(ok)
            check(days.get()==d)
            shown(name)
            shown("لا يوجد نشاط")
            shown(export)
        }
        wrong.set(true)
        refresh("رُفضت القراءة أو تعذرت.")
        missing(name)
        missing(export)
        wrong.set(false)
        refresh(ok)
        shown(name)
        check(calls.get()==7)
        ui.runOnIdle {
            check(host.window.attributes.flags and android.view.WindowManager.LayoutParams.FLAG_SECURE!=0)
            state.select(b)
        }
        missing(export)
        missing(name)
        android.util.Log.i("VigilNewQA","PERIOD_OK "+android.os.Build.VERSION.SDK_INT+" "+dark)
    }
}
