package com.example.expensetracker.data

import java.io.IOException
import kotlinx.coroutines.flow.StateFlow

interface MemoryRepository {
    val memories: StateFlow<List<DiaryMemory>>

    /** Loads local records. A partial read may expose readable records and still report an error. */
    suspend fun refresh(): Result<Unit>

    /** Inserts a new ID or updates the existing record with that ID. Reuse the ID when retrying. */
    suspend fun upsert(memory: DiaryMemory): Result<Unit>
}

sealed class MemoryStorageException(message: String) : IOException(message)

class MemoryReadException(message: String) : MemoryStorageException(message)

class MemoryWriteException(message: String) : MemoryStorageException(message)
