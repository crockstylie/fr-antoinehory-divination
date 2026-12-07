package fr.antoinehory.divination.domain.divination.astragalomancy

import fr.antoinehory.divination.domain.divination.model.OracleSymbol

/**
 * The 4 stable anatomical faces of a sheep/goat astragalus (knucklebone).
 * Values 2 and 5 do not exist anatomically; opposite faces sum to 7 (1<->6, 3<->4).
 * Pure Kotlin (zero `android.*` imports).
 */
enum class AstragalFace(
    val value: Int,
    val romanNumeral: String,
    val realisticWeight: Double,
    val equiprobableWeight: Double,
    val nameResKey: String,
    val greekNameResKey: String,
    val latinNameResKey: String,
    val shapeResKey: String,
    val meaningResKey: String,
    val shadowResKey: String
) : OracleSymbol {
    CHIOS_1(
        value = 1,
        romanNumeral = "I",
        realisticWeight = 0.10,
        equiprobableWeight = 0.25,
        nameResKey = "astragal_face_1_name",
        greekNameResKey = "astragal_face_1_greek",
        latinNameResKey = "astragal_face_1_latin",
        shapeResKey = "astragal_face_1_shape",
        meaningResKey = "astragal_face_1_meaning",
        shadowResKey = "astragal_face_1_shadow"
    ),
    HYPTIOS_3(
        value = 3,
        romanNumeral = "III",
        realisticWeight = 0.40,
        equiprobableWeight = 0.25,
        nameResKey = "astragal_face_3_name",
        greekNameResKey = "astragal_face_3_greek",
        latinNameResKey = "astragal_face_3_latin",
        shapeResKey = "astragal_face_3_shape",
        meaningResKey = "astragal_face_3_meaning",
        shadowResKey = "astragal_face_3_shadow"
    ),
    PRANES_4(
        value = 4,
        romanNumeral = "IIII",
        realisticWeight = 0.40,
        equiprobableWeight = 0.25,
        nameResKey = "astragal_face_4_name",
        greekNameResKey = "astragal_face_4_greek",
        latinNameResKey = "astragal_face_4_latin",
        shapeResKey = "astragal_face_4_shape",
        meaningResKey = "astragal_face_4_meaning",
        shadowResKey = "astragal_face_4_shadow"
    ),
    KOOS_6(
        value = 6,
        romanNumeral = "VI",
        realisticWeight = 0.10,
        equiprobableWeight = 0.25,
        nameResKey = "astragal_face_6_name",
        greekNameResKey = "astragal_face_6_greek",
        latinNameResKey = "astragal_face_6_latin",
        shapeResKey = "astragal_face_6_shape",
        meaningResKey = "astragal_face_6_meaning",
        shadowResKey = "astragal_face_6_shadow"
    );

    override val id: String get() = name
    override val order: Int get() = value
    override val canBeReversed: Boolean get() = false
    override val groupKey: String get() = if (value == 1 || value == 6) "NARROW" else "WIDE"

    val opposite: AstragalFace
        get() = when (this) {
            CHIOS_1 -> KOOS_6
            HYPTIOS_3 -> PRANES_4
            PRANES_4 -> HYPTIOS_3
            KOOS_6 -> CHIOS_1
        }

    companion object {
        val ALL_FACES: List<AstragalFace> = entries

        fun fromId(id: String): AstragalFace? = entries.firstOrNull { it.name == id }

        fun fromValue(value: Int): AstragalFace? = entries.firstOrNull { it.value == value }
    }
}

/**
 * Augury favorability grade for an astragalomancy throw.
 */
enum class AstragalAuguryGrade(
    val score: Int,
    val labelResKey: String
) {
    AUSPICIOUS(5, "astragal_grade_auspicious"),
    FAVORABLE(4, "astragal_grade_favorable"),
    BALANCED(3, "astragal_grade_balanced"),
    CAUTION(2, "astragal_grade_caution"),
    UNFAVORABLE(1, "astragal_grade_unfavorable")
}

/**
 * Classical domains associated with Asia Minor pillar oracles.
 */
enum class AstragalDomainFocus(val labelResKey: String) {
    TRAVEL("astragal_domain_travel"),
    COMMERCE("astragal_domain_commerce"),
    JUSTICE("astragal_domain_justice"),
    SACRED_FATE("astragal_domain_sacred_fate")
}

/**
 * Structural pattern detected on the thrown astragals.
 */
enum class AstragalStructurePattern(val labelResKey: String) {
    APHRODITE_ALL_DISTINCT("astragal_pattern_aphrodite"),
    PURE_QUAD_OR_QUINTET("astragal_pattern_pure_same"),
    FOUR_OF_A_KIND("astragal_pattern_four_kind"),
    FULL_HOUSE("astragal_pattern_full_house"),
    DOUBLE_PAIR("astragal_pattern_double_pair"),
    DOMINANT_CHIOS_1("astragal_pattern_dominant_chios"),
    DOMINANT_KOOS_6("astragal_pattern_dominant_koos"),
    BALANCED_MIDDLE("astragal_pattern_balanced_middle")
}

/**
 * Tutelary Greco-Roman deities invoked across Boura and Asia Minor throws.
 */
enum class AstragalDeity(val nameResKey: String) {
    APHRODITE("astragal_deity_aphrodite"),
    ZEUS("astragal_deity_zeus"),
    HERACLES("astragal_deity_heracles"),
    ATHENA("astragal_deity_athena"),
    APOLLO("astragal_deity_apollo"),
    HERMES("astragal_deity_hermes"),
    TYCHE("astragal_deity_tyche"),
    ARTEMIS("astragal_deity_artemis"),
    ARES("astragal_deity_ares"),
    CRONUS("astragal_deity_cronus"),
    POSEIDON("astragal_deity_poseidon"),
    DEMETER("astragal_deity_demeter"),
    HEPHAESTUS("astragal_deity_hephaestus"),
    DIONYSUS("astragal_deity_dionysus"),
    HERA("astragal_deity_hera"),
    NIKE("astragal_deity_nike"),
    THEMIS("astragal_deity_themis"),
    ASKLEPIOS("astragal_deity_asklepios"),
    NEMESIS("astragal_deity_nemesis"),
    HELIOS("astragal_deity_helios"),
    HESTIA("astragal_deity_hestia"),
    KYON("astragal_deity_kyon")
}

/**
 * Canonical entry in the 35-combination Oracle of Heracles at Boura (4 astragals).
 */
data class BouraThrowEntry(
    val index: Int,
    val key: String,
    val faces: List<Int>,
    val sum: Int,
    val deity: AstragalDeity,
    val grade: AstragalAuguryGrade,
    val titleResKey: String,
    val keywordsResKey: String,
    val sentenceResKey: String,
    val adviceResKey: String
)

/**
 * Canonical entry in the 56-combination Public Oracles of Asia Minor (5 astragals).
 */
data class AsiaMinorOracleEntry(
    val index: Int,
    val key: String,
    val faces: List<Int>,
    val sum: Int,
    val deity: AstragalDeity,
    val grade: AstragalAuguryGrade,
    val recommendedDomain: AstragalDomainFocus,
    val titleResKey: String,
    val keywordsResKey: String,
    val sentenceResKey: String,
    val adviceResKey: String
)

/**
 * The 24 Greek letters used in the Alphabetic Acrostic Oracle (Alpha -> Omega).
 */
enum class GreekOracleLetter(
    val order: Int,
    val glyph: String,
    val nameResKey: String,
    val acrosticWordResKey: String,
    val keywordsResKey: String,
    val sentenceResKey: String,
    val adviceResKey: String,
    val grade: AstragalAuguryGrade
) {
    ALPHA(1, "Α α", "astragal_alpha_01_name", "astragal_alpha_01_word", "astragal_alpha_01_keywords", "astragal_alpha_01_sentence", "astragal_alpha_01_advice", AstragalAuguryGrade.AUSPICIOUS),
    BETA(2, "Β β", "astragal_alpha_02_name", "astragal_alpha_02_word", "astragal_alpha_02_keywords", "astragal_alpha_02_sentence", "astragal_alpha_02_advice", AstragalAuguryGrade.FAVORABLE),
    GAMMA(3, "Γ γ", "astragal_alpha_03_name", "astragal_alpha_03_word", "astragal_alpha_03_keywords", "astragal_alpha_03_sentence", "astragal_alpha_03_advice", AstragalAuguryGrade.FAVORABLE),
    DELTA(4, "Δ δ", "astragal_alpha_04_name", "astragal_alpha_04_word", "astragal_alpha_04_keywords", "astragal_alpha_04_sentence", "astragal_alpha_04_advice", AstragalAuguryGrade.BALANCED),
    EPSILON(5, "Ε ε", "astragal_alpha_05_name", "astragal_alpha_05_word", "astragal_alpha_05_keywords", "astragal_alpha_05_sentence", "astragal_alpha_05_advice", AstragalAuguryGrade.FAVORABLE),
    ZETA(6, "Ζ ζ", "astragal_alpha_06_name", "astragal_alpha_06_word", "astragal_alpha_06_keywords", "astragal_alpha_06_sentence", "astragal_alpha_06_advice", AstragalAuguryGrade.AUSPICIOUS),
    ETA(7, "Η η", "astragal_alpha_07_name", "astragal_alpha_07_word", "astragal_alpha_07_keywords", "astragal_alpha_07_sentence", "astragal_alpha_07_advice", AstragalAuguryGrade.FAVORABLE),
    THETA(8, "Θ θ", "astragal_alpha_08_name", "astragal_alpha_08_word", "astragal_alpha_08_keywords", "astragal_alpha_08_sentence", "astragal_alpha_08_advice", AstragalAuguryGrade.BALANCED),
    IOTA(9, "Ι ι", "astragal_alpha_09_name", "astragal_alpha_09_word", "astragal_alpha_09_keywords", "astragal_alpha_09_sentence", "astragal_alpha_09_advice", AstragalAuguryGrade.FAVORABLE),
    KAPPA(10, "Κ κ", "astragal_alpha_10_name", "astragal_alpha_10_word", "astragal_alpha_10_keywords", "astragal_alpha_10_sentence", "astragal_alpha_10_advice", AstragalAuguryGrade.CAUTION),
    LAMBDA(11, "Λ λ", "astragal_alpha_11_name", "astragal_alpha_11_word", "astragal_alpha_11_keywords", "astragal_alpha_11_sentence", "astragal_alpha_11_advice", AstragalAuguryGrade.FAVORABLE),
    MU(12, "Μ μ", "astragal_alpha_12_name", "astragal_alpha_12_word", "astragal_alpha_12_keywords", "astragal_alpha_12_sentence", "astragal_alpha_12_advice", AstragalAuguryGrade.CAUTION),
    NU(13, "Ν ν", "astragal_alpha_13_name", "astragal_alpha_13_word", "astragal_alpha_13_keywords", "astragal_alpha_13_sentence", "astragal_alpha_13_advice", AstragalAuguryGrade.AUSPICIOUS),
    XI(14, "Ξ ξ", "astragal_alpha_14_name", "astragal_alpha_14_word", "astragal_alpha_14_keywords", "astragal_alpha_14_sentence", "astragal_alpha_14_advice", AstragalAuguryGrade.BALANCED),
    OMICRON(15, "Ο ο", "astragal_alpha_15_name", "astragal_alpha_15_word", "astragal_alpha_15_keywords", "astragal_alpha_15_sentence", "astragal_alpha_15_advice", AstragalAuguryGrade.BALANCED),
    PI(16, "Π π", "astragal_alpha_16_name", "astragal_alpha_16_word", "astragal_alpha_16_keywords", "astragal_alpha_16_sentence", "astragal_alpha_16_advice", AstragalAuguryGrade.FAVORABLE),
    RHO(17, "Ρ ρ", "astragal_alpha_17_name", "astragal_alpha_17_word", "astragal_alpha_17_keywords", "astragal_alpha_17_sentence", "astragal_alpha_17_advice", AstragalAuguryGrade.FAVORABLE),
    SIGMA(18, "Σ σ", "astragal_alpha_18_name", "astragal_alpha_18_word", "astragal_alpha_18_keywords", "astragal_alpha_18_sentence", "astragal_alpha_18_advice", AstragalAuguryGrade.BALANCED),
    TAU(19, "Τ τ", "astragal_alpha_19_name", "astragal_alpha_19_word", "astragal_alpha_19_keywords", "astragal_alpha_19_sentence", "astragal_alpha_19_advice", AstragalAuguryGrade.FAVORABLE),
    UPSILON(20, "Υ υ", "astragal_alpha_20_name", "astragal_alpha_20_word", "astragal_alpha_20_keywords", "astragal_alpha_20_sentence", "astragal_alpha_20_advice", AstragalAuguryGrade.BALANCED),
    PHI(21, "Φ φ", "astragal_alpha_21_name", "astragal_alpha_21_word", "astragal_alpha_21_keywords", "astragal_alpha_21_sentence", "astragal_alpha_21_advice", AstragalAuguryGrade.AUSPICIOUS),
    CHI(22, "Χ χ", "astragal_alpha_22_name", "astragal_alpha_22_word", "astragal_alpha_22_keywords", "astragal_alpha_22_sentence", "astragal_alpha_22_advice", AstragalAuguryGrade.FAVORABLE),
    PSI(23, "Ψ ψ", "astragal_alpha_23_name", "astragal_alpha_23_word", "astragal_alpha_23_keywords", "astragal_alpha_23_sentence", "astragal_alpha_23_advice", AstragalAuguryGrade.CAUTION),
    OMEGA(24, "Ω ω", "astragal_alpha_24_name", "astragal_alpha_24_word", "astragal_alpha_24_keywords", "astragal_alpha_24_sentence", "astragal_alpha_24_advice", AstragalAuguryGrade.AUSPICIOUS);

    companion object {
        fun fromId(id: String): GreekOracleLetter? = entries.firstOrNull { it.name == id }
    }
}
