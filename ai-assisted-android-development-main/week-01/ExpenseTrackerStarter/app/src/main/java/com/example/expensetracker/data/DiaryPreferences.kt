package com.example.expensetracker.data

import android.content.Context
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

enum class ThemeChoice { LIGHT, DARK }

enum class SizeChoice { SMALL, LARGE }

class DiaryPreferences(context: Context) {
    private val appContext = context.applicationContext
    private val preferences by lazy {
        appContext.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
    }

    private val mutableTheme = MutableStateFlow(ThemeChoice.LIGHT)
    private val mutableSize = MutableStateFlow(SizeChoice.SMALL)
    val theme: StateFlow<ThemeChoice> = mutableTheme.asStateFlow()
    val size: StateFlow<SizeChoice> = mutableSize.asStateFlow()

    /** Call on startup to restore the choices from local storage. */
    suspend fun refresh(): Result<Unit> = withContext(Dispatchers.IO) {
        storageMutex.withLock {
            try {
                val stored = preferences.all
                mutableTheme.value = ThemeChoice.entries.firstOrNull { it.name == stored[THEME_KEY] }
                    ?: ThemeChoice.LIGHT
                mutableSize.value = SizeChoice.entries.firstOrNull { it.name == stored[SIZE_KEY] }
                    ?: SizeChoice.SMALL
                Result.success(Unit)
            } catch (_: RuntimeException) {
                Result.failure(IOException("Diary display preferences could not be read."))
            }
        }
    }

    suspend fun setTheme(theme: ThemeChoice): Result<Unit> = saveChoice(THEME_KEY, theme, mutableTheme)

    suspend fun setSize(size: SizeChoice): Result<Unit> = saveChoice(SIZE_KEY, size, mutableSize)

    private suspend fun <T : Enum<T>> saveChoice(
        key: String,
        choice: T,
        state: MutableStateFlow<T>
    ): Result<Unit> = withContext(Dispatchers.IO) {
        storageMutex.withLock {
            try {
                val previous = preferences.all[key] as? String
                val saved = try {
                    preferences.edit().putString(key, choice.name).commit()
                } catch (_: RuntimeException) {
                    false
                }
                if (saved) {
                    state.value = choice
                    Result.success(Unit)
                } else {
                    // Restore the in-memory value as well; a failed commit can already have changed it.
                    preferences.edit().putString(key, previous).apply()
                    Result.failure(IOException("The diary display preference could not be saved."))
                }
            } catch (_: RuntimeException) {
                Result.failure(IOException("The diary display preference could not be saved."))
            }
        }
    }

    private companion object {
        const val PREFERENCES_NAME = "diary_preferences"
        const val THEME_KEY = "theme"
        const val SIZE_KEY = "size"
        val storageMutex = Mutex()
    }
}
