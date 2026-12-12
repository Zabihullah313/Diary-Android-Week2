package com.example.expensetracker.data

import android.content.Context
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import org.json.JSONTokener

class SharedPreferencesMemoryRepository(context: Context) : MemoryRepository {
    private val appContext = context.applicationContext
    private val preferences by lazy {
        appContext.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
    }
    private val mutableMemories = MutableStateFlow<List<DiaryMemory>>(emptyList())
    override val memories: StateFlow<List<DiaryMemory>> = mutableMemories.asStateFlow()

    override suspend fun refresh(): Result<Unit> = storageOperation {
        if (pendingRestore != null) {
            throw MemoryReadException("The previous diary save could not be rolled back.")
        }
        val snapshot = readSnapshot()
        if (!snapshot.hasUnreadableRecords || mutableMemories.value.isEmpty()) {
            mutableMemories.value = snapshot.memories
        }
        if (snapshot.hasUnreadableRecords) {
            throw MemoryReadException("Some diary records could not be read.")
        }
    }

    override suspend fun upsert(memory: DiaryMemory): Result<Unit> = storageOperation {
        if (!isCanonicalUuid(memory.id)) {
            throw MemoryWriteException("The diary record ID is not a valid UUID.")
        }

        restorePreviousSnapshot()
        val snapshot = readSnapshot()
        if (snapshot.hasUnreadableRecords) {
            throw MemoryReadException("Unreadable diary records must be recovered before saving.")
        }

        val updated = snapshot.memories.toMutableList()
        val index = updated.indexOfFirst { it.id == memory.id }
        if (index == -1) {
            updated.add(0, memory)
        } else {
            updated[index] = memory.copy(createdAt = updated[index].createdAt)
        }
        if (updated != snapshot.memories) {
            writeSnapshot(updated, snapshot.json)
        }
        mutableMemories.value = updated.toList()
    }

    private suspend fun storageOperation(operation: () -> Unit): Result<Unit> =
        withContext(Dispatchers.IO) {
            storageMutex.withLock {
                try {
                    operation()
                    Result.success(Unit)
                } catch (error: MemoryStorageException) {
                    Result.failure(error)
                }
            }
        }

    private fun readSnapshot(): StoredMemories {
        val json = try {
            preferences.getString(MEMORIES_KEY, null)
        } catch (_: RuntimeException) {
            throw MemoryReadException("Diary storage could not be opened.")
        }
        if (json == null) {
            // SharedPreferences can return an empty map after failing to parse its XML file.
            // This store always writes the key, so an existing file without it is suspect.
            val directory = appContext.dataDir.resolve("shared_prefs")
            if (directory.resolve("$PREFERENCES_NAME.xml").exists() ||
                directory.resolve("$PREFERENCES_NAME.xml.bak").exists()
            ) {
                throw MemoryReadException("The diary storage file has no readable memory data.")
            }
            return StoredMemories(null, emptyList(), hasUnreadableRecords = false)
        }

        val records = try {
            val parser = JSONTokener(json.trim())
            val array = parser.nextValue() as? JSONArray
                ?: throw JSONException("Expected a JSON array.")
            if (parser.more()) throw JSONException("Unexpected data after the diary records.")
            array
        } catch (_: JSONException) {
            throw MemoryReadException("Diary storage does not contain a readable record list.")
        }

        val memories = mutableListOf<DiaryMemory>()
        val ids = mutableSetOf<String>()
        var hasUnreadableRecords = false
        for (index in 0 until records.length()) {
            try {
                val memory = decodeRecord(records.getJSONObject(index))
                if (!ids.add(memory.id)) throw JSONException("Duplicate diary record ID.")
                memories.add(memory)
            } catch (_: JSONException) {
                hasUnreadableRecords = true
            }
        }
        return StoredMemories(json, memories.toList(), hasUnreadableRecords)
    }

    private fun writeSnapshot(memories: List<DiaryMemory>, previousJson: String?) {
        val records = JSONArray()
        try {
            for (memory in memories) {
                records.put(JSONObject()
                    .put("id", memory.id)
                    .put("title", memory.title)
                    .put("body", memory.body)
                    .put("mood", memory.mood.name)
                    .put("isFavorite", memory.isFavorite)
                    .put("createdAt", memory.createdAt)
                    .put("updatedAt", memory.updatedAt))
            }
        } catch (_: JSONException) {
            throw MemoryWriteException("Diary records could not be encoded.")
        }

        if (!commit(records.toString())) {
            // A failed commit can still change SharedPreferences' in-memory value.
            pendingRestore = previousJson ?: "[]"
            restorePreviousSnapshot()
            throw MemoryWriteException("Diary records could not be saved.")
        }
    }

    private fun restorePreviousSnapshot() {
        val json = pendingRestore ?: return
        if (!commit(json)) {
            throw MemoryWriteException("Diary records could not be saved or rolled back.")
        }
        pendingRestore = null
    }

    private fun commit(json: String): Boolean = try {
        preferences.edit().putString(MEMORIES_KEY, json).commit()
    } catch (_: RuntimeException) {
        false
    }

    private fun decodeRecord(record: JSONObject): DiaryMemory {
        val id = record.readField<String>("id")
        if (!isCanonicalUuid(id)) throw JSONException("Invalid diary record ID.")
        val mood = try {
            Mood.valueOf(record.readField("mood"))
        } catch (_: IllegalArgumentException) {
            throw JSONException("Invalid diary mood.")
        }
        return DiaryMemory(
            id = id,
            title = record.readField("title"),
            body = record.readField("body"),
            mood = mood,
            isFavorite = record.readField("isFavorite"),
            createdAt = record.readTimestamp("createdAt"),
            updatedAt = record.readTimestamp("updatedAt")
        )
    }

    private inline fun <reified T> JSONObject.readField(name: String): T =
        opt(name) as? T ?: throw JSONException("Invalid diary record field.")

    private fun JSONObject.readTimestamp(name: String): Long = when (val value = opt(name)) {
        is Long -> value
        is Int -> value.toLong()
        else -> throw JSONException("Invalid diary timestamp.")
    }

    private fun isCanonicalUuid(id: String): Boolean = try {
        UUID.fromString(id).toString() == id
    } catch (_: IllegalArgumentException) {
        false
    }

    private data class StoredMemories(
        val json: String?,
        val memories: List<DiaryMemory>,
        val hasUnreadableRecords: Boolean
    )

    private companion object {
        const val PREFERENCES_NAME = "diary_memories"
        const val MEMORIES_KEY = "memories"
        // One preference file is shared by all repository instances in this app process.
        val storageMutex = Mutex()
        var pendingRestore: String? = null
    }
}
