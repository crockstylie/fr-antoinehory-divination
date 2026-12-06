package fr.antoinehory.divination.ui.divination.tarot

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import fr.antoinehory.divination.R
import fr.antoinehory.divination.domain.divination.model.FluidityLevel
import fr.antoinehory.divination.domain.divination.tarot.TarotCard
import fr.antoinehory.divination.domain.divination.tarot.TarotMajorArcana
import fr.antoinehory.divination.domain.divination.tarot.TarotRank
import fr.antoinehory.divination.domain.divination.tarot.TarotSpreadType
import fr.antoinehory.divination.domain.divination.tarot.TarotSuit
import fr.antoinehory.divination.domain.divination.tarot.TarotThreeLineVariant
import fr.antoinehory.divination.ui.common.StringProvider

@get:DrawableRes
val TarotMajorArcana.drawableRes: Int
    get() = when (this) {
        TarotMajorArcana.LE_BATELEUR -> R.drawable.ic_tarot_maj_01_bateleur
        TarotMajorArcana.LA_PAPESSE -> R.drawable.ic_tarot_maj_02_papesse
        TarotMajorArcana.LIMPERATRICE -> R.drawable.ic_tarot_maj_03_imperatrice
        TarotMajorArcana.LEMPEREUR -> R.drawable.ic_tarot_maj_04_empereur
        TarotMajorArcana.LE_PAPE -> R.drawable.ic_tarot_maj_05_pape
        TarotMajorArcana.LAMOUREUX -> R.drawable.ic_tarot_maj_06_amoureux
        TarotMajorArcana.LE_CHARIOT -> R.drawable.ic_tarot_maj_07_chariot
        TarotMajorArcana.LA_JUSTICE -> R.drawable.ic_tarot_maj_08_justice
        TarotMajorArcana.LHERMITE -> R.drawable.ic_tarot_maj_09_hermite
        TarotMajorArcana.LA_ROUE_DE_FORTUNE -> R.drawable.ic_tarot_maj_10_roue
        TarotMajorArcana.LA_FORCE -> R.drawable.ic_tarot_maj_11_force
        TarotMajorArcana.LE_PENDU -> R.drawable.ic_tarot_maj_12_pendu
        TarotMajorArcana.ARCANE_XIII -> R.drawable.ic_tarot_maj_13_arcane_xiii
        TarotMajorArcana.TEMPERANCE -> R.drawable.ic_tarot_maj_14_temperance
        TarotMajorArcana.LE_DIABLE -> R.drawable.ic_tarot_maj_15_diable
        TarotMajorArcana.LA_MAISON_DIEU -> R.drawable.ic_tarot_maj_16_maison_dieu
        TarotMajorArcana.LETOILE -> R.drawable.ic_tarot_maj_17_etoile
        TarotMajorArcana.LA_LUNE -> R.drawable.ic_tarot_maj_18_lune
        TarotMajorArcana.LE_SOLEIL -> R.drawable.ic_tarot_maj_19_soleil
        TarotMajorArcana.LE_JUGEMENT -> R.drawable.ic_tarot_maj_20_jugement
        TarotMajorArcana.LE_MONDE -> R.drawable.ic_tarot_maj_21_monde
        TarotMajorArcana.LE_MAT -> R.drawable.ic_tarot_maj_00_mat
    }

@get:StringRes
val TarotMajorArcana.nameRes: Int
    get() = when (this) {
        TarotMajorArcana.LE_BATELEUR -> R.string.tarot_maj_le_bateleur_name
        TarotMajorArcana.LA_PAPESSE -> R.string.tarot_maj_la_papesse_name
        TarotMajorArcana.LIMPERATRICE -> R.string.tarot_maj_limperatrice_name
        TarotMajorArcana.LEMPEREUR -> R.string.tarot_maj_lempereur_name
        TarotMajorArcana.LE_PAPE -> R.string.tarot_maj_le_pape_name
        TarotMajorArcana.LAMOUREUX -> R.string.tarot_maj_lamoureux_name
        TarotMajorArcana.LE_CHARIOT -> R.string.tarot_maj_le_chariot_name
        TarotMajorArcana.LA_JUSTICE -> R.string.tarot_maj_la_justice_name
        TarotMajorArcana.LHERMITE -> R.string.tarot_maj_lhermite_name
        TarotMajorArcana.LA_ROUE_DE_FORTUNE -> R.string.tarot_maj_la_roue_de_fortune_name
        TarotMajorArcana.LA_FORCE -> R.string.tarot_maj_la_force_name
        TarotMajorArcana.LE_PENDU -> R.string.tarot_maj_le_pendu_name
        TarotMajorArcana.ARCANE_XIII -> R.string.tarot_maj_arcane_xiii_name
        TarotMajorArcana.TEMPERANCE -> R.string.tarot_maj_temperance_name
        TarotMajorArcana.LE_DIABLE -> R.string.tarot_maj_le_diable_name
        TarotMajorArcana.LA_MAISON_DIEU -> R.string.tarot_maj_la_maison_dieu_name
        TarotMajorArcana.LETOILE -> R.string.tarot_maj_letoile_name
        TarotMajorArcana.LA_LUNE -> R.string.tarot_maj_la_lune_name
        TarotMajorArcana.LE_SOLEIL -> R.string.tarot_maj_le_soleil_name
        TarotMajorArcana.LE_JUGEMENT -> R.string.tarot_maj_le_jugement_name
        TarotMajorArcana.LE_MONDE -> R.string.tarot_maj_le_monde_name
        TarotMajorArcana.LE_MAT -> R.string.tarot_maj_le_mat_name
    }

@get:StringRes
val TarotMajorArcana.literalRes: Int
    get() = when (this) {
        TarotMajorArcana.LE_BATELEUR -> R.string.tarot_maj_le_bateleur_literal
        TarotMajorArcana.LA_PAPESSE -> R.string.tarot_maj_la_papesse_literal
        TarotMajorArcana.LIMPERATRICE -> R.string.tarot_maj_limperatrice_literal
        TarotMajorArcana.LEMPEREUR -> R.string.tarot_maj_lempereur_literal
        TarotMajorArcana.LE_PAPE -> R.string.tarot_maj_le_pape_literal
        TarotMajorArcana.LAMOUREUX -> R.string.tarot_maj_lamoureux_literal
        TarotMajorArcana.LE_CHARIOT -> R.string.tarot_maj_le_chariot_literal
        TarotMajorArcana.LA_JUSTICE -> R.string.tarot_maj_la_justice_literal
        TarotMajorArcana.LHERMITE -> R.string.tarot_maj_lhermite_literal
        TarotMajorArcana.LA_ROUE_DE_FORTUNE -> R.string.tarot_maj_la_roue_de_fortune_literal
        TarotMajorArcana.LA_FORCE -> R.string.tarot_maj_la_force_literal
        TarotMajorArcana.LE_PENDU -> R.string.tarot_maj_le_pendu_literal
        TarotMajorArcana.ARCANE_XIII -> R.string.tarot_maj_arcane_xiii_literal
        TarotMajorArcana.TEMPERANCE -> R.string.tarot_maj_temperance_literal
        TarotMajorArcana.LE_DIABLE -> R.string.tarot_maj_le_diable_literal
        TarotMajorArcana.LA_MAISON_DIEU -> R.string.tarot_maj_la_maison_dieu_literal
        TarotMajorArcana.LETOILE -> R.string.tarot_maj_letoile_literal
        TarotMajorArcana.LA_LUNE -> R.string.tarot_maj_la_lune_literal
        TarotMajorArcana.LE_SOLEIL -> R.string.tarot_maj_le_soleil_literal
        TarotMajorArcana.LE_JUGEMENT -> R.string.tarot_maj_le_jugement_literal
        TarotMajorArcana.LE_MONDE -> R.string.tarot_maj_le_monde_literal
        TarotMajorArcana.LE_MAT -> R.string.tarot_maj_le_mat_literal
    }

@get:StringRes
val TarotMajorArcana.keywordsRes: Int
    get() = when (this) {
        TarotMajorArcana.LE_BATELEUR -> R.string.tarot_maj_le_bateleur_keywords
        TarotMajorArcana.LA_PAPESSE -> R.string.tarot_maj_la_papesse_keywords
        TarotMajorArcana.LIMPERATRICE -> R.string.tarot_maj_limperatrice_keywords
        TarotMajorArcana.LEMPEREUR -> R.string.tarot_maj_lempereur_keywords
        TarotMajorArcana.LE_PAPE -> R.string.tarot_maj_le_pape_keywords
        TarotMajorArcana.LAMOUREUX -> R.string.tarot_maj_lamoureux_keywords
        TarotMajorArcana.LE_CHARIOT -> R.string.tarot_maj_le_chariot_keywords
        TarotMajorArcana.LA_JUSTICE -> R.string.tarot_maj_la_justice_keywords
        TarotMajorArcana.LHERMITE -> R.string.tarot_maj_lhermite_keywords
        TarotMajorArcana.LA_ROUE_DE_FORTUNE -> R.string.tarot_maj_la_roue_de_fortune_keywords
        TarotMajorArcana.LA_FORCE -> R.string.tarot_maj_la_force_keywords
        TarotMajorArcana.LE_PENDU -> R.string.tarot_maj_le_pendu_keywords
        TarotMajorArcana.ARCANE_XIII -> R.string.tarot_maj_arcane_xiii_keywords
        TarotMajorArcana.TEMPERANCE -> R.string.tarot_maj_temperance_keywords
        TarotMajorArcana.LE_DIABLE -> R.string.tarot_maj_le_diable_keywords
        TarotMajorArcana.LA_MAISON_DIEU -> R.string.tarot_maj_la_maison_dieu_keywords
        TarotMajorArcana.LETOILE -> R.string.tarot_maj_letoile_keywords
        TarotMajorArcana.LA_LUNE -> R.string.tarot_maj_la_lune_keywords
        TarotMajorArcana.LE_SOLEIL -> R.string.tarot_maj_le_soleil_keywords
        TarotMajorArcana.LE_JUGEMENT -> R.string.tarot_maj_le_jugement_keywords
        TarotMajorArcana.LE_MONDE -> R.string.tarot_maj_le_monde_keywords
        TarotMajorArcana.LE_MAT -> R.string.tarot_maj_le_mat_keywords
    }

@get:StringRes
val TarotMajorArcana.uprightRes: Int
    get() = when (this) {
        TarotMajorArcana.LE_BATELEUR -> R.string.tarot_maj_le_bateleur_upright
        TarotMajorArcana.LA_PAPESSE -> R.string.tarot_maj_la_papesse_upright
        TarotMajorArcana.LIMPERATRICE -> R.string.tarot_maj_limperatrice_upright
        TarotMajorArcana.LEMPEREUR -> R.string.tarot_maj_lempereur_upright
        TarotMajorArcana.LE_PAPE -> R.string.tarot_maj_le_pape_upright
        TarotMajorArcana.LAMOUREUX -> R.string.tarot_maj_lamoureux_upright
        TarotMajorArcana.LE_CHARIOT -> R.string.tarot_maj_le_chariot_upright
        TarotMajorArcana.LA_JUSTICE -> R.string.tarot_maj_la_justice_upright
        TarotMajorArcana.LHERMITE -> R.string.tarot_maj_lhermite_upright
        TarotMajorArcana.LA_ROUE_DE_FORTUNE -> R.string.tarot_maj_la_roue_de_fortune_upright
        TarotMajorArcana.LA_FORCE -> R.string.tarot_maj_la_force_upright
        TarotMajorArcana.LE_PENDU -> R.string.tarot_maj_le_pendu_upright
        TarotMajorArcana.ARCANE_XIII -> R.string.tarot_maj_arcane_xiii_upright
        TarotMajorArcana.TEMPERANCE -> R.string.tarot_maj_temperance_upright
        TarotMajorArcana.LE_DIABLE -> R.string.tarot_maj_le_diable_upright
        TarotMajorArcana.LA_MAISON_DIEU -> R.string.tarot_maj_la_maison_dieu_upright
        TarotMajorArcana.LETOILE -> R.string.tarot_maj_letoile_upright
        TarotMajorArcana.LA_LUNE -> R.string.tarot_maj_la_lune_upright
        TarotMajorArcana.LE_SOLEIL -> R.string.tarot_maj_le_soleil_upright
        TarotMajorArcana.LE_JUGEMENT -> R.string.tarot_maj_le_jugement_upright
        TarotMajorArcana.LE_MONDE -> R.string.tarot_maj_le_monde_upright
        TarotMajorArcana.LE_MAT -> R.string.tarot_maj_le_mat_upright
    }

@get:StringRes
val TarotMajorArcana.reversedRes: Int
    get() = when (this) {
        TarotMajorArcana.LE_BATELEUR -> R.string.tarot_maj_le_bateleur_reversed
        TarotMajorArcana.LA_PAPESSE -> R.string.tarot_maj_la_papesse_reversed
        TarotMajorArcana.LIMPERATRICE -> R.string.tarot_maj_limperatrice_reversed
        TarotMajorArcana.LEMPEREUR -> R.string.tarot_maj_lempereur_reversed
        TarotMajorArcana.LE_PAPE -> R.string.tarot_maj_le_pape_reversed
        TarotMajorArcana.LAMOUREUX -> R.string.tarot_maj_lamoureux_reversed
        TarotMajorArcana.LE_CHARIOT -> R.string.tarot_maj_le_chariot_reversed
        TarotMajorArcana.LA_JUSTICE -> R.string.tarot_maj_la_justice_reversed
        TarotMajorArcana.LHERMITE -> R.string.tarot_maj_lhermite_reversed
        TarotMajorArcana.LA_ROUE_DE_FORTUNE -> R.string.tarot_maj_la_roue_de_fortune_reversed
        TarotMajorArcana.LA_FORCE -> R.string.tarot_maj_la_force_reversed
        TarotMajorArcana.LE_PENDU -> R.string.tarot_maj_le_pendu_reversed
        TarotMajorArcana.ARCANE_XIII -> R.string.tarot_maj_arcane_xiii_reversed
        TarotMajorArcana.TEMPERANCE -> R.string.tarot_maj_temperance_reversed
        TarotMajorArcana.LE_DIABLE -> R.string.tarot_maj_le_diable_reversed
        TarotMajorArcana.LA_MAISON_DIEU -> R.string.tarot_maj_la_maison_dieu_reversed
        TarotMajorArcana.LETOILE -> R.string.tarot_maj_letoile_reversed
        TarotMajorArcana.LA_LUNE -> R.string.tarot_maj_la_lune_reversed
        TarotMajorArcana.LE_SOLEIL -> R.string.tarot_maj_le_soleil_reversed
        TarotMajorArcana.LE_JUGEMENT -> R.string.tarot_maj_le_jugement_reversed
        TarotMajorArcana.LE_MONDE -> R.string.tarot_maj_le_monde_reversed
        TarotMajorArcana.LE_MAT -> R.string.tarot_maj_le_mat_reversed
    }

@get:DrawableRes
val TarotSuit.drawableRes: Int
    get() = when (this) {
        TarotSuit.MAJOR -> R.drawable.ic_tarot_menu
        TarotSuit.BATONS -> R.drawable.ic_tarot_suit_baton
        TarotSuit.COUPES -> R.drawable.ic_tarot_suit_coupe
        TarotSuit.EPEES -> R.drawable.ic_tarot_suit_epee
        TarotSuit.DENIERS -> R.drawable.ic_tarot_suit_denier
    }

@get:StringRes
val TarotSuit.nameRes: Int
    get() = when (this) {
        TarotSuit.MAJOR -> R.string.codex_tarot_cat_major
        TarotSuit.BATONS -> R.string.tarot_suit_batons_name
        TarotSuit.COUPES -> R.string.tarot_suit_coupes_name
        TarotSuit.EPEES -> R.string.tarot_suit_epees_name
        TarotSuit.DENIERS -> R.string.tarot_suit_deniers_name
    }

@get:StringRes
val TarotSuit.literalRes: Int
    get() = when (this) {
        TarotSuit.MAJOR -> R.string.codex_tarot_cat_major
        TarotSuit.BATONS -> R.string.tarot_suit_batons_literal
        TarotSuit.COUPES -> R.string.tarot_suit_coupes_literal
        TarotSuit.EPEES -> R.string.tarot_suit_epees_literal
        TarotSuit.DENIERS -> R.string.tarot_suit_deniers_literal
    }

@get:StringRes
val TarotRank.nameRes: Int
    get() = when (this) {
        TarotRank.AS -> R.string.tarot_rank_as_name
        TarotRank.DEUX -> R.string.tarot_rank_deux_name
        TarotRank.TROIS -> R.string.tarot_rank_trois_name
        TarotRank.QUATRE -> R.string.tarot_rank_quatre_name
        TarotRank.CINQ -> R.string.tarot_rank_cinq_name
        TarotRank.SIX -> R.string.tarot_rank_six_name
        TarotRank.SEPT -> R.string.tarot_rank_sept_name
        TarotRank.HUIT -> R.string.tarot_rank_huit_name
        TarotRank.NEUF -> R.string.tarot_rank_neuf_name
        TarotRank.DIX -> R.string.tarot_rank_dix_name
        TarotRank.VALET -> R.string.tarot_rank_valet_name
        TarotRank.CAVALIER -> R.string.tarot_rank_cavalier_name
        TarotRank.REINE -> R.string.tarot_rank_reine_name
        TarotRank.ROI -> R.string.tarot_rank_roi_name
    }

@get:StringRes
val TarotRank.keywordsRes: Int
    get() = when (this) {
        TarotRank.AS -> R.string.tarot_rank_as_keywords
        TarotRank.DEUX -> R.string.tarot_rank_deux_keywords
        TarotRank.TROIS -> R.string.tarot_rank_trois_keywords
        TarotRank.QUATRE -> R.string.tarot_rank_quatre_keywords
        TarotRank.CINQ -> R.string.tarot_rank_cinq_keywords
        TarotRank.SIX -> R.string.tarot_rank_six_keywords
        TarotRank.SEPT -> R.string.tarot_rank_sept_keywords
        TarotRank.HUIT -> R.string.tarot_rank_huit_keywords
        TarotRank.NEUF -> R.string.tarot_rank_neuf_keywords
        TarotRank.DIX -> R.string.tarot_rank_dix_keywords
        TarotRank.VALET -> R.string.tarot_rank_valet_keywords
        TarotRank.CAVALIER -> R.string.tarot_rank_cavalier_keywords
        TarotRank.REINE -> R.string.tarot_rank_reine_keywords
        TarotRank.ROI -> R.string.tarot_rank_roi_keywords
    }

@get:StringRes
val TarotRank.uprightRes: Int
    get() = when (this) {
        TarotRank.AS -> R.string.tarot_rank_as_upright
        TarotRank.DEUX -> R.string.tarot_rank_deux_upright
        TarotRank.TROIS -> R.string.tarot_rank_trois_upright
        TarotRank.QUATRE -> R.string.tarot_rank_quatre_upright
        TarotRank.CINQ -> R.string.tarot_rank_cinq_upright
        TarotRank.SIX -> R.string.tarot_rank_six_upright
        TarotRank.SEPT -> R.string.tarot_rank_sept_upright
        TarotRank.HUIT -> R.string.tarot_rank_huit_upright
        TarotRank.NEUF -> R.string.tarot_rank_neuf_upright
        TarotRank.DIX -> R.string.tarot_rank_dix_upright
        TarotRank.VALET -> R.string.tarot_rank_valet_upright
        TarotRank.CAVALIER -> R.string.tarot_rank_cavalier_upright
        TarotRank.REINE -> R.string.tarot_rank_reine_upright
        TarotRank.ROI -> R.string.tarot_rank_roi_upright
    }

@get:StringRes
val TarotRank.reversedRes: Int
    get() = when (this) {
        TarotRank.AS -> R.string.tarot_rank_as_reversed
        TarotRank.DEUX -> R.string.tarot_rank_deux_reversed
        TarotRank.TROIS -> R.string.tarot_rank_trois_reversed
        TarotRank.QUATRE -> R.string.tarot_rank_quatre_reversed
        TarotRank.CINQ -> R.string.tarot_rank_cinq_reversed
        TarotRank.SIX -> R.string.tarot_rank_six_reversed
        TarotRank.SEPT -> R.string.tarot_rank_sept_reversed
        TarotRank.HUIT -> R.string.tarot_rank_huit_reversed
        TarotRank.NEUF -> R.string.tarot_rank_neuf_reversed
        TarotRank.DIX -> R.string.tarot_rank_dix_reversed
        TarotRank.VALET -> R.string.tarot_rank_valet_reversed
        TarotRank.CAVALIER -> R.string.tarot_rank_cavalier_reversed
        TarotRank.REINE -> R.string.tarot_rank_reine_reversed
        TarotRank.ROI -> R.string.tarot_rank_roi_reversed
    }

@get:DrawableRes
val TarotCard.drawableRes: Int
    get() = when (this) {
        is TarotCard.Major -> arcana.drawableRes
        is TarotCard.Minor -> suit.drawableRes
    }

@get:StringRes
val TarotCard.literalRes: Int
    get() = when (this) {
        is TarotCard.Major -> arcana.literalRes
        is TarotCard.Minor -> suit.literalRes
    }

@get:StringRes
val TarotCard.keywordsRes: Int
    get() = when (this) {
        is TarotCard.Major -> arcana.keywordsRes
        is TarotCard.Minor -> rank.keywordsRes
    }

@get:StringRes
val TarotCard.uprightRes: Int
    get() = when (this) {
        is TarotCard.Major -> arcana.uprightRes
        is TarotCard.Minor -> rank.uprightRes
    }

@get:StringRes
val TarotCard.reversedRes: Int
    get() = when (this) {
        is TarotCard.Major -> arcana.reversedRes
        is TarotCard.Minor -> rank.reversedRes
    }

@Composable
fun TarotCard.localizedName(): String = when (this) {
    is TarotCard.Major -> stringResource(id = arcana.nameRes)
    is TarotCard.Minor -> stringResource(
        id = R.string.tarot_minor_card_name_fmt,
        stringResource(id = rank.nameRes),
        stringResource(id = suit.nameRes)
    )
}

fun TarotCard.localizedName(stringProvider: StringProvider): String = when (this) {
    is TarotCard.Major -> stringProvider.getString(arcana.nameRes)
    is TarotCard.Minor -> stringProvider.getString(
        R.string.tarot_minor_card_name_fmt,
        stringProvider.getString(rank.nameRes),
        stringProvider.getString(suit.nameRes)
    )
}

@get:StringRes
val TarotSpreadType.titleRes: Int
    get() = when (this) {
        TarotSpreadType.DAILY_ONE -> R.string.tarot_spread_daily_title
        TarotSpreadType.THREE_LINE -> R.string.tarot_spread_three_title
        TarotSpreadType.CROSS_FIVE -> R.string.tarot_spread_cross_title
        TarotSpreadType.CELTIC_CROSS_10 -> R.string.tarot_spread_celtic_title
        TarotSpreadType.ASTRO_WHEEL_12 -> R.string.tarot_spread_astro_title
    }

@get:StringRes
val TarotSpreadType.levelRes: Int
    get() = when (this) {
        TarotSpreadType.DAILY_ONE -> R.string.tarot_spread_daily_level
        TarotSpreadType.THREE_LINE -> R.string.tarot_spread_three_level
        TarotSpreadType.CROSS_FIVE -> R.string.tarot_spread_cross_level
        TarotSpreadType.CELTIC_CROSS_10 -> R.string.tarot_spread_celtic_level
        TarotSpreadType.ASTRO_WHEEL_12 -> R.string.tarot_spread_astro_level
    }

@get:StringRes
val TarotSpreadType.descriptionRes: Int
    get() = when (this) {
        TarotSpreadType.DAILY_ONE -> R.string.tarot_spread_daily_desc
        TarotSpreadType.THREE_LINE -> R.string.tarot_spread_three_desc
        TarotSpreadType.CROSS_FIVE -> R.string.tarot_spread_cross_desc
        TarotSpreadType.CELTIC_CROSS_10 -> R.string.tarot_spread_celtic_desc
        TarotSpreadType.ASTRO_WHEEL_12 -> R.string.tarot_spread_astro_desc
    }

@StringRes
fun TarotSpreadType.intentionRes(threeLineVariant: TarotThreeLineVariant): Int =
    tarotIntentionRes(intentionPromptResKeyFor(threeLineVariant))

@StringRes
fun tarotIntentionRes(key: String): Int = when (key) {
    "tarot_intention_daily" -> R.string.tarot_intention_daily
    "tarot_intention_three_chrono" -> R.string.tarot_intention_three_chrono
    "tarot_intention_three_analytical" -> R.string.tarot_intention_three_analytical
    "tarot_intention_cross" -> R.string.tarot_intention_cross
    "tarot_intention_celtic" -> R.string.tarot_intention_celtic
    "tarot_intention_astro" -> R.string.tarot_intention_astro
    else -> R.string.tarot_intention_daily
}

@StringRes
fun tarotSlotTitleRes(key: String): Int = when (key) {
    "tarot_slot_daily_title" -> R.string.tarot_slot_daily_title
    "tarot_slot_three_past_title" -> R.string.tarot_slot_three_past_title
    "tarot_slot_three_present_title" -> R.string.tarot_slot_three_present_title
    "tarot_slot_three_future_title" -> R.string.tarot_slot_three_future_title
    "tarot_slot_three_situation_title" -> R.string.tarot_slot_three_situation_title
    "tarot_slot_three_obstacle_title" -> R.string.tarot_slot_three_obstacle_title
    "tarot_slot_three_advice_title" -> R.string.tarot_slot_three_advice_title
    "tarot_slot_cross_pro_title" -> R.string.tarot_slot_cross_pro_title
    "tarot_slot_cross_con_title" -> R.string.tarot_slot_cross_con_title
    "tarot_slot_cross_judge_title" -> R.string.tarot_slot_cross_judge_title
    "tarot_slot_cross_outcome_title" -> R.string.tarot_slot_cross_outcome_title
    "tarot_slot_cross_synthesis_title" -> R.string.tarot_slot_cross_synthesis_title
    "tarot_slot_celtic_1_title" -> R.string.tarot_slot_celtic_1_title
    "tarot_slot_celtic_2_title" -> R.string.tarot_slot_celtic_2_title
    "tarot_slot_celtic_3_title" -> R.string.tarot_slot_celtic_3_title
    "tarot_slot_celtic_4_title" -> R.string.tarot_slot_celtic_4_title
    "tarot_slot_celtic_5_title" -> R.string.tarot_slot_celtic_5_title
    "tarot_slot_celtic_6_title" -> R.string.tarot_slot_celtic_6_title
    "tarot_slot_celtic_7_title" -> R.string.tarot_slot_celtic_7_title
    "tarot_slot_celtic_8_title" -> R.string.tarot_slot_celtic_8_title
    "tarot_slot_celtic_9_title" -> R.string.tarot_slot_celtic_9_title
    "tarot_slot_celtic_10_title" -> R.string.tarot_slot_celtic_10_title
    "tarot_slot_astro_1_title" -> R.string.tarot_slot_astro_1_title
    "tarot_slot_astro_2_title" -> R.string.tarot_slot_astro_2_title
    "tarot_slot_astro_3_title" -> R.string.tarot_slot_astro_3_title
    "tarot_slot_astro_4_title" -> R.string.tarot_slot_astro_4_title
    "tarot_slot_astro_5_title" -> R.string.tarot_slot_astro_5_title
    "tarot_slot_astro_6_title" -> R.string.tarot_slot_astro_6_title
    "tarot_slot_astro_7_title" -> R.string.tarot_slot_astro_7_title
    "tarot_slot_astro_8_title" -> R.string.tarot_slot_astro_8_title
    "tarot_slot_astro_9_title" -> R.string.tarot_slot_astro_9_title
    "tarot_slot_astro_10_title" -> R.string.tarot_slot_astro_10_title
    "tarot_slot_astro_11_title" -> R.string.tarot_slot_astro_11_title
    "tarot_slot_astro_12_title" -> R.string.tarot_slot_astro_12_title
    else -> R.string.tarot_slot_daily_title
}

@StringRes
fun tarotSlotDescriptionRes(key: String): Int = when (key) {
    "tarot_slot_daily_desc" -> R.string.tarot_slot_daily_desc
    "tarot_slot_three_past_desc" -> R.string.tarot_slot_three_past_desc
    "tarot_slot_three_present_desc" -> R.string.tarot_slot_three_present_desc
    "tarot_slot_three_future_desc" -> R.string.tarot_slot_three_future_desc
    "tarot_slot_three_situation_desc" -> R.string.tarot_slot_three_situation_desc
    "tarot_slot_three_obstacle_desc" -> R.string.tarot_slot_three_obstacle_desc
    "tarot_slot_three_advice_desc" -> R.string.tarot_slot_three_advice_desc
    "tarot_slot_cross_pro_desc" -> R.string.tarot_slot_cross_pro_desc
    "tarot_slot_cross_con_desc" -> R.string.tarot_slot_cross_con_desc
    "tarot_slot_cross_judge_desc" -> R.string.tarot_slot_cross_judge_desc
    "tarot_slot_cross_outcome_desc" -> R.string.tarot_slot_cross_outcome_desc
    "tarot_slot_cross_synthesis_desc" -> R.string.tarot_slot_cross_synthesis_desc
    "tarot_slot_celtic_1_desc" -> R.string.tarot_slot_celtic_1_desc
    "tarot_slot_celtic_2_desc" -> R.string.tarot_slot_celtic_2_desc
    "tarot_slot_celtic_3_desc" -> R.string.tarot_slot_celtic_3_desc
    "tarot_slot_celtic_4_desc" -> R.string.tarot_slot_celtic_4_desc
    "tarot_slot_celtic_5_desc" -> R.string.tarot_slot_celtic_5_desc
    "tarot_slot_celtic_6_desc" -> R.string.tarot_slot_celtic_6_desc
    "tarot_slot_celtic_7_desc" -> R.string.tarot_slot_celtic_7_desc
    "tarot_slot_celtic_8_desc" -> R.string.tarot_slot_celtic_8_desc
    "tarot_slot_celtic_9_desc" -> R.string.tarot_slot_celtic_9_desc
    "tarot_slot_celtic_10_desc" -> R.string.tarot_slot_celtic_10_desc
    "tarot_slot_astro_1_desc" -> R.string.tarot_slot_astro_1_desc
    "tarot_slot_astro_2_desc" -> R.string.tarot_slot_astro_2_desc
    "tarot_slot_astro_3_desc" -> R.string.tarot_slot_astro_3_desc
    "tarot_slot_astro_4_desc" -> R.string.tarot_slot_astro_4_desc
    "tarot_slot_astro_5_desc" -> R.string.tarot_slot_astro_5_desc
    "tarot_slot_astro_6_desc" -> R.string.tarot_slot_astro_6_desc
    "tarot_slot_astro_7_desc" -> R.string.tarot_slot_astro_7_desc
    "tarot_slot_astro_8_desc" -> R.string.tarot_slot_astro_8_desc
    "tarot_slot_astro_9_desc" -> R.string.tarot_slot_astro_9_desc
    "tarot_slot_astro_10_desc" -> R.string.tarot_slot_astro_10_desc
    "tarot_slot_astro_11_desc" -> R.string.tarot_slot_astro_11_desc
    "tarot_slot_astro_12_desc" -> R.string.tarot_slot_astro_12_desc
    else -> R.string.tarot_slot_daily_desc
}

@StringRes
fun tarotModulatorRes(key: String): Int = when (key) {
    "MOD_CONTEXT_UPRIGHT" -> R.string.tarot_mod_context_upright
    "MOD_CONTEXT_REVERSED" -> R.string.tarot_mod_context_reversed
    "MOD_PAST_UPRIGHT" -> R.string.tarot_mod_past_upright
    "MOD_PAST_REVERSED" -> R.string.tarot_mod_past_reversed
    "MOD_OBSTACLE_CONSTRUCTIVE_UPRIGHT" -> R.string.tarot_mod_obstacle_constructive_upright
    "MOD_OBSTACLE_CHALLENGE_OR_REVERSED" -> R.string.tarot_mod_obstacle_challenge_or_reversed
    "MOD_RESOURCE_CONSTRUCTIVE_UPRIGHT" -> R.string.tarot_mod_resource_constructive_upright
    "MOD_RESOURCE_CHALLENGE_OR_REVERSED" -> R.string.tarot_mod_resource_challenge_or_reversed
    "MOD_OUTCOME_UPRIGHT" -> R.string.tarot_mod_outcome_upright
    "MOD_OUTCOME_REVERSED" -> R.string.tarot_mod_outcome_reversed
    else -> R.string.tarot_mod_context_upright
}

@StringRes
fun tarotArchetypeRes(key: String): Int = when (key) {
    "TAROT_ARCHETYPE_FIRE_FLOWING" -> R.string.tarot_archetype_fire_flowing
    "TAROT_ARCHETYPE_FIRE_BALANCED" -> R.string.tarot_archetype_fire_balanced
    "TAROT_ARCHETYPE_FIRE_CHALLENGING" -> R.string.tarot_archetype_fire_challenging
    "TAROT_ARCHETYPE_WATER_FLOWING" -> R.string.tarot_archetype_water_flowing
    "TAROT_ARCHETYPE_WATER_BALANCED" -> R.string.tarot_archetype_water_balanced
    "TAROT_ARCHETYPE_WATER_CHALLENGING" -> R.string.tarot_archetype_water_challenging
    "TAROT_ARCHETYPE_AIR_FLOWING" -> R.string.tarot_archetype_air_flowing
    "TAROT_ARCHETYPE_AIR_BALANCED" -> R.string.tarot_archetype_air_balanced
    "TAROT_ARCHETYPE_AIR_CHALLENGING" -> R.string.tarot_archetype_air_challenging
    "TAROT_ARCHETYPE_EARTH_FLOWING" -> R.string.tarot_archetype_earth_flowing
    "TAROT_ARCHETYPE_EARTH_BALANCED" -> R.string.tarot_archetype_earth_balanced
    "TAROT_ARCHETYPE_EARTH_CHALLENGING" -> R.string.tarot_archetype_earth_challenging
    "TAROT_ARCHETYPE_BALANCED_FLOWING" -> R.string.tarot_archetype_balanced_flowing
    "TAROT_ARCHETYPE_BALANCED_BALANCED" -> R.string.tarot_archetype_balanced_balanced
    "TAROT_ARCHETYPE_BALANCED_CHALLENGING" -> R.string.tarot_archetype_balanced_challenging
    else -> R.string.tarot_archetype_balanced_balanced
}

@StringRes
fun tarotNarrativeRes(key: String): Int = when (key) {
    "TAROT_NARRATIVE_DEEP_FLOWING" -> R.string.tarot_narrative_deep_flowing
    "TAROT_NARRATIVE_DEEP_BALANCED" -> R.string.tarot_narrative_deep_balanced
    "TAROT_NARRATIVE_DEEP_CHALLENGING" -> R.string.tarot_narrative_deep_challenging
    "TAROT_NARRATIVE_CONCRETE_FLOWING" -> R.string.tarot_narrative_concrete_flowing
    "TAROT_NARRATIVE_CONCRETE_BALANCED" -> R.string.tarot_narrative_concrete_balanced
    "TAROT_NARRATIVE_CONCRETE_CHALLENGING" -> R.string.tarot_narrative_concrete_challenging
    "TAROT_NARRATIVE_BALANCED_STAKE_FLOWING" -> R.string.tarot_narrative_balanced_stake_flowing
    "TAROT_NARRATIVE_BALANCED_STAKE_BALANCED" -> R.string.tarot_narrative_balanced_stake_balanced
    "TAROT_NARRATIVE_BALANCED_STAKE_CHALLENGING" -> R.string.tarot_narrative_balanced_stake_challenging
    else -> R.string.tarot_narrative_balanced_stake_balanced
}

@StringRes
fun tarotSynergyRes(key: String?): Int? = when (key) {
    "TAROT_SYNERGY_BATELEUR_MONDE" -> R.string.tarot_synergy_bateleur_monde
    "TAROT_SYNERGY_PAPESSE_HERMITE" -> R.string.tarot_synergy_papesse_hermite
    "TAROT_SYNERGY_JUSTICE_TEMPERANCE" -> R.string.tarot_synergy_justice_temperance
    "TAROT_SYNERGY_MAISONDIEU_ETOILE" -> R.string.tarot_synergy_maisondieu_etoile
    "TAROT_SYNERGY_LUNE_SOLEIL" -> R.string.tarot_synergy_lune_soleil
    "TAROT_SYNERGY_ROUE_CHARIOT" -> R.string.tarot_synergy_roue_chariot
    "TAROT_SYNERGY_PENDU_XIII" -> R.string.tarot_synergy_pendu_xiii
    else -> null
}

@StringRes
fun tarotRankPatternRes(key: String?): Int? = when (key) {
    "TAROT_PATTERN_MULTIPLE_ACES" -> R.string.tarot_pattern_multiple_aces
    "TAROT_PATTERN_MULTIPLE_COURTS" -> R.string.tarot_pattern_multiple_courts
    "TAROT_PATTERN_MIRROR_RANKS" -> R.string.tarot_pattern_mirror_ranks
    else -> null
}

@StringRes
fun tarotFluidityLabelRes(level: FluidityLevel): Int = when (level) {
    FluidityLevel.FLOWING -> R.string.runes_fluidity_flowing
    FluidityLevel.BALANCED -> R.string.runes_fluidity_balanced
    FluidityLevel.CHALLENGING -> R.string.runes_fluidity_challenging
}

fun formatTarotLaunchLogResult(spreadId: String, drawn: List<Pair<TarotCard, Boolean>>): String {
    val tokens = drawn.joinToString(",") { (card, reversed) ->
        "${card.id}${if (reversed) "-" else "+"}"
    }
    return "$spreadId:$tokens"
}

fun parseTarotLaunchLogResult(raw: String): Pair<TarotSpreadType?, List<Pair<TarotCard, Boolean>>> {
    val spreadPart = raw.substringBefore(':', missingDelimiterValue = "")
    val spread = TarotSpreadType.fromId(spreadPart)
    val cardsPart = raw.substringAfter(':', missingDelimiterValue = "")
    val cards = cardsPart.split(',')
        .mapNotNull { token ->
            val trimmed = token.trim()
            if (trimmed.isEmpty()) return@mapNotNull null
            val reversed = trimmed.endsWith("-")
            val id = trimmed.removeSuffix("+").removeSuffix("-")
            val card = TarotCard.fromId(id) ?: return@mapNotNull null
            card to reversed
        }
    return spread to cards
}
