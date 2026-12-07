package fr.antoinehory.divination.fakes

import androidx.annotation.ArrayRes
import androidx.annotation.StringRes
import fr.antoinehory.divination.R
import fr.antoinehory.divination.ui.common.StringProvider

/**
 * Deterministic in-memory [StringProvider] for JVM unit tests without Android Context.
 */
class FakeStringProvider(
    private val magicBallAnswers: List<String> = listOf("Yes", "No", "Maybe", "Ask again later")
) : StringProvider {

    private val strings = mapOf(
        R.string.coin_flip_initial_prompt_generic to "Flip a coin",
        R.string.coin_flip_flipping_message to "Flipping...",
        R.string.coin_flip_result_heads to "Heads",
        R.string.coin_flip_result_tails to "Tails",
        R.string.magic_ball_initial_prompt_generic to "Ask the Magic Ball",
        R.string.magic_ball_shuffling_message to "Predicting...",
        R.string.magic_ball_default_answer_if_empty to "Outlook unclear",
        R.string.rps_initial_prompt_generic to "Ready to play RPS",
        R.string.rps_processing_message to "Rock, Paper, Scissors...",
        R.string.rps_result_rock to "Rock",
        R.string.rps_result_paper to "Paper",
        R.string.rps_result_scissors to "Scissors",
        R.string.dice_initial_prompt_generic to "Ready to roll",
        R.string.error_active_set_not_found to "Active dice set not found",
        R.string.error_no_active_set to "No active dice set",
        R.string.error_cannot_roll_no_set_or_config to "Cannot roll without dice config",
        R.string.default_new_dice_set_name to "New Dice Set",
        R.string.stats_screen_title_global to "Global Statistics",
        R.string.stats_unknown_dice_set to "Unknown Dice Set",
        R.string.stats_fallback_answer_display to "Fallback Answer",
        R.string.coin_flip_screen_title to "Coin Flip",
        R.string.magic_ball_screen_title to "Magic 8-Ball",
        R.string.dice_roll_screen_title to "Dice Roll",
        R.string.rps_screen_title to "Rock Paper Scissors",
        R.string.runes_screen_title to "Viking Runes",
        R.string.rune_spread_daily_title to "Daily Rune",
        R.string.rune_spread_norns_title to "The Three Norns",
        R.string.rune_spread_cross_title to "Runic Cross",
        R.string.rune_spread_odin_title to "Odin's Spread",
        R.string.astro_screen_title to "Astrology",
        R.string.astro_mode_natal_title to "Natal Chart",
        R.string.astro_mode_transits_title to "Daily Transits",
        R.string.astro_mode_synastry_title to "Synastry",
        R.string.astro_mode_dice_title to "Astro-Dice",
        R.string.astro_element_fire to "Fire",
        R.string.astro_element_air to "Air",
        R.string.astro_element_water to "Water",
        R.string.astro_element_earth to "Earth",
        R.string.astro_modality_cardinal to "Cardinal",
        R.string.astro_modality_fixed to "Fixed",
        R.string.astro_modality_mutable to "Mutable",
        R.string.stats_astro_harmonic_short to "Harmonic",
        R.string.stats_astro_dynamic_short to "Dynamic",
        R.string.astro_sign_cancer to "Cancer",
        R.string.astro_sign_leo to "Leo",
        R.string.astro_sign_aries to "Aries"
    )

    override fun getString(@StringRes resId: Int): String =
        strings[resId] ?: "res_$resId"

    override fun getString(@StringRes resId: Int, vararg formatArgs: Any): String {
        return when (resId) {
            R.string.dice_prompt_with_set -> "Tap or shake to roll ${formatArgs.firstOrNull()}"
            R.string.results_for_set -> "Results for ${formatArgs.firstOrNull()}"
            R.string.stats_screen_title_specific -> "${formatArgs.firstOrNull()} Stats"
            else -> "${getString(resId)}(${formatArgs.joinToString()})"
        }
    }

    override fun getStringArray(@ArrayRes resId: Int): List<String> {
        return when (resId) {
            R.array.magic_ball_possible_answers -> magicBallAnswers
            else -> emptyList()
        }
    }
}
