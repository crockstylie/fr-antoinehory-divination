package fr.antoinehory.divination.ui.common

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.BottomAppBarDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.ui.theme.OrakniumDeepVoid
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary

/**
 * Bottom navigation bar with labeled mystic destinations (Settings, Stats, Info).
 * Extends edge-to-edge behind the system navigation bar while keeping touch targets above insets.
 */
@Composable
fun BottomAppNavigationBar(
    onSettingsClick: () -> Unit,
    onStatsClick: () -> Unit,
    onInfoClick: () -> Unit,
    modifier: Modifier = Modifier,
    showSettingsButton: Boolean = true
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = OrakniumDeepVoid.copy(alpha = 0.88f),
        contentColor = OrakniumGold,
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(BottomAppBarDefaults.windowInsets)
        ) {
            HorizontalDivider(
                color = OrakniumGold.copy(alpha = 0.3f),
                thickness = 1.dp,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomNavItem(
                    icon = Icons.Filled.Settings,
                    label = stringResource(id = R.string.bottom_nav_settings),
                    onClick = onSettingsClick,
                    enabled = showSettingsButton,
                    modifier = Modifier
                        .weight(1f)
                        .alpha(if (showSettingsButton) 1f else 0f)
                )

                BottomNavItem(
                    icon = Icons.Filled.Insights,
                    label = stringResource(id = R.string.bottom_nav_stats),
                    onClick = onStatsClick,
                    modifier = Modifier.weight(1f)
                )

                BottomNavItem(
                    icon = Icons.Filled.Info,
                    label = stringResource(id = R.string.bottom_nav_info),
                    onClick = onInfoClick,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = OrakniumGold,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = OrakniumTextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
