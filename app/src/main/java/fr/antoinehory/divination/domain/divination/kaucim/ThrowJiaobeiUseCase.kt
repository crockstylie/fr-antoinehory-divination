package fr.antoinehory.divination.domain.divination.kaucim

import fr.antoinehory.divination.domain.model.EntropySnapshot
import javax.inject.Inject
import kotlin.random.Random

/**
 * Result of casting the two wooden crescent Jiaobei moon blocks.
 */
data class JiaobeiThrowOutcome(
    val result: JiaobeiResult,
    val firstBlockYang: Boolean,
    val secondBlockYang: Boolean,
    val entropySnapshot: EntropySnapshot
)

/**
 * Pure Kotlin use case simulating the throw of two independent Jiaobei blocks:
 * - 1 Yang (flat) + 1 Yin (curved) -> [JiaobeiResult.SHENG_JIAO] (50%)
 * - 2 Yang (flat) -> [JiaobeiResult.XIAO_JIAO] (25%)
 * - 2 Yin (curved) -> [JiaobeiResult.YIN_JIAO] (25%)
 */
class ThrowJiaobeiUseCase @Inject constructor() {

    operator fun invoke(
        entropySnapshot: EntropySnapshot,
        randomOverride: Random? = null
    ): JiaobeiThrowOutcome {
        val random = randomOverride ?: Random(entropySnapshot.seed)
        val firstYang = random.nextBoolean()
        val secondYang = random.nextBoolean()
        val result = when {
            firstYang != secondYang -> JiaobeiResult.SHENG_JIAO
            firstYang -> JiaobeiResult.XIAO_JIAO
            else -> JiaobeiResult.YIN_JIAO
        }
        return JiaobeiThrowOutcome(
            result = result,
            firstBlockYang = firstYang,
            secondBlockYang = secondYang,
            entropySnapshot = entropySnapshot
        )
    }
}
