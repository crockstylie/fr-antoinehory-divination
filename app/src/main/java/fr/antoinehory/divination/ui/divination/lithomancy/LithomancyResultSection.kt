package fr.antoinehory.divination.ui.divination.lithomancy

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancyEvaluation
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancyStone
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancyYesNoVerdict
import fr.antoinehory.divination.domain.divination.model.FluidityLevel
import fr.antoinehory.divination.domain.divination.spatial.CastObjectItem
import fr.antoinehory.divination.domain.divination.spatial.MatZone
import fr.antoinehory.divination.domain.model.EntropySnapshot
import fr.antoinehory.divination.ui.common.EntropyBadgeChip
import fr.antoinehory.divination.ui.common.MysticCard
import fr.antoinehory.divination.ui.divination.runes.fluidityLabelRes
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumEmerald
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary

/**
 * Spatial board & Yes/No verdict header displayed in the left/top column of the completed reading.
 */
@Composable
fun LithomancyBoardSection(
    evaluation: LithomancyEvaluation,
    selectedStoneId: String?,
    onSelectStone: (LithomancyStone) -> Unit,
    onInspectStone: (LithomancyStone) -> Unit,
    modifier: Modifier = Modifier,
    animateCast: Boolean = false
) {
    val matOutcome = evaluation.matOutcome
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        evaluation.yesNoVerdict?.let { verdict ->
            val sunRadius = matOutcome?.items
                ?.firstOrNull { it.symbol == LithomancyStone.SUN_TIGER_EYE }?.radius ?: 0f
            val saturnRadius = matOutcome?.items
                ?.firstOrNull { it.symbol == LithomancyStone.SATURN_OBSIDIAN }?.radius ?: 0f
            val verdictColor = when (verdict) {
                LithomancyYesNoVerdict.YES -> OrakniumEmerald
                LithomancyYesNoVerdict.NUANCED -> OrakniumGold
                LithomancyYesNoVerdict.NO -> OrakniumCyan
            }
            MysticCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                borderColor = verdictColor.copy(alpha = 0.7f),
                contentPadding = PaddingValues(16.dp)
            ) {
                Text(
                    text = stringResource(id = verdict.labelRes),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = verdictColor,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(
                        id = R.string.lithomancy_yesno_distance_fmt,
                        sunRadius,
                        saturnRadius
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = OrakniumTextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (matOutcome != null) {
            LithomancyMatCanvas(
                outcome = matOutcome,
                selectedStoneId = selectedStoneId,
                onSelectStone = onSelectStone,
                animateCast = animateCast
            )

            val selectedItem = matOutcome.items.firstOrNull { it.symbol.id == selectedStoneId }
                ?: matOutcome.items.firstOrNull()
            if (selectedItem != null) {
                SelectedMatStoneCard(
                    item = selectedItem,
                    onInspectStone = { onInspectStone(selectedItem.symbol) }
                )
            }
        } else {
            BagStonesLineBoard(
                evaluation = evaluation,
                selectedStoneId = selectedStoneId,
                onSelectStone = onSelectStone,
                onInspectStone = onInspectStone
            )
        }
    }
}

@Composable
private fun SelectedMatStoneCard(
    item: CastObjectItem<LithomancyStone>,
    onInspectStone: () -> Unit
) {
    val isShadow = item.zone == MatZone.PERIPHERY || item.zone == MatZone.OUTSIDE
    val accent = if (isShadow) OrakniumCyan else OrakniumGold
    val stoneName = stringResource(id = item.symbol.nameRes)

    MysticCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 18.dp,
        borderColor = accent.copy(alpha = 0.6f),
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OrakniumStoneCanvas(
                stone = item.symbol,
                isShadowZone = isShadow,
                isSelected = true,
                modifier = Modifier.size(48.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stoneName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumTextPrimary
                )
                Text(
                    text = stringResource(id = item.symbol.themeRes),
                    style = MaterialTheme.typography.labelMedium,
                    color = accent
                )
            }
            IconButton(onClick = onInspectStone) {
                Icon(
                    imageVector = Icons.Outlined.AutoStories,
                    contentDescription = stringResource(
                        id = R.string.lithomancy_inspect_stone_desc,
                        stoneName
                    ),
                    tint = accent
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(
                shape = RoundedCornerShape(50),
                color = OrakniumSurfaceElevated,
                border = BorderStroke(1.dp, accent.copy(alpha = 0.5f))
            ) {
                Text(
                    text = stringResource(id = item.zone.labelRes),
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            item.clusterId?.let { cid ->
                Surface(
                    shape = RoundedCornerShape(50),
                    color = OrakniumSurfaceElevated,
                    border = BorderStroke(1.dp, OrakniumCyan.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = stringResource(id = R.string.lithomancy_cluster_badge_fmt, cid),
                        style = MaterialTheme.typography.labelSmall,
                        color = OrakniumCyan,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(
                id = if (isShadow) item.symbol.shadowRes else item.symbol.uprightRes
            ),
            style = MaterialTheme.typography.bodySmall,
            color = OrakniumTextPrimary
        )
    }
}

@Composable
private fun BagStonesLineBoard(
    evaluation: LithomancyEvaluation,
    selectedStoneId: String?,
    onSelectStone: (LithomancyStone) -> Unit,
    onInspectStone: (LithomancyStone) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
    ) {
        evaluation.reading.drawnSymbols.forEach { drawn ->
            val isSelected = drawn.symbol.id == selectedStoneId
            val accent = if (drawn.isReversed) OrakniumCyan else OrakniumGold
            val shape = RoundedCornerShape(16.dp)
            MysticCard(
                modifier = Modifier
                    .weight(1f)
                    .clip(shape)
                    .clickable {
                        onSelectStone(drawn.symbol)
                        onInspectStone(drawn.symbol)
                    },
                cornerRadius = 16.dp,
                borderColor = if (isSelected) accent else accent.copy(alpha = 0.35f),
                contentPadding = PaddingValues(12.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = stringResource(
                            id = lithomancySlotTitleRes(evaluation.spread, drawn.slot.index)
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = accent,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    OrakniumStoneCanvas(
                        stone = drawn.symbol,
                        isSelected = isSelected,
                        modifier = Modifier.size(54.dp)
                    )
                    Text(
                        text = stringResource(id = drawn.symbol.nameRes),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = OrakniumTextPrimary,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Displays pivot stones, cluster insights, concentric zone counts, mineral synthesis,
 * and clickable per-stone meanings.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LithomancySynthesisAndDetailSection(
    evaluation: LithomancyEvaluation,
    selectedStoneId: String?,
    onSelectStone: (LithomancyStone) -> Unit,
    onInspectStone: (LithomancyStone) -> Unit,
    entropySnapshot: EntropySnapshot?,
    onEntropyBadgeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val synthesis = evaluation.reading.synthesis
    val fluidityColor = when (synthesis.fluidityLevel) {
        FluidityLevel.FLOWING -> OrakniumEmerald
        FluidityLevel.BALANCED -> OrakniumGold
        FluidityLevel.CHALLENGING -> OrakniumCyan
    }
    val adviceStone = LithomancyStone.fromId(synthesis.adviceSymbolId)
        ?: evaluation.pivotStones.lastOrNull()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Synthesis Card
        MysticCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 20.dp,
            borderColor = OrakniumGold.copy(alpha = 0.55f),
            contentPadding = PaddingValues(18.dp)
        ) {
            Text(
                text = stringResource(id = R.string.lithomancy_synthesis_title),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = OrakniumCyan
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(id = lithomancyArchetypeRes(synthesis.archetypeTitleKey)),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = OrakniumGold
            )
            Spacer(modifier = Modifier.height(8.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = OrakniumSurfaceElevated,
                    border = BorderStroke(1.dp, fluidityColor.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = stringResource(id = fluidityLabelRes(synthesis.fluidityLevel)),
                        style = MaterialTheme.typography.labelMedium,
                        color = fluidityColor,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = OrakniumSurfaceElevated,
                    border = BorderStroke(1.dp, OrakniumGold.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = stringResource(
                            id = R.string.lithomancy_dominant_element_fmt,
                            stringResource(id = evaluation.dominantElement.labelRes)
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = OrakniumGold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(id = R.string.runes_synthesis_thread_label),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = OrakniumGold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stringResource(id = lithomancyNarrativeRes(synthesis.narrativeKey)),
                style = MaterialTheme.typography.bodyMedium,
                color = OrakniumTextPrimary
            )

            if (adviceStone != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(id = R.string.runes_synthesis_advice_label),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = OrakniumEmerald
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${stringResource(id = adviceStone.nameRes)} — ${stringResource(id = adviceStone.uprightRes)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OrakniumTextPrimary
                )
            }

            if (entropySnapshot != null) {
                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = OrakniumGold.copy(alpha = 0.2f))
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    EntropyBadgeChip(
                        snapshot = entropySnapshot,
                        onClick = onEntropyBadgeClick
                    )
                }
            }
        }

        // Pivot Stones Card (for spatial casts)
        if (evaluation.spread.isSpatialCast && evaluation.pivotStones.isNotEmpty()) {
            MysticCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                borderColor = OrakniumEmerald.copy(alpha = 0.42f),
                contentPadding = PaddingValues(14.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.lithomancy_pivots_title),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumEmerald
                )
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    evaluation.pivotStones.forEach { stone ->
                        val isSelected = stone.id == selectedStoneId
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelectStone(stone) },
                            shape = RoundedCornerShape(14.dp),
                            color = OrakniumSurfaceElevated,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) OrakniumGold else OrakniumEmerald.copy(alpha = 0.45f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OrakniumStoneCanvas(
                                    stone = stone,
                                    isSelected = isSelected,
                                    modifier = Modifier.size(26.dp)
                                )
                                Text(
                                    text = stringResource(id = stone.nameRes),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = OrakniumTextPrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Insights & Zone Distribution
        if (evaluation.insights.isNotEmpty()) {
            MysticCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                borderColor = OrakniumCyan.copy(alpha = 0.4f),
                contentPadding = PaddingValues(14.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.lithomancy_clusters_title),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumCyan
                )
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    evaluation.insights.forEach { insight ->
                        Text(
                            text = "• ${insight.localizedText()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = OrakniumTextPrimary
                        )
                    }
                }
            }
        }

        if (evaluation.zoneCounts.isNotEmpty()) {
            MysticCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                borderColor = OrakniumGold.copy(alpha = 0.28f),
                contentPadding = PaddingValues(14.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.lithomancy_zones_summary_title),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumGold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    MatZone.entries.forEach { zone ->
                        val count = evaluation.zoneCounts[zone] ?: 0
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(id = zone.labelRes),
                                style = MaterialTheme.typography.bodySmall,
                                color = OrakniumTextSecondary
                            )
                            Text(
                                text = "$count",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (count > 0) OrakniumGold else OrakniumTextSecondary
                            )
                        }
                    }
                }
            }
        }

        // Detailed List of Drawn / Cast Stones
        Text(
            text = stringResource(id = R.string.lithomancy_details_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = OrakniumGold,
            modifier = Modifier.padding(top = 4.dp)
        )

        val itemByStoneId = evaluation.matOutcome?.items?.associateBy { it.symbol.id }.orEmpty()
        evaluation.reading.slotInterpretations.forEach { interp ->
            val drawn = interp.drawnSymbol
            val stone = drawn.symbol
            val isSelected = stone.id == selectedStoneId
            val isShadow = drawn.isReversed
            val accent = if (isShadow) OrakniumCyan else OrakniumGold
            val stoneName = stringResource(id = stone.nameRes)
            val matItem = itemByStoneId[stone.id]
            val shape = RoundedCornerShape(16.dp)

            MysticCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .clickable { onSelectStone(stone) },
                cornerRadius = 16.dp,
                borderColor = if (isSelected) accent else accent.copy(alpha = 0.28f),
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OrakniumStoneCanvas(
                        stone = stone,
                        isShadowZone = isShadow,
                        isSelected = isSelected,
                        modifier = Modifier.size(38.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stoneName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = OrakniumTextPrimary
                        )
                        val subtitle = if (matItem != null) {
                            "${stringResource(id = matItem.zone.labelRes)} • ${stringResource(id = stone.themeRes)}"
                        } else {
                            "${stringResource(id = lithomancySlotTitleRes(evaluation.spread, drawn.slot.index))} • ${stringResource(id = stone.themeRes)}"
                        }
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = accent
                        )
                    }
                    IconButton(onClick = { onInspectStone(stone) }) {
                        Icon(
                            imageVector = Icons.Outlined.AutoStories,
                            contentDescription = stringResource(
                                id = R.string.lithomancy_inspect_stone_desc,
                                stoneName
                            ),
                            tint = accent
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = OrakniumSurfaceElevated,
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = stringResource(
                                id = if (isShadow) {
                                    R.string.lithomancy_stone_shadow_badge
                                } else {
                                    R.string.lithomancy_stone_light_badge
                                }
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = OrakniumSurfaceElevated,
                        border = BorderStroke(1.dp, OrakniumGold.copy(alpha = 0.3f))
                    ) {
                        Text(
                            text = stringResource(id = stone.keywordsRes),
                            style = MaterialTheme.typography.labelSmall,
                            color = OrakniumTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(
                        id = if (isShadow) stone.shadowRes else stone.uprightRes
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = OrakniumTextPrimary
                )
            }
        }
    }
}
