package com.example.expensetracker.ui.diary

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import com.example.expensetracker.R
import com.example.expensetracker.data.ThemeChoice
import com.example.expensetracker.ui.theme.ExpenseTrackerTheme

@Composable
fun DiaryApp(
    listViewModel: DiaryListViewModel,
    formViewModel: MemoryFormViewModel,
    onDarkThemeChanged: (Boolean) -> Unit
) {
    val listState by listViewModel.uiState.collectAsState()
    val formState by formViewModel.uiState.collectAsState()
    val listScroll = rememberLazyListState()
    val darkTheme = listState.theme == ThemeChoice.DARK
    SideEffect { onDarkThemeChanged(darkTheme) }

    // The form ViewModel owns the route. It survives rotation, but a new process starts at the list.
    val isEditorOpen = formState.mode != null
    var showDiscardDialog by rememberSaveable(formState.draft?.id) { mutableStateOf(false) }
    val onEditorBack: () -> Unit = {
        val current = formViewModel.uiState.value
        if (!current.isSaving && current.status != MemoryFormStatus.SAVED) {
            if (current.isDirty) {
                showDiscardDialog = true
            } else {
                formViewModel.discard()
            }
        }
    }
    BackHandler(enabled = isEditorOpen, onBack = onEditorBack)

    LaunchedEffect(formState.savedMemoryId) {
        if (formState.savedMemoryId != null && formViewModel.consumeSavedMemoryId() != null) {
            if (formState.mode == MemoryFormMode.ADD) listScroll.requestScrollToItem(0)
            // Both ViewModels observe the same repository; the successful write already updated the list.
            formViewModel.discard()
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        ExpenseTrackerTheme(darkTheme = darkTheme, dynamicColor = false) {
            if (isEditorOpen) {
                MemoryFormScreen(
                    state = formState,
                    onTitleChange = formViewModel::setTitle,
                    onBodyChange = formViewModel::setBody,
                    onMoodChange = formViewModel::setMood,
                    onToggleFavorite = formViewModel::toggleFavorite,
                    onSave = formViewModel::save,
                    onBack = onEditorBack
                )
                if (showDiscardDialog && formState.isDirty && !formState.isSaving) {
                    AlertDialog(
                        onDismissRequest = { showDiscardDialog = false },
                        title = { Text(stringResource(R.string.diary_unsaved_title)) },
                        text = { Text(stringResource(R.string.diary_unsaved_message)) },
                        dismissButton = {
                            TextButton(onClick = { showDiscardDialog = false }) {
                                Text(stringResource(R.string.diary_stay))
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = {
                                showDiscardDialog = false
                                formViewModel.discard()
                            }) {
                                Text(stringResource(R.string.diary_leave))
                            }
                        }
                    )
                }
            } else {
                DiaryListScreen(
                    state = listState,
                    onAdd = formViewModel::startAdd,
                    onOpenMemory = formViewModel::startEdit,
                    onToggleFavorite = listViewModel::toggleFavorite,
                    onRetry = listViewModel::retry,
                    onQueryChange = listViewModel::setQuery,
                    onMoodChange = listViewModel::setMood,
                    onThemeChange = listViewModel::setTheme,
                    onSizeChange = listViewModel::setSize,
                    listState = listScroll
                )
            }
        }
    }
}
