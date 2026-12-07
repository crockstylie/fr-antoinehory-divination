package fr.antoinehory.divination.ui.common

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.ui.theme.OrakniumDeepVoid
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary

/**
 * Top-level Hub destinations displayed in the Material 3 bottom [NavigationBar] or [NavigationRail].
 */
enum class HubDestination(
    @param:StringRes val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    ORACLE(
        labelRes = R.string.bottom_nav_oracle,
        selectedIcon = Icons.Filled.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome
    ),
    STATS(
        labelRes = R.string.bottom_nav_stats,
        selectedIcon = Icons.Filled.Insights,
        unselectedIcon = Icons.Outlined.Insights
    ),
    SETTINGS(
        labelRes = R.string.bottom_nav_settings,
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings
    ),
    INFO(
        labelRes = R.string.bottom_nav_info,
        selectedIcon = Icons.Filled.Info,
        unselectedIcon = Icons.Outlined.Info
    )
}

/**
 * Material 3 bottom [NavigationBar] reserved exclusively for root Hub destinations
 * on compact widths (`< 600.dp`).
 */
@Composable
fun BottomAppNavigationBar(
    currentDestination: HubDestination,
    onNavigateToHub: (HubDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        HorizontalDivider(
            color = OrakniumGold.copy(alpha = 0.25f),
            thickness = 1.dp,
            modifier = Modifier.fillMaxWidth()
        )
        NavigationBar(
            containerColor = OrakniumDeepVoid.copy(alpha = 0.94f),
            contentColor = OrakniumGold,
            tonalElevation = 0.dp
        ) {
            HubDestination.entries.forEach { destination ->
                val selected = destination == currentDestination
                val label = stringResource(id = destination.labelRes)
                NavigationBarItem(
                    selected = selected,
                    onClick = {
                        if (!selected) {
                            onNavigateToHub(destination)
                        }
                    },
                    icon = {
                        Icon(
                            imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                            contentDescription = label,
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    label = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = OrakniumGold,
                        selectedTextColor = OrakniumGold,
                        indicatorColor = OrakniumGold.copy(alpha = 0.16f),
                        unselectedIconColor = OrakniumTextSecondary,
                        unselectedTextColor = OrakniumTextSecondary,
                        disabledIconColor = Color.Gray,
                        disabledTextColor = Color.Gray
                    )
                )
            }
        }
    }
}

/**
 * Material 3 [NavigationRail] displayed on medium/expanded widths (`>= 600.dp`)
 * for landscape phones, foldables, and tablets (Lot R2.3).
 */
@Composable
fun HubNavigationRail(
    currentDestination: HubDestination,
    onNavigateToHub: (HubDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier.fillMaxHeight()) {
        NavigationRail(
            containerColor = OrakniumDeepVoid.copy(alpha = 0.94f),
            contentColor = OrakniumGold,
            windowInsets = WindowInsets.safeDrawing.only(
                WindowInsetsSides.Start + WindowInsetsSides.Vertical
            ),
            modifier = Modifier.fillMaxHeight()
        ) {
            Spacer(modifier = Modifier.weight(1f))
            HubDestination.entries.forEach { destination ->
                val selected = destination == currentDestination
                val label = stringResource(id = destination.labelRes)
                NavigationRailItem(
                    selected = selected,
                    onClick = {
                        if (!selected) {
                            onNavigateToHub(destination)
                        }
                    },
                    icon = {
                        Icon(
                            imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                            contentDescription = label,
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    label = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    alwaysShowLabel = true,
                    colors = NavigationRailItemDefaults.colors(
                        selectedIconColor = OrakniumGold,
                        selectedTextColor = OrakniumGold,
                        indicatorColor = OrakniumGold.copy(alpha = 0.16f),
                        unselectedIconColor = OrakniumTextSecondary,
                        unselectedTextColor = OrakniumTextSecondary,
                        disabledIconColor = Color.Gray,
                        disabledTextColor = Color.Gray
                    )
                )
            }
            Spacer(modifier = Modifier.weight(1f))
        }
        VerticalDivider(
            color = OrakniumGold.copy(alpha = 0.25f),
            thickness = 1.dp,
            modifier = Modifier.fillMaxHeight()
        )
    }
}
