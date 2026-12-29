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

internal data class LegacyMetric(val group: String, val label: String, val value: String)

internal fun legacyMetrics(data: JSONObject, sites: List<SecurityNativeSite>): List<LegacyMetric> {
    val result = mutableListOf<LegacyMetric>()
    val names = mapOf("incidents" to "Incidents", "alerts" to "Alertes", "patrols" to "Rondes",
        "attendance" to "Présence", "devices" to "Équipements", "visitors" to "Visiteurs",
        "maintenance" to "Maintenance", "open" to "En cours", "closed" to "Clôturés",
        "total" to "Total", "pending" to "En attente", "days" to "Jours", "sites" to "Sites",
        "events" to "Événements", "submitted" to "Soumis", "reviewed" to "Examinés")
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
            else -> result.add(LegacyMetric(group,label,when(value) {
                null, JSONObject.NULL -> "Non renseigné"
                true -> "Oui"
                false -> "Non"
                else -> value.toString()
            }))
        }
    }
    visit(data,"","")
    return result
}

internal data class LegacyShare(val name: String, val count: Long, val total: Long)

internal fun legacyShare(name: String, count: Any?, total: Any?): LegacyShare? {
    fun whole(n: Any?): Long? = when(n) {
        is Int -> n.toLong()
        is Long -> n
        else -> null
    }
    val n = whole(count) ?: return null
    val max = whole(total) ?: return null
    if (n < 0L || n > max) return null
    return LegacyShare(name, n, max)
}

@Composable
private fun LegacySiteActivity(report: JSONObject) {
    val locale = java.util.Locale.forLanguageTag(LocalVigilWords.current.tag)
    fun label(fr: String, en: String, ff: String) = when(locale.language) {
        "en" -> en
        "ff" -> ff
        else -> fr
    }
    fun measure(group: String, value: String, title: String): LegacyShare? {
        val row = report.optJSONObject(group) ?: return null
        return legacyShare(title, row.opt(value), row.opt("total"))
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
                        drawRect(colors[i], size = size.copy(width = size.width * fraction.coerceIn(0f, 1f)))
                    }
                }
            }
        }
    }
}

@Composable internal fun LegacyReportRows(data: JSONObject) {
    val sites = LocalSecurityNative.current.session?.sites.orEmpty()
    val rows = remember(data,sites) { legacyMetrics(data,sites) }
    if (rows.isNotEmpty() && data.has("site_id")) LegacySiteActivity(data)
    val words = LocalVigilWords.current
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
