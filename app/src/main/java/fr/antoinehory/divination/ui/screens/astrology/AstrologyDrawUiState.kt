package fr.antoinehory.divination.ui.screens.astrology

import fr.antoinehory.divination.data.database.entity.DivinationReadingEntity
import fr.antoinehory.divination.data.database.entity.UserProfileEntity
import fr.antoinehory.divination.domain.divination.astrology.AstrologyChartResult
import fr.antoinehory.divination.domain.divination.astrology.AstrologyMode
import fr.antoinehory.divination.domain.divination.astrology.HouseSystem
import fr.antoinehory.divination.domain.divination.astrology.OfflineCity
import fr.antoinehory.divination.domain.model.EntropySnapshot

sealed interface AstrologyDrawPhase {
    data object ChoosingMode : AstrologyDrawPhase
    data object RollingAstroDice : AstrologyDrawPhase
    data class ChartComplete(
        val result: AstrologyChartResult,
        val animateReveal: Boolean = true
    ) : AstrologyDrawPhase
}

data class AstrologyDrawUiState(
    val selectedMode: AstrologyMode = AstrologyMode.NATAL_CHART,
    val profiles: List<UserProfileEntity> = emptyList(),
    val selectedPrimaryProfileId: Long? = null,
    val selectedSecondaryProfileId: Long? = null,
    val houseSystem: HouseSystem = HouseSystem.PLACIDUS,
    val includeMinorAspects: Boolean = false,
    val includeSecondaryPoints: Boolean = true,
    val citySearchResults: List<OfflineCity> = emptyList(),
    val recentReadings: List<DivinationReadingEntity> = emptyList(),
    val phase: AstrologyDrawPhase = AstrologyDrawPhase.ChoosingMode,
    val isAnimatingReveal: Boolean = false,
    val lastEntropySnapshot: EntropySnapshot? = null,
    val pendingQuestionText: String = "",
    val activeReadingId: Long? = null
) {
    val selectedPrimaryProfile: UserProfileEntity?
        get() = profiles.firstOrNull { it.id == selectedPrimaryProfileId }
            ?: profiles.firstOrNull { it.isPrimary }
            ?: profiles.firstOrNull()

    val selectedSecondaryProfile: UserProfileEntity?
        get() {
            val primaryId = selectedPrimaryProfile?.id
            return profiles.firstOrNull { it.id == selectedSecondaryProfileId }
                ?: profiles.firstOrNull { it.id != primaryId }
                ?: selectedPrimaryProfile
        }
}
