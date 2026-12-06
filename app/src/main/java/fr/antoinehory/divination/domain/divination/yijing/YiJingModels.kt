package fr.antoinehory.divination.domain.divination.yijing

import fr.antoinehory.divination.domain.divination.model.OracleSymbol

/**
 * Fundamental dual polarities of the Yi Jing.
 * Pure Kotlin (zero `android.*` imports).
 */
enum class YiJingPolarity {
    YIN,
    YANG
}

/**
 * The four line outcomes produced by a Yi Jing line cast (6, 7, 8, 9).
 */
enum class YiJingLineValue(
    val numericValue: Int,
    val polarity: YiJingPolarity,
    val isMutant: Boolean
) {
    OLD_YIN(6, YiJingPolarity.YIN, true),
    YOUNG_YANG(7, YiJingPolarity.YANG, false),
    YOUNG_YIN(8, YiJingPolarity.YIN, false),
    OLD_YANG(9, YiJingPolarity.YANG, true);

    val isYang: Boolean
        get() = polarity == YiJingPolarity.YANG

    val transformedPolarity: YiJingPolarity
        get() = when (this) {
            OLD_YIN, YOUNG_YANG -> YiJingPolarity.YANG
            YOUNG_YIN, OLD_YANG -> YiJingPolarity.YIN
        }

    val transformedIsYang: Boolean
        get() = transformedPolarity == YiJingPolarity.YANG

    fun toTransformedLine(): YiJingLineValue = when (this) {
        OLD_YIN, YOUNG_YANG -> YOUNG_YANG
        YOUNG_YIN, OLD_YANG -> YOUNG_YIN
    }

    companion object {
        fun fromNumeric(value: Int): YiJingLineValue? =
            entries.firstOrNull { it.numericValue == value }
    }
}

/**
 * [OracleSymbol] wrapper for [YiJingLineValue] so each 6-line cast can be persisted
 * directly in the generic `divination_readings` table without extra Room migrations.
 */
enum class YiJingLineSymbol(val value: YiJingLineValue) : OracleSymbol {
    LINE_6(YiJingLineValue.OLD_YIN),
    LINE_7(YiJingLineValue.YOUNG_YANG),
    LINE_8(YiJingLineValue.YOUNG_YIN),
    LINE_9(YiJingLineValue.OLD_YANG);

    override val id: String = name
    override val order: Int = value.numericValue
    override val canBeReversed: Boolean = value.isMutant
    override val groupKey: String = value.polarity.name

    companion object {
        private val byId = entries.associateBy { it.id }

        fun fromId(id: String): YiJingLineSymbol? = byId[id]

        fun fromValue(value: YiJingLineValue): YiJingLineSymbol = when (value) {
            YiJingLineValue.OLD_YIN -> LINE_6
            YiJingLineValue.YOUNG_YANG -> LINE_7
            YiJingLineValue.YOUNG_YIN -> LINE_8
            YiJingLineValue.OLD_YANG -> LINE_9
        }
    }
}

/**
 * The 8 Ba Gua (Trigrams), ordered with their bottom-to-top binary signatures (`1 = Yang`, `0 = Yin`).
 */
enum class YiJingTrigram(
    val unicode: String,
    val binaryCode: String,
    val elementKey: String,
    val line1Yang: Boolean,
    val line2Yang: Boolean,
    val line3Yang: Boolean
) {
    QIAN("☰", "111", "AIR", true, true, true),
    KUN("☷", "000", "EARTH", false, false, false),
    ZHEN("☳", "100", "FIRE", true, false, false),
    KAN("☵", "010", "WATER", false, true, false),
    GEN("☶", "001", "EARTH", false, false, true),
    XUN("☴", "011", "AIR", false, true, true),
    LI("☲", "101", "FIRE", true, false, true),
    DUI("☱", "110", "WATER", true, true, false);

    val linesBinary: List<Boolean>
        get() = listOf(line1Yang, line2Yang, line3Yang)

    companion object {
        fun fromLines(line1Yang: Boolean, line2Yang: Boolean, line3Yang: Boolean): YiJingTrigram {
            return entries.first {
                it.line1Yang == line1Yang && it.line2Yang == line2Yang && it.line3Yang == line3Yang
            }
        }

        fun fromId(id: String): YiJingTrigram? = entries.firstOrNull { it.name == id }
    }
}

/**
 * Traditional casting method determining line probabilities.
 */
enum class YiJingMethod {
    THREE_COINS,
    YARROW_STALKS
}

/**
 * Casting cadence selectable prior to drawing.
 */
enum class YiJingCastSpeed {
    STEP_BY_STEP,
    LIGHTNING
}

/**
 * Complete definition of one of the 64 King Wen Hexagrams.
 */
data class YiJingHexagram(
    val number: Int,
    val pinyin: String,
    val lowerTrigram: YiJingTrigram,
    val upperTrigram: YiJingTrigram
) : OracleSymbol {

    override val id: String = "HEX_${number.toString().padStart(2, '0')}"
    override val order: Int = number
    override val canBeReversed: Boolean = false
    override val groupKey: String = lowerTrigram.name

    /** Unicode U+4DC0..U+4DFF (Yi Jing Hexagram symbols in exact King Wen sequence 1..64). */
    val unicodeSymbol: String = (0x4DBF + number).toChar().toString()

    /** Bottom-to-top 6-line boolean representation (`true = Yang`, `false = Yin`). */
    val linesBinary: List<Boolean> = lowerTrigram.linesBinary + upperTrigram.linesBinary

    /** Hidden Nuclear Hexagram formed by lines (2, 3, 4) as lower and (3, 4, 5) as upper (1-based). */
    val nuclearHexagramNumber: Int by lazy {
        val nuclearLower = YiJingTrigram.fromLines(linesBinary[1], linesBinary[2], linesBinary[3])
        val nuclearUpper = YiJingTrigram.fromLines(linesBinary[2], linesBinary[3], linesBinary[4])
        fromTrigrams(nuclearLower, nuclearUpper).number
    }

    /** Opposite (complementary) Hexagram formed by inverting every Yin <-> Yang line. */
    val oppositeHexagramNumber: Int by lazy {
        fromSixLines(linesBinary.map { !it }).number
    }

    companion object {
        /**
         * Complete 64 Hexagrams in King Wen order (`1..64`) mapped strictly to `(lowerTrigram, upperTrigram)`.
         */
        val ALL_HEXAGRAMS: List<YiJingHexagram> = listOf(
            YiJingHexagram(1, "Qian", YiJingTrigram.QIAN, YiJingTrigram.QIAN),
            YiJingHexagram(2, "Kun", YiJingTrigram.KUN, YiJingTrigram.KUN),
            YiJingHexagram(3, "Zhun", YiJingTrigram.ZHEN, YiJingTrigram.KAN),
            YiJingHexagram(4, "Meng", YiJingTrigram.KAN, YiJingTrigram.GEN),
            YiJingHexagram(5, "Xu", YiJingTrigram.QIAN, YiJingTrigram.KAN),
            YiJingHexagram(6, "Song", YiJingTrigram.KAN, YiJingTrigram.QIAN),
            YiJingHexagram(7, "Shi", YiJingTrigram.KAN, YiJingTrigram.KUN),
            YiJingHexagram(8, "Bi", YiJingTrigram.KUN, YiJingTrigram.KAN),
            YiJingHexagram(9, "Xiao Chu", YiJingTrigram.QIAN, YiJingTrigram.XUN),
            YiJingHexagram(10, "Lü", YiJingTrigram.DUI, YiJingTrigram.QIAN),
            YiJingHexagram(11, "Tai", YiJingTrigram.QIAN, YiJingTrigram.KUN),
            YiJingHexagram(12, "Pi", YiJingTrigram.KUN, YiJingTrigram.QIAN),
            YiJingHexagram(13, "Tong Ren", YiJingTrigram.LI, YiJingTrigram.QIAN),
            YiJingHexagram(14, "Da You", YiJingTrigram.QIAN, YiJingTrigram.LI),
            YiJingHexagram(15, "Qian", YiJingTrigram.GEN, YiJingTrigram.KUN),
            YiJingHexagram(16, "Yu", YiJingTrigram.KUN, YiJingTrigram.ZHEN),
            YiJingHexagram(17, "Sui", YiJingTrigram.ZHEN, YiJingTrigram.DUI),
            YiJingHexagram(18, "Gu", YiJingTrigram.XUN, YiJingTrigram.GEN),
            YiJingHexagram(19, "Lin", YiJingTrigram.DUI, YiJingTrigram.KUN),
            YiJingHexagram(20, "Guan", YiJingTrigram.KUN, YiJingTrigram.XUN),
            YiJingHexagram(21, "Shi He", YiJingTrigram.ZHEN, YiJingTrigram.LI),
            YiJingHexagram(22, "Bi", YiJingTrigram.LI, YiJingTrigram.GEN),
            YiJingHexagram(23, "Bo", YiJingTrigram.KUN, YiJingTrigram.GEN),
            YiJingHexagram(24, "Fu", YiJingTrigram.ZHEN, YiJingTrigram.KUN),
            YiJingHexagram(25, "Wu Wang", YiJingTrigram.ZHEN, YiJingTrigram.QIAN),
            YiJingHexagram(26, "Da Chu", YiJingTrigram.QIAN, YiJingTrigram.GEN),
            YiJingHexagram(27, "Yi", YiJingTrigram.ZHEN, YiJingTrigram.GEN),
            YiJingHexagram(28, "Da Guo", YiJingTrigram.XUN, YiJingTrigram.DUI),
            YiJingHexagram(29, "Kan", YiJingTrigram.KAN, YiJingTrigram.KAN),
            YiJingHexagram(30, "Li", YiJingTrigram.LI, YiJingTrigram.LI),
            YiJingHexagram(31, "Xian", YiJingTrigram.GEN, YiJingTrigram.DUI),
            YiJingHexagram(32, "Heng", YiJingTrigram.XUN, YiJingTrigram.ZHEN),
            YiJingHexagram(33, "Dun", YiJingTrigram.GEN, YiJingTrigram.QIAN),
            YiJingHexagram(34, "Da Zhuang", YiJingTrigram.QIAN, YiJingTrigram.ZHEN),
            YiJingHexagram(35, "Jin", YiJingTrigram.KUN, YiJingTrigram.LI),
            YiJingHexagram(36, "Ming Yi", YiJingTrigram.LI, YiJingTrigram.KUN),
            YiJingHexagram(37, "Jia Ren", YiJingTrigram.LI, YiJingTrigram.XUN),
            YiJingHexagram(38, "Kui", YiJingTrigram.DUI, YiJingTrigram.LI),
            YiJingHexagram(39, "Jian", YiJingTrigram.GEN, YiJingTrigram.KAN),
            YiJingHexagram(40, "Xie", YiJingTrigram.KAN, YiJingTrigram.ZHEN),
            YiJingHexagram(41, "Sun", YiJingTrigram.DUI, YiJingTrigram.GEN),
            YiJingHexagram(42, "Yi", YiJingTrigram.ZHEN, YiJingTrigram.XUN),
            YiJingHexagram(43, "Guai", YiJingTrigram.QIAN, YiJingTrigram.DUI),
            YiJingHexagram(44, "Gou", YiJingTrigram.XUN, YiJingTrigram.QIAN),
            YiJingHexagram(45, "Cui", YiJingTrigram.KUN, YiJingTrigram.DUI),
            YiJingHexagram(46, "Sheng", YiJingTrigram.XUN, YiJingTrigram.KUN),
            YiJingHexagram(47, "Kun", YiJingTrigram.KAN, YiJingTrigram.DUI),
            YiJingHexagram(48, "Jing", YiJingTrigram.XUN, YiJingTrigram.KAN),
            YiJingHexagram(49, "Ge", YiJingTrigram.LI, YiJingTrigram.DUI),
            YiJingHexagram(50, "Ding", YiJingTrigram.XUN, YiJingTrigram.LI),
            YiJingHexagram(51, "Zhen", YiJingTrigram.ZHEN, YiJingTrigram.ZHEN),
            YiJingHexagram(52, "Gen", YiJingTrigram.GEN, YiJingTrigram.GEN),
            YiJingHexagram(53, "Jian", YiJingTrigram.GEN, YiJingTrigram.XUN),
            YiJingHexagram(54, "Gui Mei", YiJingTrigram.DUI, YiJingTrigram.ZHEN),
            YiJingHexagram(55, "Feng", YiJingTrigram.LI, YiJingTrigram.ZHEN),
            YiJingHexagram(56, "Lü", YiJingTrigram.GEN, YiJingTrigram.LI),
            YiJingHexagram(57, "Xun", YiJingTrigram.XUN, YiJingTrigram.XUN),
            YiJingHexagram(58, "Dui", YiJingTrigram.DUI, YiJingTrigram.DUI),
            YiJingHexagram(59, "Huan", YiJingTrigram.KAN, YiJingTrigram.XUN),
            YiJingHexagram(60, "Jie", YiJingTrigram.DUI, YiJingTrigram.KAN),
            YiJingHexagram(61, "Zhong Fu", YiJingTrigram.DUI, YiJingTrigram.XUN),
            YiJingHexagram(62, "Xiao Guo", YiJingTrigram.GEN, YiJingTrigram.ZHEN),
            YiJingHexagram(63, "Ji Ji", YiJingTrigram.LI, YiJingTrigram.KAN),
            YiJingHexagram(64, "Wei Ji", YiJingTrigram.KAN, YiJingTrigram.LI)
        )

        private val byNumber: Map<Int, YiJingHexagram> = ALL_HEXAGRAMS.associateBy { it.number }
        private val byId: Map<String, YiJingHexagram> = ALL_HEXAGRAMS.associateBy { it.id }
        private val byTrigrams: Map<Pair<YiJingTrigram, YiJingTrigram>, YiJingHexagram> =
            ALL_HEXAGRAMS.associateBy { it.lowerTrigram to it.upperTrigram }

        fun fromNumber(number: Int): YiJingHexagram? = byNumber[number]

        fun fromId(id: String): YiJingHexagram? = byId[id]

        fun fromTrigrams(lower: YiJingTrigram, upper: YiJingTrigram): YiJingHexagram =
            requireNotNull(byTrigrams[lower to upper]) {
                "Invalid trigram pair: $lower / $upper"
            }

        fun fromSixLines(linesBottomToTop: List<Boolean>): YiJingHexagram {
            require(linesBottomToTop.size == 6) {
                "Hexagram requires exactly 6 lines, got ${linesBottomToTop.size}."
            }
            val lower = YiJingTrigram.fromLines(
                linesBottomToTop[0],
                linesBottomToTop[1],
                linesBottomToTop[2]
            )
            val upper = YiJingTrigram.fromLines(
                linesBottomToTop[3],
                linesBottomToTop[4],
                linesBottomToTop[5]
            )
            return fromTrigrams(lower, upper)
        }
    }
}
