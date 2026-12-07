package fr.antoinehory.divination.domain.divination.kaucim

import fr.antoinehory.divination.domain.model.EntropySnapshot
import javax.inject.Inject
import kotlin.random.Random

/**
 * Result of shaking a single Qian bamboo stick out of the Qiantong cylinder.
 */
data class KauCimStickDrawOutcome(
    val lot: KauCimLot,
    val remainingPoolSize: Int,
    val entropySnapshot: EntropySnapshot
)

/**
 * Pure Kotlin use case drawing one stick (`1..100`) from the Qiantong cylinder while excluding
 * any sticks previously rejected by Yin Jiao during the current ritual session.
 */
class DrawKauCimStickUseCase @Inject constructor() {

    operator fun invoke(
        excludedLotNumbers: Set<Int> = emptySet(),
        entropySnapshot: EntropySnapshot,
        randomOverride: Random? = null
    ): KauCimStickDrawOutcome {
        val random = randomOverride ?: Random(entropySnapshot.seed)
        val candidates = KauCimLots.ALL_100.filter { it.number !in excludedLotNumbers }
        val pool = candidates.ifEmpty { KauCimLots.ALL_100 }
        val selected = pool[random.nextInt(pool.size)]
        return KauCimStickDrawOutcome(
            lot = selected,
            remainingPoolSize = (pool.size - 1).coerceAtLeast(0),
            entropySnapshot = entropySnapshot
        )
    }
}
