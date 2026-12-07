package fr.antoinehory.divination.ui.divination

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.domain.divination.model.DivinationReading
import fr.antoinehory.divination.domain.divination.model.FluidityLevel
import fr.antoinehory.divination.domain.divination.model.ReadingSynthesis
import fr.antoinehory.divination.domain.divination.model.SymbolSlotInterpretation
import fr.antoinehory.divination.domain.divination.runes.Rune
import fr.antoinehory.divination.domain.model.EntropySnapshot
import fr.antoinehory.divination.ui.common.EntropyBadgeChip
import fr.antoinehory.divination.ui.common.MysticCard
import fr.antoinehory.divination.ui.divination.runes.drawableRes
import fr.antoinehory.divination.ui.divination.runes.fluidityLabelRes
import fr.antoinehory.divination.ui.divination.runes.keywordsRes
import fr.antoinehory.divination.ui.divination.runes.literalRes
import fr.antoinehory.divination.ui.divination.runes.nameRes
import fr.antoinehory.divination.ui.divination.runes.reversedRes
import fr.antoinehory.divination.ui.divination.runes.runeAettLabelRes
import fr.antoinehory.divination.ui.divination.runes.runeArchetypeRes
import fr.antoinehory.divination.ui.divination.runes.runeModulatorRes
import fr.antoinehory.divination.ui.divination.runes.runeNarrativeRes
import fr.antoinehory.divination.ui.divination.runes.runeSynergyRes
import fr.antoinehory.divination.ui.divination.runes.spreadSlotTitleRes
import fr.antoinehory.divination.ui.divination.runes.uprightRes
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumEmerald
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary

/**
 * Displays the transversal [ReadingSynthesis] and per-slot [SymbolSlotInterpretation] cards
 * for a completed rune reading.
 */
@Composable
fun ReadingDetailAndSynthesisSection(
    reading: DivinationReading<Rune>,
    selectedSlotIndex: Int,
    onSelectSlot: (Int) -> Unit,
    entropySnapshot: EntropySnapshot?,
    onEntropyBadgeClick: () -> Unit,
    modifier: Modifier = Modifier,
    onInspectRune: ((Rune, Boolean) -> Unit)? = null,
    onZoomRune: ((Rune, Boolean) -> Unit)? = null
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ReadingSynthesisCard(
            reading = reading,
            entropySnapshot = entropySnapshot,
            onEntropyBadgeClick = onEntropyBadgeClick
        )

        Text(
            text = stringResource(id = R.string.runes_details_section_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = OrakniumGold,
            modifier = Modifier.padding(top = 4.dp)
        )

        reading.slotInterpretations.forEach { interpretation ->
            val slotIndex = interpretation.drawnSymbol.slot.index
            SlotInterpretationCard(
                interpretation = interpretation,
                isSelected = slotIndex == selectedSlotIndex,
                onClick = { onSelectSlot(slotIndex) },
                onInspectClick = onInspectRune?.let { callback ->
                    { callback(interpretation.drawnSymbol.symbol, interpretation.drawnSymbol.isReversed) }
                },
                onZoomClick = onZoomRune?.let { callback ->
                    { callback(interpretation.drawnSymbol.symbol, interpretation.drawnSymbol.isReversed) }
                }
            )
        }
    }
}

@Composable
private fun ReadingSynthesisCard(
    reading: DivinationReading<Rune>,
    entropySnapshot: EntropySnapshot?,
    onEntropyBadgeClick: () -> Unit
) {
    val synthesis = reading.synthesis
    val fluidityColor = when (synthesis.fluidityLevel) {
        FluidityLevel.FLOWING -> OrakniumEmerald
        FluidityLevel.BALANCED -> OrakniumGold
        FluidityLevel.CHALLENGING -> OrakniumCyan
    }
    val synergyResId = runeSynergyRes(synthesis.synergyKey)
    val focusRune = Rune.fromId(synthesis.focusSymbolId)
    val adviceInterpretation = reading.slotInterpretations.lastOrNull {
        it.drawnSymbol.symbol.id == synthesis.adviceSymbolId
    }
    val adviceRune = adviceInterpretation?.drawnSymbol?.symbol ?: Rune.fromId(synthesis.adviceSymbolId)

    MysticCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 20.dp,
        borderColor = OrakniumGold.copy(alpha = 0.55f),
        contentPadding = PaddingValues(18.dp)
    ) {
        Text(
            text = stringResource(id = R.string.runes_synthesis_section_title),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = OrakniumCyan
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(id = runeArchetypeRes(synthesis.archetypeTitleKey)),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = OrakniumGold
        )
        Spacer(modifier = Modifier.height(8.dp))

        Surface(
            shape = RoundedCornerShape(50),
            color = OrakniumSurfaceElevated,
            border = BorderStroke(1.dp, fluidityColor.copy(alpha = 0.5f))
        ) {
            Text(
                text = stringResource(
                    id = R.string.runes_aett_dominant_fmt,
                    stringResource(id = runeAettLabelRes(synthesis.dominantGroupKey)),
                    stringResource(id = fluidityLabelRes(synthesis.fluidityLevel))
                ),
                style = MaterialTheme.typography.labelMedium,
                color = fluidityColor,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
            )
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
            text = stringResource(id = runeNarrativeRes(synthesis.narrativeKey)),
            style = MaterialTheme.typography.bodyMedium,
            color = OrakniumTextPrimary
        )

        Spacer(modifier = Modifier.height(12.dp))
        if (synergyResId != null) {
            Text(
                text = stringResource(id = R.string.runes_synthesis_synergy_label),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = OrakniumCyan
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stringResource(id = synergyResId),
                style = MaterialTheme.typography.bodyMedium,
                color = OrakniumTextPrimary
            )
        } else if (focusRune != null) {
            Text(
                text = stringResource(id = R.string.runes_synthesis_focus_label),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = OrakniumCyan
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stringResource(
                    id = R.string.runes_synergy_fallback_fmt,
                    stringResource(id = focusRune.nameRes)
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = OrakniumTextPrimary
            )
        }

        if (adviceRune != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(id = R.string.runes_synthesis_advice_label),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = OrakniumEmerald
            )
            Spacer(modifier = Modifier.height(2.dp))
            val isAdviceReversed = adviceInterpretation?.drawnSymbol?.isReversed == true
            val adviceProseRes = if (isAdviceReversed) adviceRune.reversedRes else adviceRune.uprightRes
            Text(
                text = "${stringResource(id = adviceRune.nameRes)} — ${stringResource(id = adviceProseRes)}",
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
}

@Composable
private fun SlotInterpretationCard(
    interpretation: SymbolSlotInterpretation<Rune>,
    isSelected: Boolean,
    onClick: () -> Unit,
    onInspectClick: (() -> Unit)? = null,
    onZoomClick: (() -> Unit)? = null
) {
    val drawn = interpretation.drawnSymbol
    val rune = drawn.symbol
    val accent = if (drawn.isReversed) OrakniumCyan else OrakniumGold
    val orientationLabel = when {
        !rune.canBeReversed -> stringResource(id = R.string.runes_orientation_symmetric)
        drawn.isReversed -> stringResource(id = R.string.runes_orientation_reversed)
        else -> stringResource(id = R.string.runes_orientation_upright)
    }
    val shape = RoundedCornerShape(18.dp)

    MysticCard(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onClick),
        cornerRadius = 18.dp,
        borderColor = if (isSelected) accent else accent.copy(alpha = 0.28f),
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(
                    id = R.string.runes_slot_header_fmt,
                    drawn.slot.index + 1,
                    stringResource(id = spreadSlotTitleRes(drawn.slot.titleResKey))
                ),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = accent,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = OrakniumSurfaceElevated,
                border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
            ) {
                Text(
                    text = orientationLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(id = rune.drawableRes),
                contentDescription = stringResource(id = rune.nameRes),
                tint = accent,
                modifier = Modifier
                    .size(44.dp)
                    .then(
                        if (onZoomClick != null) {
                            Modifier.clickable(onClick = onZoomClick)
                        } else {
                            Modifier
                        }
                    )
                    .graphicsLayer {
                        rotationZ = if (drawn.isReversed) 180f else 0f
                    }
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(id = rune.nameRes),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumTextPrimary
                )
                Text(
                    text = "${stringResource(id = R.string.runes_literal_label)}: ${stringResource(id = rune.literalRes)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = OrakniumTextSecondary
                )
            }
            if (onInspectClick != null) {
                IconButton(onClick = onInspectClick) {
                    Icon(
                        imageVector = Icons.Outlined.AutoStories,
                        contentDescription = stringResource(
                            id = R.string.codex_inspect_symbol_desc,
                            stringResource(id = rune.nameRes)
                        ),
                        tint = accent
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "${stringResource(id = R.string.runes_keywords_label)}: ${stringResource(id = rune.keywordsRes)}",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = OrakniumGold
        )

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(id = runeModulatorRes(interpretation.modulatedRoleKey)),
            style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
            color = OrakniumTextSecondary
        )

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(id = if (drawn.isReversed) rune.reversedRes else rune.uprightRes),
            style = MaterialTheme.typography.bodyMedium,
            color = OrakniumTextPrimary
        )
    }
}
