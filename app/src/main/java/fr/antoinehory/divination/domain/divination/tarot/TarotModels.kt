package fr.antoinehory.divination.domain.divination.tarot

import fr.antoinehory.divination.domain.divination.model.OracleSymbol

/**
 * Element associated with Tarot suits and Major Arcana.
 * Pure Kotlin (zero `android.*` imports).
 */
enum class TarotElement {
    FIRE,
    WATER,
    AIR,
    EARTH
}

/**
 * Energetic polarity used for Tarot fluidity evaluation.
 */
enum class TarotPolarity {
    CONSTRUCTIVE,
    PAUSE_MYSTERY,
    CATALYST_CHALLENGE
}

/**
 * Five structural groups of the Tarot de Marseille deck.
 */
enum class TarotSuit(val element: TarotElement?) {
    MAJOR(null),
    BATONS(TarotElement.FIRE),
    COUPES(TarotElement.WATER),
    EPEES(TarotElement.AIR),
    DENIERS(TarotElement.EARTH)
}

/**
 * Deck scope selectable before starting a Tarot draw.
 */
enum class TarotDeckMode {
    MAJOR_22,
    FULL_78
}

/**
 * Configurable reading perspective for the 3-card Tarot spread.
 */
enum class TarotThreeLineVariant {
    CHRONOLOGICAL,
    ANALYTICAL
}

/**
 * Fourteen ranks for each of the four Minor Arcana suits (1–10 + 4 Court figures).
 */
enum class TarotRank(
    val value: Int,
    val shortLabel: String,
    val isCourt: Boolean = false
) {
    AS(1, "I"),
    DEUX(2, "II"),
    TROIS(3, "III"),
    QUATRE(4, "IIII"),
    CINQ(5, "V"),
    SIX(6, "VI"),
    SEPT(7, "VII"),
    HUIT(8, "VIII"),
    NEUF(9, "VIIII"),
    DIX(10, "X"),
    VALET(11, "V", isCourt = true),
    CAVALIER(12, "C", isCourt = true),
    REINE(13, "R+", isCourt = true),
    ROI(14, "R", isCourt = true)
}

/**
 * Traditional 22 Major Arcana of the Tarot de Marseille (Conver / Marteau).
 * Follows French Marseille ordering strictly: VIII = La Justice, XI = La Force,
 * XIII = L'Arcane sans nom, and Le Mat unnumbered (theosophical value = 22).
 */
enum class TarotMajorArcana(
    val number: Int,
    val romanNumeral: String,
    val element: TarotElement,
    val polarity: TarotPolarity
) {
    LE_BATELEUR(1, "I", TarotElement.AIR, TarotPolarity.CONSTRUCTIVE),
    LA_PAPESSE(2, "II", TarotElement.WATER, TarotPolarity.PAUSE_MYSTERY),
    LIMPERATRICE(3, "III", TarotElement.AIR, TarotPolarity.CONSTRUCTIVE),
    LEMPEREUR(4, "IIII", TarotElement.EARTH, TarotPolarity.CONSTRUCTIVE),
    LE_PAPE(5, "V", TarotElement.AIR, TarotPolarity.CONSTRUCTIVE),
    LAMOUREUX(6, "VI", TarotElement.AIR, TarotPolarity.PAUSE_MYSTERY),
    LE_CHARIOT(7, "VII", TarotElement.FIRE, TarotPolarity.CONSTRUCTIVE),
    LA_JUSTICE(8, "VIII", TarotElement.AIR, TarotPolarity.CONSTRUCTIVE),
    LHERMITE(9, "VIIII", TarotElement.EARTH, TarotPolarity.PAUSE_MYSTERY),
    LA_ROUE_DE_FORTUNE(10, "X", TarotElement.FIRE, TarotPolarity.CONSTRUCTIVE),
    LA_FORCE(11, "XI", TarotElement.FIRE, TarotPolarity.CONSTRUCTIVE),
    LE_PENDU(12, "XII", TarotElement.WATER, TarotPolarity.PAUSE_MYSTERY),
    ARCANE_XIII(13, "XIII", TarotElement.EARTH, TarotPolarity.CATALYST_CHALLENGE),
    TEMPERANCE(14, "XIIII", TarotElement.WATER, TarotPolarity.CONSTRUCTIVE),
    LE_DIABLE(15, "XV", TarotElement.FIRE, TarotPolarity.CATALYST_CHALLENGE),
    LA_MAISON_DIEU(16, "XVI", TarotElement.FIRE, TarotPolarity.CATALYST_CHALLENGE),
    LETOILE(17, "XVII", TarotElement.AIR, TarotPolarity.CONSTRUCTIVE),
    LA_LUNE(18, "XVIII", TarotElement.WATER, TarotPolarity.PAUSE_MYSTERY),
    LE_SOLEIL(19, "XVIIII", TarotElement.FIRE, TarotPolarity.CONSTRUCTIVE),
    LE_JUGEMENT(20, "XX", TarotElement.AIR, TarotPolarity.CONSTRUCTIVE),
    LE_MONDE(21, "XXI", TarotElement.EARTH, TarotPolarity.CONSTRUCTIVE),
    LE_MAT(22, "—", TarotElement.AIR, TarotPolarity.CONSTRUCTIVE);

    companion object {
        fun fromNumber(number: Int): TarotMajorArcana? = entries.firstOrNull { it.number == number }
    }
}

/**
 * Complete Tarot de Marseille card abstraction (78 asymmetric cards: 22 Major + 56 Minor).
 * Implements [OracleSymbol] for direct reuse in the modular Oracle Engine.
 */
sealed interface TarotCard : OracleSymbol {
    val suit: TarotSuit
    val element: TarotElement
    val polarity: TarotPolarity
    val theosophicalValue: Int
    val isMajor: Boolean

    override val canBeReversed: Boolean
        get() = true

    override val groupKey: String
        get() = suit.name

    data class Major(val arcana: TarotMajorArcana) : TarotCard {
        override val id: String = arcana.name
        override val order: Int = arcana.number
        override val suit: TarotSuit = TarotSuit.MAJOR
        override val element: TarotElement = arcana.element
        override val polarity: TarotPolarity = arcana.polarity
        override val theosophicalValue: Int = arcana.number
        override val isMajor: Boolean = true
    }

    data class Minor(
        override val suit: TarotSuit,
        val rank: TarotRank
    ) : TarotCard {
        init {
            require(suit != TarotSuit.MAJOR) { "Minor TarotCard cannot have MAJOR suit." }
        }

        override val id: String = "${suit.name}_${rank.name}"
        override val order: Int = 22 + ((suit.ordinal - 1) * 14) + rank.value
        override val element: TarotElement = requireNotNull(suit.element)
        override val polarity: TarotPolarity = when {
            suit == TarotSuit.EPEES && (rank == TarotRank.CINQ || rank == TarotRank.DIX) ->
                TarotPolarity.CATALYST_CHALLENGE
            rank == TarotRank.CINQ || rank == TarotRank.DIX ->
                TarotPolarity.PAUSE_MYSTERY
            rank == TarotRank.QUATRE || rank == TarotRank.NEUF ->
                TarotPolarity.PAUSE_MYSTERY
            else -> TarotPolarity.CONSTRUCTIVE
        }
        override val theosophicalValue: Int = rank.value
        override val isMajor: Boolean = false
    }

    companion object {
        val MAJOR_DECK: List<Major> = TarotMajorArcana.entries.map { Major(it) }

        val MINOR_SUITS: List<TarotSuit> = listOf(
            TarotSuit.BATONS,
            TarotSuit.COUPES,
            TarotSuit.EPEES,
            TarotSuit.DENIERS
        )

        val MINOR_DECK: List<Minor> = MINOR_SUITS.flatMap { suit ->
            TarotRank.entries.map { rank -> Minor(suit, rank) }
        }

        val FULL_DECK: List<TarotCard> = MAJOR_DECK + MINOR_DECK

        private val byId: Map<String, TarotCard> = FULL_DECK.associateBy { it.id }

        fun fromId(id: String): TarotCard? = byId[id]

        fun deckFor(mode: TarotDeckMode): List<TarotCard> = when (mode) {
            TarotDeckMode.MAJOR_22 -> MAJOR_DECK
            TarotDeckMode.FULL_78 -> FULL_DECK
        }
    }
}
