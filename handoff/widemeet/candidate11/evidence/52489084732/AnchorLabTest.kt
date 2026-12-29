package cm.naxa.widemeet

import android.os.Build
import android.os.SystemClock
import androidx.activity.BackEventCompat
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import cm.naxa.widemeet.auth.RoomGateway
import cm.naxa.widemeet.auth.Session
import cm.naxa.widemeet.auth.Workspace
import java.util.UUID
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class AnchorLabTest {
    @get:Rule val ui = createAndroidComposeRule<ComponentActivity>()

    private fun id() = UUID.randomUUID().toString()
    private val space = Workspace(id(), "enterprise", "QA", "staff", true)
    private val now = System.currentTimeMillis()
    private val session = Session(
        "WIDEMEET", "q".repeat(64), id(), id(), now + 300000,
        now, now, SystemClock.elapsedRealtime(), false, space.id, listOf(space)
    )
    private val roomId = id()
    private val host = id()

    @Before fun localOnly() {
        check(Build.HARDWARE in setOf("ranchu", "goldfish"))
        check(BuildConfig.WIDEMEET_AUTH_URL ==
            "https://127.0.0.1:1/functions/v1/widemeet-auth")
    }

    private fun room(
        state: String = "scheduled",
        title: String = "Lotus",
        lobby: String = "none",
        rev: Long = 1L,
        ref: String = roomId
    ) = JSONObject()
        .put("id", ref).put("title", title)
        .put("status", state).put("revision", rev)
        .put("hostId", host).put("response", "accepted")
        .put("lobbyRequired", state == "open")
        .put("lobbyStatus", lobby)
        .put("endMs", now + 300000).put("serverNowMs", now)


    @Test fun longListCommittedBackRestoresPosition(){
        val scrolling=androidx.compose.foundation.ScrollState(0)
        val g=RoomGateway(BuildConfig.WIDEMEET_AUTH_URL)
        val entries=JSONArray()
        repeat(55){ i->entries.put(room(title="Meeting $i",ref=if(i==36)roomId else id()))}
        var lists=0
        ui.setContent{MaterialTheme{CompositionLocalProvider(LocalRouteScroll provides scrolling){
            Column(Modifier.verticalScroll(scrolling)){
                RoomPanelContent(true,g,session,space,request={op,p,_->
                    when(op){
                        "list"->{lists++;entries}
                        "read"->{check(p.getString("room_id")==roomId);room(title="Short")}
                        else->error("write")
                    }
                })
            }
        }}}
        val target="Meeting 36 — Scheduled"
        val row=ui.onNodeWithText(target)
        row.performScrollTo().assertIsDisplayed()
        ui.waitForIdle()
        val before=scrolling.value
        check(before>800)
        val y=row.fetchSemanticsNode().boundsInWindow.top
        row.performClick()
        ui.waitUntil(8000){ui.onAllNodesWithText("Short").fetchSemanticsNodes().isNotEmpty()}
        ui.waitForIdle()
        check(scrolling.value<before)
        ui.runOnUiThread{ui.activity.onBackPressedDispatcher.onBackPressed()}
        ui.waitForIdle()
        row.assertIsDisplayed()
        check(kotlin.math.abs(scrolling.value-before)<=1 && kotlin.math.abs(row.fetchSemanticsNode().boundsInWindow.top-y)<=1f)
        check(lists==1)
    }
    @Test fun returnFocusToSelectedPeer(){
        val auth=cm.naxa.widemeet.auth.AuthGateway(ui.activity,BuildConfig.WIDEMEET_AUTH_URL)
        val first=id();val other=id()
        val api:suspend(String,JSONObject)->JSONObject={action,p->
            when(action){
                "center-contacts"->JSONObject().put("items",JSONArray().put(JSONObject().put("display_name","Other").put("member_id",other)).put(JSONObject().put("display_name","Chosen").put("member_id",first)))
                "center-thread"->{check(p.getString("peer_id")==first);JSONObject().put("items",JSONArray())}
                "center-presence"->JSONObject().put("visible",false)
                else->JSONObject().put("items",JSONArray())
            }
        }
        ui.setContent{MaterialTheme{Column(Modifier.verticalScroll(rememberScrollState())){
            val input=androidx.compose.ui.platform.LocalInputModeManager.current
            SideEffect { input.requestInputMode(androidx.compose.ui.input.InputMode.Keyboard) }
            PrivateWorkspaceChat(true,auth,session,{},transport=api){}
        }}}
        val peer=ui.onNodeWithText("Chosen")
        peer.performScrollTo().performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.RequestFocus)
        peer.assertIsFocused().performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.OnClick)
        ui.onNodeWithText("Back to contacts").performScrollTo().performClick()
        ui.waitForIdle()
        peer.assertIsDisplayed().assertIsFocused()
        ui.onNodeWithText("Other").assertIsNotFocused()
    }
}
