package fr.antoinehory.divination.ui.screens.yijing

import fr.antoinehory.divination.data.database.entity.DivinationReadingEntity
import fr.antoinehory.divination.domain.divination.yijing.YiJingCastLineOutcome
import fr.antoinehory.divination.domain.divination.yijing.YiJingCastSpeed
import fr.antoinehory.divination.domain.divination.yijing.YiJingMethod
import fr.antoinehory.divination.domain.divination.yijing.YiJingReadingEvaluation
import fr.antoinehory.divination.domain.model.EntropySnapshot

/**
 * Sequential phases of the Yi Jing consultation workflow.
 */
sealed interface YiJingDrawPhase {
    data object ChoosingMethod : YiJingDrawPhase
    data object CastingLines : YiJingDrawPhase
    data class ReadingComplete(
        val evaluation: YiJingReadingEvaluation,
        val selectedLineNumber: Int? = null
    ) : YiJingDrawPhase
}

/**
 * UI state for [YiJingDrawScreen].
 */
data class YiJingDrawUiState(
    val selectedMethod: YiJingMethod = YiJingMethod.THREE_COINS,
    val selectedSpeed: YiJingCastSpeed = YiJingCastSpeed.STEP_BY_STEP,
    val phase: YiJingDrawPhase = YiJingDrawPhase.ChoosingMethod,
    val castOutcomes: List<YiJingCastLineOutcome> = emptyList(),
    val isAutoCasting: Boolean = false,
    val isTransitioning: Boolean = false,
    val lastEntropySnapshot: EntropySnapshot? = null,
    val recentReadings: List<DivinationReadingEntity> = emptyList(),
    val pendingQuestionText: String = "",
    val activeReadingId: Long? = null
)
