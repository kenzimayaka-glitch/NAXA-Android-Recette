package com.jobly.android

import android.graphics.BitmapFactory
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URI
import javax.net.ssl.HttpsURLConnection

private val nonEditorial=Regex("""(?is)<(script|style)\b[^>]*>.*?</\1\s*>""")
private val breaks=Regex("(?i)<(?:br\\s*/?|/p|/div|/li|/h[1-6])>")
private val tags=Regex("</?[A-Za-z][^<>]{0,2048}>")
private val offerPrefix=Regex("(?i)^(?:offre d['’]emploi|avis de recrutement|recrutement)\\s*[:：–-]\\s*")
private val invisible=Regex("[\\u0000-\\u0008\\u000B\\u000C\\u000E-\\u001F\\u200B\\u202A-\\u202E\\u2066-\\u2069]")
private val spaces=Regex("[\\p{Zs}\\t]+")
private val urls=Regex("(?i)^https?://\\S+$")

internal fun offerText(value:String):String {
    val plain=value.replace(nonEditorial," ").replace(breaks,"\n").replace(tags," ").replace(invisible,"")
    return plain.replace("&nbsp;"," ").replace("&#160;"," ").replace("&bull;","•").replace("&#8226;","•").replace("&#39;","’").replace("&#x27;","’").replace("&apos;","’")
        .replace("&quot;","\"").replace("&amp;","&").replace("&lt;","<").replace("&gt;",">")
        .lineSequence().map{it.replace(spaces," ").trim()}.filter{it.isNotEmpty()}.joinToString("\n")
}
private fun JSONObject.offerString(name:String)=(opt(name) as? String)?.let(::offerText).orEmpty()
private fun JSONObject.firstText(vararg names:String)=names.firstNotNullOfOrNull{key->
    offerString(key).takeIf{it.isNotBlank()}
}.orEmpty()

internal fun offerHeadline(info:JSONObject,row:JSONObject):String {
    return sequenceOf(info.offerString("displayTitle"),info.offerString("title"),row.offerString("title"))
        .map{it.lineSequence().firstOrNull().orEmpty().trimStart('•','|','–','-',' ').replace(offerPrefix,"").trim()}
        .firstOrNull{it.isNotBlank() && !urls.matches(it) && !it.startsWith("{") && !it.startsWith("[")}.orEmpty()
}

internal fun offerSource(raw:String):URI?=runCatching{
    require(raw.length<=4096)
    val uri=URI(raw.trim())
    val host=checkNotNull(uri.host).lowercase()
    require(uri.scheme.equals("https",true) && uri.rawUserInfo==null && uri.port in listOf(-1,443))
    require(host.matches(Regex("([a-z0-9-]+\\.)+[a-z]{2,63}")) && !host.endsWith(".local"))
    uri
}.getOrNull()

// Only a logo URL declared on the company record and served as a first-party image.
// No provider lookup, no inferred domains, redirects or session credentials.
private suspend fun offerLogo(raw:String)=withContext(Dispatchers.IO){
    val origin=URI(BuildConfig.JOBLY_BASE_URL)
    val uri=runCatching{origin.resolve(raw)}.getOrNull()?:return@withContext null
    if(raw.isBlank() || uri.scheme!="https" || uri.host!=origin.host || uri.port!=origin.port ||
        uri.rawUserInfo!=null || uri.rawQuery!=null || uri.rawFragment!=null ||
        !uri.rawPath.orEmpty().matches(Regex("/(?:[a-zA-Z0-9_-]+/)*[a-zA-Z0-9_-]+\\.(png|webp|jpe?g)",RegexOption.IGNORE_CASE)) ||
        uri.path.startsWith("/api/"))return@withContext null
    try{
        val c=uri.toURL().openConnection() as HttpsURLConnection
        try{
            c.instanceFollowRedirects=false
            c.connectTimeout=3000
            c.readTimeout=4000
            c.useCaches=false
            if(c.responseCode!=200 || c.contentType.orEmpty().substringBefore(";") !in setOf("image/png","image/webp","image/jpeg"))
                return@withContext null
            val bytes=ByteArray(524289)
            var used=0
            c.inputStream.use{stream->
                while(used<bytes.size){
                    val n=stream.read(bytes,used,bytes.size-used)
                    if(n<=0)break
                    used+=n
                }
            }
            if(used<=0 || used==bytes.size)return@withContext null
            val bounds=BitmapFactory.Options().apply{inJustDecodeBounds=true}
            BitmapFactory.decodeByteArray(bytes,0,used,bounds)
            if(bounds.outWidth !in 1..2048 || bounds.outHeight !in 1..2048)return@withContext null
            BitmapFactory.decodeByteArray(bytes,0,used,BitmapFactory.Options().apply{
                inSampleSize=(maxOf(bounds.outWidth,bounds.outHeight)/160).coerceAtLeast(1)
            })?.asImageBitmap()
        } finally {c.disconnect()}
    } catch(_:java.io.IOException){null}
}

private val offerOrder=listOf("description","missions","profile","education","experience","skills","qualities","benefits","application")
private val listMarker=Regex("""^(?:[•▪●◦‣]|[-–*]\s+)\s*""")
private val inlineMarker=Regex("""\s+[•▪●◦‣]\s*""")

// Only explicit headings may reclassify unstructured copy. Never guess a requirement
// from a mention in a sentence, and never turn application text into an action.
private fun sectionName(raw:String)=when(raw.trim().lowercase()){
    "à propos du poste","description du poste","description","about the role","job description","عن الوظيفة","وصف الوظيفة"->"description"
    "missions","vos missions","missions principales","responsabilités","responsibilities","duties","المهام","المسؤوليات"->"missions"
    "profil","profil recherché","votre profil","candidate profile","requirements","qualifications","الملف المطلوب","المتطلبات"->"profile"
    "formation","education","المؤهلات الدراسية"->"education"
    "expérience","experience","الخبرة"->"experience"
    "compétences","skills","المهارات"->"skills"
    "qualités","personal qualities","الصفات الشخصية"->"qualities"
    "avantages","conditions et avantages","benefits","conditions and benefits","المزايا","الشروط والمزايا"->"benefits"
    "comment postuler","candidature","how to apply","كيفية التقديم"->"application"
    else->null
}

// Some publishers collapse headings and bullet lists into a single line.
// Preserve sentence punctuation. A colon inside a URL is never a heading.
private val sectionBreak=Regex("""(?<=[.!?;؛؟…])\s+|\s+[•▪●◦‣]\s*""")
private fun headingLines(text:String):List<String>{
    if(':' !in text && '：' !in text)return listOf(text)
    val lines=mutableListOf<String>()
    var start=0
    for(boundary in sectionBreak.findAll(text)){
        val offset=boundary.range.last+1
        val prefix=text.substring(offset,minOf(offset+49,text.length))
        val split=prefix.indexOfAny(charArrayOf(':','：'))
        if(split !in 1..48 || sectionName(prefix.take(split))==null)continue
        lines.add(text.substring(start,boundary.range.first))
        start=offset
    }
    lines.add(text.substring(start))
    return lines
}

private fun JSONObject.copyLines(key:String):List<String>{
    val items=optJSONArray(key)
    val strings=if(items==null)listOfNotNull(opt(key) as? String)
        else (0 until items.length()).mapNotNull{items.opt(it) as? String}
    return strings.flatMap{offerText(it).lines()}.filter{it.isNotBlank()}
}

internal fun offerParts(info:JSONObject,title:String):Map<String,List<String>> {
    val canonical=info.optJSONObject("normalizedContent")
    val records=listOfNotNull(info.optJSONObject("detailSections"),canonical?.optJSONObject("sections"),canonical)
    val buckets=linkedMapOf<String,MutableList<String>>()
    val seen=mutableSetOf(title.trim().lowercase())
    fun add(key:String,line:String){
        for(item in line.split(inlineMarker)){
            val value=item.trim().replaceFirst(listMarker,"")
            if(value.isBlank() || (urls.matches(value) && (key=="description" || offerSource(value)==null)) || !seen.add(value.lowercase()))continue
            buckets.getOrPut(key){mutableListOf()}.add(value)
        }
    }
    fun values(key:String)=records.firstNotNullOfOrNull{record->
        record.copyLines(key).takeIf{it.isNotEmpty()}
    }.orEmpty()

    // Prefer the API section over a repeated line in the full description.
    for(key in offerOrder.drop(1)){
        val entries=if(key=="education")values(key)+values("formation") else values(key)
        for(line in entries){
            val split=line.indexOfAny(charArrayOf(':','：'))
            val value=if(split in 1..48 && sectionName(line.take(split))==key)line.drop(split+1) else line
            add(key,value)
        }
    }
    // A flattened export can repeat one entire list or the entire structured copy.
    val groups=buckets.values.filter{it.size>1}.map{it.joinToString(" ")}
    if(buckets.size>1)seen.add(buckets.values.flatten().joinToString(" ").lowercase())
    groups.forEach{seen.add(it.lowercase())}
    val body=values("description").ifEmpty{info.copyLines("description")}
    var current="description"
    for(raw in body)for(line in headingLines(raw.replaceFirst(listMarker,""))){
        val split=line.indexOfAny(charArrayOf(':','：'))
        val name=when{
            split in 1..48->sectionName(line.take(split))
            split<0 && line.length<=48 && body.size>1->sectionName(line)
            else->null
        }
        if(name==null)add(current,line) else {
            current=name
            if(split>=0)add(current,line.drop(split+1))
        }
    }
    return offerOrder.mapNotNull{key->buckets[key]?.let{key to it.toList()}}.toMap()
}

// Prefer complete sentences, otherwise wrap at whitespace. No substring truncation,
// no break inside a URL, number, grapheme or a word written right-to-left.
internal fun offerParagraphs(text:String):List<String>{
    val result=mutableListOf<String>()
    var start=0
    while(text.length-start>320){
        var space=-1
        var sentence=-1
        for(i in start+1..start+320){
            if(text[i]==' '){
                space=i
                if(text[i-1] in ".!?;؟؛")sentence=i
            }
        }
        val end=when{
            sentence>=start+90->sentence
            space>start->space
            else->text.indexOf(' ',start+320)
        }
        if(end<0)break
        result.add(text.substring(start,end))
        start=end+1
    }
    if(start<text.length)result.add(text.substring(start))
    return result
}

// The discovery column defaults to NO even if a source omits work mode.
internal fun listedMode(info:JSONObject,source:String,t:DeskLanguage):String {
    val raw=info.offerString("remoteMode")
    val proof=info.optJSONObject("normalizedContent")?.opt("remoteModeConfirmed")
    if(source!="recruiter" && (proof==false || raw.equals("NO",ignoreCase=true) && proof!=true))return ""
    return offerMode(raw,t)
}

internal fun offerMode(raw:String,t:DeskLanguage)=when(raw.trim().uppercase()){
    "NO","ONSITE","ON_SITE"->t.talentText("Sur site","On site","في مقر العمل")
    "YES","REMOTE"->t.talentText("À distance","Remote","عن بُعد")
    "PARTIAL","HYBRID"->t.talentText("Hybride","Hybrid","هجين")
    "","UNKNOWN","UNSPECIFIED","NULL"->""
    else->offerText(raw)
}

private fun offerLabel(key:String,t:DeskLanguage)=when(key){
    "description"->t.talentText("À propos du poste","About the role","عن الوظيفة")
    "missions"->t.talentText("Missions","Responsibilities","المهام")
    "profile"->t.talentText("Profil recherché","Candidate profile","الملف المطلوب")
    "education"->t.talentText("Formation","Education","المؤهلات الدراسية")
    "experience"->t.talentText("Expérience","Experience","الخبرة")
    "skills"->t.talentText("Compétences","Skills","المهارات")
    "qualities"->t.talentText("Qualités","Personal qualities","الصفات الشخصية")
    "benefits"->t.talentText("Conditions et avantages","Conditions and benefits","الشروط والمزايا")
    else->t.talentText("Comment postuler","How to apply","كيفية التقديم")
}

internal fun offerSalary(info:JSONObject,t:DeskLanguage):String{
    info.offerString("salary").takeIf{it.uppercase() !in setOf("","NULL","UNKNOWN","UNSPECIFIED","N/A","-","0")}?.let{return it}
    fun amount(key:String)=info.field(key).toBigDecimalOrNull()?.takeIf{it.signum()>0 && it.precision()<24 && it.scale() in -12..10}
    val low=amount("salaryMin")
    val high=amount("salaryMax")
    val salary=when{
        low!=null && high!=null && low<high->low.toPlainString()+" – "+high.toPlainString()
        low!=null && high!=null && low.compareTo(high)==0->low.toPlainString()
        low!=null && high==null->t.talentText("À partir de ","From ","من ")+low.toPlainString()
        high!=null && low==null->t.talentText("Jusqu’à ","Up to ","حتى ")+high.toPlainString()
        else->return ""
    }
    return (salary+" "+info.offerString("salaryCurrency")).trim()
}

// Display safeguard after server eligibility, never a new readiness decision.
// The contract allows direct email and phone as well. Neither authorises opening
// a form inferred from the listing text, the employer homepage or sourceUrl.
private val formSteps=setOf("apply","postuler","application","candidature")
private val formSegment=Regex("[a-zA-Z0-9_-]{1,160}")
private fun formPath(path:String):Boolean{
    val parts=path.removePrefix("/").removeSuffix("/").split('/')
    if(parts.size !in 2..12 || parts.any{!formSegment.matches(it)})return false
    val (a,b)=parts.takeLast(2)
    return (a.lowercase() in formSteps && b.any{it.isDigit()}) ||
        (b.lowercase() in formSteps && a.any{it.isDigit()})
}
private val formQuery=Regex("""(?i)(?:utm_(?:source|campaign|medium)|lang|locale)=[A-Za-z0-9_.-]{1,96}""")

internal fun offerExternalForm(info:JSONObject,source:String):URI?{
    if(source!="discovery" || info.opt("applicationReady")!=true || info.optBoolean("platformExpired") ||
        info.optBoolean("deadlineExpired") || info.field("offerStatus").uppercase() in setOf("EXPIRED","CLOSED"))return null
    val profile=info.optJSONObject("applicationProfile")?:return null
    if(profile.optBoolean("comingSoon") || listOf(info,profile).any{
        it.field("applicationAvailability").uppercase() !in setOf("","DIRECT")
    })return null
    val channels=listOf("channel","applicationChannel").map{profile.field(it).uppercase()}.filter{it.isNotBlank()}
    if(channels.any{it !in setOf("EXTERNAL","PLATFORM","LINK")})return null
    if(channels.isEmpty() && (listOf("applicationEmail","email","recipientEmail","applicationPhone","phone","recipientPhone","whatsappPhone","phoneNumber")
            .any{profile.field(it).isNotBlank()} || (profile.optJSONArray("phoneNumbers")?.length()?:0)>0))return null

    val fields=if(channels.isEmpty())listOf("applicationUrl","applyUrl") else listOf("applicationUrl","url","applyUrl")
    val raw=fields.map{profile.field(it)}.filter{it.isNotBlank()}.distinct().singleOrNull()?:return null
    val form=offerSource(raw)?:return null
    if(form.rawFragment!=null || !formPath(form.rawPath) ||
        form.rawQuery?.split('&')?.any{!formQuery.matches(it)}==true)return null
    val origins=listOf(info.field("sourceUrl"),profile.field("sourceUrl"),info.offerString("description").takeIf{urls.matches(it)}.orEmpty())
    for(link in origins.filter{it.isNotBlank()}){
        val original=offerSource(link)?:return null
        if(form.host.lowercase().removePrefix("www.")==original.host.lowercase().removePrefix("www.") &&
            form.path.trimEnd('/').equals(original.normalize().path.trimEnd('/'),ignoreCase=true))return null
    }
    return form
}

// Date strings are presentation only. Access is always checked by the caller's
// server clock. A harvest timestamp must never look like a publication date.
internal fun offerPublication(info:JSONObject,source:String):String {
    if(source=="recruiter")return info.firstText("publishedAt","createdAt")
    return info.offerString("sourcePublishedAt").ifBlank{
        if(info.optBoolean("publicationDateEstimated"))"" else info.offerString("publishedAt")
    }
}

internal fun offerDate(raw:String,t:DeskLanguage,withTime:Boolean):String {
    if(raw.isBlank())return ""
    return try{
        val dateOnly=raw.length==10
        val locale=java.util.Locale.forLanguageTag(if(t.arabic)"ar" else if(t.english)"en" else "fr")
        val pattern=if(withTime && !dateOnly)"d MMMM yyyy · HH:mm" else "d MMMM yyyy"
        val formatter=java.time.format.DateTimeFormatter.ofPattern(pattern,locale)
        if(dateOnly)java.time.LocalDate.parse(raw).format(formatter) else {
            val parsed=java.time.format.DateTimeFormatter.ISO_DATE_TIME.parse(raw)
            val wall=if(parsed.isSupported(java.time.temporal.ChronoField.OFFSET_SECONDS))
                java.time.OffsetDateTime.from(parsed).atZoneSameInstant(java.time.ZoneId.systemDefault()).toLocalDateTime()
                else java.time.LocalDateTime.from(parsed)
            wall.format(formatter)
        }
    }catch(_:java.time.DateTimeException){""}
}

@Composable private fun OfferFact(name:String,value:String){
    if(value.isBlank())return
    Text(buildAnnotatedString{
        withStyle(SpanStyle(fontWeight=FontWeight.SemiBold)){append(name)}
        append(" · ")
        append(value)
    },style=MaterialTheme.typography.bodyMedium)
}

private data class ReadingLine(val text:String,val bullet:Boolean)

@Composable private fun OfferSection(
    section:String,lines:List<String>,opened:Boolean,t:DeskLanguage
){
    val label=offerLabel(section,t)
    val items=remember(section,lines){
        val bullets=lines.size>1 && section!="description"
        lines.flatMap{line->offerParagraphs(line).mapIndexed{index,text->ReadingLine(text,bullets && index==0)}}
    }
    val preview=remember(items){
        var chars=0
        items.take(3).takeWhile{item->
            chars+=item.text.length
            chars<=440
        }.size.coerceAtLeast(1)
    }
    var expanded by rememberSaveable{mutableStateOf(opened)}
    var more by rememberSaveable{mutableStateOf(false)}
    val motion=LocalAlphaMotion.current
    val disclosure=if(expanded)t.talentText("Réduire","Collapse","طيّ") else t.talentText("Développer","Expand","توسيع")
    Column(Modifier.fillMaxWidth().then(if(motion)Modifier.animateContentSize(tween(175)) else Modifier)){
        HorizontalDivider(color=MaterialTheme.colorScheme.onSurface.copy(alpha=.14f))
        Row(Modifier.fillMaxWidth().heightIn(min=56.dp).testTag("offer-section-"+section)
            .clickable(role=Role.Button,onClickLabel=disclosure){expanded=!expanded}
            .semantics{
                heading()
                stateDescription=if(expanded)t.talentText("Développé","Expanded","مفتوح") else t.talentText("Réduit","Collapsed","مغلق")
            }.padding(vertical=8.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)){
            Text(label,style=MaterialTheme.typography.titleMedium,modifier=Modifier.weight(1f))
            Text(if(expanded)"−" else "+",style=MaterialTheme.typography.titleLarge,
                color=MaterialTheme.colorScheme.primary,modifier=Modifier.clearAndSetSemantics{})
        }
        if(expanded){
            SelectionContainer{
                Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(10.dp)){
                    val visible=if(more)items else items.take(preview)
                    visible.forEach{item->
                        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(10.dp)){
                            if(lines.size>1 && section!="description"){
                                if(item.bullet)Text("•",style=MaterialTheme.typography.bodyLarge,
                                    color=MaterialTheme.colorScheme.primary,modifier=Modifier.width(10.dp).clearAndSetSemantics{})
                                else Spacer(Modifier.width(10.dp))
                            }
                            Text(item.text,style=MaterialTheme.typography.bodyLarge,modifier=Modifier.weight(1f))
                        }
                    }
                }
            }
            if(items.size>preview){
                val action=if(more)t.talentText("Voir moins","Show less","عرض أقل")
                    else t.talentText("Lire la suite","Read more","قراءة المزيد")
                TextButton(onClick={more=!more},modifier=Modifier.heightIn(min=48.dp).testTag("offer-more-"+section)
                    .semantics{contentDescription=action+" · "+label}){
                    Text(action)
                }
            }
        }
    }
}

@Composable internal fun TalentOfferContent(info:JSONObject,row:JSONObject,t:DeskLanguage,source:String,expired:Boolean,blocked:Boolean=expired,canVisit:()->Boolean){
    val title=remember(info,row){offerHeadline(info,row)}
    val org=info.optJSONObject("company")
    val company=info.firstText("displayCompanyName","companyName").ifBlank{org?.offerString("name").orEmpty()}
    val logo=org?.field("logoUrl").orEmpty()
    val bitmap by key(logo){produceState<androidx.compose.ui.graphics.ImageBitmap?>(null){
        value=if(logo.isBlank())null else offerLogo(logo)
    }}
    val target=remember(info){offerSource(info.field("sourceUrl"))?:offerSource(info.offerString("description"))}
    val form=remember(info,source){offerExternalForm(info,source)}
    val origin=info.firstText("sourcePlatform","source").takeUnless{it.lowercase() in setOf("recruiter","discovery") || urls.matches(it)}
        .orEmpty().ifBlank{target?.host?:if(source=="recruiter")"Jobly" else ""}
    val sections=remember(info,title){offerParts(info,title)}
    val label=title.ifBlank{t.talentText("Offre d’emploi","Job opening","فرصة عمل")}
    val summary=listOf(info.offerString("location"),listedMode(info,source,t))
        .filter{it.isNotBlank()}.distinct().joinToString(" · ")
    val contract=info.firstText("contractType","contract").takeUnless{
        it.uppercase() in setOf("UNKNOWN","UNSPECIFIED","NULL")
    }.orEmpty()
    val salary=remember(info,t){offerSalary(info,t)}
    val published=remember(info,source,t){offerDate(offerPublication(info,source),t,false)}
    val deadline=remember(info,row,t){offerDate(info.field("deadline").ifBlank{row.field("deadline")},t,true)}
    val checked=remember(info,t){offerDate(info.field("sourceOpenVerifiedAt"),t,true)}
    val visibility=remember(info,t){offerDate(info.field("expirationAt"),t,true)}
    val identity=info.firstText("id","sourceKey","sourceUrl").ifBlank{title}
    Column(Modifier.fillMaxWidth().testTag("talent-offer-content"),verticalArrangement=Arrangement.spacedBy(12.dp)){
        Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(9.dp)){
            if(contract.isNotBlank())Text(contract,
                modifier=Modifier.background(AlphaDesign.Canary,MaterialTheme.shapes.small).padding(horizontal=12.dp,vertical=6.dp),
                style=MaterialTheme.typography.labelLarge,color=AlphaDesign.Ink)
            else Spacer(Modifier.width(48.dp).height(5.dp).background(AlphaDesign.Canary,MaterialTheme.shapes.small))
            Text(label,style=MaterialTheme.typography.headlineMedium,
                modifier=Modifier.testTag("offer-headline").semantics{heading()})
            if(company.isNotBlank() || bitmap!=null)Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)){
                bitmap?.let{Image(it,null,Modifier.size(44.dp),contentScale=ContentScale.Fit)}
                if(company.isNotBlank())Text(company,style=MaterialTheme.typography.titleMedium,modifier=Modifier.weight(1f))
            }
            if(summary.isNotBlank())Text(summary,style=MaterialTheme.typography.bodyLarge,
                color=MaterialTheme.colorScheme.onSurfaceVariant,modifier=Modifier.testTag("offer-summary"))
            if(expired)Text(t.talentText("Offre expirée","Expired job","انتهت صلاحية العرض"),
                color=MaterialTheme.colorScheme.error,style=MaterialTheme.typography.titleMedium,modifier=Modifier.semantics{liveRegion=LiveRegionMode.Polite})
            OfferFact(t.talentText("Rémunération","Salary","الراتب"),salary)
            if(published.isEmpty() && (info.optBoolean("publicationDateEstimated") ||
                info.field("publicationDateStatus")=="NOT_PROVIDED"))
                Text(t.talentText("Date de publication non communiquée","Publication date not provided","تاريخ النشر غير محدد"),
                    style=MaterialTheme.typography.bodyMedium)
            else OfferFact(t.talentText("Publication","Published","تاريخ النشر"),published)
            if(info.field("deadline").isBlank() && row.field("deadline").isBlank())
                Text(t.talentText("Date limite non communiquée","Deadline not provided","الموعد النهائي غير محدد"),
                    style=MaterialTheme.typography.bodyMedium)
            else OfferFact(t.talentText("Date limite de candidature","Application deadline","آخر موعد للتقديم"),deadline)
            OfferFact(t.talentText("Dernière vérification","Last checked","آخر تحقق"),checked)
            info.field("minExperienceYears").toIntOrNull()?.takeIf{it>=0}?.let{
                OfferFact(t.talentText("Expérience minimale (années)","Minimum experience (years)","الحد الأدنى للخبرة (سنوات)"),it.toString())
            }
        }
        if(sections.isEmpty())Text(t.talentText("Le descriptif du poste n’est pas disponible sur Jobly.","No description is available on Jobly.","وصف الوظيفة غير متاح على Jobly."))
        sections.entries.forEachIndexed{index,(section,lines)->
            key(source,identity,section){
                OfferSection(section,lines,index==0 || section=="missions" || section=="profile",t)
            }
        }
        if(form!=null)ExternalVisit(form,t,blocked || expired,{
            canVisit() && offerExternalForm(info,source)==form
        },application=true)
        if(origin.isNotBlank() || target!=null || (visibility.isNotBlank() && visibility!=deadline)){
            HorizontalDivider(color=MaterialTheme.colorScheme.onSurface.copy(alpha=.14f))
            OfferFact(t.talentText("Source","Source","المصدر"),origin)
            if(visibility!=deadline)OfferFact(t.talentText("Fin de visibilité sur Jobly","Listed on Jobly until","نهاية العرض على Jobly"),visibility)
            if(target!=null)SourceVisit(target,t,blocked || expired,canVisit)
        }
    }
}

@Composable internal fun SourceVisit(target:URI,t:DeskLanguage,blocked:Boolean,canVisit:()->Boolean){
    ExternalVisit(target,t,blocked,canVisit,application=false)
}

@Composable private fun ExternalVisit(target:URI,t:DeskLanguage,blocked:Boolean,canVisit:()->Boolean,application:Boolean){
    if(offerSource(target.toASCIIString())==null)return
    val handler=LocalUriHandler.current
    var failed by remember(target){mutableStateOf(false)}
    var consent by remember(target){mutableStateOf(false)}
    OutlinedButton(enabled=!blocked,onClick={failed=false;consent=true},modifier=Modifier.testTag(if(application)"offer-external-apply" else "offer-source")){
        Text(if(application)t.talentText("Finaliser chez le partenaire","Complete on partner site","إتمام الطلب لدى الشريك")
            else t.talentText("Voir l’annonce d’origine","View original listing","عرض الإعلان الأصلي"))
    }
    if(consent)AlertDialog(
        onDismissRequest={consent=false},
        title={Text(t.talentText("Ouvrir le site externe ?","Open external site?","فتح الموقع الخارجي؟"))},
        text={Text(target.host+"\n"+(if(application)t.talentText(
            "Vous devez remplir et envoyer votre candidature chez le partenaire. Jobly n’envoie ni CV ni candidature.",
            "Complete and submit your application on the partner site. Jobly sends neither your CV nor an application.",
            "أكمل طلبك وأرسله على موقع الشريك. لن يرسل Jobly سيرتك الذاتية أو أي طلب."
        ) else t.talentText(
            "Ce lien ouvre l’annonce. Si le site accepte les candidatures, finalisez la vôtre sur place. Jobly n’envoie aucun dossier par ce lien.",
            "This opens the listing. If the site accepts applications, finish yours there. Jobly sends no application through this link.",
            "يفتح الرابط الإعلان فقط. إذا كان الموقع يقبل الطلبات، فأكمل طلبك هناك. لن يرسل Jobly أي طلب عبر هذا الرابط."
        )))},
        confirmButton={TextButton(enabled=!blocked,onClick={
            consent=false
            failed=runCatching{check(canVisit());handler.openUri(target.toASCIIString())}.isFailure
        }){Text(t.talentText("Ouvrir","Open","فتح"))}},
        dismissButton={TextButton(onClick={consent=false}){Text(t.talentText("Annuler","Cancel","إلغاء"))}}
    )
    if(failed)Text(t.talentText("Lien indisponible.","Link unavailable.","الرابط غير متاح."),color=MaterialTheme.colorScheme.error)
}

private val remoteMarkets="AO BF BI BJ BW CD CF CG CI CM CV DJ DZ EG ER ET GA GH GM GN GQ GW KE KM LR LS LY MA MG ML MR MU MW MZ NA NE NG RW SC SD SL SN SO SS ST SZ TD TG TN TZ UG ZA ZM ZW".split(" ").toSet()
internal fun remoteMarketMatches(local:String,job:JSONObject)=local in remoteMarkets && local==job.field("countryCode")
@Composable internal fun RemoteOfferCard(session:JoblySession,t:DeskLanguage,job:JSONObject){
    if(session.role!="talent" || session.institutionOnly || job.field("countryCode") !in remoteMarkets ||
        job.field("sourcePlatform")!="Himalayas" || job.optBoolean("applicationReady",true))return
    val language=if(t.arabic)"ar" else if(t.english)"en" else "fr"
    val country=java.util.Locale("",job.field("countryCode")).getDisplayCountry(java.util.Locale(language))
    val href=job.field("sourceUrl")
    if(!Regex("""https://himalayas\.app/companies/[\w-]+/jobs/[\w-]+(?:\?utm_source=api)?""").matches(href))return
    val link=offerSource(href)?:return
    val end=minOf(joblyDeadline(job.field("validUntil"))?:return,joblyDeadline(job.field("deadline"))?:return)
    if(session.deadlineClosed(end,t))return
    var show by remember(job,session.owner){mutableStateOf(false)}
    androidx.activity.compose.BackHandler(enabled=show){show=false}
    OutlinedCard(Modifier.fillMaxWidth().testTag("cm-remote")){
        Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
            Text(t.talentText("Télétravail","Remote work","عمل عن بُعد")+" · "+country,
                style=MaterialTheme.typography.labelLarge,modifier=Modifier.semantics{heading()})
            if(!show){
                Text(offerHeadline(job,job),style=MaterialTheme.typography.titleLarge)
                Text(job.field("companyName"),style=MaterialTheme.typography.bodyLarge)
                SourceVisit(link,t,false){session.serverTime.before(end)}
            }
            TextButton(onClick={show=!show},modifier=Modifier.testTag("cm-detail").semantics{
                stateDescription=if(show)t.talentText("Développé","Expanded","مفتوح") else t.talentText("Réduit","Collapsed","مغلق")
            }){
                Text(if(show)t.talentText("Réduire la fiche","Collapse details","طي التفاصيل")
                    else t.talentText("Voir le poste","View role","عرض الوظيفة"))
            }
            if(show)TalentOfferContent(job,job,t,"discovery",false){session.serverTime.before(end)}
        }
    }
}


/** Feed excerpts are separate from local vacancies, scores and applications. */
internal fun partnerLink(local:String,x:JSONObject):URI? {
    if(!remoteMarketMatches(local,x) || x.field("sourcePlatform")!="RemoWork" ||
        x.field("remoteMode")!="REMOTE" || x.optBoolean("applicationReady",true) ||
        !x.field("sourceKey").matches(Regex("[0-9a-f]{64}")) ||
        x.field("title").isBlank() || x.field("description").isBlank())return null
    val href=x.field("sourceUrl")
    if(!Regex("""https://remowork\.life/jobs/[A-Za-z0-9_-]{1,128}(?:/[A-Za-z0-9_%-]{1,360})?/?(?:\?[A-Za-z0-9_=&%-]{1,200})?""").matches(href) ||
        Regex("""(?i)%(?![0-9a-f]{2})|%(?:2f|5c|0d|0a|2e|00|25)""").containsMatchIn(href))return null
    return offerSource(href)
}
internal fun attributedExcerpt(raw:String):String{
    val cleaned=offerText(raw)
    val end=cleaned.offsetByCodePoints(0,minOf(300,cleaned.codePointCount(0,cleaned.length)))
    return cleaned.substring(0,end).trimEnd()
}

internal fun visiblePartners(rows:org.json.JSONArray,local:String,clock:JoblyServerTime):List<Triple<JSONObject,URI,Long>>{
    val latest=clock.bounds()?.latest?:return emptyList()
    return (0 until minOf(rows.length(),100)).mapNotNull{i->
        val record=rows.optJSONObject(i)?:return@mapNotNull null
        val uri=partnerLink(local,record)?:return@mapNotNull null
        val end=joblyDeadline(record.field("validUntil"))?:return@mapNotNull null
        if(end<=latest || end-latest>86_400_000L)return@mapNotNull null
        Triple(record,uri,end)
    }.distinctBy{it.first.field("sourceKey")}
}

@Composable internal fun PartnerFeed(session:JoblySession,t:DeskLanguage,local:String,rows:org.json.JSONArray){
    if(session.role!="talent" || session.institutionOnly || local !in remoteMarkets)return
    var refresh by remember(rows,local,session.owner){mutableIntStateOf(0)}
    val offers=remember(rows,local,session.owner,refresh){
        visiblePartners(rows,local,session.serverTime)
    }
    if(offers.isEmpty())return
    // Independent sources expire at different times. Never hide all valid
    // opportunities because the current one expired. Never transfer consent.
    val firstExpiry=offers.minOf{it.third}
    val expired=session.deadlineClosed(firstExpiry,t)
    LaunchedEffect(expired,firstExpiry){if(expired)refresh++}
    if(expired)return
    var open by remember(rows,local,session.owner){mutableStateOf(false)}
    var selectedKey by remember(rows,local,session.owner){mutableStateOf("")}
    val pos=offers.indexOfFirst{it.first.field("sourceKey")==selectedKey}.coerceAtLeast(0)
    val (record,link,end)=offers[pos]
    var detail by remember(rows,local,session.owner,link){mutableStateOf(false)}
    androidx.activity.compose.BackHandler(enabled=open){if(detail)detail=false else open=false}
    val country=java.util.Locale("",local).getDisplayCountry(java.util.Locale(if(t.arabic)"ar" else if(t.english)"en" else "fr"))
    OutlinedCard(Modifier.fillMaxWidth().testTag("partner-feed")){
        Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
            Text("RemoWork · "+country,style=MaterialTheme.typography.labelLarge,modifier=Modifier.semantics{heading()})
            TextButton(onClick={open=!open;detail=false},modifier=Modifier.testTag("partner-open").semantics{
                stateDescription=if(open)t.talentText("Développé","Expanded","مفتوح") else t.talentText("Réduit","Collapsed","مغلق")
            }){
                Text(if(open)t.talentText("Masquer les offres à distance","Hide remote listings","إخفاء الوظائف عن بُعد")
                     else t.talentText("Explorer le télétravail","Explore remote work","استكشاف العمل عن بُعد")+" · "+offers.size)
            }
            if(open){
                Text(offerText(record.field("title")),style=MaterialTheme.typography.titleLarge,
                    modifier=Modifier.testTag("partner-title").semantics{liveRegion=LiveRegionMode.Polite})
                if(detail){
                    Text(attributedExcerpt(record.field("description")),modifier=Modifier.testTag("partner-description"))
                    OfferFact(t.talentText("Disponible sur Jobly jusqu’au","Listed on Jobly until","متاح على جوبيلي حتى"),
                        offerDate(record.field("validUntil"),t,true))
                    Text(t.applyLabel("EXTERNAL"),style=MaterialTheme.typography.bodyMedium)
                    SourceVisit(link,t,false){session.role=="talent" && !session.institutionOnly && session.serverTime.before(end)}
                }
                TextButton(onClick={detail=!detail},modifier=Modifier.testTag("partner-detail")){
                    Text(if(detail)t.talentText("Réduire la fiche","Collapse details","طي التفاصيل")
                        else t.talentText("Voir le poste","View role","عرض الوظيفة"))
                }
                if(offers.size>1){
                    Text((pos+1).toString()+" / "+offers.size)
                    Row(Modifier.fillMaxWidth()){
                        TextButton(enabled=pos>0,onClick={detail=false;selectedKey=offers[pos-1].first.field("sourceKey")},modifier=Modifier.weight(1f).testTag("partner-prev")){
                            Text(t.talentText("Précédent","Previous","السابق"))}
                        TextButton(enabled=pos<offers.lastIndex,onClick={detail=false;selectedKey=offers[pos+1].first.field("sourceKey")},modifier=Modifier.weight(1f).testTag("partner-next")){
                            Text(t.talentText("Suivant","Next","التالي"))}
                    }
                }
            }
        }
    }
}
