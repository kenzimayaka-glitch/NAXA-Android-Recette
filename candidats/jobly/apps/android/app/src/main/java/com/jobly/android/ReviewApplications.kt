package com.jobly.android

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.json.JSONObject

private data class Submission(val job:JobBookmark,val data:JSONObject,val sent:Boolean=false){
    val state get()=data.field("state")
    val canSend get()=state=="READY" && data.field("file").isNotBlank() &&
        data.field("version").isNotBlank() && data.field("revision").isNotBlank() &&
        data.field("offerId")==job.id && job.source=="recruiter"
}

private fun outcome(job:JobBookmark,code:String)=Submission(job,JSONObject().put("state",code))

internal fun DeskLanguage.applyLabel(code:String)=when(code){
    "READY"->talentText("Prête à envoyer","Ready to submit","جاهز للإرسال")
    "RECEIVED"->talentText("Candidature reçue","Application received","تم استلام الطلب")
    "EXISTING"->talentText("Dossier existant · voir mes candidatures","Existing file · check applications","الطلب موجود")
    "UNAVAILABLE"->talentText("Service ou offre indisponible","Service or job unavailable","الخدمة أو العرض غير متاح")
    "NOT_SENT"->talentText("Non envoyée · lot interrompu","Not sent · batch interrupted","لم يُرسل · توقفت الدفعة")
    "CLOSED"->talentText("Offre clôturée","Job closed","انتهى الإعلان")
    "STALE"->talentText("Offre ou CV modifié. Rouvrez la fiche.","Job or CV changed. Reopen to review.","تغير العرض أو السيرة. افتح التفاصيل مجددًا.")
    "QUOTA"->talentText("Limite atteinte","Limit reached","بلغت الحد")
    "DENIED"->talentText("Envoi non autorisé","Submission not permitted","الإرسال غير مسموح")
    "CV_REQUIRED"->talentText("Ajoutez un PDF dans Mes CV","Add a PDF in My CVs","أضف ملف PDF إلى سيرك الذاتية")
    "EXTERNAL"->talentText("À finaliser chez le partenaire","Complete on partner site","أكمل الطلب لدى الشريك")
    "CLASSIC"->talentText("Dossier spécifique · voir les consignes","Specific requirements · see instructions","متطلبات خاصة · راجع التعليمات")
    else->talentText("Envoi non confirmé","Submission unconfirmed","لم يتم تأكيد الإرسال")
}

@Composable internal fun ApplyButton(t:DeskLanguage,tag:String,label:String,enabled:Boolean=true,click:()->Unit){
    Button(onClick=click,enabled=enabled,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp).testTag(tag),
        colors=ButtonDefaults.buttonColors(containerColor=AlphaDesign.Canary,contentColor=AlphaDesign.Ink)){
        Text(label)
    }
}

/** The selection is frozen on entry. No PDF bytes, session token or résumé path stored here. */
@Composable internal fun ReviewApplications(session:JoblySession,t:DeskLanguage,offers:List<JobBookmark>,
    expired:()->Unit,finished:(String,JSONObject)->Unit,dismiss:()->Unit){
    if(session.role!="talent" || session.institutionOnly || session.owner.isBlank())return
    key(session,session.owner,session.photoTicket()){
        AccountReview(session,t,offers,expired,finished,dismiss)
    }
}

@Composable private fun AccountReview(session:JoblySession,t:DeskLanguage,offers:List<JobBookmark>,
    expired:()->Unit,finished:(String,JSONObject)->Unit,dismiss:()->Unit){
    val snapshot=remember{offers.toList().also{require(it.size in 1..10 && it.distinctBy{j->j.key}.size==it.size)}}
    val ticket=remember{session.photoTicket()}
    val scope=rememberCoroutineScope()
    var items by remember{mutableStateOf(listOf<Submission>())}
    var busy by remember{mutableStateOf(true)}
    var stage by remember{mutableStateOf("")}
    var tried by remember{mutableStateOf(false)}
    var count by remember{mutableIntStateOf(0)}
    var error by remember{mutableStateOf("")}
    fun valid(){check(ticket==session.photoTicket())}
    fun failure(e:Exception):String{
        if(e is CancellationException)throw e
        return when((e as? JoblyFailure)?.status){
            401->{expired(); "DENIED"}
            403->"DENIED"
            404->"UNAVAILABLE"
            410->"CLOSED"
            429->"QUOTA"
            else->"UNKNOWN"
        }
    }
    suspend fun prepare(j:JobBookmark):Submission {
        valid()
        if(!session.serverTime.before(j.deadline))return outcome(j,"STALE")
        if(j.source!="recruiter")return outcome(j,"EXTERNAL")
        val d=session.internalOffer(j.id,"prepare")
        valid()
        val row=Submission(j,d)
        return if(row.state=="READY" && !row.canSend)outcome(j,"CV_REQUIRED") else row
    }
    suspend fun inspect(){
        busy=true;error="";items=emptyList()
        try{
            val checked=snapshot.map{job->
                // A single missing vacancy must not erase the other review rows.
                // An identity or connectivity failure still stops this inspection.
                try{prepare(job)}catch(e:JoblyFailure){
                    if(snapshot.size==1)throw e
                    when(e.status){
                        404->outcome(job,"UNAVAILABLE")
                        410->outcome(job,"CLOSED")
                        else->throw e
                    }
                }
            }
            valid()
            items=checked
            val pending=checked.filter{it.canSend}
            if(pending.map{it.data.field("version") to it.data.field("file")}.distinct().size>1){
                error="STALE";return
            }
            if(pending.size>1){
                valid()
                val reply=session.call("/applications/bulk-check","POST",JSONObject().put("selectedCount",pending.size))
                valid()
                check(reply.opt("ok")==true && reply.getInt("selectedCount")==pending.size && reply.getInt("weeklyRemaining")>=pending.size)
            }
            count=pending.size
        }catch(e:Exception){error=failure(e)}finally{busy=false}
    }
    LaunchedEffect(session,session.owner,ticket){inspect()}
    val ready=items.filter{it.canSend}
    fun submit(){
        if(busy || ready.isEmpty() || error.isNotEmpty())return
        busy=true;tried=true;error=""
        scope.launch{
            try{
                for((i,current) in ready.withIndex()){
                    valid()
                    stage="${i+1} / ${ready.size}"
                    val j=current.job

                    val result=try{
                        val fresh=prepare(j)
                        when{
                            fresh.state=="RECEIVED" -> fresh
                            !fresh.canSend -> fresh
                            listOf("revision","version","file").any{current.data.field(it)!=fresh.data.field(it)}->outcome(j,"STALE")
                            else->{
                                valid()
                                val reply=session.internalOffer(j.id,"apply",fresh.data,count)
                                valid()
                                if(reply.field("state")=="RECEIVED")Submission(j,reply,reply.opt("replayed")!=true)
                                else if(reply.field("state") in setOf("CLOSED","CLASSIC","STALE","EXISTING","QUOTA","CV_REQUIRED"))Submission(j,reply)
                                else current
                            }
                        }
                    }catch(e:Exception){
                        val reason=failure(e)
                        if(reason=="UNKNOWN")current else outcome(j,reason)
                    }
                    valid()
                    // A business reply can stop the batch even when the transport didn't throw.
                    // Never rewrite earlier receipts or attempts still awaiting verification.
                    val stop=result.state in setOf("DENIED","QUOTA","UNAVAILABLE")
                    val unattempted=if(stop) ready.drop(i+1).map{it.job.key}.toSet() else emptySet()
                    items=items.map{if(it.job.key==j.key)result else if(it.job.key in unattempted)outcome(it.job,"NOT_SENT") else it}
                    if(result.state=="RECEIVED")finished(j.key,result.data)
                    if(stop)break
                }
            }catch(e:Exception){error=failure(e)}finally{busy=false;stage=""}
        }
    }
    // Keep the disclosure, receipt list and exit reachable when the sheet is short.
    val reviewScroll=rememberScrollState()
    LaunchedEffect(tried,busy){if(tried && !busy)reviewScroll.scrollTo(0)}
    BoxWithConstraints(Modifier.fillMaxWidth().navigationBarsPadding()){
        val large=androidx.compose.ui.platform.LocalDensity.current.fontScale>=1.5f
        val unified=maxHeight<340.dp || (large && maxHeight<520.dp)
        val track=Modifier.verticalScroll(reviewScroll)
        Column(Modifier.fillMaxWidth().then(if(unified)track else Modifier)
            .padding(horizontal=18.dp,vertical=8.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
        val viewport=if(unified)Modifier else Modifier.weight(1f,fill=false).then(track)
        Column(viewport.fillMaxWidth().testTag("review-content"),verticalArrangement=Arrangement.spacedBy(8.dp)){
            Text(t.talentText("Mon dossier","My application","ملف طلبي")+" · "+snapshot.size,Modifier.semantics{heading()},style=MaterialTheme.typography.titleLarge)
            if(tried && !busy){
                val n=items.count{it.sent}
                val old=items.count{it.state=="RECEIVED" && !it.sent}
                val other=items.count{it.state in setOf("EXTERNAL","CLASSIC","CV_REQUIRED")}
                val skipped=items.count{it.state=="NOT_SENT"}
                val existing=items.count{it.state=="EXISTING"}
                val unconfirmed=items.count{it.canSend}
                val failures=items.size-n-old-other-skipped-existing-unconfirmed
                val extra=buildString{
                    if(unconfirmed>0)append(t.talentText(" · à vérifier $unconfirmed"," · unconfirmed $unconfirmed"," · غير مؤكد $unconfirmed"))
                    if(existing>0)append(t.talentText(" · dossiers existants $existing"," · existing files $existing"," · ملفات موجودة $existing"))
                    if(skipped>0)append(t.talentText(" · non tentées $skipped"," · unattempted $skipped"," · لم تُحاول $skipped"))
                }
                Text(t.talentText("Envoyées $n · déjà reçues $old · à finaliser $other · échecs $failures",
                    "Sent $n · on file $old · to complete $other · failed $failures",
                    "أُرسلت $n · مستلمة $old · للإكمال $other · فشل $failures")+extra,
                    Modifier.fillMaxWidth().testTag("review-finished").semantics{liveRegion=LiveRegionMode.Polite})
            }
            Text("Talent · "+session.name)
            val shared=ready.firstOrNull()?.data
            if(shared!=null){
                Text("CV · "+shared.field("file")+" · "+deskCvVersion(shared.field("version"),t))
                Text(t.talentText("Seules les offres prêtes recevront votre profil et une copie privée durable de ce PDF, même si vous le remplacez.",
                    "Only ready jobs receive your profile and a private copy of this PDF, retained even if replaced.",
                    "تتلقى الوظائف الجاهزة فقط ملفك ونسخة خاصة محفوظة من السيرة حتى عند استبدالها."))
            }
            for(s in items){
                HorizontalDivider()
                Text(s.job.title,Modifier.semantics{heading()},style=MaterialTheme.typography.titleMedium)
                val label=if(tried && s.canSend && !busy)t.applyLabel("UNKNOWN") else t.applyLabel(s.state)
                Text(label,Modifier.testTag("result-"+s.job.id+"-"+s.state),
                    color=when(s.state){
                        "RECEIVED","READY"->if(tried && s.canSend && !busy) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                        "EXTERNAL","CLASSIC","CV_REQUIRED","EXISTING"->MaterialTheme.colorScheme.onSurface
                        else->MaterialTheme.colorScheme.error
                    })
                if(s.state=="RECEIVED")SelectionContainer{
                    Text(s.data.field("reference")+" · "+deskLocalDate(s.data.field("submittedAt"),t))
                }
            }
            if(error.isNotEmpty())Text(t.applyLabel(error),Modifier.testTag("submit-error"),color=MaterialTheme.colorScheme.error)
        }
        if(busy){
            if(metricMotion())LinearProgressIndicator(Modifier.fillMaxWidth())
            else if(stage.isBlank())Text(t.talentText("Vérification du dossier…","Checking application…","جارٍ التحقق من الملف…"),Modifier.semantics{liveRegion=LiveRegionMode.Polite})
            if(stage.isNotBlank())Text(stage,Modifier.semantics{liveRegion=LiveRegionMode.Polite})
        }
        if(!busy && error.isEmpty() && ready.isNotEmpty())ApplyButton(t,"confirm-apply",
            if(tried)t.talentText("Vérifier et réessayer","Check and retry","تحقق وأعد المحاولة")+" · "+ready.size
            else t.talentText("Confirmer l’envoi","Confirm submission","تأكيد الإرسال")+" · "+ready.size){submit()}
        if(!busy && !tried && error in setOf("UNKNOWN","UNAVAILABLE"))TextButton(onClick={busy=true;scope.launch{inspect()}},modifier=Modifier.testTag("review-recheck")){Text(t.talentText("Revérifier","Check again","تحقق مجددًا"))}
        TextButton(enabled=!busy,onClick=dismiss,modifier=Modifier.testTag("review-back")){Text(t.talentText("Retour","Back","رجوع"))}
    }
}
}
