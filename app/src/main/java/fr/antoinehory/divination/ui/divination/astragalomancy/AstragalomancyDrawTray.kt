package fr.antoinehory.divination.ui.divination.astragalomancy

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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.unit.dp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalSpreadType
import fr.antoinehory.divination.domain.model.EntropyTrigger
import fr.antoinehory.divination.ui.common.MysticStatusPill
import fr.antoinehory.divination.ui.common.ThrowMotionMath
import fr.antoinehory.divination.ui.common.rememberActiveShakeWave
import fr.antoinehory.divination.ui.common.rememberReducedMotionEnabled
import fr.antoinehory.divination.ui.divination.OracleIntentionGuidanceCard
import fr.antoinehory.divination.ui.theme.OrakniumBackground
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumSurface
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary
import kotlin.math.hypot

/**
 * Interactive Astragalomancy offering-cup ritual tray supporting both Tap (with touch
 * coordinates and press duration into [EntropyTrigger]) and Shake detection.
 */
@Composable
fun AstragalomancyDrawTray(
    spread: AstragalSpreadType,
    realisticPhysics: Boolean,
    isAnimatingReveal: Boolean,
    isShakeModeActive: Boolean,
    onCastAstragals: (EntropyTrigger) -> Unit,
    modifier: Modifier = Modifier
) {
    val statusText = stringResource(
        id = if (isShakeModeActive) {
            R.string.astragal_drawing_shake_instruction
        } else {
            R.string.astragal_drawing_tap_instruction
        }
    )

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
            guidanceText = stringResource(id = spread.astragalIntentionRes),
            guidanceKey = "ASTRA_${spread.id}"
        )

        AstragalCupCastArena(
            spread = spread,
            realisticPhysics = realisticPhysics,
            enabled = !isAnimatingReveal,
            isShaking = isAnimatingReveal,
            tapContentDesc = statusText,
            onTriggerCast = onCastAstragals
        )
    }
}

@Composable
private fun AstragalCupCastArena(
    spread: AstragalSpreadType,
    realisticPhysics: Boolean,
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
        cycleDurationMs = 360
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
                    .size(138.dp)
                    .graphicsLayer {
                        val w = ThrowMotionMath.dampedShakeWave(shakeWave.value, 5.5f)
                        translationX = w * 18f
                        translationY = ThrowMotionMath.agitationPhaseCos(shakeWave.value * 2f) * if (isShaking && !reducedMotion) 7f else 0f
                        rotationZ = w * 14f
                        val scaleBump = if (isShaking && !reducedMotion) 1.05f else 1f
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
                    .border(2.dp, OrakniumGold.copy(alpha = 0.65f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_astragal_face_1),
                            contentDescription = null,
                            modifier = Modifier
                                .size(34.dp)
                                .graphicsLayer {
                                    val w = ThrowMotionMath.dampedShakeWave(shakeWave.value, 7f)
                                    translationX = w * 5f
                                    translationY = -w * 4f
                                    rotationZ = w * 26f
                                }
                        )
                        Image(
                            painter = painterResource(id = R.drawable.ic_astragal_face_3),
                            contentDescription = null,
                            modifier = Modifier
                                .size(34.dp)
                                .graphicsLayer {
                                    val w = ThrowMotionMath.dampedShakeWave(shakeWave.value, 6f)
                                    translationX = -w * 5f
                                    translationY = w * 4f
                                    rotationZ = -w * 24f
                                }
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_astragal_face_4),
                            contentDescription = null,
                            modifier = Modifier
                                .size(34.dp)
                                .graphicsLayer {
                                    val w = ThrowMotionMath.dampedShakeWave(shakeWave.value, 6.5f)
                                    translationX = -w * 4f
                                    translationY = w * 5f
                                    rotationZ = -w * 22f
                                }
                        )
                        Image(
                            painter = painterResource(id = R.drawable.ic_astragal_face_6),
                            contentDescription = null,
                            modifier = Modifier
                                .size(34.dp)
                                .graphicsLayer {
                                    val w = ThrowMotionMath.dampedShakeWave(shakeWave.value, 7.5f)
                                    translationX = w * 4f
                                    translationY = -w * 5f
                                    rotationZ = w * 28f
                                }
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = OrakniumBackground.copy(alpha = 0.85f),
                border = BorderStroke(
                    1.dp,
                    (if (realisticPhysics) OrakniumGold else OrakniumCyan).copy(alpha = 0.55f)
                )
            ) {
                Text(
                    text = stringResource(
                        id = if (realisticPhysics) {
                            R.string.astragal_physics_badge_realistic
                        } else {
                            R.string.astragal_physics_badge_uniform
                        }
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (realisticPhysics) OrakniumGold else OrakniumCyan,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            Text(
                text = stringResource(id = R.string.astragal_drawing_cup_title, spread.symbolCount),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = OrakniumGold,
                textAlign = TextAlign.Center
            )

            Text(
                text = stringResource(id = R.string.astragal_drawing_cup_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = OrakniumTextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}
