package fr.antoinehory.divination.domain.divination.astragalomancy

/**
 * Exhaustive lookup tables for:
 * - The 35 canonical 4-astragal combinations of the Oracle of Heracles at Boura
 * - The 56 canonical 5-astragal combinations of the Public Pillars of Asia Minor
 * - Deterministic indexation to the 24 Greek acrostic oracle letters
 *
 * Pure Kotlin (zero `android.*` imports).
 */
object AstragalTables {

    private data class BouraSpec(
        val faces: List<Int>,
        val code: String,
        val deity: AstragalDeity,
        val grade: AstragalAuguryGrade
    )

    private data class AsiaSpec(
        val faces: List<Int>,
        val code: String,
        val deity: AstragalDeity,
        val grade: AstragalAuguryGrade,
        val domain: AstragalDomainFocus
    )

    private val bouraSpecs: List<BouraSpec> = listOf(
        BouraSpec(listOf(1, 1, 1, 1), "1111", AstragalDeity.KYON, AstragalAuguryGrade.UNFAVORABLE),
        BouraSpec(listOf(1, 1, 1, 3), "1113", AstragalDeity.NEMESIS, AstragalAuguryGrade.UNFAVORABLE),
        BouraSpec(listOf(1, 1, 1, 4), "1114", AstragalDeity.HERMES, AstragalAuguryGrade.CAUTION),
        BouraSpec(listOf(1, 1, 1, 6), "1116", AstragalDeity.ZEUS, AstragalAuguryGrade.CAUTION),
        BouraSpec(listOf(1, 1, 3, 3), "1133", AstragalDeity.HESTIA, AstragalAuguryGrade.CAUTION),
        BouraSpec(listOf(1, 1, 3, 4), "1134", AstragalDeity.CRONUS, AstragalAuguryGrade.BALANCED),
        BouraSpec(listOf(1, 1, 3, 6), "1136", AstragalDeity.ARTEMIS, AstragalAuguryGrade.BALANCED),
        BouraSpec(listOf(1, 1, 4, 4), "1144", AstragalDeity.HERA, AstragalAuguryGrade.BALANCED),
        BouraSpec(listOf(1, 1, 4, 6), "1146", AstragalDeity.ATHENA, AstragalAuguryGrade.FAVORABLE),
        BouraSpec(listOf(1, 1, 6, 6), "1166", AstragalDeity.THEMIS, AstragalAuguryGrade.BALANCED),
        BouraSpec(listOf(1, 3, 3, 3), "1333", AstragalDeity.APOLLO, AstragalAuguryGrade.BALANCED),
        BouraSpec(listOf(1, 3, 3, 4), "1334", AstragalDeity.HERMES, AstragalAuguryGrade.FAVORABLE),
        BouraSpec(listOf(1, 3, 3, 6), "1336", AstragalDeity.POSEIDON, AstragalAuguryGrade.BALANCED),
        BouraSpec(listOf(1, 3, 4, 4), "1344", AstragalDeity.APOLLO, AstragalAuguryGrade.FAVORABLE),
        BouraSpec(listOf(1, 3, 4, 6), "1346", AstragalDeity.APHRODITE, AstragalAuguryGrade.AUSPICIOUS),
        BouraSpec(listOf(1, 3, 6, 6), "1366", AstragalDeity.NIKE, AstragalAuguryGrade.FAVORABLE),
        BouraSpec(listOf(1, 4, 4, 4), "1444", AstragalDeity.ARES, AstragalAuguryGrade.CAUTION),
        BouraSpec(listOf(1, 4, 4, 6), "1446", AstragalDeity.POSEIDON, AstragalAuguryGrade.FAVORABLE),
        BouraSpec(listOf(1, 4, 6, 6), "1466", AstragalDeity.APOLLO, AstragalAuguryGrade.FAVORABLE),
        BouraSpec(listOf(1, 6, 6, 6), "1666", AstragalDeity.HELIOS, AstragalAuguryGrade.AUSPICIOUS),
        BouraSpec(listOf(3, 3, 3, 3), "3333", AstragalDeity.ASKLEPIOS, AstragalAuguryGrade.FAVORABLE),
        BouraSpec(listOf(3, 3, 3, 4), "3334", AstragalDeity.DEMETER, AstragalAuguryGrade.FAVORABLE),
        BouraSpec(listOf(3, 3, 3, 6), "3336", AstragalDeity.APOLLO, AstragalAuguryGrade.FAVORABLE),
        BouraSpec(listOf(3, 3, 4, 4), "3344", AstragalDeity.HESTIA, AstragalAuguryGrade.BALANCED),
        BouraSpec(listOf(3, 3, 4, 6), "3346", AstragalDeity.TYCHE, AstragalAuguryGrade.FAVORABLE),
        BouraSpec(listOf(3, 3, 6, 6), "3366", AstragalDeity.HELIOS, AstragalAuguryGrade.AUSPICIOUS),
        BouraSpec(listOf(3, 4, 4, 4), "3444", AstragalDeity.HEPHAESTUS, AstragalAuguryGrade.BALANCED),
        BouraSpec(listOf(3, 4, 4, 6), "3446", AstragalDeity.HERMES, AstragalAuguryGrade.FAVORABLE),
        BouraSpec(listOf(3, 4, 6, 6), "3466", AstragalDeity.ATHENA, AstragalAuguryGrade.AUSPICIOUS),
        BouraSpec(listOf(3, 6, 6, 6), "3666", AstragalDeity.DIONYSUS, AstragalAuguryGrade.AUSPICIOUS),
        BouraSpec(listOf(4, 4, 4, 4), "4444", AstragalDeity.CRONUS, AstragalAuguryGrade.CAUTION),
        BouraSpec(listOf(4, 4, 4, 6), "4446", AstragalDeity.ARTEMIS, AstragalAuguryGrade.FAVORABLE),
        BouraSpec(listOf(4, 4, 6, 6), "4466", AstragalDeity.HERACLES, AstragalAuguryGrade.FAVORABLE),
        BouraSpec(listOf(4, 6, 6, 6), "4666", AstragalDeity.HERA, AstragalAuguryGrade.AUSPICIOUS),
        BouraSpec(listOf(6, 6, 6, 6), "6666", AstragalDeity.ZEUS, AstragalAuguryGrade.AUSPICIOUS)
    )

    val BOURA_35_LIST: List<BouraThrowEntry> = bouraSpecs.mapIndexed { idx, spec ->
        val key = "B_${spec.faces.joinToString("_")}"
        BouraThrowEntry(
            index = idx + 1,
            key = key,
            faces = spec.faces,
            sum = spec.faces.sum(),
            deity = spec.deity,
            grade = spec.grade,
            titleResKey = "astragal_boura_${spec.code}_title",
            keywordsResKey = "astragal_boura_${spec.code}_keywords",
            sentenceResKey = "astragal_boura_${spec.code}_sentence",
            adviceResKey = "astragal_boura_${spec.code}_advice"
        )
    }

    val BOURA_BY_KEY: Map<String, BouraThrowEntry> = BOURA_35_LIST.associateBy { it.key }
    private val BOURA_BY_TUPLE: Map<List<Int>, BouraThrowEntry> = BOURA_35_LIST.associateBy { it.faces }

    private val asiaSpecs: List<AsiaSpec> = listOf(
        AsiaSpec(listOf(1, 1, 1, 1, 1), "11111", AstragalDeity.KYON, AstragalAuguryGrade.UNFAVORABLE, AstragalDomainFocus.SACRED_FATE),
        AsiaSpec(listOf(1, 1, 1, 1, 3), "11113", AstragalDeity.NEMESIS, AstragalAuguryGrade.UNFAVORABLE, AstragalDomainFocus.JUSTICE),
        AsiaSpec(listOf(1, 1, 1, 1, 4), "11114", AstragalDeity.CRONUS, AstragalAuguryGrade.UNFAVORABLE, AstragalDomainFocus.COMMERCE),
        AsiaSpec(listOf(1, 1, 1, 1, 6), "11116", AstragalDeity.ARES, AstragalAuguryGrade.CAUTION, AstragalDomainFocus.TRAVEL),
        AsiaSpec(listOf(1, 1, 1, 3, 3), "11133", AstragalDeity.HESTIA, AstragalAuguryGrade.CAUTION, AstragalDomainFocus.SACRED_FATE),
        AsiaSpec(listOf(1, 1, 1, 3, 4), "11134", AstragalDeity.HERMES, AstragalAuguryGrade.CAUTION, AstragalDomainFocus.TRAVEL),
        AsiaSpec(listOf(1, 1, 1, 3, 6), "11136", AstragalDeity.POSEIDON, AstragalAuguryGrade.BALANCED, AstragalDomainFocus.TRAVEL),
        AsiaSpec(listOf(1, 1, 1, 4, 4), "11144", AstragalDeity.HEPHAESTUS, AstragalAuguryGrade.CAUTION, AstragalDomainFocus.COMMERCE),
        AsiaSpec(listOf(1, 1, 1, 4, 6), "11146", AstragalDeity.THEMIS, AstragalAuguryGrade.BALANCED, AstragalDomainFocus.JUSTICE),
        AsiaSpec(listOf(1, 1, 1, 6, 6), "11166", AstragalDeity.APOLLO, AstragalAuguryGrade.BALANCED, AstragalDomainFocus.SACRED_FATE),
        AsiaSpec(listOf(1, 1, 3, 3, 3), "11333", AstragalDeity.ASKLEPIOS, AstragalAuguryGrade.BALANCED, AstragalDomainFocus.SACRED_FATE),
        AsiaSpec(listOf(1, 1, 3, 3, 4), "11334", AstragalDeity.DEMETER, AstragalAuguryGrade.BALANCED, AstragalDomainFocus.COMMERCE),
        AsiaSpec(listOf(1, 1, 3, 3, 6), "11336", AstragalDeity.ARTEMIS, AstragalAuguryGrade.FAVORABLE, AstragalDomainFocus.TRAVEL),
        AsiaSpec(listOf(1, 1, 3, 4, 4), "11344", AstragalDeity.HERA, AstragalAuguryGrade.BALANCED, AstragalDomainFocus.JUSTICE),
        AsiaSpec(listOf(1, 1, 3, 4, 6), "11346", AstragalDeity.TYCHE, AstragalAuguryGrade.FAVORABLE, AstragalDomainFocus.COMMERCE),
        AsiaSpec(listOf(1, 1, 3, 6, 6), "11366", AstragalDeity.ATHENA, AstragalAuguryGrade.FAVORABLE, AstragalDomainFocus.JUSTICE),
        AsiaSpec(listOf(1, 1, 4, 4, 4), "11444", AstragalDeity.ARES, AstragalAuguryGrade.CAUTION, AstragalDomainFocus.JUSTICE),
        AsiaSpec(listOf(1, 1, 4, 4, 6), "11446", AstragalDeity.HERACLES, AstragalAuguryGrade.BALANCED, AstragalDomainFocus.TRAVEL),
        AsiaSpec(listOf(1, 1, 4, 6, 6), "11466", AstragalDeity.NIKE, AstragalAuguryGrade.FAVORABLE, AstragalDomainFocus.COMMERCE),
        AsiaSpec(listOf(1, 1, 6, 6, 6), "11666", AstragalDeity.ZEUS, AstragalAuguryGrade.FAVORABLE, AstragalDomainFocus.JUSTICE),
        AsiaSpec(listOf(1, 3, 3, 3, 3), "13333", AstragalDeity.DEMETER, AstragalAuguryGrade.FAVORABLE, AstragalDomainFocus.COMMERCE),
        AsiaSpec(listOf(1, 3, 3, 3, 4), "13334", AstragalDeity.HERMES, AstragalAuguryGrade.FAVORABLE, AstragalDomainFocus.COMMERCE),
        AsiaSpec(listOf(1, 3, 3, 3, 6), "13336", AstragalDeity.APOLLO, AstragalAuguryGrade.FAVORABLE, AstragalDomainFocus.TRAVEL),
        AsiaSpec(listOf(1, 3, 3, 4, 4), "13344", AstragalDeity.HESTIA, AstragalAuguryGrade.BALANCED, AstragalDomainFocus.SACRED_FATE),
        AsiaSpec(listOf(1, 3, 3, 4, 6), "13346", AstragalDeity.APHRODITE, AstragalAuguryGrade.AUSPICIOUS, AstragalDomainFocus.SACRED_FATE),
        AsiaSpec(listOf(1, 3, 3, 6, 6), "13366", AstragalDeity.HELIOS, AstragalAuguryGrade.FAVORABLE, AstragalDomainFocus.TRAVEL),
        AsiaSpec(listOf(1, 3, 4, 4, 4), "13444", AstragalDeity.HEPHAESTUS, AstragalAuguryGrade.BALANCED, AstragalDomainFocus.COMMERCE),
        AsiaSpec(listOf(1, 3, 4, 4, 6), "13446", AstragalDeity.TYCHE, AstragalAuguryGrade.AUSPICIOUS, AstragalDomainFocus.COMMERCE),
        AsiaSpec(listOf(1, 3, 4, 6, 6), "13466", AstragalDeity.APHRODITE, AstragalAuguryGrade.AUSPICIOUS, AstragalDomainFocus.SACRED_FATE),
        AsiaSpec(listOf(1, 3, 6, 6, 6), "13666", AstragalDeity.NIKE, AstragalAuguryGrade.AUSPICIOUS, AstragalDomainFocus.TRAVEL),
        AsiaSpec(listOf(1, 4, 4, 4, 4), "14444", AstragalDeity.CRONUS, AstragalAuguryGrade.CAUTION, AstragalDomainFocus.JUSTICE),
        AsiaSpec(listOf(1, 4, 4, 4, 6), "14446", AstragalDeity.POSEIDON, AstragalAuguryGrade.BALANCED, AstragalDomainFocus.TRAVEL),
        AsiaSpec(listOf(1, 4, 4, 6, 6), "14466", AstragalDeity.HERACLES, AstragalAuguryGrade.FAVORABLE, AstragalDomainFocus.JUSTICE),
        AsiaSpec(listOf(1, 4, 6, 6, 6), "14666", AstragalDeity.ATHENA, AstragalAuguryGrade.AUSPICIOUS, AstragalDomainFocus.JUSTICE),
        AsiaSpec(listOf(1, 6, 6, 6, 6), "16666", AstragalDeity.HELIOS, AstragalAuguryGrade.AUSPICIOUS, AstragalDomainFocus.SACRED_FATE),
        AsiaSpec(listOf(3, 3, 3, 3, 3), "33333", AstragalDeity.ASKLEPIOS, AstragalAuguryGrade.FAVORABLE, AstragalDomainFocus.SACRED_FATE),
        AsiaSpec(listOf(3, 3, 3, 3, 4), "33334", AstragalDeity.DEMETER, AstragalAuguryGrade.FAVORABLE, AstragalDomainFocus.COMMERCE),
        AsiaSpec(listOf(3, 3, 3, 3, 6), "33336", AstragalDeity.APOLLO, AstragalAuguryGrade.AUSPICIOUS, AstragalDomainFocus.SACRED_FATE),
        AsiaSpec(listOf(3, 3, 3, 4, 4), "33344", AstragalDeity.HESTIA, AstragalAuguryGrade.BALANCED, AstragalDomainFocus.SACRED_FATE),
        AsiaSpec(listOf(3, 3, 3, 4, 6), "33346", AstragalDeity.HERMES, AstragalAuguryGrade.FAVORABLE, AstragalDomainFocus.COMMERCE),
        AsiaSpec(listOf(3, 3, 3, 6, 6), "33366", AstragalDeity.ARTEMIS, AstragalAuguryGrade.AUSPICIOUS, AstragalDomainFocus.TRAVEL),
        AsiaSpec(listOf(3, 3, 4, 4, 4), "33444", AstragalDeity.THEMIS, AstragalAuguryGrade.BALANCED, AstragalDomainFocus.JUSTICE),
        AsiaSpec(listOf(3, 3, 4, 4, 6), "33446", AstragalDeity.TYCHE, AstragalAuguryGrade.FAVORABLE, AstragalDomainFocus.COMMERCE),
        AsiaSpec(listOf(3, 3, 4, 6, 6), "33466", AstragalDeity.ATHENA, AstragalAuguryGrade.AUSPICIOUS, AstragalDomainFocus.JUSTICE),
        AsiaSpec(listOf(3, 3, 6, 6, 6), "33666", AstragalDeity.DIONYSUS, AstragalAuguryGrade.AUSPICIOUS, AstragalDomainFocus.SACRED_FATE),
        AsiaSpec(listOf(3, 4, 4, 4, 4), "34444", AstragalDeity.HEPHAESTUS, AstragalAuguryGrade.BALANCED, AstragalDomainFocus.COMMERCE),
        AsiaSpec(listOf(3, 4, 4, 4, 6), "34446", AstragalDeity.HERMES, AstragalAuguryGrade.FAVORABLE, AstragalDomainFocus.TRAVEL),
        AsiaSpec(listOf(3, 4, 4, 6, 6), "34466", AstragalDeity.POSEIDON, AstragalAuguryGrade.FAVORABLE, AstragalDomainFocus.TRAVEL),
        AsiaSpec(listOf(3, 4, 6, 6, 6), "34666", AstragalDeity.HERA, AstragalAuguryGrade.AUSPICIOUS, AstragalDomainFocus.JUSTICE),
        AsiaSpec(listOf(3, 6, 6, 6, 6), "36666", AstragalDeity.DIONYSUS, AstragalAuguryGrade.AUSPICIOUS, AstragalDomainFocus.SACRED_FATE),
        AsiaSpec(listOf(4, 4, 4, 4, 4), "44444", AstragalDeity.ARES, AstragalAuguryGrade.CAUTION, AstragalDomainFocus.JUSTICE),
        AsiaSpec(listOf(4, 4, 4, 4, 6), "44446", AstragalDeity.ARTEMIS, AstragalAuguryGrade.FAVORABLE, AstragalDomainFocus.TRAVEL),
        AsiaSpec(listOf(4, 4, 4, 6, 6), "44466", AstragalDeity.HERACLES, AstragalAuguryGrade.FAVORABLE, AstragalDomainFocus.COMMERCE),
        AsiaSpec(listOf(4, 4, 6, 6, 6), "44666", AstragalDeity.NIKE, AstragalAuguryGrade.AUSPICIOUS, AstragalDomainFocus.TRAVEL),
        AsiaSpec(listOf(4, 6, 6, 6, 6), "46666", AstragalDeity.HERA, AstragalAuguryGrade.AUSPICIOUS, AstragalDomainFocus.JUSTICE),
        AsiaSpec(listOf(6, 6, 6, 6, 6), "66666", AstragalDeity.ZEUS, AstragalAuguryGrade.AUSPICIOUS, AstragalDomainFocus.SACRED_FATE)
    )

    val ASIA_MINOR_56_LIST: List<AsiaMinorOracleEntry> = asiaSpecs.mapIndexed { idx, spec ->
        val key = "AM_${spec.faces.joinToString("_")}"
        AsiaMinorOracleEntry(
            index = idx + 1,
            key = key,
            faces = spec.faces,
            sum = spec.faces.sum(),
            deity = spec.deity,
            grade = spec.grade,
            recommendedDomain = spec.domain,
            titleResKey = "astragal_asia_${spec.code}_title",
            keywordsResKey = "astragal_asia_${spec.code}_keywords",
            sentenceResKey = "astragal_asia_${spec.code}_sentence",
            adviceResKey = "astragal_asia_${spec.code}_advice"
        )
    }

    val ASIA_MINOR_BY_KEY: Map<String, AsiaMinorOracleEntry> = ASIA_MINOR_56_LIST.associateBy { it.key }
    private val ASIA_MINOR_BY_TUPLE: Map<List<Int>, AsiaMinorOracleEntry> = ASIA_MINOR_56_LIST.associateBy { it.faces }

    fun lookupBoura(faces: List<AstragalFace>): BouraThrowEntry {
        val sorted = faces.map { it.value }.sorted()
        return BOURA_BY_TUPLE[sorted]
            ?: error("No Boura entry found for sorted tuple $sorted")
    }

    fun lookupAsiaMinor(faces: List<AstragalFace>): AsiaMinorOracleEntry {
        val sorted = faces.map { it.value }.sorted()
        return ASIA_MINOR_BY_TUPLE[sorted]
            ?: error("No Asia Minor entry found for sorted tuple $sorted")
    }

    /**
     * Deterministic mapping from an ordered 4-astragal throw to one of the 24 Greek letters.
     * `4^4 = 256` states mapped modulo 24 ensures every letter Alpha..Omega is reachable and
     * replays identically from persisted `slotIndex = 0..3` records.
     */
    fun lookupGreekLetter(thrownFacesInOrder: List<AstragalFace>): GreekOracleLetter {
        val f0 = thrownFacesInOrder.getOrNull(0)?.ordinal ?: 0
        val f1 = thrownFacesInOrder.getOrNull(1)?.ordinal ?: 0
        val f2 = thrownFacesInOrder.getOrNull(2)?.ordinal ?: 0
        val f3 = thrownFacesInOrder.getOrNull(3)?.ordinal ?: 0
        val code = (f0 * 64 + f1 * 16 + f2 * 4 + f3) % GreekOracleLetter.entries.size
        return GreekOracleLetter.entries[code]
    }
}
