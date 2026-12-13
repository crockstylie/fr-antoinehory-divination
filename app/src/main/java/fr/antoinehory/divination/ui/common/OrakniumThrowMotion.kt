package fr.antoinehory.divination.ui.common

import android.content.ContentResolver
import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Pure math helpers for physical throw choreographies (ADR-032).
 * Zero allocations and deterministic on JVM.
 */
object ThrowMotionMath {
    private const val TWO_PI = (2.0 * PI).toFloat()

    /**
     * Maps a unified cast animation timeline [rawProgress] (`0..1`) to an individual item's
     * staggered timeline (`0..1`) without spawning per-item coroutines.
     */
    fun staggerProgress(
        rawProgress: Float,
        index: Int,
        count: Int,
        maxDelayFraction: Float = 0.40f
    ): Float {
        if (count <= 1) return rawProgress.coerceIn(0f, 1f)
        val clampedCount = count.coerceAtLeast(2)
        val delayFraction = (index.coerceIn(0, clampedCount - 1).toFloat() / (clampedCount - 1)) * maxDelayFraction
        val activeWindow = (1f - maxDelayFraction).coerceAtLeast(0.1f)
        return ((rawProgress - delayFraction) / activeWindow).coerceIn(0f, 1f)
    }

    /**
     * Parabolic arc vertical offset (negative = upward). Peaks at `progress = 0.5f`.
     */
    fun parabolicArcOffset(progress: Float, peakPx: Float): Float {
        val p = progress.coerceIn(0f, 1f)
        return -4f * peakPx * p * (1f - p)
    }

    /**
     * Smooth damped shake oscillation returning `0f` at `progress = 0f` and `progress = 1f`.
     */
    fun dampedShakeWave(progress: Float, oscillations: Float = 4.5f): Float {
        val p = progress.coerceIn(0f, 1f)
        val envelope = sin(p * PI.toFloat())
        return sin(p * oscillations * TWO_PI) * envelope
    }

    /**
     * Ballistic landing scale: launches compact, expands at apex, performs a subtle bounce/squash
     * on impact, and settles cleanly at `1f`.
     */
    fun ballisticScale(progress: Float, startScale: Float = 0.35f, apexBoost: Float = 0.24f): Float {
        val p = progress.coerceIn(0f, 1f)
        if (p < 0.72f) {
            val t = p / 0.72f
            val base = startScale + (1f - startScale) * t
            val arc = sin(t * PI.toFloat()) * apexBoost
            return base + arc
        }
        // Impact settle bounce: brief dip then slight spring back to 1.0f
        val settleT = (p - 0.72f) / 0.28f
        return 1f + sin(settleT * TWO_PI) * (1f - settleT) * 0.11f
    }

    /**
     * Vertical micro-bounce after landing on a cloth or marble surface (`progress` in `0..1`).
     */
    fun impactBounceOffset(progress: Float, bounceHeightPx: Float = 14f): Float {
        val p = progress.coerceIn(0f, 1f)
        if (p < 0.72f) return 0f
        val settleT = (p - 0.72f) / 0.28f
        return -kotlin.math.abs(sin(settleT * PI.toFloat())) * bounceHeightPx * (1f - settleT)
    }

    /**
     * Ease-out cubic curve suitable for radial ballistic deceleration across a casting mat.
     */
    fun easeOutCubic(progress: Float): Float {
        val p = progress.coerceIn(0f, 1f)
        val inv = 1f - p
        return 1f - inv * inv * inv
    }

    /**
     * Computes a gentle alpha fade for cluster/ray connectors so they appear only after cast objects stabilize.
     */
    fun connectorFadeAlpha(rawProgress: Float, startFraction: Float = 0.68f): Float {
        if (rawProgress <= startFraction) return 0f
        val denom = (1f - startFraction).coerceAtLeast(0.01f)
        return ((rawProgress - startFraction) / denom).coerceIn(0f, 1f)
    }

    /**
     * Deterministic signed pseudo-random factor in `[-1f, 1f]` from an integer seed.
     */
    fun signedSeedFactor(seed: Int): Float {
        val raw = sin(seed * 12.9898f + 78.233f) * 43758.5453f
        val frac = raw - kotlin.math.floor(raw)
        return (frac * 2f - 1f).coerceIn(-1f, 1f)
    }

    /**
     * Multi-turn roll angle decaying smoothly to `0f` at `progress = 1f`.
     */
    fun decayingSpin(progress: Float, totalTurnsDeg: Float, direction: Float): Float {
        val eased = easeOutCubic(progress)
        return (1f - eased) * totalTurnsDeg * direction
    }

    /**
     * Subtle pouch / cup agitation tilt factor when [isActive] oscillates.
     */
    fun agitationPhaseCos(phase: Float): Float = cos(phase * TWO_PI)
}

/**
 * Reads the system `ANIMATOR_DURATION_SCALE` setting to honor reduced-motion accessibility preferences.
 * Defaults to `false` (animations enabled) when inspected in previews or when the setting cannot be read.
 */
@Composable
fun rememberReducedMotionEnabled(): Boolean {
    val isInspection = LocalInspectionMode.current
    if (isInspection) return true
    val resolver: ContentResolver? = LocalContext.current.contentResolver
    return remember(resolver) {
        if (resolver == null) {
            false
        } else {
            runCatching {
                Settings.Global.getFloat(
                    resolver,
                    Settings.Global.ANIMATOR_DURATION_SCALE,
                    1f
                ) <= 0.01f
            }.getOrDefault(false)
        }
    }
}

/**
 * Drives a single `0f -> 1f` continuous shaking pulse while [isActive] is `true`,
 * resetting smoothly to `0f` when idle or when reduced motion is enabled.
 * Read the returned [State.value] exclusively inside `Modifier.graphicsLayer { ... }` for 60 fps.
 */
@Composable
fun rememberActiveShakeWave(
    isActive: Boolean,
    reducedMotion: Boolean,
    cycleDurationMs: Int = 420
): State<Float> {
    val progress = remember { Animatable(0f) }

    LaunchedEffect(isActive, reducedMotion, cycleDurationMs) {
        if (!isActive || reducedMotion) {
            progress.snapTo(0f)
            return@LaunchedEffect
        }
        progress.snapTo(0f)
        while (currentCoroutineContext().isActive) {
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = cycleDurationMs, easing = LinearEasing)
            )
            progress.snapTo(0f)
        }
    }

    return progress.asState()
}

/**
 * Drives a one-shot `0f -> 1f` physical cast choreography timeline tied to [triggerKey].
 * When [animate] is `false` or [reducedMotion] is `true`, snaps immediately to `1f` (no replay animation).
 */
@Composable
fun rememberCastTimeline(
    triggerKey: Any?,
    animate: Boolean,
    reducedMotion: Boolean,
    durationMs: Int = 780,
    onImpact: (() -> Unit)? = null
): State<Float> {
    val progress = remember(triggerKey, animate, reducedMotion) {
        Animatable(if (animate && !reducedMotion) 0f else 1f)
    }
    val impactFired = remember(triggerKey, animate, reducedMotion) {
        mutableFloatStateOf(0f)
    }
    val currentOnImpact = rememberUpdatedState(onImpact)

    LaunchedEffect(triggerKey, animate, reducedMotion, durationMs) {
        if (!animate || reducedMotion) {
            progress.snapTo(1f)
            return@LaunchedEffect
        }
        impactFired.floatValue = 0f
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = durationMs, easing = FastOutSlowInEasing)
        ) {
            val callback = currentOnImpact.value
            if (callback != null && impactFired.floatValue == 0f && value >= 0.62f) {
                impactFired.floatValue = 1f
                callback()
            }
        }
    }

    return progress.asState()
}

/**
 * Drives a one-shot `0f -> 1f` emergence pulse whenever [triggerKey] changes (for bag draws,
 * coin flips, or stick ejections).
 */
@Composable
fun rememberDrawEmergence(
    triggerKey: Any?,
    reducedMotion: Boolean,
    durationMs: Int = 340
): State<Float> {
    val progress = remember(triggerKey, reducedMotion) {
        Animatable(if (reducedMotion) 1f else 0f)
    }

    LaunchedEffect(triggerKey, reducedMotion, durationMs) {
        if (reducedMotion) {
            progress.snapTo(1f)
            return@LaunchedEffect
        }
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = durationMs, easing = FastOutSlowInEasing)
        )
    }

    return progress.asState()
}
