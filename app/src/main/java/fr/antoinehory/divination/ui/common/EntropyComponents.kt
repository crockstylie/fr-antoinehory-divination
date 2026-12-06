package fr.antoinehory.divination.ui.common

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.domain.model.EntropySnapshot
import fr.antoinehory.divination.ui.theme.OrakniumBackground
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumEmerald
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary

/**
 * Clickable cryptographic entropy badge displayed after a draw (inspired by Neon5K).
 * Shows the abbreviated SHA-256 digest and opens [EntropyTraceDialog] when tapped.
 */
@Composable
fun EntropyBadgeChip(
    snapshot: EntropySnapshot?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = snapshot != null,
        enter = fadeIn() + scaleIn(initialScale = 0.92f),
        exit = fadeOut(),
        modifier = modifier
    ) {
        if (snapshot != null) {
            val prefix = stringResource(id = R.string.entropy_badge_prefix)
            Surface(
                shape = RoundedCornerShape(50),
                color = OrakniumSurfaceElevated.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, OrakniumCyan.copy(alpha = 0.55f)),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onClick)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.VerifiedUser,
                        contentDescription = stringResource(id = R.string.entropy_dialog_title),
                        tint = OrakniumEmerald,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "$prefix ${snapshot.shortHashHex}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = OrakniumCyan
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "• #${snapshot.rollCounter}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = OrakniumTextSecondary
                    )
                }
            }
        }
    }
}

/**
 * Detailed modal showing the hardware & temporal entropy signals hashed into the draw seed.
 */
@Composable
fun EntropyTraceDialog(
    snapshot: EntropySnapshot,
    onDismiss: () -> Unit
) {
    val unavailableText = stringResource(id = R.string.entropy_sensor_unavailable)
    val gyroDisplay = if (snapshot.hasGyroscope && !snapshot.gyroSummary.isNullOrBlank()) {
        snapshot.gyroSummary
    } else {
        unavailableText
    }
    val accelDisplay = if (snapshot.hasAccelerometer && !snapshot.accelSummary.isNullOrBlank()) {
        snapshot.accelSummary
    } else {
        unavailableText
    }
    val triggerDisplay = if (snapshot.triggeredByShake) {
        stringResource(id = R.string.entropy_trigger_shake)
    } else {
        stringResource(
            id = R.string.entropy_trigger_tap_fmt,
            snapshot.touchX,
            snapshot.touchY,
            snapshot.pressDurationMs
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = OrakniumSurfaceElevated,
        titleContentColor = OrakniumGold,
        textContentColor = OrakniumTextPrimary,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.VerifiedUser,
                    contentDescription = null,
                    tint = OrakniumEmerald,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = stringResource(id = R.string.entropy_dialog_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = OrakniumGold
                    )
                    Text(
                        text = stringResource(id = R.string.entropy_draw_counter_fmt, snapshot.rollCounter),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = OrakniumCyan
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(id = R.string.entropy_dialog_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = OrakniumTextSecondary
                )
                Spacer(modifier = Modifier.height(2.dp))
                EntropyTelemetryRow(
                    label = stringResource(id = R.string.entropy_gyro_label),
                    value = gyroDisplay
                )
                EntropyTelemetryRow(
                    label = stringResource(id = R.string.entropy_accel_label),
                    value = accelDisplay
                )
                EntropyTelemetryRow(
                    label = stringResource(id = R.string.entropy_timing_label),
                    value = snapshot.timingSummary
                )
                EntropyTelemetryRow(
                    label = stringResource(id = R.string.entropy_trigger_label),
                    value = triggerDisplay
                )
                EntropyTelemetryRow(
                    label = stringResource(id = R.string.entropy_salt_label),
                    value = "0x${snapshot.saltHex}"
                )
                EntropyTelemetryRow(
                    label = stringResource(id = R.string.entropy_seed_label),
                    value = snapshot.seed.toString()
                )
                HorizontalDivider(color = OrakniumGold.copy(alpha = 0.25f))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(OrakniumBackground.copy(alpha = 0.75f))
                        .border(1.dp, OrakniumCyan.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                        .padding(10.dp)
                ) {
                    Text(
                        text = "SHA-256\n${snapshot.fullHashHex}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = OrakniumCyan
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(id = R.string.entropy_close_btn),
                    color = OrakniumGold,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    )
}

@Composable
private fun EntropyTelemetryRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = OrakniumTextSecondary,
            modifier = Modifier.padding(end = 10.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
            color = OrakniumTextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
