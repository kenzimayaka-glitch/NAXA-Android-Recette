package cm.naxa.widemeet

import android.os.Build
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import cm.naxa.widemeet.auth.AuthGateway
import cm.naxa.widemeet.auth.SignInContent
import cm.naxa.widemeet.auth.WipeProgress
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.CompletableDeferred
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class TranslationLabTest {
    @get:Rule val ui=createAndroidComposeRule<MainActivity>()
    private val device get()=UiDevice.getInstance(
        InstrumentationRegistry.getInstrumentation())
    private fun n(tag:String)=ui.onNodeWithTag("wm-$tag",true)
    private fun tap(tag:String)=n(tag).performScrollTo().performClick()
    private fun frame()=listOf("signin-logo","access-controls").map {
        n(it).fetchSemanticsNode().boundsInWindow
    }
    private fun ime()=ui.runOnUiThread {
        checkNotNull(ViewCompat.getRootWindowInsets(ui.activity.window.decorView))
            .getInsets(WindowInsetsCompat.Type.ime()).bottom
    }
    private fun progress()=n("auth-surface").fetchSemanticsNode()
        .config[WipeProgress]
    @Before fun lab(){
        check(Build.HARDWARE in setOf("ranchu","goldfish"))
        check(BuildConfig.WIDEMEET_AUTH_URL==
            "https://127.0.0.1:1/functions/v1/widemeet-auth")
        check(ui.activity.window.attributes.flags and
            WindowManager.LayoutParams.FLAG_SECURE!=0)
        ui.waitForIdle()
        n("auth-fr").performClick()
        ui.waitForIdle()
    }


    @Test fun languageRoundTripRestoresTranslationFocus(){
        ui.runOnUiThread{
            ui.activity.dispatchKeyEvent(android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN,android.view.KeyEvent.KEYCODE_TAB))
            ui.activity.dispatchKeyEvent(android.view.KeyEvent(android.view.KeyEvent.ACTION_UP,android.view.KeyEvent.KEYCODE_TAB))
        }
        n("menu").performClick()
        tap("menu-item-16")
        val link=n("help-action")
        link.performScrollTo().performSemanticsAction(SemanticsActions.OnClick)
        n("auth-en").performClick()
        ui.waitForIdle()
        n("login-id").assertIsEnabled()
        ui.runOnUiThread{ui.activity.onBackPressedDispatcher.onBackPressed()}
        ui.waitForIdle()
        ui.onNodeWithText("Change language").assertExists()
        link.assertIsFocused()
        link.performSemanticsAction(SemanticsActions.OnClick)
        n("auth-fr").performClick()
        ui.runOnUiThread{ui.activity.onBackPressedDispatcher.onBackPressed()}
        ui.waitForIdle()
        ui.onNodeWithText("Changer la langue").assertExists()
        link.assertIsFocused()
        n("login-id").assertDoesNotExist()
    }
}
