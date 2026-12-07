package fr.antoinehory.divination.ui.divination.kaucim

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.domain.divination.kaucim.JiaobeiResult
import fr.antoinehory.divination.domain.divination.kaucim.KauCimEvaluation
import fr.antoinehory.divination.domain.model.EntropySnapshot
import fr.antoinehory.divination.ui.common.EntropyBadgeChip
import fr.antoinehory.divination.ui.common.MysticCard
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumEmerald
import fr.antoinehory.divination.ui.theme.OrakniumError
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary

/**
 * Primary Qianshi temple slip card + Jiaobei confirmation history trail.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KauCimResultBoardSection(
    evaluation: KauCimEvaluation,
    onInspectLot: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        QianshiPaperCard(
            lot = evaluation.lot,
            highlightedTopic = evaluation.topic,
            onInspectLot = onInspectLot
        )

        MysticCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 16.dp,
            borderColor = OrakniumCyan.copy(alpha = 0.35f),
            contentPadding = PaddingValues(14.dp)
        ) {
            Text(
                text = stringResource(id = R.string.kau_cim_jiaobei_trail_title),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = OrakniumCyan
            )
            Spacer(modifier = Modifier.height(8.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (!evaluation.spread.requiresJiaobeiConfirmation) {
                    TrailBadge(
                        label = stringResource(id = R.string.kau_cim_jiaobei_quick_badge),
                        accent = OrakniumGold
                    )
                } else if (evaluation.wasDirectBypass) {
                    TrailBadge(
                        label = stringResource(id = R.string.kau_cim_jiaobei_direct_badge),
                        accent = OrakniumGold
                    )
                }

                evaluation.jiaobeiThrows.forEach { outcome ->
                    val accent = when (outcome) {
                        JiaobeiResult.SHENG_JIAO -> OrakniumEmerald
                        JiaobeiResult.XIAO_JIAO -> OrakniumGold
                        JiaobeiResult.YIN_JIAO -> OrakniumError
                    }
                    TrailBadge(
                        label = "${outcome.chineseTitle} · ${stringResource(id = outcome.nameRes)}",
                        accent = accent
                    )
                }

                if (evaluation.rejectedLotsCount > 0) {
                    TrailBadge(
                        label = stringResource(id = R.string.kau_cim_rejected_count_fmt, evaluation.rejectedLotsCount),
                        accent = OrakniumError
                    )
                }
            }
        }
    }
}

/**
 * Taoist Wu Wei synthesis card + SHA-256 hardware entropy trace badge.
 */
@Composable
fun KauCimSynthesisSection(
    evaluation: KauCimEvaluation,
    entropySnapshot: EntropySnapshot?,
    onEntropyBadgeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gradeColor = fortuneGradeColor(evaluation.grade)

    MysticCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 20.dp,
        borderColor = gradeColor.copy(alpha = 0.55f),
        contentPadding = PaddingValues(18.dp)
    ) {
        Text(
            text = stringResource(id = R.string.kau_cim_synthesis_title),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = OrakniumCyan
        )
        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "${evaluation.grade.chineseBadge} • ${stringResource(id = evaluation.grade.labelRes)}",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = gradeColor
        )
        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = stringResource(id = evaluation.grade.tempoRes),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = OrakniumGold
        )
        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = stringResource(id = evaluation.grade.adviceRes),
            style = MaterialTheme.typography.bodyMedium,
            color = OrakniumTextPrimary
        )

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "${stringResource(id = R.string.kau_cim_topic_section_title)}: ${stringResource(id = evaluation.topic.labelRes)}",
            style = MaterialTheme.typography.labelMedium,
            color = OrakniumTextSecondary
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
}

@Composable
private fun TrailBadge(
    label: String,
    accent: Color
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = OrakniumSurfaceElevated,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.50f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = accent,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}
