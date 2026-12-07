package fr.antoinehory.divination.ui.divination.astragalomancy

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalAuguryGrade
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalFace
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalSpreadType
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalomancyCodexProvider
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalomancyEvaluation
import fr.antoinehory.divination.domain.model.EntropySnapshot
import fr.antoinehory.divination.ui.common.EntropyBadgeChip
import fr.antoinehory.divination.ui.common.MysticCard
import fr.antoinehory.divination.ui.theme.OrakniumBackground
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumEmerald
import fr.antoinehory.divination.ui.theme.OrakniumError
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary

/**
 * Interactive visual marble table + selected knucklebone inspector for Astragalomancy.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AstragalomancyBoardSection(
    evaluation: AstragalomancyEvaluation,
    selectedBoneSlotIndex: Int,
    animateCast: Boolean,
    onSelectBoneSlot: (Int) -> Unit,
    onInspectCodexEntry: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val gradeColor = auguryGradeColor(evaluation.grade)
    val sortedTupleText = evaluation.sortedFaces.joinToString(" · ") { it.value.toString() }
    val rawTupleText = evaluation.tokens.joinToString("-") { it.face.value.toString() }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        MysticCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 18.dp,
            borderColor = gradeColor.copy(alpha = 0.55f),
            contentPadding = PaddingValues(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(id = evaluation.spread.astragalTitleRes),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = OrakniumCyan
                    )
                    Text(
                        text = stringResource(id = evaluation.titleRes),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = OrakniumGold
                    )
                }
                IconButton(
                    onClick = {
                        evaluation.canonicalCodexEntryId()?.let(onInspectCodexEntry)
                    }
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoStories,
                        contentDescription = stringResource(
                            id = R.string.astragal_inspect_symbol_desc,
                            stringResource(id = evaluation.titleRes)
                        ),
                        tint = gradeColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AstragalBadgePill(
                    label = stringResource(id = evaluation.grade.labelRes),
                    accent = gradeColor
                )
                AstragalBadgePill(
                    label = stringResource(id = R.string.astragal_sum_fmt, evaluation.sum),
                    accent = OrakniumGold
                )
                AstragalBadgePill(
                    label = stringResource(
                        id = if (evaluation.realisticPhysics) {
                            R.string.astragal_physics_badge_realistic
                        } else {
                            R.string.astragal_physics_badge_uniform
                        }
                    ),
                    accent = OrakniumCyan
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "${stringResource(id = R.string.astragal_deity_label)}: ${stringResource(id = evaluation.deity.nameRes)}",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = OrakniumTextPrimary
            )
            Text(
                text = "${stringResource(id = R.string.astragal_sorted_faces_label)}: $sortedTupleText" +
                    if (evaluation.spread == AstragalSpreadType.ALPHABET_24) "  ($rawTupleText)" else "",
                style = MaterialTheme.typography.labelMedium,
                color = OrakniumTextSecondary
            )
        }

        AstragalTableCanvas(
            tokens = evaluation.tokens,
            selectedSlotIndex = selectedBoneSlotIndex,
            animateCast = animateCast,
            onSelectBoneSlot = onSelectBoneSlot
        )

        val selectedToken = evaluation.tokens.firstOrNull { it.slotIndex == selectedBoneSlotIndex }
            ?: evaluation.tokens.firstOrNull()
        if (selectedToken != null) {
            SelectedBoneInspectorCard(
                slotIndex = selectedToken.slotIndex,
                face = selectedToken.face,
                realisticPhysics = evaluation.realisticPhysics,
                onInspect = {
                    onInspectCodexEntry("${AstragalomancyCodexProvider.ENTRY_PREFIX_FACE}${selectedToken.face.name}")
                }
            )
        }
    }
}

@Composable
private fun SelectedBoneInspectorCard(
    slotIndex: Int,
    face: AstragalFace,
    realisticPhysics: Boolean,
    onInspect: () -> Unit
) {
    val faceName = stringResource(id = face.nameRes)
    val accent = when (face) {
        AstragalFace.KOOS_6 -> OrakniumGold
        AstragalFace.CHIOS_1 -> OrakniumCyan
        AstragalFace.PRANES_4 -> OrakniumEmerald
        AstragalFace.HYPTIOS_3 -> OrakniumTextPrimary
    }
    val pct = if (realisticPhysics) {
        (face.realisticWeight * 100).toInt()
    } else {
        (face.equiprobableWeight * 100).toInt()
    }

    MysticCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 16.dp,
        borderColor = accent.copy(alpha = 0.45f),
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(OrakniumBackground.copy(alpha = 0.88f))
                    .border(1.4.dp, accent.copy(alpha = 0.65f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = face.drawableRes),
                    contentDescription = faceName,
                    modifier = Modifier.size(34.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${stringResource(id = R.string.astragal_selected_bone_fmt, slotIndex + 1)} • $faceName",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
                Text(
                    text = "${stringResource(id = face.greekNameRes)} • ${stringResource(id = face.latinNameRes)} ($pct%)",
                    style = MaterialTheme.typography.labelSmall,
                    color = OrakniumTextSecondary
                )
            }
            IconButton(onClick = onInspect) {
                Icon(
                    imageVector = Icons.Outlined.AutoStories,
                    contentDescription = stringResource(id = R.string.astragal_inspect_symbol_desc, faceName),
                    tint = accent
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(id = face.meaningRes),
            style = MaterialTheme.typography.bodySmall,
            color = OrakniumTextPrimary
        )
    }
}

/**
 * Synthesis, structural pattern, domain focus / Greek acrostic verse, and SHA-256 entropy card
 * for Astragalomancy readings.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AstragalomancySynthesisAndDetailSection(
    evaluation: AstragalomancyEvaluation,
    onInspectCodexEntry: (String) -> Unit,
    entropySnapshot: EntropySnapshot?,
    onEntropyBadgeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gradeColor = auguryGradeColor(evaluation.grade)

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(id = R.string.astragal_synthesis_title),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = OrakniumCyan
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(id = evaluation.titleRes),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = OrakniumGold
                    )
                }

                evaluation.greekLetter?.let { letter ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = OrakniumSurfaceElevated,
                        border = BorderStroke(1.2.dp, gradeColor.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = letter.glyph,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = gradeColor,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(id = evaluation.keywordsRes),
                style = MaterialTheme.typography.labelLarge,
                color = OrakniumCyan
            )

            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AstragalBadgePill(
                    label = stringResource(id = evaluation.grade.labelRes),
                    accent = gradeColor
                )
                AstragalBadgePill(
                    label = stringResource(id = evaluation.structurePattern.labelRes),
                    accent = OrakniumGold
                )
                evaluation.recommendedDomain?.let { domain ->
                    AstragalBadgePill(
                        label = stringResource(id = domain.labelRes),
                        accent = OrakniumEmerald
                    )
                }
            }

            evaluation.greekLetter?.let { letter ->
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(id = R.string.astragal_acrostic_word_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = OrakniumTextSecondary
                )
                Text(
                    text = stringResource(id = letter.resBundle.wordRes),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = OrakniumTextPrimary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(id = evaluation.sentenceRes),
                style = MaterialTheme.typography.bodyMedium,
                color = OrakniumTextPrimary
            )

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(id = R.string.astragal_advice_label),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = OrakniumEmerald
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stringResource(id = evaluation.adviceRes),
                style = MaterialTheme.typography.bodyMedium,
                color = OrakniumTextPrimary
            )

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

        // For Greek Acrostic throws, also surface the underlying 4-bone Boura sanctuary context
        if (evaluation.spread == AstragalSpreadType.ALPHABET_24 && evaluation.bouraEntry != null) {
            val boura = evaluation.bouraEntry
            val bouraTitle = stringResource(id = boura.resBundle.titleRes)
            MysticCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 16.dp,
                borderColor = OrakniumCyan.copy(alpha = 0.40f),
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(id = R.string.astragal_spread_boura_title),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = OrakniumCyan
                        )
                        Text(
                            text = bouraTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = OrakniumGold
                        )
                    }
                    IconButton(
                        onClick = {
                            onInspectCodexEntry("${AstragalomancyCodexProvider.ENTRY_PREFIX_BOURA}${boura.key}")
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoStories,
                            contentDescription = stringResource(id = R.string.astragal_inspect_symbol_desc, bouraTitle),
                            tint = OrakniumCyan
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(id = boura.resBundle.sentenceRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = OrakniumTextSecondary
                )
            }
        }
    }
}

private fun AstragalomancyEvaluation.canonicalCodexEntryId(): String? = when (spread) {
    AstragalSpreadType.BOURA_4 -> bouraEntry?.let {
        "${AstragalomancyCodexProvider.ENTRY_PREFIX_BOURA}${it.key}"
    }
    AstragalSpreadType.ASIA_MINOR_5 -> asiaMinorEntry?.let {
        "${AstragalomancyCodexProvider.ENTRY_PREFIX_ASIA}${it.key}"
    }
    AstragalSpreadType.ALPHABET_24 -> greekLetter?.let {
        "${AstragalomancyCodexProvider.ENTRY_PREFIX_ALPHA}${it.name}"
    }
}

@Composable
private fun AstragalBadgePill(
    label: String,
    accent: Color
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

fun auguryGradeColor(grade: AstragalAuguryGrade): Color = when (grade) {
    AstragalAuguryGrade.AUSPICIOUS -> OrakniumEmerald
    AstragalAuguryGrade.FAVORABLE -> OrakniumGold
    AstragalAuguryGrade.BALANCED -> OrakniumCyan
    AstragalAuguryGrade.CAUTION -> Color(0xFFFFB74D)
    AstragalAuguryGrade.UNFAVORABLE -> OrakniumError
}
