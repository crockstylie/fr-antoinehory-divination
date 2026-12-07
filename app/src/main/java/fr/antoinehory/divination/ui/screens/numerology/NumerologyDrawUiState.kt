package fr.antoinehory.divination.ui.screens.numerology

import androidx.annotation.StringRes
import fr.antoinehory.divination.data.database.entity.DivinationReadingEntity
import fr.antoinehory.divination.data.database.entity.UserProfileEntity
import fr.antoinehory.divination.domain.divination.astrology.OfflineCity
import fr.antoinehory.divination.domain.divination.numerology.NumerologyMode
import fr.antoinehory.divination.domain.divination.numerology.NumerologyReadingResult
import fr.antoinehory.divination.domain.model.EntropySnapshot

sealed interface NumerologyDrawPhase {
    data object ChoosingMode : NumerologyDrawPhase
    data object DrawingGuideNumber : NumerologyDrawPhase
    data class ResultComplete(
        val result: NumerologyReadingResult,
        val animateReveal: Boolean = true
    ) : NumerologyDrawPhase
}

data class NumerologyDrawUiState(
    val selectedMode: NumerologyMode = NumerologyMode.FULL_PROFILE,
    val profiles: List<UserProfileEntity> = emptyList(),
    val selectedPrimaryProfileId: Long? = null,
    val selectedSecondaryProfileId: Long? = null,
    val firstNamesA: String = "",
    val usualNameA: String = "",
    val birthLastNameA: String = "",
    val birthDateIsoA: String = "1990-01-01",
    val firstNamesB: String = "",
    val usualNameB: String = "",
    val birthLastNameB: String = "",
    val birthDateIsoB: String = "1992-01-01",
    val wordInput: String = "",
    val useGuideNumber: Boolean = false,
    val yAsVowel: Boolean = true,
    val reduceMastersInCycles: Boolean = true,
    val citySearchResults: List<OfflineCity> = emptyList(),
    val recentReadings: List<DivinationReadingEntity> = emptyList(),
    @param:StringRes val validationErrorRes: Int? = null,
    val phase: NumerologyDrawPhase = NumerologyDrawPhase.ChoosingMode,
    val isAnimatingReveal: Boolean = false,
    val lastEntropySnapshot: EntropySnapshot? = null,
    val pendingQuestionText: String = "",
    val activeReadingId: Long? = null
)
