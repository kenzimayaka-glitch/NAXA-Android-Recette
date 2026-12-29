package cm.naxa.widemeet
import android.os.Build
import android.os.SystemClock
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.*
import androidx.test.platform.app.InstrumentationRegistry
import cm.naxa.widemeet.auth.*
import java.util.UUID
import org.json.*
import org.junit.Test
import org.junit.Rule

class FeedReplayTest {
 @get:Rule val ui=createComposeRule()
 @Test fun originalPositionLoss(){ exercise(true,false,false) }
 @Test fun restoreAfterRefusal(){ exercise(false,false,false) }
 @Test fun revokedAndMemberChange(){ exercise(false,true,true) }
 @Test fun frenchLight(){exercise(false,false,false,true,false,1f)}
 @Test fun frenchDark(){exercise(false,false,false,true,true,1.5f)}
 @Test fun englishLight(){exercise(false,false,false,false,false,1.5f)}
 @Test fun arabicLight(){exercise(false,true,false,false,false,1f)}
 @Test fun englishDark(){exercise(false,false,false,false,true,1f)}
 private fun exercise(before:Boolean,arabic:Boolean,change:Boolean,fr:Boolean=false,dark:Boolean=arabic,scale:Float=if(arabic)2f else 1f){
  check(BuildConfig.DEBUG && BuildConfig.VERSION_CODE==13 && Build.HARDWARE in setOf("goldfish","ranchu"))
  val ctx=InstrumentationRegistry.getInstrumentation().targetContext
  check(BuildConfig.WIDEMEET_AUTH_URL=="https://127.0.0.1:1/functions/v1/widemeet-auth")
  val gw=AuthGateway(ctx,BuildConfig.WIDEMEET_AUTH_URL)
  val space=Workspace(UUID.randomUUID().toString(),"enterprise","Studio","staff",true)
  fun newSession()=Session("WIDEMEET","a".repeat(64),UUID.randomUUID().toString(),UUID.randomUUID().toString(),
   1700000300000L,1700000000000L,System.currentTimeMillis(),SystemClock.elapsedRealtime(),false,space.id,listOf(space))
  var s by mutableStateOf(newSession())
  val writes=mutableListOf<Boolean>()
  val ids=List(10){UUID.randomUUID().toString()}
  var reads=0
  var saved=false
  var refused=false
  var skip=false
  var move=false
  val request:suspend(String,JSONObject)->JSONObject={op,p->
   when(op){
    "list"->{
     check(!p.getBoolean("favorites")&&p.getString("kind")=="news")
     reads++
     val items=JSONArray()
     val order=if(move)listOf(0,1,2,3,7,4,5,6,8,9) else ids.indices.toList()
     for(i in order){
      if(skip&&i==7)continue
      items.put(JSONObject().put("id",ids[i]).put("author_id",s.memberId).put("display_name","Studio")
       .put("created_at","2026-12-01T09:00:00Z").put("body","Orbite "+(i+1)).put("favorite",i==7&&saved))
     }
     JSONObject().put("items",items)
    }
    "favorite"->{
     check(p.getString("id")==ids[7])
     writes.add(p.getBoolean("enabled"))
     if(refused)throw IllegalStateException()
     saved=writes.last()
     JSONObject()
    }
    else->error("unexpected")
   }
  }
  var night by mutableStateOf(dark)
  var switches by mutableIntStateOf(0)
  var pulse=-1f
  ui.setContent {
   CompositionLocalProvider(LocalArabic provides arabic, LocalMeetingMotion provides !arabic,
    LocalLayoutDirection provides if(arabic) LayoutDirection.Rtl else LayoutDirection.Ltr,
    LocalDensity provides Density(LocalDensity.current.density,scale)){
    val anim=rememberThemePulse(switches,!arabic)
    val u=anim.value
    SideEffect{pulse=u}
    MaterialTheme(colorScheme=meetingPalette(night),typography=localizedMeetingType(arabic,night),shapes=meetingShapes){
     Column(Modifier.fillMaxWidth().height(380.dp).verticalScroll(rememberScrollState())){
      key(s.memberId,s.deviceId,s.activeWorkspaceId,"News"){
       if(before)PreviousFeed(true,gw,s,transport=request) else CompanyFeed(!fr,gw,s,transport=request)
      }
     }
    }
   }
  }
  val add=if(arabic)"إضافة إلى المفضلة" else if(fr)"Ajouter aux favoris" else "Add to favorites"
  val remove=if(arabic)"إزالة من المفضلة" else if(fr)"Retirer des favoris" else "Remove from favorites"
  val error=if(arabic)"لم يتم تأكيد الإجراء. حاول مجددًا." else if(fr)"Action non confirmée. Réessayez." else "Action not confirmed. Try again."
  val refresh=if(arabic)"تحديث" else if(fr)"Actualiser" else "Refresh"
  fun plus(i:Int)=ui.onAllNodesWithText(add)[i]
  fun ready(n:Int){ui.waitUntil(15000){ui.onAllNodesWithText(add).fetchSemanticsNodes().size==n};ui.waitForIdle()}
  fun reject(i:Int){
   ui.runOnIdle{refused=true}
   plus(i).performScrollTo().performClick()
   ui.onNodeWithText(error).assertExists()
   ui.onNodeWithText("Orbite 8").assertDoesNotExist()
   ui.onAllNodesWithText(add).assertCountEquals(0)
  }
  ready(10)
  plus(7).performScrollTo().performClick()
  ready(9)
  ui.onNodeWithText(remove).performScrollTo().performClick()
  ready(10)
  ui.runOnIdle{check(reads==3&&writes==listOf(true,false))}
  reject(7)
  if(fr||arabic){
   ui.mainClock.autoAdvance=false
   try{
    ui.runOnIdle { night=!dark; switches++ }
    ui.mainClock.advanceTimeBy(160)
    ui.onNodeWithText(error).assertExists()
    ui.runOnIdle { check(if(arabic)pulse==1f else pulse>0f&&pulse<1f);night=dark;switches++ }
    ui.mainClock.advanceTimeBy(470)
    ui.onNodeWithText(error).assertExists()
    ui.runOnIdle { check(pulse==1f && reads==3 && writes.size==3) }
   }finally{ui.mainClock.autoAdvance=true}
  }
  ui.runOnIdle{move=true;skip=change}
  ui.onNodeWithText(refresh).performScrollTo().performClick()
  ready(if(change)9 else 10)
  ui.runOnIdle{check(reads==4&&writes==listOf(true,false,true))}
  if(change){
   ui.onNodeWithText("Orbite 8").assertDoesNotExist()
   ui.runOnIdle{skip=false}
   ui.onNodeWithText(refresh).performScrollTo().performClick()
   ready(10)
   plus(4).assertIsNotDisplayed()
   reject(4)
   ui.runOnIdle{s=newSession()}
   ready(10)
   plus(4).assertIsNotDisplayed()
   ui.onNodeWithText(error).assertDoesNotExist()
   ui.runOnIdle{check(writes.size==4&&reads==6)}
  }else if(before)plus(4).assertIsNotDisplayed()
  else plus(4).assertIsDisplayed().assertIsEnabled()
 }
}
