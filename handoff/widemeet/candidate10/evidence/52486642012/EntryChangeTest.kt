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

class EntryChangeTest {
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

     fun assistanceInterruptedWithIme(){
        tap("login")
        ui.waitForIdle()
        val a=ui.activity
        val before=frame()
        val id=n("login-id")
        id.performScrollTo().performClick().performTextInput("QA-WM-28")
        ui.waitUntil(8000){ime()>device.displayHeight/8}
        id.assertIsFocused()
        check(frame()==before)
        val forgot=ui.onNodeWithText("Mot de passe oublié ?")
        // Action d’accessibilité sans transfert préalable du focus.
        ui.mainClock.autoAdvance=false
        try {
            forgot.performSemanticsAction(SemanticsActions.OnClick){check(it())}
            var halfway=false
            ui.waitUntil(9000){
                ui.mainClock.advanceTimeByFrame()
                val v=progress()
                halfway=v>.05f && v<.92f
                halfway
            }
            check(halfway && frame()==before)
            ui.runOnUiThread { a.onBackPressedDispatcher.onBackPressed() }
            ui.mainClock.advanceTimeBy(650)
            check(progress()==0f)
            check(frame()==before)
        } finally {ui.mainClock.autoAdvance=true}
        ui.waitUntil(7000){ime()<=device.displayHeight/8}
        ui.waitForIdle()
        n("assist-title").assertDoesNotExist()
        n("login-id").performScrollTo().assertTextContains("QA-WM-28")
            .assertIsEnabled().performClick().performTextInput("A")
        ui.waitUntil(7000){ime()>device.displayHeight/8}
        check(device.pressBack())
        ui.waitUntil(7000){ime()<=device.displayHeight/8}
        n("login-id").assertTextContains("A",substring=true)
        check(ui.activity===a && !a.isFinishing && frame()==before)
    }

     fun profileTargetsDoNotMoveWhenReversed(){
        tap("entry-personal")
        ui.waitForIdle()
        val options=listOf("entry-personal","entry-company")
        fun bounds()=options.map { n(it).fetchSemanticsNode().boundsInWindow }
        val original=bounds()
        val head=frame()
        ui.mainClock.autoAdvance=false
        try {
            for(tag in listOf("entry-company","entry-personal")){
                n(tag).performSemanticsAction(SemanticsActions.OnClick){check(it())}
                repeat(7){
                    ui.mainClock.advanceTimeByFrame()
                    check(bounds()==original && frame()==head)
                    options.forEach { n(it).assertHeightIsAtLeast(48.dp) }
                }
                n(tag).assertIsSelected()
            }
            ui.mainClock.advanceTimeBy(320)
            check(bounds()==original)
        }finally{ui.mainClock.autoAdvance=true}
        ui.waitForIdle()
        n("entry-personal").assertIsSelected()
        n("entry-company").assertIsNotSelected()
        n("entry-photo-join").assertExists()
        check(!ui.activity.getSharedPreferences("widemeet.appearance.v1",0)
            .getBoolean("entry_company",false))
    }

     fun translationGuestCancelsAndReturnsToSameHelp(){
        n("menu").performClick()
        tap("menu-item-16")
        val link=ui.onNodeWithText("Changer la langue")
        link.performScrollTo().assertIsDisplayed().performClick()
        ui.waitForIdle()
        n("signin-title").assertExists()
        n("login-id").assertIsEnabled()
        ui.runOnUiThread { ui.activity.onBackPressedDispatcher.onBackPressed() }
        ui.waitForIdle()
        n("signin-title").assertDoesNotExist()
        n("help-route-back").assertExists()
        link.performScrollTo().assertIsDisplayed()
        n("help-route-back").performScrollTo().performClick()
        ui.waitForIdle()
        n("login").assertExists()
    }

     fun deniedLoginRemainsEditableAndErrorClears(){
        val requests=AtomicInteger()
        val release=CompletableDeferred<Unit>()
        val a=ui.activity
        val gateway=AuthGateway(a,BuildConfig.WIDEMEET_AUTH_URL)
        ui.runOnUiThread {
            a.setContent {
                MaterialTheme {
                    SignInContent(false,true,gateway,
                        {error("Unexpected session")},{error("Unexpected exit")}
                    ){_,_,_,_->
                        requests.incrementAndGet()
                        release.await()
                        throw IllegalStateException("Synthetic refusal")
                    }
                }
            }
        }
        ui.waitForIdle()
        n("login-id").performScrollTo().performTextInput("QA-WM")
        n("login-password").performScrollTo().performTextInput("Q".repeat(15))
        val submit=n("signin-submit")
        submit.performScrollTo().assertIsEnabled().performClick()
        try {
            ui.waitUntil(5000){requests.get()==1}
            submit.assertIsNotEnabled()
            n("login-password").assertIsNotEnabled()
        } finally {release.complete(Unit)}
        val message=ui.onNodeWithText("Connexion impossible.",substring=true)
        ui.waitUntil(6000){ui.onAllNodesWithText("Connexion impossible.",
            substring=true).fetchSemanticsNodes().isNotEmpty()}
        message.performScrollTo().assertIsDisplayed()
        n("login-id").assertTextContains("QA-WM")
        submit.assertIsEnabled()
        n("login-password").performScrollTo().assertIsEnabled()
            .performTextReplacement("R".repeat(16))
        ui.waitForIdle()
        message.assertDoesNotExist()
        submit.assertIsEnabled()
        check(requests.get()==1)
    }

    @Test fun guestFaqKeyboardThenExit(){
        n("menu").performClick()
        tap("menu-item-10")
        val field=ui.onNodeWithText("Rechercher dans l’aide")
        field.performScrollTo().performClick().performTextInput("rejoindre")
        ui.waitUntil(8000){ime()>device.displayHeight/8}
        ui.onNodeWithText("Comment rejoindre une réunion ?").assertExists()
        InstrumentationRegistry.getInstrumentation().sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_BACK)
        ui.waitUntil(7000){ime()<=device.displayHeight/8}
        ui.onNodeWithText("rejoindre").assertExists()
        n("help-route-back").assertExists()
        InstrumentationRegistry.getInstrumentation().sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_BACK)
        ui.waitUntil(7000){ui.onAllNodesWithTag("wm-login",true).fetchSemanticsNodes().isNotEmpty()}
        ui.waitForIdle()
        n("help-route-back").assertDoesNotExist()
        n("login").assertExists()
    }

     fun faqRotationKeepsFocusAndQuery(){
        n("menu").performClick()
        tap("menu-item-10")
        val field=ui.onNodeWithText("Rechercher dans l’aide")
        field.performScrollTo().performClick().performTextInput("rejoindre")
        ui.waitUntil(8000){ime()>device.displayHeight/8}
        field.assertIsFocused()
        val activity=ui.activity
        try{
            device.setOrientationLeft()
            ui.waitUntil(15000){device.displayWidth>device.displayHeight}
            ui.waitForIdle()
            check(activity===ui.activity)
            ui.onNodeWithText("rejoindre").assertIsFocused()
            ui.onNodeWithText("Comment rejoindre une réunion ?").assertExists()
            device.setOrientationNatural()
            ui.waitUntil(15000){device.displayHeight>device.displayWidth}
            ui.waitForIdle()
            ui.onNodeWithText("rejoindre").assertIsFocused()
            ui.onNodeWithText("Comment rejoindre une réunion ?").assertExists()
            check(activity===ui.activity && !activity.isFinishing)
        }finally{
            device.setOrientationNatural()
            device.unfreezeRotation()
        }
    }
}
