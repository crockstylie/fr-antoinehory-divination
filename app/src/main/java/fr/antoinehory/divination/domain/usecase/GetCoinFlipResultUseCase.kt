package fr.antoinehory.divination.domain.usecase

import fr.antoinehory.divination.viewmodels.CoinFace
import javax.inject.Inject
import kotlin.random.Random

/**
 * Pure domain use case to determine the result of a coin flip.
 */
class GetCoinFlipResultUseCase @Inject constructor() {

    operator fun invoke(random: Random = Random.Default): CoinFace {
        return if (random.nextBoolean()) CoinFace.HEADS else CoinFace.TAILS
    }
}
