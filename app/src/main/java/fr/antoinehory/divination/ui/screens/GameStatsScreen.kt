package fr.antoinehory.divination.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.antoinehory.divination.R
import fr.antoinehory.divination.data.database.entity.LaunchLog
import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.data.model.displayNameResourceId
import fr.antoinehory.divination.ui.common.AppScaffold
import fr.antoinehory.divination.ui.common.FullGameHistoryList
import fr.antoinehory.divination.ui.common.charts.GameResultPieChart
import fr.antoinehory.divination.ui.common.charts.GlobalDistributionChart
import fr.antoinehory.divination.ui.common.charts.getStatItemColors
import fr.antoinehory.divination.ui.common.defaultLogResultFormatter
import fr.antoinehory.divination.ui.theme.DivinationAppTheme
import fr.antoinehory.divination.ui.theme.OrakniumBackground
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.viewmodels.GameGlobalShareEntry
import fr.antoinehory.divination.viewmodels.GameStatsData
import fr.antoinehory.divination.viewmodels.GameStatsViewModel
import fr.antoinehory.divination.viewmodels.StatItem

/**
 * Composable screen for displaying game statistics.
 */
@Composable
fun GameStatsScreen(
    onNavigateBack: () -> Unit,
    specificGameType: GameType?,
    viewModel: GameStatsViewModel = hiltViewModel()
) {
    val statsData by viewModel.statsData.collectAsStateWithLifecycle()
    val globalGameShares by viewModel.globalGameSharesData.collectAsStateWithLifecycle()
    val fullHistory by viewModel.fullHistoryLogs.collectAsStateWithLifecycle()

    AppScaffold(
        title = statsData?.title ?: stringResource(id = R.string.stats_screen_title_global_loading),
        canNavigateBack = true,
        onNavigateBack = onNavigateBack
    ) { paddingValues ->
        GameStatsContent(
            statsData = statsData,
            globalGameShares = globalGameShares,
            specificGameType = specificGameType,
            fullHistoryForSpecificGame = fullHistory,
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
    scaffoldPadding: PaddingValues = PaddingValues(0.dp)
) {
    if (statsData == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(scaffoldPadding),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    val layoutDirection = LocalLayoutDirection.current
    val contentPadding = PaddingValues(
        start = 16.dp + scaffoldPadding.calculateStartPadding(layoutDirection),
        top = scaffoldPadding.calculateTopPadding(),
        end = 16.dp + scaffoldPadding.calculateEndPadding(layoutDirection),
        bottom = 16.dp + scaffoldPadding.calculateBottomPadding()
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .consumeWindowInsets(scaffoldPadding),
        contentPadding = contentPadding
    ) {
        if (statsData.totalPlays > 0) {
            item(key = "total_plays", contentType = "header") {
                Text(
                    text = stringResource(R.string.stats_total_plays, statsData.totalPlays),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                )
            }
        }

        val chartShown = specificGameType == null && globalGameShares.isNotEmpty()
        if (chartShown) {
            item(key = "global_chart", contentType = "chart") {
                Text(
                    text = stringResource(R.string.stats_global_distribution_chart_title),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = if (statsData.totalPlays > 0) 8.dp else 16.dp, bottom = 8.dp)
                )
                GlobalDistributionChart(chartEntries = globalGameShares)
                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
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
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            if (specificGameType != null) {
                item(key = "empty_history", contentType = "history") {
                    Spacer(modifier = Modifier.height(24.dp))
                    FullGameHistoryList(
                        logs = fullHistoryForSpecificGame,
                        logResultFormatter = defaultLogResultFormatter(),
                        modifier = Modifier.heightIn(max = 300.dp)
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
                val itemColors = getStatItemColors(itemsInGroup, OrakniumGold, OrakniumBackground)
                val totalPlaysForThisGame = itemsInGroup.sumOf { it.count }
                item(key = "group_header_${gameType.name}", contentType = "group_header") {
                    Text(
                        text = stringResource(id = gameType.displayNameResourceId),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(
                            top = if (chartShown || groupIndex > 0) 16.dp else 8.dp,
                            bottom = 4.dp
                        )
                    )
                    Text(
                        text = stringResource(R.string.stats_total_plays_for_game, totalPlaysForThisGame),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        GameResultPieChart(
                            statItems = itemsInGroup,
                            modifier = Modifier.size(170.dp)
                        )
                    }
                }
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
                if (groupIndex < groupedByGame.size - 1) {
                    item(key = "group_spacer_${gameType.name}", contentType = "spacer") {
                        Spacer(Modifier.height(24.dp))
                    }
                }
            }
        } else {
            val itemColors = getStatItemColors(displayItems, OrakniumGold, OrakniumBackground)
            item(key = "pie_chart", contentType = "chart") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    GameResultPieChart(
                        statItems = displayItems,
                        modifier = Modifier.size(170.dp)
                    )
                }
            }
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

            item(key = "full_history", contentType = "history") {
                Spacer(modifier = Modifier.height(24.dp))
                FullGameHistoryList(
                    logs = fullHistoryForSpecificGame,
                    logResultFormatter = defaultLogResultFormatter(),
                    modifier = Modifier.heightIn(max = 300.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun StatRow(statItem: StatItem, modifier: Modifier = Modifier, legendColor: Color? = null) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (legendColor != null) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(legendColor)
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = statItem.displayResult,
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = stringResource(R.string.stats_count_format, statItem.count),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
            Text(
                text = stringResource(R.string.stats_percentage_format, statItem.percentage),
                style = MaterialTheme.typography.bodyMedium
            )
        }
        HorizontalDivider()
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
