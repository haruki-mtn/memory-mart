package jp.ac.memorymart.session

/**
 * 来場者ひとり分のメモリ上の状態。端末には書かない。
 * 入力文を Logcat に出さないこと。
 */
class VisitorSession {
    private val touched = LinkedHashSet<String>()

    var draft: String = ""
        private set

    fun touch(id: String) {
        touched.add(id)
    }

    fun touchedIds(): List<String> = touched.toList()

    fun updateDraft(text: String) {
        draft = text.take(SessionPolicy.DRAFT_MAX_LENGTH)
    }

    fun reset() {
        touched.clear()
        draft = ""
    }
}
