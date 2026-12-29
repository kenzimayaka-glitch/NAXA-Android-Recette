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

class VigilRouteExpansionTest {
    @get:Rule val ui=createAndroidComposeRule<androidx.activity.ComponentActivity>()
    private val state=SecurityNativeState()
    @After fun cleanup(){VigilReadFixture.loopback=false;VigilReadFixture.reply=null}

    @Test fun relatedAndFields() {
        val host=ui.activity
        check(BuildConfig.DEBUG && host.resources.configuration.fontScale>=1.99f)
        val site=SecurityNativeSite("00000000-0000-4000-8000-000000000001","00000000-0000-4000-8000-000000000002","Test A")
        val calls=AtomicInteger()
        VigilReadFixture.reply={_,_->calls.incrementAndGet();error("Denied in isolated test")}
        state.session=SecurityNativeSession(VigilReadFixture.TOKEN,"00000000-0000-4000-8000-000000000003",System.currentTimeMillis()+3600000,listOf(site))
        state.select(site)
        val theme=mutableStateOf(SecurityAppearance.DARK)
        val lang=VigilLocale.AR
        var page by mutableStateOf(securityScreens.first())
        var opened=""
        ui.setContent {
            CompositionLocalProvider(LocalVigilWords provides lang,LocalAppearance provides theme,
                LocalLayoutDirection provides lang.direction,LocalSecurityNative provides state,
                LocalSecurityDisconnect provides { _:SecurityNativeSession->error("unexpected") }){
                MaterialTheme(colorScheme=if(theme.value==SecurityAppearance.DARK)darkColorScheme() else lightColorScheme()){
                    VigilSessionGuard(host){ key(page.id){SecurityDetail(page) {opened=it.id}} }
                }
            }
        }
        check(securityScreens.size==181 && securityScreens.map{it.id}.distinct().size==181)
        val list=ui.onNodeWithTag("vigil-detail")
        fun hit(caption:String) {
            val button=hasText(caption) and hasClickAction()
            list.performScrollToNode(button)
            ui.onAllNodes(button)[0].assertIsDisplayed().performClick()
        }
        val first=androidx.test.platform.app.InstrumentationRegistry.getArguments().getString("first")?.toInt()?:0
        for((n,target) in securityScreens.withIndex()){
            if(n<first) continue
            android.util.Log.i("VigilNav","RELATED_START "+target.id)
            val dark=n%2==0
            ui.runOnIdle {
                opened=""
                page=target
                theme.value=if(dark)SecurityAppearance.DARK else SecurityAppearance.LIGHT
            }
            val id=target.id
            val direct=vigilPaths.getValue(id).ids
            val others=securityScreens.filter{it.bulk==target.bulk && it.id!=id && it.id !in direct}
            check(others.isNotEmpty())
            val last=others.last()
            val fields=lang.guideFields(id,"")
            check(fields.none{it.isBlank()||it.startsWith("EN · ")})
            if(fields.isNotEmpty()){
                hit("إظهار الحقول المرجعية")
                val fieldTag="reference-field-"+id+"-0"
                list.performScrollToNode(hasTestTag(fieldTag))
                ui.onNodeWithTag(fieldTag).assertTextEquals(fields.first()).assertIsDisplayed()
                list.performScrollToIndex(0)
                list.performScrollToNode(hasTestTag(fieldTag))
                ui.onNodeWithTag(fieldTag).assertTextEquals(fields.first()).assertIsDisplayed()
                hit("إخفاء الحقول المرجعية")
            }
            if(n<103) {
                android.util.Log.i("VigilNav","RESTORED_OK "+id+" "+fields.size+" "+dark)
                continue
            }
            hit("الشاشات ذات الصلة")
            list.performScrollToKey(last.id)
            val caption=lang.title(last)
            ui.onAllNodes(hasText(caption) and hasClickAction())[0].assertIsDisplayed().performClick()
            ui.runOnIdle {
                check(opened==last.id)
                check(host.window.attributes.flags and android.view.WindowManager.LayoutParams.FLAG_SECURE!=0)
            }
            hit("إخفاء الشاشات ذات الصلة")
            list.performScrollToNode(hasText("الشاشات ذات الصلة"))
            android.util.Log.i("VigilNav","RELATED_OK "+id+" "+last.id+" "+fields.size+" "+dark)
        }
        android.util.Log.i("VigilNav","CLOSED_CALLS "+calls.get())
    }
}
