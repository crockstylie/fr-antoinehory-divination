package fr.antoinehory.divination.domain.divination.kaucim

import fr.antoinehory.divination.domain.divination.model.DivinationReading
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.model.DrawnSymbol
import fr.antoinehory.divination.domain.divination.model.FluidityLevel
import fr.antoinehory.divination.domain.divination.model.ReadingSynthesis
import fr.antoinehory.divination.domain.divination.model.SymbolSlotInterpretation
import fr.antoinehory.divination.domain.model.EntropySnapshot
import javax.inject.Inject

/**
 * Decoded metadata persisted in `DrawnItemRecord.zone` for Room v4 replay and analytics.
 */
data class KauCimZoneMetadata(
    val topic: KauCimTopic,
    val jiaobeiThrows: List<JiaobeiResult>,
    val rejectedLotsCount: Int
)

/**
 * Rich Kau Cim evaluation wrapping the transversal [DivinationReading] alongside
 * the drawn [KauCimLot], fortune grade, highlighted [KauCimTopic] (*Jieqian*),
 * and the Jiaobei confirmation history.
 */
data class KauCimEvaluation(
    val spread: KauCimSpreadType,
    val lot: KauCimLot,
    val grade: KauCimFortuneGrade,
    val topic: KauCimTopic,
    val jiaobeiThrows: List<JiaobeiResult>,
    val rejectedLotsCount: Int,
    val requireThreeShengJiao: Boolean,
    val entropySnapshot: EntropySnapshot,
    val reading: DivinationReading<KauCimLot>
) {
    val wasDirectBypass: Boolean
        get() = spread.requiresJiaobeiConfirmation && jiaobeiThrows.none { it.isApproved }
}

/**
 * Pure Kotlin Kau Cim interpreter (`KAU_CIM_TIRAGES_ET_SYNTHESE.md`).
 * Combines the fortune seal, poetic quatrain, and focused Jieqian domain into a transversal
 * [DivinationReading] persistable in `divination_readings` without Room schema changes.
 */
class InterpretKauCimUseCase @Inject constructor() {

    operator fun invoke(
        spread: KauCimSpreadType,
        lot: KauCimLot,
        topic: KauCimTopic,
        jiaobeiThrows: List<JiaobeiResult>,
        rejectedLotsCount: Int,
        requireThreeShengJiao: Boolean,
        entropySnapshot: EntropySnapshot
    ): KauCimEvaluation {
        val slot = spread.slots.first()
        val zoneMeta = encodeZoneMeta(topic, jiaobeiThrows, rejectedLotsCount)
        val drawn = DrawnSymbol(
            symbol = lot,
            slot = slot,
            isReversed = false,
            drawOrder = 0,
            entropySnapshot = entropySnapshot,
            spatialZone = zoneMeta
        )
        val slotInterpretation = SymbolSlotInterpretation(
            drawnSymbol = drawn,
            orientationContextKey = lot.poemResKey,
            modulatedRoleKey = topic.labelResKey
        )
        val fluidity = gradeToFluidity(lot.grade)
        val focusedTopicKey = when (topic) {
            KauCimTopic.GENERAL -> lot.grade.adviceResKey
            KauCimTopic.CAREER -> lot.careerResKey
            KauCimTopic.LOVE -> lot.loveResKey
            KauCimTopic.FINANCE -> lot.financeResKey
            KauCimTopic.HEALTH_TRAVEL -> lot.healthTravelResKey
        }
        val reading = DivinationReading(
            system = DivinationSystem.KAU_CIM,
            spread = spread,
            allowReversals = requireThreeShengJiao,
            drawnSymbols = listOf(drawn),
            slotInterpretations = listOf(slotInterpretation),
            synthesis = ReadingSynthesis(
                archetypeTitleKey = lot.titleResKey,
                dominantGroupKey = lot.grade.name,
                fluidityLevel = fluidity,
                narrativeKey = lot.grade.tempoResKey,
                synergyKey = focusedTopicKey,
                focusSymbolId = lot.id,
                adviceSymbolId = lot.id
            )
        )
        return KauCimEvaluation(
            spread = spread,
            lot = lot,
            grade = lot.grade,
            topic = topic,
            jiaobeiThrows = jiaobeiThrows,
            rejectedLotsCount = rejectedLotsCount,
            requireThreeShengJiao = requireThreeShengJiao,
            entropySnapshot = entropySnapshot,
            reading = reading
        )
    }

    companion object {
        fun gradeToFluidity(grade: KauCimFortuneGrade): FluidityLevel = when (grade) {
            KauCimFortuneGrade.SHANG_SHANG,
            KauCimFortuneGrade.SHANG_JI -> FluidityLevel.FLOWING
            KauCimFortuneGrade.ZHONG_JI,
            KauCimFortuneGrade.ZHONG_PING -> FluidityLevel.BALANCED
            KauCimFortuneGrade.XIA_XIA -> FluidityLevel.CHALLENGING
        }

        fun encodeZoneMeta(
            topic: KauCimTopic,
            jiaobeiThrows: List<JiaobeiResult>,
            rejectedLotsCount: Int
        ): String {
            val throwsPart = jiaobeiThrows.joinToString(",") { it.name }
            return "TOPIC=${topic.name};JIAOBEI=$throwsPart;REJECTED=$rejectedLotsCount"
        }

        fun decodeZoneMeta(raw: String?): KauCimZoneMetadata {
            if (raw.isNullOrBlank()) {
                return KauCimZoneMetadata(
                    topic = KauCimTopic.GENERAL,
                    jiaobeiThrows = emptyList(),
                    rejectedLotsCount = 0
                )
            }
            var topic = KauCimTopic.GENERAL
            var throws = emptyList<JiaobeiResult>()
            var rejected = 0
            raw.split(';').forEach { part ->
                val idx = part.indexOf('=')
                if (idx <= 0) return@forEach
                val k = part.substring(0, idx)
                val v = part.substring(idx + 1)
                when (k) {
                    "TOPIC" -> topic = KauCimTopic.fromId(v) ?: KauCimTopic.GENERAL
                    "JIAOBEI" -> throws = if (v.isBlank()) {
                        emptyList()
                    } else {
                        v.split(',').mapNotNull { JiaobeiResult.fromId(it.trim()) }
                    }
                    "REJECTED" -> rejected = v.toIntOrNull() ?: 0
                }
            }
            return KauCimZoneMetadata(
                topic = topic,
                jiaobeiThrows = throws,
                rejectedLotsCount = rejected
            )
        }
    }
}
