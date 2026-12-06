package fr.antoinehory.divination.viewmodels

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.sqrt

/**
 * Component responsible for detecting shake gestures using the device's accelerometer.
 * Reference-counted so multiple ViewModels or lifecycle states never leave the listener stuck or leaked.
 */
@Singleton
class ShakeDetector @Inject constructor(
    @ApplicationContext private val context: Context
) : SensorEventListener {

    private val sensorManager: SensorManager? by lazy {
        context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    }

    private val accelerometer: Sensor? by lazy {
        sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    }

    private val _isAccelerometerAvailable = MutableStateFlow(false)
    val isAccelerometerAvailable: StateFlow<Boolean> = _isAccelerometerAvailable.asStateFlow()

    private val _interactionDetected = MutableSharedFlow<InteractionEvent>(
        replay = 0,
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val interactionDetected: SharedFlow<InteractionEvent> = _interactionDetected.asSharedFlow()

    private val listenerLock = Any()
    private var activeRegistrations = 0

    @Volatile
    private var lastShakeTime: Long = 0L

    @Volatile
    private var shakeCount = 0

    @Volatile
    private var firstShakeTime: Long = 0L

    @Volatile
    private var isProcessingShake = false

    init {
        _isAccelerometerAvailable.value = accelerometer != null
    }

    companion object {
        private const val SHAKE_THRESHOLD_GRAVITY = 2.7f
        private const val SHAKE_SLOP_TIME_MS = 500L
        private const val SHAKE_COUNT_RESET_TIME_MS = 3000L
        private const val SHAKE_MIN_COUNT = 1
    }

    fun registerListener() {
        if (!_isAccelerometerAvailable.value) return
        val sensor = accelerometer ?: return
        val manager = sensorManager ?: return
        synchronized(listenerLock) {
            activeRegistrations += 1
            if (activeRegistrations == 1) {
                resetShakeState()
                manager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_GAME)
            }
        }
    }

    fun unregisterListener() {
        if (!_isAccelerometerAvailable.value) return
        val sensor = accelerometer ?: return
        val manager = sensorManager ?: return
        synchronized(listenerLock) {
            if (activeRegistrations > 0) {
                activeRegistrations -= 1
                if (activeRegistrations == 0) {
                    manager.unregisterListener(this, sensor)
                    resetShakeState()
                }
            }
        }
    }

    private fun resetShakeState() {
        isProcessingShake = false
        shakeCount = 0
        firstShakeTime = 0L
        lastShakeTime = 0L
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type != Sensor.TYPE_ACCELEROMETER) return
        if (isProcessingShake) return

        val currentTime = System.currentTimeMillis()
        if ((currentTime - lastShakeTime) < SHAKE_SLOP_TIME_MS && firstShakeTime != 0L) return

        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]

        val gX = x / SensorManager.GRAVITY_EARTH
        val gY = y / SensorManager.GRAVITY_EARTH
        val gZ = z / SensorManager.GRAVITY_EARTH

        val gForce = sqrt(gX * gX + gY * gY + gZ * gZ)

        if (gForce > SHAKE_THRESHOLD_GRAVITY) {
            if (firstShakeTime == 0L || (currentTime - firstShakeTime) > SHAKE_COUNT_RESET_TIME_MS) {
                firstShakeTime = currentTime
                shakeCount = 0
            }
            shakeCount++
            lastShakeTime = currentTime

            if (shakeCount >= SHAKE_MIN_COUNT) {
                isProcessingShake = true
                shakeCount = 0
                firstShakeTime = 0L

                _interactionDetected.tryEmit(ShakeEvent)
            }
        }
    }

    fun completeInteractionProcessing() {
        isProcessingShake = false
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
