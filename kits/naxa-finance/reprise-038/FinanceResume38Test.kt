package cm.naxa.finance

import android.content.Intent
import android.os.ParcelFileDescriptor
import android.util.Base64
import android.view.WindowManager
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso
import androidx.test.platform.app.InstrumentationRegistry
import okhttp3.mockwebserver.*
import org.json.JSONObject
import org.junit.*
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicBoolean

class FinanceResume38Test {
 @get:Rule val ui=createEmptyComposeRule()
 private val inst get()=InstrumentationRegistry.getInstrumentation()
 private val ctx get()=inst.targetContext
 private val actor="00000000-0000-4000-8000-000000000381"
 private val site="00000000-0000-4000-8000-000000000382"
 private val other="00000000-0000-4000-8000-000000000383"
 private val pin="http://127.0.0.1:54321"
 private val password="Only-Fake-38-Long"
 private val saved get()=ctx.filesDir.resolve("sync-remember-v1")
 private val prefix="sync-"+actor+"-"+site
 private val note=listOf("LAB-RETAIN","411","701","100","100","2026-02-01","A","Journal",other,"1","2026-02-02T00:00:00Z")
 private val server=MockWebServer()
 private val logins=AtomicInteger()
 private val ids=AtomicInteger()
 private val grants=AtomicInteger()
 private val changes=AtomicInteger()
 private val exits=AtomicInteger()
 private val expire=AtomicBoolean()
 private val blocked=AtomicBoolean()
 private val hold=AtomicBoolean()
 private val transient=AtomicBoolean()
 @Volatile private var mode=""
 private fun bearer(index:Int,level:String="aal2"):String{
  val payload=JSONObject().put("sub",actor).put("session_id",other).put("aal",level).toString()
  return "Lab."+Base64.encodeToString(payload.toByteArray(),Base64.NO_WRAP or Base64.URL_SAFE or Base64.NO_PADDING)+".fake"+index
 }
 private fun responseBody(index:Int)=JSONObject().put("user",JSONObject().put("id",if(mode=="actor")other else actor))
    .put("access_token",bearer(index,if(mode=="mfa")"aal1" else "aal2"))
    .put("refresh_token","synthetic-renewal-"+index).toString()
 @Before fun setup(){
  check(BuildConfig.DEBUG)
  server.dispatcher=object:Dispatcher(){
   override fun dispatch(request:RecordedRequest):MockResponse{
    fun reply(code:Int,body:String="{}")=MockResponse().setResponseCode(code).setBody(body)
    if(request.getHeader("apikey")!="QA")return reply(403)
    val path=request.path
    val payload=request.body.readUtf8()
    val b=if(payload.isNotBlank())JSONObject(payload) else JSONObject()
    if(path=="/auth/v1/token?grant_type=password"){
     if(b.optString("password")!=password || b.optString("email")!="user@example.invalid")return reply(401)
     logins.incrementAndGet()
     return reply(200,responseBody(1))
    }
    if(path=="/auth/v1/token?grant_type=refresh_token"){
     changes.incrementAndGet()
     if(mode=="expired" || b.length()!=1 || b.optString("refresh_token")!="synthetic-renewal-1")return reply(400)
     return reply(200,responseBody(2))
    }
    val auth=request.getHeader("Authorization")
    if(auth!="Bearer "+bearer(1) && auth!="Bearer "+bearer(2))return reply(401)
    return when(path){
     "/auth/v1/user"->{
      ids.incrementAndGet()
      if(expire.get() && auth=="Bearer "+bearer(1))reply(401) else reply(200,JSONObject().put("id",actor).toString())
     }
     "/rest/v1/rpc/finance_access_check"->{
      grants.incrementAndGet()
      var count=0
      while(hold.get() && count++<250)Thread.sleep(40)
      if(transient.get())reply(503) else reply(200,(!blocked.get() && b.optString("s")==site).toString())
     }
     "/rest/v1/rpc/finance_continue"->reply(200,JSONObject().put("actor",actor).put("site",site).put("edition",TERMS_EDITION)
      .put("accepted_at","2026-12-01T10:00:00Z").toString())
     "/auth/v1/logout?scope=local"->{if(auth=="Bearer "+bearer(2) || mode=="offline")exits.incrementAndGet();if(mode=="offline")reply(503) else reply(200)}
     else->reply(403)
    }
   }
  }
  server.start(java.net.InetAddress.getByName("127.0.0.1"),54321)
 }
 @After fun end(){hold.set(false);server.shutdown()}
 private fun waitTag(t:String):SemanticsNodeInteraction{
  ui.waitUntil(25000){ui.onAllNodesWithTag(t).fetchSemanticsNodes().size==1}
  return ui.onNodeWithTag(t)
 }
 private fun menu(t:String):SemanticsNodeInteraction{
  waitTag("workspaceList").performScrollToNode(hasTestTag(t))
  return waitTag(t).performScrollTo().assertIsDisplayed()
 }
 private fun tap(t:String){waitTag(t).performScrollTo().assertIsEnabled().performClick()}
 private fun login(keep:Boolean){
  menu("financeSignIn").performClick()
  waitTag("mail").performScrollTo().performTextInput("user@example.invalid")
  waitTag("pass").performScrollTo().performTextInput(password)
  Espresso.closeSoftKeyboard()
  waitTag("financeRemember").performScrollTo().assertIsOff()
  if(keep)tap("financeRemember")
  tap("financeLogIn")
  ui.waitUntil(25000){ui.onAllNodesWithTag("pass").fetchSemanticsNodes().isEmpty()}
  menu("financeSiteMenu").assertTextContains("Paramètres",substring=true)
  check(logins.get()==1)
 }
 private fun who(sc:ActivityScenario<MainActivity>):AccountSpace{
  lateinit var value:AccountSpace
  sc.onActivity{value=checkNotNull(ViewModelProvider(it)[FinanceSessionModel::class.java].state.value)}
  return value
 }
 private fun shell(cmd:String){ParcelFileDescriptor.AutoCloseInputStream(inst.uiAutomation.executeShellCommand(cmd)).use{it.readBytes()}}
 private fun leave(sc:ActivityScenario<MainActivity>,home:Boolean){
  sc.onActivity{
   check(it.window.attributes.flags and WindowManager.LayoutParams.FLAG_SECURE!=0)
   it.startActivity(if(home)Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
     else Intent(android.provider.Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
  }
  ui.waitUntil(20000){sc.state==Lifecycle.State.CREATED}
 }
 private fun back(){shell("am start -W -f 0x10200000 -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -n cm.naxa.finance/.MainActivity")}
 private fun secureFiles(){
  for(f in listOfNotNull(ctx.filesDir,ctx.filesDir.parentFile?.resolve("shared_prefs"))){
   f.walkTopDown().filter{it.isFile}.forEach{entry->
    val s=String(entry.readBytes(),Charsets.ISO_8859_1)
    check(!s.contains(password) && !s.contains("synthetic-renewal-") && !s.contains(bearer(1)) && !s.contains(bearer(2)))
   }
  }
 }
 @Test fun rememberAndReturn(){
  ActivityScenario.launch(MainActivity::class.java).use{sc->
   login(true)
   val active=who(sc)
   check(active.session.retained && saved.exists())
   for(home in listOf(true,false)){
    val before=grants.get()
    hold.set(true)
    leave(sc,home)
    check(!active.writable)
    back()
    waitTag("financeChecking").assertIsDisplayed()
    ui.onNodeWithTag("pass").assertDoesNotExist()
    ui.waitUntil(20000){grants.get()>before}
    hold.set(false)
    waitTag("site-revalidated")
    check(who(sc)===active && active.writable && logins.get()==1)
   }
   check(ids.get()>=2 && changes.get()==0)
   menu("financeSiteMenu").performClick()
   waitTag("financeSettings").assertTextEquals("Paramètres")
   waitTag("financePersistence").assertTextContains("mémorisée",substring=true)
   secureFiles()
  }
 }
 @Test fun coldRotationLogout(){
  check(saved.exists())
  expire.set(true)
  ActivityScenario.launch(MainActivity::class.java).use{sc->
   waitTag("site-revalidated")
   val current=who(sc)
   check(logins.get()==0 && changes.get()==1 && grants.get()>0)
   check(current.session.snapshot()[2]==bearer(2))
   check(FinanceSessions.load(ctx,pin,"QA")!!.durableRow()[5]=="synthetic-renewal-2")
   current.local.saveChecked(emptyList(),listOf(note))
   current.queue.stage(current.session,listOf(note),emptyList())
   check(ctx.filesDir.resolve(prefix+"-auth").exists())
   secureFiles()
   menu("financeSiteMenu").performClick()
   tap("financeSignOut")
   ui.waitUntil(25000){exits.get()==1 && !saved.exists()}
   menu("financeSignIn")
   check(!ctx.filesDir.resolve(prefix+"-auth").exists() && current.closed)
   check(current.local.read()==listOf(note))
   check(Vault(ctx,partition=prefix+"-rows").read()==listOf(note))
  }
 }
 @Test fun optedOutWhileAlive(){
  check(!saved.exists())
  ActivityScenario.launch(MainActivity::class.java).use{sc->
   login(false)
   val current=who(sc)
   check(!current.session.retained && current.local.read()==listOf(note))
   current.queue.stage(current.session,listOf(note),emptyList())
   check(!saved.exists() && !ctx.filesDir.resolve(prefix+"-auth").exists())
   leave(sc,false)
   transient.set(true)
   back()
   waitTag("financeDenied")
   check(!current.closed && !current.writable)
   transient.set(false)
   tap("financeRetry")
   waitTag("site-revalidated")
   check(who(sc)===current && logins.get()==1 && current.writable)
   sc.recreate()
   waitTag("site-revalidated")
   check(who(sc)===current && logins.get()==1)
   secureFiles()
  }
 }
 @Test fun coldGuestThenRevoked(){
  check(!saved.exists() && !ctx.filesDir.resolve(prefix+"-auth").exists())
  ActivityScenario.launch(MainActivity::class.java).use{sc->
   menu("financeSignIn")
   check(logins.get()==0 && ids.get()==0 && grants.get()==0 && changes.get()==0)
   login(true)
   val current=who(sc)
   leave(sc,true)
   blocked.set(true)
   back()
   waitTag("financeDenied")
   ui.waitUntil(18000){!saved.exists() && current.closed && !ctx.filesDir.resolve(prefix+"-auth").exists()}
   check(!current.writable && current.local.read()==listOf(note))
   check(changes.get()==0)
   ui.onNodeWithTag("financeRetry").assertDoesNotExist()
   tap("financeLeaveLocked")
   menu("financeSignIn")
  }
 }
 @Test fun signOutChoicesAndUnconfirmedRemote(){
  ActivityScenario.launch(MainActivity::class.java).use{sc->
   login(true)
   val current=who(sc)
   current.local.saveChecked(emptyList(),listOf(note))
   menu("financeSiteMenu").performClick()
   waitTag("financeExitTitle").performScrollTo().assertIsDisplayed().assertTextEquals("Déconnexion")
   waitTag("financeExitRetention").performScrollTo().assertTextContains("conserve les copies chiffrées",substring=true)
   waitTag("financeSignOut").performScrollTo().assertIsDisplayed().assertTextContains("conserver les copies",substring=true)
   ui.onNodeWithTag("financeEraseConfirm").assertDoesNotExist()
   tap("financeEraseChoice")
   waitTag("financeEraseConfirm").performScrollTo().assertIsDisplayed().assertTextEquals("Effacer et quitter")
   check(current.local.read()==listOf(note) && saved.exists() && !current.closed)
   mode="offline"
   tap("financeSignOut")
   waitTag("signInError").performScrollTo().assertTextContains("distante non confirmée",substring=true)
   check(exits.get()==1 && current.closed && current.local.read()==listOf(note) && !saved.exists())
   sc.recreate()
   menu("financeSignIn")
   check(logins.get()==1 && ids.get()==0 && changes.get()==0)
  }
 }
 @Test fun rotationRejectsChangedClaims(){
  for(bad in listOf("actor","mfa","expired")){
   mode=""
   val s=DraftSession.signIn(pin,"QA","user@example.invalid",password,site)
   val space=AccountSpace(ctx,s)
   FinanceSessions.attach(space,true)
   expire.set(true);mode=bad
   val failure=runCatching{s.foreground(ctx)}.exceptionOrNull()
   check(failure is RemoteFailure && failure.status in setOf(401,403))
   check(s.snapshot()[2]==bearer(1))
   space.forgetAccess()
   check(!saved.exists())
  }
  check(grants.get()==0 && changes.get()==3)
 }
}
