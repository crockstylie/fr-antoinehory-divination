package fr.antoinehory.divination.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import fr.antoinehory.divination.ui.common.MysticCard
import fr.antoinehory.divination.ui.common.charts.GameResultPieChart
import fr.antoinehory.divination.ui.common.charts.GlobalDistributionChart
import fr.antoinehory.divination.ui.common.charts.getStatItemColors
import fr.antoinehory.divination.ui.common.defaultLogResultFormatter
import fr.antoinehory.divination.ui.theme.DivinationAppTheme
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary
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

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .consumeWindowInsets(scaffoldPadding),
        contentPadding = contentPadding
    ) {
        if (statsData.totalPlays > 0) {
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
                        .padding(bottom = 16.dp),
                    cornerRadius = 20.dp,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Text(
                        text = stringResource(R.string.stats_global_distribution_chart_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = OrakniumGold,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    GlobalDistributionChart(chartEntries = globalGameShares)
                }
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
                Spacer(modifier = Modifier.height(18.dp))
                FullGameHistoryList(
                    logs = fullHistoryForSpecificGame,
                    logResultFormatter = defaultLogResultFormatter(),
                    modifier = Modifier.heightIn(max = 320.dp)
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
