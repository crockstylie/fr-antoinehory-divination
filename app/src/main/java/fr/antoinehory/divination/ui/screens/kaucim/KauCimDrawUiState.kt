package fr.antoinehory.divination.ui.screens.kaucim

import fr.antoinehory.divination.data.database.entity.DivinationReadingEntity
import fr.antoinehory.divination.domain.divination.kaucim.JiaobeiResult
import fr.antoinehory.divination.domain.divination.kaucim.JiaobeiThrowOutcome
import fr.antoinehory.divination.domain.divination.kaucim.KauCimEvaluation
import fr.antoinehory.divination.domain.divination.kaucim.KauCimLot
import fr.antoinehory.divination.domain.divination.kaucim.KauCimSpreadType
import fr.antoinehory.divination.domain.divination.kaucim.KauCimTopic
import fr.antoinehory.divination.domain.model.EntropySnapshot

/**
 * Phases of a Kau Cim (Qiu Qian + Jiaobei) sanctuary consultation.
 */
sealed interface KauCimDrawPhase {
    data object ChoosingSpread : KauCimDrawPhase
    data object ShakingTube : KauCimDrawPhase
    data object JiaobeiConfirmation : KauCimDrawPhase
    data class ReadingComplete(
        val evaluation: KauCimEvaluation,
        val animateReveal: Boolean = true
    ) : KauCimDrawPhase
}

/**
 * UI State for Kau Cim (`KauCimDrawScreen`).
 */
data class KauCimDrawUiState(
    val selectedSpread: KauCimSpreadType = KauCimSpreadType.TEMPLE_RITUAL,
    val selectedTopic: KauCimTopic = KauCimTopic.GENERAL,
    val requireThreeShengJiao: Boolean = false,
    val excludedLotNumbers: Set<Int> = emptySet(),
    val lastRejectedLot: KauCimLot? = null,
    val candidateLot: KauCimLot? = null,
    val candidateEntropySnapshot: EntropySnapshot? = null,
    val jiaobeiHistory: List<JiaobeiResult> = emptyList(),
    val lastJiaobeiOutcome: JiaobeiThrowOutcome? = null,
    val consecutiveShengCount: Int = 0,
    val phase: KauCimDrawPhase = KauCimDrawPhase.ChoosingSpread,
    val isAnimatingReveal: Boolean = false,
    val lastEntropySnapshot: EntropySnapshot? = null,
    val recentReadings: List<DivinationReadingEntity> = emptyList(),
    val pendingQuestionText: String = "",
    val activeReadingId: Long? = null
)
