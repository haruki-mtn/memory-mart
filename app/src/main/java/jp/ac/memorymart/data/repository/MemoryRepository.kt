package jp.ac.memorymart.data.repository

import jp.ac.memorymart.data.model.Memory
import jp.ac.memorymart.data.model.SoldOutItem

/**
 * 記憶の取得口。サンプル実装を差し替えれば、保存先を変えられる。
 */
interface MemoryRepository {
    fun memories(): List<Memory>

    fun memory(id: String): Memory?

    fun soldOutItems(): List<SoldOutItem>

    fun soldOutItem(id: String): SoldOutItem?
}
