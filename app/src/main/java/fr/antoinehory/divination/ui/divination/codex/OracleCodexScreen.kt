package fr.antoinehory.divination.ui.divination.codex

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.antoinehory.divination.R
import fr.antoinehory.divination.ui.common.AppScaffold
import fr.antoinehory.divination.ui.divination.conchyomancy.ObiPatternCanvas
import fr.antoinehory.divination.ui.divination.conchyomancy.OduPatternCanvas
import fr.antoinehory.divination.ui.divination.lithomancy.OrakniumStoneCanvas
import fr.antoinehory.divination.ui.divination.numerology.NumerologyNumberBadgeCanvas
import fr.antoinehory.divination.ui.divination.tarot.TarotMinorCardCanvas
import fr.antoinehory.divination.ui.divination.yijing.YiJingPolarityLinesCanvas
import fr.antoinehory.divination.ui.theme.OrakniumBackground
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumSurface
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary
import fr.antoinehory.divination.viewmodels.OracleCodexViewModel

/**
 * Modular encyclopedic Codex screen displaying all symbols/cards/stones for a divination system,
 * with live search, category filters, collapsible Lore card, and interactive meaning dialog.
 */
@Composable
fun OracleCodexScreen(
    onNavigateBack: () -> Unit,
    viewModel: OracleCodexViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val resolvedCatalog = remember(uiState.catalog) { uiState.catalog.resolveUiResources() }
    val gridState = rememberLazyGridState()
    var showLoreSheet by rememberSaveable { mutableStateOf(false) }

    val resources = LocalResources.current
    val normalizedQuery = uiState.searchQuery.trim()
    val searchableEntries = remember(resolvedCatalog, resources) {
        resolvedCatalog.entries.map { entry ->
            val name = if (entry.nameFormatArgs.isEmpty()) {
                resources.getString(entry.nameRes)
            } else {
                val args = Array<Any>(entry.nameFormatArgs.size) { idx ->
                    resources.getString(entry.nameFormatArgs[idx])
                }
                resources.getString(entry.nameRes, *args)
            }
            SearchableCodexEntry(
                entry = entry,
                name = name,
                literal = resources.getString(entry.literalRes),
                keywords = resources.getString(entry.keywordsRes),
                upright = resources.getString(entry.uprightRes)
            )
        }
    }
    val filteredEntries = remember(
        searchableEntries,
        uiState.selectedCategoryId,
        normalizedQuery
    ) {
        searchableEntries.filter { item ->
            val matchesCategory = (uiState.selectedCategoryId == null) ||
                (item.entry.categoryId == uiState.selectedCategoryId) ||
                (uiState.selectedCategoryId in item.entry.filterTags)
            if (!matchesCategory) return@filter false
            if (normalizedQuery.isEmpty()) return@filter true

            item.name.contains(normalizedQuery, ignoreCase = true) ||
                item.literal.contains(normalizedQuery, ignoreCase = true) ||
                item.keywords.contains(normalizedQuery, ignoreCase = true) ||
                item.upright.contains(normalizedQuery, ignoreCase = true) ||
                item.entry.order.toString() == normalizedQuery ||
                "#${item.entry.order}" == normalizedQuery ||
                (item.entry.phoneticBadge?.contains(normalizedQuery, ignoreCase = true) == true)
        }.map { it.entry }
    }

    val selectedEntry = remember(resolvedCatalog.entries, uiState.selectedEntryId) {
        uiState.selectedEntryId?.let { targetId ->
            resolvedCatalog.entries.firstOrNull { it.id == targetId }
        }
    }

    val screenTitle = stringResource(id = resolvedCatalog.titleRes)

    if (selectedEntry != null) {
        OracleSymbolDetailDialog(
            entry = selectedEntry,
            entries = filteredEntries,
            onEntryChanged = { viewModel.onOpenEntry(it.id) },
            onDismiss = viewModel::onDismissEntry
        )
    }

    if (showLoreSheet) {
        OracleLoreSheet(
            title = screenTitle,
            lore = resolvedCatalog.lore,
            onDismiss = { showLoreSheet = false }
        )
    }

    AppScaffold(
        title = screenTitle,
        canNavigateBack = true,
        onNavigateBack = onNavigateBack,
        actions = {
            IconButton(onClick = { showLoreSheet = true }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                    contentDescription = stringResource(id = R.string.codex_lore_sheet_desc),
                    tint = OrakniumGold
                )
            }
        }
    ) { paddingValues ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .consumeWindowInsets(paddingValues)
        ) {
            val columnCount = when {
                maxWidth >= 840.dp -> 5
                maxWidth >= 600.dp -> 4
                else -> 3
            }

            Column(modifier = Modifier.fillMaxSize()) {
                // Search bar + category filter chips
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = viewModel::onSearchQueryChange,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        placeholder = {
                            Text(
                                text = stringResource(id = R.string.codex_search_placeholder),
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
                                IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = null,
                                        tint = OrakniumTextSecondary
                                    )
                                }
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = OrakniumGold,
                            unfocusedBorderColor = OrakniumGold.copy(alpha = 0.35f),
                            focusedTextColor = OrakniumTextPrimary,
                            unfocusedTextColor = OrakniumTextPrimary,
                            cursorColor = OrakniumGold,
                            focusedContainerColor = OrakniumSurfaceElevated.copy(alpha = 0.65f),
                            unfocusedContainerColor = OrakniumSurface.copy(alpha = 0.65f)
                        )
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CodexFilterChip(
                            label = stringResource(id = R.string.codex_filter_all),
                            selected = uiState.selectedCategoryId == null,
                            onClick = { viewModel.onSelectCategory(null) }
                        )
                        resolvedCatalog.categories.forEach { category ->
                            CodexFilterChip(
                                label = stringResource(id = category.labelRes),
                                selected = uiState.selectedCategoryId == category.id,
                                onClick = { viewModel.onSelectCategory(category.id) }
                            )
                        }
                    }
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(columnCount),
                    state = gridState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item(
                        key = "lore_header",
                        contentType = "lore_card",
                        span = { GridItemSpan(maxLineSpan) }
                    ) {
                        OracleLoreCard(
                            lore = resolvedCatalog.lore,
                            expanded = uiState.isLoreExpanded,
                            onToggleExpanded = viewModel::onToggleLoreExpanded
                        )
                    }

                    if (filteredEntries.isEmpty()) {
                        item(
                            key = "empty_state",
                            contentType = "empty_state",
                            span = { GridItemSpan(maxLineSpan) }
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 36.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(id = R.string.codex_empty_results),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = OrakniumTextSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        items(
                            items = filteredEntries,
                            key = { it.id },
                            contentType = { "codex_symbol_tile" }
                        ) { entry ->
                            CodexSymbolTile(
                                entry = entry,
                                onClick = { viewModel.onOpenEntry(entry.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CodexFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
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

@Composable
private fun CodexSymbolTile(
    entry: ResolvedCodexEntry,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    val name = entry.resolveDisplayName()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        OrakniumSurfaceElevated.copy(alpha = 0.92f),
                        OrakniumSurface.copy(alpha = 0.96f)
                    )
                )
            )
            .border(BorderStroke(1.dp, OrakniumGold.copy(alpha = 0.35f)), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "#${entry.order}",
                style = MaterialTheme.typography.labelSmall,
                color = OrakniumTextSecondary
            )
            if (entry.canBeReversed) {
                Text(
                    text = "⇅",
                    style = MaterialTheme.typography.labelSmall,
                    color = OrakniumCyan
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        if (entry.lithomancyStone != null) {
            OrakniumStoneCanvas(
                stone = entry.lithomancyStone,
                modifier = Modifier.size(42.dp)
            )
        } else if (entry.obiFigure != null) {
            ObiPatternCanvas(
                figure = entry.obiFigure,
                modifier = Modifier.size(42.dp)
            )
        } else if (entry.oduSign != null) {
            OduPatternCanvas(
                odu = entry.oduSign,
                modifier = Modifier.size(42.dp)
            )
        } else if (entry.yijingLines != null) {
            YiJingPolarityLinesCanvas(
                linesYang = entry.yijingLines,
                accentColor = OrakniumGold,
                modifier = Modifier.size(width = 40.dp, height = 40.dp)
            )
        } else if (entry.numerologyBadge != null) {
            NumerologyNumberBadgeCanvas(
                label = entry.numerologyBadge,
                accentColor = if (entry.numerologyIsMasterOrKarmic) OrakniumCyan else OrakniumGold,
                isMasterOrKarmic = entry.numerologyIsMasterOrKarmic,
                modifier = Modifier.size(44.dp)
            )
        } else if (entry.tarotMinorSuit != null && entry.tarotMinorRank != null) {
            TarotMinorCardCanvas(
                suit = entry.tarotMinorSuit,
                rank = entry.tarotMinorRank,
                accentColor = OrakniumGold,
                modifier = Modifier.size(width = 34.dp, height = 52.dp)
            )
        } else {
            Icon(
                painter = painterResource(id = entry.drawableRes),
                contentDescription = name,
                tint = if (entry.useOriginalColors) Color.Unspecified else OrakniumGold,
                modifier = if (entry.tarotMajorArcana != null) {
                    Modifier.size(width = 34.dp, height = 52.dp)
                } else {
                    Modifier.size(40.dp)
                }
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = name,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = OrakniumTextPrimary,
            maxLines = 2,
            minLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )

        entry.phoneticBadge?.let { phonetic ->
            Text(
                text = phonetic,
                style = MaterialTheme.typography.labelSmall,
                color = OrakniumGold.copy(alpha = 0.85f),
                maxLines = 1
            )
        }
    }
}

private data class SearchableCodexEntry(
    val entry: ResolvedCodexEntry,
    val name: String,
    val literal: String,
    val keywords: String,
    val upright: String
)
