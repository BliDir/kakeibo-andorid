package com.kakeibo.core

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ReceiptDateTimeExtractorTest {

    private val today = LocalDate.of(2026, 12, 14)

    private fun extract(text: String, today: LocalDate = this.today) =
        ReceiptDateTimeExtractor.extract(text, today)

    private fun assertDate(expectedDayKey: String, expectedConfidence: Confidence, text: String) {
        val result = extract(text)
        assertEquals(expectedDayKey, result.dayKey, "dayKey for \"$text\"")
        assertEquals(expectedConfidence, result.confidence, "confidence for \"$text\"")
    }

    // --- Full dates (high) ---

    @Test
    fun fullYear_slash() = assertDate("2026-11-03", Confidence.high, "2026/11/03")

    @Test
    fun fullYear_dash() = assertDate("2026-11-03", Confidence.high, "2026-11-03")

    @Test
    fun fullYear_dot() = assertDate("2026-11-03", Confidence.high, "2026.11.03")

    @Test
    fun fullYear_kanji() = assertDate("2026-11-03", Confidence.high, "2026年11月3日")

    @Test
    fun fullYear_singleDigitMonthDay() = assertDate("2026-01-05", Confidence.high, "2026/1/5")

    @Test
    fun fullYear_fullWidthDigits() = assertDate("2026-11-03", Confidence.high, "２０２６年１１月３日")

    @Test
    fun fullDate_highConfidence_doesNotNeedReview() {
        assertFalse(extract("2026/11/03").needsReview)
    }

    // --- Reiwa era (high) ---

    @Test
    fun reiwa_kanji() = assertDate("2026-11-03", Confidence.high, "令和8年11月3日")

    @Test
    fun reiwa_letterDot() = assertDate("2026-11-03", Confidence.high, "R8.11.3")

    @Test
    fun reiwa_letterSlashZeroPadded() = assertDate("2026-11-03", Confidence.high, "R08/11/03")

    @Test
    fun reiwa_letterDash() = assertDate("2026-11-03", Confidence.high, "R8-11-03")

    @Test
    fun reiwa_gannen() = assertDate("2019-05-01", Confidence.high, "令和元年5月1日")

    @Test
    fun reiwa_yearZero_rejected() {
        assertNull(extract("R0.11.3").dayKey)
    }

    // --- 2-digit and implied-era years ---

    @Test
    fun twoDigitYear_slash() = assertDate("2026-11-03", Confidence.high, "26/11/03")

    @Test
    fun twoDigitYear_dot() = assertDate("2026-11-03", Confidence.high, "26.11.03")

    @Test
    fun singleDigitYear_readAsReiwa_flaggedForReview() {
        val result = extract("8.10.28")
        assertEquals("2026-10-28", result.dayKey)
        assertEquals(Confidence.medium, result.confidence)
        assertTrue(result.needsReview)
    }

    // --- Month-day only (medium) ---

    @Test
    fun monthDayOnly_yearFromToday() {
        val result = extract("11月3日")
        assertEquals("2026-11-03", result.dayKey)
        assertEquals(Confidence.medium, result.confidence)
        assertTrue(result.needsReview)
    }

    @Test
    fun monthDayOnly_futureDate_rollsBackToPreviousYear() {
        val result = extract("12月30日", today = LocalDate.of(2027, 1, 2))
        assertEquals("2026-12-30", result.dayKey)
        assertEquals(Confidence.medium, result.confidence)
    }

    @Test
    fun monthDayOnly_notUsedWhenFullDatePresent() {
        assertDate("2025-11-03", Confidence.high, "2025年11月3日")
    }

    // --- Time ---

    @Test
    fun time_colon() {
        val result = extract("2026/11/03 18:42")
        assertEquals("2026-11-03", result.dayKey)
        assertEquals("18:42", result.time)
    }

    @Test
    fun time_kanji() {
        val result = extract("2026年11月3日 18時42分")
        assertEquals("2026-11-03", result.dayKey)
        assertEquals("18:42", result.time)
    }

    @Test
    fun time_singleDigitHour_zeroPadded() {
        assertEquals("09:05", extract("2026/11/03 9:05").time)
    }

    @Test
    fun time_withSeconds_truncatedToMinutes() {
        assertEquals("18:42", extract("2026/11/03 18:42:59").time)
    }

    @Test
    fun time_withoutDate_stillExtracted() {
        val result = extract("レジ 18:42")
        assertNull(result.dayKey)
        assertEquals("18:42", result.time)
        assertEquals(Confidence.low, result.confidence)
    }

    @Test
    fun time_invalidHourOrMinute_rejected() {
        assertNull(extract("2026/11/03 24:00").time)
        assertNull(extract("2026/11/03 12:60").time)
        assertNull(extract("2026/11/03 25時10分").time)
    }

    @Test
    fun time_dateWithDotsNotMistakenForTime() {
        val result = extract("8.10.28 12:05")
        assertEquals("2026-10-28", result.dayKey)
        assertEquals("12:05", result.time)
    }

    @Test
    fun time_dotSeparatedNumberNeverReadAsTime() {
        assertNull(extract("8.10.28").time)
    }

    @Test
    fun time_prefersTimeOnDateLine() {
        val text = "営業時間 10:00-22:00\n2026/11/03 18:42\nレジ001"
        assertEquals("18:42", extract(text).time)
    }

    // --- Invalid dates ---

    @Test
    fun invalid_month13_rejected() {
        val result = extract("2026/13/03")
        assertNull(result.dayKey)
        assertEquals(Confidence.low, result.confidence)
    }

    @Test
    fun invalid_day32_rejected() {
        assertNull(extract("2026/11/32").dayKey)
        assertNull(extract("2026年1月32日").dayKey)
    }

    @Test
    fun invalid_feb30_rejected() {
        assertNull(extract("2026-02-30").dayKey)
    }

    @Test
    fun invalid_feb29_nonLeapYear_rejected() {
        assertNull(extract("2026/02/29").dayKey)
    }

    @Test
    fun valid_feb29_leapYear_accepted() {
        assertDate("2028-02-29", Confidence.high, "2028/02/29")
    }

    @Test
    fun invalid_april31_rejected() {
        assertNull(extract("令和8年4月31日").dayKey)
    }

    @Test
    fun invalid_monthDay_rejected() {
        assertNull(extract("13月3日").dayKey)
    }

    // --- Absence, ambiguity and realistic receipts ---

    @Test
    fun noDate_lowConfidence() {
        val result = extract("合計 ¥1,000")
        assertNull(result.dayKey)
        assertNull(result.time)
        assertEquals(Confidence.low, result.confidence)
    }

    @Test
    fun phoneNumber_notReadAsDate() {
        assertNull(extract("TEL 03-1234-5678").dayKey)
    }

    @Test
    fun sameDateTwice_staysHigh() {
        assertDate("2026-11-03", Confidence.high, "2026/11/03\n領収書 2026年11月3日")
    }

    @Test
    fun conflictingFullDates_firstReturned_flaggedForReview() {
        val result = extract("2026/11/03 18:42\nポイント有効期限 2027/11/30")
        assertEquals("2026-11-03", result.dayKey)
        assertEquals(Confidence.medium, result.confidence)
        assertTrue(result.needsReview)
    }

    @Test
    fun fullDatePreferredOverMonthDay() {
        val result = extract("11月1日セール\n2026/11/03 18:42")
        assertEquals("2026-11-03", result.dayKey)
        assertEquals(Confidence.high, result.confidence)
    }

    @Test
    fun realisticReceipt() {
        val text = """
            ファミリーマート 新宿店
            TEL 03-1234-5678
            2026年11月 3日(火) 18:42
            レジ001 責No.123
            合計 ¥1,280
        """.trimIndent()
        val result = extract(text)
        assertEquals("2026-11-03", result.dayKey)
        assertEquals("18:42", result.time)
        assertEquals(Confidence.high, result.confidence)
    }
}
