package jp.ac.memorymart.session

/** 来場者が開いた公式の記憶を、開いた順にメモリに保持する。 */
class VisitorSession {
    private val touched = LinkedHashSet<String>()

    fun touch(id: String) {
        touched.add(id)
    }

    fun touchedIds(): List<String> = touched.toList()

    fun reset() {
        touched.clear()
    }
}
