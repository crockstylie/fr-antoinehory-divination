package fr.antoinehory.divination.ui.divination

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.ui.common.MysticCard
import fr.antoinehory.divination.ui.theme.OrakniumBackground
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumEmerald
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumSurface
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary

/**
 * Optional intention / question input card shown before starting a divination reading
 * so the user's question is saved straight into the Personal Grimoire.
 */
@Composable
fun GrimoireQuestionInputCard(
    questionText: String,
    onQuestionChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    MysticCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 18.dp,
        borderColor = OrakniumGold.copy(alpha = 0.30f),
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.EditNote,
                contentDescription = null,
                tint = OrakniumGold,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(id = R.string.grimoire_question_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = OrakniumGold
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = questionText,
            onValueChange = onQuestionChange,
            placeholder = {
                Text(
                    text = stringResource(id = R.string.grimoire_question_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = OrakniumTextSecondary.copy(alpha = 0.78f)
                )
            },
            trailingIcon = {
                if (questionText.isNotEmpty()) {
                    IconButton(onClick = { onQuestionChange("") }) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = stringResource(id = R.string.grimoire_question_clear_desc),
                            tint = OrakniumTextSecondary
                        )
                    }
                }
            },
            maxLines = 3,
            shape = RoundedCornerShape(14.dp),
            colors = grimoireTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/**
 * Interactive Personal Grimoire card displayed on completed or replayed readings to star favorites,
 * refine the question, and save personal reflections offline in Room.
 */
@Composable
fun ReadingGrimoireCard(
    entryState: GrimoireEntryUiState,
    onToggleFavorite: () -> Unit,
    onQuestionChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onSaveEdits: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (entryState.readingId == null) return

    MysticCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 18.dp,
        borderColor = if (entryState.isFavorite) {
            OrakniumGold.copy(alpha = 0.62f)
        } else {
            OrakniumCyan.copy(alpha = 0.34f)
        },
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Outlined.BookmarkBorder,
                    contentDescription = null,
                    tint = OrakniumGold,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(id = R.string.grimoire_entry_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumGold
                )
                if (entryState.isFavorite) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = OrakniumGold.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, OrakniumGold.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = stringResource(id = R.string.grimoire_favorite_badge),
                            style = MaterialTheme.typography.labelSmall,
                            color = OrakniumGold,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (entryState.isFavorite) {
                        Icons.Outlined.Star
                    } else {
                        Icons.Outlined.StarOutline
                    },
                    contentDescription = stringResource(id = R.string.grimoire_favorite_toggle_desc),
                    tint = if (entryState.isFavorite) OrakniumGold else OrakniumTextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = entryState.questionInput,
            onValueChange = onQuestionChange,
            label = {
                Text(
                    text = stringResource(id = R.string.grimoire_question_title),
                    style = MaterialTheme.typography.labelMedium
                )
            },
            placeholder = {
                Text(
                    text = stringResource(id = R.string.grimoire_question_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = OrakniumTextSecondary.copy(alpha = 0.72f)
                )
            },
            maxLines = 3,
            shape = RoundedCornerShape(14.dp),
            colors = grimoireTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = entryState.noteInput,
            onValueChange = onNoteChange,
            label = {
                Text(
                    text = stringResource(id = R.string.grimoire_note_label),
                    style = MaterialTheme.typography.labelMedium
                )
            },
            placeholder = {
                Text(
                    text = stringResource(id = R.string.grimoire_note_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = OrakniumTextSecondary.copy(alpha = 0.72f)
                )
            },
            minLines = 3,
            maxLines = 6,
            shape = RoundedCornerShape(14.dp),
            colors = grimoireTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (entryState.justSaved && !entryState.hasUnsavedChanges) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = OrakniumEmerald,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(id = R.string.grimoire_saved_badge),
                        style = MaterialTheme.typography.labelMedium,
                        color = OrakniumEmerald,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            } else {
                Spacer(modifier = Modifier.width(1.dp))
            }

            Button(
                onClick = onSaveEdits,
                enabled = entryState.hasUnsavedChanges,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = OrakniumGold,
                    contentColor = OrakniumBackground,
                    disabledContainerColor = OrakniumSurfaceElevated,
                    disabledContentColor = OrakniumTextSecondary.copy(alpha = 0.55f)
                )
            ) {
                Text(
                    text = stringResource(id = R.string.grimoire_save_button),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun grimoireTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = OrakniumGold,
    unfocusedBorderColor = OrakniumGold.copy(alpha = 0.32f),
    focusedContainerColor = OrakniumSurfaceElevated.copy(alpha = 0.55f),
    unfocusedContainerColor = OrakniumSurface.copy(alpha = 0.55f),
    focusedTextColor = OrakniumTextPrimary,
    unfocusedTextColor = OrakniumTextPrimary,
    focusedLabelColor = OrakniumGold,
    unfocusedLabelColor = OrakniumTextSecondary,
    cursorColor = OrakniumGold
)
