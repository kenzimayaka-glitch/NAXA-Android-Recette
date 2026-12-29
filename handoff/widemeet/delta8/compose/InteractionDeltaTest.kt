package cm.naxa.widemeet

import android.os.Build
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.*
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

import androidx.activity.ComponentActivity
import androidx.activity.BackEventCompat
import cm.naxa.widemeet.auth.*
import android.os.SystemClock
import java.util.UUID
import org.json.JSONArray
import org.json.JSONObject
import kotlinx.coroutines.CompletableDeferred

class InteractionDeltaTest {
    @get:Rule val ui=androidx.compose.ui.test.junit4.createAndroidComposeRule<ComponentActivity>()
    @Before fun isolate() {
        check(Build.HARDWARE in setOf("ranchu","goldfish"))
        check(BuildConfig.WIDEMEET_AUTH_URL=="https://127.0.0.1:1/functions/v1/widemeet-auth")
    }

    private fun actor(role: String = "staff"): Session {
        fun id() = UUID.randomUUID().toString()
        val w = Workspace(id(), if (role == "owner") "individual" else "enterprise", "WM QA", role, true)
        val now = System.currentTimeMillis()
        return Session("WIDEMEET", "z".repeat(48), id(), id(), now + 300000L, now, now,
            SystemClock.elapsedRealtime(), false, w.id, listOf(w))
    }

    @Test fun roomNavigationInterruptedAndCommitted() {
        val nav=WideMeetNavigator()
        nav.select(1);nav.open("agenda");nav.open("rooms")
        nav.select(2);nav.open("salon");nav.select(1)
        val dispatcher=ui.activity.onBackPressedDispatcher
        ui.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MaterialTheme { WideMeetDestinations(nav,false,true){ route ->
                    Box(Modifier.fillMaxSize().testTag("route-"+route)){ Text(route) }
                } }
            }
        }
        val current=ui.onNodeWithTag("route-rooms")
        current.assertIsDisplayed()
        fun begin(edge:Int){
            ui.runOnIdle { dispatcher.dispatchOnBackStarted(BackEventCompat(1f,120f,0f,edge)) }
            ui.waitForIdle()
            ui.runOnIdle { dispatcher.dispatchOnBackProgressed(BackEventCompat(120f,120f,.58f,edge)) }
        }
        begin(BackEventCompat.EDGE_RIGHT)
        ui.waitForIdle()
        ui.onNodeWithTag("route-agenda").assertExists()
        ui.runOnIdle {check(nav.stacks[1].last()=="rooms");dispatcher.dispatchOnBackCancelled()}
        ui.waitForIdle()
        current.assertIsDisplayed()
        ui.onNodeWithTag("route-agenda").assertDoesNotExist()
        begin(BackEventCompat.EDGE_LEFT)
        ui.onNodeWithTag("route-agenda").assertExists()
        ui.runOnIdle {dispatcher.onBackPressed()}
        ui.waitForIdle()
        ui.onNodeWithTag("route-agenda").assertIsDisplayed()
        current.assertDoesNotExist()
        ui.runOnIdle {check(nav.selected==1&&nav.stacks[1].toList()==listOf("","agenda")&&nav.stacks[2].last()=="salon")}
    }
    @Test fun arabicGaugeInterruptedByMissingDenominator(){
        var n by mutableLongStateOf(7L)
        var total by mutableStateOf<Long?>(8L)
        val values=mutableListOf<Float>()
        ui.setContent {CompositionLocalProvider(LocalArabic provides true,LocalLayoutDirection provides LayoutDirection.Rtl,
            LocalMeetingMotion provides true, LocalFigureFrame provides {values.add(it)}) {
            MaterialTheme {MeetingFigure("A",n,total,false)}
        }}
        fun item()=ui.onNodeWithContentDescription("A").fetchSemanticsNode().config
        check(item()[SemanticsProperties.ProgressBarRangeInfo].current==.875f)
        ui.mainClock.autoAdvance=false
        ui.runOnIdle {n=1L}
        ui.mainClock.advanceTimeBy(160)
        ui.runOnIdle {check(values.last() in .126f.. .874f);total=null}
        ui.mainClock.advanceTimeBy(80)
        check(!item().contains(SemanticsProperties.ProgressBarRangeInfo))
        ui.runOnIdle {total=4L;n=3L}
        ui.mainClock.advanceTimeBy(80)
        check(item()[SemanticsProperties.StateDescription]=="\u20663\u2069 من \u20664\u2069")
        ui.runOnIdle {check(values.last()==.75f)}
        ui.mainClock.autoAdvance=true
    }
    @Test fun interruptMiniPlayerAtMidpointAndWithdrawTrack(){
        var track by mutableStateOf(true)
        var motion by mutableStateOf(true)
        var mounts=0;var releases=0
        ui.setContent {CompositionLocalProvider(LocalMeetingMotion provides motion,LocalLayoutDirection provides LayoutDirection.Rtl){
            MaterialTheme {if(track)MeetingViewport(false) {
                DisposableEffect(Unit) {mounts++;onDispose {releases++}}
                Text("synthetic")
            }}
        }}
        val frame=ui.onNodeWithTag("wm-remote-frame")
        fun width()=frame.fetchSemanticsNode().boundsInWindow.width
        val toggle=ui.onNodeWithTag("wm-video-mini")
        val w=width()
        ui.mainClock.autoAdvance=false
        toggle.performClick()
        ui.mainClock.advanceTimeBy(144)
        val mid=width()
        check(mid>w*.58f && mid<w)
        toggle.performClick()
        ui.mainClock.advanceTimeBy(352)
        check(width()==w)
        ui.runOnIdle {check(mounts==1&&releases==0);motion=false}
        ui.mainClock.advanceTimeBy(48)
        toggle.performClick()
        ui.mainClock.advanceTimeBy(48)
        check(kotlin.math.abs(width()-w*.58f)<2f)
        ui.runOnIdle {motion=true;track=false}
        ui.mainClock.advanceTimeBy(80)
        frame.assertDoesNotExist()
        ui.runOnIdle {check(mounts==1&&releases==1)}
        ui.mainClock.autoAdvance=true
    }
    @Test fun arabicFaqSearchClearAndGuestRedirect(){
        var route=""
        ui.setContent { CompositionLocalProvider(LocalArabic provides true,LocalLayoutDirection provides LayoutDirection.Rtl,
            LocalDensity provides Density(LocalDensity.current.density,2f)){
            MaterialTheme(colorScheme=meetingPalette(true)) {Column(Modifier.verticalScroll(rememberScrollState())) {
                HelpCenter(false,"faq",false){route=it}
            }}
        }}
        val input=ui.onNode(hasSetTextAction())
        input.performTextReplacement("ZZZ9988")
        ui.onNodeWithText("مسح البحث").performScrollTo().performClick()
        input.performTextReplacement("حسابي")
        ui.onNodeWithText("كيف أحمي حسابي؟").performScrollTo().performClick()
        ui.onNodeWithText("فتح هذا القسم").performScrollTo().performClick()
        ui.runOnIdle{check(route=="signin")}
    }
    @Test fun unreadFilterWaitsForReadback(){
        val session=syntheticPushLease()
        val gate=CompletableDeferred<Unit>()
        var writes=0;var reads=0;var opens=0
        ui.setContent { MaterialTheme { Column(Modifier.verticalScroll(rememberScrollState())) {
            ScopedNoticeInbox(true,session,{_,body,_->
                if(body.has("read")){
                    writes++;JSONObject().put("read",true)
                }else{
                    reads++
                    if(reads>1)gate.await()
                    JSONObject().put("items",JSONArray().put(JSONObject().put("k","a").put("kind","invitation")
                        .put("read_at",if(reads==1)JSONObject.NULL else "2026-12-29T12:00:00")))
                }
            },{opens++})
        }}}
        ui.onNodeWithText("Unread").performClick()
        ui.onNodeWithText("Mark as read").performScrollTo().performClick()
        ui.onNodeWithText("Mark as read").assertIsNotEnabled()
        ui.onNodeWithText("Invitation · New").assertExists()
        gate.complete(Unit)
        ui.waitUntil(4000){ui.onAllNodesWithText("No notifications in this view.").fetchSemanticsNodes().isNotEmpty()}
        ui.onNodeWithText("Read").performClick()
        ui.onNodeWithText("Invitation").assertExists()
        ui.runOnIdle{check(writes==1&&reads==2&&opens==0)}
    }
    @Test fun rtlScheduleCorrectDateWithoutGrant(){
        val owner=actor("owner")
        val space=owner.workspaces.single()
        val rooms=RoomGateway("https://127.0.0.1/widemeet-auth")
        ui.setContent {CompositionLocalProvider(LocalArabic provides true,LocalLayoutDirection provides LayoutDirection.Rtl){
            MaterialTheme {Column(Modifier.verticalScroll(rememberScrollState())) {
                RoomPanelContent(false,rooms,owner,space,initialCreate=true,request={_,_,_->JSONArray()})
            }}
        }}
        ui.onNodeWithTag("wm-agenda-title").performTextReplacement("جلسة")
        val date=ui.onNodeWithTag("wm-agenda-date")
        date.performTextReplacement("2028-02-30T11:00")
        ui.onNodeWithText("تحقق من التاريخ والتوقيت المحلي.").assertExists()
        ui.onNodeWithTag("wm-agenda-create").assertIsNotEnabled()
        date.performTextReplacement("2028-02-29T11:00")
        ui.onNodeWithText("تحقق من التاريخ والتوقيت المحلي.").assertDoesNotExist()
        ui.onNodeWithText("\u20662028-02-29 11:00",substring=true).assertExists()
        ui.onNodeWithTag("wm-agenda-create").assertIsNotEnabled()
    }
}
