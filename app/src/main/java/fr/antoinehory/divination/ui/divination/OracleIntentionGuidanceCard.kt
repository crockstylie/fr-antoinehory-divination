package fr.antoinehory.divination.ui.divination

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.ui.common.MysticCard
import fr.antoinehory.divination.ui.theme.DivinationAppTheme
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary

/**
 * Reusable ritual & mental-focus guidance banner displayed inside every divination
 * drawing tray so the practitioner knows what question to hold or mindset to keep
 * for the selected art and spread.
 */
@Composable
fun OracleIntentionGuidanceCard(
    guidanceText: String,
    guidanceKey: String,
    modifier: Modifier = Modifier
) {
    var isExpanded by rememberSaveable(guidanceKey) { mutableStateOf(true) }

    MysticCard(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize()
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                role = Role.Button,
                onClickLabel = stringResource(
                    id = if (isExpanded) {
                        R.string.oracle_draw_intention_collapse_desc
                    } else {
                        R.string.oracle_draw_intention_expand_desc
                    }
                )
            ) {
                isExpanded = !isExpanded
            },
        cornerRadius = 16.dp,
        borderColor = OrakniumCyan.copy(alpha = 0.38f),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Outlined.SelfImprovement,
                    contentDescription = null,
                    tint = OrakniumCyan,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(id = R.string.oracle_draw_intention_title),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumCyan
                )
            }
            Icon(
                imageVector = if (isExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                contentDescription = stringResource(
                    id = if (isExpanded) {
                        R.string.oracle_draw_intention_collapse_desc
                    } else {
                        R.string.oracle_draw_intention_expand_desc
                    }
                ),
                tint = OrakniumTextSecondary,
                modifier = Modifier.size(20.dp)
            )
        }

        AnimatedVisibility(visible = isExpanded) {
            Text(
                text = guidanceText,
                style = MaterialTheme.typography.bodySmall,
                color = OrakniumTextPrimary.copy(alpha = 0.92f),
                modifier = Modifier.padding(top = 6.dp)
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A0736)
@Composable
private fun OracleIntentionGuidanceCardPreview() {
    DivinationAppTheme {
        OracleIntentionGuidanceCard(
            guidanceText = "Take a calm breath, clear your mind, and hold an open question as you pick your stone.",
            guidanceKey = "preview",
            modifier = Modifier.padding(16.dp)
        )
    }
}
