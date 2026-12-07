package fr.antoinehory.divination.ui.common.charts

import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.domain.stats.HistogramBin
import fr.antoinehory.divination.domain.stats.HistogramData
import fr.antoinehory.divination.domain.stats.RadarAxisValue
import fr.antoinehory.divination.domain.stats.RadarChartData
import fr.antoinehory.divination.domain.stats.StackedBarData
import fr.antoinehory.divination.domain.stats.StackedBarSegment
import fr.antoinehory.divination.domain.stats.TrendPoint
import fr.antoinehory.divination.domain.stats.TrendSeriesData
import fr.antoinehory.divination.viewmodels.GameGlobalShareEntry
import fr.antoinehory.divination.viewmodels.StatItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class ChartAccessibilityFormatterTest {

    @Test
    fun `formatPieChartDescription orders items by percentage descending and handles empty`() {
        assertEquals(
            "Empty",
            ChartAccessibilityFormatter.formatPieChartDescription("Pie: ", "Empty", emptyList())
        )

        val items = listOf(
            StatItem(GameType.COIN_FLIP, "TAILS", "Tails", 3, 30f),
            StatItem(GameType.COIN_FLIP, "HEADS", "Heads", 7, 70f)
        )
        val formatted = ChartAccessibilityFormatter.formatPieChartDescription("Pie: ", "Empty", items, Locale.US)
        assertEquals("Pie: Heads 7 (70%), Tails 3 (30%)", formatted)
    }

    @Test
    fun `formatGlobalDistributionDescription formats top entries`() {
        val entries = listOf(
            GameGlobalShareEntry(GameType.RUNES, "Runes", 12, 60f),
            GameGlobalShareEntry(GameType.TAROT, "Tarot", 8, 40f)
        )
        val formatted = ChartAccessibilityFormatter.formatGlobalDistributionDescription(
            "Sessions: ",
            "Empty",
            entries,
            Locale.US
        )
        assertEquals("Sessions: Runes 12 (60%), Tarot 8 (40%)", formatted)
    }

    @Test
    fun `formatRadarChartDescription supports secondary values`() {
        val radar = RadarChartData(
            axes = listOf(
                RadarAxisValue("fire", "Fire", 4f),
                RadarAxisValue("water", "Water", 2.5f, secondaryValue = 1.5f),
                RadarAxisValue("air", "Air", 3f)
            ),
            maxValue = 5f
        )
        val formatted = ChartAccessibilityFormatter.formatRadarChartDescription("Radar: ", "Empty", radar, Locale.US)
        assertEquals("Radar: Fire 4, Water 2.5 / 1.5, Air 3", formatted)
    }

    @Test
    fun `formatTrendChartDescription summarizes range from first to last`() {
        val trend = TrendSeriesData(
            points = listOf(
                TrendPoint("d1", "Mon", 2f),
                TrendPoint("d2", "Tue", 5f),
                TrendPoint("d3", "Wed", 3f)
            ),
            minValue = 0f,
            maxValue = 5f
        )
        val formatted = ChartAccessibilityFormatter.formatTrendChartDescription("Trend: ", "Empty", trend, Locale.US)
        assertTrue(formatted.startsWith("Trend: Mon (2) -> Wed (3)"))
        assertTrue(formatted.contains("min 2"))
        assertTrue(formatted.contains("max 5"))
    }

    @Test
    fun `formatHistogramAndStackedBarDescriptions format non empty payloads`() {
        val hist = HistogramData(
            bins = listOf(
                HistogramBin("1", "D1", 0),
                HistogramBin("2", "D2", 4),
                HistogramBin("3", "D3", 2)
            )
        )
        assertEquals(
            "Hist: D2: 4, D3: 2",
            ChartAccessibilityFormatter.formatHistogramDescription("Hist: ", "Empty", hist)
        )

        val bar = StackedBarData(
            segments = listOf(
                StackedBarSegment("up", "Upright", 8, 80f),
                StackedBarSegment("rev", "Reversed", 2, 20f)
            )
        )
        assertEquals(
            "Bar: Upright 8 (80%), Reversed 2 (20%)",
            ChartAccessibilityFormatter.formatStackedBarDescription("Bar: ", "Empty", bar, Locale.US)
        )
    }
}
