package com.jobly.android

import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.jobly.android.partners.*
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

// The host may supply a reviewed category from the authorised channel.
// No raw category, external identifier or URL joins a Jobly offer.
internal enum class CMTopic { TECH, DESIGN, OTHER }

internal class CMPanel(
    now:()->Long?, owner:Any, activeTalentCM:()->Any?, grant:(Source)->Permit?,
    val topic:(PartnerCard)->CMTopic = { CMTopic.OTHER },
    private val visit:(String)->Unit
): AutoCloseable {
    private val main=Handler(Looper.getMainLooper())
    private val display=PartnerDisplay(now,owner,activeTalentCM,grant){
        main.post { if(!closed && foreground) refresh() }
    }
    private var closed=false
    private var foreground=true
    var cards by mutableStateOf(emptyList<PartnerCard>())
        private set
    var selected by mutableStateOf<PartnerCard?>(null)
        private set
    private fun show(next:List<PartnerCard>){
        cards=next
        if(next.none{it===selected})selected=null
    }
    fun submit(source:Source,snapshot:Snapshot){
        check(Looper.myLooper()==Looper.getMainLooper())
        if(!closed && foreground)show(display.replace(source,snapshot).cards)
    }
    fun refresh(){ if(foreground&&!closed)show(display.resume().cards) }
    fun hide(){ foreground=false; show(emptyList()); display.resume() }
    fun resume(){ if(!foreground&&!closed){foreground=true;refresh()} }
    fun back(){selected=null}
    private fun checked(card:PartnerCard):String?{
        if(!foreground||closed||cards.none{it===card})return null
        return display.destination(card) ?: run { refresh(); null }
    }
    fun detail(card:PartnerCard){ if(checked(card)!=null)selected=card }
    fun open(card:PartnerCard){ checked(card)?.let(visit) }
    override fun close(){ closed=true; show(emptyList()); display.close() }
}

private class CMCopy(val lang:String){
    fun tr(fr:String,en:String,ar:String)=when(lang){"ar"->ar;"en"->en;else->fr}
    val partners=tr("Partenaires","Partners","الشركاء")
    val remote=tr("À distance depuis le Cameroun","Remote from Cameroon","عن بُعد من الكاميرون")
    val all=tr("Toutes","All","الكل")
    val sources=tr("Toutes les sources","All sources","كل المصادر")
    val empty=tr("Aucune offre partenaire pour cette sélection","No partner jobs match this selection","لا توجد وظائف شريكة تطابق الاختيار")
    val clear=tr("Effacer les filtres","Clear filters","مسح عوامل التصفية")
    val read=tr("Voir la fiche","View details","عرض التفاصيل")
    val back=tr("Retour aux résultats","Back to results","العودة إلى النتائج")
    val search=tr("Métier ou entreprise","Job title or company","المسمى الوظيفي أو الشركة")
    fun topic(t:CMTopic)=when(t){
        CMTopic.TECH->tr("Informatique","Technology","تقنية المعلومات")
        CMTopic.DESIGN->tr("Design","Design","التصميم")
        CMTopic.OTHER->tr("Autre","Other","أخرى")
    }
    fun expiry(c:PartnerCard):String{
        val value=c.providerExpiresAt?:return tr("Clôture non précisée","Closing date not provided","تاريخ الإغلاق غير محدد")
        val date=DateTimeFormatter.ofPattern("d MMM uuuu · HH:mm",Locale.forLanguageTag(lang))
            .withZone(ZoneOffset.UTC).format(Instant.ofEpochMilli(value))
        return tr("Clôture","Closes","الإغلاق")+" · "+date+" UTC"
    }
    fun link(c:PartnerCard)=tr("Voir sur ","Visit ","عرض على ")+"\u2066"+c.sourceLabel+" ↗\u2069"
}

// Test overlay of J-073 and J-072. Native slots retain their existing typed
// actions. A partner can only open the checked external destination.
@Composable internal fun PartnerJobs(
    panel:CMPanel?,lang:String,joblyDetail:NativeJobDetailData?,
    onJoblyBack:()->Unit, onJoblyFull:()->Unit, onJoblyAction:(String)->Unit,
    joblyList:@Composable ()->Unit
){
    if(panel!=null){
        val activity=LocalActivity.current as? ComponentActivity
        DisposableEffect(panel,activity){
            val observer=LifecycleEventObserver{_,event->
                when(event){
                    Lifecycle.Event.ON_PAUSE->panel.hide()
                    Lifecycle.Event.ON_RESUME->panel.resume()
                    else->Unit
                }
            }
            if(activity==null)panel.hide() else activity.lifecycle.addObserver(observer)
            onDispose{activity?.lifecycle?.removeObserver(observer);panel.close()}
        }
    }
    if(joblyDetail!=null){
        NativeJobDetailScreen(joblyDetail,lang,onJoblyFull,onJoblyBack,onAction=onJoblyAction)
        return
    }
    if(panel==null||lang !in listOf("fr","en","ar")){joblyList();return}
    val copy=remember(lang){CMCopy(lang)}
    var remote by remember(panel){mutableStateOf(false)}
    var query by remember(panel){mutableStateOf("")}
    var topic by remember(panel){mutableStateOf<CMTopic?>(null)}
    var source by remember(panel){mutableStateOf<String?>(null)}
    val state=key(query,topic,source){rememberLazyListState()}
    val selected=panel.selected
    BackHandler(remote){ if(selected!=null)panel.back() else {panel.refresh();remote=false} }
    CompositionLocalProvider(LocalLayoutDirection provides if(lang=="ar")LayoutDirection.Rtl else LayoutDirection.Ltr){
        if(remote && selected!=null){
            PartnerDetail(panel,copy,selected)
        }else Column(Modifier.fillMaxSize()){
            Row(Modifier.fillMaxWidth().padding(horizontal=16.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)){
                listOf(false,true).forEach{partner->
                    FilterChip(selected=remote==partner,onClick={if(!partner)panel.refresh();remote=partner},
                        label={Text(if(partner)copy.partners else "Jobly")},
                        modifier=Modifier.heightIn(min=48.dp).testTag(if(partner)"cm-partners" else "cm-jobly"))
                }
            }
            if(!remote){ Box(Modifier.weight(1f)){joblyList()} }
            else {
                val shown=panel.cards.filter{card->
                    (source==null || card.sourceLabel==source) && (topic==null || panel.topic(card)==topic) &&
                    listOf(card.title,card.company).any{it.contains(query.trim(),ignoreCase=true)}
                }
                LazyColumn(Modifier.weight(1f).fillMaxWidth().testTag("cm-results"),state=state,
                    contentPadding=PaddingValues(horizontal=16.dp,vertical=8.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
                    item{
                        Column(verticalArrangement=Arrangement.spacedBy(6.dp)){
                            Text(copy.remote,Modifier.semantics{heading()},style=MaterialTheme.typography.titleLarge)
                            OutlinedTextField(query,{query=it.take(120)},label={Text(copy.search)},
                                modifier=Modifier.fillMaxWidth().testTag("cm-query"),singleLine=true)
                            LazyRow(horizontalArrangement=Arrangement.spacedBy(6.dp)){
                                items(listOf<CMTopic?>(null)+CMTopic.entries){t->
                                    FilterChip(topic==t,{topic=t},label={Text(t?.let(copy::topic)?:copy.all)},
                                        modifier=Modifier.testTag("cm-topic-"+(t?.name?:"all")).heightIn(min=48.dp))
                                }
                            }
                            LazyRow(horizontalArrangement=Arrangement.spacedBy(6.dp)){
                                items(listOf<String?>(null)+Source.entries.map{it.label}){name->
                                    FilterChip(source==name,{source=name},label={Text(name?:copy.sources)},
                                        modifier=Modifier.testTag("cm-source-"+(name?:"all")).heightIn(min=48.dp))
                                }
                            }
                            Text(copy.partners+" · "+shown.size,Modifier.testTag("cm-count"),style=MaterialTheme.typography.labelLarge)
                        }
                    }
                    if(shown.isEmpty())item{
                        Column{
                            Text(copy.empty,Modifier.testTag("cm-empty"))
                            TextButton(onClick={query="";source=null;topic=null},modifier=Modifier.testTag("cm-clear")){Text(copy.clear)}
                        }
                    }
                    items(shown){card->
                        AlphaImmersiveCard(Modifier.fillMaxWidth()){
                            Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(6.dp)){
                                Text(card.sourceLabel+" · "+copy.topic(panel.topic(card)),style=MaterialTheme.typography.labelLarge)
                                Text(card.title,style=MaterialTheme.typography.titleLarge)
                                Text(card.company)
                                Text(copy.expiry(card),style=MaterialTheme.typography.bodyMedium)
                                OutlinedButton(onClick={panel.detail(card)},modifier=Modifier.fillMaxWidth()
                                    .heightIn(min=48.dp).testTag("cm-read-"+card.sourceLabel)){Text(copy.read)}
                                LinkButton(panel,card,copy)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable private fun LinkButton(panel:CMPanel,card:PartnerCard,copy:CMCopy){
    AlphaImmersiveButton(onClick={panel.open(card)},modifier=Modifier.fillMaxWidth()
        .heightIn(min=48.dp).testTag("cm-link-"+card.sourceLabel)){Text(copy.link(card))}
}

@Composable private fun PartnerDetail(panel:CMPanel,copy:CMCopy,card:PartnerCard){
    LazyColumn(Modifier.fillMaxSize().testTag("cm-detail"),contentPadding=PaddingValues(18.dp),
        verticalArrangement=Arrangement.spacedBy(14.dp)){
        item{OutlinedButton(onClick=panel::back,modifier=Modifier.testTag("cm-back").heightIn(min=48.dp)){Text(copy.back)}}
        item{
            Column(verticalArrangement=Arrangement.spacedBy(10.dp)){
                Text(copy.partners+" · "+card.sourceLabel,style=MaterialTheme.typography.labelLarge)
                Text(card.title,Modifier.semantics{heading()},style=MaterialTheme.typography.headlineMedium)
                Text(card.company,style=MaterialTheme.typography.titleMedium)
                Text(copy.remote)
                Text(copy.topic(panel.topic(card)))
                Text(copy.expiry(card),Modifier.testTag("cm-expiry"))
                card.excerpt?.let{Text(it)}
            }
        }
        item{LinkButton(panel,card,copy)}
    }
}
