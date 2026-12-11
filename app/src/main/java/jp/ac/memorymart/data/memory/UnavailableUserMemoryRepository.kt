package jp.ac.memorymart.data.memory

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class UnavailableUserMemoryRepository : UserMemoryRepository {
    override val memories: StateFlow<List<UserMemory>> = MutableStateFlow(emptyList())

    override suspend fun create(draft: MemoryDraft): UserMemory {
        throw MemorySaveException("クラウド機能は、まだ設定されていません。")
    }

    override suspend fun delete(memoryId: String) {
        throw MemorySaveException("クラウド機能は、まだ設定されていません。")
    }
}
