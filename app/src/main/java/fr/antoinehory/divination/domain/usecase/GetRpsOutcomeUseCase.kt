package fr.antoinehory.divination.domain.usecase

import fr.antoinehory.divination.viewmodels.RPSOutcome
import javax.inject.Inject
import kotlin.random.Random

/**
 * Pure domain use case to pick a Rock-Paper-Scissors outcome.
 */
class GetRpsOutcomeUseCase @Inject constructor() {

    operator fun invoke(random: Random = Random.Default): RPSOutcome {
        val choices = RPSOutcome.entries
        return choices[random.nextInt(choices.size)]
    }
}
