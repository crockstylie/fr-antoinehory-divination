package fr.antoinehory.divination.domain.divination.usecase

import fr.antoinehory.divination.domain.divination.model.DrawnSymbol
import fr.antoinehory.divination.domain.divination.model.OracleSymbol
import fr.antoinehory.divination.domain.divination.model.SpreadSlot
import fr.antoinehory.divination.domain.model.EntropySnapshot
import javax.inject.Inject
import kotlin.random.Random

/**
 * Outcome of drawing a single [OracleSymbol] without replacement from the available deck.
 */
data class DrawOutcome<out T : OracleSymbol>(
    val drawnSymbol: DrawnSymbol<T>,
    val remainingPool: List<T>
)

/**
 * Pure Kotlin use case that draws one symbol without replacement from [availableDeck]
 * and optionally assigns a reversed orientation when [allowReversals] and [OracleSymbol.canBeReversed] are both true.
 */
class DrawOracleSymbolUseCase @Inject constructor() {

    operator fun <T : OracleSymbol> invoke(
        availableDeck: List<T>,
        slot: SpreadSlot,
        drawOrder: Int,
        allowReversals: Boolean,
        random: Random,
        entropySnapshot: EntropySnapshot
    ): DrawOutcome<T> {
        require(availableDeck.isNotEmpty()) { "Cannot draw from an empty deck." }

        val pickedIndex = random.nextInt(availableDeck.size)
        val pickedSymbol = availableDeck[pickedIndex]
        val isReversed = allowReversals && pickedSymbol.canBeReversed && random.nextBoolean()

        val remainingPool = ArrayList<T>(availableDeck.size - 1).apply {
            for (i in availableDeck.indices) {
                if (i != pickedIndex) add(availableDeck[i])
            }
        }

        return DrawOutcome(
            drawnSymbol = DrawnSymbol(
                symbol = pickedSymbol,
                slot = slot,
                isReversed = isReversed,
                drawOrder = drawOrder,
                entropySnapshot = entropySnapshot
            ),
            remainingPool = remainingPool
        )
    }
}
