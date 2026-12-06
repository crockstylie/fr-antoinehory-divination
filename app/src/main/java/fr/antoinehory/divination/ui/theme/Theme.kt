package fr.antoinehory.divination.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Defines the dark color scheme for the Oraknium Mystic Arcana theme.
 */
private val OrakniumDarkColorScheme = darkColorScheme(
    primary = OrakniumGold,
    onPrimary = Color(0xFF1A0A00),
    primaryContainer = OrakniumSurfaceElevated,
    onPrimaryContainer = OrakniumGoldBright,
    secondary = OrakniumCyan,
    onSecondary = Color(0xFF001F24),
    secondaryContainer = OrakniumSurface,
    onSecondaryContainer = OrakniumTextSecondary,
    tertiary = OrakniumEmerald,
    onTertiary = Color(0xFF002112),
    background = OrakniumBackground,
    onBackground = OrakniumTextPrimary,
    surface = OrakniumSurface,
    onSurface = OrakniumTextPrimary,
    surfaceVariant = OrakniumSurfaceElevated,
    onSurfaceVariant = OrakniumTextSecondary,
    surfaceContainerHigh = OrakniumSurfaceElevated,
    outline = OrakniumGold.copy(alpha = 0.55f),
    outlineVariant = OrakniumDarkGold.copy(alpha = 0.45f),
    error = OrakniumError,
    onError = Color(0xFF1A0005)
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
