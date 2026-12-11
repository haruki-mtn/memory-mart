package jp.ac.memorymart.data.repository

import jp.ac.memorymart.data.model.Memory
import jp.ac.memorymart.data.model.SoldOutItem
import jp.ac.memorymart.data.sample.SampleMemories

/**
 * TODO: データベースや外部ストレージに変えるときは、このクラスを別実装に差し替える。
 */
object SampleMemoryRepository : MemoryRepository {
    override fun memories(): List<Memory> = SampleMemories.all

    override fun memory(id: String): Memory? = SampleMemories.all.firstOrNull { it.id == id }

    override fun soldOutItems(): List<SoldOutItem> = SampleMemories.soldOutItems

    override fun soldOutItem(id: String): SoldOutItem? =
        SampleMemories.soldOutItems.firstOrNull { it.id == id }
}
