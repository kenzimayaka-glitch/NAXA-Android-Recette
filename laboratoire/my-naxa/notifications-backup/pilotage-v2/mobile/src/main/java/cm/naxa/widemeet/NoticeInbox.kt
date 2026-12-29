package cm.naxa.widemeet
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cm.naxa.widemeet.auth.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ensureActive
import kotlin.coroutines.coroutineContext
import kotlinx.coroutines.launch
import org.json.JSONObject
@Composable fun NoticeInbox(english:Boolean,gateway:RoomGateway,session:Session,onOpen:(String)->Unit){
 ScopedNoticeInbox(english,session,gateway::request,onOpen)
}

@Composable internal fun ScopedNoticeInbox(english:Boolean,session:Session,request:suspend (String,JSONObject,Session)->Any,onOpen:(String)->Unit) {
 val activeGrant=session.workspaces.firstOrNull { it.id==session.activeWorkspaceId }
 key(session.memberId,session.activeWorkspaceId,session.deviceId,session.accessToken,
     activeGrant?.kind,activeGrant?.role,activeGrant?.enabled,session.requirePasswordChange) {
  NoticeInboxContent(english,session,request,onOpen)
 }
}

@Composable private fun NoticeInboxContent(english:Boolean,session:Session,request:suspend (String,JSONObject,Session)->Any,onOpen:(String)->Unit){
 val arabic=LocalArabic.current
 fun tr(fr:String,en:String,ar:String)=if(arabic)ar else if(english)en else fr
 val scope=rememberCoroutineScope();var items by remember{mutableStateOf<List<JSONObject>>(emptyList())};var busy by remember{mutableStateOf(false)};var error by remember{mutableStateOf(false)};var filter by remember{mutableStateOf("all")}
 suspend fun refresh(){val a=(request("notices",JSONObject(),session) as JSONObject).getJSONArray("items");coroutineContext.ensureActive();items=(0 until a.length()).map{a.getJSONObject(it)}}
 suspend fun confirmReadNotice(id:String,needsWrite:Boolean):JSONObject{
  if(needsWrite){
   val ack=request("notices",JSONObject().put("read",id),session) as JSONObject
   check(ack.optBoolean("read"))
  }
  refresh()
  return items.firstOrNull{it.optString("k")==id&&!it.isNull("read_at")}
   ?:throw IllegalStateException("unconfirmed notice")
 }
 fun work(block:suspend ()->Unit){if(busy)return;busy=true;error=false;scope.launch{try{block()}catch(e:CancellationException){throw e}catch(e:Exception){items=emptyList();error=true}finally{busy=false}}}
 LaunchedEffect(session.deviceId,session.accessToken){busy=true;items=emptyList();try{refresh()}catch(e:CancellationException){throw e}catch(e:Exception){error=true}finally{busy=false}}
 MeetReadingPane {
 MeetHeading(tr("Notifications","Notifications","الإشعارات"),style=MaterialTheme.typography.titleMedium);TextButton(enabled=!busy,onClick={work{refresh()}}){Text(tr("Actualiser","Refresh","تحديث"))}
 val visible=items.filter{filter=="all"||(if(filter=="unread")it.isNull("read_at") else !it.isNull("read_at"))}
 if(error)MeetFeedback(tr("Notifications indisponibles.","Notifications unavailable.","الإشعارات غير متاحة."),MaterialTheme.colorScheme.error)
 else if(busy&&items.isEmpty()) NoticeWait(tr("Chargement des notifications","Loading notifications","جارٍ تحميل الإشعارات"))
 else{Text(tr("Non lues : ","Unread: ","غير المقروءة: ")+items.count{it.isNull("read_at")}+" / "+items.size);MeetActions(horizontalArrangement=Arrangement.spacedBy(4.dp)){for((k,label) in listOf("all" to tr("Toutes","All","الكل"),"unread" to tr("Non lues","Unread","غير مقروءة"),"read" to tr("Lues","Read","مقروءة"))){FilterChip(selected=filter==k,onClick={filter=k},label={Text(label)})}};if(!busy&&visible.isEmpty())Text(tr("Aucune notification dans cette vue.","No notifications in this view.","لا توجد إشعارات في هذا العرض."))}
 for(x in visible){val kind=x.getString("kind");val label=when(kind){"company_news"->tr("Nouvelle actualité","New post","منشور جديد");"company_announcement"->tr("Nouvelle annonce","New announcement","إعلان جديد");"invitation"->tr("Invitation","Invitation","دعوة");"meeting_reminder"->tr("Rappel de réunion","Meeting reminder","تذكير باجتماع");"minutes_published"->tr("Compte rendu publié","Minutes published","تم نشر المحضر");"task_assigned"->tr("Tâche attribuée","Task assigned","تم إسناد مهمة");"task_overdue"->tr("Tâche en retard","Overdue task","مهمة متأخرة");"task_review"->tr("Tâche à valider","Task to review","مهمة للمراجعة");"task_done"->tr("Tâche validée","Task approved","تم اعتماد المهمة");"periodic_report"->tr("Nouveau bilan périodique","New periodic summary","ملخّص دوري جديد");"subscription_expiring"->tr("Abonnement bientôt expiré","Subscription expiring","الاشتراك على وشك الانتهاء");else->tr("Notification","Notification","إشعار")}
 HorizontalDivider();MeetHeading(label+(if(x.isNull("read_at"))" · "+tr("Nouveau","New","جديد")else ""))
 val detail = listOf(x.optString("title","").trim(), businessLtr(x.optString("due","").trim().take(16),arabic))
     .filter { it.isNotBlank() }.joinToString(" · ")
 if(detail.isNotEmpty()) Text(detail,style=MaterialTheme.typography.bodyMedium,color=MaterialTheme.colorScheme.onSurfaceVariant)
 TextButton(enabled=!busy,onClick={work{
  val id=x.getString("k")
  val confirmed=confirmReadNotice(id,needsWrite=x.isNull("read_at"))
  coroutineContext.ensureActive()
  onOpen(confirmed.getString("kind"))
 }}){Text(tr("Ouvrir","Open","فتح"))}
 if(x.isNull("read_at"))TextButton(enabled=!busy,onClick={work{
  confirmReadNotice(x.getString("k"),needsWrite=true)
 }}){Text(tr("Marquer comme lu","Mark as read","تحديد كمقروء"))}
 }
 }
}
