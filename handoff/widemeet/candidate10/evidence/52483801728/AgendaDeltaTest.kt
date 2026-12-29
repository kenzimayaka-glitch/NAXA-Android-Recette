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

     fun filteredDetailInterruptedThenCommittedReturn() {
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

     fun oldPeriodDoesNotReplaceNewSummary() {
        val first = CompletableDeferred<Unit>()
        val release = CompletableDeferred<Unit>()
        val returned = CompletableDeferred<Unit>()
        val lead = Workspace(space.id, "enterprise", "QA", "promoteur", true)
        val admin = Session(
            "WIDEMEET", "r".repeat(64), id(), id(), now + 300000,
            now, now, SystemClock.elapsedRealtime(), false, lead.id, listOf(lead)
        )
        try {
            ui.setContent {
                MaterialTheme {
                    Column(Modifier.verticalScroll(rememberScrollState())) {
                        WorkspaceStatisticsContent(false, admin) { op, payload ->
                            when (op) {
                                "center-periodic-list" -> JSONObject()
                                    .put("preferences", JSONArray()).put("items", JSONArray())
                                "center-statistics" -> when (payload.getInt("days")) {
                                    30 -> withContext(NonCancellable) {
                                        first.complete(Unit)
                                        release.await()
                                        returned.complete(Unit)
                                        JSONObject().put("scope", "enterprise").put("total", 99)
                                    }
                                    7 -> JSONObject().put("scope", "own").put("total", 2)
                                    else -> error("Unexpected period")
                                }
                                else -> error("Unexpected action")
                            }
                        }
                    }
                }
            }
            ui.waitUntil(10000) { first.isCompleted }
            click("7 jours")
            see("Réunions que vous organisez")
            release.complete(Unit)
            ui.waitUntil(10000) { returned.isCompleted }
            ui.waitForIdle()
            ui.onNodeWithText("7 jours").assertIsSelected()
            ui.onNodeWithText("Réunions que vous organisez").assertExists()
            ui.onNodeWithText("Toutes les réunions de votre entreprise")
                .assertDoesNotExist()
            ui.onNodeWithText("Actualiser le bilan").assertIsEnabled()
        } finally {
            release.complete(Unit)
        }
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

     fun managerReviewAndLostCreationAck(){
        val admin=space.copy(role="manager")
        val actor=session.copy(workspaces=listOf(admin))
        val peer=id()
        val log=mutableListOf<String>()
        val sent=CompletableDeferred<Unit>()
        val gate=CompletableDeferred<Unit>()
        val transport:suspend(String,JSONObject,Session)->Any={op,p,_->
            when(op){
                "list"->JSONArray()
                "contacts"->JSONArray().put(JSONObject().put("member_id",peer).put("display_name","Invité Delta"))
                "create"->{
                    check(p.getJSONArray("invitees").length()==1 && p.getJSONArray("invitees").getString(0)==peer)
                    check(p.getString("title")=="Revue Delta")
                    check(p.getLong("scheduled_ms")==java.time.LocalDateTime.parse("2030-06-12T14:30").atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli())
                    log.add(p.toString())
                    if(log.size==1){sent.complete(Unit);gate.await();throw java.io.IOException()}
                    room(title="Revue confirmée",ref=p.getString("room_id"))
                }
                else->error("Unexpected operation")
            }
        }
        val g=RoomGateway(BuildConfig.WIDEMEET_AUTH_URL)
        ui.setContent{MaterialTheme{Column(Modifier.verticalScroll(rememberScrollState())){
            RoomPanelContent(false,g,actor,admin,initialCreate=true,request=transport)
        }}}
        try{
            see("Invité Delta")
            ui.onNodeWithTag("wm-agenda-title").performScrollTo().performTextInput("Revue Delta")
            val date=ui.onNodeWithTag("wm-agenda-date")
            date.performScrollTo().performTextInput("2030-06-11T08:00")
            date.performTextReplacement("2030-06-12T14:30")
            click("Invité Delta")
            see("Invités sélectionnés · 1")
            ui.onNodeWithTag("wm-agenda-review").assertExists()
            ui.onNodeWithTag("wm-agenda-create").performScrollTo().performClick()
            ui.waitUntil(6000){sent.isCompleted}
            check(log.size==1)
            ui.onNodeWithTag("wm-agenda-create").assertDoesNotExist()
            gate.complete(Unit)
            see("Réessayer la même création")
            ui.onNodeWithText("Revue confirmée").assertDoesNotExist()
            check(log.size==1)
            click("Réessayer la même création")
            see("Revue confirmée")
            check(log.size==2 && log.first()==log.last())
            ui.onNodeWithText("Réessayer la même création").assertDoesNotExist()
        }finally{gate.complete(Unit)}
    }

    @Test fun revokedRoleClosesAuthorizedPoll(){
        val grant=space.copy(role="manager")
        val actor=mutableStateOf(session.copy(workspaces=listOf(grant)))
        val g=RoomGateway(BuildConfig.WIDEMEET_AUTH_URL)
        var reads=0
        val read:suspend(String,JSONObject,Session)->Any={op,_,s->
            when(op){
                "list"->if(s.workspaces.single().role=="manager") JSONArray().put(room("open")) else JSONArray()
                "contacts"->JSONArray()
                "read"->{
                    reads++
                    room("open","Lotus","admitted").put("polls",JSONArray().put(JSONObject()
                        .put("id",id()).put("question","Choix Delta").put("kind","single").put("canVote",false)
                        .put("options",JSONArray().put("Premier").put("Second")).put("open",false)))
                }
                else->error("Unexpected write")
            }
        }
        ui.setContent{MaterialTheme{Column(Modifier.verticalScroll(rememberScrollState())){
            RoomPanelContent(false,g,actor.value,actor.value.workspaces.single(),center="polls",request=read)
        }}}
        click("Lotus — Ouverte")
        see("Choix Delta")
        ui.runOnIdle{actor.value=session}
        see("Aucune réunion dans cet espace.")
        ui.onNodeWithText("Choix Delta").assertDoesNotExist()
        ui.onNodeWithText("Lotus — Ouverte").assertDoesNotExist()
        check(reads>=1)
    }

    @Test fun admissionReplyForDifferentMeetingIsRejected(){
        var submitted=0
        show("rooms") { op,body,_->
            when(op){
                "list"->JSONArray().put(room("open"))
                "read"->room("open")
                "command"->{
                    check(body.getString("action")=="lobby_request")
                    submitted++
                    room("open","Mauvaise salle","admitted",2,ref=id())
                }
                else->error("unexpected")
            }
        }
        click("Lotus — Ouverte")
        click("Demander à rejoindre")
        ui.waitUntil(8000){
            ui.onAllNodesWithText("État de la réunion non vérifié.",substring=true).fetchSemanticsNodes().isNotEmpty()
        }
        ui.onNodeWithText("Mauvaise salle").assertDoesNotExist()
        check(submitted==1)
    }

     fun figureSeparatesPeriodsAndMissingValues(){
        val series=mutableStateOf<Triple<Int,Long?,Long>>(Triple(30,2L,10L))
        val frames=mutableListOf<Float>()
        ui.setContent{MaterialTheme{
            val (period,value,total)=series.value
            CompositionLocalProvider(LocalFigureFrame provides { f:Float->frames.add(f);Unit },LocalMeetingMotion provides true) {
                key(period){MeetingFigure("Meetings",value,total,true)}
            }
        }}
        fun verify(value:String,current:Float?){
            val s=ui.onNodeWithContentDescription("Meetings").fetchSemanticsNode().config
            check(s[androidx.compose.ui.semantics.SemanticsProperties.StateDescription]==value)
            val p=androidx.compose.ui.semantics.SemanticsProperties.ProgressBarRangeInfo
            if(current==null)check(!s.contains(p)) else check(s[p].current==current)
        }
        verify("2 out of 10",.2f)
        ui.runOnIdle { series.value=Triple(30,8L,10L) }
        verify("8 out of 10",.8f)
        ui.runOnIdle {
            check(frames.any{it>.2f&&it<.8f} && frames.last()==.8f)
            frames.clear()
            series.value=Triple(7,0L,10L)
        }
        verify("0 out of 10",0f)
        ui.runOnIdle { check(frames.isNotEmpty() && frames.all{it==0f});series.value=Triple(7,null,10L) }
        verify("Unavailable",null)
    }

     fun passRefusalRetryAndSingleSelectionWhilePending(){
        val personal=space.copy(kind="individual",role="owner")
        val actor=session.copy(workspaces=listOf(personal))
        val a=id();val b=id()
        var reads=0
        val gate=CompletableDeferred<Unit>()
        val creating=CompletableDeferred<Unit>()
        val attempts=mutableListOf<String>()
        val g=RoomGateway(BuildConfig.WIDEMEET_AUTH_URL)
        ui.setContent{MaterialTheme{Column(Modifier.verticalScroll(rememberScrollState())){
            RoomPanelContent(true,g,actor,personal,initialCreate=true,request={op,p,_->
                when(op){
                    "pass-list"->{
                        if(++reads==1)throw java.io.IOException()
                        JSONArray().put(JSONObject().put("id",a).put("capacity",7))
                            .put(JSONObject().put("id",b).put("capacity",21))
                    }
                    "list","contacts"->JSONArray()
                    "create"->{attempts.add(p.getString("pass_id"));creating.complete(Unit)
                        gate.await();throw java.io.IOException()}
                    else->error("Unauthorized action")
                }
            })
        }}}
        try{
            see("Could not check passes.")
            ui.onNodeWithTag("wm-agenda-title").performScrollTo().performTextInput("Pending")
            ui.onNodeWithTag("wm-agenda-date").performScrollTo().performTextInput("2030-06-11T08:00")
            ui.onNodeWithTag("wm-agenda-create").assertIsNotEnabled()
            click("Retry")
            see("7 participants")
            click("21 participants")
            ui.onNodeWithTag("wm-agenda-create").performScrollTo().performClick()
            ui.waitUntil(6000){creating.isCompleted}
            ui.onNodeWithText("7 participants").assertDoesNotExist()
            ui.onNodeWithTag("wm-agenda-create").assertDoesNotExist()
            gate.complete(Unit)
            see("The previous creation was not confirmed. Retry the same request.")
            check(reads==2 && attempts==listOf(b))
        }finally{gate.complete(Unit)}
    }

    @Test fun expiredInTransitCannotOpenAdmittedControls(){
        var measured=0L
        var submitted=0
        show("rooms"){ op,body,_->
            when(op){
                "list"->JSONArray().put(room("open"))
                "read"->room("open")
                "command"->{
                    check(body.getString("action")=="lobby_request")
                    submitted++
                    val reply=room("open","Accord périmé","admitted",2)
                        .put("serverNowMs",now).put("endMs",now+250)
                    val before=SystemClock.elapsedRealtime()
                    withContext(kotlinx.coroutines.Dispatchers.Default){kotlinx.coroutines.delay(900)}
                    measured=SystemClock.elapsedRealtime()-before
                    reply
                }
                else->error("unauthorized")
            }
        }
        click("Lotus — Ouverte")
        click("Demander à rejoindre")
        ui.waitUntil(7000) {
            ui.onAllNodesWithText("État de la réunion non vérifié.",substring=true).fetchSemanticsNodes().isNotEmpty() ||
            ui.onAllNodesWithText("Accord périmé").fetchSemanticsNodes().isNotEmpty()
        }
        check(measured>=850L)
        ui.onNodeWithText("Accord périmé").assertDoesNotExist()
        ui.onNodeWithText("Lever la main").assertDoesNotExist()
        ui.onNodeWithText("État de la réunion non vérifié.",substring=true).assertExists()
        check(submitted==1)
    }
     fun resetFiltersThenSeparateFailureFromEmpty(){
        var lists=0
        show("agenda"){ op,_,_->
            check(op=="list")
            when(++lists){
                1->JSONArray().put(room())
                2->throw java.io.IOException()
                3->JSONArray()
                else->error("duplicate")
            }
        }
        see("Lotus — Programmée")
        click("Programmée")
        ui.onNodeWithText("Rechercher une réunion").performScrollTo().performTextInput("Other")
        see("Aucune réunion ne correspond à ces critères.")
        click("Effacer les filtres")
        see("Lotus — Programmée")
        ui.onNodeWithText("Tous").assertIsSelected()
        ui.onNodeWithText("Other").assertDoesNotExist()
        click("Agenda")
        val failure="Action non confirmée. Actualisez et réessayez."
        see(failure)
        ui.onNodeWithText("Aucune réunion dans cet espace.").assertDoesNotExist()
        ui.onNodeWithText("Lotus — Programmée").assertDoesNotExist()
        click("Agenda")
        see("Aucune réunion dans cet espace.")
        ui.onNodeWithText(failure).assertDoesNotExist()
        check(lists==3)
    }

    @Test fun validAdmissionThenExpiredPollClosesControls(){
        val admitted=CompletableDeferred<Unit>()
        val poll=CompletableDeferred<Unit>()
        val gate=CompletableDeferred<Unit>()
        var submitted=0
        try {
            show("rooms"){op,p,_->
                when(op){
                    "list"->JSONArray().put(room("open"))
                    "command"->{
                        check(p.getString("action")=="lobby_request")
                        submitted++
                        admitted.complete(Unit)
                        room("open","Accès confirmé","admitted",2)
                    }
                    "read"->if(!admitted.isCompleted)room("open") else {
                        poll.complete(Unit)
                        gate.await()
                        room("open","Lecture expirée","admitted",3).put("endMs",now)
                    }
                    else->error("unexpected")
                }
            }
            click("Lotus — Ouverte")
            click("Demander à rejoindre")
            see("Accès confirmé")
            see("Lever la main")
            ui.waitUntil(12000){poll.isCompleted}
            gate.complete(Unit)
            ui.waitUntil(8000) {
                ui.onAllNodesWithText("État de la réunion non vérifié.",substring=true).fetchSemanticsNodes().isNotEmpty()
            }
            ui.onNodeWithText("Lecture expirée").assertDoesNotExist()
            ui.onNodeWithText("Accès confirmé").assertDoesNotExist()
            ui.onNodeWithText("Lever la main").assertDoesNotExist()
            check(submitted==1)
        }finally{gate.complete(Unit)}
    }
}
