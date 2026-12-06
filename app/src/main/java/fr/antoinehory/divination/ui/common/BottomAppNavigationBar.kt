package fr.antoinehory.divination.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.BottomAppBarDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.ui.theme.OrakniumBackground
import fr.antoinehory.divination.ui.theme.OrakniumGold

/**
 * A composable function that displays a bottom application navigation bar.
 * It includes icons for navigating to Settings, Stats, and Info sections of the app,
 * extending its background edge-to-edge behind the system navigation bar while keeping
 * its interactive row above system insets.
 *
 * @param onSettingsClick Lambda to be invoked when the Settings icon is clicked.
 * @param onStatsClick Lambda to be invoked when the Stats (Insights) icon is clicked.
 * @param onInfoClick Lambda to be invoked when the Info icon is clicked.
 * @param modifier [Modifier] to be applied to the bottom navigation bar. Defaults to [Modifier].
 * @param showSettingsButton Boolean to control the visibility and interactivity of the Settings button.
 */
@Composable
fun BottomAppNavigationBar(
    onSettingsClick: () -> Unit,
    onStatsClick: () -> Unit,
    onInfoClick: () -> Unit,
    modifier: Modifier = Modifier,
    showSettingsButton: Boolean = true
) {
    val bottomBarRowHeight = 56.dp
    val iconSize = 30.dp

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = OrakniumBackground,
        contentColor = OrakniumGold,
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(BottomAppBarDefaults.windowInsets)
        ) {
            HorizontalDivider(
                color = OrakniumGold,
                thickness = 1.dp,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(bottomBarRowHeight),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val settingsAlpha = if (showSettingsButton) 1f else 0f

                IconButton(
                    onClick = onSettingsClick,
                    enabled = showSettingsButton,
                    modifier = Modifier.alpha(settingsAlpha)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = stringResource(id = R.string.bottom_nav_settings),
                        modifier = Modifier.size(iconSize)
                    )
                }

                IconButton(onClick = onStatsClick) {
                    Icon(
                        imageVector = Icons.Filled.Insights,
                        contentDescription = stringResource(id = R.string.bottom_nav_stats),
                        modifier = Modifier.size(iconSize)
                    )
                }

                IconButton(onClick = onInfoClick) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = stringResource(id = R.string.bottom_nav_info),
                        modifier = Modifier.size(iconSize)
                    )
                }
            }
        }
    }
}
