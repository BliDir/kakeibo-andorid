package com.kakeibo.core

import java.text.Normalizer
import java.time.DateTimeException
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/**
 * Purchase date and optional clock time extracted from receipt text.
 *
 * @property dayKey purchase date as `yyyy-MM-dd`, or null when no valid date was found.
 * @property time clock time as `HH:mm`, or null when absent.
 * @property confidence [Confidence.high] for an unambiguous full date, [Confidence.medium] for a
 * month-day-only date or an ambiguous result, [Confidence.low] when no valid date was found.
 */
data class ReceiptDateTime(
    val dayKey: String?,
    val time: String?,
    val confidence: Confidence,
) {
    /** True when the user should confirm the date on the review screen. */
    val needsReview: Boolean get() = confidence != Confidence.high
}

/**
 * Extracts the purchase date and optional time from (normalized) Japanese receipt OCR text.
 *
 * Supported date forms:
 * - `2026/11/03`, `2026-11-03`, `2026.11.03`, `2026年11月3日` → high
 * - `令和8年11月3日`, `令和元年…`, `R8.11.3`, `R08/11/03`, `R8-11-03` (令和N年 = 2018 + N) → high
 * - `26/11/03` (2-digit year = 2000 + yy) → high
 * - `8.10.28` (1-digit year, read as an implied 令和 year) → medium
 * - `11月3日` (year inferred from `today`) → medium
 *
 * Supported time forms: `18:42`, `18:42:05`, `18時42分`. Dot-separated numbers are never read as a
 * clock time, and any text already consumed by a date pattern is excluded from time matching, so
 * `8.10.28 12:05` yields date `2026-10-28` and time `12:05`.
 *
 * When several different high-confidence dates appear, the first is returned with
 * [Confidence.medium] so it is flagged for review.
 */
object ReceiptDateTimeExtractor {

    private const val REIWA_OFFSET = 2018

    private val dayKeyFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    private val timeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    private enum class Kind { REIWA, FULL_YEAR, KANJI_FULL_YEAR, TWO_DIGIT_YEAR, IMPLIED_REIWA, MONTH_DAY }

    private class Pattern(val kind: Kind, val regex: Regex)

    private val datePatterns = listOf(
        // 令和8年11月3日, 令和元年11月3日, R8.11.3, R08/11/03, R8-11-03
        Pattern(
            Kind.REIWA,
            Regex("""(?:令和|(?<![A-Za-z])[Rr])\s*(元|\d{1,2})\s*[年./-]\s*(\d{1,2})\s*[月./-]\s*(\d{1,2})(?:\s*日)?(?!\d)"""),
        ),
        // 2026年11月3日
        Pattern(
            Kind.KANJI_FULL_YEAR,
            Regex("""(?<!\d)(\d{4})\s*年\s*(\d{1,2})\s*月\s*(\d{1,2})\s*日"""),
        ),
        // 2026/11/03, 2026-11-03, 2026.11.03 (consistent separator)
        Pattern(
            Kind.FULL_YEAR,
            Regex("""(?<!\d)(\d{4})([/.-])(\d{1,2})\2(\d{1,2})(?!\d)"""),
        ),
        // 26/11/03
        Pattern(
            Kind.TWO_DIGIT_YEAR,
            Regex("""(?<![\w./-])(\d{2})([/.-])(\d{1,2})\2(\d{1,2})(?![\d./-])"""),
        ),
        // 8.10.28
        Pattern(
            Kind.IMPLIED_REIWA,
            Regex("""(?<![\w./-])(\d)([/.-])(\d{1,2})\2(\d{1,2})(?![\d./-])"""),
        ),
        // 11月3日 (not preceded by a year)
        Pattern(
            Kind.MONTH_DAY,
            Regex("""(?<![\d年])(?<!年\s)(\d{1,2})\s*月\s*(\d{1,2})\s*日"""),
        ),
    )

    private val colonTimeRegex = Regex("""(?<![\d:.])(\d{1,2}):(\d{2})(?::\d{2})?(?![\d:])""")
    private val kanjiTimeRegex = Regex("""(?<!\d)(\d{1,2})\s*時\s*(\d{1,2})\s*分""")

    private class DateCandidate(val date: LocalDate, val confidence: Confidence, val range: IntRange)

    fun extract(text: String, today: LocalDate = LocalDate.now()): ReceiptDateTime {
        val normalized = Normalizer.normalize(text, Normalizer.Form.NFKC)

        val dateSpans = mutableListOf<IntRange>()
        val candidates = mutableListOf<DateCandidate>()
        for (pattern in datePatterns) {
            for (match in pattern.regex.findAll(normalized)) {
                if (dateSpans.any { it.overlaps(match.range) }) continue
                dateSpans += match.range
                val date = toDate(pattern.kind, match, today) ?: continue
                val confidence = when (pattern.kind) {
                    Kind.IMPLIED_REIWA, Kind.MONTH_DAY -> Confidence.medium
                    else -> Confidence.high
                }
                candidates += DateCandidate(date, confidence, match.range)
            }
        }

        val best = candidates.minWithOrNull(
            compareBy<DateCandidate> { it.confidence.ordinal }.thenBy { it.range.first },
        )
        val confidence = when {
            best == null -> Confidence.low
            best.confidence == Confidence.high &&
                candidates.any { it.confidence == Confidence.high && it.date != best.date } -> Confidence.medium
            else -> best.confidence
        }

        return ReceiptDateTime(
            dayKey = best?.date?.format(dayKeyFormatter),
            time = extractTime(normalized, dateSpans, best?.range),
            confidence = confidence,
        )
    }

    private fun toDate(kind: Kind, match: MatchResult, today: LocalDate): LocalDate? {
        val g = match.groupValues
        return when (kind) {
            Kind.REIWA -> {
                val eraYear = if (g[1] == "元") 1 else g[1].toInt()
                if (eraYear < 1) null else dateOrNull(REIWA_OFFSET + eraYear, g[2].toInt(), g[3].toInt())
            }
            Kind.KANJI_FULL_YEAR -> dateOrNull(g[1].toInt(), g[2].toInt(), g[3].toInt())
            Kind.FULL_YEAR -> dateOrNull(g[1].toInt(), g[3].toInt(), g[4].toInt())
            Kind.TWO_DIGIT_YEAR -> dateOrNull(2000 + g[1].toInt(), g[3].toInt(), g[4].toInt())
            Kind.IMPLIED_REIWA -> {
                val eraYear = g[1].toInt()
                if (eraYear < 1) null else dateOrNull(REIWA_OFFSET + eraYear, g[3].toInt(), g[4].toInt())
            }
            Kind.MONTH_DAY -> {
                val month = g[1].toInt()
                val day = g[2].toInt()
                // A receipt can't be from the future: "12月30日" scanned on Jan 2 belongs to last year.
                dateOrNull(today.year, month, day)?.takeUnless { it.isAfter(today) }
                    ?: dateOrNull(today.year - 1, month, day)
            }
        }
    }

    private fun extractTime(text: String, dateSpans: List<IntRange>, dateRange: IntRange?): String? {
        val times = (colonTimeRegex.findAll(text) + kanjiTimeRegex.findAll(text))
            .filter { m -> dateSpans.none { it.overlaps(m.range) } }
            .mapNotNull { m -> timeOrNull(m.groupValues[1].toInt(), m.groupValues[2].toInt())?.let { m.range to it } }
            .toList()
        if (times.isEmpty()) return null

        // Prefer a time on the same line as the purchase date, then the earliest in the text.
        val dateLine = dateRange?.let { lineOf(text, it.first) }
        val chosen = times.minWith(
            compareBy<Pair<IntRange, LocalTime>> { if (lineOf(text, it.first.first) == dateLine) 0 else 1 }
                .thenBy { it.first.first },
        )
        return chosen.second.format(timeFormatter)
    }

    private fun dateOrNull(year: Int, month: Int, day: Int): LocalDate? = try {
        LocalDate.of(year, month, day)
    } catch (e: DateTimeException) {
        null
    }

    private fun timeOrNull(hour: Int, minute: Int): LocalTime? =
        if (hour in 0..23 && minute in 0..59) LocalTime.of(hour, minute) else null

    private fun lineOf(text: String, index: Int): Int = text.subSequence(0, index).count { it == '\n' }

    private fun IntRange.overlaps(other: IntRange): Boolean = first <= other.last && other.first <= last
}
