package com.jobly.android

import android.app.Notification
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Test

class JoblyNoticeGateTest{
    @Test fun handoff()=runBlocking{
        val ctx=InstrumentationRegistry.getInstrumentation().targetContext
        val eventA="00000000-0000-4000-8000-000000000001"
        val eventB="00000000-0000-4000-8000-000000000002"
        var principal="test-a"
        var role="talent"
        var read=false
        var deny=false
        var fid="a".repeat(22)
        var allowed=true
        var lease="grant-a"
        var sid="sid-a"
        var epoch=1L
        var clock=100L
        var expiry=800L
        var verifiedRole=role
        var account=principal
        var serverFid=fid
        var project="jobly-276db"
        var offline=false
        var dropDuringRead=false
        val service=object:JoblyTransport{
            override suspend fun request(path:String,method:String,body:JSONObject?,bearer:String):JSONObject{
                if(path=="/auth/username/login")return JSONObject().put("access_token","fixture")
                check(method=="GET" && bearer=="fixture")
                if(path=="/me")return JSONObject().put("user",JSONObject().put("authUserId",principal).put("role",role))
                check(path==Desk.ALERTS.api)
                if(offline)throw java.io.IOException("offline")
                if(dropDuringRead)allowed=false
                return JSONObject().put("notifications",JSONArray(listOf(eventA,eventB).map{
                    JSONObject().put("id",it).put("readAt",if(read)"seen" else JSONObject.NULL)
                        .put("link","https://example.org/ignore")
                }))
            }
        }
        val session=JoblySession(service)
        session.login("fixture","fixture",role)
        fun gate()=JoblyNoticeGate(ctx,session,{fid},{allowed},{event->
            if(deny)null else JoblyNoticeGrant(account,verifiedRole,serverFid,sid,epoch,event,lease,expiry,project,true)
        },{clock})
        val guard=gate()
        check(guard.issue("https://example.org")==null)
        val first=checkNotNull(guard.issue(eventA))
        val noticeA=checkNotNull(guard.build(first))
        check(noticeA.channelId=="jobly-account-notifications" && noticeA.visibility==Notification.VISIBILITY_PRIVATE)
        check(noticeA.smallIcon?.resId==ctx.applicationInfo.icon && noticeA.extras.getCharSequence(Notification.EXTRA_TITLE).toString()=="Jobly")
        check(!first.contains(principal) && !first.contains(fid) && !first.contains(eventA))
        check(guard.issue(eventA)==null)
        val next=checkNotNull(guard.issue(eventB))
        val noticeB=checkNotNull(guard.build(next))
        check(noticeA.contentIntent!=noticeB.contentIntent && guard.open(first)==null)
        check(guard.open(next)==Desk.ALERTS && guard.open(next)==null)
        noticeA.contentIntent.cancel();noticeB.contentIntent.cancel()
        read=true;check(gate().issue(eventA)==null);read=false
        deny=true;check(gate().issue(eventA)==null);deny=false
        project="different";check(gate().issue(eventA)==null);project="jobly-276db"
        serverFid="b".repeat(22);check(gate().issue(eventA)==null);serverFid=fid
        verifiedRole="recruiter";check(gate().issue(eventA)==null);verifiedRole=role
        account="test-b";check(gate().issue(eventA)==null);account=principal
        suspend fun deniedAfter(mutate:()->Unit){
            val g=gate();val pending=checkNotNull(g.issue(eventA));mutate()
            check(g.open(pending)==null)
        }
        deniedAfter{allowed=false};allowed=true
        deniedAfter{read=true};read=false
        deniedAfter{offline=true};offline=false
        deniedAfter{lease="grant-b"}
        deniedAfter{epoch++}
        deniedAfter{sid="sid-b"}
        deniedAfter{clock=expiry};clock=100L
        deniedAfter{fid="z".repeat(22)};fid=serverFid
        deniedAfter{dropDuringRead=true};dropDuringRead=false;allowed=true
        val dead=gate();val drop=checkNotNull(dead.issue(eventA))
        dead.revoke();check(dead.open(drop)==null && dead.issue(eventB)==null)
        val previous=gate();val stale=checkNotNull(previous.issue(eventA))
        check(gate().open(stale)==null)
        session.close();session.login("fixture","fixture",role)
        check(previous.open(stale)==null)
        val before=gate();val swap=checkNotNull(before.issue(eventB))
        principal="test-b";role="recruiter"
        session.close();session.login("fixture","fixture",role)
        check(before.open(swap)==null && gate().issue(eventA)==null)
        account=principal;verifiedRole=role;sid="session-b";epoch++
        val recruiter=gate();val active=checkNotNull(recruiter.issue(eventB))
        check(recruiter.open(active)==Desk.ALERTS)
        session.close()
        Unit
    }
}
