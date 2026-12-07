package fr.antoinehory.divination.ui.screens

import android.widget.Toast
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.antoinehory.divination.R
import fr.antoinehory.divination.data.model.DiceConfig
import fr.antoinehory.divination.data.model.DiceType
import fr.antoinehory.divination.ui.common.MysticBackdrop
import fr.antoinehory.divination.ui.common.MysticCard
import fr.antoinehory.divination.ui.theme.DivinationAppTheme
import fr.antoinehory.divination.ui.theme.OrakniumDarkGold
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumSurface
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary
import fr.antoinehory.divination.viewmodels.CreateEditDiceSetViewModel
import fr.antoinehory.divination.viewmodels.MAX_DICE_COUNT_VM
import fr.antoinehory.divination.viewmodels.MAX_TOTAL_DICE_IN_SET
import fr.antoinehory.divination.viewmodels.UiEvent
import kotlinx.coroutines.flow.collectLatest
import kotlin.math.cos
import kotlin.math.sin

/**
 * Maximum allowed count for a single type of dice in a configuration.
 */
const val MAX_DICE_COUNT = MAX_DICE_COUNT_VM

private data class DicePresetSpec(
    val id: String,
    @param:StringRes val labelRes: Int,
    val configs: List<Pair<DiceType, Int>>
)

private val DICE_EDITOR_PRESETS = listOf(
    DicePresetSpec(
        id = "classic_2d6",
        labelRes = R.string.dice_preset_classic_2d6,
        configs = listOf(DiceType.D6 to 2)
    ),
    DicePresetSpec(
        id = "d20_adventurer",
        labelRes = R.string.dice_preset_d20_adventurer,
        configs = listOf(DiceType.D20 to 1, DiceType.D6 to 1)
    ),
    DicePresetSpec(
        id = "dnd_full",
        labelRes = R.string.dice_preset_dnd_full,
        configs = listOf(
            DiceType.D4 to 1,
            DiceType.D6 to 1,
            DiceType.D8 to 1,
            DiceType.D10 to 1,
            DiceType.D12 to 1,
            DiceType.D20 to 1
        )
    ),
    DicePresetSpec(
        id = "yahtzee_5d6",
        labelRes = R.string.dice_preset_yahtzee_5d6,
        configs = listOf(DiceType.D6 to 5)
    )
)

/**
 * Composable screen for creating or editing a dice set using a direct polyhedra grid,
 * quick presets, dynamic sum-range summary, and direct count input dialog (Lot UX-2.4).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateEditDiceSetScreen(
    onNavigateBack: () -> Unit,
    diceSetId: String?,
    viewModel: CreateEditDiceSetViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val currentSetName by viewModel.setName.collectAsStateWithLifecycle()
    val diceConfigs by viewModel.diceConfigs.collectAsStateWithLifecycle()
    val saveErrorId by viewModel.saveError.collectAsStateWithLifecycle()

    val screenTitle = if (diceSetId == null) {
        stringResource(id = R.string.create_dice_set_screen_title)
    } else {
        stringResource(id = R.string.edit_dice_set_screen_title)
    }
    val defaultNewSetName = stringResource(id = R.string.default_new_dice_set_name)

    var setNameFieldValue by remember(currentSetName, defaultNewSetName) {
        mutableStateOf(TextFieldValue(currentSetName, TextRange(currentSetName.length)))
    }
    var selectAllOnNextFocus by rememberSaveable(diceSetId) {
        mutableStateOf(diceSetId == null && currentSetName == defaultNewSetName)
    }
    var dialogDiceTypeName by rememberSaveable { mutableStateOf<String?>(null) }
    val dialogDiceType = dialogDiceTypeName?.let { runCatching { DiceType.valueOf(it) }.getOrNull() }

    LaunchedEffect(viewModel) {
        viewModel.uiEvents.collectLatest { event ->
            when (event) {
                is UiEvent.ShowToast -> {
                    val message = if (event.args.isEmpty()) {
                        resources.getString(event.messageResId)
                    } else {
                        resources.getString(event.messageResId, *event.args.toTypedArray())
                    }
                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    LaunchedEffect(viewModel) {
        viewModel.navigateBackEvent.collectLatest {
            onNavigateBack()
        }
    }

    LaunchedEffect(currentSetName, defaultNewSetName) {
        if (currentSetName != setNameFieldValue.text) {
            setNameFieldValue = TextFieldValue(currentSetName, TextRange(currentSetName.length))
            if (diceSetId == null && currentSetName == defaultNewSetName) {
                selectAllOnNextFocus = true
            }
        }
    }

    val countsByType = remember(diceConfigs) {
        diceConfigs.associate { it.diceType to it.count }
    }
    val totalDiceCount = remember(diceConfigs) { diceConfigs.sumOf { it.count } }
    val minSum = totalDiceCount
    val maxSum = remember(diceConfigs) { diceConfigs.sumOf { it.count * it.diceType.sides } }
    val gridState = rememberLazyGridState()
    val presetsListState = rememberLazyListState()
    val layoutDirection = LocalLayoutDirection.current

    dialogDiceType?.let { targetType ->
        DirectDiceCountDialog(
            diceType = targetType,
            initialCount = countsByType[targetType] ?: 0,
            onConfirm = { newCount ->
                if (viewModel.setDiceCountForType(targetType, newCount)) {
                    dialogDiceTypeName = null
                }
            },
            onDismiss = { dialogDiceTypeName = null }
        )
    }

    MysticBackdrop(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = Color.Transparent,
            topBar = {
                Column {
                    CenterAlignedTopAppBar(
                        title = {
                            Text(
                                screenTitle,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = OrakniumGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent,
                            titleContentColor = OrakniumGold,
                            navigationIconContentColor = OrakniumGold,
                            actionIconContentColor = OrakniumGold
                        ),
                        navigationIcon = {
                            IconButton(onClick = onNavigateBack) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = stringResource(R.string.navigate_back_desc)
                                )
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = { viewModel.saveDiceSet() },
                                enabled = !isLoading
                            ) {
                                Icon(Icons.Filled.Done, stringResource(R.string.save_dice_set_desc))
                            }
                        }
                    )
                    HorizontalDivider(color = OrakniumGold.copy(alpha = 0.16f))
                }
            },
            bottomBar = {
                Surface(
                    color = OrakniumSurfaceElevated.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, OrakniumGold.copy(alpha = 0.16f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(
                                WindowInsets.safeDrawing.only(
                                    WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom
                                )
                            )
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Button(
                            onClick = { viewModel.saveDiceSet() },
                            enabled = !isLoading,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = OrakniumGold,
                                contentColor = Color(0xFF1A0A00)
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Done,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(id = R.string.dice_editor_save_button),
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        ) { paddingValues ->
            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = OrakniumGold)
                }
                return@Scaffold
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .consumeWindowInsets(paddingValues)
            ) {
                val columns = if (maxWidth >= 600.dp) 4 else 2

                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    state = gridState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp + paddingValues.calculateStartPadding(layoutDirection),
                        top = 14.dp + paddingValues.calculateTopPadding(),
                        end = 16.dp + paddingValues.calculateEndPadding(layoutDirection),
                        bottom = 20.dp + paddingValues.calculateBottomPadding()
                    ),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item(
                        key = "set_name_field",
                        contentType = "set_name_field",
                        span = { GridItemSpan(maxLineSpan) }
                    ) {
                        Column {
                            OutlinedTextField(
                                value = setNameFieldValue,
                                onValueChange = {
                                    setNameFieldValue = it
                                    viewModel.updateSetName(it.text)
                                    if (selectAllOnNextFocus && it.text != defaultNewSetName) {
                                        selectAllOnNextFocus = false
                                    }
                                },
                                label = { Text(stringResource(R.string.dice_set_name_label)) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .onFocusChanged { focusState ->
                                        if (focusState.isFocused && selectAllOnNextFocus && setNameFieldValue.text == defaultNewSetName) {
                                            setNameFieldValue = setNameFieldValue.copy(
                                                selection = TextRange(0, setNameFieldValue.text.length)
                                            )
                                            selectAllOnNextFocus = false
                                        }
                                    },
                                singleLine = true,
                                isError = saveErrorId == R.string.error_set_name_empty
                            )
                            if (saveErrorId == R.string.error_set_name_empty) {
                                Text(
                                    text = stringResource(id = R.string.error_set_name_empty),
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(start = 16.dp, top = 4.dp)
                                )
                            }
                        }
                    }

                    item(
                        key = "dynamic_summary_badge",
                        contentType = "dynamic_summary_badge",
                        span = { GridItemSpan(maxLineSpan) }
                    ) {
                        val isMissingDiceError = saveErrorId == R.string.error_no_dice_configs && totalDiceCount == 0
                        val summaryText = when {
                            totalDiceCount == 0 -> stringResource(id = R.string.dice_editor_summary_empty)
                            totalDiceCount == 1 -> stringResource(id = R.string.dice_editor_summary_single_fmt, maxSum)
                            else -> stringResource(id = R.string.dice_editor_summary_fmt, totalDiceCount, minSum, maxSum)
                        }
                        val formulaPreview = remember(diceConfigs) {
                            diceConfigs.joinToString(" + ") { it.displayConfig }
                        }

                        MysticCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 16.dp,
                            borderColor = if (isMissingDiceError) {
                                MaterialTheme.colorScheme.error
                            } else {
                                OrakniumGold.copy(alpha = if (totalDiceCount > 0) 0.5f else 0.25f)
                            },
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Text(
                                text = summaryText,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = when {
                                    isMissingDiceError -> MaterialTheme.colorScheme.error
                                    totalDiceCount > 0 -> OrakniumGold
                                    else -> OrakniumTextSecondary
                                }
                            )
                            if (formulaPreview.isNotBlank()) {
                                Text(
                                    text = formulaPreview,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OrakniumTextSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            } else if (isMissingDiceError) {
                                Text(
                                    text = stringResource(id = R.string.error_no_dice_configs_suffix),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }

                    item(
                        key = "quick_presets_row",
                        contentType = "quick_presets_row",
                        span = { GridItemSpan(maxLineSpan) }
                    ) {
                        Column(modifier = Modifier.padding(top = 4.dp)) {
                            Text(
                                text = stringResource(id = R.string.dice_editor_presets_label),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = OrakniumGold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            LazyRow(
                                state = presetsListState,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(
                                    items = DICE_EDITOR_PRESETS,
                                    key = { it.id },
                                    contentType = { "dice_preset_chip" }
                                ) { preset ->
                                    val isSelected = diceConfigs.map { it.diceType to it.count } == preset.configs
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = {
                                            viewModel.applyPreset(
                                                preset.configs.map { (type, count) ->
                                                    DiceConfig(diceType = type, count = count)
                                                }
                                            )
                                        },
                                        label = { Text(stringResource(id = preset.labelRes)) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = OrakniumGold.copy(alpha = 0.2f),
                                            selectedLabelColor = OrakniumGold,
                                            containerColor = OrakniumSurfaceElevated.copy(alpha = 0.65f),
                                            labelColor = OrakniumTextPrimary
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = isSelected,
                                            borderColor = OrakniumGold.copy(alpha = 0.28f),
                                            selectedBorderColor = OrakniumGold
                                        )
                                    )
                                }
                            }
                        }
                    }

                    item(
                        key = "polyhedra_header",
                        contentType = "polyhedra_header",
                        span = { GridItemSpan(maxLineSpan) }
                    ) {
                        Column(modifier = Modifier.padding(top = 4.dp)) {
                            Text(
                                text = stringResource(id = R.string.dice_editor_polyhedra_label),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = OrakniumGold
                            )
                            Text(
                                text = stringResource(id = R.string.dice_editor_tap_count_hint),
                                style = MaterialTheme.typography.bodySmall,
                                color = OrakniumTextSecondary
                            )
                        }
                    }

                    items(
                        items = DiceType.entries,
                        key = { it.name },
                        contentType = { "polyhedron_tile" }
                    ) { diceType ->
                        val count = countsByType[diceType] ?: 0
                        PolyhedronEditorTile(
                            diceType = diceType,
                            count = count,
                            canIncrement = count < MAX_DICE_COUNT && totalDiceCount < MAX_TOTAL_DICE_IN_SET,
                            onIncrement = { viewModel.incrementDiceType(diceType) },
                            onDecrement = { viewModel.decrementDiceType(diceType) },
                            onCountClick = { dialogDiceTypeName = diceType.name }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PolyhedronEditorTile(
    diceType: DiceType,
    count: Int,
    canIncrement: Boolean,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onCountClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isActive = count > 0
    val shape = RoundedCornerShape(16.dp)
    val borderColor = if (isActive) OrakniumGold else OrakniumGold.copy(alpha = 0.24f)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = OrakniumSurfaceElevated.copy(alpha = if (isActive) 0.94f else 0.62f),
        border = BorderStroke(if (isActive) 1.5.dp else 1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PolyhedronMiniBadge(
                diceType = diceType,
                isActive = isActive,
                modifier = Modifier
                    .size(54.dp)
                    .clickable(role = Role.Button, onClick = onIncrement)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onDecrement,
                    enabled = count > 0,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Remove,
                        contentDescription = stringResource(R.string.decrement_dice_count_desc),
                        tint = if (count > 0) OrakniumTextPrimary else OrakniumTextSecondary.copy(alpha = 0.4f),
                        modifier = Modifier.size(18.dp)
                    )
                }

                Surface(
                    onClick = onCountClick,
                    shape = RoundedCornerShape(10.dp),
                    color = if (isActive) OrakniumGold.copy(alpha = 0.16f) else OrakniumSurface.copy(alpha = 0.65f),
                    border = BorderStroke(
                        1.dp,
                        if (isActive) OrakniumGold.copy(alpha = 0.6f) else OrakniumGold.copy(alpha = 0.2f)
                    ),
                    modifier = Modifier.clip(RoundedCornerShape(10.dp))
                ) {
                    Text(
                        text = count.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isActive) OrakniumGold else OrakniumTextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }

                IconButton(
                    onClick = onIncrement,
                    enabled = canIncrement,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = stringResource(R.string.increment_dice_count_desc),
                        tint = if (canIncrement) OrakniumGold else OrakniumTextSecondary.copy(alpha = 0.4f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PolyhedronMiniBadge(
    diceType: DiceType,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val accent = if (isActive) OrakniumGold else OrakniumTextSecondary.copy(alpha = 0.65f)
    Box(
        modifier = modifier.drawWithCache {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f
            val r = (size.minDimension / 2f) - 2.dp.toPx()

            val bodyBrush = Brush.linearGradient(
                colors = if (isActive) {
                    listOf(OrakniumSurfaceElevated, OrakniumSurface)
                } else {
                    listOf(OrakniumSurface.copy(alpha = 0.85f), OrakniumSurface.copy(alpha = 0.55f))
                },
                start = Offset.Zero,
                end = Offset(w, h)
            )
            val borderBrush = Brush.linearGradient(
                colors = listOf(accent, OrakniumDarkGold.copy(alpha = if (isActive) 0.9f else 0.45f)),
                start = Offset.Zero,
                end = Offset(w, h)
            )
            val stroke = Stroke(width = if (isActive) 1.8.dp.toPx() else 1.2.dp.toPx())
            val cornerPx = 10.dp.toPx()

            val polyPath: Path? = when (diceType) {
                DiceType.D3, DiceType.D4 -> buildMiniPolygonPath(cx, cy, r, sides = 3)
                DiceType.D8 -> buildMiniPolygonPath(cx, cy, r, sides = 4)
                DiceType.D10 -> buildMiniKitePath(cx, cy, r)
                DiceType.D12 -> buildMiniPolygonPath(cx, cy, r, sides = 5)
                DiceType.D20 -> buildMiniPolygonPath(cx, cy, r, sides = 6)
                DiceType.D2, DiceType.D6 -> null
            }

            onDrawBehind {
                when (diceType) {
                    DiceType.D2 -> {
                        drawCircle(brush = bodyBrush, radius = r, center = Offset(cx, cy))
                        drawCircle(brush = borderBrush, radius = r, center = Offset(cx, cy), style = stroke)
                    }
                    DiceType.D6 -> {
                        val pad = 3.dp.toPx()
                        val rectSize = Size(w - pad * 2f, h - pad * 2f)
                        drawRoundRect(
                            brush = bodyBrush,
                            topLeft = Offset(pad, pad),
                            size = rectSize,
                            cornerRadius = CornerRadius(cornerPx, cornerPx)
                        )
                        drawRoundRect(
                            brush = borderBrush,
                            topLeft = Offset(pad, pad),
                            size = rectSize,
                            cornerRadius = CornerRadius(cornerPx, cornerPx),
                            style = stroke
                        )
                    }
                    else -> {
                        polyPath?.let { path ->
                            drawPath(path = path, brush = bodyBrush)
                            drawPath(path = path, brush = borderBrush, style = stroke)
                        }
                    }
                }
            }
        },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = diceType.displayName,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = if (isActive) OrakniumGold else OrakniumTextSecondary
        )
    }
}

@Composable
private fun DirectDiceCountDialog(
    diceType: DiceType,
    initialCount: Int,
    onConfirm: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var countText by remember(diceType, initialCount) {
        mutableStateOf(if (initialCount > 0) initialCount.toString() else "")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = OrakniumSurfaceElevated,
        title = {
            Text(
                text = stringResource(id = R.string.dice_editor_count_dialog_title, diceType.displayName),
                color = OrakniumGold,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            OutlinedTextField(
                value = countText,
                onValueChange = { input ->
                    if (input.isEmpty()) {
                        countText = ""
                    } else if (input.all { it.isDigit() }) {
                        val parsed = input.toLongOrNull()
                        countText = if (parsed != null && parsed <= MAX_DICE_COUNT_VM) {
                            input
                        } else {
                            MAX_DICE_COUNT_VM.toString()
                        }
                    }
                },
                label = { Text(stringResource(id = R.string.quantity_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val parsed = countText.toIntOrNull() ?: 0
                    onConfirm(parsed.coerceAtLeast(0))
                }
            ) {
                Text(
                    text = stringResource(id = R.string.update_button),
                    color = OrakniumGold,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(id = R.string.cancel),
                    color = OrakniumTextSecondary
                )
            }
        }
    )
}

private fun buildMiniPolygonPath(
    cx: Float,
    cy: Float,
    radius: Float,
    sides: Int
): Path = Path().apply {
    val startAngleDeg = -90f
    for (i in 0 until sides) {
        val angleRad = Math.toRadians((startAngleDeg + i * (360f / sides)).toDouble())
        val x = cx + radius * cos(angleRad).toFloat()
        val y = cy + radius * sin(angleRad).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

private fun buildMiniKitePath(cx: Float, cy: Float, radius: Float): Path = Path().apply {
    moveTo(cx, cy - radius)
    lineTo(cx + radius * 0.86f, cy - radius * 0.10f)
    lineTo(cx, cy + radius)
    lineTo(cx - radius * 0.86f, cy - radius * 0.10f)
    close()
}

@Preview(showBackground = true)
@Composable
fun CreateEditDiceSetScreenPreview() {
    DivinationAppTheme {
        MysticBackdrop {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PolyhedronEditorTile(
                    diceType = DiceType.D20,
                    count = 1,
                    canIncrement = true,
                    onIncrement = {},
                    onDecrement = {},
                    onCountClick = {},
                    modifier = Modifier.weight(1f)
                )
                PolyhedronEditorTile(
                    diceType = DiceType.D6,
                    count = 2,
                    canIncrement = true,
                    onIncrement = {},
                    onDecrement = {},
                    onCountClick = {},
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
