package com.example.expensetracker.ui.diary

import androidx.annotation.MainThread
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.expensetracker.data.DiaryMemory
import com.example.expensetracker.data.MemoryReadException
import com.example.expensetracker.data.MemoryRepository
import com.example.expensetracker.data.Mood
import java.util.UUID
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.withLock

enum class MemoryFormMode { ADD, EDIT }

enum class MemoryFormStatus { IDLE, LOADING, READY, SAVING, SAVED }

enum class MemoryFormError { STORAGE_READ, STORAGE_WRITE }

data class MemoryDraft(
    val id: String,
    val title: String = "",
    val body: String = "",
    val mood: Mood = Mood.NORMAL,
    val isFavorite: Boolean = false
)

data class MemoryFormUiState(
    val mode: MemoryFormMode? = null,
    val status: MemoryFormStatus = MemoryFormStatus.IDLE,
    val draft: MemoryDraft? = null,
    val isDirty: Boolean = false,
    val titleRequired: Boolean = false,
    val bodyRequired: Boolean = false,
    val storageError: MemoryFormError? = null,
    val savedMemoryId: String? = null
) {
    val isSaving: Boolean get() = status == MemoryFormStatus.SAVING
    val canSave: Boolean get() = status == MemoryFormStatus.READY && draft != null
}

class MemoryFormViewModel(private val repository: MemoryRepository) : ViewModel() {
    private val mutableState = MutableStateFlow(MemoryFormUiState())
    val uiState: StateFlow<MemoryFormUiState> = mutableState.asStateFlow()

    private var originalDraft: MemoryDraft? = null
    private var loadJob: Job? = null

    @MainThread
    fun startAdd() {
        if (mutableState.value.isSaving) return
        loadJob?.cancel()
        val draft = MemoryDraft(id = UUID.randomUUID().toString())
        originalDraft = draft
        mutableState.value = MemoryFormUiState(
            mode = MemoryFormMode.ADD,
            status = MemoryFormStatus.READY,
            draft = draft
        )
    }

    @MainThread
    fun startEdit(id: String) {
        if (mutableState.value.isSaving) return
        loadJob?.cancel()
        originalDraft = null
        mutableState.value = MemoryFormUiState(
            mode = MemoryFormMode.EDIT,
            status = MemoryFormStatus.LOADING
        )
        loadJob = viewModelScope.launch {
            diaryMemoryOperations.withLock {
                var memory = findMemory(id)
                val readFailed = memory == null && repository.refresh().storageFailure() != null
                memory = memory ?: findMemory(id)
                ensureActive()
                val draft = memory?.let {
                    MemoryDraft(it.id, it.title, it.body, it.mood, it.isFavorite)
                }
                originalDraft = draft
                mutableState.value = MemoryFormUiState(
                    mode = MemoryFormMode.EDIT,
                    status = MemoryFormStatus.READY,
                    draft = draft,
                    storageError = if (readFailed || draft == null) MemoryFormError.STORAGE_READ else null
                )
            }
        }
    }

    @MainThread
    fun setTitle(title: String) = updateDraft { it.copy(title = title) }

    @MainThread
    fun setBody(body: String) = updateDraft { it.copy(body = body) }

    @MainThread
    fun setMood(mood: Mood) = updateDraft { it.copy(mood = mood) }

    @MainThread
    fun toggleFavorite() = updateDraft { it.copy(isFavorite = !it.isFavorite) }

    private fun updateDraft(update: (MemoryDraft) -> MemoryDraft) {
        val state = mutableState.value
        val draft = state.draft ?: return
        if (!state.canSave) return

        val updated = update(draft)
        mutableState.value = state.copy(
            draft = updated,
            isDirty = updated != originalDraft,
            titleRequired = state.titleRequired && updated.title.isBlank(),
            bodyRequired = state.bodyRequired && updated.body.isBlank()
        )
    }

    @MainThread
    fun discard() {
        if (mutableState.value.isSaving) return
        loadJob?.cancel()
        originalDraft = null
        mutableState.value = MemoryFormUiState()
    }

    @MainThread
    fun save() {
        val state = mutableState.value
        val draft = state.draft ?: return
        val original = originalDraft ?: return
        val mode = state.mode ?: return
        if (!state.canSave) return

        val titleRequired = draft.title.isBlank()
        val bodyRequired = draft.body.isBlank()
        if (titleRequired || bodyRequired) {
            mutableState.value = state.copy(titleRequired = titleRequired, bodyRequired = bodyRequired)
            return
        }

        // Close the save gate before launching so both buttons share the same in-flight state.
        mutableState.value = state.copy(
            status = MemoryFormStatus.SAVING,
            titleRequired = false,
            bodyRequired = false,
            storageError = null
        )
        viewModelScope.launch {
            try {
                val failure = diaryMemoryOperations.withLock {
                    persistDraft(mode, draft, original).storageFailure()
                }
                val saving = mutableState.value
                mutableState.value = when (failure) {
                    null -> saving.copy(
                        status = MemoryFormStatus.SAVED,
                        isDirty = false,
                        savedMemoryId = draft.id
                    )
                    is MemoryReadException -> saving.copy(
                        status = MemoryFormStatus.READY,
                        storageError = MemoryFormError.STORAGE_READ
                    )
                    else -> saving.copy(
                        status = MemoryFormStatus.READY,
                        storageError = MemoryFormError.STORAGE_WRITE
                    )
                }
            } finally {
                val current = mutableState.value
                if (current.isSaving) {
                    mutableState.value = current.copy(status = MemoryFormStatus.READY)
                }
            }
        }
    }

    /** Acknowledge the pending success once, even if the UI collector was recreated. */
    @MainThread
    fun consumeSavedMemoryId(): String? {
        val state = mutableState.value
        val savedId = state.savedMemoryId ?: return null
        mutableState.value = state.copy(savedMemoryId = null)
        return savedId
    }

    private suspend fun persistDraft(
        mode: MemoryFormMode,
        draft: MemoryDraft,
        original: MemoryDraft
    ): Result<Unit> {
        val now = System.currentTimeMillis()
        val memory = when (mode) {
            MemoryFormMode.ADD -> DiaryMemory(
                id = draft.id,
                title = draft.title.trim(),
                body = draft.body.trim(),
                mood = draft.mood,
                isFavorite = draft.isFavorite,
                createdAt = now,
                updatedAt = now
            )
            MemoryFormMode.EDIT -> {
                val current = findMemory(draft.id)
                    ?: return Result.failure(MemoryReadException("The diary record could not be found."))
                // Keep changes made elsewhere to fields the user did not edit in this draft.
                current.copy(
                    title = (if (draft.title != original.title) draft.title else current.title).trim(),
                    body = (if (draft.body != original.body) draft.body else current.body).trim(),
                    mood = if (draft.mood != original.mood) draft.mood else current.mood,
                    isFavorite = if (draft.isFavorite != original.isFavorite) draft.isFavorite else current.isFavorite,
                    updatedAt = now
                )
            }
        }
        if (memory.title.isEmpty() || memory.body.isEmpty()) {
            return Result.failure(MemoryReadException("The current diary record has invalid text."))
        }
        return repository.upsert(memory)
    }

    private fun findMemory(id: String): DiaryMemory? =
        repository.memories.value.firstOrNull { it.id == id }

    companion object {
        fun factory(repository: MemoryRepository): ViewModelProvider.Factory =
            viewModelFactory { initializer { MemoryFormViewModel(repository) } }
    }
}
