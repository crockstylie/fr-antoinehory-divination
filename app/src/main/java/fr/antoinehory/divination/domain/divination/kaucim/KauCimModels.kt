package fr.antoinehory.divination.domain.divination.kaucim

import fr.antoinehory.divination.domain.divination.model.OracleSymbol

/**
 * The 5 traditional Qianshi fortune grades (`上上` to `下下`) across the 100 Kau Cim sticks.
 * Pure Kotlin (zero `android.*` imports).
 */
enum class KauCimFortuneGrade(
    val chineseBadge: String,
    val score: Int,
    val theoreticalPercent: Float,
    val labelResKey: String,
    val tempoResKey: String,
    val adviceResKey: String
) {
    SHANG_SHANG(
        chineseBadge = "上上",
        score = 5,
        theoreticalPercent = 6f,
        labelResKey = "kau_cim_grade_shang_shang",
        tempoResKey = "kau_cim_tempo_shang_shang",
        adviceResKey = "kau_cim_advice_shang_shang"
    ),
    SHANG_JI(
        chineseBadge = "上吉",
        score = 4,
        theoreticalPercent = 24f,
        labelResKey = "kau_cim_grade_shang_ji",
        tempoResKey = "kau_cim_tempo_shang_ji",
        adviceResKey = "kau_cim_advice_shang_ji"
    ),
    ZHONG_JI(
        chineseBadge = "中吉",
        score = 3,
        theoreticalPercent = 30f,
        labelResKey = "kau_cim_grade_zhong_ji",
        tempoResKey = "kau_cim_tempo_zhong_ji",
        adviceResKey = "kau_cim_advice_zhong_ji"
    ),
    ZHONG_PING(
        chineseBadge = "中平",
        score = 2,
        theoreticalPercent = 26f,
        labelResKey = "kau_cim_grade_zhong_ping",
        tempoResKey = "kau_cim_tempo_zhong_ping",
        adviceResKey = "kau_cim_advice_zhong_ping"
    ),
    XIA_XIA(
        chineseBadge = "下下",
        score = 1,
        theoreticalPercent = 14f,
        labelResKey = "kau_cim_grade_xia_xia",
        tempoResKey = "kau_cim_tempo_xia_xia",
        adviceResKey = "kau_cim_advice_xia_xia"
    );

    companion object {
        fun fromId(id: String): KauCimFortuneGrade? = entries.firstOrNull { it.name == id }
    }
}

/**
 * Outcome of throwing the two wooden crescent Jiaobei blocks (筊杯).
 * Each block has a flat Yang face and a curved Yin face.
 */
enum class JiaobeiResult(
    val chineseTitle: String,
    val nameResKey: String,
    val descResKey: String,
    val isApproved: Boolean,
    val isRejected: Boolean
) {
    /** 1 flat (Yang) + 1 curved (Yin) — ~50% — Oracle validates the drawn stick. */
    SHENG_JIAO(
        chineseTitle = "聖筊",
        nameResKey = "kau_cim_jiaobei_sheng_name",
        descResKey = "kau_cim_jiaobei_sheng_desc",
        isApproved = true,
        isRejected = false
    ),

    /** 2 flat (Yang) — ~25% — Laughing gods: clarify question and rethrow Jiaobei. */
    XIAO_JIAO(
        chineseTitle = "笑筊",
        nameResKey = "kau_cim_jiaobei_xiao_name",
        descResKey = "kau_cim_jiaobei_xiao_desc",
        isApproved = false,
        isRejected = false
    ),

    /** 2 curved (Yin) — ~25% — Stick refused: return to Qiantong and draw another stick. */
    YIN_JIAO(
        chineseTitle = "陰筊",
        nameResKey = "kau_cim_jiaobei_yin_name",
        descResKey = "kau_cim_jiaobei_yin_desc",
        isApproved = false,
        isRejected = true
    );

    companion object {
        fun fromId(id: String): JiaobeiResult? = entries.firstOrNull { it.name == id }
    }
}

/**
 * Consultation domain highlighted in the Jieqian (解籤) thematic grid.
 */
enum class KauCimTopic(val labelResKey: String) {
    GENERAL("kau_cim_topic_general"),
    CAREER("kau_cim_topic_career"),
    LOVE("kau_cim_topic_love"),
    FINANCE("kau_cim_topic_finance"),
    HEALTH_TRAVEL("kau_cim_topic_health_travel");

    companion object {
        fun fromId(id: String): KauCimTopic? = entries.firstOrNull { it.name == id }
    }
}

/**
 * Single Kau Cim fortune slip (`1..100`) implementing [OracleSymbol].
 */
data class KauCimLot(
    val number: Int,
    val chineseNumeral: String,
    val grade: KauCimFortuneGrade,
    val titleResKey: String,
    val keywordsResKey: String,
    val poemResKey: String,
    val careerResKey: String,
    val loveResKey: String,
    val financeResKey: String,
    val healthTravelResKey: String
) : OracleSymbol {
    override val id: String = "LOT_${number.toString().padStart(3, '0')}"
    override val order: Int get() = number
    override val canBeReversed: Boolean get() = false
    override val groupKey: String get() = grade.name
}

/**
 * Complete catalog of all 100 Kau Cim sticks (`第一籤` .. `第一百籤`) with exact traditional
 * grade distribution: 6 Shang-Shang, 24 Shang-Ji, 30 Zhong-Ji, 26 Zhong-Ping, 14 Xia-Xia.
 */
object KauCimLots {

    private val shangShangNumbers = setOf(1, 18, 36, 64, 88, 100)
    private val shangJiNumbers = setOf(
        2, 5, 9, 12, 16, 20, 24, 28, 32, 37, 41, 45,
        49, 53, 57, 61, 66, 70, 75, 79, 83, 87, 92, 96
    )
    private val zhongPingNumbers = setOf(
        4, 8, 11, 15, 19, 22, 26, 31, 35, 40, 46, 50, 54,
        58, 62, 67, 71, 76, 80, 84, 89, 91, 93, 95, 97, 99
    )
    private val xiaXiaNumbers = setOf(7, 14, 23, 30, 39, 44, 51, 59, 68, 74, 81, 86, 94, 98)

    val ALL_100: List<KauCimLot> = (1..100).map { number ->
        val pad = number.toString().padStart(3, '0')
        val grade = when (number) {
            in shangShangNumbers -> KauCimFortuneGrade.SHANG_SHANG
            in shangJiNumbers -> KauCimFortuneGrade.SHANG_JI
            in zhongPingNumbers -> KauCimFortuneGrade.ZHONG_PING
            in xiaXiaNumbers -> KauCimFortuneGrade.XIA_XIA
            else -> KauCimFortuneGrade.ZHONG_JI
        }
        KauCimLot(
            number = number,
            chineseNumeral = toChineseStickLabel(number),
            grade = grade,
            titleResKey = "kau_cim_lot_${pad}_title",
            keywordsResKey = "kau_cim_lot_${pad}_keywords",
            poemResKey = "kau_cim_lot_${pad}_poem",
            careerResKey = "kau_cim_lot_${pad}_career",
            loveResKey = "kau_cim_lot_${pad}_love",
            financeResKey = "kau_cim_lot_${pad}_finance",
            healthTravelResKey = "kau_cim_lot_${pad}_health"
        )
    }

    val BY_NUMBER: Map<Int, KauCimLot> = ALL_100.associateBy { it.number }
    val BY_ID: Map<String, KauCimLot> = ALL_100.associateBy { it.id }

    fun fromId(id: String): KauCimLot? = BY_ID[id]

    fun fromNumber(number: Int): KauCimLot? = BY_NUMBER[number]

    fun toChineseStickLabel(number: Int): String {
        val digits = charArrayOf('零', '一', '二', '三', '四', '五', '六', '七', '八', '九')
        val body = when {
            number == 100 -> "一百"
            number == 10 -> "十"
            number < 10 -> digits[number].toString()
            number < 20 -> "十${digits[number % 10]}"
            number % 10 == 0 -> "${digits[number / 10]}十"
            else -> "${digits[number / 10]}十${digits[number % 10]}"
        }
        return "第${body}籤"
    }
}
