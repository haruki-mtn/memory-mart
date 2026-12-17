package jp.ac.memorymart.domain.search

import java.text.Normalizer
import java.util.Locale

internal object SearchQueryNormalizer {
    private val whitespace = Regex("[\\s\\p{Z}\\u0085]+")

    fun normalize(query: String): String {
        val folded = Normalizer.normalize(query, Normalizer.Form.NFKC).lowercase(Locale.ROOT)
        val hiragana = buildString(folded.length) {
            for (character in folded) {
                when (character) {
                    in 'ァ'..'ヶ', 'ヽ', 'ヾ' -> append(character - ('ァ' - 'ぁ'))
                    'ヷ' -> append("わ\u3099")
                    'ヸ' -> append("ゐ\u3099")
                    'ヹ' -> append("ゑ\u3099")
                    'ヺ' -> append("を\u3099")
                    else -> append(character)
                }
            }
        }
        return whitespace.replace(hiragana, " ").trim()
    }
}
