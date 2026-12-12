package com.example.expensetracker.ui.diary

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.example.expensetracker.R
import com.example.expensetracker.data.Mood
import com.example.expensetracker.data.SizeChoice
import com.example.expensetracker.data.ThemeChoice
import com.example.expensetracker.util.toPersianDigits

@Composable
fun DiaryListScreen(
    state: DiaryListUiState,
    onAdd: () -> Unit,
    onOpenMemory: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onRetry: () -> Unit,
    onQueryChange: (String) -> Unit,
    onMoodChange: (Mood?) -> Unit,
    onThemeChange: (ThemeChoice) -> Unit,
    onSizeChange: (SizeChoice) -> Unit,
    listState: LazyListState = rememberLazyListState()
) {
    val cardSpacing = if (state.size == SizeChoice.LARGE) 16.dp else 8.dp
    // Keep keystrokes immediate while the ViewModel computes search results on another dispatcher.
    var searchText by remember { mutableStateOf(state.query) }
    val updateQuery: (String) -> Unit = {
        searchText = it
        onQueryChange(it)
    }
    val favoriteError = when {
        state.favoriteError == DiaryListError.MEMORY_WRITE -> stringResource(R.string.diary_save_error)
        state.favoriteError == DiaryListError.MEMORY_READ && state.loadState != DiaryLoadState.ERROR ->
            stringResource(R.string.diary_read_error)
        else -> null
    }
    val snackbar = remember { SnackbarHostState() }
    ShowDiaryErrorSnackbar(snackbar, favoriteError)
    ShowDiaryErrorSnackbar(
        snackbar,
        if (state.preferenceError == DiaryListError.PREFERENCES_WRITE) {
            "ذخیره تنظیمات نمایش انجام نشد. دوباره تلاش کنید"
        } else {
            null
        }
    )

    Scaffold(
        modifier = Modifier.fillMaxSize().imePadding(),
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.diary_add_memory))
            }
        }
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().padding(innerPadding).consumeWindowInsets(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, top = 20.dp, end = 16.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(cardSpacing)
        ) {
            item(key = "header") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMedium,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(
                        text = stringResource(R.string.diary_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            item(key = "display_settings") {
                DisplaySettings(state.theme, state.size, onThemeChange, onSizeChange)
            }
            item(key = "search") {
                OutlinedTextField(
                    value = searchText,
                    onValueChange = updateQuery,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.diary_search)) },
                    textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Content),
                    singleLine = true,
                    trailingIcon = if (searchText.isNotEmpty()) {
                        {
                            IconButton(onClick = { updateQuery("") }) {
                                Icon(Icons.Default.Close, contentDescription = stringResource(R.string.diary_clear_search))
                            }
                        }
                    } else {
                        null
                    }
                )
            }
            item(key = "mood_filter") {
                MoodFilter(state.moodFilter, onMoodChange)
            }
            item(key = "count") {
                Text(
                    text = stringResource(R.string.diary_memory_count, state.visibleCount.toPersianDigits()),
                    style = MaterialTheme.typography.titleSmall
                )
            }
            when (state.loadState) {
                DiaryLoadState.LOADING -> item(key = "loading") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("در حال خواندن خاطره‌ها", style = MaterialTheme.typography.bodyMedium)
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                }
                DiaryLoadState.ERROR -> item(key = "read_error") {
                    DiaryErrorMessage(R.string.diary_read_error, onRetry)
                }
                DiaryLoadState.SUCCESS -> Unit
            }
            if (state.preferenceError == DiaryListError.PREFERENCES_READ) {
                item(key = "preference_error") {
                    DiaryErrorMessage("خواندن تنظیمات نمایش انجام نشد", onRetry)
                }
            }
            state.emptyState?.let { emptyState ->
                item(key = "empty") {
                    val message = when (emptyState) {
                        DiaryEmptyState.NO_MEMORIES -> R.string.diary_empty
                        DiaryEmptyState.NO_RESULTS -> R.string.diary_no_results
                    }
                    Text(
                        text = stringResource(message),
                        modifier = Modifier.padding(vertical = 12.dp).semantics {
                            liveRegion = LiveRegionMode.Polite
                        },
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
            items(state.visibleMemories, key = { it.id }) { memory ->
                MemoryCard(
                    memory = memory,
                    size = state.size,
                    onOpen = { onOpenMemory(memory.id) },
                    onToggleFavorite = { onToggleFavorite(memory.id) }
                )
            }
        }
    }
}

@Composable
internal fun ShowDiaryErrorSnackbar(host: SnackbarHostState, message: String?) {
    LaunchedEffect(message) {
        if (message != null) host.showSnackbar(message)
    }
}

@Composable
private fun DisplaySettings(
    theme: ThemeChoice,
    size: SizeChoice,
    onThemeChange: (ThemeChoice) -> Unit,
    onSizeChange: (SizeChoice) -> Unit
) {
    val themeDescription = stringResource(R.string.diary_change_theme)
    val sizeDescription = stringResource(R.string.diary_change_display_size)
    val isSmall = size == SizeChoice.SMALL
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().selectableGroup()
                .semantics { contentDescription = themeDescription },
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = theme == ThemeChoice.LIGHT,
                onClick = { onThemeChange(ThemeChoice.LIGHT) },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                label = { Text(stringResource(R.string.diary_theme_light)) }
            )
            FilterChip(
                selected = theme == ThemeChoice.DARK,
                onClick = { onThemeChange(ThemeChoice.DARK) },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                label = { Text(stringResource(R.string.diary_theme_dark)) }
            )
        }
        OutlinedButton(
            modifier = Modifier.semantics { contentDescription = sizeDescription },
            onClick = { onSizeChange(if (isSmall) SizeChoice.LARGE else SizeChoice.SMALL) }
        ) {
            Text(stringResource(if (isSmall) R.string.diary_size_small else R.string.diary_size_large))
        }
    }
}

@Composable
private fun MoodFilter(selected: Mood?, onMoodChange: (Mood?) -> Unit) {
    val filterDescription = stringResource(R.string.diary_mood_filter)
    val moodRows = listOf(null, Mood.HAPPY, Mood.NORMAL, Mood.SAD).chunked(2)
    Column {
        Text(stringResource(R.string.diary_mood), style = MaterialTheme.typography.titleSmall)
        Column(
            modifier = Modifier.fillMaxWidth().selectableGroup()
                .semantics { contentDescription = filterDescription },
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            for (moods in moodRows) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (mood in moods) {
                        FilterChip(
                            selected = selected == mood,
                            onClick = { onMoodChange(mood) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            label = { Text(stringResource(mood?.labelResource() ?: R.string.diary_all_moods)) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun DiaryErrorMessage(@StringRes message: Int, onRetry: (() -> Unit)? = null) {
    DiaryErrorMessage(stringResource(message), onRetry)
}

@Composable
private fun DiaryErrorMessage(message: String, onRetry: (() -> Unit)? = null) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        shape = MaterialTheme.shapes.medium
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Text(
                text = message,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                style = MaterialTheme.typography.bodyMedium
            )
            if (onRetry != null) {
                TextButton(onClick = onRetry, modifier = Modifier.align(Alignment.End)) {
                    Text("تلاش دوباره")
                }
            }
        }
    }
}
