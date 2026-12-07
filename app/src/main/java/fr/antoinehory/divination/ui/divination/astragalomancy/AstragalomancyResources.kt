package fr.antoinehory.divination.ui.divination.astragalomancy

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import fr.antoinehory.divination.R
import fr.antoinehory.divination.domain.divination.astragalomancy.AsiaMinorOracleEntry
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalAuguryGrade
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalDeity
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalDomainFocus
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalFace
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalSpreadType
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalStructurePattern
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalTables
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalomancyEvaluation
import fr.antoinehory.divination.domain.divination.astragalomancy.BouraThrowEntry
import fr.antoinehory.divination.domain.divination.astragalomancy.GreekOracleLetter

val AstragalSpreadType.astragalTitleRes: Int
    @StringRes get() = when (this) {
        AstragalSpreadType.BOURA_4 -> R.string.astragal_spread_boura_title
        AstragalSpreadType.ASIA_MINOR_5 -> R.string.astragal_spread_asia_title
        AstragalSpreadType.ALPHABET_24 -> R.string.astragal_spread_alpha_title
    }

val AstragalSpreadType.astragalLevelRes: Int
    @StringRes get() = when (this) {
        AstragalSpreadType.BOURA_4 -> R.string.astragal_spread_boura_level
        AstragalSpreadType.ASIA_MINOR_5 -> R.string.astragal_spread_asia_level
        AstragalSpreadType.ALPHABET_24 -> R.string.astragal_spread_alpha_level
    }

val AstragalSpreadType.astragalDescRes: Int
    @StringRes get() = when (this) {
        AstragalSpreadType.BOURA_4 -> R.string.astragal_spread_boura_desc
        AstragalSpreadType.ASIA_MINOR_5 -> R.string.astragal_spread_asia_desc
        AstragalSpreadType.ALPHABET_24 -> R.string.astragal_spread_alpha_desc
    }

val AstragalSpreadType.astragalIntentionRes: Int
    @StringRes get() = when (this) {
        AstragalSpreadType.BOURA_4 -> R.string.astragal_intention_boura
        AstragalSpreadType.ASIA_MINOR_5 -> R.string.astragal_intention_asia
        AstragalSpreadType.ALPHABET_24 -> R.string.astragal_intention_alpha
    }

val AstragalFace.drawableRes: Int
    @DrawableRes get() = when (this) {
        AstragalFace.CHIOS_1 -> R.drawable.ic_astragal_face_1
        AstragalFace.HYPTIOS_3 -> R.drawable.ic_astragal_face_3
        AstragalFace.PRANES_4 -> R.drawable.ic_astragal_face_4
        AstragalFace.KOOS_6 -> R.drawable.ic_astragal_face_6
    }

val AstragalFace.nameRes: Int
    @StringRes get() = when (this) {
        AstragalFace.CHIOS_1 -> R.string.astragal_face_1_name
        AstragalFace.HYPTIOS_3 -> R.string.astragal_face_3_name
        AstragalFace.PRANES_4 -> R.string.astragal_face_4_name
        AstragalFace.KOOS_6 -> R.string.astragal_face_6_name
    }

val AstragalFace.greekNameRes: Int
    @StringRes get() = when (this) {
        AstragalFace.CHIOS_1 -> R.string.astragal_face_1_greek
        AstragalFace.HYPTIOS_3 -> R.string.astragal_face_3_greek
        AstragalFace.PRANES_4 -> R.string.astragal_face_4_greek
        AstragalFace.KOOS_6 -> R.string.astragal_face_6_greek
    }

val AstragalFace.latinNameRes: Int
    @StringRes get() = when (this) {
        AstragalFace.CHIOS_1 -> R.string.astragal_face_1_latin
        AstragalFace.HYPTIOS_3 -> R.string.astragal_face_3_latin
        AstragalFace.PRANES_4 -> R.string.astragal_face_4_latin
        AstragalFace.KOOS_6 -> R.string.astragal_face_6_latin
    }

val AstragalFace.shapeRes: Int
    @StringRes get() = when (this) {
        AstragalFace.CHIOS_1 -> R.string.astragal_face_1_shape
        AstragalFace.HYPTIOS_3 -> R.string.astragal_face_3_shape
        AstragalFace.PRANES_4 -> R.string.astragal_face_4_shape
        AstragalFace.KOOS_6 -> R.string.astragal_face_6_shape
    }

val AstragalFace.meaningRes: Int
    @StringRes get() = when (this) {
        AstragalFace.CHIOS_1 -> R.string.astragal_face_1_meaning
        AstragalFace.HYPTIOS_3 -> R.string.astragal_face_3_meaning
        AstragalFace.PRANES_4 -> R.string.astragal_face_4_meaning
        AstragalFace.KOOS_6 -> R.string.astragal_face_6_meaning
    }

val AstragalFace.shadowRes: Int
    @StringRes get() = when (this) {
        AstragalFace.CHIOS_1 -> R.string.astragal_face_1_shadow
        AstragalFace.HYPTIOS_3 -> R.string.astragal_face_3_shadow
        AstragalFace.PRANES_4 -> R.string.astragal_face_4_shadow
        AstragalFace.KOOS_6 -> R.string.astragal_face_6_shadow
    }

val AstragalAuguryGrade.labelRes: Int
    @StringRes get() = when (this) {
        AstragalAuguryGrade.AUSPICIOUS -> R.string.astragal_grade_auspicious
        AstragalAuguryGrade.FAVORABLE -> R.string.astragal_grade_favorable
        AstragalAuguryGrade.BALANCED -> R.string.astragal_grade_balanced
        AstragalAuguryGrade.CAUTION -> R.string.astragal_grade_caution
        AstragalAuguryGrade.UNFAVORABLE -> R.string.astragal_grade_unfavorable
    }

val AstragalDomainFocus.labelRes: Int
    @StringRes get() = when (this) {
        AstragalDomainFocus.TRAVEL -> R.string.astragal_domain_travel
        AstragalDomainFocus.COMMERCE -> R.string.astragal_domain_commerce
        AstragalDomainFocus.JUSTICE -> R.string.astragal_domain_justice
        AstragalDomainFocus.SACRED_FATE -> R.string.astragal_domain_sacred_fate
    }

val AstragalStructurePattern.labelRes: Int
    @StringRes get() = when (this) {
        AstragalStructurePattern.APHRODITE_ALL_DISTINCT -> R.string.astragal_pattern_aphrodite
        AstragalStructurePattern.PURE_QUAD_OR_QUINTET -> R.string.astragal_pattern_pure_same
        AstragalStructurePattern.FOUR_OF_A_KIND -> R.string.astragal_pattern_four_kind
        AstragalStructurePattern.FULL_HOUSE -> R.string.astragal_pattern_full_house
        AstragalStructurePattern.DOUBLE_PAIR -> R.string.astragal_pattern_double_pair
        AstragalStructurePattern.DOMINANT_CHIOS_1 -> R.string.astragal_pattern_dominant_chios
        AstragalStructurePattern.DOMINANT_KOOS_6 -> R.string.astragal_pattern_dominant_koos
        AstragalStructurePattern.BALANCED_MIDDLE -> R.string.astragal_pattern_balanced_middle
    }

val AstragalDeity.nameRes: Int
    @StringRes get() = when (this) {
        AstragalDeity.APHRODITE -> R.string.astragal_deity_aphrodite
        AstragalDeity.ZEUS -> R.string.astragal_deity_zeus
        AstragalDeity.HERACLES -> R.string.astragal_deity_heracles
        AstragalDeity.ATHENA -> R.string.astragal_deity_athena
        AstragalDeity.APOLLO -> R.string.astragal_deity_apollo
        AstragalDeity.HERMES -> R.string.astragal_deity_hermes
        AstragalDeity.TYCHE -> R.string.astragal_deity_tyche
        AstragalDeity.ARTEMIS -> R.string.astragal_deity_artemis
        AstragalDeity.ARES -> R.string.astragal_deity_ares
        AstragalDeity.CRONUS -> R.string.astragal_deity_cronus
        AstragalDeity.POSEIDON -> R.string.astragal_deity_poseidon
        AstragalDeity.DEMETER -> R.string.astragal_deity_demeter
        AstragalDeity.HEPHAESTUS -> R.string.astragal_deity_hephaestus
        AstragalDeity.DIONYSUS -> R.string.astragal_deity_dionysus
        AstragalDeity.HERA -> R.string.astragal_deity_hera
        AstragalDeity.NIKE -> R.string.astragal_deity_nike
        AstragalDeity.THEMIS -> R.string.astragal_deity_themis
        AstragalDeity.ASKLEPIOS -> R.string.astragal_deity_asklepios
        AstragalDeity.NEMESIS -> R.string.astragal_deity_nemesis
        AstragalDeity.HELIOS -> R.string.astragal_deity_helios
        AstragalDeity.HESTIA -> R.string.astragal_deity_hestia
        AstragalDeity.KYON -> R.string.astragal_deity_kyon
    }

data class AstragalOracleResBundle(
    @param:StringRes val titleRes: Int,
    @param:StringRes val keywordsRes: Int,
    @param:StringRes val sentenceRes: Int,
    @param:StringRes val adviceRes: Int
)

private val BOURA_RES_BUNDLES: List<AstragalOracleResBundle> = listOf(
    AstragalOracleResBundle(R.string.astragal_boura_1111_title, R.string.astragal_boura_1111_keywords, R.string.astragal_boura_1111_sentence, R.string.astragal_boura_1111_advice),
    AstragalOracleResBundle(R.string.astragal_boura_1113_title, R.string.astragal_boura_1113_keywords, R.string.astragal_boura_1113_sentence, R.string.astragal_boura_1113_advice),
    AstragalOracleResBundle(R.string.astragal_boura_1114_title, R.string.astragal_boura_1114_keywords, R.string.astragal_boura_1114_sentence, R.string.astragal_boura_1114_advice),
    AstragalOracleResBundle(R.string.astragal_boura_1116_title, R.string.astragal_boura_1116_keywords, R.string.astragal_boura_1116_sentence, R.string.astragal_boura_1116_advice),
    AstragalOracleResBundle(R.string.astragal_boura_1133_title, R.string.astragal_boura_1133_keywords, R.string.astragal_boura_1133_sentence, R.string.astragal_boura_1133_advice),
    AstragalOracleResBundle(R.string.astragal_boura_1134_title, R.string.astragal_boura_1134_keywords, R.string.astragal_boura_1134_sentence, R.string.astragal_boura_1134_advice),
    AstragalOracleResBundle(R.string.astragal_boura_1136_title, R.string.astragal_boura_1136_keywords, R.string.astragal_boura_1136_sentence, R.string.astragal_boura_1136_advice),
    AstragalOracleResBundle(R.string.astragal_boura_1144_title, R.string.astragal_boura_1144_keywords, R.string.astragal_boura_1144_sentence, R.string.astragal_boura_1144_advice),
    AstragalOracleResBundle(R.string.astragal_boura_1146_title, R.string.astragal_boura_1146_keywords, R.string.astragal_boura_1146_sentence, R.string.astragal_boura_1146_advice),
    AstragalOracleResBundle(R.string.astragal_boura_1166_title, R.string.astragal_boura_1166_keywords, R.string.astragal_boura_1166_sentence, R.string.astragal_boura_1166_advice),
    AstragalOracleResBundle(R.string.astragal_boura_1333_title, R.string.astragal_boura_1333_keywords, R.string.astragal_boura_1333_sentence, R.string.astragal_boura_1333_advice),
    AstragalOracleResBundle(R.string.astragal_boura_1334_title, R.string.astragal_boura_1334_keywords, R.string.astragal_boura_1334_sentence, R.string.astragal_boura_1334_advice),
    AstragalOracleResBundle(R.string.astragal_boura_1336_title, R.string.astragal_boura_1336_keywords, R.string.astragal_boura_1336_sentence, R.string.astragal_boura_1336_advice),
    AstragalOracleResBundle(R.string.astragal_boura_1344_title, R.string.astragal_boura_1344_keywords, R.string.astragal_boura_1344_sentence, R.string.astragal_boura_1344_advice),
    AstragalOracleResBundle(R.string.astragal_boura_1346_title, R.string.astragal_boura_1346_keywords, R.string.astragal_boura_1346_sentence, R.string.astragal_boura_1346_advice),
    AstragalOracleResBundle(R.string.astragal_boura_1366_title, R.string.astragal_boura_1366_keywords, R.string.astragal_boura_1366_sentence, R.string.astragal_boura_1366_advice),
    AstragalOracleResBundle(R.string.astragal_boura_1444_title, R.string.astragal_boura_1444_keywords, R.string.astragal_boura_1444_sentence, R.string.astragal_boura_1444_advice),
    AstragalOracleResBundle(R.string.astragal_boura_1446_title, R.string.astragal_boura_1446_keywords, R.string.astragal_boura_1446_sentence, R.string.astragal_boura_1446_advice),
    AstragalOracleResBundle(R.string.astragal_boura_1466_title, R.string.astragal_boura_1466_keywords, R.string.astragal_boura_1466_sentence, R.string.astragal_boura_1466_advice),
    AstragalOracleResBundle(R.string.astragal_boura_1666_title, R.string.astragal_boura_1666_keywords, R.string.astragal_boura_1666_sentence, R.string.astragal_boura_1666_advice),
    AstragalOracleResBundle(R.string.astragal_boura_3333_title, R.string.astragal_boura_3333_keywords, R.string.astragal_boura_3333_sentence, R.string.astragal_boura_3333_advice),
    AstragalOracleResBundle(R.string.astragal_boura_3334_title, R.string.astragal_boura_3334_keywords, R.string.astragal_boura_3334_sentence, R.string.astragal_boura_3334_advice),
    AstragalOracleResBundle(R.string.astragal_boura_3336_title, R.string.astragal_boura_3336_keywords, R.string.astragal_boura_3336_sentence, R.string.astragal_boura_3336_advice),
    AstragalOracleResBundle(R.string.astragal_boura_3344_title, R.string.astragal_boura_3344_keywords, R.string.astragal_boura_3344_sentence, R.string.astragal_boura_3344_advice),
    AstragalOracleResBundle(R.string.astragal_boura_3346_title, R.string.astragal_boura_3346_keywords, R.string.astragal_boura_3346_sentence, R.string.astragal_boura_3346_advice),
    AstragalOracleResBundle(R.string.astragal_boura_3366_title, R.string.astragal_boura_3366_keywords, R.string.astragal_boura_3366_sentence, R.string.astragal_boura_3366_advice),
    AstragalOracleResBundle(R.string.astragal_boura_3444_title, R.string.astragal_boura_3444_keywords, R.string.astragal_boura_3444_sentence, R.string.astragal_boura_3444_advice),
    AstragalOracleResBundle(R.string.astragal_boura_3446_title, R.string.astragal_boura_3446_keywords, R.string.astragal_boura_3446_sentence, R.string.astragal_boura_3446_advice),
    AstragalOracleResBundle(R.string.astragal_boura_3466_title, R.string.astragal_boura_3466_keywords, R.string.astragal_boura_3466_sentence, R.string.astragal_boura_3466_advice),
    AstragalOracleResBundle(R.string.astragal_boura_3666_title, R.string.astragal_boura_3666_keywords, R.string.astragal_boura_3666_sentence, R.string.astragal_boura_3666_advice),
    AstragalOracleResBundle(R.string.astragal_boura_4444_title, R.string.astragal_boura_4444_keywords, R.string.astragal_boura_4444_sentence, R.string.astragal_boura_4444_advice),
    AstragalOracleResBundle(R.string.astragal_boura_4446_title, R.string.astragal_boura_4446_keywords, R.string.astragal_boura_4446_sentence, R.string.astragal_boura_4446_advice),
    AstragalOracleResBundle(R.string.astragal_boura_4466_title, R.string.astragal_boura_4466_keywords, R.string.astragal_boura_4466_sentence, R.string.astragal_boura_4466_advice),
    AstragalOracleResBundle(R.string.astragal_boura_4666_title, R.string.astragal_boura_4666_keywords, R.string.astragal_boura_4666_sentence, R.string.astragal_boura_4666_advice),
    AstragalOracleResBundle(R.string.astragal_boura_6666_title, R.string.astragal_boura_6666_keywords, R.string.astragal_boura_6666_sentence, R.string.astragal_boura_6666_advice)
)

private val ASIA_RES_BUNDLES: List<AstragalOracleResBundle> = listOf(
    AstragalOracleResBundle(R.string.astragal_asia_11111_title, R.string.astragal_asia_11111_keywords, R.string.astragal_asia_11111_sentence, R.string.astragal_asia_11111_advice),
    AstragalOracleResBundle(R.string.astragal_asia_11113_title, R.string.astragal_asia_11113_keywords, R.string.astragal_asia_11113_sentence, R.string.astragal_asia_11113_advice),
    AstragalOracleResBundle(R.string.astragal_asia_11114_title, R.string.astragal_asia_11114_keywords, R.string.astragal_asia_11114_sentence, R.string.astragal_asia_11114_advice),
    AstragalOracleResBundle(R.string.astragal_asia_11116_title, R.string.astragal_asia_11116_keywords, R.string.astragal_asia_11116_sentence, R.string.astragal_asia_11116_advice),
    AstragalOracleResBundle(R.string.astragal_asia_11133_title, R.string.astragal_asia_11133_keywords, R.string.astragal_asia_11133_sentence, R.string.astragal_asia_11133_advice),
    AstragalOracleResBundle(R.string.astragal_asia_11134_title, R.string.astragal_asia_11134_keywords, R.string.astragal_asia_11134_sentence, R.string.astragal_asia_11134_advice),
    AstragalOracleResBundle(R.string.astragal_asia_11136_title, R.string.astragal_asia_11136_keywords, R.string.astragal_asia_11136_sentence, R.string.astragal_asia_11136_advice),
    AstragalOracleResBundle(R.string.astragal_asia_11144_title, R.string.astragal_asia_11144_keywords, R.string.astragal_asia_11144_sentence, R.string.astragal_asia_11144_advice),
    AstragalOracleResBundle(R.string.astragal_asia_11146_title, R.string.astragal_asia_11146_keywords, R.string.astragal_asia_11146_sentence, R.string.astragal_asia_11146_advice),
    AstragalOracleResBundle(R.string.astragal_asia_11166_title, R.string.astragal_asia_11166_keywords, R.string.astragal_asia_11166_sentence, R.string.astragal_asia_11166_advice),
    AstragalOracleResBundle(R.string.astragal_asia_11333_title, R.string.astragal_asia_11333_keywords, R.string.astragal_asia_11333_sentence, R.string.astragal_asia_11333_advice),
    AstragalOracleResBundle(R.string.astragal_asia_11334_title, R.string.astragal_asia_11334_keywords, R.string.astragal_asia_11334_sentence, R.string.astragal_asia_11334_advice),
    AstragalOracleResBundle(R.string.astragal_asia_11336_title, R.string.astragal_asia_11336_keywords, R.string.astragal_asia_11336_sentence, R.string.astragal_asia_11336_advice),
    AstragalOracleResBundle(R.string.astragal_asia_11344_title, R.string.astragal_asia_11344_keywords, R.string.astragal_asia_11344_sentence, R.string.astragal_asia_11344_advice),
    AstragalOracleResBundle(R.string.astragal_asia_11346_title, R.string.astragal_asia_11346_keywords, R.string.astragal_asia_11346_sentence, R.string.astragal_asia_11346_advice),
    AstragalOracleResBundle(R.string.astragal_asia_11366_title, R.string.astragal_asia_11366_keywords, R.string.astragal_asia_11366_sentence, R.string.astragal_asia_11366_advice),
    AstragalOracleResBundle(R.string.astragal_asia_11444_title, R.string.astragal_asia_11444_keywords, R.string.astragal_asia_11444_sentence, R.string.astragal_asia_11444_advice),
    AstragalOracleResBundle(R.string.astragal_asia_11446_title, R.string.astragal_asia_11446_keywords, R.string.astragal_asia_11446_sentence, R.string.astragal_asia_11446_advice),
    AstragalOracleResBundle(R.string.astragal_asia_11466_title, R.string.astragal_asia_11466_keywords, R.string.astragal_asia_11466_sentence, R.string.astragal_asia_11466_advice),
    AstragalOracleResBundle(R.string.astragal_asia_11666_title, R.string.astragal_asia_11666_keywords, R.string.astragal_asia_11666_sentence, R.string.astragal_asia_11666_advice),
    AstragalOracleResBundle(R.string.astragal_asia_13333_title, R.string.astragal_asia_13333_keywords, R.string.astragal_asia_13333_sentence, R.string.astragal_asia_13333_advice),
    AstragalOracleResBundle(R.string.astragal_asia_13334_title, R.string.astragal_asia_13334_keywords, R.string.astragal_asia_13334_sentence, R.string.astragal_asia_13334_advice),
    AstragalOracleResBundle(R.string.astragal_asia_13336_title, R.string.astragal_asia_13336_keywords, R.string.astragal_asia_13336_sentence, R.string.astragal_asia_13336_advice),
    AstragalOracleResBundle(R.string.astragal_asia_13344_title, R.string.astragal_asia_13344_keywords, R.string.astragal_asia_13344_sentence, R.string.astragal_asia_13344_advice),
    AstragalOracleResBundle(R.string.astragal_asia_13346_title, R.string.astragal_asia_13346_keywords, R.string.astragal_asia_13346_sentence, R.string.astragal_asia_13346_advice),
    AstragalOracleResBundle(R.string.astragal_asia_13366_title, R.string.astragal_asia_13366_keywords, R.string.astragal_asia_13366_sentence, R.string.astragal_asia_13366_advice),
    AstragalOracleResBundle(R.string.astragal_asia_13444_title, R.string.astragal_asia_13444_keywords, R.string.astragal_asia_13444_sentence, R.string.astragal_asia_13444_advice),
    AstragalOracleResBundle(R.string.astragal_asia_13446_title, R.string.astragal_asia_13446_keywords, R.string.astragal_asia_13446_sentence, R.string.astragal_asia_13446_advice),
    AstragalOracleResBundle(R.string.astragal_asia_13466_title, R.string.astragal_asia_13466_keywords, R.string.astragal_asia_13466_sentence, R.string.astragal_asia_13466_advice),
    AstragalOracleResBundle(R.string.astragal_asia_13666_title, R.string.astragal_asia_13666_keywords, R.string.astragal_asia_13666_sentence, R.string.astragal_asia_13666_advice),
    AstragalOracleResBundle(R.string.astragal_asia_14444_title, R.string.astragal_asia_14444_keywords, R.string.astragal_asia_14444_sentence, R.string.astragal_asia_14444_advice),
    AstragalOracleResBundle(R.string.astragal_asia_14446_title, R.string.astragal_asia_14446_keywords, R.string.astragal_asia_14446_sentence, R.string.astragal_asia_14446_advice),
    AstragalOracleResBundle(R.string.astragal_asia_14466_title, R.string.astragal_asia_14466_keywords, R.string.astragal_asia_14466_sentence, R.string.astragal_asia_14466_advice),
    AstragalOracleResBundle(R.string.astragal_asia_14666_title, R.string.astragal_asia_14666_keywords, R.string.astragal_asia_14666_sentence, R.string.astragal_asia_14666_advice),
    AstragalOracleResBundle(R.string.astragal_asia_16666_title, R.string.astragal_asia_16666_keywords, R.string.astragal_asia_16666_sentence, R.string.astragal_asia_16666_advice),
    AstragalOracleResBundle(R.string.astragal_asia_33333_title, R.string.astragal_asia_33333_keywords, R.string.astragal_asia_33333_sentence, R.string.astragal_asia_33333_advice),
    AstragalOracleResBundle(R.string.astragal_asia_33334_title, R.string.astragal_asia_33334_keywords, R.string.astragal_asia_33334_sentence, R.string.astragal_asia_33334_advice),
    AstragalOracleResBundle(R.string.astragal_asia_33336_title, R.string.astragal_asia_33336_keywords, R.string.astragal_asia_33336_sentence, R.string.astragal_asia_33336_advice),
    AstragalOracleResBundle(R.string.astragal_asia_33344_title, R.string.astragal_asia_33344_keywords, R.string.astragal_asia_33344_sentence, R.string.astragal_asia_33344_advice),
    AstragalOracleResBundle(R.string.astragal_asia_33346_title, R.string.astragal_asia_33346_keywords, R.string.astragal_asia_33346_sentence, R.string.astragal_asia_33346_advice),
    AstragalOracleResBundle(R.string.astragal_asia_33366_title, R.string.astragal_asia_33366_keywords, R.string.astragal_asia_33366_sentence, R.string.astragal_asia_33366_advice),
    AstragalOracleResBundle(R.string.astragal_asia_33444_title, R.string.astragal_asia_33444_keywords, R.string.astragal_asia_33444_sentence, R.string.astragal_asia_33444_advice),
    AstragalOracleResBundle(R.string.astragal_asia_33446_title, R.string.astragal_asia_33446_keywords, R.string.astragal_asia_33446_sentence, R.string.astragal_asia_33446_advice),
    AstragalOracleResBundle(R.string.astragal_asia_33466_title, R.string.astragal_asia_33466_keywords, R.string.astragal_asia_33466_sentence, R.string.astragal_asia_33466_advice),
    AstragalOracleResBundle(R.string.astragal_asia_33666_title, R.string.astragal_asia_33666_keywords, R.string.astragal_asia_33666_sentence, R.string.astragal_asia_33666_advice),
    AstragalOracleResBundle(R.string.astragal_asia_34444_title, R.string.astragal_asia_34444_keywords, R.string.astragal_asia_34444_sentence, R.string.astragal_asia_34444_advice),
    AstragalOracleResBundle(R.string.astragal_asia_34446_title, R.string.astragal_asia_34446_keywords, R.string.astragal_asia_34446_sentence, R.string.astragal_asia_34446_advice),
    AstragalOracleResBundle(R.string.astragal_asia_34466_title, R.string.astragal_asia_34466_keywords, R.string.astragal_asia_34466_sentence, R.string.astragal_asia_34466_advice),
    AstragalOracleResBundle(R.string.astragal_asia_34666_title, R.string.astragal_asia_34666_keywords, R.string.astragal_asia_34666_sentence, R.string.astragal_asia_34666_advice),
    AstragalOracleResBundle(R.string.astragal_asia_36666_title, R.string.astragal_asia_36666_keywords, R.string.astragal_asia_36666_sentence, R.string.astragal_asia_36666_advice),
    AstragalOracleResBundle(R.string.astragal_asia_44444_title, R.string.astragal_asia_44444_keywords, R.string.astragal_asia_44444_sentence, R.string.astragal_asia_44444_advice),
    AstragalOracleResBundle(R.string.astragal_asia_44446_title, R.string.astragal_asia_44446_keywords, R.string.astragal_asia_44446_sentence, R.string.astragal_asia_44446_advice),
    AstragalOracleResBundle(R.string.astragal_asia_44466_title, R.string.astragal_asia_44466_keywords, R.string.astragal_asia_44466_sentence, R.string.astragal_asia_44466_advice),
    AstragalOracleResBundle(R.string.astragal_asia_44666_title, R.string.astragal_asia_44666_keywords, R.string.astragal_asia_44666_sentence, R.string.astragal_asia_44666_advice),
    AstragalOracleResBundle(R.string.astragal_asia_46666_title, R.string.astragal_asia_46666_keywords, R.string.astragal_asia_46666_sentence, R.string.astragal_asia_46666_advice),
    AstragalOracleResBundle(R.string.astragal_asia_66666_title, R.string.astragal_asia_66666_keywords, R.string.astragal_asia_66666_sentence, R.string.astragal_asia_66666_advice)
)

data class GreekLetterResBundle(
    @param:StringRes val nameRes: Int,
    @param:StringRes val wordRes: Int,
    @param:StringRes val keywordsRes: Int,
    @param:StringRes val sentenceRes: Int,
    @param:StringRes val adviceRes: Int
)

private val ALPHA_RES_BUNDLES: List<GreekLetterResBundle> = listOf(
    GreekLetterResBundle(R.string.astragal_alpha_01_name, R.string.astragal_alpha_01_word, R.string.astragal_alpha_01_keywords, R.string.astragal_alpha_01_sentence, R.string.astragal_alpha_01_advice),
    GreekLetterResBundle(R.string.astragal_alpha_02_name, R.string.astragal_alpha_02_word, R.string.astragal_alpha_02_keywords, R.string.astragal_alpha_02_sentence, R.string.astragal_alpha_02_advice),
    GreekLetterResBundle(R.string.astragal_alpha_03_name, R.string.astragal_alpha_03_word, R.string.astragal_alpha_03_keywords, R.string.astragal_alpha_03_sentence, R.string.astragal_alpha_03_advice),
    GreekLetterResBundle(R.string.astragal_alpha_04_name, R.string.astragal_alpha_04_word, R.string.astragal_alpha_04_keywords, R.string.astragal_alpha_04_sentence, R.string.astragal_alpha_04_advice),
    GreekLetterResBundle(R.string.astragal_alpha_05_name, R.string.astragal_alpha_05_word, R.string.astragal_alpha_05_keywords, R.string.astragal_alpha_05_sentence, R.string.astragal_alpha_05_advice),
    GreekLetterResBundle(R.string.astragal_alpha_06_name, R.string.astragal_alpha_06_word, R.string.astragal_alpha_06_keywords, R.string.astragal_alpha_06_sentence, R.string.astragal_alpha_06_advice),
    GreekLetterResBundle(R.string.astragal_alpha_07_name, R.string.astragal_alpha_07_word, R.string.astragal_alpha_07_keywords, R.string.astragal_alpha_07_sentence, R.string.astragal_alpha_07_advice),
    GreekLetterResBundle(R.string.astragal_alpha_08_name, R.string.astragal_alpha_08_word, R.string.astragal_alpha_08_keywords, R.string.astragal_alpha_08_sentence, R.string.astragal_alpha_08_advice),
    GreekLetterResBundle(R.string.astragal_alpha_09_name, R.string.astragal_alpha_09_word, R.string.astragal_alpha_09_keywords, R.string.astragal_alpha_09_sentence, R.string.astragal_alpha_09_advice),
    GreekLetterResBundle(R.string.astragal_alpha_10_name, R.string.astragal_alpha_10_word, R.string.astragal_alpha_10_keywords, R.string.astragal_alpha_10_sentence, R.string.astragal_alpha_10_advice),
    GreekLetterResBundle(R.string.astragal_alpha_11_name, R.string.astragal_alpha_11_word, R.string.astragal_alpha_11_keywords, R.string.astragal_alpha_11_sentence, R.string.astragal_alpha_11_advice),
    GreekLetterResBundle(R.string.astragal_alpha_12_name, R.string.astragal_alpha_12_word, R.string.astragal_alpha_12_keywords, R.string.astragal_alpha_12_sentence, R.string.astragal_alpha_12_advice),
    GreekLetterResBundle(R.string.astragal_alpha_13_name, R.string.astragal_alpha_13_word, R.string.astragal_alpha_13_keywords, R.string.astragal_alpha_13_sentence, R.string.astragal_alpha_13_advice),
    GreekLetterResBundle(R.string.astragal_alpha_14_name, R.string.astragal_alpha_14_word, R.string.astragal_alpha_14_keywords, R.string.astragal_alpha_14_sentence, R.string.astragal_alpha_14_advice),
    GreekLetterResBundle(R.string.astragal_alpha_15_name, R.string.astragal_alpha_15_word, R.string.astragal_alpha_15_keywords, R.string.astragal_alpha_15_sentence, R.string.astragal_alpha_15_advice),
    GreekLetterResBundle(R.string.astragal_alpha_16_name, R.string.astragal_alpha_16_word, R.string.astragal_alpha_16_keywords, R.string.astragal_alpha_16_sentence, R.string.astragal_alpha_16_advice),
    GreekLetterResBundle(R.string.astragal_alpha_17_name, R.string.astragal_alpha_17_word, R.string.astragal_alpha_17_keywords, R.string.astragal_alpha_17_sentence, R.string.astragal_alpha_17_advice),
    GreekLetterResBundle(R.string.astragal_alpha_18_name, R.string.astragal_alpha_18_word, R.string.astragal_alpha_18_keywords, R.string.astragal_alpha_18_sentence, R.string.astragal_alpha_18_advice),
    GreekLetterResBundle(R.string.astragal_alpha_19_name, R.string.astragal_alpha_19_word, R.string.astragal_alpha_19_keywords, R.string.astragal_alpha_19_sentence, R.string.astragal_alpha_19_advice),
    GreekLetterResBundle(R.string.astragal_alpha_20_name, R.string.astragal_alpha_20_word, R.string.astragal_alpha_20_keywords, R.string.astragal_alpha_20_sentence, R.string.astragal_alpha_20_advice),
    GreekLetterResBundle(R.string.astragal_alpha_21_name, R.string.astragal_alpha_21_word, R.string.astragal_alpha_21_keywords, R.string.astragal_alpha_21_sentence, R.string.astragal_alpha_21_advice),
    GreekLetterResBundle(R.string.astragal_alpha_22_name, R.string.astragal_alpha_22_word, R.string.astragal_alpha_22_keywords, R.string.astragal_alpha_22_sentence, R.string.astragal_alpha_22_advice),
    GreekLetterResBundle(R.string.astragal_alpha_23_name, R.string.astragal_alpha_23_word, R.string.astragal_alpha_23_keywords, R.string.astragal_alpha_23_sentence, R.string.astragal_alpha_23_advice),
    GreekLetterResBundle(R.string.astragal_alpha_24_name, R.string.astragal_alpha_24_word, R.string.astragal_alpha_24_keywords, R.string.astragal_alpha_24_sentence, R.string.astragal_alpha_24_advice)
)

val BouraThrowEntry.resBundle: AstragalOracleResBundle
    get() = BOURA_RES_BUNDLES[(index - 1).coerceIn(0, BOURA_RES_BUNDLES.lastIndex)]

val AsiaMinorOracleEntry.resBundle: AstragalOracleResBundle
    get() = ASIA_RES_BUNDLES[(index - 1).coerceIn(0, ASIA_RES_BUNDLES.lastIndex)]

val GreekOracleLetter.resBundle: GreekLetterResBundle
    get() = ALPHA_RES_BUNDLES[(order - 1).coerceIn(0, ALPHA_RES_BUNDLES.lastIndex)]

val AstragalomancyEvaluation.titleRes: Int
    @StringRes get() = when (spread) {
        AstragalSpreadType.BOURA_4 -> bouraEntry?.resBundle?.titleRes ?: R.string.astragal_screen_title
        AstragalSpreadType.ASIA_MINOR_5 -> asiaMinorEntry?.resBundle?.titleRes ?: R.string.astragal_screen_title
        AstragalSpreadType.ALPHABET_24 -> greekLetter?.resBundle?.nameRes ?: R.string.astragal_screen_title
    }

val AstragalomancyEvaluation.keywordsRes: Int
    @StringRes get() = when (spread) {
        AstragalSpreadType.BOURA_4 -> bouraEntry?.resBundle?.keywordsRes ?: R.string.astragal_screen_title
        AstragalSpreadType.ASIA_MINOR_5 -> asiaMinorEntry?.resBundle?.keywordsRes ?: R.string.astragal_screen_title
        AstragalSpreadType.ALPHABET_24 -> greekLetter?.resBundle?.keywordsRes ?: R.string.astragal_screen_title
    }

val AstragalomancyEvaluation.sentenceRes: Int
    @StringRes get() = when (spread) {
        AstragalSpreadType.BOURA_4 -> bouraEntry?.resBundle?.sentenceRes ?: R.string.astragal_screen_title
        AstragalSpreadType.ASIA_MINOR_5 -> asiaMinorEntry?.resBundle?.sentenceRes ?: R.string.astragal_screen_title
        AstragalSpreadType.ALPHABET_24 -> greekLetter?.resBundle?.sentenceRes ?: R.string.astragal_screen_title
    }

val AstragalomancyEvaluation.adviceRes: Int
    @StringRes get() = when (spread) {
        AstragalSpreadType.BOURA_4 -> bouraEntry?.resBundle?.adviceRes ?: R.string.astragal_screen_title
        AstragalSpreadType.ASIA_MINOR_5 -> asiaMinorEntry?.resBundle?.adviceRes ?: R.string.astragal_screen_title
        AstragalSpreadType.ALPHABET_24 -> greekLetter?.resBundle?.adviceRes ?: R.string.astragal_screen_title
    }

fun formatAstragalLaunchLogResult(evaluation: AstragalomancyEvaluation): String = buildString {
    append(evaluation.spread.id)
    append(":FACES=").append(evaluation.tokens.joinToString("-") { it.face.value.toString() })
    append(",SUM=").append(evaluation.sum)
    append(",DEITY=").append(evaluation.deity.name)
    append(",GRADE=").append(evaluation.grade.name)
    append(",REAL=").append(if (evaluation.realisticPhysics) 1 else 0)
    when (evaluation.spread) {
        AstragalSpreadType.BOURA_4 -> evaluation.bouraEntry?.let { append(",KEY=").append(it.key) }
        AstragalSpreadType.ASIA_MINOR_5 -> evaluation.asiaMinorEntry?.let { append(",KEY=").append(it.key) }
        AstragalSpreadType.ALPHABET_24 -> evaluation.greekLetter?.let { append(",ALPHA=").append(it.name) }
    }
}

data class ParsedAstragalLaunchLog(
    val spread: AstragalSpreadType?,
    val faces: List<AstragalFace>,
    val sum: Int?,
    val deity: AstragalDeity?,
    val grade: AstragalAuguryGrade?,
    val realisticPhysics: Boolean,
    val bouraEntry: BouraThrowEntry?,
    val asiaMinorEntry: AsiaMinorOracleEntry?,
    val greekLetter: GreekOracleLetter?
)

fun parseAstragalLaunchLogResult(raw: String): ParsedAstragalLaunchLog {
    val parts = raw.split(':')
    val spread = AstragalSpreadType.fromId(parts.getOrNull(0)?.trim().orEmpty())
    val payload = parts.getOrNull(1)?.trim().orEmpty()
    val tokens = payload.split(',').map { it.trim() }.filter { it.isNotEmpty() }

    val faces = mutableListOf<AstragalFace>()
    var sum: Int? = null
    var deity: AstragalDeity? = null
    var grade: AstragalAuguryGrade? = null
    var realistic = true
    var bouraEntry: BouraThrowEntry? = null
    var asiaEntry: AsiaMinorOracleEntry? = null
    var greekLetter: GreekOracleLetter? = null

    tokens.forEach { token ->
        when {
            token.startsWith("FACES=") -> {
                token.removePrefix("FACES=").split('-').forEach { numStr ->
                    numStr.toIntOrNull()?.let { v ->
                        AstragalFace.fromValue(v)?.let { faces.add(it) }
                    }
                }
            }
            token.startsWith("SUM=") -> sum = token.removePrefix("SUM=").toIntOrNull()
            token.startsWith("DEITY=") -> {
                deity = AstragalDeity.entries.firstOrNull { it.name == token.removePrefix("DEITY=") }
            }
            token.startsWith("GRADE=") -> {
                grade = AstragalAuguryGrade.entries.firstOrNull { it.name == token.removePrefix("GRADE=") }
            }
            token.startsWith("REAL=") -> realistic = token.removePrefix("REAL=") != "0"
            token.startsWith("KEY=") -> {
                val key = token.removePrefix("KEY=")
                bouraEntry = AstragalTables.BOURA_BY_KEY[key]
                asiaEntry = AstragalTables.ASIA_MINOR_BY_KEY[key]
            }
            token.startsWith("ALPHA=") -> {
                greekLetter = GreekOracleLetter.fromId(token.removePrefix("ALPHA="))
            }
        }
    }

    return ParsedAstragalLaunchLog(
        spread = spread,
        faces = faces,
        sum = sum,
        deity = deity,
        grade = grade,
        realisticPhysics = realistic,
        bouraEntry = bouraEntry,
        asiaMinorEntry = asiaEntry,
        greekLetter = greekLetter
    )
}
