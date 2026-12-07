package fr.antoinehory.divination.ui.divination.kaucim

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.domain.divination.kaucim.KauCimFortuneGrade
import fr.antoinehory.divination.domain.divination.kaucim.KauCimLot
import fr.antoinehory.divination.domain.divination.kaucim.KauCimTopic
import fr.antoinehory.divination.ui.common.MysticCard
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumEmerald
import fr.antoinehory.divination.ui.theme.OrakniumError
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumSurface
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary

/**
 * Traditional Taoist Qianshi temple slip rendered in dark Mystic Arcana parchment,
 * featuring the red seal fortune stamp (`上上`..`下下`), historical title, 4-line poetic quatrain,
 * and the 4-domain Jieqian thematic guidance grid.
 */
@Composable
fun QianshiPaperCard(
    lot: KauCimLot,
    highlightedTopic: KauCimTopic,
    onInspectLot: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bundle = lot.resBundle
    val sealColor = fortuneGradeColor(lot.grade)
    val templeCrimson = Color(0xFFB71C1C)

    MysticCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 20.dp,
        borderColor = OrakniumGold.copy(alpha = 0.55f),
        contentPadding = PaddingValues(16.dp)
    ) {
        // Header: Stick emblem + Number + Chinese numeral + Crimson Seal + Codex inspect
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_kau_cim_stick),
                contentDescription = null,
                modifier = Modifier.size(44.dp)
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${stringResource(id = R.string.kau_cim_lot_number_fmt, lot.number)} • ${lot.chineseNumeral}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumCyan
                )
                Text(
                    text = stringResource(id = bundle.titleRes),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumGold
                )
            }

            // Red Temple Fortune Seal (Sceau Rouge)
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = templeCrimson.copy(alpha = 0.22f),
                border = BorderStroke(1.5.dp, templeCrimson)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = lot.grade.chineseBadge,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFFF8A80)
                    )
                    Text(
                        text = stringResource(id = lot.grade.labelRes),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = sealColor
                    )
                }
            }

            IconButton(onClick = onInspectLot) {
                Icon(
                    imageVector = Icons.Outlined.AutoStories,
                    contentDescription = stringResource(id = R.string.kau_cim_inspect_lot_desc, lot.number),
                    tint = OrakniumGold
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(id = bundle.keywordsRes),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = OrakniumCyan
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Classical 4-verse Quatrain
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            OrakniumSurfaceElevated.copy(alpha = 0.92f),
                            OrakniumSurface.copy(alpha = 0.96f)
                        )
                    )
                )
                .border(1.dp, OrakniumGold.copy(alpha = 0.30f), RoundedCornerShape(14.dp))
                .padding(14.dp)
        ) {
            Text(
                text = stringResource(id = R.string.kau_cim_poem_section_title),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = OrakniumGold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(id = bundle.poemRes),
                style = MaterialTheme.typography.bodyMedium,
                fontStyle = FontStyle.Italic,
                color = OrakniumTextPrimary
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = OrakniumGold.copy(alpha = 0.20f))
        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = stringResource(id = R.string.kau_cim_jieqian_section_title),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = OrakniumGold
        )
        Spacer(modifier = Modifier.height(8.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            JieqianDomainRow(
                topic = KauCimTopic.CAREER,
                bodyRes = bundle.careerRes,
                isHighlighted = highlightedTopic == KauCimTopic.CAREER
            )
            JieqianDomainRow(
                topic = KauCimTopic.LOVE,
                bodyRes = bundle.loveRes,
                isHighlighted = highlightedTopic == KauCimTopic.LOVE
            )
            JieqianDomainRow(
                topic = KauCimTopic.FINANCE,
                bodyRes = bundle.financeRes,
                isHighlighted = highlightedTopic == KauCimTopic.FINANCE
            )
            JieqianDomainRow(
                topic = KauCimTopic.HEALTH_TRAVEL,
                bodyRes = bundle.healthTravelRes,
                isHighlighted = highlightedTopic == KauCimTopic.HEALTH_TRAVEL
            )
        }
    }
}

@Composable
private fun JieqianDomainRow(
    topic: KauCimTopic,
    @StringRes bodyRes: Int,
    isHighlighted: Boolean
) {
    val accent = if (isHighlighted) OrakniumGold else OrakniumCyan
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = if (isHighlighted) {
            OrakniumGold.copy(alpha = 0.10f)
        } else {
            OrakniumSurfaceElevated.copy(alpha = 0.65f)
        },
        border = BorderStroke(
            width = if (isHighlighted) 1.4.dp else 1.dp,
            color = accent.copy(alpha = if (isHighlighted) 0.72f else 0.24f)
        )
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(
                text = stringResource(id = topic.labelRes),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = accent
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stringResource(id = bodyRes),
                style = MaterialTheme.typography.bodySmall,
                color = if (isHighlighted) OrakniumTextPrimary else OrakniumTextSecondary
            )
        }
    }
}

fun fortuneGradeColor(grade: KauCimFortuneGrade): Color = when (grade) {
    KauCimFortuneGrade.SHANG_SHANG -> OrakniumEmerald
    KauCimFortuneGrade.SHANG_JI -> OrakniumGold
    KauCimFortuneGrade.ZHONG_JI -> OrakniumCyan
    KauCimFortuneGrade.ZHONG_PING -> Color(0xFFFFB74D)
    KauCimFortuneGrade.XIA_XIA -> OrakniumError
}
