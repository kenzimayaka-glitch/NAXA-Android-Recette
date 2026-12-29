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

class TimelineLabTest {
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



    @Test fun lateThreadChecksBothPartiesAndKeepsPosition(){
        val auth=cm.naxa.widemeet.auth.AuthGateway(ui.activity,BuildConfig.WIDEMEET_AUTH_URL)
        val peer=id()
        val ids=List(12){id()}
        val scroll=androidx.compose.foundation.ScrollState(0)
        val next=CompletableDeferred<Unit>()
        val bad=CompletableDeferred<Unit>()
        val count=AtomicInteger()
        val api:suspend(String,JSONObject)->JSONObject={op,p->
            when(op){
                "center-contact-profile"->JSONObject().put("display_name","Chosen")
                "center-thread"->{
                    check(p.getString("peer_id")==peer)
                    val step=count.incrementAndGet()
                    when(step){2->next.await();3->bad.await()}
                    val a=JSONArray()
                    repeat(if(step==1)10 else if(step==2)11 else 12){i->
                      a.put(JSONObject().put("sender_id",peer).put("recipient_id",if(i==11)id() else session.memberId)
                        .put("body","Submission $i").put("id",ids[i]).put("created_at",java.time.Instant.ofEpochMilli(now+i*1500L).toString()))
                    }
                    JSONObject().put("items",a)
                }
                else->JSONObject().put("items",JSONArray())
            }
        }
        ui.setContent{MaterialTheme{CompositionLocalProvider(LocalMeetingMotion provides true){
            Column(Modifier.verticalScroll(scroll)){
                PrivateWorkspaceChat(true,auth,session,{},initialPeerId=peer,transport=api){}
            }
        }}}
        try{
            ui.onNodeWithText("Submission 7").performScrollTo()
            ui.waitForIdle()
            val y=scroll.value
            check(y>0)
            ui.waitUntil(15000){count.get()==2}
            next.complete(Unit)
            ui.waitUntil(6000){ui.onAllNodesWithText("Submission 10").fetchSemanticsNodes().isNotEmpty()}
            ui.waitForIdle()
            check(kotlin.math.abs(scroll.value-y)<=1)
            val old=ui.onNodeWithText("Submission 9").fetchSemanticsNode().positionInRoot.y
            check(ui.onNodeWithText("Submission 10").fetchSemanticsNode().positionInRoot.y>old)
            ui.waitUntil(15000){count.get()==3}
            bad.complete(Unit)
            ui.waitUntil(7500){ui.onAllNodesWithText("Retry conversation").fetchSemanticsNodes().isNotEmpty()}
            ui.onNodeWithText("Submission 10").assertDoesNotExist()
            ui.onNodeWithText("Submission 11").assertDoesNotExist()
        }finally{next.complete(Unit);bad.complete(Unit)}
    }
    @Test fun rtlAnnouncementsTrackRecoveryAndWithdrawal(){
        val signal=mutableStateOf("reconnecting")
        ui.setContent{MaterialTheme{
            CompositionLocalProvider(LocalArabic provides true,LocalMeetingMotion provides false){
                MeetingConnectionHeading(signal.value,false)
            }
        }}
        fun announced(label:String){
            val node=ui.onNodeWithText(label)
            node.assertIsDisplayed()
            check(node.fetchSemanticsNode().config[androidx.compose.ui.semantics.SemanticsProperties.LiveRegion]==androidx.compose.ui.semantics.LiveRegionMode.Polite)
        }
        announced("جارٍ إعادة الاتصال…")
        ui.runOnIdle{signal.value="connected"}
        announced("متصل بالاجتماع")
        ui.runOnIdle{signal.value="disconnected"}
        announced("انتهى الاتصال")
        ui.onNodeWithText("متصل بالاجتماع").assertDoesNotExist()
    }
    @Test fun admissionDenialAnnouncedWithoutOpeningControls(){
        val g=RoomGateway(BuildConfig.WIDEMEET_AUTH_URL)
        val gate=CompletableDeferred<Unit>()
        var calls=0
        ui.setContent{MaterialTheme{Column(Modifier.verticalScroll(rememberScrollState())){
            RoomPanelContent(true,g,session,space,center="rooms",request={op,p,_->
                when(op){
                    "list"->JSONArray().put(room("open"))
                    "read"->room("open")
                    "command"->{check(p.getString("action")=="lobby_request");calls++;gate.await();room("open",lobby="rejected",rev=2)}
                    else->error("denied")
                }
            })
        }}}
        try{
            ui.onNodeWithText("Lotus — Open").performScrollTo().performClick()
            ui.onNodeWithText("Request to join").performScrollTo().performClick()
            ui.waitUntil(5000){calls==1}
            ui.onNodeWithText("Request to join").assertIsNotEnabled()
            ui.onNodeWithText("Raise hand").assertDoesNotExist()
            gate.complete(Unit)
            ui.waitUntil(6000){ui.onAllNodesWithText("Admission declined").fetchSemanticsNodes().isNotEmpty()}
            val node=ui.onNodeWithText("Admission declined")
            check(node.fetchSemanticsNode().config[androidx.compose.ui.semantics.SemanticsProperties.LiveRegion]==androidx.compose.ui.semantics.LiveRegionMode.Polite)
            ui.onNodeWithText("Raise hand").assertDoesNotExist()
            check(calls==1)
        }finally{gate.complete(Unit)}
    }
}
