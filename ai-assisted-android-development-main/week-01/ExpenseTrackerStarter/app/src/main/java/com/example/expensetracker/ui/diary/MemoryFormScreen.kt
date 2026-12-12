package com.example.expensetracker.ui.diary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.example.expensetracker.R
import com.example.expensetracker.data.Mood

@Composable
fun MemoryFormScreen(
    state: MemoryFormUiState,
    onTitleChange: (String) -> Unit,
    onBodyChange: (String) -> Unit,
    onMoodChange: (Mood) -> Unit,
    onToggleFavorite: () -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit
) {
    val heading = if (state.mode == MemoryFormMode.EDIT) R.string.diary_edit_memory else R.string.diary_add_memory
    val scrollState = rememberScrollState()
    val errorMessage = when (state.storageError) {
        MemoryFormError.STORAGE_READ -> R.string.diary_read_error
        MemoryFormError.STORAGE_WRITE -> R.string.diary_save_error
        null -> null
    }
    val snackbar = remember { SnackbarHostState() }
    ShowDiaryErrorSnackbar(
        snackbar,
        if (state.draft != null && errorMessage != null) stringResource(errorMessage) else null
    )
    LaunchedEffect(state.titleRequired, state.bodyRequired) {
        if (state.titleRequired || state.bodyRequired) scrollState.animateScrollTo(0)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize().imePadding(),
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
                Column(
                    modifier = Modifier.fillMaxWidth().windowInsetsPadding(
                        WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(
                            onClick = onBack,
                            enabled = !state.isSaving && state.status != MemoryFormStatus.SAVED
                        ) {
                            Text(stringResource(R.string.diary_back))
                        }
                        TextButton(onClick = onSave, enabled = state.canSave) {
                            Text(stringResource(R.string.diary_save))
                        }
                    }
                    Text(
                        text = stringResource(heading),
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                            .semantics { heading() },
                        style = MaterialTheme.typography.headlineSmall
                    )
                    if (state.isSaving) {
                        Text(
                            text = stringResource(R.string.diary_saving),
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
                                .semantics { liveRegion = LiveRegionMode.Polite },
                            style = MaterialTheme.typography.bodyMedium
                        )
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding).consumeWindowInsets(innerPadding)
                .verticalScroll(scrollState).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (state.status == MemoryFormStatus.LOADING) {
                Text("در حال خواندن خاطره", style = MaterialTheme.typography.bodyMedium)
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            if (errorMessage != null) DiaryErrorMessage(errorMessage)
            val draft = state.draft ?: return@Column
            Text(
                text = stringResource(R.string.diary_memory_details),
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.titleMedium
            )
            OutlinedTextField(
                value = draft.title,
                onValueChange = onTitleChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.diary_title)) },
                textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Content),
                enabled = state.canSave,
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                isError = state.titleRequired,
                supportingText = if (state.titleRequired) {
                    { RequiredFieldMessage(R.string.diary_title_required) }
                } else {
                    null
                }
            )
            OutlinedTextField(
                value = draft.body,
                onValueChange = onBodyChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.diary_body)) },
                textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Content),
                enabled = state.canSave,
                minLines = 4,
                maxLines = 10,
                isError = state.bodyRequired,
                supportingText = if (state.bodyRequired) {
                    { RequiredFieldMessage(R.string.diary_body_required) }
                } else {
                    null
                }
            )
            MoodSelection(draft.mood, state.canSave, onMoodChange)
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).toggleable(
                    value = draft.isFavorite,
                    enabled = state.canSave,
                    role = Role.Switch,
                    onValueChange = { onToggleFavorite() }
                ).padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(stringResource(R.string.diary_favorite), style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = stringResource(R.string.diary_favorite_help),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = draft.isFavorite, enabled = state.canSave, onCheckedChange = null)
            }
            Button(onClick = onSave, enabled = state.canSave, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.diary_save_memory))
            }
        }
    }
}

@Composable
private fun RequiredFieldMessage(message: Int) {
    Text(
        text = stringResource(message),
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
    )
}

@Composable
private fun MoodSelection(selectedMood: Mood, enabled: Boolean, onMoodChange: (Mood) -> Unit) {
    Column {
        Text(stringResource(R.string.diary_mood), style = MaterialTheme.typography.titleMedium)
        Column(
            modifier = Modifier.fillMaxWidth().selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            for (mood in Mood.entries) {
                FilterChip(
                    selected = mood == selectedMood,
                    onClick = { onMoodChange(mood) },
                    enabled = enabled,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    leadingIcon = { Text(mood.emoji, modifier = Modifier.clearAndSetSemantics {}) },
                    label = { Text(stringResource(mood.labelResource())) }
                )
            }
        }
    }
}
