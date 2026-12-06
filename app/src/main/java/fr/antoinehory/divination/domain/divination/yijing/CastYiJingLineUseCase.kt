package fr.antoinehory.divination.domain.divination.yijing

import fr.antoinehory.divination.domain.divination.model.DrawnSymbol
import fr.antoinehory.divination.domain.divination.model.SpreadSlot
import fr.antoinehory.divination.domain.model.EntropySnapshot
import javax.inject.Inject
import kotlin.random.Random

/**
 * Visual & mathematical outcome of casting one Yi Jing line (6, 7, 8, or 9).
 *
 * - For [YiJingMethod.THREE_COINS], [coinValues] lists the 3 coin values (`2 = Yin`, `3 = Yang`).
 * - For [YiJingMethod.YARROW_STALKS], [stalkRemainders] lists the 3 bundle counts (`5/9`, `4/8`, `4/8`).
 */
data class YiJingCastLineOutcome(
    val drawnLine: DrawnSymbol<YiJingLineSymbol>,
    val lineValue: YiJingLineValue,
    val coinValues: List<Int> = emptyList(),
    val stalkRemainders: List<Int> = emptyList()
)

/**
 * Pure Kotlin use case generating a single Yi Jing line with exact traditional probabilities:
 * - **Three Coins**: `6` (`1/8`), `7` (`3/8`), `8` (`3/8`), `9` (`1/8`)
 * - **Yarrow Stalks (49 stalks)**: `6` (`1/16`), `7` (`5/16`), `8` (`7/16`), `9` (`3/16`)
 */
class CastYiJingLineUseCase @Inject constructor() {

    operator fun invoke(
        method: YiJingMethod,
        slot: SpreadSlot,
        drawOrder: Int,
        random: Random,
        entropySnapshot: EntropySnapshot
    ): YiJingCastLineOutcome {
        return when (method) {
            YiJingMethod.THREE_COINS -> castThreeCoins(slot, drawOrder, random, entropySnapshot)
            YiJingMethod.YARROW_STALKS -> castYarrowStalks(slot, drawOrder, random, entropySnapshot)
        }
    }

    private fun castThreeCoins(
        slot: SpreadSlot,
        drawOrder: Int,
        random: Random,
        entropySnapshot: EntropySnapshot
    ): YiJingCastLineOutcome {
        val coins = List(3) { if (random.nextBoolean()) 3 else 2 }
        val sum = coins.sum()
        val lineValue = requireNotNull(YiJingLineValue.fromNumeric(sum))
        val symbol = YiJingLineSymbol.fromValue(lineValue)
        return YiJingCastLineOutcome(
            drawnLine = DrawnSymbol(
                symbol = symbol,
                slot = slot,
                isReversed = lineValue.isMutant,
                drawOrder = drawOrder,
                entropySnapshot = entropySnapshot
            ),
            lineValue = lineValue,
            coinValues = coins
        )
    }

    private fun castYarrowStalks(
        slot: SpreadSlot,
        drawOrder: Int,
        random: Random,
        entropySnapshot: EntropySnapshot
    ): YiJingCastLineOutcome {
        val roll = random.nextInt(16)
        val lineValue = when (roll) {
            0 -> YiJingLineValue.OLD_YIN           // 1/16 (6.25%)
            in 1..5 -> YiJingLineValue.YOUNG_YANG  // 5/16 (31.25%)
            in 6..12 -> YiJingLineValue.YOUNG_YIN  // 7/16 (43.75%)
            else -> YiJingLineValue.OLD_YANG       // 3/16 (18.75%)
        }

        // Authentic 49-stalk bundle remainders producing the chosen line value:
        // Small remainder (5 in 1st div, 4 in 2nd/3rd) = 3; Large remainder (9 in 1st div, 8 in 2nd/3rd) = 2
        val stalkRemainders = when (lineValue) {
            YiJingLineValue.OLD_YIN -> listOf(9, 8, 8)
            YiJingLineValue.OLD_YANG -> listOf(5, 4, 4)
            YiJingLineValue.YOUNG_YANG -> when (random.nextInt(3)) {
                0 -> listOf(5, 8, 8)
                1 -> listOf(9, 4, 8)
                else -> listOf(9, 8, 4)
            }
            YiJingLineValue.YOUNG_YIN -> when (random.nextInt(3)) {
                0 -> listOf(9, 4, 4)
                1 -> listOf(5, 8, 4)
                else -> listOf(5, 4, 8)
            }
        }

        val symbol = YiJingLineSymbol.fromValue(lineValue)
        return YiJingCastLineOutcome(
            drawnLine = DrawnSymbol(
                symbol = symbol,
                slot = slot,
                isReversed = lineValue.isMutant,
                drawOrder = drawOrder,
                entropySnapshot = entropySnapshot
            ),
            lineValue = lineValue,
            stalkRemainders = stalkRemainders
        )
    }
}
