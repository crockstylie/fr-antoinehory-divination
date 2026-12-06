package fr.antoinehory.divination.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Defines the dark color scheme for the Oraknium theme.
 */
private val OrakniumDarkColorScheme = darkColorScheme(
    primary = OrakniumGold,
    onPrimary = Color.Black,
    secondary = OrakniumGold,
    onSecondary = Color.Black,
    tertiary = OrakniumGold,
    onTertiary = Color.Black,
    background = OrakniumBackground,
    onBackground = OrakniumGold,
    surface = OrakniumSurface,
    onSurface = OrakniumGold,
    outline = OrakniumGold,
    error = Color(0xFFCF6679),
    onError = Color(0xFF000000)
)

/**
 * The main theme composable for the Divination (Oraknium) application.
 * System bar styling is handled in MainActivity via enableEdgeToEdge() (ADR-011).
 */
@Composable
fun DivinationAppTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = OrakniumDarkColorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
