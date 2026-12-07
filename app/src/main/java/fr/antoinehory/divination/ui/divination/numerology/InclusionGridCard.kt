package fr.antoinehory.divination.ui.divination.numerology

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.domain.divination.numerology.ArrowStatus
import fr.antoinehory.divination.domain.divination.numerology.InclusionHouse
import fr.antoinehory.divination.domain.divination.numerology.InclusionHouseLevel
import fr.antoinehory.divination.domain.divination.numerology.PythagoreanArrow
import fr.antoinehory.divination.ui.common.MysticCard
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumEmerald
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumGoldBright
import fr.antoinehory.divination.ui.theme.OrakniumSurface
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary

/**
 * Interactive 3x3 Pythagorean Inclusion Grid (`3-6-9 / 2-5-8 / 1-4-7`)
 * with Karmic Lessons (`0`), Balanced (`1..2`), Excess (`3+`) highlighting,
 * tap-to-inspect house detail card, and Pythagorean Arrows summary.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InclusionGridCard(
    inclusionGrid: List<InclusionHouse>,
    arrows: List<PythagoreanArrow>,
    karmicLessons: List<Int>,
    excessHouses: List<Int>,
    modifier: Modifier = Modifier
) {
    val byDigit = remember(inclusionGrid) { inclusionGrid.associateBy { it.digit } }
    var selectedDigit by rememberSaveable {
        mutableIntStateOf(
            inclusionGrid.firstOrNull { it.level == InclusionHouseLevel.EMPTY }?.digit
                ?: inclusionGrid.maxByOrNull { it.count }?.digit
                ?: 1
        )
    }

    // Pythagorean Lo Shu vertical order: row 0 = 3, 6, 9; row 1 = 2, 5, 8; row 2 = 1, 4, 7
    val matrixRows = remember {
        listOf(
            listOf(3, 6, 9),
            listOf(2, 5, 8),
            listOf(1, 4, 7)
        )
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        MysticCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 18.dp,
            borderColor = OrakniumGold.copy(alpha = 0.4f),
            contentPadding = PaddingValues(16.dp)
        ) {
            Text(
                text = stringResource(id = R.string.num_inclusion_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = OrakniumGold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(id = R.string.num_inclusion_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = OrakniumTextSecondary
            )
            Spacer(modifier = Modifier.height(10.dp))

            // Legend
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                LegendPill(stringResource(id = R.string.num_inclusion_legend_empty), OrakniumCyan)
                LegendPill(stringResource(id = R.string.num_inclusion_legend_balanced), OrakniumEmerald)
                LegendPill(stringResource(id = R.string.num_inclusion_legend_excess), OrakniumGoldBright)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 3x3 Matrix
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                matrixRows.forEach { rowDigits ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowDigits.forEach { digit ->
                            val house = byDigit[digit] ?: InclusionHouse(digit, 0, InclusionHouseLevel.EMPTY)
                            val isSelected = selectedDigit == digit
                            InclusionMatrixCell(
                                house = house,
                                selected = isSelected,
                                onClick = { selectedDigit = digit },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Selected House Inspection Card
            val inspectedHouse = byDigit[selectedDigit] ?: InclusionHouse(selectedDigit, 0, InclusionHouseLevel.EMPTY)
            val inspectedAccent = when (inspectedHouse.level) {
                InclusionHouseLevel.EMPTY -> OrakniumCyan
                InclusionHouseLevel.BALANCED -> OrakniumEmerald
                InclusionHouseLevel.EXCESS -> OrakniumGoldBright
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = OrakniumSurfaceElevated,
                border = BorderStroke(1.dp, inspectedAccent.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(id = inclusionHouseTitleRes(inspectedHouse.digit)),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = inspectedAccent
                        )
                        Text(
                            text = stringResource(id = R.string.num_inclusion_house_count_fmt, inspectedHouse.count),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = inspectedAccent
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(id = inclusionHouseMessageRes(inspectedHouse)),
                        style = MaterialTheme.typography.bodySmall,
                        color = OrakniumTextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Karmic Lessons & Excess Houses Summary
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(id = R.string.num_inclusion_karmic_lessons_title),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumCyan
                )
                Text(
                    text = if (karmicLessons.isEmpty()) {
                        stringResource(id = R.string.num_inclusion_none)
                    } else {
                        karmicLessons.joinToString(" • ")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = OrakniumTextPrimary
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = stringResource(id = R.string.num_inclusion_excess_title),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumGoldBright
                )
                Text(
                    text = if (excessHouses.isEmpty()) {
                        stringResource(id = R.string.num_inclusion_none)
                    } else {
                        excessHouses.joinToString(" • ")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = OrakniumTextPrimary
                )
            }
        }

        // Pythagorean Arrows Card
        if (arrows.isNotEmpty()) {
            MysticCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                borderColor = OrakniumCyan.copy(alpha = 0.35f),
                contentPadding = PaddingValues(16.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.num_arrows_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumCyan
                )
                Spacer(modifier = Modifier.height(10.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    arrows.forEach { arrow ->
                        val isPresent = arrow.status == ArrowStatus.PRESENT
                        val accent = if (isPresent) OrakniumGold else OrakniumCyan
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = OrakniumSurfaceElevated,
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(id = arrow.type.titleRes),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = accent,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = accent.copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = stringResource(
                                                id = if (isPresent) R.string.num_arrow_present_badge
                                                else R.string.num_arrow_missing_badge
                                            ),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = accent,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = stringResource(
                                        id = if (isPresent) arrow.type.presentRes else arrow.type.missingRes
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OrakniumTextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InclusionMatrixCell(
    house: InclusionHouse,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = when (house.level) {
        InclusionHouseLevel.EMPTY -> OrakniumCyan
        InclusionHouseLevel.BALANCED -> OrakniumEmerald
        InclusionHouseLevel.EXCESS -> OrakniumGoldBright
    }
    val shape = RoundedCornerShape(14.dp)
    val bgColor = if (selected) accent.copy(alpha = 0.18f) else OrakniumSurface

    Column(
        modifier = modifier
            .clip(shape)
            .background(bgColor)
            .border(
                width = if (selected) 1.8.dp else 1.dp,
                color = accent.copy(alpha = if (selected) 0.9f else 0.45f),
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = house.digit.toString(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = accent,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = stringResource(id = R.string.num_inclusion_house_count_fmt, house.count),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (house.count == 0) OrakniumTextSecondary else OrakniumTextPrimary
        )
    }
}

@Composable
private fun LegendPill(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = OrakniumTextSecondary
        )
    }
}
