package com.example.expensetracker.ui.diary

import androidx.annotation.MainThread
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.expensetracker.data.DiaryMemory
import com.example.expensetracker.data.DiaryPreferences
import com.example.expensetracker.data.MemoryReadException
import com.example.expensetracker.data.MemoryRepository
import com.example.expensetracker.data.Mood
import com.example.expensetracker.data.SizeChoice
import com.example.expensetracker.data.ThemeChoice
import com.example.expensetracker.util.normalizeForSearch
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

enum class DiaryLoadState { LOADING, SUCCESS, ERROR }

enum class DiaryEmptyState { NO_MEMORIES, NO_RESULTS }

enum class DiaryListError { MEMORY_READ, MEMORY_WRITE, PREFERENCES_READ, PREFERENCES_WRITE }

data class DiaryListUiState(
    val visibleMemories: List<DiaryMemory> = emptyList(),
    val query: String = "",
    val moodFilter: Mood? = null,
    val hasActiveFilter: Boolean = false,
    val loadState: DiaryLoadState = DiaryLoadState.LOADING,
    val favoriteError: DiaryListError? = null,
    val preferenceError: DiaryListError? = null,
    val theme: ThemeChoice = ThemeChoice.LIGHT,
    val size: SizeChoice = SizeChoice.SMALL
) {
    val visibleCount: Int get() = visibleMemories.size

    val emptyState: DiaryEmptyState?
        get() = when {
            loadState != DiaryLoadState.SUCCESS || visibleMemories.isNotEmpty() -> null
            hasActiveFilter -> DiaryEmptyState.NO_RESULTS
            else -> DiaryEmptyState.NO_MEMORIES
        }
}

// Both diary ViewModels use the same repository. Keep reading the current record and writing
// its replacement together, in addition to the repository's own protection of disk writes.
internal val diaryMemoryOperations = Mutex()

internal fun Result<Unit>.storageFailure(): Throwable? {
    val failure = exceptionOrNull()
    if (failure is CancellationException) throw failure
    return failure
}

class DiaryListViewModel(
    private val repository: MemoryRepository,
    private val preferences: DiaryPreferences
) : ViewModel() {
    private data class Filters(val query: String = "", val mood: Mood? = null)

    private data class Operations(
        val loadState: DiaryLoadState = DiaryLoadState.LOADING,
        val favoriteError: DiaryListError? = null,
        val preferenceError: DiaryListError? = null
    )

    private val filters = MutableStateFlow(Filters())
    private val operations = MutableStateFlow(Operations())
    private val preferenceOperations = Mutex()
    private var refreshJob: Job? = null

    private val listState = combine(repository.memories, operations, filters) { _, status, currentFilters ->
        val query = currentFilters.query.normalizeForSearch()
        val mood = currentFilters.mood
        // Refresh publishes records before marking the load complete. Read the current snapshot
        // so a success state never shows the empty list from before the refresh.
        val visible = repository.memories.value.filter { memory ->
            (mood == null || memory.mood == mood) &&
                (query.isEmpty() || memory.title.normalizeForSearch().contains(query) ||
                    memory.body.normalizeForSearch().contains(query))
        }
        DiaryListUiState(
            // Stable sorting keeps persisted insertion order for equal timestamps.
            visibleMemories = visible.sortedByDescending { it.createdAt },
            query = currentFilters.query,
            moodFilter = mood,
            hasActiveFilter = query.isNotEmpty() || mood != null,
            loadState = status.loadState,
            favoriteError = status.favoriteError,
            preferenceError = status.preferenceError
        )
    }.flowOn(Dispatchers.Default)

    val uiState: StateFlow<DiaryListUiState> = combine(
        listState, preferences.theme, preferences.size
    ) { state, theme, size ->
        state.copy(theme = theme, size = size)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, DiaryListUiState())

    init {
        refresh()
    }

    @MainThread
    fun setQuery(query: String) {
        filters.update { it.copy(query = query) }
    }

    /** A null mood selects All moods without changing the search query. */
    @MainThread
    fun setMood(mood: Mood?) {
        filters.update { it.copy(mood = mood) }
    }

    @MainThread
    fun refresh() {
        if (refreshJob?.isActive == true) return
        operations.update { it.copy(loadState = DiaryLoadState.LOADING) }
        refreshJob = viewModelScope.launch {
            launch {
                preferenceOperations.withLock {
                    val failure = preferences.refresh().storageFailure()
                    operations.update {
                        it.copy(preferenceError = failure?.let { DiaryListError.PREFERENCES_READ })
                    }
                }
            }
            diaryMemoryOperations.withLock {
                val failure = repository.refresh().storageFailure()
                operations.update {
                    it.copy(loadState = if (failure == null) DiaryLoadState.SUCCESS else DiaryLoadState.ERROR)
                }
            }
        }
    }

    @MainThread
    fun retry() = refresh()

    @MainThread
    fun toggleFavorite(id: String) {
        viewModelScope.launch {
            diaryMemoryOperations.withLock {
                val memory = repository.memories.value.firstOrNull { it.id == id }
                val error = if (memory == null) {
                    DiaryListError.MEMORY_READ
                } else {
                    val updated = memory.copy(
                        isFavorite = !memory.isFavorite,
                        updatedAt = System.currentTimeMillis()
                    )
                    when (repository.upsert(updated).storageFailure()) {
                        null -> null
                        is MemoryReadException -> DiaryListError.MEMORY_READ
                        else -> DiaryListError.MEMORY_WRITE
                    }
                }
                operations.update { it.copy(favoriteError = error) }
            }
        }
    }

    @MainThread
    fun setTheme(theme: ThemeChoice) = savePreference { preferences.setTheme(theme) }

    @MainThread
    fun setSize(size: SizeChoice) = savePreference { preferences.setSize(size) }

    private fun savePreference(save: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            preferenceOperations.withLock {
                val failure = save().storageFailure()
                operations.update {
                    it.copy(preferenceError = failure?.let { DiaryListError.PREFERENCES_WRITE })
                }
            }
        }
    }

    companion object {
        fun factory(repository: MemoryRepository, preferences: DiaryPreferences): ViewModelProvider.Factory =
            viewModelFactory { initializer { DiaryListViewModel(repository, preferences) } }
    }
}
