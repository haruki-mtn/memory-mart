package jp.ac.memorymart.data.memory

import kotlinx.coroutines.flow.StateFlow

interface UserMemoryRepository {
    val memories: StateFlow<List<UserMemory>>

    fun memory(id: String): UserMemory? = memories.value.firstOrNull { it.id == id }

    suspend fun create(draft: MemoryDraft): UserMemory

    suspend fun delete(memoryId: String)
}

class MemorySaveException(message: String) : Exception(message)
