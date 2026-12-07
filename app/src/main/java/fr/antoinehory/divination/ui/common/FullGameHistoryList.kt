package fr.antoinehory.divination.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.data.database.entity.LaunchLog
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Displays a paginated scrollable list of game history logs inside a MysticCard container.
 */
@Composable
fun FullGameHistoryList(
    logs: List<LaunchLog>,
    logResultFormatter: LogResultFormatter,
    modifier: Modifier = Modifier,
    totalCount: Int = logs.size,
    hasMore: Boolean = false,
    isLoadingMore: Boolean = false,
    onLoadMore: () -> Unit = {}
) {
    if (logs.isEmpty()) {
        Text(
            text = stringResource(id = R.string.stats_no_history_available),
            style = MaterialTheme.typography.bodyMedium,
            color = OrakniumTextSecondary,
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        return
    }

    val locales = LocalConfiguration.current.locales
    val locale = if (locales.isEmpty) Locale.ROOT else locales[0]
    val dateFormatter = remember(locale) {
        SimpleDateFormat("dd/MM/yyyy HH:mm", locale)
    }
    val listState = rememberLazyListState()
    val shouldLoadMore by remember(hasMore, isLoadingMore, logs.size) {
        derivedStateOf {
            if (!hasMore || isLoadingMore) return@derivedStateOf false
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: return@derivedStateOf false
            lastVisible >= logs.lastIndex - 3
        }
    }
    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore) {
            onLoadMore()
        }
    }

    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp, top = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(id = R.string.stats_full_history_title),
                style = MaterialTheme.typography.titleMedium,
                color = OrakniumGold,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = stringResource(id = R.string.stats_history_count_fmt, logs.size, totalCount),
                style = MaterialTheme.typography.labelMedium,
                color = OrakniumTextSecondary
            )
        }
        MysticCard(
            cornerRadius = 16.dp,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxWidth()
            ) {
                items(
                    items = logs,
                    key = { it.id },
                    contentType = { "history_row" }
                ) { log ->
                    val formattedDate = remember(log.id, log.timestamp, dateFormatter) {
                        dateFormatter.format(log.timestamp)
                    }
                    val formattedResult = logResultFormatter.format(log.result, log.gameType)

                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = formattedDate,
                                style = MaterialTheme.typography.bodySmall,
                                color = OrakniumTextSecondary,
                                modifier = Modifier.weight(0.42f)
                            )
                            Text(
                                text = formattedResult,
                                style = MaterialTheme.typography.bodyMedium,
                                color = OrakniumTextPrimary,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier
                                    .weight(0.58f)
                                    .padding(start = 8.dp),
                                textAlign = TextAlign.End
                            )
                        }
                        HorizontalDivider(color = OrakniumGold.copy(alpha = 0.14f))
                    }
                }
                if (hasMore || isLoadingMore) {
                    item(key = "load_more_footer", contentType = "footer") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isLoadingMore) {
                                CircularProgressIndicator(
                                    color = OrakniumGold,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(22.dp)
                                )
                            } else {
                                TextButton(onClick = onLoadMore) {
                                    Text(
                                        text = stringResource(id = R.string.stats_history_load_more),
                                        color = OrakniumGold,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
