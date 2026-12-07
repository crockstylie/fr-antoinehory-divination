package fr.antoinehory.divination.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.antoinehory.divination.R
import fr.antoinehory.divination.data.database.entity.DivinationReadingEntity
import fr.antoinehory.divination.data.database.entity.DrawnItemsJsonCodec
import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.data.model.displayNameResourceId
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalFace
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalSpreadType
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalTables
import fr.antoinehory.divination.ui.divination.astrology.AstroReadingCodec
import fr.antoinehory.divination.domain.divination.astrology.AstrologyMode
import fr.antoinehory.divination.domain.divination.astrology.ZodiacSign
import fr.antoinehory.divination.domain.divination.charms.CharmSpreadType
import fr.antoinehory.divination.domain.divination.charms.CharmSymbol
import fr.antoinehory.divination.domain.divination.conchyomancy.ConchyomancySpreadType
import fr.antoinehory.divination.domain.divination.conchyomancy.ObiFigure
import fr.antoinehory.divination.domain.divination.conchyomancy.OduSign
import fr.antoinehory.divination.domain.divination.conchyomancy.ShellSymbol
import fr.antoinehory.divination.domain.divination.kaucim.KauCimLots
import fr.antoinehory.divination.domain.divination.kaucim.KauCimSpreadType
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancySpreadType
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancyStone
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.numerology.NumerologyMode
import fr.antoinehory.divination.domain.divination.numerology.NumerologyNumber
import fr.antoinehory.divination.domain.divination.numerology.NumerologyReadingCodec
import fr.antoinehory.divination.domain.divination.runes.Rune
import fr.antoinehory.divination.domain.divination.runes.RuneSpreadType
import fr.antoinehory.divination.domain.divination.tarot.TarotCard
import fr.antoinehory.divination.domain.divination.tarot.TarotSpreadType
import fr.antoinehory.divination.domain.divination.yijing.YiJingHexagram
import fr.antoinehory.divination.domain.divination.yijing.YiJingLineSymbol
import fr.antoinehory.divination.domain.divination.yijing.YiJingSpreadType
import fr.antoinehory.divination.ui.common.AppScaffold
import fr.antoinehory.divination.ui.common.MysticCard
import fr.antoinehory.divination.ui.divination.astragalomancy.astragalTitleRes
import fr.antoinehory.divination.ui.divination.astragalomancy.resBundle as astragalResBundle
import fr.antoinehory.divination.ui.divination.astrology.modeTitleRes as astroModeTitleRes
import fr.antoinehory.divination.ui.divination.astrology.titleRes as astroSignTitleRes
import fr.antoinehory.divination.ui.divination.charms.nameRes as charmNameRes
import fr.antoinehory.divination.ui.divination.charms.titleRes as charmTitleRes
import fr.antoinehory.divination.ui.divination.conchyomancy.conchyTitleRes
import fr.antoinehory.divination.ui.divination.conchyomancy.obiNameRes
import fr.antoinehory.divination.ui.divination.conchyomancy.oduNameRes
import fr.antoinehory.divination.ui.divination.conchyomancy.shellNameRes
import fr.antoinehory.divination.ui.divination.kaucim.kauCimTitleRes
import fr.antoinehory.divination.ui.divination.kaucim.resBundle as kauCimResBundle
import fr.antoinehory.divination.ui.divination.lithomancy.nameRes as lithoStoneNameRes
import fr.antoinehory.divination.ui.divination.lithomancy.titleRes as lithoTitleRes
import fr.antoinehory.divination.ui.divination.numerology.modeTitleRes as numModeTitleRes
import fr.antoinehory.divination.ui.divination.numerology.titleRes as numTitleRes
import fr.antoinehory.divination.ui.divination.runes.nameRes as runeNameRes
import fr.antoinehory.divination.ui.divination.runes.titleRes as runeTitleRes
import fr.antoinehory.divination.ui.divination.tarot.nameRes as tarotNameRes
import fr.antoinehory.divination.ui.divination.tarot.titleRes as tarotTitleRes
import fr.antoinehory.divination.ui.divination.yijing.nameRes as yiJingNameRes
import fr.antoinehory.divination.ui.divination.yijing.titleRes as yiJingTitleRes
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumError
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumSurface
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary
import fr.antoinehory.divination.viewmodels.OracleJournalViewModel
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Unified, paginated Oracle Journal displaying all saved divination readings across all 10 systems,
 * with system filter chips, favorites filter, full-text search, favorite toggling, deletion,
 * and direct interactive replay in each module's native screen (Lot R1.2).
 */
@Composable
fun OracleJournalScreen(
    onNavigateBack: () -> Unit,
    onOpenReading: (DivinationSystem, Long) -> Unit,
    journalViewModel: OracleJournalViewModel = hiltViewModel()
) {
    val uiState by journalViewModel.uiState.collectAsStateWithLifecycle()

    LifecycleResumeEffect(journalViewModel) {
        journalViewModel.refresh()
        onPauseOrDispose { }
    }

    if (uiState.pendingDeleteReading != null) {
        AlertDialog(
            onDismissRequest = journalViewModel::dismissDeleteDialog,
            containerColor = OrakniumSurface,
            titleContentColor = OrakniumGold,
            textContentColor = OrakniumTextPrimary,
            title = {
                Text(
                    text = stringResource(id = R.string.journal_delete_dialog_title),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(text = stringResource(id = R.string.journal_delete_dialog_message))
            },
            confirmButton = {
                TextButton(
                    onClick = journalViewModel::confirmDeleteReading,
                    colors = ButtonDefaults.textButtonColors(contentColor = OrakniumError)
                ) {
                    Text(
                        text = stringResource(id = R.string.journal_delete_confirm),
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = journalViewModel::dismissDeleteDialog) {
                    Text(
                        text = stringResource(id = android.R.string.cancel),
                        color = OrakniumTextSecondary
                    )
                }
            }
        )
    }

    val locales = LocalConfiguration.current.locales
    val locale = if (locales.isEmpty) Locale.ROOT else locales[0]
    val dateFormatter = remember(locale) {
        SimpleDateFormat("dd/MM/yyyy HH:mm", locale)
    }
    val gridState = rememberLazyGridState()
    val shouldLoadMore by remember(uiState.hasMore, uiState.isLoadingMore, uiState.readings.size) {
        derivedStateOf {
            if (!uiState.hasMore || uiState.isLoadingMore) return@derivedStateOf false
            val lastVisible = gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: return@derivedStateOf false
            lastVisible >= uiState.readings.lastIndex - 3
        }
    }
    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore) {
            journalViewModel.loadMore()
        }
    }

    AppScaffold(
        title = stringResource(id = R.string.journal_screen_title),
        canNavigateBack = true,
        onNavigateBack = onNavigateBack
    ) { paddingValues ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .consumeWindowInsets(paddingValues),
            contentAlignment = Alignment.TopCenter
        ) {
            val columns = if (maxWidth >= 680.dp) 2 else 1
            Column(
                modifier = Modifier
                    .widthIn(max = 1040.dp)
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = journalViewModel::updateSearchQuery,
                    placeholder = {
                        Text(
                            text = stringResource(id = R.string.journal_search_placeholder),
                            style = MaterialTheme.typography.bodySmall,
                            color = OrakniumTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                            tint = OrakniumGold
                        )
                    },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { journalViewModel.updateSearchQuery("") }) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = stringResource(id = R.string.menu_search_clear_desc),
                                    tint = OrakniumTextSecondary
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = OrakniumGold,
                        unfocusedBorderColor = OrakniumGold.copy(alpha = 0.35f),
                        focusedContainerColor = OrakniumSurfaceElevated.copy(alpha = 0.72f),
                        unfocusedContainerColor = OrakniumSurface.copy(alpha = 0.72f),
                        focusedTextColor = OrakniumTextPrimary,
                        unfocusedTextColor = OrakniumTextPrimary,
                        cursorColor = OrakniumGold
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item(key = "filter_all") {
                        val selected = uiState.selectedSystem == null
                        FilterChip(
                            selected = selected,
                            onClick = { journalViewModel.selectSystem(null) },
                            label = {
                                Text(
                                    text = stringResource(id = R.string.journal_filter_all),
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = journalChipColors(),
                            border = journalChipBorder(selected)
                        )
                    }
                    item(key = "filter_favorites") {
                        FilterChip(
                            selected = uiState.favoritesOnly,
                            onClick = journalViewModel::toggleFavoritesOnly,
                            leadingIcon = {
                                Icon(
                                    imageVector = if (uiState.favoritesOnly) Icons.Outlined.Star else Icons.Outlined.StarOutline,
                                    contentDescription = null,
                                    tint = OrakniumGold,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = stringResource(id = R.string.journal_filter_favorites),
                                    fontWeight = if (uiState.favoritesOnly) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = journalChipColors(),
                            border = journalChipBorder(uiState.favoritesOnly)
                        )
                    }
                    items(
                        items = DivinationSystem.entries,
                        key = { it.name },
                        contentType = { "filter_chip" }
                    ) { system ->
                        val selected = uiState.selectedSystem == system
                        FilterChip(
                            selected = selected,
                            onClick = { journalViewModel.selectSystem(system) },
                            label = {
                                Text(
                                    text = stringResource(id = system.toGameType().displayNameResourceId),
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = journalChipColors(),
                            border = journalChipBorder(selected)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = stringResource(
                            id = R.string.journal_count_fmt,
                            uiState.readings.size,
                            uiState.totalMatchingCount
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = OrakniumTextSecondary
                    )
                }

                when {
                    uiState.isLoading && uiState.readings.isEmpty() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = OrakniumGold)
                        }
                    }

                    uiState.readings.isEmpty() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            MysticCard(
                                modifier = Modifier.fillMaxWidth(),
                                cornerRadius = 20.dp,
                                borderColor = OrakniumGold.copy(alpha = 0.28f),
                                contentPadding = PaddingValues(24.dp)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.AutoStories,
                                        contentDescription = null,
                                        tint = OrakniumGold,
                                        modifier = Modifier.size(38.dp)
                                    )
                                    Text(
                                        text = stringResource(id = R.string.journal_empty_title),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = OrakniumGold,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = stringResource(id = R.string.journal_empty_message),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = OrakniumTextSecondary,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

                    else -> {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(columns),
                            state = gridState,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 16.dp)
                        ) {
                            items(
                                items = uiState.readings,
                                key = { it.id },
                                contentType = { "journal_entry" }
                            ) { entity ->
                                val system = runCatching {
                                    DivinationSystem.valueOf(entity.systemType)
                                }.getOrNull()
                                val formattedDate = remember(entity.id, entity.timestamp, dateFormatter) {
                                    dateFormatter.format(entity.timestamp)
                                }
                                JournalReadingCard(
                                    entity = entity,
                                    system = system,
                                    formattedDate = formattedDate,
                                    onOpen = {
                                        if (system != null) {
                                            onOpenReading(system, entity.id)
                                        }
                                    },
                                    onToggleFavorite = { journalViewModel.toggleFavorite(entity) },
                                    onRequestDelete = { journalViewModel.requestDeleteReading(entity) }
                                )
                            }

                            if (uiState.hasMore || uiState.isLoadingMore) {
                                item(
                                    key = "journal_load_more",
                                    contentType = "footer",
                                    span = { GridItemSpan(maxLineSpan) }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (uiState.isLoadingMore) {
                                            CircularProgressIndicator(
                                                color = OrakniumGold,
                                                strokeWidth = 2.dp,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        } else {
                                            TextButton(onClick = journalViewModel::loadMore) {
                                                Text(
                                                    text = stringResource(id = R.string.journal_load_more),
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
        }
    }
}

@Composable
private fun JournalReadingCard(
    entity: DivinationReadingEntity,
    system: DivinationSystem?,
    formattedDate: String,
    onOpen: () -> Unit,
    onToggleFavorite: () -> Unit,
    onRequestDelete: () -> Unit
) {
    val summary = formatJournalReadingSummary(entity = entity, system = system)
    val shape = RoundedCornerShape(18.dp)

    MysticCard(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(enabled = system != null, onClick = onOpen),
        cornerRadius = 18.dp,
        borderColor = if (entity.isFavorite) {
            OrakniumGold.copy(alpha = 0.62f)
        } else {
            OrakniumGold.copy(alpha = 0.28f)
        },
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (system != null) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = OrakniumGold.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, OrakniumGold.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = stringResource(id = system.toGameType().displayNameResourceId),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = OrakniumGold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
            }

            Text(
                text = summary.spreadTitle,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = OrakniumCyan,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            IconButton(
                onClick = onToggleFavorite
            ) {
                Icon(
                    imageVector = if (entity.isFavorite) Icons.Outlined.Star else Icons.Outlined.StarOutline,
                    contentDescription = stringResource(id = R.string.grimoire_favorite_toggle_desc),
                    tint = if (entity.isFavorite) OrakniumGold else OrakniumTextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(
                onClick = onRequestDelete
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = stringResource(id = R.string.journal_delete_desc),
                    tint = OrakniumTextSecondary,
                    modifier = Modifier.size(19.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = formattedDate,
                style = MaterialTheme.typography.labelSmall,
                color = OrakniumTextSecondary
            )
            if (entity.seedHex.isNotBlank() && entity.seedHex != "OFFLINE") {
                Text(
                    text = if (entity.seedHex.startsWith("#")) entity.seedHex else "#${entity.seedHex}",
                    style = MaterialTheme.typography.labelSmall,
                    color = OrakniumTextSecondary
                )
            }
        }

        if (entity.questionText.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(id = R.string.journal_question_prefix_fmt, entity.questionText),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = OrakniumGold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (summary.itemsSummary.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = summary.itemsSummary,
                style = MaterialTheme.typography.bodyMedium,
                color = OrakniumTextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (entity.personalNote.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = entity.personalNote,
                style = MaterialTheme.typography.bodySmall,
                color = OrakniumTextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(id = R.string.journal_open_reading_cta),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = OrakniumGold
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = OrakniumGold,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

private data class JournalReadingSummary(
    val spreadTitle: String,
    val itemsSummary: String
)

@Composable
private fun formatJournalReadingSummary(
    entity: DivinationReadingEntity,
    system: DivinationSystem?
): JournalReadingSummary {
    val resources = LocalResources.current
    val records = remember(entity.id, entity.drawnItemsJson) {
        DrawnItemsJsonCodec.decode(entity.drawnItemsJson).sortedBy { it.slotIndex }
    }

    return when (system) {
        DivinationSystem.RUNES -> {
            val spread = RuneSpreadType.fromId(entity.spreadId)
            val spreadTitle = spread?.let { resources.getString(it.runeTitleRes) } ?: entity.spreadId
            val summary = records.mapNotNull { rec ->
                val rune = Rune.fromId(rec.symbolId) ?: return@mapNotNull null
                val name = resources.getString(rune.runeNameRes)
                if (rec.isReversed) "$name ↓" else name
            }.joinToString(", ")
            JournalReadingSummary(spreadTitle, summary.ifBlank { entity.dominantGroup })
        }

        DivinationSystem.TAROT -> {
            val spread = TarotSpreadType.fromId(entity.spreadId)
            val spreadTitle = spread?.let { resources.getString(it.tarotTitleRes) } ?: entity.spreadId
            val summary = records.mapNotNull { rec ->
                val card = TarotCard.fromId(rec.symbolId) ?: return@mapNotNull null
                val name = when (card) {
                    is TarotCard.Major -> resources.getString(card.arcana.tarotNameRes)
                    is TarotCard.Minor -> resources.getString(
                        R.string.tarot_minor_card_name_fmt,
                        resources.getString(card.rank.tarotNameRes),
                        resources.getString(card.suit.tarotNameRes)
                    )
                }
                if (rec.isReversed) "$name ↓" else name
            }.joinToString(", ")
            JournalReadingSummary(spreadTitle, summary.ifBlank { entity.dominantGroup })
        }

        DivinationSystem.YIJING -> {
            val spread = YiJingSpreadType.fromId(entity.spreadId)
            val spreadTitle = spread?.let { resources.getString(it.yiJingTitleRes) } ?: entity.spreadId
            val lineValues = records.mapNotNull { YiJingLineSymbol.fromId(it.symbolId)?.value }
            val summary = if (lineValues.size == 6) {
                val initHex = YiJingHexagram.fromSixLines(lineValues.map { it.isYang })
                val mutHex = if (lineValues.any { it.isMutant }) {
                    YiJingHexagram.fromSixLines(lineValues.map { it.transformedIsYang })
                } else {
                    null
                }
                if (mutHex != null && mutHex.number != initHex.number) {
                    "#${initHex.number} ${resources.getString(initHex.yiJingNameRes)} → #${mutHex.number} ${resources.getString(mutHex.yiJingNameRes)}"
                } else {
                    "#${initHex.number} ${resources.getString(initHex.yiJingNameRes)}"
                }
            } else {
                entity.dominantGroup
            }
            JournalReadingSummary(spreadTitle, summary)
        }

        DivinationSystem.LITHOMANCY -> {
            val spread = LithomancySpreadType.fromId(entity.spreadId)
            val spreadTitle = spread?.let { resources.getString(it.lithoTitleRes) } ?: entity.spreadId
            val stones = records.mapNotNull { LithomancyStone.fromId(it.symbolId) }
            val summary = stones.take(4).joinToString(" • ") {
                resources.getString(it.lithoStoneNameRes)
            } + if (stones.size > 4) " (+${stones.size - 4})" else ""
            JournalReadingSummary(spreadTitle, summary.ifBlank { entity.dominantGroup })
        }

        DivinationSystem.CHARM_CASTING -> {
            val spread = CharmSpreadType.fromId(entity.spreadId)
            val spreadTitle = spread?.let { resources.getString(it.charmTitleRes) } ?: entity.spreadId
            val charms = records
                .mapNotNull { rec -> CharmSymbol.fromId(rec.symbolId)?.let { it to rec.isReversed } }
                .filterNot { it.first.isSignifier }
                .ifEmpty {
                    records.mapNotNull { rec -> CharmSymbol.fromId(rec.symbolId)?.let { it to rec.isReversed } }
                }
            val summary = charms.take(4).joinToString(" • ") { (charm, faceDown) ->
                val name = resources.getString(charm.charmNameRes)
                if (faceDown) "$name ↓" else name
            } + if (charms.size > 4) " (+${charms.size - 4})" else ""
            JournalReadingSummary(spreadTitle, summary.ifBlank { entity.dominantGroup })
        }

        DivinationSystem.CONCHYOMANCY -> {
            val spread = ConchyomancySpreadType.fromId(entity.spreadId)
            val spreadTitle = spread?.let { resources.getString(it.conchyTitleRes) } ?: entity.spreadId
            val summary = when (spread) {
                ConchyomancySpreadType.CONCHY_OBI_FOUR -> {
                    val open = records.take(4).count { !it.isReversed }
                    resources.getString(ObiFigure.fromOpenCount(open).obiNameRes)
                }
                ConchyomancySpreadType.CONCHY_CROSS_EIGHT -> {
                    val open = records.count { !it.isReversed }
                    resources.getString(R.string.conchy_cowrie_count_fmt, open, (records.size - open).coerceAtLeast(0))
                }
                ConchyomancySpreadType.CONCHY_ODU_SIXTEEN -> {
                    val open = records.take(16).count { !it.isReversed }
                    val odu = OduSign.fromOpenCount(open)
                    "${resources.getString(odu.oduNameRes)} (${odu.openCount}/16)"
                }
                ConchyomancySpreadType.CONCHY_SHELL_PICK -> {
                    records.mapNotNull { ShellSymbol.fromId(it.symbolId) }
                        .joinToString(" • ") { resources.getString(it.shellNameRes) }
                }
                null -> entity.dominantGroup
            }
            JournalReadingSummary(spreadTitle, summary.ifBlank { entity.dominantGroup })
        }

        DivinationSystem.ASTRAGALOMANCY -> {
            val spread = AstragalSpreadType.fromId(entity.spreadId)
            val spreadTitle = spread?.let { resources.getString(it.astragalTitleRes) } ?: entity.spreadId
            val faces = records.mapNotNull { AstragalFace.fromId(it.symbolId) }
            val sortedFaces = faces.sortedBy { it.value }
            val summary = when (spread) {
                AstragalSpreadType.BOURA_4 -> if (sortedFaces.size == 4) {
                    resources.getString(AstragalTables.lookupBoura(sortedFaces).astragalResBundle.titleRes)
                } else entity.dominantGroup
                AstragalSpreadType.ASIA_MINOR_5 -> if (sortedFaces.size == 5) {
                    resources.getString(AstragalTables.lookupAsiaMinor(sortedFaces).astragalResBundle.titleRes)
                } else entity.dominantGroup
                AstragalSpreadType.ALPHABET_24 -> if (faces.size == 4) {
                    resources.getString(AstragalTables.lookupGreekLetter(faces).astragalResBundle.nameRes)
                } else entity.dominantGroup
                null -> entity.dominantGroup
            }
            JournalReadingSummary(spreadTitle, summary)
        }

        DivinationSystem.KAU_CIM -> {
            val spread = KauCimSpreadType.fromId(entity.spreadId)
            val spreadTitle = spread?.let { resources.getString(it.kauCimTitleRes) } ?: entity.spreadId
            val lot = records.firstOrNull()?.let { KauCimLots.fromId(it.symbolId) }
            val summary = if (lot != null) {
                "#${lot.number} (${lot.grade.chineseBadge}) · ${resources.getString(lot.kauCimResBundle.titleRes)}"
            } else {
                entity.dominantGroup
            }
            JournalReadingSummary(spreadTitle, summary)
        }

        DivinationSystem.ASTROLOGY -> {
            val mode = AstrologyMode.fromId(entity.spreadId)
            val spreadTitle = mode?.let { resources.getString(it.astroModeTitleRes) } ?: entity.spreadId
            val firstRecord = records.firstOrNull()
            val payload = AstroReadingCodec.decodeZoneMeta(firstRecord?.zone)
            val sign = firstRecord?.let { ZodiacSign.fromId(it.symbolId) }
            val summary = buildString {
                payload?.primaryProfile?.displayName?.let { append(it) }
                payload?.secondaryProfile?.displayName?.let { append(" × ").append(it) }
                if (sign != null) {
                    if (isNotEmpty()) append(" • ")
                    append(sign.glyph).append(' ').append(resources.getString(sign.astroSignTitleRes))
                }
            }.ifBlank { entity.dominantGroup }
            JournalReadingSummary(spreadTitle, summary)
        }

        DivinationSystem.NUMEROLOGY -> {
            val payload = NumerologyReadingCodec.decodeRecords(records)
            val mode = payload?.mode ?: NumerologyMode.fromId(entity.spreadId)
            val spreadTitle = mode?.let { resources.getString(it.numModeTitleRes) } ?: entity.spreadId
            val highlightNum = records.firstOrNull()?.let { NumerologyNumber.fromId(it.symbolId) }
            val summary = buildString {
                when (mode) {
                    NumerologyMode.COMPATIBILITY -> {
                        payload?.primaryInput?.displayName?.let { append(it) }
                        payload?.secondaryInput?.displayName?.let { append(" × ").append(it) }
                    }
                    NumerologyMode.WORD_VIBRATION -> {
                        payload?.wordInput?.takeIf { it.isNotBlank() }?.let { append(it) }
                    }
                    else -> {
                        payload?.primaryInput?.displayName?.let { append(it) }
                    }
                }
                if (highlightNum != null) {
                    if (isNotEmpty()) append(" • ")
                    append(resources.getString(highlightNum.numTitleRes))
                }
            }.ifBlank { entity.dominantGroup }
            JournalReadingSummary(spreadTitle, summary)
        }

        null -> JournalReadingSummary(entity.spreadId, entity.dominantGroup)
    }
}

private fun DivinationSystem.toGameType(): GameType = when (this) {
    DivinationSystem.RUNES -> GameType.RUNES
    DivinationSystem.TAROT -> GameType.TAROT
    DivinationSystem.YIJING -> GameType.YIJING
    DivinationSystem.LITHOMANCY -> GameType.LITHOMANCY
    DivinationSystem.CHARM_CASTING -> GameType.CHARM_CASTING
    DivinationSystem.CONCHYOMANCY -> GameType.CONCHYOMANCY
    DivinationSystem.ASTRAGALOMANCY -> GameType.ASTRAGALOMANCY
    DivinationSystem.KAU_CIM -> GameType.KAU_CIM
    DivinationSystem.ASTROLOGY -> GameType.ASTROLOGY
    DivinationSystem.NUMEROLOGY -> GameType.NUMEROLOGY
}

@Composable
private fun journalChipColors() = FilterChipDefaults.filterChipColors(
    containerColor = OrakniumSurface.copy(alpha = 0.78f),
    labelColor = OrakniumTextSecondary,
    selectedContainerColor = OrakniumGold.copy(alpha = 0.22f),
    selectedLabelColor = OrakniumGold
)

@Composable
private fun journalChipBorder(selected: Boolean) = FilterChipDefaults.filterChipBorder(
    enabled = true,
    selected = selected,
    borderColor = OrakniumGold.copy(alpha = 0.25f),
    selectedBorderColor = OrakniumGold.copy(alpha = 0.75f)
)
