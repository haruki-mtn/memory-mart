package jp.ac.memorymart.domain.format

object RecordNumbers {
    /** `MM-` + 年 + `-U` + memoryId の英数字5文字（大文字）。 */
    fun from(year: Int, memoryId: String): String {
        val suffix = memoryId
            .filter { it.isLetterOrDigit() }
            .uppercase()
            .take(5)
            .padEnd(5, '0')
        return "MM-$year-U$suffix"
    }
}
