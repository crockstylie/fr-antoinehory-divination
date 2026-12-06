package fr.antoinehory.divination.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.antoinehory.divination.R
import fr.antoinehory.divination.data.model.DiceConfig
import fr.antoinehory.divination.data.model.DiceType
import fr.antoinehory.divination.ui.theme.DivinationAppTheme
import fr.antoinehory.divination.viewmodels.CreateEditDiceSetViewModel
import fr.antoinehory.divination.viewmodels.UiEvent
import kotlinx.coroutines.flow.collectLatest

/**
 * Maximum allowed count for a single type of dice in a configuration.
 */
const val MAX_DICE_COUNT = 1000

/**
 * Composable screen for creating a new dice set or editing an existing one.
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

    val selectedDiceTypeForInput by viewModel.currentDiceTypeForInput.collectAsStateWithLifecycle()
    val selectedDiceCountStringForInput by viewModel.currentDiceCountStringForInput.collectAsStateWithLifecycle()
    val editingConfigIndexVm by viewModel.editingConfigIndex.collectAsStateWithLifecycle()

    val screenTitle = if (diceSetId == null) {
        stringResource(id = R.string.create_dice_set_screen_title)
    } else {
        stringResource(id = R.string.edit_dice_set_screen_title)
    }
    val defaultNewSetName = stringResource(id = R.string.default_new_dice_set_name)

    var setNameFieldValue by remember(currentSetName, defaultNewSetName) {
        mutableStateOf(TextFieldValue(currentSetName, TextRange(currentSetName.length)))
    }
    var selectAllOnNextFocus by remember { mutableStateOf(diceSetId == null && currentSetName == defaultNewSetName) }

    var showAddDiceSection by remember { mutableStateOf(false) }
    var dropdownExpanded by remember { mutableStateOf(false) }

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

    LaunchedEffect(editingConfigIndexVm) {
        if (editingConfigIndexVm != null && !showAddDiceSection) {
            showAddDiceSection = true
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(screenTitle) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.primary,
                    navigationIconContentColor = MaterialTheme.colorScheme.primary,
                    actionIconContentColor = MaterialTheme.colorScheme.primary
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
        }
    ) { paddingValues ->
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .consumeWindowInsets(paddingValues)
                .padding(16.dp),
        ) {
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
                    modifier = Modifier.padding(start = 16.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    stringResource(R.string.dice_configurations_label),
                    style = MaterialTheme.typography.titleMedium
                )
                Button(onClick = {
                    showAddDiceSection = !showAddDiceSection
                    if (showAddDiceSection) {
                        if (editingConfigIndexVm == null) {
                            viewModel.prepareForNewConfig()
                        }
                    } else {
                        viewModel.cancelConfigInput()
                        dropdownExpanded = false
                    }
                }) {
                    Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.add_dice_config_desc))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        if (showAddDiceSection) stringResource(R.string.cancel)
                        else stringResource(R.string.add_dice_button)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))

            if (showAddDiceSection) {
                AddDiceConfigInputSection(
                    selectedDiceType = selectedDiceTypeForInput,
                    onDiceTypeChange = { viewModel.updateDiceTypeForInput(it) },
                    isDropdownExpanded = dropdownExpanded,
                    onDropdownExpandedChange = { expanded -> dropdownExpanded = expanded },
                    selectedDiceCountString = selectedDiceCountStringForInput,
                    onDiceCountChange = { viewModel.updateDiceCountStringForInput(it) },
                    isEditing = editingConfigIndexVm != null,
                    onConfirmClick = {
                        if (viewModel.submitDiceConfig()) {
                            showAddDiceSection = false
                            dropdownExpanded = false
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (diceConfigs.isEmpty()) {
                Text(
                    stringResource(R.string.no_dice_configs_yet) +
                        (if (saveErrorId == R.string.error_no_dice_configs) " " + stringResource(R.string.error_no_dice_configs_suffix) else ""),
                    color = if (saveErrorId == R.string.error_no_dice_configs) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                )
            } else {
                LazyColumn(modifier = Modifier.weight(1f)) {
                    itemsIndexed(
                        items = diceConfigs,
                        key = { _, item -> item.id },
                        contentType = { _, _ -> "dice_config" }
                    ) { index, config ->
                        DiceConfigRow(
                            diceConfig = config,
                            isCurrentlyEditing = editingConfigIndexVm == index,
                            onClick = {
                                viewModel.prepareToEditConfig(index)
                                dropdownExpanded = false
                            },
                            onIncrement = { viewModel.incrementDiceCount(index) },
                            onDecrement = { viewModel.decrementDiceCount(index) },
                            onRemove = { viewModel.removeDiceConfig(index) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AddDiceConfigInputSection(
    selectedDiceType: DiceType,
    onDiceTypeChange: (DiceType) -> Unit,
    isDropdownExpanded: Boolean,
    onDropdownExpandedChange: (Boolean) -> Unit,
    selectedDiceCountString: String,
    onDiceCountChange: (String) -> Unit,
    isEditing: Boolean,
    onConfirmClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.padding(vertical = 8.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onDropdownExpandedChange(!isDropdownExpanded) }
        ) {
            OutlinedTextField(
                value = selectedDiceType.displayName,
                onValueChange = {},
                label = { Text(stringResource(R.string.dice_type_label)) },
                readOnly = true,
                enabled = false,
                trailingIcon = { Icon(Icons.Filled.ArrowDropDown, null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center),
                colors = TextFieldDefaults.colors(
                    disabledTextColor = MaterialTheme.colorScheme.onSurface,
                    disabledContainerColor = Color.Transparent,
                    disabledIndicatorColor = MaterialTheme.colorScheme.outline,
                    disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
            DropdownMenu(
                expanded = isDropdownExpanded,
                onDismissRequest = { onDropdownExpandedChange(false) },
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outline))
            ) {
                DiceType.entries.forEach { type ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                type.displayName,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        },
                        onClick = {
                            onDiceTypeChange(type)
                            onDropdownExpandedChange(false)
                        },
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = selectedDiceCountString,
            onValueChange = onDiceCountChange,
            label = { Text(stringResource(R.string.quantity_label)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onConfirmClick,
            modifier = Modifier.align(Alignment.End)
        ) {
            Text(
                stringResource(
                    if (isEditing) R.string.update_button
                    else R.string.confirm_add_to_set_button
                )
            )
        }
    }
}

@Composable
fun DiceConfigRow(
    diceConfig: DiceConfig,
    isCurrentlyEditing: Boolean,
    onClick: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (isCurrentlyEditing) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
    } else {
        Color.Transparent
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = diceConfig.diceType.displayName,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onDecrement, enabled = diceConfig.count > 1) {
                Icon(Icons.Filled.Remove, contentDescription = stringResource(R.string.decrement_dice_count_desc))
            }
            Text(
                text = diceConfig.count.toString(),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
            IconButton(onClick = onIncrement, enabled = diceConfig.count < MAX_DICE_COUNT) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.increment_dice_count_desc))
            }
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(onClick = onRemove) {
                Icon(Icons.Filled.Delete, stringResource(R.string.remove_dice_config_desc))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CreateEditDiceSetScreenPreview() {
    DivinationAppTheme {
        Text("CreateEditDiceSetScreen Preview")
    }
}
