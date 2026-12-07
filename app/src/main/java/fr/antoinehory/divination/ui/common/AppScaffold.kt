package fr.antoinehory.divination.ui.common

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.ui.theme.OrakniumGold

/**
 * A reusable scaffold composable for application screens rendered over [MysticBackdrop].
 * Automatically switches Hub navigation between [BottomAppNavigationBar] (`< 600.dp`)
 * and [HubNavigationRail] (`>= 600.dp`) when [hubDestination] is provided.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppScaffold(
    title: String,
    canNavigateBack: Boolean,
    onNavigateBack: () -> Unit,
    actions: @Composable RowScope.() -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    hubDestination: HubDestination? = null,
    onNavigateToHub: (HubDestination) -> Unit = {},
    content: @Composable (PaddingValues) -> Unit
) {
    MysticBackdrop(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val railDestination = if (maxWidth >= 600.dp) hubDestination else null

            if (railDestination != null) {
                Row(modifier = Modifier.fillMaxSize()) {
                    HubNavigationRail(
                        currentDestination = railDestination,
                        onNavigateToHub = onNavigateToHub
                    )
                    Scaffold(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentWindowInsets = WindowInsets.safeDrawing.only(
                            WindowInsetsSides.End + WindowInsetsSides.Vertical
                        ),
                        containerColor = Color.Transparent,
                        topBar = {
                            AppScaffoldTopBar(
                                title = title,
                                canNavigateBack = canNavigateBack,
                                onNavigateBack = onNavigateBack,
                                actions = actions
                            )
                        },
                        floatingActionButton = floatingActionButton
                    ) { innerPadding ->
                        content(innerPadding)
                    }
                }
            } else {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    contentWindowInsets = WindowInsets.safeDrawing,
                    containerColor = Color.Transparent,
                    topBar = {
                        AppScaffoldTopBar(
                            title = title,
                            canNavigateBack = canNavigateBack,
                            onNavigateBack = onNavigateBack,
                            actions = actions
                        )
                    },
                    bottomBar = {
                        if (hubDestination != null) {
                            BottomAppNavigationBar(
                                currentDestination = hubDestination,
                                onNavigateToHub = onNavigateToHub
                            )
                        } else {
                            bottomBar()
                        }
                    },
                    floatingActionButton = floatingActionButton
                ) { innerPadding ->
                    content(innerPadding)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppScaffoldTopBar(
    title: String,
    canNavigateBack: Boolean,
    onNavigateBack: () -> Unit,
    actions: @Composable RowScope.() -> Unit
) {
    Column {
        CenterAlignedTopAppBar(
            title = {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = OrakniumGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            navigationIcon = {
                if (canNavigateBack) {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(id = R.string.navigation_back_description),
                            tint = OrakniumGold
                        )
                    }
                }
            },
            actions = actions,
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Transparent,
                titleContentColor = OrakniumGold,
                navigationIconContentColor = OrakniumGold,
                actionIconContentColor = OrakniumGold
            )
        )
        HorizontalDivider(
            color = OrakniumGold.copy(alpha = 0.16f),
            thickness = 1.dp
        )
    }
}
