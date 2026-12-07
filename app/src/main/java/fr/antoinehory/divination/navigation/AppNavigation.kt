package fr.antoinehory.divination.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.ui.common.HubDestination
import fr.antoinehory.divination.ui.divination.codex.OracleCodexScreen
import fr.antoinehory.divination.ui.screens.CreateEditDiceSetScreen
import fr.antoinehory.divination.ui.screens.DiceRollScreen
import fr.antoinehory.divination.ui.screens.DiceSetManagementScreen
import fr.antoinehory.divination.ui.screens.GameStatsScreen
import fr.antoinehory.divination.ui.screens.InfoScreen
import fr.antoinehory.divination.ui.screens.MenuScreen
import fr.antoinehory.divination.ui.screens.SettingsScreen
import fr.antoinehory.divination.ui.screens.astragalomancy.AstragalomancyDrawScreen
import fr.antoinehory.divination.ui.screens.astrology.AstrologyDrawScreen
import fr.antoinehory.divination.ui.screens.charms.CharmCastingDrawScreen
import fr.antoinehory.divination.ui.screens.coinflip.CoinFlipScreen
import fr.antoinehory.divination.ui.screens.conchyomancy.ConchyomancyDrawScreen
import fr.antoinehory.divination.ui.screens.kaucim.KauCimDrawScreen
import fr.antoinehory.divination.ui.screens.lithomancy.LithomancyDrawScreen
import fr.antoinehory.divination.ui.screens.magicball.MagicBallScreen
import fr.antoinehory.divination.ui.screens.numerology.NumerologyDrawScreen
import fr.antoinehory.divination.ui.screens.rps.RockPaperScissorsScreen
import fr.antoinehory.divination.ui.screens.runes.RuneDrawScreen
import fr.antoinehory.divination.ui.screens.tarot.TarotDrawScreen
import fr.antoinehory.divination.ui.screens.yijing.YiJingDrawScreen

/**
 * Defines all navigation destinations and argument keys used in the application.
 * This object serves as a single source of truth for navigation routes,
 * ensuring consistency and preventing typos when navigating.
 */
object AppDestinations {
    /** Route for the main menu screen. */
    const val MENU_ROUTE = "menu"
    /** Route for the Magic 8-Ball game screen. */
    const val MAGIC_BALL_ROUTE = "magic_ball"
    /** Route for the Coin Flip game screen. */
    const val COIN_FLIP_ROUTE = "coin_flip"
    /** Route for the Rock Paper Scissors game screen. */
    const val ROCK_PAPER_SCISSORS_ROUTE = "rock_paper_scissors"
    /** Route for the Dice Roll game screen. */
    const val DICE_ROLL_ROUTE = "dice_roll"
    /** Route for the Viking Runes divination screen. */
    const val RUNES_ROUTE = "runes"
    /** Route for the Tarot de Marseille divination screen. */
    const val TAROT_ROUTE = "tarot"
    /** Route for the Yi Jing divination screen. */
    const val YIJING_ROUTE = "yijing"
    /** Route for the Lithomancy divination screen. */
    const val LITHOMANCY_ROUTE = "lithomancy"
    /** Route for the Charm Casting (Magpie Oracle) divination screen. */
    const val CHARM_CASTING_ROUTE = "charm_casting"
    /** Route for the Conchyomancy (Cowries & Sea Shells) divination screen. */
    const val CONCHYOMANCY_ROUTE = "conchyomancy"
    /** Route for the Astragalomancy (Antique Knucklebones) divination screen. */
    const val ASTRAGALOMANCY_ROUTE = "astragalomancy"
    /** Route for the Kau Cim (Taoist Fortune Sticks) divination screen. */
    const val KAU_CIM_ROUTE = "kau_cim"
    /** Route for the Western Tropical Astrology screen. */
    const val ASTROLOGY_ROUTE = "astrology"
    /** Route for the Pythagorean Numerology screen. */
    const val NUMEROLOGY_ROUTE = "numerology"
    /** Route for the information screen. */
    const val INFO_ROUTE = "info"
    /** Route for the settings screen. */
    const val SETTINGS_ROUTE = "settings"

    /** Base route for the game statistics screen. Can be used to show general stats. */
    const val STATS_BASE_ROUTE = "statistics"
    /** Navigation argument key for the game type when navigating to the statistics screen. */
    const val STATS_GAME_TYPE_ARG = "gameType"
    /**
     * Route template for the game statistics screen, allowing an optional game type argument.
     * Example: "statistics?gameType=COIN_FLIP"
     */
    const val STATS_ROUTE_TEMPLATE = "$STATS_BASE_ROUTE?$STATS_GAME_TYPE_ARG={$STATS_GAME_TYPE_ARG}"

    /** Route for the dice set management screen. */
    const val DICE_SET_MANAGEMENT_ROUTE = "dice_set_management"

    /** Base route for the screen to create or edit a dice set. */
    const val CREATE_EDIT_DICE_SET_BASE_ROUTE = "create_edit_dice_set"
    /** Navigation argument key for the dice set ID when navigating to the create/edit screen. */
    const val DICE_SET_ID_ARG = "diceSetId"
    /** Route template for creating or editing a dice set, allowing an optional dice set ID argument.
     * If [DICE_SET_ID_ARG] is provided, it's for editing an existing set. Otherwise, it's for creating a new one.
     * Example: "create_edit_dice_set?diceSetId=123"
     */
    const val CREATE_EDIT_DICE_SET_ROUTE = "$CREATE_EDIT_DICE_SET_BASE_ROUTE?$DICE_SET_ID_ARG={$DICE_SET_ID_ARG}"

    /** Base route for the universal symbol Codex screen. */
    const val ORACLE_CODEX_BASE_ROUTE = "oracle_codex"
    /** Navigation argument key identifying the [DivinationSystem] displayed in the Codex. */
    const val ORACLE_CODEX_SYSTEM_ARG = "system"
    /** Route template for the universal Codex screen (e.g., "oracle_codex?system=RUNES"). */
    const val ORACLE_CODEX_ROUTE = "$ORACLE_CODEX_BASE_ROUTE?$ORACLE_CODEX_SYSTEM_ARG={$ORACLE_CODEX_SYSTEM_ARG}"
}

private fun navigateToHubDestination(
    navController: NavHostController,
    destination: HubDestination
) {
    val targetRoute = when (destination) {
        HubDestination.ORACLE -> AppDestinations.MENU_ROUTE
        HubDestination.STATS -> AppDestinations.STATS_BASE_ROUTE
        HubDestination.SETTINGS -> AppDestinations.SETTINGS_ROUTE
        HubDestination.INFO -> AppDestinations.INFO_ROUTE
    }
    navController.navigate(targetRoute) {
        popUpTo(AppDestinations.MENU_ROUTE) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

/**
 * Composable function that sets up the main navigation graph for the application.
 * It uses a [NavHost] to define all possible navigation paths and the composable
 * screens associated with each route.
 *
 * @param navController The [NavHostController] that manages app navigation.
 */
@Composable
fun AppNavigation(navController: NavHostController) {
    val onNavigateToHub: (HubDestination) -> Unit = { destination ->
        navigateToHubDestination(navController, destination)
    }

    NavHost(
        navController = navController,
        startDestination = AppDestinations.MENU_ROUTE
    ) {
        composable(AppDestinations.MENU_ROUTE) {
            MenuScreen(
                onNavigateToMagicBall = { navController.navigate(AppDestinations.MAGIC_BALL_ROUTE) },
                onNavigateToCoinFlip = { navController.navigate(AppDestinations.COIN_FLIP_ROUTE) },
                onNavigateToRockPaperScissors = { navController.navigate(AppDestinations.ROCK_PAPER_SCISSORS_ROUTE) },
                onNavigateToDiceRoll = { navController.navigate(AppDestinations.DICE_ROLL_ROUTE) },
                onNavigateToRunes = { navController.navigate(AppDestinations.RUNES_ROUTE) },
                onNavigateToTarot = { navController.navigate(AppDestinations.TAROT_ROUTE) },
                onNavigateToYiJing = { navController.navigate(AppDestinations.YIJING_ROUTE) },
                onNavigateToLithomancy = { navController.navigate(AppDestinations.LITHOMANCY_ROUTE) },
                onNavigateToCharmCasting = { navController.navigate(AppDestinations.CHARM_CASTING_ROUTE) },
                onNavigateToConchyomancy = { navController.navigate(AppDestinations.CONCHYOMANCY_ROUTE) },
                onNavigateToAstragalomancy = { navController.navigate(AppDestinations.ASTRAGALOMANCY_ROUTE) },
                onNavigateToKauCim = { navController.navigate(AppDestinations.KAU_CIM_ROUTE) },
                onNavigateToAstrology = { navController.navigate(AppDestinations.ASTROLOGY_ROUTE) },
                onNavigateToNumerology = { navController.navigate(AppDestinations.NUMEROLOGY_ROUTE) },
                onNavigateToHub = onNavigateToHub
            )
        }
        composable(AppDestinations.MAGIC_BALL_ROUTE) {
            MagicBallScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToStats = { gameType ->
                    navController.navigate("${AppDestinations.STATS_BASE_ROUTE}?${AppDestinations.STATS_GAME_TYPE_ARG}=${gameType.name}")
                }
            )
        }
        composable(AppDestinations.COIN_FLIP_ROUTE) {
            CoinFlipScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToStats = { gameType ->
                    navController.navigate("${AppDestinations.STATS_BASE_ROUTE}?${AppDestinations.STATS_GAME_TYPE_ARG}=${gameType.name}")
                }
            )
        }
        composable(AppDestinations.ROCK_PAPER_SCISSORS_ROUTE) {
            RockPaperScissorsScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToStats = { gameType ->
                    navController.navigate("${AppDestinations.STATS_BASE_ROUTE}?${AppDestinations.STATS_GAME_TYPE_ARG}=${gameType.name}")
                }
            )
        }
        composable(AppDestinations.DICE_ROLL_ROUTE) {
            DiceRollScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToStats = { gameType ->
                    navController.navigate("${AppDestinations.STATS_BASE_ROUTE}?${AppDestinations.STATS_GAME_TYPE_ARG}=${gameType.name}")
                },
                onNavigateToDiceSetManagement = { navController.navigate(AppDestinations.DICE_SET_MANAGEMENT_ROUTE) }
            )
        }
        composable(AppDestinations.RUNES_ROUTE) {
            RuneDrawScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToStats = { gameType ->
                    navController.navigate("${AppDestinations.STATS_BASE_ROUTE}?${AppDestinations.STATS_GAME_TYPE_ARG}=${gameType.name}")
                },
                onNavigateToCodex = {
                    navController.navigate("${AppDestinations.ORACLE_CODEX_BASE_ROUTE}?${AppDestinations.ORACLE_CODEX_SYSTEM_ARG}=${DivinationSystem.RUNES.name}")
                }
            )
        }
        composable(AppDestinations.TAROT_ROUTE) {
            TarotDrawScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToStats = { gameType ->
                    navController.navigate("${AppDestinations.STATS_BASE_ROUTE}?${AppDestinations.STATS_GAME_TYPE_ARG}=${gameType.name}")
                },
                onNavigateToCodex = {
                    navController.navigate("${AppDestinations.ORACLE_CODEX_BASE_ROUTE}?${AppDestinations.ORACLE_CODEX_SYSTEM_ARG}=${DivinationSystem.TAROT.name}")
                }
            )
        }
        composable(AppDestinations.YIJING_ROUTE) {
            YiJingDrawScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToStats = { gameType ->
                    navController.navigate("${AppDestinations.STATS_BASE_ROUTE}?${AppDestinations.STATS_GAME_TYPE_ARG}=${gameType.name}")
                },
                onNavigateToCodex = {
                    navController.navigate("${AppDestinations.ORACLE_CODEX_BASE_ROUTE}?${AppDestinations.ORACLE_CODEX_SYSTEM_ARG}=${DivinationSystem.YIJING.name}")
                }
            )
        }
        composable(AppDestinations.LITHOMANCY_ROUTE) {
            LithomancyDrawScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToStats = { gameType ->
                    navController.navigate("${AppDestinations.STATS_BASE_ROUTE}?${AppDestinations.STATS_GAME_TYPE_ARG}=${gameType.name}")
                },
                onNavigateToCodex = {
                    navController.navigate("${AppDestinations.ORACLE_CODEX_BASE_ROUTE}?${AppDestinations.ORACLE_CODEX_SYSTEM_ARG}=${DivinationSystem.LITHOMANCY.name}")
                }
            )
        }
        composable(AppDestinations.CHARM_CASTING_ROUTE) {
            CharmCastingDrawScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToStats = { gameType ->
                    navController.navigate("${AppDestinations.STATS_BASE_ROUTE}?${AppDestinations.STATS_GAME_TYPE_ARG}=${gameType.name}")
                },
                onNavigateToCodex = {
                    navController.navigate("${AppDestinations.ORACLE_CODEX_BASE_ROUTE}?${AppDestinations.ORACLE_CODEX_SYSTEM_ARG}=${DivinationSystem.CHARM_CASTING.name}")
                }
            )
        }
        composable(AppDestinations.CONCHYOMANCY_ROUTE) {
            ConchyomancyDrawScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToStats = { gameType ->
                    navController.navigate("${AppDestinations.STATS_BASE_ROUTE}?${AppDestinations.STATS_GAME_TYPE_ARG}=${gameType.name}")
                },
                onNavigateToCodex = {
                    navController.navigate("${AppDestinations.ORACLE_CODEX_BASE_ROUTE}?${AppDestinations.ORACLE_CODEX_SYSTEM_ARG}=${DivinationSystem.CONCHYOMANCY.name}")
                }
            )
        }
        composable(AppDestinations.ASTRAGALOMANCY_ROUTE) {
            AstragalomancyDrawScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToStats = { gameType ->
                    navController.navigate("${AppDestinations.STATS_BASE_ROUTE}?${AppDestinations.STATS_GAME_TYPE_ARG}=${gameType.name}")
                },
                onNavigateToCodex = {
                    navController.navigate("${AppDestinations.ORACLE_CODEX_BASE_ROUTE}?${AppDestinations.ORACLE_CODEX_SYSTEM_ARG}=${DivinationSystem.ASTRAGALOMANCY.name}")
                }
            )
        }
        composable(AppDestinations.KAU_CIM_ROUTE) {
            KauCimDrawScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToStats = { gameType ->
                    navController.navigate("${AppDestinations.STATS_BASE_ROUTE}?${AppDestinations.STATS_GAME_TYPE_ARG}=${gameType.name}")
                },
                onNavigateToCodex = {
                    navController.navigate("${AppDestinations.ORACLE_CODEX_BASE_ROUTE}?${AppDestinations.ORACLE_CODEX_SYSTEM_ARG}=${DivinationSystem.KAU_CIM.name}")
                }
            )
        }
        composable(AppDestinations.ASTROLOGY_ROUTE) {
            AstrologyDrawScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToStats = { gameType ->
                    navController.navigate("${AppDestinations.STATS_BASE_ROUTE}?${AppDestinations.STATS_GAME_TYPE_ARG}=${gameType.name}")
                },
                onNavigateToCodex = {
                    navController.navigate("${AppDestinations.ORACLE_CODEX_BASE_ROUTE}?${AppDestinations.ORACLE_CODEX_SYSTEM_ARG}=${DivinationSystem.ASTROLOGY.name}")
                }
            )
        }
        composable(AppDestinations.NUMEROLOGY_ROUTE) {
            NumerologyDrawScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToStats = { gameType ->
                    navController.navigate("${AppDestinations.STATS_BASE_ROUTE}?${AppDestinations.STATS_GAME_TYPE_ARG}=${gameType.name}")
                },
                onNavigateToCodex = {
                    navController.navigate("${AppDestinations.ORACLE_CODEX_BASE_ROUTE}?${AppDestinations.ORACLE_CODEX_SYSTEM_ARG}=${DivinationSystem.NUMEROLOGY.name}")
                }
            )
        }
        composable(
            route = AppDestinations.ORACLE_CODEX_ROUTE,
            arguments = listOf(
                navArgument(AppDestinations.ORACLE_CODEX_SYSTEM_ARG) {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = DivinationSystem.RUNES.name
                }
            )
        ) {
            OracleCodexScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(AppDestinations.DICE_SET_MANAGEMENT_ROUTE) {
            DiceSetManagementScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToCreateSet = {
                    navController.navigate(AppDestinations.CREATE_EDIT_DICE_SET_BASE_ROUTE)
                },
                onLaunchSet = { _ ->
                    if (!navController.popBackStack(AppDestinations.DICE_ROLL_ROUTE, inclusive = false)) {
                        navController.navigate(AppDestinations.DICE_ROLL_ROUTE)
                    }
                },
                onNavigateToEditSet = { diceSetId ->
                    navController.navigate("${AppDestinations.CREATE_EDIT_DICE_SET_BASE_ROUTE}?${AppDestinations.DICE_SET_ID_ARG}=${diceSetId}")
                }
            )
        }
        composable(
            route = AppDestinations.STATS_ROUTE_TEMPLATE,
            arguments = listOf(
                navArgument(AppDestinations.STATS_GAME_TYPE_ARG) {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { navBackStackEntry ->
            val gameTypeString = navBackStackEntry.arguments?.getString(AppDestinations.STATS_GAME_TYPE_ARG)
            val specificGameType = try {
                gameTypeString?.let { GameType.valueOf(it) }
            } catch (_: IllegalArgumentException) {
                null
            }
            GameStatsScreen(
                onNavigateBack = { navController.popBackStack() },
                specificGameType = specificGameType,
                onNavigateToHub = onNavigateToHub,
                onOpenGameStats = { gameType ->
                    navController.navigate("${AppDestinations.STATS_BASE_ROUTE}?${AppDestinations.STATS_GAME_TYPE_ARG}=${gameType.name}")
                }
            )
        }
        composable(AppDestinations.INFO_ROUTE) {
            InfoScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToHub = onNavigateToHub
            )
        }
        composable(AppDestinations.SETTINGS_ROUTE) {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToHub = onNavigateToHub
            )
        }

        composable(
            route = AppDestinations.CREATE_EDIT_DICE_SET_ROUTE,
            arguments = listOf(
                navArgument(AppDestinations.DICE_SET_ID_ARG) {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { navBackStackEntry ->
            val diceSetId = navBackStackEntry.arguments?.getString(AppDestinations.DICE_SET_ID_ARG)
            CreateEditDiceSetScreen(
                onNavigateBack = { navController.popBackStack() },
                diceSetId = diceSetId
            )
        }
    }
}
