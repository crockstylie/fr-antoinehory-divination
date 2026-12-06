package fr.antoinehory.divination.ui.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.data.model.DiceConfig
import fr.antoinehory.divination.data.model.DiceSet
import fr.antoinehory.divination.data.model.DiceType
import fr.antoinehory.divination.ui.theme.DivinationAppTheme
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary

/**
 * Simplified MysticCard displaying a [DiceSet] with 1-tap card activation, 1-tap favorite toggle,
 * Active badge, and a `⋮` overflow menu for Edit, Duplicate, and Delete (Lot UX-2.3).
 */
@Composable
fun DiceSetItemCard(
    diceSet: DiceSet,
    onLaunch: () -> Unit,
    onToggleFavorite: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onCopy: () -> Unit,
    modifier: Modifier = Modifier,
    isActive: Boolean = false
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(18.dp)
    val borderColor = when {
        isActive -> OrakniumGold
        diceSet.isFavorite -> OrakniumGold.copy(alpha = 0.55f)
        else -> OrakniumGold.copy(alpha = 0.25f)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
            .clip(shape)
            .clickable(
                role = Role.Button,
                onClickLabel = stringResource(R.string.dice_set_launch_set_desc),
                onClick = onLaunch
            ),
        shape = shape,
        color = OrakniumSurfaceElevated.copy(alpha = if (isActive) 0.92f else 0.72f),
        border = BorderStroke(if (isActive) 1.5.dp else 1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = diceSet.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isActive) OrakniumGold else OrakniumTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (isActive) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = OrakniumGold.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, OrakniumGold.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = stringResource(id = R.string.dice_set_active_badge),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = OrakniumGold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = diceSet.summaryDisplay,
                    style = MaterialTheme.typography.bodyMedium,
                    color = OrakniumTextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(onClick = onToggleFavorite, modifier = Modifier.size(40.dp)) {
                Icon(
                    imageVector = if (diceSet.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = stringResource(
                        if (diceSet.isFavorite) R.string.dice_set_remove_from_favorites
                        else R.string.dice_set_add_to_favorites
                    ),
                    tint = OrakniumGold
                )
            }

            Box {
                IconButton(onClick = { menuExpanded = true }, modifier = Modifier.size(40.dp)) {
                    Icon(
                        imageVector = Icons.Filled.MoreVert,
                        contentDescription = stringResource(R.string.dice_set_more_actions_desc),
                        tint = OrakniumTextPrimary
                    )
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    modifier = Modifier
                        .background(OrakniumSurfaceElevated)
                        .border(BorderStroke(1.dp, OrakniumGold.copy(alpha = 0.45f)))
                ) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stringResource(R.string.dice_set_action_edit),
                                color = OrakniumTextPrimary
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Filled.Edit, contentDescription = null, tint = OrakniumGold)
                        },
                        onClick = {
                            menuExpanded = false
                            onEdit()
                        }
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stringResource(R.string.dice_set_action_duplicate),
                                color = OrakniumTextPrimary
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Filled.ContentCopy, contentDescription = null, tint = OrakniumCyan)
                        },
                        onClick = {
                            menuExpanded = false
                            onCopy()
                        }
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stringResource(R.string.dice_set_action_delete),
                                color = MaterialTheme.colorScheme.error
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Filled.Delete,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "DiceSetItemCard Preview")
@Composable
fun DiceSetItemCardPreview() {
    val previewSet = DiceSet(
        id = 1,
        name = "Carte de Test",
        diceConfigs = listOf(
            DiceConfig(diceType = DiceType.D20, count = 1),
            DiceConfig(diceType = DiceType.D6, count = 2)
        ),
        isFavorite = true
    )
    DivinationAppTheme {
        MysticBackdrop {
            DiceSetItemCard(
                diceSet = previewSet,
                onLaunch = { },
                onToggleFavorite = { },
                onEdit = { },
                onDelete = { },
                onCopy = { },
                isActive = true,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Preview(showBackground = true, name = "DiceSetItemCard Not Favorite Preview")
@Composable
fun DiceSetItemCardNotFavoritePreview() {
    val previewSet = DiceSet(
        id = 2,
        name = "Autre Carte",
        diceConfigs = listOf(DiceConfig(diceType = DiceType.D10, count = 3)),
        isFavorite = false
    )
    DivinationAppTheme {
        MysticBackdrop {
            DiceSetItemCard(
                diceSet = previewSet,
                onLaunch = { },
                onToggleFavorite = { },
                onEdit = { },
                onDelete = { },
                onCopy = { },
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}
