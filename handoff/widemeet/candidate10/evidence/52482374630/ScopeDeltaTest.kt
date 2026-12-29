package cm.naxa.widemeet

import android.os.SystemClock
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.semantics.SemanticsProperties
import cm.naxa.widemeet.auth.*
import kotlinx.coroutines.*
import org.json.*
import org.junit.*
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger

class ScopeDeltaTest {
 @get:Rule val ui=createAndroidComposeRule<ComponentActivity>()
 private val gw by lazy{AuthGateway(ui.activity,BuildConfig.WIDEMEET_AUTH_URL)}
 private fun id()=UUID.randomUUID().toString()
 private fun fixture():Session{
  val now=System.currentTimeMillis()
  val w=id()
  return Session("WIDEMEET","a".repeat(64),id(),id(),now+300000,now,now,SystemClock.elapsedRealtime(),false,w,listOf(Workspace(w,"enterprise","Equipe","staff",true)))
 }
 @Before fun lab(){
  check(Build.HARDWARE in setOf("ranchu","goldfish"))
  check(BuildConfig.WIDEMEET_AUTH_URL=="https://127.0.0.1:1/functions/v1/widemeet-auth")
 }
 private fun mount(block:@Composable ()->Unit) {
  ui.setContent{MaterialTheme { Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())){ block() } }}
 }
 private fun waitText(text:String){
  ui.waitUntil(10000){ui.onAllNodesWithText(text,substring=true).fetchSemanticsNodes().isNotEmpty()}
 }
 private fun click(text:String){waitText(text);ui.onNodeWithText(text).performScrollTo().performClick();ui.waitForIdle()}
 private fun notice(read:Boolean=false,kind:String="invitation")=JSONObject().put("items",JSONArray().put(
  JSONObject().put("k","key").put("title","Delta local").put("kind",kind).also{if(read)it.put("read_at","2026-12-29")}))
  fun revokedBeforeInvitationAck(){
  val actor=mutableStateOf(fixture())
  val barrier=CompletableDeferred<Unit>()
  val opened=AtomicInteger()
  val writes=AtomicInteger()
  val reads=AtomicInteger()
  val done=AtomicBoolean()
  val transport:suspend (String,JSONObject,Session)->Any={action,body,s->
   check(action=="notices")
   if(body.has("read")){
    writes.incrementAndGet()
    withContext(NonCancellable){barrier.await();done.set(true)}
    JSONObject().put("read",true)
   } else {reads.incrementAndGet();notice(true).let{if(writes.get()==0)notice() else it}}
  }
  mount{ScopedNoticeInbox(true,actor.value,transport){opened.incrementAndGet()}}
  try{
   click("Open")
   ui.waitUntil(5000){writes.get()==1}
   ui.runOnIdle{actor.value=actor.value.copy(requirePasswordChange=true)}
   ui.waitForIdle()
  } finally {barrier.complete(Unit)}
  ui.waitUntil(5000){done.get()}
  ui.waitForIdle()
  check(opened.get()==0 && writes.get()==1)
  ui.onNodeWithText("Delta local",substring=true).assertDoesNotExist()
  check(reads.get()==1)
 }
  fun invitationSubstitutionRejected(){
  val actor=fixture()
  val opened=AtomicInteger()
  var n=0
  mount{ScopedNoticeInbox(true,actor,{_,_,_->notice(true,if(++n==1)"invitation" else "company_news")}){opened.incrementAndGet()}}
  click("Open")
  ui.runOnIdle{check(n==2 && opened.get()==0)}
  ui.onNodeWithText("Notifications unavailable.").assertExists()
 }
  fun retryKeepsUnknownUntilConfirmed(){
  val actor=fixture()
  val barrier=CompletableDeferred<Unit>()
  val count=AtomicInteger()
  mount{ScopedNoticeInbox(true,actor,{_,_,_->
   when(count.incrementAndGet()){
    1->throw java.io.IOException()
    2->{barrier.await();notice()}
    else->error("duplicate")
   }
  }){error("unexpected")}}
  waitText("Notifications unavailable.")
  try{
   click("Refresh")
   ui.waitUntil(5000){count.get()==2}
   ui.onNodeWithText("Refresh").assertIsNotEnabled()
   ui.onNodeWithText("Unread: ",substring=true).assertDoesNotExist()
   ui.onNodeWithText("Notifications unavailable.").assertDoesNotExist()
   ui.onNodeWithText("No notifications in this view.").assertDoesNotExist()
  }finally{barrier.complete(Unit)}
  waitText("Unread: 1 / 1")
  ui.onNodeWithText("Delta local",substring=true).assertExists()
  check(count.get()==2)
 }
  fun favoriteDeniedAndReadBack(){
  val s=fixture()
  val barrier=CompletableDeferred<Unit>()
  val post=id()
  val changes=AtomicInteger()
  val reads=AtomicInteger()
  mount{CompanyFeed(true,gw,s,transport={action,p->
   when(action){
    "list"->{reads.incrementAndGet();JSONObject().put("can_publish",false).put("items",JSONArray().put(
      JSONObject().put("id",post).put("body","Lecture").put("display_name","Auteur").put("created_at","2026-12-29T12:00:00Z").put("favorite",false)))}
    "favorite"->{check(p.getString("id")==post && p.getBoolean("enabled"));changes.incrementAndGet();barrier.await();throw java.io.IOException()}
    else->error("unexpected")
   }
  })}
  try{
   click("Add to favorites")
   ui.onNodeWithText("Add to favorites").assertIsNotEnabled()
   ui.onNodeWithText("Remove from favorites").assertDoesNotExist()
  }finally{barrier.complete(Unit)}
  waitText("Action not confirmed.")
  click("Refresh")
  waitText("Lecture")
  ui.onNodeWithText("Add to favorites").assertIsEnabled()
  ui.onNodeWithText("Remove from favorites").assertDoesNotExist()
  check(changes.get()==1 && reads.get()==2)
 }
 private fun conversation(restore:Boolean){
  val s=mutableStateOf(fixture())
  val first=id()
  val second=id()
  var sends=0
  val counters=mutableListOf<String>()
  val api:suspend (String,JSONObject)->JSONObject={action,data->
   when(action){
    "center-presence"->JSONObject().put("visible",false)
    "center-contacts"->JSONObject().put("items",JSONArray().put(JSONObject().put("display_name","Alpha").put("member_id",first))
     .put(JSONObject().put("display_name","Beta").put("member_id",second)))
    "center-thread"->{counters+=data.getString("peer_id");JSONObject().put("items",JSONArray())}
    "center-send"->{sends++;error("unexpected")}
    else->JSONObject().put("items",JSONArray())
   }
  }
  mount{PrivateWorkspaceChat(true,gw,s.value,{},transport=api){}}
  fun field()=ui.onNode(hasSetTextAction() and hasText("Your message"))
  fun body()=field().fetchSemanticsNode().config[SemanticsProperties.EditableText].text
  click("Alpha")
  waitText("Your message")
  field().performScrollTo().performTextInput("alpha-local")
  check(body()=="alpha-local")
  click("Back to contacts")
  click("Beta")
  waitText("Your message")
  check(body().isEmpty())
  field().performScrollTo().performTextInput("beta-local")
  click("Back to contacts")
  if(!restore)ui.runOnIdle{s.value=s.value.copy(memberId=id(),accessToken="b".repeat(64))}
  click("Alpha")
  waitText("Your message")
  check(body()==if(restore)"alpha-local" else "")
  click("Back to contacts")
  click("Beta")
  waitText("Your message")
  check(body()==if(restore)"beta-local" else "")
  check(sends==0 && counters.containsAll(listOf(first,second)))
 }
  fun chatIsolatedAcrossMembers()=conversation(false)
  fun authorizedDraftReturnsToSamePeer()=conversation(true)

  fun samePeerMustReauthorizeAfterRenewal(){
  val active=mutableStateOf(fixture())
  val peer=id()
  val barrier=CompletableDeferred<Unit>()
  val checks=AtomicInteger()
  val api:suspend(String,JSONObject)->JSONObject={op,p->
    when(op){
     "center-contact-profile"->JSONObject().put("display_name","Alpha")
     "center-thread"->{
       check(p.getString("peer_id")==peer)
       val n=checks.incrementAndGet()
       if(n==2)barrier.await()
       if(n==3)throw java.io.IOException()
       JSONObject().put("items",JSONArray())
     }
     else->JSONObject().put("items",JSONArray())
    }
  }
  mount{PrivateWorkspaceChat(true,gw,active.value,{},initialPeerId=peer,transport=api){}}
  waitText("Your message")
  val field=ui.onNode(hasSetTextAction() and hasText("Your message"))
  field.performScrollTo().performTextInput("nonce-local")
  fun token(letter:String)=ui.runOnIdle{active.value=active.value.copy(accessToken=letter.repeat(64))}
  try{
    token("b")
    ui.waitUntil(6000){checks.get()==2}
    ui.onNodeWithText("nonce-local").assertDoesNotExist()
  }finally{barrier.complete(Unit)}
  waitText("Your message")
  field.assertTextContains("nonce-local")
  token("c")
  waitText("Retry conversation")
  ui.onNodeWithText("nonce-local").assertDoesNotExist()
  click("Retry conversation")
  waitText("Your message")
  check(field.fetchSemanticsNode().config[SemanticsProperties.EditableText].text.isEmpty())
 }

 @Test fun knownCountSurvivesRefreshThenBecomesUnknownUntilRetry(){
  val actor=fixture()
  var reads=0
  val held=CompletableDeferred<Unit>()
  val retry=CompletableDeferred<Unit>()
  mount{ScopedNoticeInbox(true,actor,{_,_,_->
   when(++reads){
    1->notice()
    2->{held.await();throw java.io.IOException()}
    3->{retry.await();notice(true)}
    else->error("extra fetch")
   }
  }){error("unexpected")}}
  try{
   waitText("Unread: 1 / 1")
   click("Unread")
   click("Refresh")
   ui.waitUntil(5000){reads==2}
   ui.onNodeWithText("Unread: 1 / 1").assertExists()
   ui.onNodeWithText("Refresh").assertIsNotEnabled()
   held.complete(Unit)
   waitText("Notifications unavailable.")
   ui.onNodeWithText("Unread: ",substring=true).assertDoesNotExist()
   click("Refresh")
   ui.waitUntil(5000){reads==3}
   ui.onNodeWithText("Unread: ",substring=true).assertDoesNotExist()
   retry.complete(Unit)
   waitText("Unread: 0 / 1")
   ui.onNodeWithText("Unread").assertIsSelected()
   ui.onNodeWithText("No notifications in this view.").assertExists()
   check(reads==3)
  }finally{held.complete(Unit);retry.complete(Unit)}
 }
}
