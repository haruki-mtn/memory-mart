package jp.ac.memorymart.domain.format

import jp.ac.memorymart.domain.model.Memory
import jp.ac.memorymart.domain.model.MemoryCategory
import java.util.Locale

/**
 * 成分表示の文字列を、画面から切り離して組み立てる。
 * 内容量は記録本文から計算する。賞味期限の文言は呼び出し側（strings.xml）から渡す。
 */
object MemoryLabelFormatter {
    fun ingredientsText(memory: Memory, containsFormat: String): String {
        val listed = memory.ingredients.joinToString("、")
        if (memory.containsNote.isBlank()) return listed
        val note = String.format(Locale.JAPAN, containsFormat, memory.containsNote)
        return listed + note
    }

    fun contentVolumeText(memory: Memory): String {
        val characters = characterCount(memory)
        val parts = mutableListOf("${characters}文字")
        val photos = memory.photos.size
        if (photos > 0) {
            parts += "写真${photos}枚"
        }
        if (memory.audioCaption != null) {
            parts += "音声1点"
        }
        return parts.joinToString("／")
    }

    fun expiryText(
        category: MemoryCategory,
        drink: String,
        snack: String,
        can: String,
        delivery: String,
    ): String = when (category) {
        MemoryCategory.DRINK -> drink
        MemoryCategory.SNACK -> snack
        MemoryCategory.CAN -> can
        MemoryCategory.DELIVERY -> delivery
    }

    private fun characterCount(memory: Memory): Int {
        val letter = memory.letterBody ?: ""
        return countableCharacters(memory.summary) +
            countableCharacters(memory.background) +
            countableCharacters(letter)
    }

    /** 改行と空白を除いた文字数。出品受付票の内容量も同じ数え方。 */
    fun countableCharacters(text: String): Int = text.count { !it.isWhitespace() }
}
