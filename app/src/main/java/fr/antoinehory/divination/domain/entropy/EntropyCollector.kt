package fr.antoinehory.divination.domain.entropy

import fr.antoinehory.divination.domain.model.EntropyRawSample
import fr.antoinehory.divination.domain.model.EntropyTrigger
import java.security.SecureRandom
import java.util.concurrent.atomic.AtomicInteger

/**
 * Abstraction for capturing hardware/software entropy and forging a SHA-256 seeded PRNG.
 * Pure Kotlin interface so domain/ViewModel layers stay decoupled from Android `Context`.
 */
interface EntropyCollector {
    fun startListening()
    fun stopListening()
    fun captureSeed(trigger: EntropyTrigger = EntropyTrigger()): EntropySeedOutcome
}

/**
 * Pure JVM fallback collector used in unit tests and non-sensor environments.
 */
class FallbackEntropyCollector : EntropyCollector {
    private val secureRandom = SecureRandom()
    private val counter = AtomicInteger(0)

    override fun startListening() = Unit

    override fun stopListening() = Unit

    override fun captureSeed(trigger: EntropyTrigger): EntropySeedOutcome {
        val saltBytes = ByteArray(4)
        secureRandom.nextBytes(saltBytes)
        val saltHex = saltBytes.joinToString("") { "%02X".format(it) }
        val now = System.currentTimeMillis()
        val nano = System.nanoTime()
        val sample = EntropyRawSample(
            epochMillis = now,
            nanoTime = nano,
            uptimeNanos = nano,
            touchX = trigger.touchX,
            touchY = trigger.touchY,
            pressDurationMs = trigger.pressDurationMs,
            rollCounter = counter.incrementAndGet(),
            secureSaltHex = saltHex,
            triggeredByShake = trigger.triggeredByShake
        )
        return EntropySeedGenerator.generateSeededRandom(sample)
    }
}
