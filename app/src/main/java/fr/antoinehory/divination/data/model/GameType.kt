package fr.antoinehory.divination.data.model

import fr.antoinehory.divination.R

/**
 * Represents the different types of games available in the application.
 * Each game type corresponds to a distinct mini-game or divination method.
 */
enum class GameType {
    /** Represents the Coin Flip game. */
    COIN_FLIP,
    /** Represents the Dice Roll game. */
    DICE_ROLL,
    /** Represents the Rock Paper Scissors game. */
    ROCK_PAPER_SCISSORS,
    /** Represents the Magic 8-Ball game. */
    MAGIC_EIGHT_BALL,
    /** Represents the Viking Runes divination spread. */
    RUNES,
    /** Represents the Tarot de Marseille divination spread. */
    TAROT,
    /** Represents the Yi Jing (Book of Changes) 64-hexagram divination. */
    YIJING,
    /** Represents the Lithomancy stones & crystals divination. */
    LITHOMANCY,
    /** Represents the Charm Casting (Magpie Oracle) divination. */
    CHARM_CASTING,
    /** Represents the Conchyomancy (Cowries & Sea Shells) divination. */
    CONCHYOMANCY,
    /** Represents the Astragalomancy (Antique Knucklebones) divination. */
    ASTRAGALOMANCY,
    /** Represents the Kau Cim / Qiu Qian (Taoist Fortune Sticks + Jiaobei) divination. */
    KAU_CIM,
    /** Represents the Western Tropical Astrology module. */
    ASTROLOGY,
    /** Represents the Pythagorean Numerology module. */
    NUMEROLOGY
}

/**
 * Gets the string resource ID for the display name of this [GameType].
 * This can be used to show a localized title for the game screen.
 */
val GameType.displayNameResourceId: Int
    get() = when (this) {
        GameType.COIN_FLIP -> R.string.coin_flip_screen_title
        GameType.MAGIC_EIGHT_BALL -> R.string.magic_ball_screen_title
        GameType.DICE_ROLL -> R.string.dice_roll_screen_title
        GameType.ROCK_PAPER_SCISSORS -> R.string.rps_screen_title
        GameType.RUNES -> R.string.runes_screen_title
        GameType.TAROT -> R.string.tarot_screen_title
        GameType.YIJING -> R.string.yijing_screen_title
        GameType.LITHOMANCY -> R.string.lithomancy_screen_title
        GameType.CHARM_CASTING -> R.string.charm_casting_screen_title
        GameType.CONCHYOMANCY -> R.string.conchy_screen_title
        GameType.ASTRAGALOMANCY -> R.string.astragal_screen_title
        GameType.KAU_CIM -> R.string.kau_cim_screen_title
        GameType.ASTROLOGY -> R.string.astro_screen_title
        GameType.NUMEROLOGY -> R.string.num_screen_title
    }