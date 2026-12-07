package fr.antoinehory.divination.ui.divination.kaucim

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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
import fr.antoinehory.divination.domain.divination.kaucim.JiaobeiResult
import fr.antoinehory.divination.domain.divination.kaucim.JiaobeiThrowOutcome
import fr.antoinehory.divination.domain.divination.kaucim.KauCimLot
import fr.antoinehory.divination.domain.divination.kaucim.KauCimSpreadType
import fr.antoinehory.divination.domain.model.EntropyTrigger
import fr.antoinehory.divination.ui.common.MysticCard
import fr.antoinehory.divination.ui.common.MysticStatusPill
import fr.antoinehory.divination.ui.divination.OracleIntentionGuidanceCard
import fr.antoinehory.divination.ui.theme.OrakniumBackground
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumEmerald
import fr.antoinehory.divination.ui.theme.OrakniumError
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumSurface
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary
import kotlin.math.hypot

/**
 * Step 1 interactive tray: shaking a single Qian bamboo stick out of the Qiantong cylinder.
 */
@Composable
fun KauCimTubeDrawTray(
    spread: KauCimSpreadType,
    excludedCount: Int,
    lastRejectedLot: KauCimLot?,
    isAnimatingReveal: Boolean,
    isShakeModeActive: Boolean,
    onShakeTube: (EntropyTrigger) -> Unit,
    modifier: Modifier = Modifier
) {
    val instructionText = stringResource(
        id = when {
            spread.requiresJiaobeiConfirmation && isShakeModeActive -> R.string.kau_cim_tube_shake_instruction
            spread.requiresJiaobeiConfirmation -> R.string.kau_cim_tube_tap_instruction
            isShakeModeActive -> R.string.kau_cim_quick_draw_instruction_shake
            else -> R.string.kau_cim_quick_draw_instruction_tap
        }
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (spread.requiresJiaobeiConfirmation) {
            Surface(
                shape = RoundedCornerShape(50),
                color = OrakniumSurfaceElevated,
                border = BorderStroke(1.dp, OrakniumGold.copy(alpha = 0.45f))
            ) {
                Text(
                    text = stringResource(id = R.string.kau_cim_step1_badge),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumGold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
        }

        MysticStatusPill(
            text = instructionText,
            icon = if (isShakeModeActive) Icons.Outlined.Vibration else Icons.Outlined.AutoAwesome,
            accentColor = if (isShakeModeActive) OrakniumCyan else OrakniumGold
        )

        if (lastRejectedLot != null) {
            MysticCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 16.dp,
                borderColor = OrakniumError.copy(alpha = 0.55f),
                contentPadding = PaddingValues(12.dp)
            ) {
                Text(
                    text = stringResource(
                        id = R.string.kau_cim_tube_refused_notice_fmt,
                        lastRejectedLot.number,
                        lastRejectedLot.chineseNumeral
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = OrakniumError,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        OracleIntentionGuidanceCard(
            guidanceText = stringResource(id = spread.kauCimIntentionRes),
            guidanceKey = "KAUCIM_STEP1_${spread.id}"
        )

        TapArenaBox(
            enabled = !isAnimatingReveal,
            tapContentDesc = instructionText,
            keyToken = spread,
            onTrigger = onShakeTube
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(152.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    OrakniumGold.copy(alpha = 0.22f),
                                    OrakniumBackground.copy(alpha = 0.90f)
                                )
                            )
                        )
                        .border(2.dp, OrakniumGold.copy(alpha = 0.65f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    QiantongTubeVisual(isShaking = isAnimatingReveal)
                }

                if (excludedCount > 0) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = OrakniumBackground.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, OrakniumCyan.copy(alpha = 0.50f))
                    ) {
                        Text(
                            text = stringResource(id = R.string.kau_cim_tube_excluded_fmt, excludedCount),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = OrakniumCyan,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Step 2 interactive tray: casting the two crescent Jiaobei moon blocks to validate the drawn stick.
 */
@Composable
fun JiaobeiConfirmationTray(
    candidateLot: KauCimLot,
    lastOutcome: JiaobeiThrowOutcome?,
    consecutiveShengCount: Int,
    requireThreeShengJiao: Boolean,
    isAnimatingReveal: Boolean,
    isShakeModeActive: Boolean,
    onThrowJiaobei: (EntropyTrigger) -> Unit,
    onValidateDirectly: () -> Unit,
    onReturnToTube: () -> Unit,
    modifier: Modifier = Modifier
) {
    val instructionText = stringResource(
        id = if (isShakeModeActive) {
            R.string.kau_cim_jiaobei_shake_instruction
        } else {
            R.string.kau_cim_jiaobei_tap_instruction
        }
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = OrakniumSurfaceElevated,
            border = BorderStroke(1.dp, OrakniumCyan.copy(alpha = 0.55f))
        ) {
            Text(
                text = stringResource(id = R.string.kau_cim_step2_badge),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = OrakniumCyan,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
            )
        }

        // Candidate stick card
        MysticCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 18.dp,
            borderColor = OrakniumGold.copy(alpha = 0.55f),
            contentPadding = PaddingValues(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_kau_cim_stick),
                    contentDescription = null,
                    modifier = Modifier.size(38.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(
                            id = R.string.kau_cim_candidate_stick_fmt,
                            candidateLot.number,
                            candidateLot.chineseNumeral
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = OrakniumGold
                    )
                    if (requireThreeShengJiao) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(id = R.string.kau_cim_jiaobei_streak_fmt, consecutiveShengCount),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = OrakniumEmerald
                        )
                    }
                }
            }
        }

        MysticStatusPill(
            text = instructionText,
            icon = if (isShakeModeActive) Icons.Outlined.Vibration else Icons.Outlined.AutoAwesome,
            accentColor = if (isShakeModeActive) OrakniumCyan else OrakniumGold
        )

        if (lastOutcome?.result == JiaobeiResult.XIAO_JIAO) {
            MysticCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 16.dp,
                borderColor = OrakniumGold.copy(alpha = 0.60f),
                contentPadding = PaddingValues(12.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.kau_cim_jiaobei_xiao_banner),
                    style = MaterialTheme.typography.bodySmall,
                    color = OrakniumGold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else if (lastOutcome?.result == JiaobeiResult.SHENG_JIAO && requireThreeShengJiao) {
            MysticCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 16.dp,
                borderColor = OrakniumEmerald.copy(alpha = 0.60f),
                contentPadding = PaddingValues(12.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.kau_cim_jiaobei_sheng_progress_banner),
                    style = MaterialTheme.typography.bodySmall,
                    color = OrakniumEmerald,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        OracleIntentionGuidanceCard(
            guidanceText = stringResource(id = R.string.kau_cim_intention_jiaobei),
            guidanceKey = "KAUCIM_STEP2_${candidateLot.number}"
        )

        TapArenaBox(
            enabled = !isAnimatingReveal,
            tapContentDesc = instructionText,
            keyToken = candidateLot.number,
            onTrigger = onThrowJiaobei
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                JiaobeiBlocksVisual(
                    outcome = lastOutcome,
                    isTossing = isAnimatingReveal
                )

                lastOutcome?.let { outcome ->
                    Text(
                        text = "${outcome.result.chineseTitle} • ${stringResource(id = outcome.result.nameRes)}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = when (outcome.result) {
                            JiaobeiResult.SHENG_JIAO -> OrakniumEmerald
                            JiaobeiResult.XIAO_JIAO -> OrakniumGold
                            JiaobeiResult.YIN_JIAO -> OrakniumError
                        },
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = stringResource(id = outcome.result.descRes),
                        style = MaterialTheme.typography.bodySmall,
                        color = OrakniumTextSecondary,
                        textAlign = TextAlign.Center
                    )
                } ?: Text(
                    text = stringResource(id = R.string.kau_cim_jiaobei_sheng_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = OrakniumTextSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onReturnToTube,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, OrakniumCyan.copy(alpha = 0.50f))
            ) {
                Text(
                    text = stringResource(id = R.string.kau_cim_jiaobei_return_tube_button),
                    color = OrakniumCyan,
                    style = MaterialTheme.typography.labelLarge
                )
            }
            TextButton(
                onClick = onValidateDirectly,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.textButtonColors(contentColor = OrakniumGold)
            ) {
                Text(
                    text = stringResource(id = R.string.kau_cim_jiaobei_bypass_button),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = OrakniumTextPrimary
                )
            }
        }
    }
}

@Composable
private fun TapArenaBox(
    enabled: Boolean,
    tapContentDesc: String,
    keyToken: Any,
    onTrigger: (EntropyTrigger) -> Unit,
    content: @Composable () -> Unit
) {
    val arenaShape = RoundedCornerShape(24.dp)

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
            .pointerInput(enabled, keyToken) {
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
                            onTrigger(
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
            .padding(horizontal = 20.dp, vertical = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}
