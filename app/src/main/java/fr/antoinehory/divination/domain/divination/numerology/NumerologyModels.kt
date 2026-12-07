package fr.antoinehory.divination.domain.divination.numerology

import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.model.FluidityLevel
import fr.antoinehory.divination.domain.divination.model.OracleSymbol
import fr.antoinehory.divination.domain.divination.model.SpreadDefinition
import fr.antoinehory.divination.domain.divination.model.SpreadLayoutType
import fr.antoinehory.divination.domain.divination.model.SpreadSlot

/**
 * Pure Kotlin domain models for Pythagorean Numerology (Lot D6).
 * Zero `android.*` imports.
 */
enum class NumerologyNumber(
    val value: Int,
    val baseValue: Int,
    val isMaster: Boolean,
    override val id: String,
    val formattedLabel: String
) : OracleSymbol {
    ONE(1, 1, false, "NUM_1", "1"),
    TWO(2, 2, false, "NUM_2", "2"),
    THREE(3, 3, false, "NUM_3", "3"),
    FOUR(4, 4, false, "NUM_4", "4"),
    FIVE(5, 5, false, "NUM_5", "5"),
    SIX(6, 6, false, "NUM_6", "6"),
    SEVEN(7, 7, false, "NUM_7", "7"),
    EIGHT(8, 8, false, "NUM_8", "8"),
    NINE(9, 9, false, "NUM_9", "9"),
    ELEVEN(11, 2, true, "NUM_11", "11/2"),
    TWENTY_TWO(22, 4, true, "NUM_22", "22/4"),
    THIRTY_THREE(33, 6, true, "NUM_33", "33/6");

    override val order: Int get() = value
    override val canBeReversed: Boolean get() = false
    override val groupKey: String get() = if (isMaster) "MASTERS" else "FUNDAMENTAL"

    companion object {
        fun fromId(id: String): NumerologyNumber? = entries.firstOrNull { it.id == id }

        fun fromValue(value: Int): NumerologyNumber =
            entries.firstOrNull { it.value == value } ?: run {
                val base = ((value - 1).mod(9)) + 1
                entries.first { !it.isMaster && it.value == base }
            }
    }
}

enum class KarmicDebt(
    val rawNumber: Int,
    val reducedBase: Int,
    val id: String,
    val formattedLabel: String
) {
    DEBT_13(13, 4, "KARMIC_13", "13/4"),
    DEBT_14(14, 5, "KARMIC_14", "14/5"),
    DEBT_16(16, 7, "KARMIC_16", "16/7"),
    DEBT_19(19, 1, "KARMIC_19", "19/1");

    companion object {
        fun fromRaw(raw: Int): KarmicDebt? = entries.firstOrNull { it.rawNumber == raw }
        fun fromId(id: String): KarmicDebt? = entries.firstOrNull { it.id == id }
    }
}

data class ReducedNumerologyValue(
    val number: NumerologyNumber,
    val rawSum: Int,
    val karmicDebt: KarmicDebt? = null
) {
    val displayLabel: String
        get() = if (karmicDebt != null) {
            "${number.formattedLabel} (${karmicDebt.formattedLabel})"
        } else {
            number.formattedLabel
        }
}

enum class NumerologyMode(
    override val id: String,
    override val symbolCount: Int,
    override val layoutType: SpreadLayoutType,
    override val titleResKey: String,
    override val levelResKey: String,
    override val descriptionResKey: String,
    override val intentionPromptResKey: String
) : SpreadDefinition {
    FULL_PROFILE(
        id = "FULL_PROFILE",
        symbolCount = 6,
        layoutType = SpreadLayoutType.SINGLE,
        titleResKey = "num_mode_full_title",
        levelResKey = "num_mode_full_level",
        descriptionResKey = "num_mode_full_desc",
        intentionPromptResKey = "num_intention_full"
    ),
    PERSONAL_WEATHER(
        id = "PERSONAL_WEATHER",
        symbolCount = 3,
        layoutType = SpreadLayoutType.LINE_3,
        titleResKey = "num_mode_weather_title",
        levelResKey = "num_mode_weather_level",
        descriptionResKey = "num_mode_weather_desc",
        intentionPromptResKey = "num_intention_weather"
    ),
    COMPATIBILITY(
        id = "COMPATIBILITY",
        symbolCount = 4,
        layoutType = SpreadLayoutType.QUAD_4,
        titleResKey = "num_mode_compat_title",
        levelResKey = "num_mode_compat_level",
        descriptionResKey = "num_mode_compat_desc",
        intentionPromptResKey = "num_intention_compat"
    ),
    WORD_VIBRATION(
        id = "WORD_VIBRATION",
        symbolCount = 2,
        layoutType = SpreadLayoutType.BINARY_TWO,
        titleResKey = "num_mode_word_title",
        levelResKey = "num_mode_word_level",
        descriptionResKey = "num_mode_word_desc",
        intentionPromptResKey = "num_intention_word"
    );

    override val system: DivinationSystem get() = DivinationSystem.NUMEROLOGY
    override val slots: List<SpreadSlot> get() = emptyList()

    companion object {
        fun fromId(id: String): NumerologyMode? = entries.firstOrNull { it.id == id }
    }
}

enum class InclusionHouseLevel {
    EMPTY,
    BALANCED,
    EXCESS
}

data class InclusionHouse(
    val digit: Int,
    val count: Int,
    val level: InclusionHouseLevel
)

enum class PythagoreanArrowType(
    val id: String,
    val digits: List<Int>
) {
    PLANNING_123("PLANNING_123", listOf(1, 2, 3)),
    WILLPOWER_456("WILLPOWER_456", listOf(4, 5, 6)),
    ACTIVITY_789("ACTIVITY_789", listOf(7, 8, 9)),
    ACTION_147("ACTION_147", listOf(1, 4, 7)),
    EMOTION_258("EMOTION_258", listOf(2, 5, 8)),
    INTELLECT_369("INTELLECT_369", listOf(3, 6, 9)),
    DETERMINATION_159("DETERMINATION_159", listOf(1, 5, 9)),
    SPIRITUALITY_357("SPIRITUALITY_357", listOf(3, 5, 7))
}

enum class ArrowStatus {
    PRESENT,
    MISSING
}

data class PythagoreanArrow(
    val type: PythagoreanArrowType,
    val status: ArrowStatus
)

data class PinnacleCycle(
    val index: Int,
    val startAge: Int,
    val endAge: Int?,
    val pinnacle: ReducedNumerologyValue,
    val challenge: Int
)

data class MonthlyCyclePoint(
    val month: Int,
    val personalMonth: NumerologyNumber
)

data class NumerologyProfileInput(
    val displayName: String,
    val firstNames: String,
    val usualFirstName: String,
    val birthLastName: String,
    val birthYear: Int,
    val birthMonth: Int,
    val birthDay: Int
)

data class NumerologyProfileCalculation(
    val input: NumerologyProfileInput,
    val referenceYear: Int,
    val referenceMonth: Int,
    val referenceDay: Int,
    val lifePath: ReducedNumerologyValue,
    val expression: ReducedNumerologyValue,
    val soulUrge: ReducedNumerologyValue,
    val personality: ReducedNumerologyValue,
    val activeNumber: ReducedNumerologyValue,
    val hereditaryNumber: ReducedNumerologyValue,
    val maturity: ReducedNumerologyValue,
    val personalYear: ReducedNumerologyValue,
    val personalMonth: ReducedNumerologyValue,
    val personalDay: ReducedNumerologyValue,
    val monthlyForecast: List<MonthlyCyclePoint>,
    val pinnacles: List<PinnacleCycle>,
    val inclusionGrid: List<InclusionHouse>,
    val arrows: List<PythagoreanArrow>,
    val karmicLessons: List<Int>,
    val excessHouses: List<Int>,
    val karmicDebts: List<KarmicDebt>
) {
    val activePinnacleIndex: Int
        get() {
            val age = (referenceYear - input.birthYear).coerceAtLeast(0)
            return pinnacles.firstOrNull { cycle ->
                age >= cycle.startAge && (cycle.endAge == null || age <= cycle.endAge)
            }?.index ?: 1
        }
}

enum class CompatibilityTone {
    HARMONIC,
    COMPLEMENTARY,
    DYNAMIC
}

data class NumerologyCompatibilitySummary(
    val primaryProfile: NumerologyProfileCalculation,
    val secondaryProfile: NumerologyProfileCalculation,
    val harmonyScorePercent: Int,
    val lifePathPair: Pair<NumerologyNumber, NumerologyNumber>,
    val expressionPair: Pair<NumerologyNumber, NumerologyNumber>,
    val soulUrgePair: Pair<NumerologyNumber, NumerologyNumber>,
    val lifePathHarmony: CompatibilityTone,
    val expressionHarmony: CompatibilityTone,
    val soulUrgeHarmony: CompatibilityTone
)

data class WordVibrationResult(
    val rawText: String,
    val normalizedText: String,
    val totalValue: ReducedNumerologyValue,
    val vowelsValue: ReducedNumerologyValue,
    val consonantsValue: ReducedNumerologyValue,
    val letterBreakdown: List<Pair<Char, Int>>,
    val inclusionCounts: Map<Int, Int>,
    val guideNumber: NumerologyNumber? = null
)

enum class CentralAxisTone {
    SYNERGISTIC,
    COMPLEMENTARY,
    CREATIVE_TENSION
}

enum class InnerOuterTone {
    ALIGNED,
    COMPLEMENTARY,
    CONTRASTED
}

data class NumerologySynthesis(
    val fluidityLevel: FluidityLevel,
    val centralAxisTone: CentralAxisTone,
    val innerOuterTone: InnerOuterTone,
    val dominantHouse: Int?,
    val karmicLessons: List<Int>,
    val karmicDebts: List<KarmicDebt>,
    val activePinnacleIndex: Int?,
    val highlightKeyNumber: NumerologyNumber
)

data class NumerologyReadingResult(
    val mode: NumerologyMode,
    val yAsVowel: Boolean,
    val reduceMastersInCycles: Boolean,
    val primaryProfile: NumerologyProfileCalculation? = null,
    val secondaryProfile: NumerologyProfileCalculation? = null,
    val compatibility: NumerologyCompatibilitySummary? = null,
    val wordVibration: WordVibrationResult? = null,
    val synthesis: NumerologySynthesis
)
