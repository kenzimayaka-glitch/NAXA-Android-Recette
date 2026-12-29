package cm.naxa.widemeet.auth
import org.json.JSONObject
data class Grant(val id:String,val enabled:Boolean=true,val kind:String="enterprise",val role:String="synthetic")
data class Session(val memberId:String,val activeWorkspaceId:String,val deviceId:String,
    val accessToken:String,val workspaces:List<Grant>,val requirePasswordChange:Boolean=false)
fun interface RoomGateway { suspend fun request(operation:String, params:JSONObject, session:Session):Any }
