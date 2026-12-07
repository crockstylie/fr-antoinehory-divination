package fr.antoinehory.divination.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.antoinehory.divination.R
import fr.antoinehory.divination.data.database.entity.LaunchLog
import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.data.model.displayNameResourceId
import fr.antoinehory.divination.domain.stats.AdvancedStatsSummary
import fr.antoinehory.divination.domain.stats.AstragalomancyAdvancedStats
import fr.antoinehory.divination.domain.stats.AstrologyAdvancedStats
import fr.antoinehory.divination.domain.stats.CharmCastingAdvancedStats
import fr.antoinehory.divination.domain.stats.CoinFlipAdvancedStats
import fr.antoinehory.divination.domain.stats.ConchyomancyAdvancedStats
import fr.antoinehory.divination.domain.stats.DiceRollAdvancedStats
import fr.antoinehory.divination.domain.stats.GlobalAdvancedStats
import fr.antoinehory.divination.domain.stats.KauCimAdvancedStats
import fr.antoinehory.divination.domain.stats.LithomancyAdvancedStats
import fr.antoinehory.divination.domain.stats.MagicBallAdvancedStats
import fr.antoinehory.divination.domain.stats.NumerologyAdvancedStats
import fr.antoinehory.divination.domain.stats.RpsAdvancedStats
import fr.antoinehory.divination.domain.stats.RunesAdvancedStats
import fr.antoinehory.divination.domain.stats.StatsTimeFilter
import fr.antoinehory.divination.domain.stats.TarotAdvancedStats
import fr.antoinehory.divination.domain.stats.YiJingAdvancedStats
import fr.antoinehory.divination.ui.common.AppScaffold
import fr.antoinehory.divination.ui.common.FullGameHistoryList
import fr.antoinehory.divination.ui.common.HubDestination
import fr.antoinehory.divination.ui.common.MysticCard
import fr.antoinehory.divination.ui.common.charts.GameResultPieChart
import fr.antoinehory.divination.ui.common.charts.GlobalDistributionChart
import fr.antoinehory.divination.ui.common.charts.MysticHistogramChart
import fr.antoinehory.divination.ui.common.charts.MysticHorizontalBarChart
import fr.antoinehory.divination.ui.common.charts.MysticRadarChart
import fr.antoinehory.divination.ui.common.charts.MysticStackedBarChart
import fr.antoinehory.divination.ui.common.charts.MysticTrendLineChart
import fr.antoinehory.divination.ui.common.charts.getStatItemColors
import fr.antoinehory.divination.ui.common.defaultLogResultFormatter
import fr.antoinehory.divination.ui.theme.DivinationAppTheme
import fr.antoinehory.divination.ui.theme.OrakniumBackground
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumEmerald
import fr.antoinehory.divination.ui.theme.OrakniumError
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary
import fr.antoinehory.divination.viewmodels.GameGlobalShareEntry
import fr.antoinehory.divination.viewmodels.GameStatsData
import fr.antoinehory.divination.viewmodels.GameStatsViewModel
import fr.antoinehory.divination.viewmodels.StatItem
import java.util.Locale

/**
 * Composable screen for displaying global or module-specific statistics and modular analytics charts.
 */
@Composable
fun GameStatsScreen(
    onNavigateBack: () -> Unit,
    specificGameType: GameType?,
    onNavigateToHub: (HubDestination) -> Unit = {},
    onOpenGameStats: (GameType) -> Unit = {},
    viewModel: GameStatsViewModel = hiltViewModel()
) {
    val statsData by viewModel.statsData.collectAsStateWithLifecycle()
    val globalGameShares by viewModel.globalGameSharesData.collectAsStateWithLifecycle()
    val fullHistory by viewModel.fullHistoryLogs.collectAsStateWithLifecycle()
    val historyTotalCount by viewModel.historyTotalCount.collectAsStateWithLifecycle()
    val hasMoreHistory by viewModel.hasMoreHistory.collectAsStateWithLifecycle()
    val isLoadingMoreHistory by viewModel.isLoadingMoreHistory.collectAsStateWithLifecycle()
    val timeFilter by viewModel.timeFilter.collectAsStateWithLifecycle()
    val advancedStats by viewModel.advancedStats.collectAsStateWithLifecycle()
    val isHubRoot = specificGameType == null

    AppScaffold(
        title = statsData?.title ?: stringResource(id = R.string.stats_screen_title_global_loading),
        canNavigateBack = !isHubRoot,
        onNavigateBack = onNavigateBack,
        hubDestination = if (isHubRoot) HubDestination.STATS else null,
        onNavigateToHub = onNavigateToHub
    ) { paddingValues ->
        GameStatsContent(
            statsData = statsData,
            globalGameShares = globalGameShares,
            specificGameType = specificGameType,
            fullHistoryForSpecificGame = fullHistory,
            historyTotalCount = historyTotalCount,
            hasMoreHistory = hasMoreHistory,
            isLoadingMoreHistory = isLoadingMoreHistory,
            onLoadMoreHistory = viewModel::loadNextHistoryPage,
            timeFilter = timeFilter,
            onSelectTimeFilter = viewModel::selectTimeFilter,
            advancedStats = advancedStats,
            onOpenGameStats = onOpenGameStats,
            scaffoldPadding = paddingValues
        )
    }
}

@Composable
fun GameStatsContent(
    statsData: GameStatsData?,
    globalGameShares: List<GameGlobalShareEntry>,
    specificGameType: GameType?,
    fullHistoryForSpecificGame: List<LaunchLog>,
    modifier: Modifier = Modifier,
    historyTotalCount: Int = fullHistoryForSpecificGame.size,
    hasMoreHistory: Boolean = false,
    isLoadingMoreHistory: Boolean = false,
    onLoadMoreHistory: () -> Unit = {},
    timeFilter: StatsTimeFilter = StatsTimeFilter.ALL,
    onSelectTimeFilter: (StatsTimeFilter) -> Unit = {},
    advancedStats: AdvancedStatsSummary? = null,
    onOpenGameStats: (GameType) -> Unit = {},
    scaffoldPadding: PaddingValues = PaddingValues(0.dp)
) {
    if (statsData == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(scaffoldPadding),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = OrakniumGold)
        }
        return
    }

    val layoutDirection = LocalLayoutDirection.current
    val contentPadding = PaddingValues(
        start = 16.dp + scaffoldPadding.calculateStartPadding(layoutDirection),
        top = 12.dp + scaffoldPadding.calculateTopPadding(),
        end = 16.dp + scaffoldPadding.calculateEndPadding(layoutDirection),
        bottom = 20.dp + scaffoldPadding.calculateBottomPadding()
    )
    var expandedGameGroups by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var isSpecificLegendExpanded by rememberSaveable { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .consumeWindowInsets(scaffoldPadding),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 1040.dp)
                .fillMaxSize(),
            contentPadding = contentPadding
        ) {
        item(key = "time_filter_row", contentType = "filter") {
            StatsTimeFilterRow(
                selectedFilter = timeFilter,
                onSelectFilter = onSelectTimeFilter,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        if (specificGameType == null && advancedStats != null) {
            item(key = "global_kpi_banner", contentType = "kpi") {
                GlobalKpiBanner(
                    stats = advancedStats.globalStats,
                    modifier = Modifier.padding(bottom = 14.dp)
                )
            }
        } else if (statsData.totalPlays > 0) {
            item(key = "total_plays", contentType = "header") {
                MysticCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    cornerRadius = 18.dp,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = stringResource(R.string.stats_total_plays, statsData.totalPlays),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = OrakniumGold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        val chartShown = specificGameType == null && globalGameShares.isNotEmpty()
        if (chartShown) {
            item(key = "global_chart", contentType = "chart") {
                MysticCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp),
                    cornerRadius = 20.dp,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Text(
                        text = stringResource(R.string.stats_global_distribution_chart_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = OrakniumGold
                    )
                    Text(
                        text = stringResource(R.string.stats_global_tap_bar_hint),
                        style = MaterialTheme.typography.labelSmall,
                        color = OrakniumTextSecondary,
                        modifier = Modifier.padding(top = 2.dp, bottom = 10.dp)
                    )
                    GlobalDistributionChart(
                        chartEntries = globalGameShares,
                        onBarClick = onOpenGameStats
                    )
                }
            }
        }

        if (specificGameType == null && advancedStats != null && statsData.totalPlays > 0) {
            item(key = "global_advanced_charts", contentType = "advanced_charts") {
                GlobalAdvancedChartsSection(
                    stats = advancedStats.globalStats,
                    modifier = Modifier.padding(bottom = 14.dp)
                )
            }
        }

        if (specificGameType != null && advancedStats != null && statsData.totalPlays > 0) {
            item(key = "specific_advanced_charts", contentType = "advanced_charts") {
                SpecificGameAdvancedChartsSection(
                    gameType = specificGameType,
                    summary = advancedStats,
                    modifier = Modifier.padding(bottom = 14.dp)
                )
            }
        }

        if (statsData.statItems.isEmpty()) {
            if (statsData.totalPlays == 0) {
                item(key = "no_data", contentType = "empty") {
                    Box(
                        modifier = Modifier
                            .fillParentMaxSize()
                            .padding(top = if (chartShown) 16.dp else 0.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.stats_no_data_available),
                            style = MaterialTheme.typography.bodyMedium,
                            color = OrakniumTextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            if (specificGameType != null) {
                item(key = "empty_history", contentType = "history") {
                    Spacer(modifier = Modifier.height(16.dp))
                    FullGameHistoryList(
                        logs = fullHistoryForSpecificGame,
                        logResultFormatter = defaultLogResultFormatter(),
                        totalCount = historyTotalCount,
                        hasMore = hasMoreHistory,
                        isLoadingMore = isLoadingMoreHistory,
                        onLoadMore = onLoadMoreHistory,
                        modifier = Modifier.heightIn(max = 320.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
            return@LazyColumn
        }

        val displayItems = statsData.statItems
        val shouldGroupByGame = specificGameType == null

        if (shouldGroupByGame) {
            val groupedByGame = displayItems.groupBy { it.gameType }
            groupedByGame.entries.forEachIndexed { groupIndex, (gameType, itemsInGroup) ->
                val itemColors = getStatItemColors(itemsInGroup)
                val totalPlaysForThisGame = itemsInGroup.sumOf { it.count }
                val isExpanded = gameType.name in expandedGameGroups
                item(key = "group_header_${gameType.name}", contentType = "group_header") {
                    MysticCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = if (groupIndex > 0) 14.dp else 0.dp, bottom = 8.dp),
                        cornerRadius = 20.dp,
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Text(
                            text = stringResource(id = gameType.displayNameResourceId),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = OrakniumGold
                        )
                        Text(
                            text = stringResource(R.string.stats_total_plays_for_game, totalPlaysForThisGame),
                            style = MaterialTheme.typography.bodyMedium,
                            color = OrakniumTextSecondary,
                            modifier = Modifier.padding(top = 2.dp, bottom = 10.dp)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            GameResultPieChart(
                                statItems = itemsInGroup,
                                modifier = Modifier.size(168.dp)
                            )
                        }
                        PieBreakdownToggleButton(
                            isExpanded = isExpanded,
                            itemCount = itemsInGroup.size,
                            onToggle = {
                                expandedGameGroups = if (isExpanded) {
                                    expandedGameGroups - gameType.name
                                } else {
                                    expandedGameGroups + gameType.name
                                }
                            }
                        )
                    }
                }
                if (isExpanded) {
                    items(
                        items = itemsInGroup,
                        key = { it.gameType.name + "_" + it.resultKey },
                        contentType = { "stat_row" }
                    ) { statItem ->
                        StatRow(
                            statItem = statItem,
                            legendColor = itemColors[statItem.resultKey]
                        )
                    }
                }
            }
        } else {
            val itemColors = getStatItemColors(displayItems)
            item(key = "pie_chart", contentType = "chart") {
                MysticCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    cornerRadius = 20.dp,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        GameResultPieChart(
                            statItems = displayItems,
                            modifier = Modifier.size(176.dp)
                        )
                    }
                    PieBreakdownToggleButton(
                        isExpanded = isSpecificLegendExpanded,
                        itemCount = displayItems.size,
                        onToggle = { isSpecificLegendExpanded = !isSpecificLegendExpanded }
                    )
                }
            }
            if (isSpecificLegendExpanded) {
                items(
                    items = displayItems,
                    key = { it.gameType.name + "_" + it.resultKey },
                    contentType = { "stat_row" }
                ) { statItem ->
                    StatRow(
                        statItem = statItem,
                        legendColor = itemColors[statItem.resultKey]
                    )
                }
            }

            item(key = "full_history", contentType = "history") {
                Spacer(modifier = Modifier.height(18.dp))
                FullGameHistoryList(
                    logs = fullHistoryForSpecificGame,
                    logResultFormatter = defaultLogResultFormatter(),
                    totalCount = historyTotalCount,
                    hasMore = hasMoreHistory,
                    isLoadingMore = isLoadingMoreHistory,
                    onLoadMore = onLoadMoreHistory,
                    modifier = Modifier.heightIn(max = 320.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
    }
}

@Composable
private fun StatsTimeFilterRow(
    selectedFilter: StatsTimeFilter,
    onSelectFilter: (StatsTimeFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
    ) {
        val options = listOf(
            StatsTimeFilter.SEVEN_DAYS to R.string.stats_filter_7d,
            StatsTimeFilter.THIRTY_DAYS to R.string.stats_filter_30d,
            StatsTimeFilter.ALL to R.string.stats_filter_all
        )
        options.forEach { (filter, labelRes) ->
            val selected = filter == selectedFilter
            FilterChip(
                selected = selected,
                onClick = { onSelectFilter(filter) },
                label = {
                    Text(
                        text = stringResource(id = labelRes),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = OrakniumGold,
                    selectedLabelColor = OrakniumBackground,
                    containerColor = OrakniumSurfaceElevated.copy(alpha = 0.7f),
                    labelColor = OrakniumTextPrimary
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selected,
                    borderColor = OrakniumGold.copy(alpha = 0.35f),
                    selectedBorderColor = OrakniumGold
                )
            )
        }
    }
}

@Composable
private fun GlobalKpiBanner(
    stats: GlobalAdvancedStats,
    modifier: Modifier = Modifier
) {
    val favoriteText = stats.favoriteGameType?.let { stringResource(id = it.displayNameResourceId) } ?: "—"
    val peakHourText = stats.peakHourBucket?.let { stringResource(id = R.string.stats_kpi_peak_hour_fmt, it) } ?: "—"
    val streakText = stringResource(id = R.string.stats_kpi_streak_days_fmt, stats.currentDayStreak)

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        if (maxWidth >= 600.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KpiStatBox(
                    label = stringResource(id = R.string.stats_kpi_sessions),
                    value = stats.totalSessions.toString(),
                    accent = OrakniumGold,
                    modifier = Modifier.weight(1f)
                )
                KpiStatBox(
                    label = stringResource(id = R.string.stats_kpi_streak),
                    value = streakText,
                    accent = OrakniumEmerald,
                    modifier = Modifier.weight(1f)
                )
                KpiStatBox(
                    label = stringResource(id = R.string.stats_kpi_favorite),
                    value = favoriteText,
                    accent = OrakniumCyan,
                    modifier = Modifier.weight(1f)
                )
                KpiStatBox(
                    label = stringResource(id = R.string.stats_kpi_peak_hour),
                    value = peakHourText,
                    accent = OrakniumGold,
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KpiStatBox(
                        label = stringResource(id = R.string.stats_kpi_sessions),
                        value = stats.totalSessions.toString(),
                        accent = OrakniumGold,
                        modifier = Modifier.weight(1f)
                    )
                    KpiStatBox(
                        label = stringResource(id = R.string.stats_kpi_streak),
                        value = streakText,
                        accent = OrakniumEmerald,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KpiStatBox(
                        label = stringResource(id = R.string.stats_kpi_favorite),
                        value = favoriteText,
                        accent = OrakniumCyan,
                        modifier = Modifier.weight(1f)
                    )
                    KpiStatBox(
                        label = stringResource(id = R.string.stats_kpi_peak_hour),
                        value = peakHourText,
                        accent = OrakniumGold,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun KpiStatBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    MysticCard(
        modifier = modifier,
        cornerRadius = 16.dp,
        borderColor = accent.copy(alpha = 0.35f),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = OrakniumTextSecondary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = accent,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun AdaptiveChartGrid(
    chartBlocks: List<@Composable () -> Unit>,
    modifier: Modifier = Modifier
) {
    if (chartBlocks.isEmpty()) return
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        if (maxWidth >= 760.dp && chartBlocks.size > 1) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                chartBlocks.chunked(2).forEach { rowBlocks ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        rowBlocks.forEach { block ->
                            Box(modifier = Modifier.weight(1f)) {
                                block()
                            }
                        }
                        if (rowBlocks.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                chartBlocks.forEach { block -> block() }
            }
        }
    }
}

@Composable
private fun GlobalAdvancedChartsSection(
    stats: GlobalAdvancedStats,
    modifier: Modifier = Modifier
) {
    val charts = buildList<@Composable () -> Unit> {
        if (stats.categoryMixBar.segments.isNotEmpty()) {
            add {
                ChartCard(title = stringResource(id = R.string.stats_global_category_mix_title)) {
                    MysticStackedBarChart(
                        data = stats.categoryMixBar,
                        segmentColors = listOf(OrakniumGold, OrakniumCyan)
                    )
                }
            }
        }
        if (stats.dailyActivityTrend.points.isNotEmpty()) {
            add {
                ChartCard(title = stringResource(id = R.string.stats_global_activity_title)) {
                    MysticTrendLineChart(
                        data = stats.dailyActivityTrend,
                        accentColor = OrakniumCyan
                    )
                }
            }
        }
        stats.dayPeriodRadar?.let { periodRadar ->
            add {
                ChartCard(title = stringResource(id = R.string.stats_global_day_period_radar_title)) {
                    MysticRadarChart(
                        data = periodRadar,
                        accentColor = OrakniumCyan
                    )
                }
            }
        }
        if (stats.hubPoleRadar.axes.count { it.value > 0f } >= 3) {
            add {
                ChartCard(title = stringResource(id = R.string.stats_global_poles_radar_title)) {
                    MysticRadarChart(
                        data = stats.hubPoleRadar,
                        accentColor = OrakniumGold
                    )
                }
            }
        }
        stats.elementRadar?.let { elements ->
            add {
                ChartCard(title = stringResource(id = R.string.stats_global_elements_radar_title)) {
                    MysticRadarChart(
                        data = elements,
                        accentColor = OrakniumEmerald
                    )
                }
            }
        }
    }
    AdaptiveChartGrid(chartBlocks = charts, modifier = modifier)
}

@Composable
private fun SpecificGameAdvancedChartsSection(
    gameType: GameType,
    summary: AdvancedStatsSummary,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        when (gameType) {
            GameType.RUNES -> summary.runesStats?.let { RunesChartsBlock(it) }
            GameType.TAROT -> summary.tarotStats?.let { TarotChartsBlock(it) }
            GameType.YIJING -> summary.yijingStats?.let { YiJingChartsBlock(it) }
            GameType.LITHOMANCY -> summary.lithomancyStats?.let { LithomancyChartsBlock(it) }
            GameType.CHARM_CASTING -> summary.charmCastingStats?.let { CharmCastingChartsBlock(it) }
            GameType.CONCHYOMANCY -> summary.conchyomancyStats?.let { ConchyomancyChartsBlock(it) }
            GameType.ASTRAGALOMANCY -> summary.astragalomancyStats?.let { AstragalomancyChartsBlock(it) }
            GameType.KAU_CIM -> summary.kauCimStats?.let { KauCimChartsBlock(it) }
            GameType.ASTROLOGY -> summary.astrologyStats?.let { AstrologyChartsBlock(it) }
            GameType.NUMEROLOGY -> summary.numerologyStats?.let { NumerologyChartsBlock(it) }
            GameType.MAGIC_EIGHT_BALL -> summary.magicBallStats?.let { MagicBallChartsBlock(it) }
            GameType.COIN_FLIP -> summary.coinFlipStats?.let { CoinFlipChartsBlock(it) }
            GameType.ROCK_PAPER_SCISSORS -> summary.rpsStats?.let { RpsChartsBlock(it) }
            GameType.DICE_ROLL -> summary.diceRollStats?.let { DiceRollChartsBlock(it) }
        }
    }
}

@Composable
private fun TarotChartsBlock(stats: TarotAdvancedStats) {
    val flowingLabel = stringResource(id = R.string.stats_fluidity_flowing)
    val balancedLabel = stringResource(id = R.string.stats_fluidity_balanced)
    val challengingLabel = stringResource(id = R.string.stats_fluidity_challenging)

    ChartCard(title = stringResource(id = R.string.stats_tarot_major_minor_title)) {
        MysticStackedBarChart(
            data = stats.majorMinorBar,
            segmentColors = listOf(OrakniumGold, OrakniumCyan)
        )
    }
    ChartCard(title = stringResource(id = R.string.stats_tarot_orientation_title)) {
        MysticStackedBarChart(
            data = stats.orientationBar,
            segmentColors = listOf(OrakniumGold, OrakniumCyan)
        )
    }
    ChartCard(title = stringResource(id = R.string.stats_tarot_suit_radar_title)) {
        MysticRadarChart(data = stats.suitElementRadar, accentColor = OrakniumGold)
    }
    if (stats.topCardsBar.isNotEmpty()) {
        ChartCard(title = stringResource(id = R.string.stats_tarot_top_cards_title)) {
            MysticHorizontalBarChart(items = stats.topCardsBar, accentColor = OrakniumGold)
        }
    }
    if (stats.spreadFormatBar.isNotEmpty()) {
        ChartCard(title = stringResource(id = R.string.stats_tarot_spreads_title)) {
            MysticHorizontalBarChart(items = stats.spreadFormatBar, accentColor = OrakniumCyan)
        }
    }
    if (stats.fluidityTrend.points.size >= 2) {
        ChartCard(title = stringResource(id = R.string.stats_tarot_fluidity_trend_title)) {
            MysticTrendLineChart(
                data = stats.fluidityTrend,
                accentColor = OrakniumEmerald,
                valueFormatter = { v ->
                    when {
                        v >= 2.5f -> flowingLabel
                        v >= 1.5f -> balancedLabel
                        else -> challengingLabel
                    }
                }
            )
        }
    }
}

@Composable
private fun YiJingChartsBlock(stats: YiJingAdvancedStats) {
    ChartCard(title = stringResource(id = R.string.stats_yijing_yinyang_title)) {
        MysticStackedBarChart(
            data = stats.yinYangBar,
            segmentColors = listOf(OrakniumGold, OrakniumCyan)
        )
    }
    ChartCard(title = stringResource(id = R.string.stats_yijing_stability_title)) {
        MysticStackedBarChart(
            data = stats.stabilityBar,
            segmentColors = listOf(OrakniumEmerald, OrakniumGold)
        )
    }
    ChartCard(title = stringResource(id = R.string.stats_yijing_trigram_radar_title)) {
        MysticRadarChart(data = stats.trigramRadar, accentColor = OrakniumEmerald)
    }
    ChartCard(title = stringResource(id = R.string.stats_yijing_mutants_hist_title)) {
        MysticHistogramChart(data = stats.mutantCountHistogram, accentColor = OrakniumGold)
    }
    if (stats.topHexagramsBar.isNotEmpty()) {
        ChartCard(title = stringResource(id = R.string.stats_yijing_top_hexagrams_title)) {
            MysticHorizontalBarChart(items = stats.topHexagramsBar, accentColor = OrakniumGold)
        }
    }
    if (stats.mutationTrend.points.size >= 2) {
        ChartCard(title = stringResource(id = R.string.stats_yijing_mutation_trend_title)) {
            MysticTrendLineChart(
                data = stats.mutationTrend,
                accentColor = OrakniumCyan,
                valueFormatter = { v -> v.toInt().toString() }
            )
        }
    }
}

@Composable
private fun LithomancyChartsBlock(stats: LithomancyAdvancedStats) {
    stats.clusterRateBar?.let { clusterBar ->
        ChartCard(title = stringResource(id = R.string.stats_lithomancy_cluster_rate_title)) {
            MysticStackedBarChart(
                data = clusterBar,
                segmentColors = listOf(OrakniumEmerald, OrakniumGold)
            )
        }
    }
    ChartCard(title = stringResource(id = R.string.stats_lithomancy_elements_radar_title)) {
        MysticRadarChart(data = stats.elementRadar, accentColor = OrakniumGold)
    }
    stats.zoneRadar?.let { zoneRadar ->
        ChartCard(title = stringResource(id = R.string.stats_lithomancy_zones_radar_title)) {
            MysticRadarChart(data = zoneRadar, accentColor = OrakniumCyan)
        }
    }
    if (stats.topPivotStonesBar.isNotEmpty()) {
        ChartCard(title = stringResource(id = R.string.stats_lithomancy_top_pivots_title)) {
            MysticHorizontalBarChart(items = stats.topPivotStonesBar, accentColor = OrakniumGold)
        }
    }
    if (stats.spreadFormatBar.isNotEmpty()) {
        ChartCard(title = stringResource(id = R.string.stats_lithomancy_spreads_title)) {
            MysticHorizontalBarChart(items = stats.spreadFormatBar, accentColor = OrakniumCyan)
        }
    }
}

@Composable
private fun CharmCastingChartsBlock(stats: CharmCastingAdvancedStats) {
    stats.faceOrientationBar?.let { faceBar ->
        ChartCard(title = stringResource(id = R.string.stats_charms_face_ratio_title)) {
            MysticStackedBarChart(
                data = faceBar,
                segmentColors = listOf(OrakniumGold, OrakniumCyan)
            )
        }
    }
    ChartCard(title = stringResource(id = R.string.stats_charms_elements_radar_title)) {
        MysticRadarChart(data = stats.elementRadar, accentColor = OrakniumGold)
    }
    if (stats.zoneBar.isNotEmpty()) {
        ChartCard(title = stringResource(id = R.string.stats_charms_zones_radar_title)) {
            MysticHorizontalBarChart(items = stats.zoneBar, accentColor = OrakniumCyan)
        }
    }
    if (stats.topCharmsBar.isNotEmpty()) {
        ChartCard(title = stringResource(id = R.string.stats_charms_top_charms_title)) {
            MysticHorizontalBarChart(items = stats.topCharmsBar, accentColor = OrakniumGold)
        }
    }
    if (stats.spreadFormatBar.isNotEmpty()) {
        ChartCard(title = stringResource(id = R.string.stats_charms_spreads_title)) {
            MysticHorizontalBarChart(items = stats.spreadFormatBar, accentColor = OrakniumCyan)
        }
    }
}

@Composable
private fun ConchyomancyChartsBlock(stats: ConchyomancyAdvancedStats) {
    val yesLabel = stringResource(id = R.string.stats_conchy_trend_yes)
    val nuancedLabel = stringResource(id = R.string.stats_conchy_trend_nuanced)
    val noLabel = stringResource(id = R.string.stats_conchy_trend_no)

    stats.openClosedBar?.let { openClosed ->
        ChartCard(title = stringResource(id = R.string.stats_conchy_open_closed_title)) {
            MysticStackedBarChart(
                data = openClosed,
                segmentColors = listOf(OrakniumGold, OrakniumCyan)
            )
        }
    }
    ChartCard(title = stringResource(id = R.string.stats_conchy_ire_osogbo_title)) {
        MysticStackedBarChart(
            data = stats.ireOsogboBar,
            segmentColors = listOf(OrakniumEmerald, OrakniumGold, OrakniumCyan)
        )
    }
    if (stats.yesNoTrend.points.size >= 2) {
        ChartCard(title = stringResource(id = R.string.stats_conchy_trend_title)) {
            MysticTrendLineChart(
                data = stats.yesNoTrend,
                accentColor = OrakniumEmerald,
                valueFormatter = { v ->
                    when {
                        v >= 2.5f -> yesLabel
                        v >= 1.5f -> nuancedLabel
                        else -> noLabel
                    }
                }
            )
        }
    }
    stats.obiHistogram?.let { obiHist ->
        ChartCard(title = stringResource(id = R.string.stats_conchy_obi_hist_title)) {
            MysticHistogramChart(data = obiHist, accentColor = OrakniumGold)
        }
    }
    stats.oduHistogram?.let { oduHist ->
        ChartCard(title = stringResource(id = R.string.stats_conchy_odu_hist_title)) {
            MysticHistogramChart(data = oduHist, accentColor = OrakniumCyan)
        }
    }
    if (stats.spreadFormatBar.isNotEmpty()) {
        ChartCard(title = stringResource(id = R.string.stats_conchy_spreads_title)) {
            MysticHorizontalBarChart(items = stats.spreadFormatBar, accentColor = OrakniumGold)
        }
    }
}

@Composable
private fun AstragalomancyChartsBlock(stats: AstragalomancyAdvancedStats) {
    val auspiciousLabel = stringResource(id = R.string.stats_astragal_grade_auspicious_short)
    val favorableLabel = stringResource(id = R.string.stats_astragal_grade_favorable_short)
    val balancedLabel = stringResource(id = R.string.stats_astragal_grade_balanced_short)
    val cautionLabel = stringResource(id = R.string.stats_astragal_grade_caution_short)
    val unfavorableLabel = stringResource(id = R.string.stats_astragal_grade_unfavorable_short)

    ChartCard(title = stringResource(id = R.string.stats_astragal_face_hist_title)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(id = R.string.stats_astragal_avg_sum_fmt, stats.averageSum),
                style = MaterialTheme.typography.labelMedium,
                color = OrakniumGold,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = stringResource(id = R.string.stats_astragal_aphrodite_count_fmt, stats.aphroditeCount),
                style = MaterialTheme.typography.labelMedium,
                color = OrakniumEmerald,
                fontWeight = FontWeight.SemiBold
            )
        }
        Text(
            text = stringResource(id = R.string.stats_astragal_face_hist_hint),
            style = MaterialTheme.typography.labelSmall,
            color = OrakniumCyan,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        MysticHistogramChart(data = stats.faceHistogram, accentColor = OrakniumGold)
    }

    if (stats.auguryGradeBar.segments.isNotEmpty()) {
        ChartCard(title = stringResource(id = R.string.stats_astragal_augury_stack_title)) {
            MysticStackedBarChart(
                data = stats.auguryGradeBar,
                segmentColors = listOf(
                    OrakniumEmerald,
                    OrakniumGold,
                    OrakniumCyan,
                    Color(0xFFFFB74D),
                    OrakniumError
                )
            )
        }
    }

    if (stats.gradeTrend.points.size >= 2) {
        ChartCard(title = stringResource(id = R.string.stats_astragal_grade_trend_title)) {
            MysticTrendLineChart(
                data = stats.gradeTrend,
                accentColor = OrakniumEmerald,
                valueFormatter = { v ->
                    when {
                        v >= 4.5f -> auspiciousLabel
                        v >= 3.5f -> favorableLabel
                        v >= 2.5f -> balancedLabel
                        v >= 1.5f -> cautionLabel
                        else -> unfavorableLabel
                    }
                }
            )
        }
    }

    if (stats.topDeitiesBar.isNotEmpty()) {
        ChartCard(title = stringResource(id = R.string.stats_astragal_top_deities_title)) {
            MysticHorizontalBarChart(items = stats.topDeitiesBar, accentColor = OrakniumGold)
        }
    }

    if (stats.topCombosBar.isNotEmpty()) {
        ChartCard(title = stringResource(id = R.string.stats_astragal_top_combos_title)) {
            MysticHorizontalBarChart(items = stats.topCombosBar, accentColor = OrakniumCyan)
        }
    }

    if (stats.spreadFormatBar.isNotEmpty()) {
        ChartCard(title = stringResource(id = R.string.stats_astragal_spreads_title)) {
            MysticHorizontalBarChart(items = stats.spreadFormatBar, accentColor = OrakniumGold)
        }
    }
}

@Composable
private fun KauCimChartsBlock(stats: KauCimAdvancedStats) {
    val ssLabel = stringResource(id = R.string.stats_kau_cim_grade_ss_short)
    val sjLabel = stringResource(id = R.string.stats_kau_cim_grade_sj_short)
    val zjLabel = stringResource(id = R.string.stats_kau_cim_grade_zj_short)
    val zpLabel = stringResource(id = R.string.stats_kau_cim_grade_zp_short)
    val xxLabel = stringResource(id = R.string.stats_kau_cim_grade_xx_short)

    ChartCard(title = stringResource(id = R.string.stats_kau_cim_grade_hist_title)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(id = R.string.stats_kau_cim_avg_score_fmt, stats.averageGradeScore),
                style = MaterialTheme.typography.labelMedium,
                color = OrakniumGold,
                fontWeight = FontWeight.SemiBold
            )
            if (stats.jiaobeiBar != null) {
                Text(
                    text = stringResource(id = R.string.stats_kau_cim_sheng_rate_fmt, stats.shengJiaoRatePercent),
                    style = MaterialTheme.typography.labelMedium,
                    color = OrakniumEmerald,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        Text(
            text = stringResource(id = R.string.stats_kau_cim_grade_hist_hint),
            style = MaterialTheme.typography.labelSmall,
            color = OrakniumCyan,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        MysticHistogramChart(data = stats.gradeHistogram, accentColor = OrakniumGold)
    }

    stats.jiaobeiBar?.let { jiaobei ->
        ChartCard(title = stringResource(id = R.string.stats_kau_cim_jiaobei_title)) {
            MysticStackedBarChart(
                data = jiaobei,
                segmentColors = listOf(OrakniumEmerald, OrakniumGold, OrakniumError)
            )
        }
    }

    if (stats.fortuneTrend.points.size >= 2) {
        ChartCard(title = stringResource(id = R.string.stats_kau_cim_fortune_trend_title)) {
            MysticTrendLineChart(
                data = stats.fortuneTrend,
                accentColor = OrakniumEmerald,
                valueFormatter = { v ->
                    when {
                        v >= 4.5f -> ssLabel
                        v >= 3.5f -> sjLabel
                        v >= 2.5f -> zjLabel
                        v >= 1.5f -> zpLabel
                        else -> xxLabel
                    }
                }
            )
        }
    }

    if (stats.topTopicsBar.isNotEmpty()) {
        ChartCard(title = stringResource(id = R.string.stats_kau_cim_topics_title)) {
            MysticHorizontalBarChart(items = stats.topTopicsBar, accentColor = OrakniumGold)
        }
    }

    if (stats.spreadFormatBar.isNotEmpty()) {
        ChartCard(title = stringResource(id = R.string.stats_kau_cim_spreads_title)) {
            MysticHorizontalBarChart(items = stats.spreadFormatBar, accentColor = OrakniumCyan)
        }
    }
}

@Composable
private fun AstrologyChartsBlock(stats: AstrologyAdvancedStats) {
    ChartCard(title = stringResource(id = R.string.stats_astro_elements_radar_title)) {
        MysticRadarChart(data = stats.elementRadar, accentColor = OrakniumGold)
    }
    ChartCard(title = stringResource(id = R.string.stats_astro_modalities_radar_title)) {
        MysticRadarChart(data = stats.modalityRadar, accentColor = OrakniumCyan)
    }
    stats.aspectToneBar?.let { aspectBar ->
        ChartCard(title = stringResource(id = R.string.stats_astro_aspects_tone_title)) {
            MysticStackedBarChart(
                data = aspectBar,
                segmentColors = listOf(OrakniumCyan, OrakniumGold)
            )
        }
    }
    if (stats.topSignsBar.isNotEmpty()) {
        ChartCard(title = stringResource(id = R.string.stats_astro_top_signs_title)) {
            MysticHorizontalBarChart(items = stats.topSignsBar, accentColor = OrakniumGold)
        }
    }
    if (stats.modeBar.isNotEmpty()) {
        ChartCard(title = stringResource(id = R.string.stats_astro_modes_title)) {
            MysticHorizontalBarChart(items = stats.modeBar, accentColor = OrakniumCyan)
        }
    }
}

@Composable
private fun NumerologyChartsBlock(stats: NumerologyAdvancedStats) {
    if (stats.inclusionRadar.axes.any { it.value > 0f }) {
        ChartCard(title = stringResource(id = R.string.stats_num_inclusion_radar_title)) {
            MysticRadarChart(data = stats.inclusionRadar, accentColor = OrakniumCyan)
        }
    }
    if (stats.inclusionHistogram.bins.any { it.count > 0 }) {
        ChartCard(title = stringResource(id = R.string.stats_num_inclusion_hist_title)) {
            Text(
                text = stringResource(id = R.string.stats_num_inclusion_hist_hint),
                style = MaterialTheme.typography.labelSmall,
                color = OrakniumCyan,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            MysticHistogramChart(data = stats.inclusionHistogram, accentColor = OrakniumGold)
        }
    }
    if (stats.personalYearMonthlyTrend.points.size >= 2) {
        ChartCard(title = stringResource(id = R.string.stats_num_year_curve_title)) {
            stats.latestPersonalYear?.let { py ->
                Text(
                    text = stringResource(
                        id = R.string.stats_num_year_curve_fmt,
                        py,
                        stats.dominantHouse?.toString() ?: "-"
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = OrakniumGold,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            MysticTrendLineChart(
                data = stats.personalYearMonthlyTrend,
                accentColor = OrakniumEmerald,
                valueFormatter = { v -> v.toInt().toString() }
            )
        }
    }
    if (stats.topKeyNumbersBar.isNotEmpty()) {
        ChartCard(title = stringResource(id = R.string.stats_num_top_numbers_title)) {
            MysticHorizontalBarChart(items = stats.topKeyNumbersBar, accentColor = OrakniumGold)
        }
    }
    if (stats.modeBar.isNotEmpty()) {
        ChartCard(title = stringResource(id = R.string.stats_num_modes_title)) {
            MysticHorizontalBarChart(items = stats.modeBar, accentColor = OrakniumCyan)
        }
    }
}

@Composable
private fun RunesChartsBlock(stats: RunesAdvancedStats) {
    val flowingLabel = stringResource(id = R.string.stats_fluidity_flowing)
    val balancedLabel = stringResource(id = R.string.stats_fluidity_balanced)
    val challengingLabel = stringResource(id = R.string.stats_fluidity_challenging)

    ChartCard(title = stringResource(id = R.string.stats_runes_orientation_title)) {
        MysticStackedBarChart(
            data = stats.orientationBar,
            segmentColors = listOf(OrakniumGold, OrakniumCyan)
        )
    }
    ChartCard(title = stringResource(id = R.string.stats_runes_aett_radar_title)) {
        MysticRadarChart(data = stats.aettRadar, accentColor = OrakniumGold)
    }
    if (stats.topRunesBar.isNotEmpty()) {
        ChartCard(title = stringResource(id = R.string.stats_runes_top_symbols_title)) {
            MysticHorizontalBarChart(items = stats.topRunesBar, accentColor = OrakniumGold)
        }
    }
    if (stats.spreadFormatBar.isNotEmpty()) {
        ChartCard(title = stringResource(id = R.string.stats_runes_spreads_title)) {
            MysticHorizontalBarChart(items = stats.spreadFormatBar, accentColor = OrakniumCyan)
        }
    }
    if (stats.fluidityTrend.points.size >= 2) {
        ChartCard(title = stringResource(id = R.string.stats_runes_fluidity_trend_title)) {
            MysticTrendLineChart(
                data = stats.fluidityTrend,
                accentColor = OrakniumEmerald,
                valueFormatter = { v ->
                    when {
                        v >= 2.5f -> flowingLabel
                        v >= 1.5f -> balancedLabel
                        else -> challengingLabel
                    }
                }
            )
        }
    }
}

@Composable
private fun MagicBallChartsBlock(stats: MagicBallAdvancedStats) {
    val locales = LocalConfiguration.current.locales
    val platformLocale = if (locales.isEmpty) Locale.ROOT else locales[0]
    ChartCard(title = stringResource(id = R.string.stats_magic_polarity_title)) {
        MysticStackedBarChart(
            data = stats.polarityBar,
            segmentColors = listOf(OrakniumEmerald, OrakniumGold, OrakniumError)
        )
    }
    if (stats.positivityTrend.points.size >= 2) {
        ChartCard(title = stringResource(id = R.string.stats_magic_positivity_trend_title)) {
            MysticTrendLineChart(
                data = stats.positivityTrend,
                accentColor = OrakniumEmerald,
                valueFormatter = { v -> String.format(platformLocale, "%.0f%%", v) }
            )
        }
    }
    if (stats.topAnswersBar.isNotEmpty()) {
        ChartCard(title = stringResource(id = R.string.stats_magic_top_answers_title)) {
            MysticHorizontalBarChart(items = stats.topAnswersBar, accentColor = OrakniumCyan)
        }
    }
}

@Composable
private fun CoinFlipChartsBlock(stats: CoinFlipAdvancedStats) {
    val locales = LocalConfiguration.current.locales
    val platformLocale = if (locales.isEmpty) Locale.ROOT else locales[0]
    ChartCard(title = stringResource(id = R.string.stats_coin_ratio_title)) {
        MysticStackedBarChart(
            data = stats.headsTailsBar,
            segmentColors = listOf(OrakniumGold, OrakniumCyan)
        )
    }
    if (stats.convergenceTrend.points.size >= 2) {
        ChartCard(title = stringResource(id = R.string.stats_coin_convergence_title)) {
            MysticTrendLineChart(
                data = stats.convergenceTrend,
                accentColor = OrakniumGold,
                valueFormatter = { v -> String.format(platformLocale, "%.1f%%", v) }
            )
        }
    }
    ChartCard(title = stringResource(id = R.string.stats_coin_streaks_title)) {
        Text(
            text = stringResource(id = R.string.stats_coin_longest_streak_fmt, stats.longestStreak),
            style = MaterialTheme.typography.labelMedium,
            color = OrakniumCyan,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        MysticHistogramChart(data = stats.streakHistogram, accentColor = OrakniumGold)
    }
}

@Composable
private fun RpsChartsBlock(stats: RpsAdvancedStats) {
    val locales = LocalConfiguration.current.locales
    val platformLocale = if (locales.isEmpty) Locale.ROOT else locales[0]
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        KpiStatBox(
            label = stringResource(id = R.string.stats_rps_kpi_balance),
            value = String.format(platformLocale, "%.0f%%", stats.balanceScorePercent),
            accent = OrakniumEmerald,
            modifier = Modifier.weight(1f)
        )
        KpiStatBox(
            label = stringResource(id = R.string.stats_kpi_favorite),
            value = stats.favoriteMove ?: "—",
            accent = OrakniumCyan,
            modifier = Modifier.weight(1f)
        )
        KpiStatBox(
            label = stringResource(id = R.string.stats_rps_kpi_streak),
            value = stats.longestStreak.toString(),
            accent = OrakniumGold,
            modifier = Modifier.weight(1f)
        )
    }
    ChartCard(title = stringResource(id = R.string.stats_rps_radar_title)) {
        MysticRadarChart(data = stats.moveRadar, accentColor = OrakniumGold)
    }
    if (stats.recentTrend.points.size >= 2) {
        ChartCard(title = stringResource(id = R.string.stats_rps_trend_title)) {
            MysticTrendLineChart(
                data = stats.recentTrend,
                accentColor = OrakniumCyan,
                valueFormatter = { v -> String.format(platformLocale, "%.0f%%", v) }
            )
        }
    }
    ChartCard(title = stringResource(id = R.string.stats_rps_distribution_title)) {
        MysticHorizontalBarChart(items = stats.moveDistributionBar, accentColor = OrakniumGold)
    }
}

@Composable
private fun DiceRollChartsBlock(stats: DiceRollAdvancedStats) {
    val locales = LocalConfiguration.current.locales
    val platformLocale = if (locales.isEmpty) Locale.ROOT else locales[0]

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            KpiStatBox(
                label = stringResource(id = R.string.stats_kpi_sessions),
                value = stats.totalSessions.toString(),
                accent = OrakniumGold,
                modifier = Modifier.weight(1f)
            )
            KpiStatBox(
                label = stringResource(id = R.string.stats_dice_kpi_total_dice),
                value = stats.totalDiceRolled.toString(),
                accent = OrakniumCyan,
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            KpiStatBox(
                label = stringResource(id = R.string.stats_dice_kpi_avg_luck),
                value = String.format(platformLocale, "%.0f%%", stats.meanLuckPercent),
                accent = OrakniumEmerald,
                modifier = Modifier.weight(1f)
            )
            KpiStatBox(
                label = stringResource(id = R.string.stats_dice_kpi_best_luck),
                value = String.format(platformLocale, "%.0f%%", stats.bestLuckPercent),
                accent = OrakniumGold,
                modifier = Modifier.weight(1f)
            )
        }
    }

    if (stats.luckTrend.points.size >= 2) {
        ChartCard(title = stringResource(id = R.string.stats_dice_luck_trend_title)) {
            MysticTrendLineChart(
                data = stats.luckTrend,
                accentColor = OrakniumEmerald,
                valueFormatter = { v -> String.format(platformLocale, "%.0f%%", v) }
            )
        }
    }

    if (stats.perSetStats.isNotEmpty()) {
        var selectedSetIndex by rememberSaveable(stats.perSetStats.size) { mutableIntStateOf(0) }
        val safeSetIndex = selectedSetIndex.coerceIn(0, stats.perSetStats.lastIndex)
        val activeSet = stats.perSetStats[safeSetIndex]

        ChartCard(title = stringResource(id = R.string.stats_dice_per_set_title)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                stats.perSetStats.forEachIndexed { idx, setDetail ->
                    val selected = idx == safeSetIndex
                    FilterChip(
                        selected = selected,
                        onClick = { selectedSetIndex = idx },
                        label = {
                            Text(
                                text = "${setDetail.setName} (${setDetail.rollCount})",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = OrakniumGold,
                            selectedLabelColor = OrakniumBackground,
                            containerColor = OrakniumSurfaceElevated.copy(alpha = 0.7f),
                            labelColor = OrakniumTextPrimary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = OrakniumGold.copy(alpha = 0.35f),
                            selectedBorderColor = OrakniumGold
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KpiStatBox(
                    label = stringResource(id = R.string.stats_dice_set_rolls),
                    value = activeSet.rollCount.toString(),
                    accent = OrakniumGold,
                    modifier = Modifier.weight(1f)
                )
                KpiStatBox(
                    label = stringResource(id = R.string.stats_dice_kpi_avg_luck),
                    value = String.format(platformLocale, "%.0f%%", activeSet.meanLuckPercent),
                    accent = OrakniumEmerald,
                    modifier = Modifier.weight(1f)
                )
                KpiStatBox(
                    label = stringResource(id = R.string.stats_dice_kpi_min),
                    value = activeSet.minSum.toString(),
                    accent = OrakniumCyan,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KpiStatBox(
                    label = stringResource(id = R.string.stats_dice_kpi_mean_vs_theo),
                    value = String.format(
                        platformLocale,
                        "%.1f / %.1f",
                        activeSet.meanSum,
                        activeSet.theoreticalMean
                    ),
                    accent = OrakniumGold,
                    modifier = Modifier.weight(1.3f)
                )
                KpiStatBox(
                    label = stringResource(id = R.string.stats_dice_kpi_median),
                    value = String.format(platformLocale, "%.1f", activeSet.medianSum),
                    accent = OrakniumEmerald,
                    modifier = Modifier.weight(0.85f)
                )
                KpiStatBox(
                    label = stringResource(id = R.string.stats_dice_kpi_max),
                    value = activeSet.maxSum.toString(),
                    accent = OrakniumGold,
                    modifier = Modifier.weight(0.85f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(id = R.string.stats_dice_histogram_title),
                style = MaterialTheme.typography.labelLarge,
                color = OrakniumTextSecondary,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            MysticHistogramChart(data = activeSet.sumHistogram, accentColor = OrakniumGold)

            if (activeSet.sumTrend.points.size >= 2) {
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = stringResource(id = R.string.stats_dice_sum_trend_title),
                    style = MaterialTheme.typography.labelLarge,
                    color = OrakniumTextSecondary,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                MysticTrendLineChart(data = activeSet.sumTrend, accentColor = OrakniumCyan)
            }
        }
    }

    if (stats.perDieTypeStats.isNotEmpty()) {
        var selectedDieSides by rememberSaveable {
            mutableIntStateOf(stats.perDieTypeStats.first().sides)
        }
        val activeDie = stats.perDieTypeStats.firstOrNull { it.sides == selectedDieSides }
            ?: stats.perDieTypeStats.first()

        ChartCard(title = stringResource(id = R.string.stats_dice_per_type_title)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                stats.perDieTypeStats.forEach { dieDetail ->
                    val selected = dieDetail.sides == activeDie.sides
                    FilterChip(
                        selected = selected,
                        onClick = { selectedDieSides = dieDetail.sides },
                        label = {
                            Text(
                                text = "D${dieDetail.sides}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = OrakniumGold,
                            selectedLabelColor = OrakniumBackground,
                            containerColor = OrakniumSurfaceElevated.copy(alpha = 0.7f),
                            labelColor = OrakniumTextPrimary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = OrakniumGold.copy(alpha = 0.35f),
                            selectedBorderColor = OrakniumGold
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KpiStatBox(
                    label = stringResource(id = R.string.stats_kpi_sessions),
                    value = activeDie.sessionsCount.toString(),
                    accent = OrakniumCyan,
                    modifier = Modifier.weight(0.9f)
                )
                KpiStatBox(
                    label = stringResource(id = R.string.stats_dice_kpi_total_dice),
                    value = activeDie.totalDiceRolled.toString(),
                    accent = OrakniumGold,
                    modifier = Modifier.weight(0.9f)
                )
                KpiStatBox(
                    label = stringResource(id = R.string.stats_dice_kpi_mean_vs_theo),
                    value = String.format(
                        platformLocale,
                        "%.2f / %.1f",
                        activeDie.observedMean,
                        activeDie.theoreticalMean
                    ),
                    accent = OrakniumEmerald,
                    modifier = Modifier.weight(1.2f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KpiStatBox(
                    label = stringResource(id = R.string.stats_dice_kpi_crits_fmt, activeDie.sides),
                    value = activeDie.maxCritCount.toString(),
                    accent = OrakniumGold,
                    modifier = Modifier.weight(1f)
                )
                KpiStatBox(
                    label = stringResource(id = R.string.stats_dice_kpi_fumbles),
                    value = activeDie.minFumbleCount.toString(),
                    accent = OrakniumError,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(id = R.string.stats_dice_face_histogram_title),
                style = MaterialTheme.typography.labelLarge,
                color = OrakniumTextSecondary
            )
            Text(
                text = stringResource(id = R.string.stats_dice_theo_dot_hint),
                style = MaterialTheme.typography.labelSmall,
                color = OrakniumCyan,
                modifier = Modifier.padding(top = 2.dp, bottom = 6.dp)
            )
            MysticHistogramChart(data = activeDie.faceHistogram, accentColor = OrakniumGold)
        }
    }

    if (stats.topSetsBar.isNotEmpty()) {
        ChartCard(title = stringResource(id = R.string.stats_dice_top_sets_title)) {
            MysticHorizontalBarChart(items = stats.topSetsBar, accentColor = OrakniumGold)
        }
    }

    if (stats.diceTypesBar.isNotEmpty()) {
        ChartCard(title = stringResource(id = R.string.stats_dice_types_title)) {
            MysticHorizontalBarChart(items = stats.diceTypesBar, accentColor = OrakniumEmerald)
        }
    }
}

@Composable
private fun PieBreakdownToggleButton(
    isExpanded: Boolean,
    itemCount: Int,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        TextButton(onClick = onToggle) {
            Text(
                text = if (isExpanded) {
                    stringResource(id = R.string.stats_hide_breakdown)
                } else {
                    stringResource(id = R.string.stats_show_breakdown_fmt, itemCount)
                },
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = OrakniumGold
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = if (isExpanded) {
                    Icons.Rounded.KeyboardArrowUp
                } else {
                    Icons.Rounded.KeyboardArrowDown
                },
                contentDescription = null,
                tint = OrakniumGold,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun ChartCard(
    title: String,
    content: @Composable () -> Unit
) {
    MysticCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 20.dp,
        contentPadding = PaddingValues(16.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = OrakniumGold,
            modifier = Modifier.padding(bottom = 10.dp)
        )
        content()
    }
}

@Composable
fun StatRow(statItem: StatItem, modifier: Modifier = Modifier, legendColor: Color? = null) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (legendColor != null) {
                Box(
                    modifier = Modifier
                        .size(11.dp)
                        .clip(CircleShape)
                        .background(legendColor)
                )
                Spacer(Modifier.width(10.dp))
            }
            Text(
                text = statItem.displayResult,
                style = MaterialTheme.typography.titleSmall,
                color = OrakniumTextPrimary,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = stringResource(R.string.stats_count_format, statItem.count),
                style = MaterialTheme.typography.bodyMedium,
                color = OrakniumTextSecondary,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
            Text(
                text = stringResource(R.string.stats_percentage_format, statItem.percentage),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = OrakniumGold
            )
        }
        HorizontalDivider(color = OrakniumGold.copy(alpha = 0.14f))
    }
}

@Preview(showBackground = true, name = "Stats - Global with Chart")
@Composable
fun GameStatsScreenPreview_GlobalWithChart() {
    val previewStats = GameStatsData(
        title = "Statistiques Globales (Aperçu)",
        totalPlays = 140,
        statItems = listOf(
            StatItem(GameType.COIN_FLIP, "HEADS", "Pile!", 30, 75.0f),
            StatItem(GameType.COIN_FLIP, "TAILS", "Face!", 10, 25.0f),
            StatItem(GameType.DICE_ROLL, "4", "4", 60, 100.0f),
            StatItem(GameType.ROCK_PAPER_SCISSORS, "ROCK", "Pierre", 20, 50f),
            StatItem(GameType.ROCK_PAPER_SCISSORS, "PAPER", "Feuille", 20, 50f)
        )
    )
    val previewGlobalShares = listOf(
        GameGlobalShareEntry(GameType.DICE_ROLL, "Lancer de Dés", 60, (60f / 140f) * 100),
        GameGlobalShareEntry(GameType.COIN_FLIP, "Pile ou Face", 40, (40f / 140f) * 100),
        GameGlobalShareEntry(GameType.ROCK_PAPER_SCISSORS, "Pierre...", 40, (40f / 140f) * 100)
    )
    DivinationAppTheme {
        AppScaffold(
            title = "Aperçu Stats avec Graph.",
            canNavigateBack = false,
            onNavigateBack = {}
        ) { paddingValues ->
            GameStatsContent(
                statsData = previewStats,
                globalGameShares = previewGlobalShares,
                specificGameType = null,
                fullHistoryForSpecificGame = emptyList(),
                scaffoldPadding = paddingValues
            )
        }
    }
}
