package fr.antoinehory.divination.domain.entropy

import fr.antoinehory.divination.domain.model.EntropyRawSample
import fr.antoinehory.divination.domain.model.EntropySnapshot
import java.security.MessageDigest
import java.util.Locale
import kotlin.random.Random

/**
 * Complete result of forging a 64-bit SHA-256 PRNG seed from an [EntropyRawSample].
 */
data class EntropySeedOutcome(
    val random: Random,
    val snapshot: EntropySnapshot
)

/**
 * Deterministic SHA-256 seed generator from hybrid hardware + temporal + CSPRNG entropy.
 * Pure Kotlin / JVM standard (zero `android.*` imports), 100% unit-testable on JVM.
 */
object EntropySeedGenerator {

    /**
     * Hashes [sample] with `SHA-256`, extracts the first 8 bytes (Big-Endian) as a 64-bit `Long` seed,
     * initializes a seeded [Random], and produces the auditable [EntropySnapshot].
     */
    fun generateSeededRandom(sample: EntropyRawSample): EntropySeedOutcome {
        val canonical = sample.toCanonicalString()
        val digestBytes = sha256Bytes(canonical)
        val fullHashHex = bytesToHexUpper(digestBytes)
        val shortHashHex = "#" + fullHashHex.take(6)
        val seed = firstEightBytesToLong(digestBytes)

        val hasGyro = sample.gyroX != null && sample.gyroY != null && sample.gyroZ != null
        val hasAccel = sample.accelX != null && sample.accelY != null && sample.accelZ != null

        val gyroSummary = if (hasGyro) {
            String.format(
                Locale.US,
                "X=%.3f, Y=%.3f, Z=%.3f rad/s",
                sample.gyroX,
                sample.gyroY,
                sample.gyroZ
            )
        } else {
            null
        }

        val accelSummary = if (hasAccel) {
            String.format(
                Locale.US,
                "X=%.2f, Y=%.2f, Z=%.2f m/s²",
                sample.accelX,
                sample.accelY,
                sample.accelZ
            )
        } else {
            null
        }

        val timingSummary = "t=${sample.epochMillis}ms | Δnano=${sample.nanoTime % 1_000_000_000L}ns"

        val snapshot = EntropySnapshot(
            fullHashHex = fullHashHex,
            shortHashHex = shortHashHex,
            seed = seed,
            hasGyroscope = hasGyro,
            hasAccelerometer = hasAccel,
            triggeredByShake = sample.triggeredByShake,
            gyroSummary = gyroSummary,
            accelSummary = accelSummary,
            timingSummary = timingSummary,
            touchX = sample.touchX,
            touchY = sample.touchY,
            pressDurationMs = sample.pressDurationMs,
            saltHex = sample.secureSaltHex,
            rollCounter = sample.rollCounter
        )

        return EntropySeedOutcome(
            random = Random(seed),
            snapshot = snapshot
        )
    }

    /**
     * Computes the SHA-256 digest (32 bytes) of a UTF-8 string.
     */
    fun sha256Bytes(input: String): ByteArray {
        val digest = MessageDigest.getInstance("SHA-256")
        return digest.digest(input.toByteArray(Charsets.UTF_8))
    }

    /**
     * Converts the first 8 bytes of a byte array into a 64-bit `Long` (Big-Endian).
     */
    fun firstEightBytesToLong(bytes: ByteArray): Long {
        require(bytes.size >= 8) { "ByteArray must have at least 8 bytes (had ${bytes.size})" }
        var result = 0L
        for (i in 0 until 8) {
            result = (result shl 8) or (bytes[i].toLong() and 0xFFL)
        }
        return result
    }

    private fun bytesToHexUpper(bytes: ByteArray): String {
        val hexChars = "0123456789ABCDEF"
        val sb = StringBuilder(bytes.size * 2)
        for (b in bytes) {
            val v = b.toInt() and 0xFF
            sb.append(hexChars[v ushr 4])
            sb.append(hexChars[v and 0x0F])
        }
        return sb.toString()
    }
}
