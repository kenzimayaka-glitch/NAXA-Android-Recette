package com.jobly.android

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

/** Session memory only. Store no contact, signed address, company record or résumé. */
internal data class JobBookmark(val source:String,val id:String,val title:String,val deadline:Long?){
    init {require(source=="discovery" || source=="recruiter");localId(id)}
    val key get()="$source:$id"
    fun reference()=JSONObject().put("source",source).put("id",id)
}
internal class TalentChoices {
    val favorites=mutableStateMapOf<String,JobBookmark>()
    val basket=mutableStateMapOf<String,JobBookmark>()
    fun canAdd(offer:JobBookmark,applications:JSONArray):Boolean{
        for(i in 0 until applications.length()){
            val a=applications.getJSONObject(i)
            if(a.getString("status") !in setOf("SUBMITTED","SUBMITTING","PREPARED","USER_REVIEW"))continue
            val source=a.getString("source")
            val id=if(!a.isNull("jobId"))a.getString("jobId") else a.getString("recruiterJobId")
            if("$source:$id"==offer.key)return false
        }
        return true
    }
    suspend fun checkRoom(session:JoblySession):Int{
        val stamp=session.photoTicket()
        val frozen=basket.values.toList()
        val selected=frozen.filter{it.source=="recruiter"}
        require(frozen.size in 1..10 && selected.isNotEmpty())
        fun current()=session.photoTicket()==stamp && frozen.size==basket.size && frozen.all{basket[it.key]==it} &&
            selected.all{session.serverTime.before(it.deadline)}
        check(current())
        val history=session.call("/applications").getJSONArray("applications")
        check(current() && selected.all{canAdd(it,history)})
        val response=session.call("/applications/bulk-check","POST",JSONObject().put("selectedCount",selected.size))
        check(current() && response.opt("ok")==true && response.getInt("selectedCount")==selected.size)
        return response.getInt("weeklyRemaining").also{check(it>=selected.size)}
    }
}
@OptIn(ExperimentalLayoutApi::class)
@Composable internal fun OfferActions(session:JoblySession,t:DeskLanguage,source:String,id:String,
    info:JSONObject,end:Long?,closed:Boolean,expired:()->Unit){
    val shelf=LocalJobFeed.current.choices
    val name=info.optString("displayTitle").takeUnless{it.isBlank() || it=="null"}?.trim()?.take(160) ?: info.optString("title").trim().take(160)
    if(name.isBlank() || name=="null")return
    val offer=JobBookmark(source,id,name,end)
    val key=offer.key
    val star=shelf.favorites.containsKey(key)
    val picked=shelf.basket.containsKey(key)
    val scope=rememberCoroutineScope()
    var busy by remember(key){mutableStateOf(false)}
    var error by remember(key){mutableStateOf("")}
    FlowRow(horizontalArrangement=Arrangement.spacedBy(8.dp)){
        FilterChip(selected=star,onClick={
            if(star)shelf.favorites.remove(key) else shelf.favorites[key]=offer
        },leadingIcon={key(key){SavedHeart(star)}},label={Text(t.talentText("Favori","Favorite","المفضلة"))},modifier=Modifier.testTag("job-favorite"))
        if(picked || (!closed && info.opt("applicationReady")==true)){
            FilterChip(selected=picked,enabled=!busy && (picked || shelf.basket.size<10),onClick={
                error=""
                if(picked)shelf.basket.remove(key)
                else if(!busy && !closed && session.serverTime.before(end)){
                    busy=true
                    scope.launch{
                        try{
                            val ticket=session.photoTicket()
                            val history=session.call("/applications").getJSONArray("applications")
                            if(!shelf.canAdd(offer,history))error=t.talentText("Déjà dans vos candidatures.","Already in applications.","موجود في طلباتك.")
                            else {
                                check(ticket==session.photoTicket() && session.serverTime.before(end) && shelf.basket.size<10)
                                shelf.basket[key]=offer
                            }
                        }catch(e:CancellationException){throw e}
                        catch(e:Exception){if((e as? JoblyFailure)?.status==401)expired() else error=t.error(e)}
                        finally{busy=false}
                    }
                }
            },label={Text(t.talentText("Panier","Basket","السلة"))},modifier=Modifier.testTag("job-basket"))
        }
    }
    if(busy)LinearProgressIndicator(Modifier.fillMaxWidth())
    if(error.isNotBlank())Text(error,Modifier.semantics{liveRegion=LiveRegionMode.Polite},color=MaterialTheme.colorScheme.error)
}

@OptIn(ExperimentalMaterial3Api::class,ExperimentalLayoutApi::class)
@Composable internal fun TalentShelf(session:JoblySession,t:DeskLanguage,open:(JSONObject)->Unit,expired:()->Unit){
    val choices=LocalJobFeed.current.choices
    var showing by remember{mutableStateOf(false)}
    var review by remember{mutableStateOf<List<JobBookmark>?>(null)}
    review?.let{frozen->
        ModalBottomSheet(onDismissRequest={review=null},sheetState=rememberModalBottomSheetState(skipPartiallyExpanded=true)){
            ReviewApplications(session,t,frozen,expired,{key,_->choices.basket.remove(key)},{review=null})
        }
        return
    }
    val total=(choices.favorites.keys+choices.basket.keys).size
    if(total==0)return
    TextButton(onClick={showing=true},modifier=Modifier.testTag("job-choices")){
        Text(t.talentText("Sélection","Saved","المحفوظات")+" · "+total+"  /  "+t.talentText("Panier","Basket","السلة")+" · "+choices.basket.size)
    }
    if(!showing)return
    ModalBottomSheet(onDismissRequest={showing=false}){
        val scope=rememberCoroutineScope()
        var basket by remember{mutableStateOf(choices.basket.isNotEmpty())}
        var busy by remember{mutableStateOf(false)}
        var remaining by remember{mutableStateOf<Int?>(null)}
        var error by remember{mutableStateOf("")}
        val entries=if(basket)choices.basket else choices.favorites
        LazyColumn(Modifier.fillMaxWidth().padding(horizontal=18.dp).navigationBarsPadding(),
            verticalArrangement=Arrangement.spacedBy(10.dp)){
            item{
                Text(t.talentText("Cette session","This session","هذه الجلسة"),Modifier.semantics{heading()},style=MaterialTheme.typography.titleLarge)
                FlowRow(horizontalArrangement=Arrangement.spacedBy(8.dp)){
                    FilterChip(selected=!basket,onClick={basket=false},enabled=!busy,label={Text(t.talentText("Favoris","Favorites","المفضلة")+" · "+choices.favorites.size)})
                    FilterChip(selected=basket,onClick={basket=true},enabled=!busy,label={Text(t.talentText("Panier","Basket","السلة")+" · "+choices.basket.size+"/10")})
                }
            }
            items(entries.values.toList(),key={it.key}){offer->
                Column{
                    TextButton(onClick={showing=false;open(offer.reference())},enabled=!busy){Text(offer.title)}
                    TextButton(onClick={entries.remove(offer.key);remaining=null;error=""},enabled=!busy){
                        val remove=t.talentText("Retirer","Remove","إزالة")
                        Text(remove,Modifier.clearAndSetSemantics{contentDescription="$remove · ${offer.title}"})
                    }
                    HorizontalDivider()
                }
            }
            if(basket && entries.isNotEmpty())item{
                if(entries.values.any{it.source=="recruiter"})Button(enabled=!busy,modifier=Modifier.testTag("job-check-room"),onClick={
                    if(!busy){
                        busy=true;error="";remaining=null
                        scope.launch{
                            try{remaining=choices.checkRoom(session)}
                            catch(e:CancellationException){throw e}
                            catch(e:Exception){if((e as? JoblyFailure)?.status==401)expired() else error=when((e as? JoblyFailure)?.status){
                                403->t.talentText("Sélection non autorisée par votre formule.","Selection outside your plan.","الخطة لا تسمح بهذه المجموعة.")
                                429->t.talentText("Quota ou limite temporaire atteint.","Quota or temporary limit reached.","تم بلوغ الحد.")
                                else->t.talentText("Vérification impossible. Rouvrez les offres.","Cannot verify. Reopen the jobs.","تعذر التحقق. افتح الوظائف مجددًا.")
                            }}finally{busy=false}
                        }
                    }
                }){Text(t.talentText("Vérifier le quota","Check quota","تحقق من الحصة"))}
                if(busy)LinearProgressIndicator(Modifier.fillMaxWidth())
                if(error.isNotBlank())Text(error,Modifier.semantics{liveRegion=LiveRegionMode.Polite},color=MaterialTheme.colorScheme.error)
                remaining?.let{Text(t.talentText("Quota hebdomadaire restant","Weekly allowance left","المتبقي هذا الأسبوع")+" · "+it,
                    Modifier.semantics{liveRegion=LiveRegionMode.Polite}.testTag("job-room"))}
                ApplyButton(t,"review-selection",t.talentText("Vérifier mes candidatures","Review applications","مراجعة الطلبات")+" · "+entries.size,!busy){
                    if(entries.size in 1..10){ review=entries.values.sortedBy{it.key};showing=false }
                }
                Text(t.talentText("Vous confirmerez avant tout envoi. Les offres externes restent à finaliser chez le partenaire.","Review before sending. External jobs must be completed with the partner.","تأكيد قبل الإرسال. تُستكمل الطلبات الخارجية لدى الشريك."))
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable internal fun TalentWatch(session:JoblySession,t:DeskLanguage,market:TalentRegion,expired:()->Unit){
    if(market.scope!="countries" || market.countries.size<2)return
    key(market){
        var state by remember{mutableIntStateOf(0)}
        var busy by remember{mutableStateOf(false)}
        var error by remember{mutableStateOf("")}
        val scope=rememberCoroutineScope()
        val codes=market.countries
        fun request(activate:Boolean){
            if(busy || (activate && state!=1))return
            busy=true;error=""
            scope.launch{
                try{
                    val input=JSONObject().put("marketScope","COUNTRIES").put("targetCountryCodes",JSONArray(codes))
                        .put("mode",if(activate)"ACTIVE" else "PREPARE")
                    val reply=session.call("/jia/watch-subscriptions","POST",input)
                    check(reply.getJSONObject("decision").opt("allowed")==true)
                    if(activate){
                        val sub=reply.getJSONObject("subscription")
                        check(sub.opt("active")==true && sub.getString("key")=="talent-market:"+codes.joinToString("-"))
                        state=2
                    }else{
                        val values=reply.getJSONObject("market").getJSONArray("targetCountryCodes")
                        check(reply.opt("prepared")==true && reply.opt("active")==false && (0 until values.length()).map{values.getString(it)}==codes)
                        state=1
                    }
                }catch(e:CancellationException){throw e}
                catch(e:Exception){if((e as? JoblyFailure)?.status==401)expired() else error=t.error(e)}
                finally{busy=false}
            }
        }
        when(state){
            0->TextButton(enabled=!busy,onClick={request(false)}){Text(t.talentText("Préparer une veille","Prepare job alerts","تحضير متابعة الوظائف"))}
            1->ConfirmAction(t,t.talentText("Activer la veille","Enable alerts","تفعيل المتابعة"),
                t.talentText("Activer le résumé quotidien des nouvelles offres pour ces pays ?","Enable a daily digest of new jobs for these countries?","هل تريد تفعيل ملخص يومي للوظائف الجديدة في هذه الدول؟")+" "+codes.joinToString(", "),busy){request(true)}
            2->Text(t.talentText("Veille activée","Alerts enabled","تم تفعيل المتابعة"),Modifier.semantics{liveRegion=LiveRegionMode.Polite})
        }
        if(busy)LinearProgressIndicator(Modifier.fillMaxWidth())
        if(error.isNotBlank())Text(error,Modifier.semantics{liveRegion=LiveRegionMode.Polite},color=MaterialTheme.colorScheme.error)
    }
}

/** Local choice only. The chip owns its single semantic action and selected state. */
@Composable private fun SavedHeart(saved:Boolean) {
    val ink=LocalContentColor.current
    val move=metricMotion()
    val fill by androidx.compose.animation.core.animateFloatAsState(
        targetValue=if(saved)1f else 0f,
        animationSpec=if(move)androidx.compose.animation.core.tween(240) else androidx.compose.animation.core.snap(),
        label="favorite-fill"
    )
    androidx.compose.foundation.Canvas(Modifier.size(19.dp)){
        val u=size.minDimension/24f
        val heart=androidx.compose.ui.graphics.Path().apply{
            moveTo(12*u,21*u)
            cubicTo(9*u,18*u,2*u,13.8f*u,2*u,8.2f*u)
            cubicTo(2*u,2.1f*u,9*u,1.4f*u,12*u,6.1f*u)
            cubicTo(15*u,1.4f*u,22*u,2.1f*u,22*u,8.2f*u)
            cubicTo(22*u,13.8f*u,15*u,18*u,12*u,21*u)
            close()
        }
        val f=if(move)fill.coerceIn(0f,1f) else if(saved)1f else 0f
        if(f>0f)clipPath(heart){
            val y=(23f-22f*f)*u
            val crest=12f*f*(1f-f)*u
            val liquid=androidx.compose.ui.graphics.Path().apply{
                moveTo(0f,y)
                cubicTo(8*u,y-crest,16*u,y+crest,24*u,y)
                lineTo(24*u,24*u);lineTo(0f,24*u);close()
            }
            drawPath(liquid,ink)
        }
        drawPath(heart,ink,style=androidx.compose.ui.graphics.drawscope.Stroke(width=1.8f*u,join=androidx.compose.ui.graphics.StrokeJoin.Round))
    }
}
