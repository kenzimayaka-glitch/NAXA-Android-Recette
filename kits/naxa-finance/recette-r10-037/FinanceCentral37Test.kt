package cm.naxa.finance
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Test

class FinanceCentral37Test {
    private fun account(site:Int)=AccountSpace(InstrumentationRegistry.getInstrumentation().targetContext,
        DraftSession.resume(listOf("http://127.0.0.1:54321","QA","QA",
            "52ca5589-6bd6-4e28-a785-000000000401","52ca5589-6bd6-4e28-a785-"+site.toString().padStart(12,'0'))))
    private fun denied(who:AccountSpace,kind:String){
        val err=runCatching{who.readScope(kind)}.exceptionOrNull()
        check(err is RemoteFailure && err.status==403)
    }
    @Test fun centralRpcAndBoundedAccess(){
        val who=account(402)
        denied(who,"plan")
        val p=who.readScope("plan")
        check(p.state=="ACTIVE" && p.revision==23 && p.plan==FinancePlan.ACCESS && p.ttl in 1..45000)
        check(p.plan?.monthly==7500 && p.plan?.users==2 && p.numbers.isEmpty())
        val h=who.readScope("health")
        check(h.ttl in 1..p.ttl && h.state=="ACTIVE" && h.revision==23 && h.plan==null && h.numbers==listOf(37,1,0,24,5,8,3))
        denied(account(403),"plan")
        denied(who,"health")
        denied(who,"plan")
    }
}
