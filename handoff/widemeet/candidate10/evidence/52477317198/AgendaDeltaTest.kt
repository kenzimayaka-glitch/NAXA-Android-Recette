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

class AgendaDeltaTest {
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

    private fun show(
        center: String,
        frame: ((Float) -> Unit)? = null,
        transport: suspend (String, JSONObject, Session) -> Any
    ) {
        val gateway = RoomGateway(BuildConfig.WIDEMEET_AUTH_URL)
        ui.setContent {
            MaterialTheme {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    CompositionLocalProvider(LocalRoomBackFrame provides frame) {
                        RoomPanelContent(
                            false, gateway, session, space,
                            center = center, request = transport
                        )
                    }
                }
            }
        }
    }

    private fun see(label: String) {
        ui.waitUntil(15000) {
            ui.onAllNodesWithText(label).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun click(label: String) {
        see(label)
        ui.onNodeWithText(label).performScrollTo().performClick()
    }

    private fun back() {
        ui.runOnUiThread { ui.activity.onBackPressedDispatcher.onBackPressed() }
        ui.waitForIdle()
    }

    @Test fun filteredDetailInterruptedThenCommittedReturn() {
        val calls = AtomicInteger()
        val frames = mutableListOf<Float>()
        val otherId = id()
        val ended = id()
        show("agenda", { frames.add(it) }) { op, body, actor ->
            check(actor.activeWorkspaceId == space.id)
            when (op) {
                "list" -> {
                    calls.incrementAndGet()
                    JSONArray().put(room())
                        .put(room(title = "Magnolia", ref = otherId))
                        .put(room("ended", "Lotus clos", ref = ended))
                }
                "read" -> {
                    check(body.getString("room_id") == roomId)
                    room()
                }
                else -> error("Unhandled operation")
            }
        }

        see("Lotus — Programmée")
        click("Programmée")
        ui.onNodeWithText("Rechercher une réunion")
            .performScrollTo().performTextInput("Lot")
        ui.onNodeWithText("Magnolia — Programmée").assertDoesNotExist()
        ui.onNodeWithText("Lotus clos — Terminée").assertDoesNotExist()
        click("Lotus — Programmée")
        see("Actualiser")

        if (Build.VERSION.SDK_INT >= 34) {
            val dispatcher = ui.activity.onBackPressedDispatcher
            ui.runOnUiThread {
                dispatcher.dispatchOnBackStarted(
                    BackEventCompat(0f, 160f, 0f, BackEventCompat.EDGE_LEFT)
                )
            }
            ui.waitForIdle()
            ui.runOnUiThread {
                dispatcher.dispatchOnBackProgressed(
                    BackEventCompat(100f, 160f, .56f, BackEventCompat.EDGE_LEFT)
                )
            }
            ui.waitUntil(5000) { frames.any { it in .54f.. .58f } }
            ui.runOnUiThread { dispatcher.dispatchOnBackCancelled() }
            ui.waitForIdle()
            ui.onNodeWithText("Actualiser").assertExists()
            ui.onNodeWithText("Lotus — Programmée").assertDoesNotExist()
        }

        back()
        see("Lotus — Programmée")
        ui.onNodeWithText("Programmée").assertIsSelected()
        ui.onNodeWithText("Lot", useUnmergedTree = true).assertExists()
        ui.onNodeWithText("Magnolia — Programmée").assertDoesNotExist()
        ui.onNodeWithText("Lotus clos — Terminée").assertDoesNotExist()
        check(calls.get() == 1)
    }

    @Test fun backWhileRequestPendingIgnoresLateGrant() {
        val sent = CompletableDeferred<Unit>()
        val release = CompletableDeferred<Unit>()
        val returned = CompletableDeferred<Unit>()
        val commands = AtomicInteger()
        try {
            show("rooms") { op, body, _ ->
                when (op) {
                    "list" -> JSONArray().put(room("open"))
                    "read" -> room("open")
                    "command" -> {
                        check(body.getString("action") == "lobby_request")
                        check(body.getString("room_id") == roomId)
                        check(body.getLong("expected_revision") == 1L)
                        commands.incrementAndGet()
                        withContext(NonCancellable) {
                            sent.complete(Unit)
                            release.await()
                            returned.complete(Unit)
                            room("open", "Accord tardif", "admitted", 2)
                        }
                    }
                    else -> error("Unhandled operation")
                }
            }
            click("Lotus — Ouverte")
            click("Demander à rejoindre")
            ui.waitUntil(8000) { sent.isCompleted }
            ui.onNodeWithText("Demander à rejoindre").assertIsNotEnabled()
            back()
            see("Lotus — Ouverte")
            release.complete(Unit)
            ui.waitUntil(8000) { returned.isCompleted }
            ui.waitForIdle()
            ui.onNodeWithText("Lotus — Ouverte").assertIsEnabled()
            ui.onNodeWithText("Accord tardif").assertDoesNotExist()
            ui.onNodeWithText("Lever la main").assertDoesNotExist()
            check(commands.get() == 1)
        } finally {
            release.complete(Unit)
        }
    }

    @Test fun latePollingGrantAfterLeavingWaitingRoomDoesNotReopen() {
        val poll = CompletableDeferred<Unit>()
        val release = CompletableDeferred<Unit>()
        val returned = CompletableDeferred<Unit>()
        val submitted = AtomicInteger()
        try {
            show("rooms") { op, body, _ ->
                when (op) {
                    "list" -> JSONArray().put(room("open"))
                    "command" -> {
                        check(body.getString("action") == "lobby_request")
                        submitted.incrementAndGet()
                        room("open", "Lotus", "waiting", 2)
                    }
                    "read" -> if (submitted.get() == 0) room("open")
                    else withContext(NonCancellable) {
                        poll.complete(Unit)
                        release.await()
                        returned.complete(Unit)
                        room("open", "Retour interdit", "admitted", 3)
                    }
                    else -> error("Unhandled operation")
                }
            }
            click("Lotus — Ouverte")
            click("Demander à rejoindre")
            see("En attente de l’organisateur")
            ui.waitUntil(15000) { poll.isCompleted }
            back()
            see("Lotus — Ouverte")
            release.complete(Unit)
            ui.waitUntil(8000) { returned.isCompleted }
            ui.waitForIdle()
            ui.onNodeWithText("Lotus — Ouverte").assertIsEnabled()
            ui.onNodeWithText("Retour interdit").assertDoesNotExist()
            ui.onNodeWithText("Lever la main").assertDoesNotExist()
            check(submitted.get() == 1)
        } finally {
            release.complete(Unit)
        }
    }
}
