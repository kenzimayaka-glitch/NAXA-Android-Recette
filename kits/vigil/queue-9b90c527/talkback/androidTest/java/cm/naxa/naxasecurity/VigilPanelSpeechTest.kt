package cm.naxa.naxasecurity

import android.app.UiAutomation
import android.content.Intent
import android.graphics.Rect
import android.os.SystemClock
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityManager
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Test
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.compose.material3.*
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.test.core.app.ActivityScenario

class VigilPanelSpeechTest {
    @Test fun reader() {
        val ins=InstrumentationRegistry.getInstrumentation()
        val ctx=ins.targetContext
        check(BuildConfig.DEBUG && android.os.Build.FINGERPRINT.contains("generic",true) ||
            (BuildConfig.DEBUG && android.os.Build.MODEL.contains("sdk",true)) ||
            (BuildConfig.DEBUG && android.os.Build.HARDWARE in setOf("ranchu","goldfish")))
        val ui=ins.getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)
        val service=ctx.getSystemService(AccessibilityManager::class.java)
        val app=ctx.packageName
        fun active()=service.isTouchExplorationEnabled && service.getEnabledAccessibilityServiceList(-1)
            .any { it.id.contains("talkback",true) }
        fun proof(s:String) { android.util.Log.i("VigilNewQA","PANEL_READER "+s) }
        fun until(step:String,test:()->Boolean) {
            val stop=SystemClock.elapsedRealtime()+15000L
            while(!test()){
                if(SystemClock.elapsedRealtime()>=stop){ proof("FAIL "+step);error(step) }
                SystemClock.sleep(130)
            }
        }
        val tag=checkNotNull(InstrumentationRegistry.getArguments().getString("lang"))
        val locale=VigilLocale.of(tag)
        check(tag==locale.tag && tag in listOf("en","ff-CM","ar","fr"))
        check(ctx.getSharedPreferences("vigil_display",0).edit().putString("language",tag).commit())
        until("service",::active)

        val index=listOf("fr","en","ff-CM","ar").indexOf(tag)+1
        check(index>0)
        val checks=listOf(
            listOf("B1.18","FCFA / mois","FCFA / month","FCFA / lewru","FCFA / شهر"),
            listOf("B1.21","tous les services Vigil","all Vigil services","carwe Vigil fof","جميع خدمات Vigil")
        )
        val site=SecurityNativeSite("00000000-0000-4000-8000-000000000001","00000000-0000-4000-8000-000000000002","Test")
        val state=SecurityNativeState()
        val current=mutableStateOf(checks[0].first())
        state.session=SecurityNativeSession(VigilReadFixture.TOKEN,"00000000-0000-4000-8000-000000000003",
            System.currentTimeMillis()+3600000,listOf(site))
        state.select(site)
        VigilReadFixture.reply={_,_->error("No network")}
        val scenario=ActivityScenario.launch(ComponentActivity::class.java)
        try {
            scenario.onActivity { host->
                host.window.addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
                check(host.resources.configuration.fontScale>=1.99f)
                host.setContent {
                    val theme=remember { mutableStateOf(SecurityAppearance.DARK) }
                    CompositionLocalProvider(LocalVigilWords provides locale,LocalAppearance provides theme,
                        LocalLayoutDirection provides locale.direction,LocalSecurityNative provides state,
                        LocalSecurityDisconnect provides { _:SecurityNativeSession -> error("unexpected session") }) {
                        MaterialTheme(colorScheme=darkColorScheme()) {
                            VigilSessionGuard(host) {
                                key(current.value) {
                                    Column(Modifier.verticalScroll(rememberScrollState())){
                                        SecurityBusinessPanel(securityScreens.single{it.id==current.value})
                                    }
                                }
                            }
                        }
                    }
                }
            }
        fun root()=ui.rootInActiveWindow?.takeIf{it.packageName?.toString()==app}
        fun nodes(n:AccessibilityNodeInfo):List<AccessibilityNodeInfo> =
            listOf(n)+(0 until n.childCount).flatMap { i->n.getChild(i)?.let{nodes(it)}.orEmpty() }
        fun named(n:AccessibilityNodeInfo,name:String) =
            n.contentDescription?.toString()?.lines()?.any { it.contains(name) }==true || n.text?.toString()?.lines()?.any { it.contains(name) }==true
        fun find(name:String)=root()?.let{ nodes(it).firstOrNull { n->n.isVisibleToUser && named(n,name) } }

            SystemClock.sleep(3500)
            for (row in checks) {
                val id=row.first()
                val expected=if(id=="B1.18") "Business — 20" else row[index]
                check(active())
                proof("REQUEST "+tag+" "+id)
                scenario.onActivity { current.value=id }
                until("load "+tag+" "+id){find(expected)!=null}
                SystemClock.sleep(500)
                val node=checkNotNull(find(expected))
                if(id=="B1.18") check(named(node,row[index])) else check(named(node,"ERP"))
                if(node.isAccessibilityFocused){
                    node.performAction(AccessibilityNodeInfo.ACTION_CLEAR_ACCESSIBILITY_FOCUS)
                    SystemClock.sleep(250)
                }
                val fresh=checkNotNull(find(expected))
                check(fresh.isAccessibilityFocused || fresh.performAction(AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS))
                until("focus "+tag+" "+id){
                    find(expected)?.isAccessibilityFocused==true ||
                        root()?.findFocus(AccessibilityNodeInfo.FOCUS_ACCESSIBILITY)?.let{named(it,expected)}==true
                }
                proof("FOCUS "+tag+" "+id)
                SystemClock.sleep(2900)
                check(active())
                proof("DONE "+tag+" "+id)
            }
        } finally { scenario.close();VigilReadFixture.reply=null }
    }
}
