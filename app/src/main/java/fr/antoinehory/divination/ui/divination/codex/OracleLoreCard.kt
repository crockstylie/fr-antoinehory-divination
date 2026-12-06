package fr.antoinehory.divination.ui.divination.codex

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.ui.common.MysticCard
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumEmerald
import fr.antoinehory.divination.ui.theme.OrakniumGold

/**
 * Collapsible "History & Usage" card embedded at the top of [OracleCodexScreen].
 */
@Composable
fun OracleLoreCard(
    lore: ResolvedOracleLore,
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    modifier: Modifier = Modifier
) {
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "LoreChevronRotation"
    )
    val shape = RoundedCornerShape(18.dp)

    MysticCard(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onToggleExpanded),
        cornerRadius = 18.dp,
        borderColor = OrakniumGold.copy(alpha = if (expanded) 0.55f else 0.30f),
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.AutoStories,
                    contentDescription = null,
                    tint = OrakniumGold,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(id = R.string.codex_lore_card_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumGold
                )
            }
            Icon(
                imageVector = Icons.Outlined.ExpandMore,
                contentDescription = null,
                tint = OrakniumGold,
                modifier = Modifier
                    .size(22.dp)
                    .graphicsLayer { rotationZ = chevronRotation }
            )
        }

        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LoreSectionBlock(
                    heading = stringResource(id = R.string.codex_lore_history_label),
                    body = stringResource(id = lore.historyRes),
                    accent = OrakniumGold
                )
                LoreSectionBlock(
                    heading = stringResource(id = R.string.codex_lore_usage_label),
                    body = stringResource(id = lore.usageGuideRes),
                    accent = OrakniumCyan
                )
                LoreSectionBlock(
                    heading = stringResource(id = R.string.codex_lore_rules_label),
                    body = stringResource(id = lore.rulesSummaryRes),
                    accent = OrakniumGold
                )
                LoreSectionBlock(
                    heading = stringResource(id = R.string.codex_lore_tips_label),
                    body = stringResource(id = lore.tipsRes),
                    accent = OrakniumEmerald
                )
                Spacer(modifier = Modifier.height(2.dp))
            }
        }
    }
}
