package fr.antoinehory.divination.domain.usecase

import fr.antoinehory.divination.data.model.DiceConfig
import fr.antoinehory.divination.viewmodels.IndividualDiceRollResult
import javax.inject.Inject
import kotlin.random.Random

/**
 * Result of executing a dice set roll.
 */
data class DiceSetRollOutcome(
    val results: List<IndividualDiceRollResult>,
    val totalSum: Int,
    val logSummaryDetails: String
)

/**
 * Pure domain use case that rolls a dice set or re-rolls unlocked dice from previous results.
 */
class RollDiceSetUseCase @Inject constructor() {

    operator fun invoke(
        diceConfigs: List<DiceConfig>,
        previousResults: List<IndividualDiceRollResult>,
        random: Random = Random.Default
    ): DiceSetRollOutcome {
        val newResults = mutableListOf<IndividualDiceRollResult>()
        var totalSum = 0

        if (previousResults.isEmpty()) {
            diceConfigs.forEachIndexed { configIndex, diceConfig ->
                repeat(diceConfig.count) { rollIndex ->
                    val rollValue = random.nextInt(1, diceConfig.diceType.sides + 1)
                    newResults.add(
                        IndividualDiceRollResult(
                            diceType = diceConfig.diceType,
                            value = rollValue,
                            configIndex = configIndex,
                            rollIndex = rollIndex,
                            isLocked = false
                        )
                    )
                    totalSum += rollValue
                }
            }
        } else {
            previousResults.forEach { previous ->
                if (previous.isLocked) {
                    newResults.add(previous)
                    totalSum += previous.value
                } else {
                    val rollValue = random.nextInt(1, previous.diceType.sides + 1)
                    newResults.add(previous.copy(value = rollValue, isLocked = false))
                    totalSum += rollValue
                }
            }
        }

        val logSummaryDetails = newResults.joinToString {
            "${it.value}${if (it.isLocked) "(L)" else ""}/${it.diceType.sides}"
        }

        return DiceSetRollOutcome(
            results = newResults,
            totalSum = totalSum,
            logSummaryDetails = logSummaryDetails
        )
    }
}
