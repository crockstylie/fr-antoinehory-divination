package fr.antoinehory.divination.ui.divination.numerology

import androidx.annotation.StringRes
import fr.antoinehory.divination.R
import fr.antoinehory.divination.data.database.entity.UserProfileEntity
import fr.antoinehory.divination.domain.divination.model.DivinationReading
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.model.DrawnSymbol
import fr.antoinehory.divination.domain.divination.model.FluidityLevel
import fr.antoinehory.divination.domain.divination.model.ReadingSynthesis
import fr.antoinehory.divination.domain.divination.model.SlotCategory
import fr.antoinehory.divination.domain.divination.model.SpreadSlot
import fr.antoinehory.divination.domain.divination.model.SymbolSlotInterpretation
import fr.antoinehory.divination.domain.divination.numerology.CalculateNumerologyProfileUseCase
import fr.antoinehory.divination.domain.divination.numerology.CentralAxisTone
import fr.antoinehory.divination.domain.divination.numerology.CompatibilityTone
import fr.antoinehory.divination.domain.divination.numerology.InclusionHouse
import fr.antoinehory.divination.domain.divination.numerology.InclusionHouseLevel
import fr.antoinehory.divination.domain.divination.numerology.InnerOuterTone
import fr.antoinehory.divination.domain.divination.numerology.KarmicDebt
import fr.antoinehory.divination.domain.divination.numerology.NumerologyMode
import fr.antoinehory.divination.domain.divination.numerology.NumerologyNumber
import fr.antoinehory.divination.domain.divination.numerology.NumerologyProfileInput
import fr.antoinehory.divination.domain.divination.numerology.NumerologyReadingCodec
import fr.antoinehory.divination.domain.divination.numerology.NumerologyReadingResult
import fr.antoinehory.divination.domain.divination.numerology.PythagoreanArrowType
import fr.antoinehory.divination.domain.model.EntropySnapshot
import java.time.LocalDate

val NumerologyMode.modeTitleRes: Int
    @StringRes get() = when (this) {
        NumerologyMode.FULL_PROFILE -> R.string.num_mode_full_title
        NumerologyMode.PERSONAL_WEATHER -> R.string.num_mode_weather_title
        NumerologyMode.COMPATIBILITY -> R.string.num_mode_compat_title
        NumerologyMode.WORD_VIBRATION -> R.string.num_mode_word_title
    }

val NumerologyMode.modeLevelRes: Int
    @StringRes get() = when (this) {
        NumerologyMode.FULL_PROFILE -> R.string.num_mode_full_level
        NumerologyMode.PERSONAL_WEATHER -> R.string.num_mode_weather_level
        NumerologyMode.COMPATIBILITY -> R.string.num_mode_compat_level
        NumerologyMode.WORD_VIBRATION -> R.string.num_mode_word_level
    }

val NumerologyMode.modeDescRes: Int
    @StringRes get() = when (this) {
        NumerologyMode.FULL_PROFILE -> R.string.num_mode_full_desc
        NumerologyMode.PERSONAL_WEATHER -> R.string.num_mode_weather_desc
        NumerologyMode.COMPATIBILITY -> R.string.num_mode_compat_desc
        NumerologyMode.WORD_VIBRATION -> R.string.num_mode_word_desc
    }

val NumerologyMode.intentionRes: Int
    @StringRes get() = when (this) {
        NumerologyMode.FULL_PROFILE -> R.string.num_intention_full
        NumerologyMode.PERSONAL_WEATHER -> R.string.num_intention_weather
        NumerologyMode.COMPATIBILITY -> R.string.num_intention_compat
        NumerologyMode.WORD_VIBRATION -> R.string.num_intention_word
    }

val NumerologyNumber.titleRes: Int
    @StringRes get() = when (this) {
        NumerologyNumber.ONE -> R.string.num_num_1_title
        NumerologyNumber.TWO -> R.string.num_num_2_title
        NumerologyNumber.THREE -> R.string.num_num_3_title
        NumerologyNumber.FOUR -> R.string.num_num_4_title
        NumerologyNumber.FIVE -> R.string.num_num_5_title
        NumerologyNumber.SIX -> R.string.num_num_6_title
        NumerologyNumber.SEVEN -> R.string.num_num_7_title
        NumerologyNumber.EIGHT -> R.string.num_num_8_title
        NumerologyNumber.NINE -> R.string.num_num_9_title
        NumerologyNumber.ELEVEN -> R.string.num_num_11_title
        NumerologyNumber.TWENTY_TWO -> R.string.num_num_22_title
        NumerologyNumber.THIRTY_THREE -> R.string.num_num_33_title
    }

val NumerologyNumber.archetypeRes: Int
    @StringRes get() = when (this) {
        NumerologyNumber.ONE -> R.string.num_num_1_archetype
        NumerologyNumber.TWO -> R.string.num_num_2_archetype
        NumerologyNumber.THREE -> R.string.num_num_3_archetype
        NumerologyNumber.FOUR -> R.string.num_num_4_archetype
        NumerologyNumber.FIVE -> R.string.num_num_5_archetype
        NumerologyNumber.SIX -> R.string.num_num_6_archetype
        NumerologyNumber.SEVEN -> R.string.num_num_7_archetype
        NumerologyNumber.EIGHT -> R.string.num_num_8_archetype
        NumerologyNumber.NINE -> R.string.num_num_9_archetype
        NumerologyNumber.ELEVEN -> R.string.num_num_11_archetype
        NumerologyNumber.TWENTY_TWO -> R.string.num_num_22_archetype
        NumerologyNumber.THIRTY_THREE -> R.string.num_num_33_archetype
    }

val NumerologyNumber.keywordsRes: Int
    @StringRes get() = when (this) {
        NumerologyNumber.ONE -> R.string.num_num_1_keywords
        NumerologyNumber.TWO -> R.string.num_num_2_keywords
        NumerologyNumber.THREE -> R.string.num_num_3_keywords
        NumerologyNumber.FOUR -> R.string.num_num_4_keywords
        NumerologyNumber.FIVE -> R.string.num_num_5_keywords
        NumerologyNumber.SIX -> R.string.num_num_6_keywords
        NumerologyNumber.SEVEN -> R.string.num_num_7_keywords
        NumerologyNumber.EIGHT -> R.string.num_num_8_keywords
        NumerologyNumber.NINE -> R.string.num_num_9_keywords
        NumerologyNumber.ELEVEN -> R.string.num_num_11_keywords
        NumerologyNumber.TWENTY_TWO -> R.string.num_num_22_keywords
        NumerologyNumber.THIRTY_THREE -> R.string.num_num_33_keywords
    }

val NumerologyNumber.strengthsRes: Int
    @StringRes get() = when (this) {
        NumerologyNumber.ONE -> R.string.num_num_1_strengths
        NumerologyNumber.TWO -> R.string.num_num_2_strengths
        NumerologyNumber.THREE -> R.string.num_num_3_strengths
        NumerologyNumber.FOUR -> R.string.num_num_4_strengths
        NumerologyNumber.FIVE -> R.string.num_num_5_strengths
        NumerologyNumber.SIX -> R.string.num_num_6_strengths
        NumerologyNumber.SEVEN -> R.string.num_num_7_strengths
        NumerologyNumber.EIGHT -> R.string.num_num_8_strengths
        NumerologyNumber.NINE -> R.string.num_num_9_strengths
        NumerologyNumber.ELEVEN -> R.string.num_num_11_strengths
        NumerologyNumber.TWENTY_TWO -> R.string.num_num_22_strengths
        NumerologyNumber.THIRTY_THREE -> R.string.num_num_33_strengths
    }

val NumerologyNumber.challengesRes: Int
    @StringRes get() = when (this) {
        NumerologyNumber.ONE -> R.string.num_num_1_challenges
        NumerologyNumber.TWO -> R.string.num_num_2_challenges
        NumerologyNumber.THREE -> R.string.num_num_3_challenges
        NumerologyNumber.FOUR -> R.string.num_num_4_challenges
        NumerologyNumber.FIVE -> R.string.num_num_5_challenges
        NumerologyNumber.SIX -> R.string.num_num_6_challenges
        NumerologyNumber.SEVEN -> R.string.num_num_7_challenges
        NumerologyNumber.EIGHT -> R.string.num_num_8_challenges
        NumerologyNumber.NINE -> R.string.num_num_9_challenges
        NumerologyNumber.ELEVEN -> R.string.num_num_11_challenges
        NumerologyNumber.TWENTY_TWO -> R.string.num_num_22_challenges
        NumerologyNumber.THIRTY_THREE -> R.string.num_num_33_challenges
    }

val KarmicDebt.titleRes: Int
    @StringRes get() = when (this) {
        KarmicDebt.DEBT_13 -> R.string.num_karmic_13_title
        KarmicDebt.DEBT_14 -> R.string.num_karmic_14_title
        KarmicDebt.DEBT_16 -> R.string.num_karmic_16_title
        KarmicDebt.DEBT_19 -> R.string.num_karmic_19_title
    }

val KarmicDebt.subtitleRes: Int
    @StringRes get() = when (this) {
        KarmicDebt.DEBT_13 -> R.string.num_karmic_13_subtitle
        KarmicDebt.DEBT_14 -> R.string.num_karmic_14_subtitle
        KarmicDebt.DEBT_16 -> R.string.num_karmic_16_subtitle
        KarmicDebt.DEBT_19 -> R.string.num_karmic_19_subtitle
    }

val KarmicDebt.keywordsRes: Int
    @StringRes get() = when (this) {
        KarmicDebt.DEBT_13 -> R.string.num_karmic_13_keywords
        KarmicDebt.DEBT_14 -> R.string.num_karmic_14_keywords
        KarmicDebt.DEBT_16 -> R.string.num_karmic_16_keywords
        KarmicDebt.DEBT_19 -> R.string.num_karmic_19_keywords
    }

val KarmicDebt.meaningRes: Int
    @StringRes get() = when (this) {
        KarmicDebt.DEBT_13 -> R.string.num_karmic_13_meaning
        KarmicDebt.DEBT_14 -> R.string.num_karmic_14_meaning
        KarmicDebt.DEBT_16 -> R.string.num_karmic_16_meaning
        KarmicDebt.DEBT_19 -> R.string.num_karmic_19_meaning
    }

val KarmicDebt.adviceRes: Int
    @StringRes get() = when (this) {
        KarmicDebt.DEBT_13 -> R.string.num_karmic_13_advice
        KarmicDebt.DEBT_14 -> R.string.num_karmic_14_advice
        KarmicDebt.DEBT_16 -> R.string.num_karmic_16_advice
        KarmicDebt.DEBT_19 -> R.string.num_karmic_19_advice
    }

@StringRes
fun inclusionHouseTitleRes(digit: Int): Int = when (digit) {
    1 -> R.string.num_house_1_title
    2 -> R.string.num_house_2_title
    3 -> R.string.num_house_3_title
    4 -> R.string.num_house_4_title
    5 -> R.string.num_house_5_title
    6 -> R.string.num_house_6_title
    7 -> R.string.num_house_7_title
    8 -> R.string.num_house_8_title
    else -> R.string.num_house_9_title
}

@StringRes
fun inclusionHouseMessageRes(house: InclusionHouse): Int = when (house.level) {
    InclusionHouseLevel.EMPTY -> when (house.digit) {
        1 -> R.string.num_house_1_empty
        2 -> R.string.num_house_2_empty
        3 -> R.string.num_house_3_empty
        4 -> R.string.num_house_4_empty
        5 -> R.string.num_house_5_empty
        6 -> R.string.num_house_6_empty
        7 -> R.string.num_house_7_empty
        8 -> R.string.num_house_8_empty
        else -> R.string.num_house_9_empty
    }
    InclusionHouseLevel.BALANCED -> when (house.digit) {
        1 -> R.string.num_house_1_balanced
        2 -> R.string.num_house_2_balanced
        3 -> R.string.num_house_3_balanced
        4 -> R.string.num_house_4_balanced
        5 -> R.string.num_house_5_balanced
        6 -> R.string.num_house_6_balanced
        7 -> R.string.num_house_7_balanced
        8 -> R.string.num_house_8_balanced
        else -> R.string.num_house_9_balanced
    }
    InclusionHouseLevel.EXCESS -> when (house.digit) {
        1 -> R.string.num_house_1_excess
        2 -> R.string.num_house_2_excess
        3 -> R.string.num_house_3_excess
        4 -> R.string.num_house_4_excess
        5 -> R.string.num_house_5_excess
        6 -> R.string.num_house_6_excess
        7 -> R.string.num_house_7_excess
        8 -> R.string.num_house_8_excess
        else -> R.string.num_house_9_excess
    }
}

val PythagoreanArrowType.titleRes: Int
    @StringRes get() = when (this) {
        PythagoreanArrowType.PLANNING_123 -> R.string.num_arrow_planning_123_title
        PythagoreanArrowType.WILLPOWER_456 -> R.string.num_arrow_willpower_456_title
        PythagoreanArrowType.ACTIVITY_789 -> R.string.num_arrow_activity_789_title
        PythagoreanArrowType.ACTION_147 -> R.string.num_arrow_action_147_title
        PythagoreanArrowType.EMOTION_258 -> R.string.num_arrow_emotion_258_title
        PythagoreanArrowType.INTELLECT_369 -> R.string.num_arrow_intellect_369_title
        PythagoreanArrowType.DETERMINATION_159 -> R.string.num_arrow_determination_159_title
        PythagoreanArrowType.SPIRITUALITY_357 -> R.string.num_arrow_spirituality_357_title
    }

val PythagoreanArrowType.presentRes: Int
    @StringRes get() = when (this) {
        PythagoreanArrowType.PLANNING_123 -> R.string.num_arrow_planning_123_present
        PythagoreanArrowType.WILLPOWER_456 -> R.string.num_arrow_willpower_456_present
        PythagoreanArrowType.ACTIVITY_789 -> R.string.num_arrow_activity_789_present
        PythagoreanArrowType.ACTION_147 -> R.string.num_arrow_action_147_present
        PythagoreanArrowType.EMOTION_258 -> R.string.num_arrow_emotion_258_present
        PythagoreanArrowType.INTELLECT_369 -> R.string.num_arrow_intellect_369_present
        PythagoreanArrowType.DETERMINATION_159 -> R.string.num_arrow_determination_159_present
        PythagoreanArrowType.SPIRITUALITY_357 -> R.string.num_arrow_spirituality_357_present
    }

val PythagoreanArrowType.missingRes: Int
    @StringRes get() = when (this) {
        PythagoreanArrowType.PLANNING_123 -> R.string.num_arrow_planning_123_missing
        PythagoreanArrowType.WILLPOWER_456 -> R.string.num_arrow_willpower_456_missing
        PythagoreanArrowType.ACTIVITY_789 -> R.string.num_arrow_activity_789_missing
        PythagoreanArrowType.ACTION_147 -> R.string.num_arrow_action_147_missing
        PythagoreanArrowType.EMOTION_258 -> R.string.num_arrow_emotion_258_missing
        PythagoreanArrowType.INTELLECT_369 -> R.string.num_arrow_intellect_369_missing
        PythagoreanArrowType.DETERMINATION_159 -> R.string.num_arrow_determination_159_missing
        PythagoreanArrowType.SPIRITUALITY_357 -> R.string.num_arrow_spirituality_357_missing
    }

val CompatibilityTone.labelRes: Int
    @StringRes get() = when (this) {
        CompatibilityTone.HARMONIC -> R.string.num_compat_tone_harmonic
        CompatibilityTone.COMPLEMENTARY -> R.string.num_compat_tone_complementary
        CompatibilityTone.DYNAMIC -> R.string.num_compat_tone_dynamic
    }

val CentralAxisTone.labelRes: Int
    @StringRes get() = when (this) {
        CentralAxisTone.SYNERGISTIC -> R.string.num_axis_synergistic
        CentralAxisTone.COMPLEMENTARY -> R.string.num_axis_complementary
        CentralAxisTone.CREATIVE_TENSION -> R.string.num_axis_creative_tension
    }

val InnerOuterTone.labelRes: Int
    @StringRes get() = when (this) {
        InnerOuterTone.ALIGNED -> R.string.num_inner_aligned
        InnerOuterTone.COMPLEMENTARY -> R.string.num_inner_complementary
        InnerOuterTone.CONTRASTED -> R.string.num_inner_contrasted
    }

val FluidityLevel.numLabelRes: Int
    @StringRes get() = when (this) {
        FluidityLevel.FLOWING -> R.string.runes_fluidity_flowing
        FluidityLevel.BALANCED -> R.string.runes_fluidity_balanced
        FluidityLevel.CHALLENGING -> R.string.runes_fluidity_challenging
    }

@StringRes
fun numerologyMonthShortRes(month: Int): Int = when (month) {
    1 -> R.string.num_cycles_month_short_1
    2 -> R.string.num_cycles_month_short_2
    3 -> R.string.num_cycles_month_short_3
    4 -> R.string.num_cycles_month_short_4
    5 -> R.string.num_cycles_month_short_5
    6 -> R.string.num_cycles_month_short_6
    7 -> R.string.num_cycles_month_short_7
    8 -> R.string.num_cycles_month_short_8
    9 -> R.string.num_cycles_month_short_9
    10 -> R.string.num_cycles_month_short_10
    11 -> R.string.num_cycles_month_short_11
    else -> R.string.num_cycles_month_short_12
}

fun UserProfileEntity.toNumerologyProfileInput(): NumerologyProfileInput {
    val (firstNames, usual, lastName) = CalculateNumerologyProfileUseCase.splitFullBirthName(
        fullBirthName = fullBirthName,
        fallbackDisplayName = displayName
    )
    val parsedDate = runCatching { LocalDate.parse(birthDateIso.trim()) }.getOrNull()
    return NumerologyProfileInput(
        displayName = displayName.ifBlank { firstNames },
        firstNames = firstNames,
        usualFirstName = usual,
        birthLastName = lastName,
        birthYear = parsedDate?.year ?: 1990,
        birthMonth = parsedDate?.monthValue ?: 1,
        birthDay = parsedDate?.dayOfMonth ?: 1
    )
}

fun parseIsoDateParts(birthDateIso: String): Triple<Int, Int, Int>? {
    val trimmed = birthDateIso.trim()
    val parsed = runCatching { LocalDate.parse(trimmed) }.getOrNull() ?: return null
    if (parsed.year !in 1850..2100) return null
    return Triple(parsed.year, parsed.monthValue, parsed.dayOfMonth)
}

fun buildPersistableNumerologyReading(
    result: NumerologyReadingResult,
    entropySnapshot: EntropySnapshot
): DivinationReading<NumerologyNumber> {
    val record = NumerologyReadingCodec.encodeRecords(result).first()
    val symbol = result.synthesis.highlightKeyNumber
    val slot = SpreadSlot(
        index = 0,
        role = SlotCategory.CONTEXT_OR_PRESENT,
        titleResKey = result.mode.titleResKey,
        descriptionResKey = result.mode.descriptionResKey
    )
    val drawn = DrawnSymbol(
        symbol = symbol,
        slot = slot,
        isReversed = false,
        drawOrder = 0,
        entropySnapshot = entropySnapshot,
        spatialZone = record.zone
    )
    return DivinationReading(
        system = DivinationSystem.NUMEROLOGY,
        spread = result.mode,
        allowReversals = result.yAsVowel,
        drawnSymbols = listOf(drawn),
        slotInterpretations = listOf(
            SymbolSlotInterpretation(
                drawnSymbol = drawn,
                orientationContextKey = result.mode.id,
                modulatedRoleKey = symbol.id
            )
        ),
        synthesis = ReadingSynthesis(
            archetypeTitleKey = symbol.id,
            dominantGroupKey = symbol.groupKey,
            fluidityLevel = result.synthesis.fluidityLevel,
            narrativeKey = result.synthesis.centralAxisTone.name,
            synergyKey = result.synthesis.innerOuterTone.name,
            focusSymbolId = symbol.id,
            adviceSymbolId = result.primaryProfile?.expression?.number?.id ?: symbol.id
        )
    )
}
