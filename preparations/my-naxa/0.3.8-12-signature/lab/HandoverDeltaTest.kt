package cm.naxa.mynaxa

import android.content.ClipData
import android.content.ClipboardManager
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.SecureFlagPolicy
import kotlinx.coroutines.Dispatchers
import org.junit.After
import org.junit.Rule
import org.junit.Test
import java.io.IOException

/** Ephemeral emulator only. No device data, capture, external intents or network. */
class HandoverDeltaTest {
    @get:Rule val ui = createAndroidComposeRule<ComponentActivity>()
    private val cover = mutableStateOf(false)
    private var priorLanguage = false
    private fun node(tag:String) = ui.onNodeWithTag(tag)
    private fun ready(tag:String) {
        ui.waitUntil(12000) { ui.onAllNodes(hasTestTag(tag) and isEnabled()).fetchSemanticsNodes().size==1 }
    }
    private fun press(tag:String) {
        ready(tag)
        node(tag).performScrollTo().performSemanticsAction(SemanticsActions.OnClick)
    }
    private fun mount(ar:Boolean, panel:@Composable () -> Unit) {
        ui.runOnUiThread {
            priorLanguage = StaffLanguage.arabic
            StaffLanguage.arabic = ar
            val window = ui.activity.window
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
            check(window.attributes.flags and WindowManager.LayoutParams.FLAG_SECURE != 0)
        }
        ui.setContent {
            CompositionLocalProvider(
                LocalLayoutDirection provides if(ar) LayoutDirection.Rtl else LayoutDirection.Ltr,
                LocalDensity provides Density(LocalDensity.current.density,2f)
            ) {
                StaffAppearance(ar) {
                    Column(Modifier.verticalScroll(rememberScrollState())) { panel() }
                    if(cover.value) Dialog(onDismissRequest={}, properties=DialogProperties(
                        securePolicy=SecureFlagPolicy.SecureOn)) { Text("QA") }
                }
            }
        }
    }
    @After fun restore() { ui.runOnUiThread { StaffLanguage.arabic = priorLanguage } }
    private fun interrupt() {
        ui.runOnIdle { cover.value=true }
        ui.waitUntil(12000) { !ui.activity.hasWindowFocus() }
        ui.runOnIdle { cover.value=false }
        ui.waitUntil(12000) { ui.activity.hasWindowFocus() }
        ui.waitForIdle()
    }
    private fun service(lab:ReceiptTransport):StaffApi {
        val api=lab.client()
        mount(false) { ServicesPanel(api,true,{error("unexpected refusal")},Dispatchers.Main.immediate) }
        press("ns-open")
        ready("ns-owner")
        node("ns-owner").performScrollTo().performTextReplacement("Synthetic owner")
        node("ns-org").performScrollTo().performTextReplacement("Synthetic organization")
        press("ns-identity")
        press("ns-consent")
        press("ns-create")
        return api
    }
    private fun exercise(prefix:String,ar:Boolean,id:String,digits:String) {
        val masked=if(ar) "الرمز مخفي" else "Code hidden"
        val shown=if(ar) "تم عرض الرمز السري" else "Private code displayed"
        ready("$prefix-reveal")
        ui.onNodeWithContentDescription(masked).assertExists()
        press("$prefix-reveal")
        val semantics=ui.onNodeWithContentDescription(shown).fetchSemanticsNode().config
        check(!semantics.contains(SemanticsProperties.Text) || semantics[SemanticsProperties.Text].none { it.text.contains(digits) })
        interrupt()
        ui.onNodeWithContentDescription(masked).assertExists()
        press("$prefix-share")
        ready("$prefix-preview")
        val preview=node("$prefix-preview").performScrollTo().fetchSemanticsNode().config[SemanticsProperties.Text].single().text
        check(preview.lines().size==3 && preview.lines()[1].endsWith(id))
        check(preview.lines()[2].startsWith(if(ar) "افتح الدخول الأول" else "Open First sign-in"))
        check(!preview.lines()[2].contains(digits) && !preview.contains("://") && !preview.contains("wa.me"))
        node("$prefix-whatsapp").performScrollTo().assertIsDisplayed()
        ui.onNodeWithText(if(ar) "إلغاء" else "Cancel").performScrollTo().performClick()
        node("$prefix-preview").assertDoesNotExist()
        press("$prefix-share")
        ready("$prefix-preview")
        interrupt()
        node("$prefix-preview").assertDoesNotExist()
        node("$prefix-whatsapp").assertDoesNotExist()
    }
    @Test fun servicesEnglishLight() {
        val lab=ReceiptTransport()
        service(lab)
        exercise("ns",false,"NS-0123456789AB",lab.digits)
        press("ns-copy-id")
        val clip=checkNotNull(ui.activity.getSystemService(ClipboardManager::class.java))
        ui.runOnIdle { clip.setPrimaryClip(ClipData.newPlainText("qa","replacement")) }
        press("ns-share")
        ready("ns-preview")
        ui.runOnIdle {
            check(clip.primaryClipDescription?.label?.toString()=="qa")
            clip.setPrimaryClip(ClipData.newPlainText("",""))
        }
        check(lab.count==1)
    }
    @Test fun servicesLostResponseIsReviewOnly() {
        val lab=ReceiptTransport()
        val normal=lab.reply
        lab.reply={ body -> if(body.get("action")=="create") throw IOException("UNAVAILABLE") else normal(body) }
        val api=service(lab)
        ready("ns-review")
        val ref=checkNotNull(api.lastServicesTrace()).id
        press("ns-close")
        press("ns-open")
        press("ns-review")
        ready("ns-login")
        check(api.lastServicesTrace()?.id==ref && lab.count==1)
        node("ns-create").assertDoesNotExist()
        node("ns-reveal").assertDoesNotExist()
        node("ns-copy-code").assertDoesNotExist()
        node("ns-share").assertDoesNotExist()
    }
    @Test fun twoSitesArabicRtlDark() {
        val lab=Desk360Lab()
        val api=lab.client()
        val desk=checkNotNull(api.n360)
        mount(true) { N360Panel(api,desk,false,{error("unexpected refusal")},Dispatchers.Main.immediate) }
        for(k in listOf("open","order-"+lab.order,"verified","consent","site-"+lab.site1,"site-"+lab.site2,"create"))
            press("n360-"+k)
        ready("n360-reveal")
        check(lab.choices.length()==2 && (0..1).map { lab.choices.getString(it) }.toSet()==setOf(lab.site1,lab.site2))
        val before=lab.reads
        exercise("n360",true,lab.login,lab.digits)
        check(lab.creates==1 && lab.reads>=before+3)
    }
}
