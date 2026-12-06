package fr.antoinehory.divination.domain.usecase

import javax.inject.Inject
import kotlin.random.Random

/**
 * Pure domain use case to pick a Magic 8-Ball answer, avoiding immediate repetition when possible.
 */
class PickMagicBallAnswerUseCase @Inject constructor() {

    operator fun invoke(
        possibleAnswers: List<String>,
        currentResponse: String,
        shufflingMessage: String,
        initialMessage: String,
        defaultAnswerIfEmpty: String,
        random: Random = Random.Default
    ): String {
        if (possibleAnswers.isEmpty()) {
            return defaultAnswerIfEmpty
        }

        val availableResponses = if (
            possibleAnswers.size > 1 &&
            currentResponse != shufflingMessage &&
            currentResponse != initialMessage
        ) {
            possibleAnswers.filterNot { it == currentResponse }
        } else {
            possibleAnswers
        }

        val pool = availableResponses.ifEmpty { possibleAnswers }
        return pool[random.nextInt(pool.size)]
    }
}
