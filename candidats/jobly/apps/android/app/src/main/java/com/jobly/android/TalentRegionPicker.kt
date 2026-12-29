package com.jobly.android

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import java.text.Collator
import java.util.Locale

internal data class TalentRegion(val scope:String="local",val countries:List<String> = emptyList())
internal val LocalTalentRegion=staticCompositionLocalOf<MutableState<TalentRegion>?>{null}

@OptIn(ExperimentalLayoutApi::class)
@Composable internal fun TalentRegionPicker(t:DeskLanguage,market:TalentRegion,select:(TalentRegion)->Unit){
    var choosing by remember{mutableStateOf(false)}
    val multi=t.talentText("Pays ciblés","Countries","بلدان محددة")
    FlowRow(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
        FilterChip(selected=market.scope=="local",onClick={select(TalentRegion())},modifier=Modifier.testTag("market-local"),
            label={Text(t.talentText("Mon pays","My country","بلدي"))})
        FilterChip(selected=market.scope=="africa",onClick={select(TalentRegion("africa"))},modifier=Modifier.testTag("market-africa"),
            label={Text(t.talentText("Afrique","Africa","أفريقيا"))})
        FilterChip(selected=market.scope=="countries",onClick={choosing=true},modifier=Modifier.testTag("market-countries"),label={Text(multi)})
    }
    if(market.scope!="local")Text(if(market.scope=="africa")t.talentText("Afrique hors pays du profil, si connu","Africa excluding your profile country if known","أفريقيا باستثناء بلد الملف إذا كان معروفًا")
        else market.countries.joinToString(" · "),style=MaterialTheme.typography.bodyMedium,modifier=Modifier.padding(bottom=8.dp))
    if(!choosing)return
    var pending by remember(market){mutableStateOf(market.countries.toSet())}
    var filter by remember{mutableStateOf("")}
    val language=when{t.arabic->"ar";t.english->"en";else->"fr"}
    val regions=remember(language){
        val locale=Locale(language)
        val collator=Collator.getInstance(locale)
        Locale.getISOCountries().map{code->code to Locale("",code).getDisplayCountry(locale)}
            .sortedWith{a,b->collator.compare(a.second,b.second)}
    }
    val matches=remember(filter,regions){
        val query=searchKey(filter)
        regions.filter{(code,name)->query.isBlank() || searchKey(name).contains(query) || searchKey(code)==query}
    }
    AlertDialog(onDismissRequest={choosing=false},
        title={Text(multi)},
        text={
            LazyColumn(Modifier.fillMaxWidth().heightIn(max=380.dp)){
                item{
                    Text(t.talentText("À partir de START. Choisissez au moins deux pays.","START or higher. Choose at least two countries.","من خطة START. اختر بلدين على الأقل."))
                    OutlinedTextField(value=filter,onValueChange={filter=it.take(100)},singleLine=true,
                        modifier=Modifier.fillMaxWidth().testTag("market-search"),
                        label={Text(t.talentText("Nom ou code pays","Country or code","اسم البلد أو الرمز"))})
                }
                if(matches.isEmpty())item{Text(t.talentText("Aucun résultat.","No results.","لا نتائج."))}
                items(matches,key={it.first}){(code,name)->
                    val selected=code in pending
                    Row(Modifier.fillMaxWidth().heightIn(min=48.dp).testTag("market-country-"+code)
                        .toggleable(value=selected,role=Role.Checkbox,onValueChange={checked->
                            pending=if(checked)pending+code else pending-code
                        }),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)){
                        Checkbox(checked=selected,onCheckedChange=null)
                        Text(name+" · "+code,Modifier.weight(1f))
                    }
                }
            }
        },
        confirmButton={Button(onClick={choosing=false;select(TalentRegion("countries",pending.sorted()))},
            enabled=pending.size>=2,modifier=Modifier.testTag("market-apply")){
            Text(t.talentText("Appliquer","Apply","تطبيق")+" ("+pending.size+")")
        }},
        dismissButton={TextButton(onClick={choosing=false}){Text(t.talentText("Annuler","Cancel","إلغاء"))}}
    )
}

internal val localMarkets="AO BF BI BJ BW CD CF CG CI CM CV DJ DZ EG ER ET GA GH GM GN GQ GW KE KM LR LS LY MA MG ML MR MU MW MZ NA NE NG RW SC SD SL SN SO SS ST SZ TD TG TN TZ UG ZA ZM ZW".split(" ").toSet()

@Composable internal fun MarketContext(t:DeskLanguage,region:TalentRegion,data:org.json.JSONObject,
    select:(TalentRegion)->Unit){
    val facts=data.optJSONObject("market")?:return
    val missing=region.scope=="local" && facts.optBoolean("selectionRequired")
    val local=facts.field("countryCode")
    var choosing by remember(region){mutableStateOf(false)}
    val choose=t.talentText("Choisir un pays","Choose a country","اختر بلدًا")
    if(missing){
        Text(t.talentText("Dans quel pays cherchez-vous ?","Where are you looking for work?","في أي بلد تبحث عن عمل؟"),
            Modifier.testTag("market-required"),style=MaterialTheme.typography.titleLarge)
        Text(t.talentText("Pays du profil non reconnu. Le choix s’applique à cette recherche seulement.",
            "We could not identify your profile country. Your choice applies to this search only.",
            "لم نتعرّف على بلد ملفك. اختيارك خاص بهذا البحث فقط."))
    }
    if(region.scope=="local" && facts.optBoolean("canSelect")){
        Button(onClick={choosing=true},modifier=Modifier.testTag("choose-local").heightIn(min=48.dp),
            colors=ButtonDefaults.buttonColors(containerColor=AlphaDesign.Canary,contentColor=AlphaDesign.Ink)){
            Text(if(missing)choose else t.talentText("Changer de pays","Change country","تغيير البلد")+" · "+local)
        }
    }
    if(!missing && data.has("totalAvailable")){
        val total=data.optInt("totalAvailable")
        val cutoff=data.optJSONObject("matchingPolicy")?.optInt("matchingThreshold",-1)?:-1
        val above=data.optInt("matchingCount",-1)
        val country=if(region.scope=="local" && local.isNotBlank())" · "+local else ""
        Text(t.talentText("Offres disponibles","Available jobs","الوظائف المتاحة")+country+" · "+total,Modifier.testTag("market-count"))
        if(cutoff in 1..100 && above in 0..total && total>0)Text(t.talentText(
            "$above à $cutoff % ou plus. Le score ne masque aucune offre.",
            "$above at $cutoff% or above. Scores do not hide jobs.",
            "$above بنسبة $cutoff٪ أو أكثر. الدرجات لا تخفي الوظائف."),Modifier.testTag("score-rule"))
    }
    if(choosing){
        val locale=Locale(if(t.arabic)"ar" else if(t.english)"en" else "fr")
        val all=remember(locale){val c=Collator.getInstance(locale)
            localMarkets.map{it to Locale("",it).getDisplayCountry(locale)}.sortedWith{a,b->c.compare(a.second,b.second)}}
        var query by remember{mutableStateOf("")}
        val matches=all.filter{query.isBlank()||searchKey(it.second).contains(searchKey(query))||it.first.equals(query.trim(),true)}
        AlertDialog(onDismissRequest={choosing=false},title={Text(choose)},text={
            LazyColumn(Modifier.fillMaxWidth().heightIn(max=370.dp)){
                item{OutlinedTextField(query,{query=it.take(60)},Modifier.testTag("local-query"),singleLine=true,
                    label={Text(t.talentText("Nom ou code pays","Country or code","اسم البلد أو الرمز"))})}
                if(matches.isEmpty())item{Text(t.talentText("Aucun pays trouvé","No country found","لم يتم العثور على بلد"))}
                items(matches,key={it.first}){(code,name)->
                    TextButton(onClick={choosing=false;select(TalentRegion("local",listOf(code)))},
                        modifier=Modifier.fillMaxWidth().heightIn(min=48.dp).testTag("local-"+code)){Text(name+" · "+code)}
                }
            }
        },confirmButton={TextButton(onClick={choosing=false}){Text(t.talentText("Fermer","Close","إغلاق"))}})
    }
}
