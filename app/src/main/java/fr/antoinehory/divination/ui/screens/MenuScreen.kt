package fr.antoinehory.divination.ui.screens

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.antoinehory.divination.R
import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.ui.common.BottomAppNavigationBar
import fr.antoinehory.divination.ui.common.HubDestination
import fr.antoinehory.divination.ui.common.HubNavigationRail
import fr.antoinehory.divination.ui.common.MysticBackdrop
import fr.antoinehory.divination.ui.common.MysticCard
import fr.antoinehory.divination.ui.common.MysticIconBadge
import fr.antoinehory.divination.ui.theme.DivinationAppTheme
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumEmerald
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumSurface
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary
import fr.antoinehory.divination.viewmodels.MenuViewModel

/**
 * Hub categories for filtering Oraknium modules (UX-1.2).
 */
enum class MenuCategory(@param:StringRes val labelRes: Int) {
    ALL(R.string.menu_category_all),
    ORACLES(R.string.menu_category_oracles),
    CASTING(R.string.menu_category_casting),
    STARS_NUMBERS(R.string.menu_category_stars_numbers),
    MINI_GAMES(R.string.menu_category_mini_games)
}

private data class MenuModuleSpec(
    val gameType: GameType,
    val category: MenuCategory,
    val title: String,
    val subtitle: String,
    val accentColor: Color,
    @param:DrawableRes val drawableRes: Int? = null,
    val tintDrawableWithAccent: Boolean = false,
    val iconVector: ImageVector? = null,
    val onOpen: () -> Unit
)

/**
 * Main hub screen of Oraknium featuring Quick Access, category filters, instant search,
 * pinnable modules, and an adaptive Mystic Arcana grid (Lot UX-1).
 */
@Composable
fun MenuScreen(
    onNavigateToMagicBall: () -> Unit,
    onNavigateToCoinFlip: () -> Unit,
    onNavigateToRockPaperScissors: () -> Unit,
    onNavigateToDiceRoll: () -> Unit,
    onNavigateToRunes: () -> Unit = {},
    onNavigateToTarot: () -> Unit = {},
    onNavigateToYiJing: () -> Unit = {},
    onNavigateToLithomancy: () -> Unit = {},
    onNavigateToCharmCasting: () -> Unit = {},
    onNavigateToConchyomancy: () -> Unit = {},
    onNavigateToAstragalomancy: () -> Unit = {},
    onNavigateToKauCim: () -> Unit = {},
    onNavigateToAstrology: () -> Unit = {},
    onNavigateToNumerology: () -> Unit = {},
    onNavigateToJournal: () -> Unit = {},
    onNavigateToHub: (HubDestination) -> Unit = {},
    menuViewModel: MenuViewModel = hiltViewModel()
) {
    val lastUsedGameType by menuViewModel.lastUsedGameType.collectAsStateWithLifecycle()
    val pinnedGameTypes by menuViewModel.pinnedGameTypes.collectAsStateWithLifecycle()

    MenuScreenContent(
        lastUsedGameType = lastUsedGameType,
        pinnedGameTypes = pinnedGameTypes,
        onOpenModule = { gameType, navigate ->
            menuViewModel.onModuleOpened(gameType)
            navigate()
        },
        onTogglePin = menuViewModel::onTogglePin,
        onNavigateToMagicBall = onNavigateToMagicBall,
        onNavigateToCoinFlip = onNavigateToCoinFlip,
        onNavigateToRockPaperScissors = onNavigateToRockPaperScissors,
        onNavigateToDiceRoll = onNavigateToDiceRoll,
        onNavigateToRunes = onNavigateToRunes,
        onNavigateToTarot = onNavigateToTarot,
        onNavigateToYiJing = onNavigateToYiJing,
        onNavigateToLithomancy = onNavigateToLithomancy,
        onNavigateToCharmCasting = onNavigateToCharmCasting,
        onNavigateToConchyomancy = onNavigateToConchyomancy,
        onNavigateToAstragalomancy = onNavigateToAstragalomancy,
        onNavigateToKauCim = onNavigateToKauCim,
        onNavigateToAstrology = onNavigateToAstrology,
        onNavigateToNumerology = onNavigateToNumerology,
        onNavigateToJournal = onNavigateToJournal,
        onNavigateToHub = onNavigateToHub
    )
}

@Composable
private fun MenuScreenContent(
    lastUsedGameType: GameType?,
    pinnedGameTypes: Set<GameType>,
    onOpenModule: (GameType, () -> Unit) -> Unit,
    onTogglePin: (GameType) -> Unit,
    onNavigateToMagicBall: () -> Unit,
    onNavigateToCoinFlip: () -> Unit,
    onNavigateToRockPaperScissors: () -> Unit,
    onNavigateToDiceRoll: () -> Unit,
    onNavigateToRunes: () -> Unit,
    onNavigateToTarot: () -> Unit,
    onNavigateToYiJing: () -> Unit,
    onNavigateToLithomancy: () -> Unit,
    onNavigateToCharmCasting: () -> Unit,
    onNavigateToConchyomancy: () -> Unit,
    onNavigateToAstragalomancy: () -> Unit,
    onNavigateToKauCim: () -> Unit,
    onNavigateToAstrology: () -> Unit,
    onNavigateToNumerology: () -> Unit,
    onNavigateToJournal: () -> Unit,
    onNavigateToHub: (HubDestination) -> Unit
) {
    var selectedCategory by rememberSaveable { mutableStateOf(MenuCategory.ALL) }
    var isSearchVisible by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }

    val modules = listOf(
        MenuModuleSpec(
            gameType = GameType.RUNES,
            category = MenuCategory.ORACLES,
            title = stringResource(id = R.string.menu_button_runes),
            subtitle = stringResource(id = R.string.menu_subtitle_runes),
            accentColor = OrakniumCyan,
            drawableRes = R.drawable.ic_rune_menu_emblem,
            tintDrawableWithAccent = true,
            onOpen = onNavigateToRunes
        ),
        MenuModuleSpec(
            gameType = GameType.TAROT,
            category = MenuCategory.ORACLES,
            title = stringResource(id = R.string.menu_button_tarot),
            subtitle = stringResource(id = R.string.menu_subtitle_tarot),
            accentColor = OrakniumGold,
            drawableRes = R.drawable.ic_tarot_menu,
            tintDrawableWithAccent = true,
            onOpen = onNavigateToTarot
        ),
        MenuModuleSpec(
            gameType = GameType.YIJING,
            category = MenuCategory.ORACLES,
            title = stringResource(id = R.string.menu_button_yijing),
            subtitle = stringResource(id = R.string.menu_subtitle_yijing),
            accentColor = OrakniumEmerald,
            drawableRes = R.drawable.ic_yijing_bagua,
            tintDrawableWithAccent = true,
            onOpen = onNavigateToYiJing
        ),
        MenuModuleSpec(
            gameType = GameType.KAU_CIM,
            category = MenuCategory.ORACLES,
            title = stringResource(id = R.string.menu_button_kau_cim),
            subtitle = stringResource(id = R.string.menu_subtitle_kau_cim),
            accentColor = OrakniumGold,
            drawableRes = R.drawable.ic_kau_cim_menu,
            tintDrawableWithAccent = true,
            onOpen = onNavigateToKauCim
        ),
        MenuModuleSpec(
            gameType = GameType.LITHOMANCY,
            category = MenuCategory.CASTING,
            title = stringResource(id = R.string.menu_button_lithomancy),
            subtitle = stringResource(id = R.string.menu_subtitle_lithomancy),
            accentColor = OrakniumGold,
            drawableRes = R.drawable.ic_lithomancy_menu,
            tintDrawableWithAccent = true,
            onOpen = onNavigateToLithomancy
        ),
        MenuModuleSpec(
            gameType = GameType.CHARM_CASTING,
            category = MenuCategory.CASTING,
            title = stringResource(id = R.string.menu_button_charm_casting),
            subtitle = stringResource(id = R.string.menu_subtitle_charm_casting),
            accentColor = OrakniumCyan,
            drawableRes = R.drawable.ic_charm_casting_menu,
            tintDrawableWithAccent = true,
            onOpen = onNavigateToCharmCasting
        ),
        MenuModuleSpec(
            gameType = GameType.CONCHYOMANCY,
            category = MenuCategory.CASTING,
            title = stringResource(id = R.string.menu_button_conchyomancy),
            subtitle = stringResource(id = R.string.menu_subtitle_conchyomancy),
            accentColor = OrakniumGold,
            drawableRes = R.drawable.ic_conchyomancy_menu,
            tintDrawableWithAccent = true,
            onOpen = onNavigateToConchyomancy
        ),
        MenuModuleSpec(
            gameType = GameType.ASTRAGALOMANCY,
            category = MenuCategory.CASTING,
            title = stringResource(id = R.string.menu_button_astragalomancy),
            subtitle = stringResource(id = R.string.menu_subtitle_astragalomancy),
            accentColor = OrakniumCyan,
            drawableRes = R.drawable.ic_astragalomancy_menu,
            tintDrawableWithAccent = true,
            onOpen = onNavigateToAstragalomancy
        ),
        MenuModuleSpec(
            gameType = GameType.ASTROLOGY,
            category = MenuCategory.STARS_NUMBERS,
            title = stringResource(id = R.string.menu_button_astrology),
            subtitle = stringResource(id = R.string.menu_subtitle_astrology),
            accentColor = OrakniumGold,
            drawableRes = R.drawable.ic_astro_menu,
            tintDrawableWithAccent = true,
            onOpen = onNavigateToAstrology
        ),
        MenuModuleSpec(
            gameType = GameType.NUMEROLOGY,
            category = MenuCategory.STARS_NUMBERS,
            title = stringResource(id = R.string.menu_button_numerology),
            subtitle = stringResource(id = R.string.menu_subtitle_numerology),
            accentColor = OrakniumCyan,
            drawableRes = R.drawable.ic_numerology_menu,
            tintDrawableWithAccent = true,
            onOpen = onNavigateToNumerology
        ),
        MenuModuleSpec(
            gameType = GameType.MAGIC_EIGHT_BALL,
            category = MenuCategory.MINI_GAMES,
            title = stringResource(id = R.string.menu_button_magic_ball),
            subtitle = stringResource(id = R.string.menu_subtitle_magic_ball),
            accentColor = OrakniumCyan,
            drawableRes = R.drawable.magic_ball_default,
            tintDrawableWithAccent = true,
            onOpen = onNavigateToMagicBall
        ),
        MenuModuleSpec(
            gameType = GameType.COIN_FLIP,
            category = MenuCategory.MINI_GAMES,
            title = stringResource(id = R.string.menu_button_coin_flip),
            subtitle = stringResource(id = R.string.menu_subtitle_coin_flip),
            accentColor = OrakniumGold,
            drawableRes = R.drawable.ic_heads,
            onOpen = onNavigateToCoinFlip
        ),
        MenuModuleSpec(
            gameType = GameType.ROCK_PAPER_SCISSORS,
            category = MenuCategory.MINI_GAMES,
            title = stringResource(id = R.string.menu_button_rps),
            subtitle = stringResource(id = R.string.menu_subtitle_rps),
            accentColor = OrakniumCyan,
            drawableRes = R.drawable.ic_rps_scissors,
            onOpen = onNavigateToRockPaperScissors
        ),
        MenuModuleSpec(
            gameType = GameType.DICE_ROLL,
            category = MenuCategory.MINI_GAMES,
            title = stringResource(id = R.string.menu_button_dice_roll),
            subtitle = stringResource(id = R.string.menu_subtitle_dice_roll),
            accentColor = OrakniumGold,
            iconVector = Icons.Outlined.Casino,
            onOpen = onNavigateToDiceRoll
        )
    )

    val availableCategories = remember(modules) {
        val populated = modules.map { it.category }.toSet()
        MenuCategory.entries.filter { it == MenuCategory.ALL || it in populated }
    }

    val displayedModules = remember(modules, selectedCategory, searchQuery, pinnedGameTypes) {
        val trimmedQuery = searchQuery.trim()
        modules
            .filter { module ->
                val matchesCategory = selectedCategory == MenuCategory.ALL || module.category == selectedCategory
                val matchesQuery = trimmedQuery.isEmpty() ||
                    module.title.contains(trimmedQuery, ignoreCase = true) ||
                    module.subtitle.contains(trimmedQuery, ignoreCase = true)
                if (trimmedQuery.isNotEmpty()) matchesQuery else matchesCategory
            }
            .sortedByDescending { it.gameType in pinnedGameTypes }
    }

    val quickAccessModule = remember(modules, lastUsedGameType) {
        modules.firstOrNull { it.gameType == lastUsedGameType }
            ?: modules.first { it.gameType == GameType.RUNES }
    }
    val isResumeBanner = lastUsedGameType != null

    val gridState = rememberLazyGridState()
    val layoutDirection = LocalLayoutDirection.current

    MysticBackdrop(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp
            val columnCount = when {
                maxWidth >= 960.dp -> 4
                maxWidth >= 600.dp -> 3
                else -> 2
            }

            Row(modifier = Modifier.fillMaxSize()) {
                if (useRail) {
                    HubNavigationRail(
                        currentDestination = HubDestination.ORACLE,
                        onNavigateToHub = onNavigateToHub
                    )
                }

                Scaffold(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentWindowInsets = if (useRail) {
                        WindowInsets.safeDrawing.only(WindowInsetsSides.End + WindowInsetsSides.Vertical)
                    } else {
                        WindowInsets.safeDrawing
                    },
                    containerColor = Color.Transparent,
                    bottomBar = {
                        if (!useRail) {
                            BottomAppNavigationBar(
                                currentDestination = HubDestination.ORACLE,
                                onNavigateToHub = onNavigateToHub
                            )
                        }
                    }
                ) { paddingValues ->
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(columnCount),
                        state = gridState,
                        modifier = Modifier
                            .fillMaxSize()
                            .consumeWindowInsets(paddingValues),
                        contentPadding = PaddingValues(
                            start = 16.dp + paddingValues.calculateStartPadding(layoutDirection),
                            top = 14.dp + paddingValues.calculateTopPadding(),
                            end = 16.dp + paddingValues.calculateEndPadding(layoutDirection),
                            bottom = 20.dp + paddingValues.calculateBottomPadding()
                        ),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item(
                            key = "hub_header",
                            span = { GridItemSpan(maxLineSpan) },
                            contentType = "hub_header"
                        ) {
                            HubHeaderBar(
                                isSearchVisible = isSearchVisible,
                                onNavigateToJournal = onNavigateToJournal,
                                onToggleSearch = {
                                    isSearchVisible = !isSearchVisible
                                    if (!isSearchVisible) {
                                        searchQuery = ""
                                    }
                                }
                            )
                        }

                        item(
                            key = "hub_search",
                            span = { GridItemSpan(maxLineSpan) },
                            contentType = "hub_search"
                        ) {
                            AnimatedVisibility(visible = isSearchVisible) {
                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    placeholder = {
                                        Text(
                                            text = stringResource(id = R.string.menu_search_placeholder),
                                            color = OrakniumTextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Outlined.Search,
                                            contentDescription = null,
                                            tint = OrakniumGold
                                        )
                                    },
                                    trailingIcon = {
                                        if (searchQuery.isNotEmpty()) {
                                            IconButton(onClick = { searchQuery = "" }) {
                                                Icon(
                                                    imageVector = Icons.Filled.Close,
                                                    contentDescription = stringResource(id = R.string.menu_search_clear_desc),
                                                    tint = OrakniumTextSecondary
                                                )
                                            }
                                        }
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(16.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = OrakniumGold,
                                        unfocusedBorderColor = OrakniumGold.copy(alpha = 0.35f),
                                        focusedContainerColor = OrakniumSurfaceElevated.copy(alpha = 0.72f),
                                        unfocusedContainerColor = OrakniumSurface.copy(alpha = 0.72f),
                                        focusedTextColor = OrakniumTextPrimary,
                                        unfocusedTextColor = OrakniumTextPrimary,
                                        cursorColor = OrakniumGold
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 4.dp)
                                )
                            }
                        }

                        item(
                            key = "quick_access_banner",
                            span = { GridItemSpan(maxLineSpan) },
                            contentType = "quick_access_banner"
                        ) {
                            QuickAccessBannerCard(
                                module = quickAccessModule,
                                isResume = isResumeBanner,
                                onClick = {
                                    onOpenModule(quickAccessModule.gameType, quickAccessModule.onOpen)
                                }
                            )
                        }

                        item(
                            key = "category_chips",
                            span = { GridItemSpan(maxLineSpan) },
                            contentType = "category_chips"
                        ) {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(
                                    items = availableCategories,
                                    key = { it.name },
                                    contentType = { "category_chip" }
                                ) { category ->
                                    val selected = category == selectedCategory
                                    FilterChip(
                                        selected = selected,
                                        onClick = { selectedCategory = category },
                                        label = {
                                            Text(
                                                text = stringResource(id = category.labelRes),
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        },
                                        shape = RoundedCornerShape(50),
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = OrakniumSurface.copy(alpha = 0.78f),
                                            labelColor = OrakniumTextSecondary,
                                            selectedContainerColor = OrakniumGold.copy(alpha = 0.22f),
                                            selectedLabelColor = OrakniumGold
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = selected,
                                            borderColor = OrakniumGold.copy(alpha = 0.25f),
                                            selectedBorderColor = OrakniumGold.copy(alpha = 0.75f)
                                        )
                                    )
                                }
                            }
                        }

                        if (displayedModules.isEmpty()) {
                            item(
                                key = "empty_search",
                                span = { GridItemSpan(maxLineSpan) },
                                contentType = "empty_search"
                            ) {
                                MysticCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    cornerRadius = 18.dp,
                                    borderColor = OrakniumGold.copy(alpha = 0.28f),
                                    contentPadding = PaddingValues(20.dp)
                                ) {
                                    Text(
                                        text = stringResource(id = R.string.menu_search_no_results),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = OrakniumTextSecondary,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        } else {
                            items(
                                items = displayedModules,
                                key = { it.gameType.name },
                                contentType = { "module_tile" }
                            ) { module ->
                                MysticGridTile(
                                    module = module,
                                    isPinned = module.gameType in pinnedGameTypes,
                                    onClick = { onOpenModule(module.gameType, module.onOpen) },
                                    onTogglePin = { onTogglePin(module.gameType) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HubHeaderBar(
    isSearchVisible: Boolean,
    onNavigateToJournal: () -> Unit,
    onToggleSearch: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_launcher_foreground_mystic),
            contentDescription = null,
            modifier = Modifier.size(52.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(id = R.string.menu_title_header),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = OrakniumGold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(id = R.string.menu_tagline),
                style = MaterialTheme.typography.bodySmall,
                color = OrakniumTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Surface(
            onClick = onNavigateToJournal,
            shape = CircleShape,
            color = OrakniumSurfaceElevated.copy(alpha = 0.85f),
            border = BorderStroke(1.dp, OrakniumGold.copy(alpha = 0.35f)),
            modifier = Modifier.size(48.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Outlined.AutoStories,
                    contentDescription = stringResource(id = R.string.journal_open_desc),
                    tint = OrakniumGold,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Surface(
            onClick = onToggleSearch,
            shape = CircleShape,
            color = if (isSearchVisible) OrakniumGold.copy(alpha = 0.22f) else OrakniumSurfaceElevated.copy(alpha = 0.85f),
            border = BorderStroke(1.dp, OrakniumGold.copy(alpha = if (isSearchVisible) 0.7f else 0.35f)),
            modifier = Modifier.size(48.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isSearchVisible) Icons.Filled.Close else Icons.Outlined.Search,
                    contentDescription = stringResource(id = R.string.menu_search_toggle_desc),
                    tint = OrakniumGold,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun QuickAccessBannerCard(
    module: MenuModuleSpec,
    isResume: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    MysticCard(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onClick),
        cornerRadius = 20.dp,
        borderColor = OrakniumGold.copy(alpha = 0.55f),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ModuleBadgeIcon(module = module, badgeSize = 46.dp)

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = OrakniumGold,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = stringResource(
                            id = if (isResume) R.string.menu_quick_access_resume_label
                            else R.string.menu_quick_access_daily_label
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = OrakniumGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = module.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isResume) module.subtitle else stringResource(id = R.string.menu_quick_access_daily_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = OrakniumTextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = OrakniumGold,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MysticGridTile(
    module: MenuModuleSpec,
    isPinned: Boolean,
    onClick: () -> Unit,
    onTogglePin: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val tileShape = RoundedCornerShape(20.dp)
    val borderColor = if (isPinned) OrakniumGold.copy(alpha = 0.72f) else module.accentColor.copy(alpha = 0.38f)

    MysticCard(
        modifier = Modifier
            .fillMaxWidth()
            .clip(tileShape)
            .combinedClickable(
                onClick = onClick,
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onTogglePin()
                }
            ),
        cornerRadius = 20.dp,
        borderColor = borderColor,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            ModuleBadgeIcon(module = module, badgeSize = 46.dp)
            IconButton(
                onClick = onTogglePin,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = if (isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                    contentDescription = stringResource(id = R.string.menu_pinned_badge_desc),
                    tint = if (isPinned) OrakniumGold else OrakniumTextSecondary.copy(alpha = 0.38f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = module.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = OrakniumTextPrimary,
            maxLines = 2,
            minLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = module.subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = OrakniumTextSecondary,
            maxLines = 2,
            minLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ModuleBadgeIcon(
    module: MenuModuleSpec,
    badgeSize: androidx.compose.ui.unit.Dp
) {
    MysticIconBadge(size = badgeSize, accentColor = module.accentColor) {
        when {
            module.iconVector != null -> Icon(
                imageVector = module.iconVector,
                contentDescription = null,
                tint = module.accentColor,
                modifier = Modifier.size(badgeSize * 0.56f)
            )
            module.drawableRes != null && module.tintDrawableWithAccent -> Icon(
                painter = painterResource(id = module.drawableRes),
                contentDescription = null,
                tint = module.accentColor,
                modifier = Modifier.size(badgeSize * 0.56f)
            )
            module.drawableRes != null -> Image(
                painter = painterResource(id = module.drawableRes),
                contentDescription = null,
                modifier = Modifier.size(badgeSize * 0.60f)
            )
        }
    }
}

@Preview(showBackground = true, name = "Menu Screen Portrait")
@Composable
fun MenuScreenPreviewPortrait() {
    DivinationAppTheme {
        MenuScreenContent(
            lastUsedGameType = GameType.DICE_ROLL,
            pinnedGameTypes = setOf(GameType.RUNES),
            onOpenModule = { _, _ -> },
            onTogglePin = {},
            onNavigateToMagicBall = {},
            onNavigateToCoinFlip = {},
            onNavigateToRockPaperScissors = {},
            onNavigateToDiceRoll = {},
            onNavigateToRunes = {},
            onNavigateToTarot = {},
            onNavigateToYiJing = {},
            onNavigateToLithomancy = {},
            onNavigateToCharmCasting = {},
            onNavigateToConchyomancy = {},
            onNavigateToAstragalomancy = {},
            onNavigateToKauCim = {},
            onNavigateToAstrology = {},
            onNavigateToNumerology = {},
            onNavigateToJournal = {},
            onNavigateToHub = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 720, heightDp = 360, name = "Menu Screen Landscape")
@Composable
fun MenuScreenPreviewLandscape() {
    DivinationAppTheme {
        MenuScreenContent(
            lastUsedGameType = null,
            pinnedGameTypes = emptySet(),
            onOpenModule = { _, _ -> },
            onTogglePin = {},
            onNavigateToMagicBall = {},
            onNavigateToCoinFlip = {},
            onNavigateToRockPaperScissors = {},
            onNavigateToDiceRoll = {},
            onNavigateToRunes = {},
            onNavigateToTarot = {},
            onNavigateToYiJing = {},
            onNavigateToLithomancy = {},
            onNavigateToCharmCasting = {},
            onNavigateToConchyomancy = {},
            onNavigateToAstragalomancy = {},
            onNavigateToKauCim = {},
            onNavigateToAstrology = {},
            onNavigateToNumerology = {},
            onNavigateToJournal = {},
            onNavigateToHub = {}
        )
    }
}
