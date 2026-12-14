package com.kakeibo.core

import java.text.Normalizer

/** Shared yen-amount reading for the receipt extractors. */
internal object ReceiptAmounts {

    private const val NOISE_UNITS = "%点個コ品年月時"

    private val noiseRegexes = listOf(
        Regex("""\d{1,2}:\d{2}(?::\d{2})?"""), // 18:42, 18:42:05
        Regex("""\d{1,2}\s*時\s*\d{1,2}\s*分"""), // 18時42分
        Regex("""\d{2,4}[/.-]\d{1,2}[/.-]\d{1,2}"""), // 2026/11/03
        Regex("""\d+\s*年\s*\d+\s*月\s*\d+\s*日|\d+\s*月\s*\d+\s*日"""), // 2026年11月3日
        Regex("""\d+(?:\.\d+)?\s*%"""), // 8%, 10 %
        Regex("""\d+\s*(?:点|個|コ|品)"""), // 3点
    )

    private val amountRegex = Regex("""(?<![\w.,])([-−▲△]\s*)?¥?\s*(\d{1,3}(?:,\d{3})+|\d+)(?![\d,])""")

    /**
     * NFKC-normalizes [text] and replaces times, dates, percentages and counts with non-digit
     * markers *before* [TextNormalizer] runs, so its digit-space collapsing can't glue them onto an
     * amount (`¥1,100 10%` would otherwise become `¥1,10010%`). `%` and the count unit are kept so
     * `8%対象` and `点数` checks still match.
     */
    fun maskNoise(text: String): String =
        text.split("\n").joinToString("\n") { raw ->
            var line = Normalizer.normalize(raw, Normalizer.Form.NFKC)
            for (noise in noiseRegexes) {
                // Keep only the first unit character (%, 点, 年, 時…) behind a non-digit marker.
                line = line.replace(noise) { m ->
                    " |" + m.value.firstOrNull { it in NOISE_UNITS }?.toString().orEmpty() + " "
                }
            }
            line
        }

    /** Last yen amount in [text], ignoring times, dates, percentages and counts. */
    fun lastAmount(text: String): Int? {
        var cleaned = text
        for (noise in noiseRegexes) cleaned = cleaned.replace(noise, " ")
        val match = amountRegex.findAll(cleaned).lastOrNull() ?: return null
        val value = match.groupValues[2].replace(",", "").toIntOrNull() ?: return null
        return if (match.groupValues[1].isNotEmpty()) -value else value
    }
}
