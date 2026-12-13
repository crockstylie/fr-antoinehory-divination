package fr.antoinehory.divination.ui.divination.conchyomancy

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.domain.divination.conchyomancy.ConchyomancySpreadType
import fr.antoinehory.divination.domain.divination.conchyomancy.OduSign
import fr.antoinehory.divination.domain.divination.conchyomancy.ShellSymbol
import fr.antoinehory.divination.domain.divination.model.DrawnSymbol
import fr.antoinehory.divination.domain.model.EntropyTrigger
import fr.antoinehory.divination.ui.common.MysticCard
import fr.antoinehory.divination.ui.common.MysticStatusPill
import fr.antoinehory.divination.ui.common.ThrowMotionMath
import fr.antoinehory.divination.ui.common.rememberActiveShakeWave
import fr.antoinehory.divination.ui.common.rememberDrawEmergence
import fr.antoinehory.divination.ui.common.rememberReducedMotionEnabled
import fr.antoinehory.divination.ui.divination.OracleIntentionGuidanceCard
import fr.antoinehory.divination.ui.theme.OrakniumBackground
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumEmerald
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumSurface
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary
import kotlin.math.hypot

/**
 * Interactive Conchyomancy ritual tray:
 * - Tap / Shake basket cast arena for Obi (4), Cross (8), and Merindinlogun (16, 1st or 2nd Odu)
 * - Sequential 3-shell interactive sea-shell pick grid for `CONCHY_SHELL_PICK`
 */
@Composable
fun ConchyomancyDrawTray(
    spread: ConchyomancySpreadType,
    awaitingSecondOdu: Boolean,
    firstOduPreview: OduSign?,
    availableShells: List<ShellSymbol>,
    drawnShells: List<DrawnSymbol<ShellSymbol>>,
    isAnimatingReveal: Boolean,
    isShakeModeActive: Boolean,
    onCastCowries: (EntropyTrigger) -> Unit,
    onPickShell: (ShellSymbol, EntropyTrigger) -> Unit,
    modifier: Modifier = Modifier
) {
    val statusText = when {
        spread == ConchyomancySpreadType.CONCHY_SHELL_PICK -> {
            val step = (drawnShells.size + 1).coerceAtMost(spread.symbolCount)
            stringResource(
                id = if (isShakeModeActive) {
                    R.string.conchy_drawing_shells_shake_instruction
                } else {
                    R.string.conchy_drawing_shells_tap_instruction
                },
                step,
                spread.symbolCount
            )
        }
        awaitingSecondOdu && isShakeModeActive ->
            stringResource(id = R.string.conchy_drawing_odu_second_shake_instruction)
        awaitingSecondOdu ->
            stringResource(id = R.string.conchy_drawing_odu_second_tap_instruction)
        isShakeModeActive ->
            stringResource(id = R.string.conchy_drawing_cast_shake_instruction)
        else ->
            stringResource(id = R.string.conchy_drawing_cast_tap_instruction)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        MysticStatusPill(
            text = statusText,
            icon = if (isShakeModeActive) Icons.Outlined.Vibration else Icons.Outlined.AutoAwesome,
            accentColor = if (isShakeModeActive) OrakniumCyan else OrakniumGold
        )

        OracleIntentionGuidanceCard(
            guidanceText = stringResource(id = spread.conchyIntentionRes),
            guidanceKey = "CONCHY_${spread.id}"
        )

        if (awaitingSecondOdu && firstOduPreview != null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = OrakniumSurfaceElevated.copy(alpha = 0.90f),
                border = BorderStroke(1.dp, OrakniumGold.copy(alpha = 0.55f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OduPatternCanvas(
                        odu = firstOduPreview,
                        modifier = Modifier.size(42.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(id = R.string.conchy_odu_primary_throw_label),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = OrakniumCyan
                        )
                        Text(
                            text = "${stringResource(id = firstOduPreview.oduNameRes)} (${firstOduPreview.openCount}/16)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = OrakniumGold
                        )
                    }
                }
            }
        }

        if (spread.isInstantCast) {
            CowrieBasketCastArena(
                spread = spread,
                enabled = !isAnimatingReveal,
                isShaking = isAnimatingReveal,
                tapContentDesc = statusText,
                onTriggerCast = onCastCowries
            )
        } else {
            IntuitiveShellPickArena(
                spread = spread,
                availableShells = availableShells,
                drawnShells = drawnShells,
                enabled = !isAnimatingReveal && drawnShells.size < spread.symbolCount,
                onPickShell = onPickShell
            )
        }
    }
}

@Composable
private fun CowrieBasketCastArena(
    spread: ConchyomancySpreadType,
    enabled: Boolean,
    isShaking: Boolean,
    tapContentDesc: String,
    onTriggerCast: (EntropyTrigger) -> Unit
) {
    val arenaShape = RoundedCornerShape(24.dp)
    val reducedMotion = rememberReducedMotionEnabled()
    val shakeWave = rememberActiveShakeWave(
        isActive = isShaking,
        reducedMotion = reducedMotion,
        cycleDurationMs = 420
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(arenaShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        OrakniumSurfaceElevated.copy(alpha = 0.94f),
                        OrakniumSurface.copy(alpha = 0.98f)
                    )
                )
            )
            .border(
                BorderStroke(
                    width = 1.6.dp,
                    color = if (enabled) OrakniumGold.copy(alpha = 0.65f) else OrakniumCyan.copy(alpha = 0.55f)
                ),
                shape = arenaShape
            )
            .semantics {
                role = Role.Button
                contentDescription = tapContentDesc
            }
            .pointerInput(enabled, spread) {
                if (!enabled) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val downTime = down.uptimeMillis
                    val up = waitForUpOrCancellation()
                    if (up != null) {
                        val moveDistance = hypot(
                            (up.position.x - down.position.x).toDouble(),
                            (up.position.y - down.position.y).toDouble()
                        )
                        if (moveDistance < 54.0) {
                            onTriggerCast(
                                EntropyTrigger(
                                    triggeredByShake = false,
                                    touchX = up.position.x,
                                    touchY = up.position.y,
                                    pressDurationMs = (up.uptimeMillis - downTime).coerceAtLeast(1L)
                                )
                            )
                        }
                    }
                }
            }
            .padding(horizontal = 20.dp, vertical = 26.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(134.dp)
                    .graphicsLayer {
                        val w = ThrowMotionMath.dampedShakeWave(shakeWave.value, 5f)
                        translationX = w * 16f
                        translationY = ThrowMotionMath.agitationPhaseCos(shakeWave.value * 2f) * if (isShaking && !reducedMotion) 6f else 0f
                        rotationZ = w * 11f
                        val scaleBump = if (isShaking && !reducedMotion) 1.04f else 1f
                        scaleX = scaleBump
                        scaleY = scaleBump
                    }
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                OrakniumGold.copy(alpha = 0.22f),
                                OrakniumBackground.copy(alpha = 0.88f)
                            )
                        )
                    )
                    .border(2.dp, OrakniumGold.copy(alpha = 0.64f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_cowrie_open),
                            contentDescription = null,
                            modifier = Modifier
                                .size(34.dp)
                                .graphicsLayer {
                                    val w = ThrowMotionMath.dampedShakeWave(shakeWave.value, 7f)
                                    translationX = w * 5f
                                    rotationZ = w * 24f
                                }
                        )
                        Image(
                            painter = painterResource(id = R.drawable.ic_cowrie_closed),
                            contentDescription = null,
                            modifier = Modifier
                                .size(34.dp)
                                .graphicsLayer {
                                    val w = ThrowMotionMath.dampedShakeWave(shakeWave.value, 6f)
                                    translationX = -w * 5f
                                    rotationZ = -w * 22f
                                }
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_cowrie_closed),
                            contentDescription = null,
                            modifier = Modifier
                                .size(34.dp)
                                .graphicsLayer {
                                    val w = ThrowMotionMath.dampedShakeWave(shakeWave.value, 6.5f)
                                    translationY = w * 5f
                                    rotationZ = -w * 20f
                                }
                        )
                        Image(
                            painter = painterResource(id = R.drawable.ic_cowrie_open),
                            contentDescription = null,
                            modifier = Modifier
                                .size(34.dp)
                                .graphicsLayer {
                                    val w = ThrowMotionMath.dampedShakeWave(shakeWave.value, 7.5f)
                                    translationY = -w * 5f
                                    rotationZ = w * 26f
                                }
                        )
                    }
                }
            }

            Text(
                text = stringResource(id = R.string.conchy_drawing_cast_pouch_title, spread.symbolCount),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = OrakniumGold,
                textAlign = TextAlign.Center
            )

            Text(
                text = stringResource(id = R.string.conchy_drawing_cast_pouch_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = OrakniumTextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun IntuitiveShellPickArena(
    spread: ConchyomancySpreadType,
    availableShells: List<ShellSymbol>,
    drawnShells: List<DrawnSymbol<ShellSymbol>>,
    enabled: Boolean,
    onPickShell: (ShellSymbol, EntropyTrigger) -> Unit
) {
    val currentSlotIndex = drawnShells.size.coerceAtMost(spread.symbolCount - 1)
    val lastDrawn = drawnShells.lastOrNull()

    MysticCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 18.dp,
        borderColor = OrakniumCyan.copy(alpha = 0.45f),
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(
                    id = R.string.conchy_drawing_shells_progress_fmt,
                    (drawnShells.size + 1).coerceAtMost(spread.symbolCount),
                    spread.symbolCount
                ),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = OrakniumCyan
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (i in 0 until spread.symbolCount) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(
                                if (i < drawnShells.size) {
                                    OrakniumGold
                                } else {
                                    OrakniumTextSecondary.copy(alpha = 0.25f)
                                }
                            )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(id = conchySlotTitleRes(spread, currentSlotIndex)),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = OrakniumGold
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = stringResource(id = conchySlotDescRes(spread, currentSlotIndex)),
            style = MaterialTheme.typography.bodySmall,
            color = OrakniumTextSecondary
        )
    }

    if (lastDrawn != null) {
        val reducedMotion = rememberReducedMotionEnabled()
        val emergence = rememberDrawEmergence(
            triggerKey = drawnShells.size,
            reducedMotion = reducedMotion,
            durationMs = 340
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    val p = emergence.value
                    val s = ThrowMotionMath.ballisticScale(p, startScale = 0.72f, apexBoost = 0.08f)
                    scaleX = s
                    scaleY = s
                    translationY = (1f - ThrowMotionMath.easeOutCubic(p)) * 40f
                    alpha = (p * 2.5f).coerceIn(0f, 1f)
                },
            shape = RoundedCornerShape(16.dp),
            color = OrakniumSurfaceElevated.copy(alpha = 0.88f),
            border = BorderStroke(1.dp, OrakniumEmerald.copy(alpha = 0.55f))
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(OrakniumBackground.copy(alpha = 0.85f))
                        .border(1.4.dp, OrakniumEmerald.copy(alpha = 0.7f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = lastDrawn.symbol.shellDrawableRes),
                        contentDescription = stringResource(id = lastDrawn.symbol.shellNameRes),
                        modifier = Modifier.size(34.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(id = lastDrawn.symbol.shellNameRes),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = OrakniumTextPrimary
                    )
                    Text(
                        text = stringResource(id = lastDrawn.symbol.shellThemeRes),
                        style = MaterialTheme.typography.labelMedium,
                        color = OrakniumEmerald
                    )
                }
            }
        }
    }

    // 2x3 interactive sea-shell selection grid
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        availableShells.chunked(2).forEach { rowShells ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowShells.forEach { shell ->
                    ShellPickCard(
                        shell = shell,
                        enabled = enabled,
                        onPick = { trigger -> onPickShell(shell, trigger) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (rowShells.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ShellPickCard(
    shell: ShellSymbol,
    enabled: Boolean,
    onPick: (EntropyTrigger) -> Unit,
    modifier: Modifier = Modifier
) {
    val shellName = stringResource(id = shell.shellNameRes)
    val shape = RoundedCornerShape(18.dp)

    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        OrakniumSurfaceElevated.copy(alpha = 0.92f),
                        OrakniumSurface.copy(alpha = 0.98f)
                    )
                )
            )
            .border(BorderStroke(1.2.dp, OrakniumGold.copy(alpha = 0.45f)), shape)
            .semantics {
                role = Role.Button
                contentDescription = shellName
            }
            .pointerInput(enabled, shell) {
                if (!enabled) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val downTime = down.uptimeMillis
                    val up = waitForUpOrCancellation()
                    if (up != null) {
                        val moveDistance = hypot(
                            (up.position.x - down.position.x).toDouble(),
                            (up.position.y - down.position.y).toDouble()
                        )
                        if (moveDistance < 54.0) {
                            onPick(
                                EntropyTrigger(
                                    triggeredByShake = false,
                                    touchX = up.position.x,
                                    touchY = up.position.y,
                                    pressDurationMs = (up.uptimeMillis - downTime).coerceAtLeast(1L)
                                )
                            )
                        }
                    }
                }
            }
            .padding(horizontal = 12.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(OrakniumBackground.copy(alpha = 0.86f))
                    .border(1.2.dp, OrakniumCyan.copy(alpha = 0.55f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = shell.shellDrawableRes),
                    contentDescription = shellName,
                    modifier = Modifier.size(36.dp)
                )
            }
            Text(
                text = shellName,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = OrakniumTextPrimary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(id = shell.shellThemeRes),
                style = MaterialTheme.typography.labelSmall,
                color = OrakniumGold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
