package fr.antoinehory.divination.ui.divination.tarot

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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.domain.divination.model.FluidityLevel
import fr.antoinehory.divination.domain.divination.model.SymbolSlotInterpretation
import fr.antoinehory.divination.domain.divination.tarot.TarotCard
import fr.antoinehory.divination.domain.divination.tarot.TarotReadingEvaluation
import fr.antoinehory.divination.domain.model.EntropySnapshot
import fr.antoinehory.divination.ui.common.EntropyBadgeChip
import fr.antoinehory.divination.ui.common.MysticCard
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumEmerald
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary

/**
 * Displays the global Tarot synthesis (including Major/Minor ratio, Theosophical Resultant,
 * pair synergies, minor rank patterns) and per-position interpretations.
 */
@Composable
fun TarotSynthesisAndDetailSection(
    evaluation: TarotReadingEvaluation,
    selectedSlotIndex: Int,
    onSelectSlot: (Int) -> Unit,
    entropySnapshot: EntropySnapshot?,
    onEntropyBadgeClick: () -> Unit,
    modifier: Modifier = Modifier,
    onInspectCard: ((TarotCard, Boolean) -> Unit)? = null,
    onZoomCard: ((TarotCard, Boolean) -> Unit)? = null
) {
    val reading = evaluation.reading
    val details = evaluation.details

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        TarotReadingSynthesisCard(
            evaluation = evaluation,
            entropySnapshot = entropySnapshot,
            onEntropyBadgeClick = onEntropyBadgeClick,
            onInspectResultant = onInspectCard?.let { callback ->
                { callback(TarotCard.Major(details.resultantArcana), false) }
            }
        )

        Text(
            text = stringResource(id = R.string.tarot_details_section_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = OrakniumGold,
            modifier = Modifier.padding(top = 4.dp)
        )

        reading.slotInterpretations.forEach { interpretation ->
            val slotIndex = interpretation.drawnSymbol.slot.index
            val isCalculatedSlot = details.isCalculatedCrossSynthesis && slotIndex == 4
            TarotSlotInterpretationCard(
                interpretation = interpretation,
                isSelected = slotIndex == selectedSlotIndex,
                isCalculated = isCalculatedSlot,
                onClick = { onSelectSlot(slotIndex) },
                onInspectClick = onInspectCard?.let { callback ->
                    { callback(interpretation.drawnSymbol.symbol, interpretation.drawnSymbol.isReversed) }
                },
                onZoomClick = onZoomCard?.let { callback ->
                    { callback(interpretation.drawnSymbol.symbol, interpretation.drawnSymbol.isReversed) }
                }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TarotReadingSynthesisCard(
    evaluation: TarotReadingEvaluation,
    entropySnapshot: EntropySnapshot?,
    onEntropyBadgeClick: () -> Unit,
    onInspectResultant: (() -> Unit)? = null
) {
    val reading = evaluation.reading
    val details = evaluation.details
    val synthesis = reading.synthesis
    val fluidityColor = when (synthesis.fluidityLevel) {
        FluidityLevel.FLOWING -> OrakniumEmerald
        FluidityLevel.BALANCED -> OrakniumGold
        FluidityLevel.CHALLENGING -> OrakniumCyan
    }
    val synergyResId = tarotSynergyRes(synthesis.synergyKey)
    val patternResId = tarotRankPatternRes(details.rankPatternKey)
    val focusCard = TarotCard.fromId(synthesis.focusSymbolId)
    val adviceInterpretation = reading.slotInterpretations.lastOrNull {
        it.drawnSymbol.symbol.id == synthesis.adviceSymbolId
    }
    val adviceCard = adviceInterpretation?.drawnSymbol?.symbol ?: TarotCard.fromId(synthesis.adviceSymbolId)

    MysticCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 20.dp,
        borderColor = OrakniumGold.copy(alpha = 0.55f),
        contentPadding = PaddingValues(18.dp)
    ) {
        Text(
            text = stringResource(id = R.string.tarot_synthesis_section_title),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = OrakniumCyan
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(id = tarotArchetypeRes(synthesis.archetypeTitleKey)),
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
                    text = stringResource(id = tarotFluidityLabelRes(synthesis.fluidityLevel)),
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
                        id = R.string.tarot_major_ratio_fmt,
                        details.majorCount,
                        details.minorCount,
                        details.majorRatioPercent
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = OrakniumGold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(id = R.string.tarot_synthesis_thread_label),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = OrakniumGold
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = stringResource(id = tarotNarrativeRes(synthesis.narrativeKey)),
            style = MaterialTheme.typography.bodyMedium,
            color = OrakniumTextPrimary
        )

        // Theosophical Resultant Box
        Spacer(modifier = Modifier.height(14.dp))
        val resultantCard = TarotCard.Major(details.resultantArcana)
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = OrakniumSurfaceElevated.copy(alpha = 0.78f),
            border = BorderStroke(1.dp, OrakniumEmerald.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (onInspectResultant != null) {
                        Modifier.clickable(onClick = onInspectResultant)
                    } else {
                        Modifier
                    }
                )
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TarotCardFace(
                    card = resultantCard,
                    isReversed = false,
                    showTitleFooter = false,
                    compact = true,
                    modifier = Modifier.width(46.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = stringResource(id = R.string.tarot_synthesis_resultant_label),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = OrakniumEmerald
                        )
                        if (details.isCalculatedCrossSynthesis) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = OrakniumEmerald.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = stringResource(id = R.string.tarot_resultant_calculated_badge),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OrakniumEmerald,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(
                            id = if (details.isResultantResonating) {
                                R.string.tarot_resultant_resonance_fmt
                            } else {
                                R.string.tarot_resultant_occult_fmt
                            },
                            stringResource(id = details.resultantArcana.nameRes),
                            details.resultantArcana.romanNumeral
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = OrakniumTextPrimary
                    )
                }
            }
        }

        if (synergyResId != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(id = R.string.tarot_synthesis_synergy_label),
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
        } else if (focusCard != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(id = R.string.tarot_synthesis_focus_label),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = OrakniumCyan
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${focusCard.localizedName()} — ${stringResource(id = focusCard.keywordsRes)}",
                style = MaterialTheme.typography.bodyMedium,
                color = OrakniumTextPrimary
            )
        }

        if (patternResId != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(id = R.string.tarot_synthesis_pattern_label),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = OrakniumGold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stringResource(id = patternResId),
                style = MaterialTheme.typography.bodySmall,
                color = OrakniumTextPrimary
            )
        }

        if (adviceCard != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(id = R.string.tarot_synthesis_advice_label),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = OrakniumEmerald
            )
            Spacer(modifier = Modifier.height(2.dp))
            val isAdviceReversed = adviceInterpretation?.drawnSymbol?.isReversed == true
            val adviceProseRes = if (isAdviceReversed) adviceCard.reversedRes else adviceCard.uprightRes
            Text(
                text = "${adviceCard.localizedName()} — ${stringResource(id = adviceProseRes)}",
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
private fun TarotSlotInterpretationCard(
    interpretation: SymbolSlotInterpretation<TarotCard>,
    isSelected: Boolean,
    isCalculated: Boolean,
    onClick: () -> Unit,
    onInspectClick: (() -> Unit)? = null,
    onZoomClick: (() -> Unit)? = null
) {
    val drawn = interpretation.drawnSymbol
    val card = drawn.symbol
    val accent = when {
        isCalculated -> OrakniumEmerald
        drawn.isReversed -> OrakniumCyan
        else -> OrakniumGold
    }
    val orientationLabel = when {
        isCalculated -> stringResource(id = R.string.tarot_resultant_calculated_badge)
        drawn.isReversed -> stringResource(id = R.string.tarot_orientation_reversed)
        else -> stringResource(id = R.string.tarot_orientation_upright)
    }
    val shape = RoundedCornerShape(18.dp)
    val cardName = card.localizedName()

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
                    id = R.string.tarot_slot_header_fmt,
                    drawn.slot.index + 1,
                    stringResource(id = tarotSlotTitleRes(drawn.slot.titleResKey))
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
            TarotCardFace(
                card = card,
                isReversed = drawn.isReversed,
                showTitleFooter = false,
                compact = true,
                modifier = Modifier
                    .width(50.dp)
                    .then(
                        if (onZoomClick != null) {
                            Modifier.clickable(onClick = onZoomClick)
                        } else {
                            Modifier
                        }
                    )
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = cardName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumTextPrimary
                )
                Text(
                    text = "${stringResource(id = R.string.runes_literal_label)}: ${stringResource(id = card.literalRes)}",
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
                            cardName
                        ),
                        tint = accent
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "${stringResource(id = R.string.runes_keywords_label)}: ${stringResource(id = card.keywordsRes)}",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = OrakniumGold
        )

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(id = tarotModulatorRes(interpretation.modulatedRoleKey)),
            style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
            color = OrakniumTextSecondary
        )

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(id = if (drawn.isReversed) card.reversedRes else card.uprightRes),
            style = MaterialTheme.typography.bodyMedium,
            color = OrakniumTextPrimary
        )
    }
}
