package fr.antoinehory.divination.domain.stats

import fr.antoinehory.divination.data.model.GameType

/**
 * Temporal filter applied to analytics computations.
 */
enum class StatsTimeFilter(val daysWindow: Long?) {
    SEVEN_DAYS(7L),
    THIRTY_DAYS(30L),
    ALL(null)
}

/**
 * Single axis entry for a polygonal radar chart (`3..12` axes).
 */
data class RadarAxisValue(
    val key: String,
    val label: String,
    val value: Float,
    val secondaryValue: Float? = null
)

/**
 * Modular chart payload for `MysticRadarChart`.
 */
data class RadarChartData(
    val axes: List<RadarAxisValue>,
    val maxValue: Float = 1f
)

/**
 * Single point along a trend line series.
 */
data class TrendPoint(
    val key: String,
    val label: String,
    val value: Float
)

/**
 * Modular chart payload for `MysticTrendLineChart`.
 */
data class TrendSeriesData(
    val points: List<TrendPoint>,
    val minValue: Float = 0f,
    val maxValue: Float = 1f,
    val referenceLineValue: Float? = null
)

/**
 * Single bin in a histogram, with optional theoretical expected count overlay.
 */
data class HistogramBin(
    val key: String,
    val label: String,
    val count: Int,
    val theoreticalCount: Float? = null
)

/**
 * Modular chart payload for `MysticHistogramChart`.
 */
data class HistogramData(
    val bins: List<HistogramBin>,
    val mean: Float? = null,
    val median: Float? = null
)

/**
 * Single segment in a horizontal ratio stacked bar.
 */
data class StackedBarSegment(
    val key: String,
    val label: String,
    val count: Int,
    val percentage: Float
)

/**
 * Modular chart payload for `MysticStackedBarChart`.
 */
data class StackedBarData(
    val segments: List<StackedBarSegment>
)

/**
 * Ranked item for `MysticHorizontalBarChart`.
 */
data class HorizontalBarItem(
    val key: String,
    val label: String,
    val count: Int,
    val percentage: Float
)

data class GlobalAdvancedStats(
    val totalSessions: Int,
    val currentDayStreak: Int,
    val favoriteGameType: GameType?,
    val peakHourBucket: Int?,
    val dailyActivityTrend: TrendSeriesData,
    val categoryMixBar: StackedBarData,
    val hubPoleRadar: RadarChartData,
    val elementRadar: RadarChartData?,
    val dayPeriodRadar: RadarChartData? = null
)

data class RunesAdvancedStats(
    val aettRadar: RadarChartData,
    val orientationBar: StackedBarData,
    val fluidityTrend: TrendSeriesData,
    val topRunesBar: List<HorizontalBarItem>,
    val spreadFormatBar: List<HorizontalBarItem>
)

data class MagicBallAdvancedStats(
    val polarityBar: StackedBarData,
    val positivityTrend: TrendSeriesData,
    val topAnswersBar: List<HorizontalBarItem>
)

data class CoinFlipAdvancedStats(
    val headsTailsBar: StackedBarData,
    val convergenceTrend: TrendSeriesData,
    val streakHistogram: HistogramData,
    val longestStreak: Int
)

data class RpsAdvancedStats(
    val moveRadar: RadarChartData,
    val recentTrend: TrendSeriesData,
    val moveDistributionBar: List<HorizontalBarItem>,
    val longestStreak: Int = 0,
    val favoriteMove: String? = null,
    val balanceScorePercent: Float = 0f
)

data class DiceSetDetailStats(
    val setName: String,
    val rollCount: Int,
    val minSum: Int,
    val maxSum: Int,
    val meanSum: Float,
    val medianSum: Float,
    val theoreticalMean: Float,
    val meanLuckPercent: Float,
    val sumHistogram: HistogramData,
    val sumTrend: TrendSeriesData
)

data class DiceTypeDetailStats(
    val sides: Int,
    val sessionsCount: Int,
    val totalDiceRolled: Int,
    val observedMean: Float,
    val theoreticalMean: Float,
    val maxCritCount: Int,
    val minFumbleCount: Int,
    val faceHistogram: HistogramData
)

data class DiceRollAdvancedStats(
    val minSum: Int,
    val maxSum: Int,
    val meanSum: Float,
    val medianSum: Float,
    val sumHistogram: HistogramData,
    val sumTrend: TrendSeriesData,
    val topSetsBar: List<HorizontalBarItem>,
    val diceTypesBar: List<HorizontalBarItem>,
    val totalSessions: Int = 0,
    val totalDiceRolled: Int = 0,
    val meanLuckPercent: Float = 50f,
    val bestLuckPercent: Float = 0f,
    val luckTrend: TrendSeriesData = TrendSeriesData(emptyList()),
    val perSetStats: List<DiceSetDetailStats> = emptyList(),
    val perDieTypeStats: List<DiceTypeDetailStats> = emptyList()
)

data class TarotAdvancedStats(
    val suitElementRadar: RadarChartData,
    val majorMinorBar: StackedBarData,
    val orientationBar: StackedBarData,
    val fluidityTrend: TrendSeriesData,
    val topCardsBar: List<HorizontalBarItem>,
    val spreadFormatBar: List<HorizontalBarItem>
)

data class YiJingAdvancedStats(
    val trigramRadar: RadarChartData,
    val yinYangBar: StackedBarData,
    val stabilityBar: StackedBarData,
    val mutantCountHistogram: HistogramData,
    val topHexagramsBar: List<HorizontalBarItem>,
    val mutationTrend: TrendSeriesData
)

data class LithomancyAdvancedStats(
    val elementRadar: RadarChartData,
    val zoneRadar: RadarChartData?,
    val clusterRateBar: StackedBarData?,
    val topPivotStonesBar: List<HorizontalBarItem>,
    val spreadFormatBar: List<HorizontalBarItem>
)

data class CharmCastingAdvancedStats(
    val elementRadar: RadarChartData,
    val faceOrientationBar: StackedBarData?,
    val zoneBar: List<HorizontalBarItem>,
    val topCharmsBar: List<HorizontalBarItem>,
    val spreadFormatBar: List<HorizontalBarItem>
)

data class ConchyomancyAdvancedStats(
    val openClosedBar: StackedBarData?,
    val ireOsogboBar: StackedBarData,
    val yesNoTrend: TrendSeriesData,
    val obiHistogram: HistogramData?,
    val oduHistogram: HistogramData?,
    val spreadFormatBar: List<HorizontalBarItem>
)

data class AstragalomancyAdvancedStats(
    val faceHistogram: HistogramData,
    val auguryGradeBar: StackedBarData,
    val gradeTrend: TrendSeriesData,
    val topDeitiesBar: List<HorizontalBarItem>,
    val topCombosBar: List<HorizontalBarItem>,
    val spreadFormatBar: List<HorizontalBarItem>,
    val averageSum: Float,
    val aphroditeCount: Int,
    val totalCasts: Int
)

data class KauCimAdvancedStats(
    val gradeHistogram: HistogramData,
    val jiaobeiBar: StackedBarData?,
    val fortuneTrend: TrendSeriesData,
    val topTopicsBar: List<HorizontalBarItem>,
    val spreadFormatBar: List<HorizontalBarItem>,
    val averageGradeScore: Float,
    val shengJiaoRatePercent: Float,
    val totalDraws: Int
)

data class AstrologyAdvancedStats(
    val elementRadar: RadarChartData,
    val modalityRadar: RadarChartData,
    val aspectToneBar: StackedBarData?,
    val topSignsBar: List<HorizontalBarItem>,
    val modeBar: List<HorizontalBarItem>,
    val totalCharts: Int
)

data class NumerologyAdvancedStats(
    val inclusionRadar: RadarChartData,
    val inclusionHistogram: HistogramData,
    val personalYearMonthlyTrend: TrendSeriesData,
    val topKeyNumbersBar: List<HorizontalBarItem>,
    val modeBar: List<HorizontalBarItem>,
    val dominantHouse: Int?,
    val latestPersonalYear: Int?,
    val totalReadings: Int
)

/**
 * Complete domain-level analytics output across global hub and individual modules.
 */
data class AdvancedStatsSummary(
    val timeFilter: StatsTimeFilter,
    val globalStats: GlobalAdvancedStats,
    val runesStats: RunesAdvancedStats?,
    val tarotStats: TarotAdvancedStats? = null,
    val yijingStats: YiJingAdvancedStats? = null,
    val lithomancyStats: LithomancyAdvancedStats? = null,
    val charmCastingStats: CharmCastingAdvancedStats? = null,
    val conchyomancyStats: ConchyomancyAdvancedStats? = null,
    val astragalomancyStats: AstragalomancyAdvancedStats? = null,
    val kauCimStats: KauCimAdvancedStats? = null,
    val astrologyStats: AstrologyAdvancedStats? = null,
    val numerologyStats: NumerologyAdvancedStats? = null,
    val magicBallStats: MagicBallAdvancedStats?,
    val coinFlipStats: CoinFlipAdvancedStats?,
    val rpsStats: RpsAdvancedStats?,
    val diceRollStats: DiceRollAdvancedStats?
)
