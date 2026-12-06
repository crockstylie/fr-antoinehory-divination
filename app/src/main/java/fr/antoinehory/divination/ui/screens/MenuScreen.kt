package fr.antoinehory.divination.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.ui.common.BottomAppNavigationBar
import fr.antoinehory.divination.ui.common.MysticBackdrop
import fr.antoinehory.divination.ui.common.MysticCard
import fr.antoinehory.divination.ui.common.MysticIconBadge
import fr.antoinehory.divination.ui.theme.DivinationAppTheme
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary

/**
 * Main hub screen of Oraknium presenting the Arcane Crest and the divination mini-games & oracle spreads.
 */
@Composable
fun MenuScreen(
    onNavigateToMagicBall: () -> Unit,
    onNavigateToCoinFlip: () -> Unit,
    onNavigateToRockPaperScissors: () -> Unit,
    onNavigateToDiceRoll: () -> Unit,
    onNavigateToRunes: () -> Unit = {},
    onNavigateToInfo: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToStats: () -> Unit
) {
    MysticBackdrop(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = Color.Transparent,
            bottomBar = {
                BottomAppNavigationBar(
                    onSettingsClick = onNavigateToSettings,
                    onStatsClick = onNavigateToStats,
                    onInfoClick = onNavigateToInfo
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .consumeWindowInsets(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_launcher_foreground_mystic),
                    contentDescription = null,
                    modifier = Modifier.size(96.dp)
                )

                Text(
                    text = stringResource(id = R.string.menu_title_header),
                    style = MaterialTheme.typography.displaySmall,
                    color = OrakniumGold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(id = R.string.menu_tagline),
                    style = MaterialTheme.typography.bodyMedium,
                    color = OrakniumTextSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                Column(
                    modifier = Modifier
                        .widthIn(max = 520.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ArcaneGameCard(
                        title = stringResource(id = R.string.menu_button_magic_ball),
                        subtitle = stringResource(id = R.string.menu_subtitle_magic_ball),
                        drawableRes = R.drawable.magic_ball_default,
                        tintDrawableWithAccent = true,
                        accentColor = OrakniumCyan,
                        onClick = onNavigateToMagicBall
                    )
                    ArcaneGameCard(
                        title = stringResource(id = R.string.menu_button_coin_flip),
                        subtitle = stringResource(id = R.string.menu_subtitle_coin_flip),
                        drawableRes = R.drawable.ic_heads,
                        tintDrawableWithAccent = false,
                        accentColor = OrakniumGold,
                        onClick = onNavigateToCoinFlip
                    )
                    ArcaneGameCard(
                        title = stringResource(id = R.string.menu_button_rps),
                        subtitle = stringResource(id = R.string.menu_subtitle_rps),
                        drawableRes = R.drawable.ic_rps_scissors,
                        tintDrawableWithAccent = false,
                        accentColor = OrakniumCyan,
                        onClick = onNavigateToRockPaperScissors
                    )
                    ArcaneGameCard(
                        title = stringResource(id = R.string.menu_button_dice_roll),
                        subtitle = stringResource(id = R.string.menu_subtitle_dice_roll),
                        iconVector = Icons.Outlined.Casino,
                        accentColor = OrakniumGold,
                        onClick = onNavigateToDiceRoll
                    )
                    ArcaneGameCard(
                        title = stringResource(id = R.string.menu_button_runes),
                        subtitle = stringResource(id = R.string.menu_subtitle_runes),
                        drawableRes = R.drawable.ic_rune_menu_emblem,
                        tintDrawableWithAccent = true,
                        accentColor = OrakniumCyan,
                        onClick = onNavigateToRunes
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun ArcaneGameCard(
    title: String,
    subtitle: String,
    accentColor: Color,
    onClick: () -> Unit,
    @DrawableRes drawableRes: Int? = null,
    tintDrawableWithAccent: Boolean = false,
    iconVector: ImageVector? = null
) {
    val cardShape = RoundedCornerShape(20.dp)
    MysticCard(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .clickable(onClick = onClick),
        cornerRadius = 20.dp,
        borderColor = accentColor.copy(alpha = 0.42f),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MysticIconBadge(size = 50.dp, accentColor = accentColor) {
                when {
                    iconVector != null -> Icon(
                        imageVector = iconVector,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(28.dp)
                    )
                    drawableRes != null && tintDrawableWithAccent -> Icon(
                        painter = painterResource(id = drawableRes),
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(28.dp)
                    )
                    drawableRes != null -> Image(
                        painter = painterResource(id = drawableRes),
                        contentDescription = null,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumTextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = OrakniumTextSecondary
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Preview(showBackground = true, name = "Menu Screen Portrait")
@Composable
fun MenuScreenPreviewPortrait() {
    DivinationAppTheme {
        MenuScreen({}, {}, {}, {}, {}, {}, {}, {})
    }
}

@Preview(showBackground = true, widthDp = 720, heightDp = 360, name = "Menu Screen Landscape")
@Composable
fun MenuScreenPreviewLandscape() {
    DivinationAppTheme {
        MenuScreen({}, {}, {}, {}, {}, {}, {}, {})
    }
}
