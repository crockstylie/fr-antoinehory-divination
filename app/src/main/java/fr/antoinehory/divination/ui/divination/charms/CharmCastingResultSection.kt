package fr.antoinehory.divination.ui.divination.charms

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.domain.divination.charms.CharmCastEvaluation
import fr.antoinehory.divination.domain.divination.charms.CharmMatZone
import fr.antoinehory.divination.domain.divination.charms.CharmSpreadType
import fr.antoinehory.divination.domain.divination.charms.CharmSymbol
import fr.antoinehory.divination.domain.divination.charms.PlacedCharmItem
import fr.antoinehory.divination.domain.divination.model.DrawnSymbol
import fr.antoinehory.divination.domain.divination.model.FluidityLevel
import fr.antoinehory.divination.domain.divination.model.SpreadLayoutType
import fr.antoinehory.divination.domain.model.EntropySnapshot
import fr.antoinehory.divination.ui.common.EntropyBadgeChip
import fr.antoinehory.divination.ui.common.MysticCard
import fr.antoinehory.divination.ui.divination.runes.fluidityLabelRes
import fr.antoinehory.divination.ui.theme.OrakniumBackground
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumEmerald
import fr.antoinehory.divination.ui.theme.OrakniumError
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary

/**
 * Interactive mat or sequential bag board + currently selected charm detail card.
 */
@Composable
fun CharmCastingBoardSection(
    evaluation: CharmCastEvaluation,
    selectedCharmId: String?,
    onSelectCharm: (CharmSymbol) -> Unit,
    onInspectCharm: (CharmSymbol, Boolean) -> Unit,
    modifier: Modifier = Modifier,
    animateCast: Boolean = false
) {
    val matType = evaluation.spread.matType
    val matOutcome = evaluation.matOutcome

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (matType != null && matOutcome != null) {
            CharmCastingMatCanvas(
                matType = matType,
                outcome = matOutcome,
                directionalInsights = evaluation.directionalInsights,
                selectedCharmId = selectedCharmId,
                onSelectCharm = onSelectCharm,
                animateCast = animateCast
            )

            val selectedPlaced = evaluation.placedItems.firstOrNull { it.item.symbol.id == selectedCharmId }
                ?: evaluation.placedItems.firstOrNull()
            if (selectedPlaced != null) {
                SelectedMatCharmCard(
                    placed = selectedPlaced,
                    onInspectCharm = {
                        onInspectCharm(selectedPlaced.item.symbol, selectedPlaced.item.isFaceDown)
                    }
                )
            }
        } else {
            BagCharmsBoard(
                evaluation = evaluation,
                selectedCharmId = selectedCharmId,
                onSelectCharm = onSelectCharm,
                onInspectCharm = onInspectCharm
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SelectedMatCharmCard(
    placed: PlacedCharmItem,
    onInspectCharm: () -> Unit
) {
    val charm = placed.item.symbol
    val isFaceDown = placed.item.isFaceDown
    val accent = when {
        charm.isSignifier -> OrakniumEmerald
        isFaceDown -> OrakniumCyan
        charm.isChallenge -> OrakniumError
        else -> OrakniumGold
    }
    val charmName = stringResource(id = charm.nameRes)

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
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(OrakniumBackground.copy(alpha = 0.85f))
                    .border(1.5.dp, accent.copy(alpha = 0.7f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = charm.drawableRes),
                    contentDescription = charmName,
                    modifier = Modifier
                        .size(36.dp)
                        .alpha(if (isFaceDown) 0.58f else 1f)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = charmName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumTextPrimary
                )
                Text(
                    text = stringResource(id = charm.themeRes),
                    style = MaterialTheme.typography.labelMedium,
                    color = accent
                )
            }
            IconButton(onClick = onInspectCharm) {
                Icon(
                    imageVector = Icons.Outlined.AutoStories,
                    contentDescription = stringResource(
                        id = R.string.charm_inspect_charm_desc,
                        charmName
                    ),
                    tint = accent
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            BadgePill(label = stringResource(id = placed.charmZone.labelRes), accent = accent)
            BadgePill(
                label = stringResource(
                    id = if (isFaceDown) R.string.charm_face_down_badge else R.string.charm_face_up_badge
                ),
                accent = if (isFaceDown) OrakniumCyan else OrakniumGold
            )
            if (charm.isSignifier) {
                BadgePill(label = stringResource(id = R.string.charm_signifier_badge), accent = OrakniumEmerald)
            }
            if (charm.isDirectional) {
                BadgePill(label = stringResource(id = R.string.charm_directional_badge), accent = OrakniumCyan)
            }
            if (charm.isChallenge) {
                BadgePill(label = stringResource(id = R.string.charm_challenge_badge), accent = OrakniumError)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(id = if (isFaceDown) charm.shadowRes else charm.uprightRes),
            style = MaterialTheme.typography.bodySmall,
            color = OrakniumTextPrimary
        )
    }
}

@Composable
private fun BagCharmsBoard(
    evaluation: CharmCastEvaluation,
    selectedCharmId: String?,
    onSelectCharm: (CharmSymbol) -> Unit,
    onInspectCharm: (CharmSymbol, Boolean) -> Unit
) {
    val bySlotIndex = evaluation.reading.drawnSymbols.associateBy { it.slot.index }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        when (evaluation.spread.layoutType) {
            SpreadLayoutType.LINE_3 -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
                ) {
                    (0..2).forEach { slotIdx ->
                        bySlotIndex[slotIdx]?.let { drawn ->
                            BagCharmTile(
                                spread = evaluation.spread,
                                drawn = drawn,
                                isSelected = drawn.symbol.id == selectedCharmId,
                                onClick = {
                                    onSelectCharm(drawn.symbol)
                                    onInspectCharm(drawn.symbol, drawn.isReversed)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            SpreadLayoutType.CROSS_5 -> {
                bySlotIndex[1]?.let { drawn ->
                    BagCharmTile(
                        spread = evaluation.spread,
                        drawn = drawn,
                        isSelected = drawn.symbol.id == selectedCharmId,
                        onClick = {
                            onSelectCharm(drawn.symbol)
                            onInspectCharm(drawn.symbol, drawn.isReversed)
                        },
                        modifier = Modifier.width(120.dp)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                ) {
                    listOf(3, 0, 4).forEach { slotIdx ->
                        bySlotIndex[slotIdx]?.let { drawn ->
                            BagCharmTile(
                                spread = evaluation.spread,
                                drawn = drawn,
                                isSelected = drawn.symbol.id == selectedCharmId,
                                onClick = {
                                    onSelectCharm(drawn.symbol)
                                    onInspectCharm(drawn.symbol, drawn.isReversed)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                bySlotIndex[2]?.let { drawn ->
                    BagCharmTile(
                        spread = evaluation.spread,
                        drawn = drawn,
                        isSelected = drawn.symbol.id == selectedCharmId,
                        onClick = {
                            onSelectCharm(drawn.symbol)
                            onInspectCharm(drawn.symbol, drawn.isReversed)
                        },
                        modifier = Modifier.width(120.dp)
                    )
                }
            }

            SpreadLayoutType.ODIN_6_PLUS_1 -> {
                listOf(0 to 1, 2 to 3, 4 to 5).forEach { (leftIdx, rightIdx) ->
                    Row(
                        modifier = Modifier
                            .widthIn(max = 360.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
                    ) {
                        bySlotIndex[leftIdx]?.let { drawn ->
                            BagCharmTile(
                                spread = evaluation.spread,
                                drawn = drawn,
                                isSelected = drawn.symbol.id == selectedCharmId,
                                onClick = {
                                    onSelectCharm(drawn.symbol)
                                    onInspectCharm(drawn.symbol, drawn.isReversed)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        bySlotIndex[rightIdx]?.let { drawn ->
                            BagCharmTile(
                                spread = evaluation.spread,
                                drawn = drawn,
                                isSelected = drawn.symbol.id == selectedCharmId,
                                onClick = {
                                    onSelectCharm(drawn.symbol)
                                    onInspectCharm(drawn.symbol, drawn.isReversed)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                bySlotIndex[6]?.let { drawn ->
                    BagCharmTile(
                        spread = evaluation.spread,
                        drawn = drawn,
                        isSelected = drawn.symbol.id == selectedCharmId,
                        onClick = {
                            onSelectCharm(drawn.symbol)
                            onInspectCharm(drawn.symbol, drawn.isReversed)
                        },
                        modifier = Modifier.width(172.dp)
                    )
                }
            }

            else -> Unit
        }
    }
}

@Composable
private fun BagCharmTile(
    spread: CharmSpreadType,
    drawn: DrawnSymbol<CharmSymbol>,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = when {
        drawn.isReversed -> OrakniumCyan
        drawn.symbol.isChallenge -> OrakniumError
        else -> OrakniumGold
    }
    val shape = RoundedCornerShape(16.dp)
    MysticCard(
        modifier = modifier
            .clip(shape)
            .clickable(onClick = onClick),
        cornerRadius = 16.dp,
        borderColor = if (isSelected) accent else accent.copy(alpha = 0.35f),
        contentPadding = PaddingValues(10.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = stringResource(id = charmSlotTitleRes(spread, drawn.slot.index)),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = accent,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(OrakniumBackground.copy(alpha = 0.85f))
                    .border(1.4.dp, accent.copy(alpha = 0.6f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = drawn.symbol.drawableRes),
                    contentDescription = stringResource(id = drawn.symbol.nameRes),
                    modifier = Modifier
                        .size(34.dp)
                        .alpha(if (drawn.isReversed) 0.58f else 1f)
                )
            }
            Text(
                text = stringResource(id = drawn.symbol.nameRes),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = OrakniumTextPrimary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Displays dominant theme charms, overlap/directional/cluster insights, mat zone summary,
 * Magpie Oracle synthesis, and clickable per-charm detailed interpretations.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CharmCastingSynthesisAndDetailSection(
    evaluation: CharmCastEvaluation,
    selectedCharmId: String?,
    onSelectCharm: (CharmSymbol) -> Unit,
    onInspectCharm: (CharmSymbol, Boolean) -> Unit,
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
    val adviceCharm = CharmSymbol.fromId(synthesis.adviceSymbolId)
        ?: evaluation.dominantCharms.lastOrNull()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Magpie Oracle Synthesis Card
        MysticCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 20.dp,
            borderColor = OrakniumGold.copy(alpha = 0.55f),
            contentPadding = PaddingValues(18.dp)
        ) {
            Text(
                text = stringResource(id = R.string.charm_synthesis_title),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = OrakniumCyan
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(id = charmArchetypeRes(synthesis.archetypeTitleKey)),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = OrakniumGold
            )
            Spacer(modifier = Modifier.height(8.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BadgePill(
                    label = stringResource(id = fluidityLabelRes(synthesis.fluidityLevel)),
                    accent = fluidityColor
                )
                BadgePill(
                    label = stringResource(
                        id = R.string.charm_dominant_element_fmt,
                        stringResource(id = evaluation.dominantElement.labelRes)
                    ),
                    accent = OrakniumGold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(
                    id = R.string.charm_balance_summary_fmt,
                    evaluation.resourceCount,
                    evaluation.challengeCount,
                    evaluation.faceDownCount
                ),
                style = MaterialTheme.typography.labelMedium,
                color = OrakniumTextSecondary
            )

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(id = R.string.runes_synthesis_thread_label),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = OrakniumGold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stringResource(id = charmNarrativeRes(synthesis.narrativeKey)),
                style = MaterialTheme.typography.bodyMedium,
                color = OrakniumTextPrimary
            )

            if (adviceCharm != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(id = R.string.runes_synthesis_advice_label),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = OrakniumEmerald
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${stringResource(id = adviceCharm.nameRes)} — ${stringResource(id = adviceCharm.uprightRes)}",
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

        // Top 2 Dominant Theme Charms (closest to Signifier or Center)
        if (evaluation.spread.isSpatialCast && evaluation.dominantCharms.isNotEmpty()) {
            MysticCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                borderColor = OrakniumEmerald.copy(alpha = 0.42f),
                contentPadding = PaddingValues(14.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.charm_dominant_themes_title),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumEmerald
                )
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    evaluation.dominantCharms.forEach { charm ->
                        val isSelected = charm.id == selectedCharmId
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelectCharm(charm) },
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
                                Image(
                                    painter = painterResource(id = charm.drawableRes),
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    text = stringResource(id = charm.nameRes),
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

        // Overlaps, Directional Rays & Clusters
        if (evaluation.insights.isNotEmpty()) {
            MysticCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                borderColor = OrakniumCyan.copy(alpha = 0.42f),
                contentPadding = PaddingValues(14.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.charm_spatial_insights_title),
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

        // Zone Density Summary
        if (evaluation.zoneCounts.isNotEmpty()) {
            MysticCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                borderColor = OrakniumGold.copy(alpha = 0.28f),
                contentPadding = PaddingValues(14.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.charm_zones_summary_title),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumGold
                )
                Spacer(modifier = Modifier.height(6.dp))

                evaluation.mostPopulatedZone?.let { topZone ->
                    Text(
                        text = stringResource(
                            id = R.string.charm_most_populated_zone_fmt,
                            stringResource(id = topZone.labelRes),
                            evaluation.zoneCounts[topZone] ?: 0
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = OrakniumCyan
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }

                if (evaluation.emptyZones.isNotEmpty() && evaluation.emptyZones.size <= 4) {
                    val emptyNames = evaluation.emptyZones.map { stringResource(id = it.labelRes) }
                        .joinToString(", ")
                    Text(
                        text = stringResource(id = R.string.charm_empty_zones_fmt, emptyNames),
                        style = MaterialTheme.typography.labelSmall,
                        color = OrakniumTextSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    evaluation.zoneCounts.entries
                        .filter { (zone, count) -> zone != CharmMatZone.OUTSIDE || count > 0 }
                        .forEach { (zone, count) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = stringResource(id = zone.labelRes),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OrakniumTextSecondary,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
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

        // Detailed List of Charms
        Text(
            text = stringResource(id = R.string.charm_details_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = OrakniumGold,
            modifier = Modifier.padding(top = 4.dp)
        )

        val placedByCharmId = evaluation.placedItems.associateBy { it.item.symbol.id }
        evaluation.reading.slotInterpretations.forEach { interp ->
            val drawn = interp.drawnSymbol
            val charm = drawn.symbol
            val isSelected = charm.id == selectedCharmId
            val isFaceDown = drawn.isReversed
            val accent = when {
                charm.isSignifier -> OrakniumEmerald
                isFaceDown -> OrakniumCyan
                charm.isChallenge -> OrakniumError
                else -> OrakniumGold
            }
            val charmName = stringResource(id = charm.nameRes)
            val placed = placedByCharmId[charm.id]
            val shape = RoundedCornerShape(16.dp)

            MysticCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .clickable { onSelectCharm(charm) },
                cornerRadius = 16.dp,
                borderColor = if (isSelected) accent else accent.copy(alpha = 0.28f),
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(OrakniumBackground.copy(alpha = 0.85f))
                            .border(1.2.dp, accent.copy(alpha = 0.6f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = charm.drawableRes),
                            contentDescription = charmName,
                            modifier = Modifier
                                .size(28.dp)
                                .alpha(if (isFaceDown) 0.58f else 1f)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = charmName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = OrakniumTextPrimary
                        )
                        val subtitle = if (placed != null) {
                            "${stringResource(id = placed.charmZone.labelRes)} • ${stringResource(id = charm.themeRes)}"
                        } else {
                            "${stringResource(id = charmSlotTitleRes(evaluation.spread, drawn.slot.index))} • ${stringResource(id = charm.themeRes)}"
                        }
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = accent
                        )
                    }
                    IconButton(onClick = { onInspectCharm(charm, isFaceDown) }) {
                        Icon(
                            imageVector = Icons.Outlined.AutoStories,
                            contentDescription = stringResource(
                                id = R.string.charm_inspect_charm_desc,
                                charmName
                            ),
                            tint = accent
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    BadgePill(
                        label = stringResource(
                            id = if (isFaceDown) R.string.charm_face_down_badge else R.string.charm_face_up_badge
                        ),
                        accent = if (isFaceDown) OrakniumCyan else OrakniumGold
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = OrakniumSurfaceElevated,
                        border = BorderStroke(1.dp, OrakniumGold.copy(alpha = 0.3f))
                    ) {
                        Text(
                            text = stringResource(id = charm.keywordsRes),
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
                    text = stringResource(id = if (isFaceDown) charm.shadowRes else charm.uprightRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = OrakniumTextPrimary
                )
            }
        }
    }
}

@Composable
private fun BadgePill(
    label: String,
    accent: androidx.compose.ui.graphics.Color
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = OrakniumSurfaceElevated,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
        )
    }
}
