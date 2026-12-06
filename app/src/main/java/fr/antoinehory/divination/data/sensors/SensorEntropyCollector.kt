package fr.antoinehory.divination.data.sensors

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.BatteryManager
import android.os.SystemClock
import dagger.hilt.android.qualifiers.ApplicationContext
import fr.antoinehory.divination.domain.entropy.EntropyCollector
import fr.antoinehory.divination.domain.entropy.EntropySeedGenerator
import fr.antoinehory.divination.domain.entropy.EntropySeedOutcome
import fr.antoinehory.divination.domain.model.EntropyRawSample
import fr.antoinehory.divination.domain.model.EntropyTrigger
import java.security.SecureRandom
import java.util.concurrent.atomic.AtomicInteger
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Non-blocking hardware & software entropy collector mirroring Neon5K's SHA-256 seeding pipeline.
 *
 * - Reference-counted [startListening] / [stopListening] tied to screen `RESUMED` lifecycle -> zero background battery drain.
 * - Samples `TYPE_GYROSCOPE` and `TYPE_ACCELEROMETER` at `SENSOR_DELAY_UI`.
 * - Gracefully falls back to CSPRNG + nanosecond clocks when hardware sensors are absent.
 */
@Singleton
class SensorEntropyCollector @Inject constructor(
    @param:ApplicationContext private val context: Context
) : EntropyCollector, SensorEventListener {

    private val appContext = context.applicationContext
    private val sensorManager = appContext.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val gyroscopeSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
    private val accelerometerSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val secureRandom = SecureRandom()
    private val drawCounter = AtomicInteger(0)
    private val registrationLock = Any()
    private var activeRegistrations = 0

    @Volatile
    private var latestGyro: FloatArray? = null

    @Volatile
    private var latestAccel: FloatArray? = null

    override fun startListening() {
        val manager = sensorManager ?: return
        synchronized(registrationLock) {
            activeRegistrations += 1
            if (activeRegistrations == 1) {
                gyroscopeSensor?.let {
                    manager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
                }
                accelerometerSensor?.let {
                    manager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
                }
            }
        }
    }

    override fun stopListening() {
        val manager = sensorManager ?: return
        synchronized(registrationLock) {
            if (activeRegistrations > 0) {
                activeRegistrations -= 1
                if (activeRegistrations == 0) {
                    manager.unregisterListener(this)
                }
            }
        }
    }

    override fun captureSeed(trigger: EntropyTrigger): EntropySeedOutcome {
        val gyro = latestGyro
        val accel = latestAccel

        val saltBytes = ByteArray(4)
        secureRandom.nextBytes(saltBytes)
        val saltHex = saltBytes.joinToString("") { "%02X".format(it) }

        val sample = EntropyRawSample(
            gyroX = gyro?.getOrNull(0),
            gyroY = gyro?.getOrNull(1),
            gyroZ = gyro?.getOrNull(2),
            accelX = accel?.getOrNull(0),
            accelY = accel?.getOrNull(1),
            accelZ = accel?.getOrNull(2),
            epochMillis = System.currentTimeMillis(),
            nanoTime = System.nanoTime(),
            uptimeNanos = SystemClock.elapsedRealtimeNanos(),
            touchX = trigger.touchX,
            touchY = trigger.touchY,
            pressDurationMs = trigger.pressDurationMs,
            rollCounter = drawCounter.incrementAndGet(),
            batteryLevel = readBatteryPercentage(),
            secureSaltHex = saltHex,
            triggeredByShake = trigger.triggeredByShake
        )
        return EntropySeedGenerator.generateSeededRandom(sample)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null || event.values.size < 3) return
        when (event.sensor.type) {
            Sensor.TYPE_GYROSCOPE -> {
                latestGyro = floatArrayOf(event.values[0], event.values[1], event.values[2])
            }
            Sensor.TYPE_ACCELEROMETER -> {
                latestAccel = floatArrayOf(event.values[0], event.values[1], event.values[2])
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private fun readBatteryPercentage(): Int? = try {
        val intent = appContext.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        if (level >= 0 && scale > 0) (level * 100) / scale else null
    } catch (_: Exception) {
        null
    }
}
