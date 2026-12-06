package fr.antoinehory.divination.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.data.model.DiceConfig
import fr.antoinehory.divination.data.model.DiceSet
import fr.antoinehory.divination.data.model.DiceType
import fr.antoinehory.divination.ui.theme.DivinationAppTheme
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary

/**
 * Elevated MysticCard displaying a [DiceSet] with favorite, copy, edit, delete, and launch controls.
 */
@Composable
fun DiceSetItemCard(
    diceSet: DiceSet,
    onLaunch: () -> Unit,
    onToggleFavorite: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onCopy: () -> Unit,
    modifier: Modifier = Modifier
) {
    MysticCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        cornerRadius = 18.dp,
        borderColor = if (diceSet.isFavorite) OrakniumGold.copy(alpha = 0.65f) else OrakniumGold.copy(alpha = 0.28f),
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = diceSet.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumTextPrimary
                )
                Text(
                    text = diceSet.summaryDisplay,
                    style = MaterialTheme.typography.bodyMedium,
                    color = OrakniumTextSecondary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Surface(
                onClick = onLaunch,
                shape = CircleShape,
                color = OrakniumGold,
                contentColor = Color(0xFF1A0A00),
                modifier = Modifier.size(44.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = stringResource(R.string.dice_set_launch_set_desc),
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        HorizontalDivider(
            color = OrakniumGold.copy(alpha = 0.16f),
            modifier = Modifier.padding(top = 12.dp, bottom = 6.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onToggleFavorite, modifier = Modifier.size(42.dp)) {
                Icon(
                    imageVector = if (diceSet.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = stringResource(
                        if (diceSet.isFavorite) R.string.dice_set_remove_from_favorites
                        else R.string.dice_set_add_to_favorites
                    ),
                    tint = OrakniumGold
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = onCopy, modifier = Modifier.size(42.dp)) {
                    Icon(
                        imageVector = Icons.Filled.ContentCopy,
                        contentDescription = stringResource(R.string.copy_dice_set_desc),
                        tint = OrakniumCyan
                    )
                }
                IconButton(onClick = onEdit, modifier = Modifier.size(42.dp)) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = stringResource(R.string.dice_set_edit_set_desc),
                        tint = OrakniumGold
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(42.dp)) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = stringResource(R.string.dice_set_delete_set_desc),
                        tint = MaterialTheme.colorScheme.error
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
