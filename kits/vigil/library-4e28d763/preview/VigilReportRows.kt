package cm.naxa.naxasecurity

import androidx.compose.foundation.layout.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject

internal data class VigilMetric(val group: String, val label: String, val value: String)

internal fun vigilMetrics(data: JSONObject, sites: List<SecurityNativeSite>, words: VigilLocale = VigilLocale.FR): List<VigilMetric> {
    val result = mutableListOf<VigilMetric>()
    val names = mapOf(
        "incidents" to words.choose("Incidents", "Incidents", "Caɗeele", "الحوادث"),
        "alerts" to words.choose("Alertes", "Alerts", "Jeertine", "التنبيهات"),
        "patrols" to words.choose("Rondes", "Patrols", "Dille", "الدوريات"),
        "attendance" to words.choose("Présence", "Attendance", "Woodugol", "الحضور"),
        "devices" to words.choose("Équipements", "Equipment", "Kaɓirɗi", "المعدات"),
        "visitors" to words.choose("Visiteurs", "Visitors", "Hoɗɓe", "الزوار"),
        "maintenance" to words.choose("Maintenance", "Maintenance", "Ñawndugol", "الصيانة"),
        "open" to words.choose("En cours", "Open", "Uddaama", "مفتوح"),
        "closed" to words.choose("Clôturés", "Closed", "Udduɗaama", "مغلق"),
        "total" to words.choose("Total", "Total", "Fof", "الإجمالي"),
        "pending" to words.choose("En attente", "Pending", "E sabbagol", "قيد الانتظار"),
        "days" to words.choose("Jours", "Days", "Balɗe", "الأيام"),
        "sites" to words.choose("Sites", "Sites", "Nokkuuji", "المواقع"),
        "events" to words.choose("Événements", "Events", "Kabaaruuji", "الأحداث"),
        "submitted" to words.choose("Soumis", "Submitted", "Nelaama", "مُرسل"),
        "reviewed" to words.choose("Examinés", "Reviewed", "Ƴeewtaama", "تمت المراجعة"),
        "work" to words.choose("Interventions", "Work orders", "Golleeji", "التدخلات"),
        "completed" to words.choose("Terminées", "Completed", "Gasɗi", "مكتملة")
    )
    fun visit(value: Any?, group: String, label: String) {
        when(value) {
            is JSONObject -> {
                val siteId = value.optString("site_id")
                val section = if (siteId.isBlank()) listOf(group,label).filter { it.isNotBlank() }.joinToString(" · ")
                    else sites.firstOrNull { it.id == siteId && it.organization == value.optString("organization_id") }?.name ?: return
                for (key in value.keys().asSequence().sorted()) {
                    if (key in setOf("site_id","organization_id","generated_at")) continue
                    visit(value.opt(key),section,names[key] ?: key.replace('_',' ').replaceFirstChar { it.uppercase() })
                }
            }
            is JSONArray -> for (i in 0 until value.length()) visit(value.opt(i),group,label+" "+(i+1))
            else -> result.add(VigilMetric(group,label,when(value) {
                null, JSONObject.NULL -> words.choose("Non renseigné", "Not provided", "Humpitaaka", "غير محدد")
                true -> words.choose("Oui", "Yes", "Eey", "نعم")
                false -> words.choose("Non", "No", "Alaa", "لا")
                else -> value.toString()
            }))
        }
    }
    visit(data,"","")
    return result
}

internal data class VigilShare(val name: String, val count: Long, val total: Long)

internal fun verifiedShare(name: String, count: Any?, total: Any?): VigilShare? {
    fun whole(n: Any?): Long? = when(n) {
        is Int -> n.toLong()
        is Long -> n
        else -> null
    }
    val n = whole(count) ?: return null
    val max = whole(total) ?: return null
    if (n < 0L || n > max) return null
    return VigilShare(name, n, max)
}

@Composable
private fun SiteActivity(report: JSONObject) {
    val words = LocalVigilWords.current
    val locale = java.util.Locale.forLanguageTag(words.tag)
    fun label(fr: String, en: String, ff: String) = words.choose(fr,en,ff)
    fun measure(group: String, value: String, title: String): VigilShare? {
        val row = report.optJSONObject(group) ?: return null
        return verifiedShare(title, row.opt(value), row.opt("total"))
    }
    val series = listOfNotNull(
        measure("incidents","closed",label("Incidents clôturés","Closed incidents","Caɗeele uddaaɗe")),
        measure("patrols","reviewed",label("Rondes vérifiées","Reviewed patrols","Dille ƴeewtaaɗe")),
        measure("work","completed",label("Interventions terminées","Completed work","Golleeji gasɗi")),
        measure("attendance","reviewed",label("Pointages vérifiés","Reviewed check-ins","Naatgol ƴeewtaangol"))
    )
    val fmt = remember(locale) { java.text.NumberFormat.getIntegerInstance(locale) }
    val colors = listOf(MaterialTheme.colorScheme.primary, Color(0xFF168A81),
        Color(0xFFAC7813), Color(0xFF8864CA))
    series.forEachIndexed { i, row ->
        val value = if (row.total == 0L) label("Aucune activité","No activity","Alaa golle")
            else fmt.format(row.count) + " / " + fmt.format(row.total)
        Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)
            .semantics(mergeDescendants = true) {}) {
            Text(row.name, style = MaterialTheme.typography.titleSmall)
            Text(value, style = MaterialTheme.typography.bodyLarge)
            if (row.total > 0L) {
                var ready by remember(report,row) { mutableStateOf(false) }
                LaunchedEffect(report,row) { ready = true }
                val target = if (ready) (row.count.toDouble() / row.total).toFloat() else 0f
                val fraction by animateFloatAsState(target, tween(310), label = "report-ratio")
                Box(Modifier.fillMaxWidth().height(7.dp).background(MaterialTheme.colorScheme.surfaceVariant)
                    .clearAndSetSemantics {}) {
                    Canvas(Modifier.fillMaxSize()) {
                        val width = size.width * fraction.coerceIn(0f, 1f)
                        val start = if (layoutDirection == androidx.compose.ui.unit.LayoutDirection.Rtl) size.width - width else 0f
                        drawRect(colors[i], topLeft=androidx.compose.ui.geometry.Offset(start,0f), size=size.copy(width=width))
                    }
                }
            }
        }
    }
}

@Composable internal fun VigilReportRows(data: JSONObject) {
    val sites = LocalSecurityNative.current.session?.sites.orEmpty()
    val words = LocalVigilWords.current
    val rows = remember(data,sites,words) { vigilMetrics(data,sites,words) }
    if (rows.isNotEmpty() && data.has("site_id")) SiteActivity(data)
    if (rows.isEmpty()) Text(words.choose("Aucun indicateur disponible pour cette période.", "No metrics available for this period.", "Alaa limoore e oo sahaa."))
    var count by remember(data) { mutableIntStateOf(20) }
    rows.take(count).forEachIndexed { i,metric ->
        if(metric.group.isNotBlank() && rows.getOrNull(i-1)?.group != metric.group) {
            Text(metric.group, Modifier.semantics { heading() }, style=MaterialTheme.typography.titleMedium)
        }
        Column(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}) {
            Text(metric.label, style=MaterialTheme.typography.bodyMedium, color=MaterialTheme.colorScheme.onSurfaceVariant)
            Text(metric.value, style=MaterialTheme.typography.titleLarge)
        }
        HorizontalDivider()
    }
    if(count < rows.size) TextButton(onClick={ count+=20 }) { Text(words.choose("Voir plus d’indicateurs","Show more metrics","Hollu limooje goɗɗe")) }
}
