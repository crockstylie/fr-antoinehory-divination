package fr.antoinehory.divination.ui.divination.yijing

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
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.domain.divination.yijing.YiJingHexagram
import fr.antoinehory.divination.domain.divination.yijing.YiJingLineValue
import fr.antoinehory.divination.domain.divination.yijing.YiJingMutantRule
import fr.antoinehory.divination.domain.divination.yijing.YiJingReadingEvaluation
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
 * Displays Present vs Perspective (Mutated) hexagrams side-by-side along with
 * Hidden Figures (Nuclear 2-3-4 / 3-4-5 & Opposite Yin/Yang).
 */
@Composable
fun YiJingHexagramsComparisonBoard(
    evaluation: YiJingReadingEvaluation,
    onInspectHexagram: (YiJingHexagram) -> Unit,
    modifier: Modifier = Modifier
) {
    val mutated = evaluation.mutatedHexagram

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (mutated != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HexagramSummaryTile(
                    roleLabel = stringResource(id = R.string.yijing_initial_hex_label),
                    hexagram = evaluation.initialHexagram,
                    lines = evaluation.lines,
                    focusLineNumbers = evaluation.focusLineNumbers.toSet(),
                    accentColor = OrakniumGold,
                    onClick = { onInspectHexagram(evaluation.initialHexagram) },
                    modifier = Modifier.weight(1f)
                )

                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                    contentDescription = null,
                    tint = OrakniumCyan,
                    modifier = Modifier.size(20.dp)
                )

                HexagramSummaryTile(
                    roleLabel = stringResource(id = R.string.yijing_mutated_hex_label),
                    hexagram = mutated,
                    lines = evaluation.lines.map { it.toTransformedLine() },
                    focusLineNumbers = emptySet(),
                    accentColor = OrakniumCyan,
                    onClick = { onInspectHexagram(mutated) },
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            HexagramSummaryTile(
                roleLabel = stringResource(id = R.string.yijing_initial_hex_label),
                hexagram = evaluation.initialHexagram,
                lines = evaluation.lines,
                focusLineNumbers = emptySet(),
                accentColor = OrakniumGold,
                badgeText = stringResource(id = R.string.yijing_no_mutation_badge),
                onClick = { onInspectHexagram(evaluation.initialHexagram) },
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Hidden Figures: Nuclear + Opposite
        MysticCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 18.dp,
            borderColor = OrakniumEmerald.copy(alpha = 0.35f),
            contentPadding = PaddingValues(14.dp)
        ) {
            Text(
                text = stringResource(id = R.string.yijing_hidden_figures_title),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = OrakniumEmerald
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HiddenFigureMiniTile(
                    title = stringResource(id = R.string.yijing_nuclear_hex_label),
                    subtitle = stringResource(id = R.string.yijing_nuclear_hex_desc),
                    hexagram = evaluation.nuclearHexagram,
                    onClick = { onInspectHexagram(evaluation.nuclearHexagram) },
                    modifier = Modifier.weight(1f)
                )
                HiddenFigureMiniTile(
                    title = stringResource(id = R.string.yijing_opposite_hex_label),
                    subtitle = stringResource(id = R.string.yijing_opposite_hex_desc),
                    hexagram = evaluation.oppositeHexagram,
                    onClick = { onInspectHexagram(evaluation.oppositeHexagram) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun HexagramSummaryTile(
    roleLabel: String,
    hexagram: YiJingHexagram,
    lines: List<YiJingLineValue>,
    focusLineNumbers: Set<Int>,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badgeText: String? = null
) {
    val hexName = stringResource(id = hexagram.nameRes)
    val shape = RoundedCornerShape(18.dp)

    MysticCard(
        modifier = modifier
            .clip(shape)
            .clickable(onClick = onClick),
        cornerRadius = 18.dp,
        borderColor = accentColor.copy(alpha = 0.55f),
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = roleLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Outlined.AutoStories,
                    contentDescription = stringResource(
                        id = R.string.yijing_inspect_hex_desc,
                        hexagram.number,
                        hexName
                    ),
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "#${hexagram.number} • ${hexagram.pinyin}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = OrakniumTextSecondary
            )

            Spacer(modifier = Modifier.height(8.dp))

            YiJingHexagramCanvas(
                lines = lines,
                showGhostSlots = false,
                showMutantMarkers = focusLineNumbers.isNotEmpty() || lines.any { it.isMutant },
                focusLineNumbers = focusLineNumbers,
                accentColor = accentColor,
                modifier = Modifier.size(width = 88.dp, height = 78.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = hexName,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = OrakniumTextPrimary,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(id = hexagram.trigramsRes),
                style = MaterialTheme.typography.labelSmall,
                color = accentColor,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (badgeText != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = OrakniumSurfaceElevated,
                    border = BorderStroke(1.dp, OrakniumEmerald.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = OrakniumEmerald,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HiddenFigureMiniTile(
    title: String,
    subtitle: String,
    hexagram: YiJingHexagram,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)
    Surface(
        modifier = modifier
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        color = OrakniumSurfaceElevated.copy(alpha = 0.78f),
        border = BorderStroke(1.dp, OrakniumEmerald.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            YiJingPolarityLinesCanvas(
                linesYang = hexagram.linesBinary,
                accentColor = OrakniumEmerald,
                modifier = Modifier.size(width = 34.dp, height = 34.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumEmerald,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "#${hexagram.number} ${stringResource(id = hexagram.nameRes)}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = OrakniumTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = OrakniumTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Displays the 3-block Yi Jing synthesis (Climate, Tipping Point & Hidden Engine, Perspective & Counsel)
 * and the expandable/selectable 6-line structural breakdown (1 -> 6).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun YiJingSynthesisAndDetailSection(
    evaluation: YiJingReadingEvaluation,
    selectedLineNumber: Int?,
    onSelectLine: (Int) -> Unit,
    entropySnapshot: EntropySnapshot?,
    onEntropyBadgeClick: () -> Unit,
    onInspectHexagram: (YiJingHexagram) -> Unit,
    modifier: Modifier = Modifier
) {
    val initialHex = evaluation.initialHexagram
    val mutatedHex = evaluation.mutatedHexagram
    val synthesis = evaluation.reading.synthesis

    val narrativeText = when (synthesis.narrativeKey) {
        "YIJING_NARRATIVE_YANG_DOMINANT" -> stringResource(
            id = yiJingNarrativeRes(synthesis.narrativeKey),
            evaluation.yangCount
        )
        "YIJING_NARRATIVE_YIN_DOMINANT" -> stringResource(
            id = yiJingNarrativeRes(synthesis.narrativeKey),
            evaluation.yinCount
        )
        "YIJING_NARRATIVE_MAJOR_MUTATION" -> stringResource(
            id = yiJingNarrativeRes(synthesis.narrativeKey),
            evaluation.mutantLineNumbers.size
        )
        "YIJING_NARRATIVE_STILLNESS" -> stringResource(id = yiJingNarrativeRes(synthesis.narrativeKey))
        else -> stringResource(
            id = yiJingNarrativeRes(synthesis.narrativeKey),
            evaluation.yangCount,
            evaluation.yinCount
        )
    }

    val mutantRuleText = when (evaluation.mutantRule) {
        YiJingMutantRule.ONE_MUTANT,
        YiJingMutantRule.TWO_MUTANTS -> stringResource(
            id = yiJingMutantRuleRes(evaluation.mutantRule),
            evaluation.mutantLineNumbers.joinToString(", ")
        )
        YiJingMutantRule.THREE_MUTANTS -> stringResource(
            id = yiJingMutantRuleRes(evaluation.mutantRule),
            evaluation.mutantLineNumbers.getOrNull(1)?.toString().orEmpty()
        )
        YiJingMutantRule.FOUR_MUTANTS,
        YiJingMutantRule.FIVE_MUTANTS -> stringResource(
            id = yiJingMutantRuleRes(evaluation.mutantRule),
            evaluation.focusLineNumbers.joinToString(", ")
        )
        else -> stringResource(id = yiJingMutantRuleRes(evaluation.mutantRule))
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        MysticCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 20.dp,
            borderColor = OrakniumGold.copy(alpha = 0.55f),
            contentPadding = PaddingValues(18.dp)
        ) {
            Text(
                text = stringResource(id = R.string.yijing_synthesis_section_title),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = OrakniumCyan
            )
            Spacer(modifier = Modifier.height(6.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = OrakniumSurfaceElevated,
                    border = BorderStroke(1.dp, OrakniumGold.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = stringResource(id = evaluation.method.titleRes),
                        style = MaterialTheme.typography.labelSmall,
                        color = OrakniumGold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = OrakniumSurfaceElevated,
                    border = BorderStroke(1.dp, OrakniumCyan.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = stringResource(
                            id = R.string.yijing_mutant_count_fmt,
                            evaluation.mutantLineNumbers.size
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = OrakniumCyan,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Block 1: Current Climate
            SynthesisBlock(
                title = stringResource(id = R.string.yijing_synthesis_climate_label),
                accent = OrakniumGold,
                headline = "#${initialHex.number} ${stringResource(id = initialHex.nameRes)} — ${stringResource(id = initialHex.themeRes)}",
                body = buildString {
                    append(
                        stringResource(
                            id = R.string.yijing_trigram_dialogue_fmt,
                            stringResource(id = initialHex.lowerTrigram.nameRes),
                            stringResource(id = initialHex.lowerTrigram.imageRes),
                            stringResource(id = initialHex.upperTrigram.nameRes),
                            stringResource(id = initialHex.upperTrigram.imageRes)
                        )
                    )
                    append(" ")
                    append(stringResource(id = initialHex.judgmentRes))
                }
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = OrakniumGold.copy(alpha = 0.18f)
            )

            // Block 2: Tipping Point & Hidden Spring
            SynthesisBlock(
                title = stringResource(id = R.string.yijing_synthesis_tipping_label),
                accent = OrakniumCyan,
                headline = "${stringResource(id = R.string.yijing_nuclear_hex_label)}: #${evaluation.nuclearHexagram.number} ${stringResource(id = evaluation.nuclearHexagram.nameRes)}",
                body = "$mutantRuleText ${stringResource(id = evaluation.nuclearHexagram.themeRes)}."
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = OrakniumGold.copy(alpha = 0.18f)
            )

            // Block 3: Perspective & Counsel
            val perspectiveTarget = mutatedHex ?: initialHex
            SynthesisBlock(
                title = stringResource(id = R.string.yijing_synthesis_perspective_label),
                accent = OrakniumEmerald,
                headline = "#${perspectiveTarget.number} ${stringResource(id = perspectiveTarget.nameRes)} — ${stringResource(id = perspectiveTarget.themeRes)}",
                body = "$narrativeText ${stringResource(id = perspectiveTarget.judgmentRes)}"
            )

            if (entropySnapshot != null) {
                Spacer(modifier = Modifier.height(14.dp))
                EntropyBadgeChip(
                    snapshot = entropySnapshot,
                    onClick = onEntropyBadgeClick
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(id = R.string.yijing_details_section_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = OrakniumGold
            )
            IconButton(onClick = { onInspectHexagram(initialHex) }) {
                Icon(
                    imageVector = Icons.Outlined.AutoStories,
                    contentDescription = stringResource(
                        id = R.string.yijing_inspect_hex_desc,
                        initialHex.number,
                        stringResource(id = initialHex.nameRes)
                    ),
                    tint = OrakniumGold
                )
            }
        }

        val allLinesText = stringResource(id = initialHex.linesRes)
        evaluation.lines.forEachIndexed { index, lineValue ->
            val lineNumber = index + 1
            val isFocus = lineNumber in evaluation.focusLineNumbers
            val isSelected = selectedLineNumber == lineNumber
            YiJingLineDetailCard(
                lineNumber = lineNumber,
                lineValue = lineValue,
                isFocus = isFocus,
                isSelected = isSelected,
                lineSummary = extractHexagramLineSummary(allLinesText, lineNumber),
                onClick = { onSelectLine(lineNumber) }
            )
        }
    }
}

@Composable
private fun SynthesisBlock(
    title: String,
    accent: Color,
    headline: String,
    body: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = accent
        )
        Text(
            text = headline,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = OrakniumTextPrimary
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = OrakniumTextSecondary
        )
    }
}

@Composable
private fun YiJingLineDetailCard(
    lineNumber: Int,
    lineValue: YiJingLineValue,
    isFocus: Boolean,
    isSelected: Boolean,
    lineSummary: String,
    onClick: () -> Unit
) {
    val accent = when {
        lineValue.isMutant -> OrakniumCyan
        isFocus -> OrakniumEmerald
        else -> OrakniumGold
    }
    val borderColor = when {
        isSelected -> accent
        isFocus -> accent.copy(alpha = 0.65f)
        else -> accent.copy(alpha = 0.28f)
    }
    val shape = RoundedCornerShape(16.dp)

    MysticCard(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onClick),
        cornerRadius = 16.dp,
        borderColor = borderColor,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            YiJingPolarityLinesCanvas(
                linesYang = listOf(lineValue.isYang),
                accentColor = accent,
                modifier = Modifier.size(width = 36.dp, height = 16.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(id = yiJingSlotTitleRes(lineNumber - 1)),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumTextPrimary
                )
                Text(
                    text = stringResource(id = lineValue.labelRes),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = accent
                )
            }
            if (isFocus) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = OrakniumSurfaceElevated,
                    border = BorderStroke(1.dp, OrakniumEmerald.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = stringResource(id = R.string.yijing_focus_line_badge),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = OrakniumEmerald,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = lineSummary,
            style = MaterialTheme.typography.bodyMedium,
            color = OrakniumTextPrimary
        )
    }
}
