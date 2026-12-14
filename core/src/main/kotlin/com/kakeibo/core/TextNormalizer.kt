package com.kakeibo.core

import java.text.Normalizer

object TextNormalizer {

    private const val DATE_TIME_PLACEHOLDER = "\u0001DTS\u0001"

    private val japaneseChar = """\p{InHiragana}|\p{InKatakana}|\p{InCJKUnifiedIdeographs}|\p{InCJKSymbolsAndPunctuation}|\p{InHalfwidthAndFullwidthForms}"""

    private val dateTimeRegex = Regex("""(\d{4}/\d{2}/\d{2}) (\d{2}:\d{2})""")
    private val commaSpaceDigitRegex = Regex("""(\d), +(\d)""")
    private val digitSpaceDigitRegex = Regex("""(\d) +(\d)""")
    private val japaneseSpaceJapaneseRegex = Regex("""([$japaneseChar]) +([$japaneseChar])""")
    private val digitODigitRegex = Regex("""(\d)[Oo](\d)""")

    fun normalize(text: String): String {
        val lines = text.split("\n")
        val result = mutableListOf<String>()
        for (line in lines) {
            var normalized = line

            // 1. NFKC: full-width digits/letters/symbols -> half-width
            normalized = Normalizer.normalize(normalized, Normalizer.Form.NFKC)

            // 2. Currency symbol normalization: \ and ￥ -> ¥
            normalized = normalized.replace("\\", "¥").replace("￥", "¥")

            // 3. Protect meaningful date/time spaces before collapsing numeric spaces
            normalized = normalized.replace(dateTimeRegex) { matchResult ->
                "${matchResult.groupValues[1]}$DATE_TIME_PLACEHOLDER${matchResult.groupValues[2]}"
            }

            // 3b. Spaces inside numbers: 1, 000 -> 1,000 ; 1 234 -> 1234
            normalized = normalized.replace(commaSpaceDigitRegex) { m ->
                "${m.groupValues[1]},${m.groupValues[2]}"
            }
            normalized = normalized.replace(digitSpaceDigitRegex) { m ->
                "${m.groupValues[1]}${m.groupValues[2]}"
            }

            // 3c. Spaces between Japanese characters: 合 計 -> 合計
            // Loop until stable so chained cases like お 預 り -> お預り fully collapse.
            var prev = ""
            while (normalized != prev) {
                prev = normalized
                normalized = normalized.replace(japaneseSpaceJapaneseRegex) { m ->
                    "${m.groupValues[1]}${m.groupValues[2]}"
                }
            }

            // 4. Digit-context O/o -> 0: 1O0 -> 100
            normalized = normalized.replace(digitODigitRegex) { m ->
                "${m.groupValues[1]}0${m.groupValues[2]}"
            }

            // Restore protected date/time space
            normalized = normalized.replace(DATE_TIME_PLACEHOLDER, " ")

            // 5. Trim and drop blank lines, preserve order
            val trimmed = normalized.trim()
            if (trimmed.isNotEmpty()) {
                result.add(trimmed)
            }
        }
        return result.joinToString("\n")
    }
}
