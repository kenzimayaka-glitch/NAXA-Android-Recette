package cm.naxa.widemeet

import android.os.Build
import android.os.SystemClock
import cm.naxa.widemeet.auth.*
import kotlinx.coroutines.*
import org.json.JSONObject
import org.junit.Before
import org.junit.Test
import java.util.UUID

class RefusalLabTest {
 private val session=syntheticPushLease()
 private val room=UUID.randomUUID().toString()
 @Before fun isolate(){
  check(Build.HARDWARE in setOf("ranchu","goldfish"))
  check(BuildConfig.WIDEMEET_AUTH_URL=="https://127.0.0.1:1/functions/v1/widemeet-auth")
 }
 private fun grant()=JSONObject().put("url","wss://lab.invalid").put("token","lab-one")
    .put("expires_at",session.serverNow+120000)
 private fun valid()=ConnectedIdentity("wm-"+room,session.memberId,true)
 private suspend fun denied(block:suspend ()->Unit){
  val result=runCatching { block() }
  check(result.isFailure && (result.exceptionOrNull() is IllegalArgumentException || result.exceptionOrNull() is IllegalStateException))
 }
 @Test fun malformedOrRevokedGrantsNeverReachConnector()=runBlocking {
  var issues=0;var sockets=0
  val gate=MediaReadmission{}
  val bad=listOf(grant().put("url","ws://lab.invalid"),grant().put("url","wss://lab.invalid?ticket=redacted"),
    grant().put("url","wss://lab.invalid:65536"),grant().put("token",125),grant().put("token","bad token"),
    grant().put("expires_at",session.serverNow),grant().put("expires_at","9999999999999"))
  for(response in bad)denied{
   connectAuthorized(session,room,gate,{true},{issues++;response}){_,_->sockets++;valid()}
  }
  var allowed=true
  denied{connectAuthorized(session,room,gate,{allowed},{allowed=false;issues++;grant()}){_,_->sockets++;valid()}}
  denied{connectAuthorized(session.copy(requirePasswordChange=true),room,gate,{true},{issues++;grant()}){_,_->sockets++;valid()}}
  check(issues==bad.size+1 && sockets==0)
 }
 @Test fun bindingRequiresRoomAccountAndQuietTracks()=runBlocking {
  val r="wm-"+room
  var connects=0
  for(reply in listOf(ConnectedIdentity("other",session.memberId,true),ConnectedIdentity(r,"other",true),
      ConnectedIdentity(r,session.memberId,false)))denied{
   connectAuthorized(session,room,MediaReadmission{},{true},{grant()}){_,_->connects++;reply}
  }
  var eligible=true
  denied{connectAuthorized(session,room,MediaReadmission{},{eligible},{grant()}){_,_->eligible=false;connects++;valid()}}
  check(connects==4)
 }
 @Test fun freshReconnectionAcrossRolesWithoutRealCall()=runBlocking {
  for(role in listOf("staff","manager","promoteur","owner")){
   val space=session.workspaces.single().copy(kind=if(role=="owner")"individual" else "enterprise",role=role)
   val actor=session.copy(workspaces=listOf(space))
   val gate=MediaReadmission{}
   var requests=0;var connects=0
   suspend fun open(token:String){
    connectAuthorized(actor,room,gate,{true},{body->
     check(body.length()==1&&body.getString("room_id")==room)
     requests++
     grant().put("token",token)
    }){address,t->check(address.host=="lab.invalid" && t==token);connects++;valid()}
   }
   open("first")
   gate.recover({true}){open("second")}
   denied{open("first")}
   check(requests==3&&connects==2)
  }
 }
 private fun phrase()=JSONObject().put("recording_id",room).put("start_ms",100L).put("end_ms",660L)
  .put("ttl_ms",4000).put("status","ready").put("source_language","fr").put("language","en")
  .put("fallback",false).put("uncertain",false).put("text","Synthetic sample")
 @Test fun noSpeechWhenPermissionFallsDuringFetch()=runBlocking {
  var requests=0;var allowed=true
  denied{readLiveSpeech(session,room,"en",{allowed}){allowed=false;requests++;phrase()}}
  denied{readLiveSpeech(session,room,"en",{true}){requests++;phrase().put("status","unavailable")}}
  denied{readLiveSpeech(session,room,"ar",{true}){requests++;phrase()}}
  denied{readLiveSpeech(session.copy(requirePasswordChange=true),room,"en",{true}){requests++;phrase()}}
  check(requests==2)
 }
 @Test fun delayedAndUncertainCaptionsStaySilent()=runBlocking {
  suspend fun read(value:JSONObject)=readLiveSpeech(session,room,"en",{true}){body->
   check(body.getString("action")=="live-captions" && body.getJSONObject("data").getString("room_id")==room)
   delay(90);value
  }
  val ok=checkNotNull(read(phrase()).window)
  check(ok.text=="Synthetic sample"&&ok.ttl in 1L..3950L)
  check(read(phrase()).window?.key==ok.key)
  val wait=read(phrase().put("status","waiting"))
  check(wait.waiting&&wait.window==null)
  for(x in listOf(phrase().put("ttl_ms",25),phrase().put("uncertain",true),
   phrase().put("fallback",true),phrase().put("language","de"),phrase().put("text",123)))check(read(x).window==null)
 }
}
