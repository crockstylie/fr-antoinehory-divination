package fr.antoinehory.divination.ui.common.charts

import fr.antoinehory.divination.domain.stats.HistogramData
import fr.antoinehory.divination.domain.stats.RadarChartData
import fr.antoinehory.divination.domain.stats.StackedBarData
import fr.antoinehory.divination.domain.stats.TrendSeriesData
import fr.antoinehory.divination.viewmodels.GameGlobalShareEntry
import fr.antoinehory.divination.viewmodels.StatItem
import java.util.Locale

/**
 * Pure Kotlin accessibility description formatters for charts and data visualizations.
 * Ensures TalkBack announces concise, structured summaries for Canvas-based charts.
 */
object ChartAccessibilityFormatter {

    fun formatPieChartDescription(
        prefix: String,
        emptyLabel: String,
        statItems: List<StatItem>,
        locale: Locale = Locale.US,
        maxItems: Int = 5
    ): String {
        if (statItems.isEmpty()) return emptyLabel
        val summary = statItems
            .sortedByDescending { it.percentage }
            .take(maxItems)
            .joinToString(", ") { item ->
                String.format(locale, "%s %d (%.0f%%)", item.displayResult, item.count, item.percentage)
            }
        return prefix + summary
    }

    fun formatGlobalDistributionDescription(
        prefix: String,
        emptyLabel: String,
        entries: List<GameGlobalShareEntry>,
        locale: Locale = Locale.US,
        maxItems: Int = 6
    ): String {
        if (entries.isEmpty()) return emptyLabel
        val summary = entries
            .sortedByDescending { it.totalPlaysForGame }
            .take(maxItems)
            .joinToString(", ") { entry ->
                String.format(
                    locale,
                    "%s %d (%.0f%%)",
                    entry.gameDisplayName,
                    entry.totalPlaysForGame,
                    entry.sharePercentage
                )
            }
        return prefix + summary
    }

    fun formatRadarChartDescription(
        prefix: String,
        emptyLabel: String,
        data: RadarChartData,
        locale: Locale = Locale.US
    ): String {
        if (data.axes.isEmpty()) return emptyLabel
        val summary = data.axes.joinToString(", ") { axis ->
            val primary = formatCompactFloat(axis.value, locale)
            val secondary = axis.secondaryValue?.let { " / ${formatCompactFloat(it, locale)}" }.orEmpty()
            "${axis.label} $primary$secondary"
        }
        return prefix + summary
    }

    fun formatTrendChartDescription(
        prefix: String,
        emptyLabel: String,
        data: TrendSeriesData,
        locale: Locale = Locale.US,
        valueFormatter: (Float) -> String = { formatCompactFloat(it, locale) }
    ): String {
        if (data.points.isEmpty()) return emptyLabel
        if (data.points.size == 1) {
            val pt = data.points.first()
            return "$prefix${pt.label}: ${valueFormatter(pt.value)}"
        }
        val first = data.points.first()
        val last = data.points.last()
        val minPt = data.points.minBy { it.value }
        val maxPt = data.points.maxBy { it.value }
        return "$prefix${first.label} (${valueFormatter(first.value)}) -> ${last.label} (${valueFormatter(last.value)}), " +
            "min ${valueFormatter(minPt.value)}, max ${valueFormatter(maxPt.value)}"
    }

    fun formatHistogramDescription(
        prefix: String,
        emptyLabel: String,
        data: HistogramData
    ): String {
        if (data.bins.isEmpty()) return emptyLabel
        val nonZeroOrAll = data.bins.filter { it.count > 0 }.ifEmpty { data.bins }.take(6)
        val summary = nonZeroOrAll.joinToString(", ") { "${it.label}: ${it.count}" }
        return prefix + summary
    }

    fun formatStackedBarDescription(
        prefix: String,
        emptyLabel: String,
        data: StackedBarData,
        locale: Locale = Locale.US
    ): String {
        if (data.segments.isEmpty()) return emptyLabel
        val summary = data.segments.joinToString(", ") { segment ->
            String.format(locale, "%s %d (%.0f%%)", segment.label, segment.count, segment.percentage)
        }
        return prefix + summary
    }

    internal fun formatCompactFloat(value: Float, locale: Locale = Locale.US): String {
        val intVal = value.toInt()
        return if (value == intVal.toFloat()) {
            intVal.toString()
        } else {
            String.format(locale, "%.1f", value)
        }
    }
}
