package com.example.expensetracker.ui.diary

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.expensetracker.R
import com.example.expensetracker.data.DiaryMemory
import com.example.expensetracker.data.Mood
import com.example.expensetracker.data.SizeChoice
import com.example.expensetracker.util.formatDateTime

@Composable
internal fun MemoryCard(
    memory: DiaryMemory,
    size: SizeChoice,
    onOpen: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val isLarge = size == SizeChoice.LARGE
    val date = remember(memory.createdAt) { formatDateTime(memory.createdAt) }
    val favoriteDescription = if (memory.isFavorite) R.string.diary_unmark_favorite else R.string.diary_mark_favorite

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().clickable(
                onClickLabel = stringResource(R.string.diary_edit_memory),
                role = Role.Button,
                onClick = onOpen
            ).padding(if (isLarge) 20.dp else 12.dp),
            verticalArrangement = Arrangement.spacedBy(if (isLarge) 12.dp else 6.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    val titleStyle = if (isLarge) {
                        MaterialTheme.typography.titleLarge
                    } else {
                        MaterialTheme.typography.titleMedium
                    }
                    Text(
                        text = memory.title,
                        style = titleStyle.copy(textDirection = TextDirection.Content),
                        maxLines = if (isLarge) 3 else 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = date,
                        style = MaterialTheme.typography.labelMedium.copy(textDirection = TextDirection.Ltr),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconToggleButton(
                    checked = memory.isFavorite,
                    onCheckedChange = { onToggleFavorite() },
                    modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                ) {
                    Icon(
                        imageVector = if (memory.isFavorite) Icons.Default.Star else Icons.Outlined.Star,
                        contentDescription = stringResource(favoriteDescription),
                        tint = if (memory.isFavorite) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
            val bodyStyle = if (isLarge) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.bodyMedium
            Text(
                text = memory.body,
                style = bodyStyle.copy(textDirection = TextDirection.Content),
                maxLines = if (isLarge) 5 else 2,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(memory.mood.emoji, modifier = Modifier.clearAndSetSemantics {})
                        Text(stringResource(memory.mood.labelResource()), style = MaterialTheme.typography.labelLarge)
                    }
                }
                if (memory.isFavorite) {
                    Text(
                        text = stringResource(R.string.diary_favorite),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@StringRes
internal fun Mood.labelResource(): Int = when (this) {
    Mood.SAD -> R.string.diary_mood_sad
    Mood.NORMAL -> R.string.diary_mood_normal
    Mood.HAPPY -> R.string.diary_mood_happy
}
