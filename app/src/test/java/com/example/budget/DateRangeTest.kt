package com.example.budget

import com.example.budget.util.DateRange
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class DateRangeTest {
    @Test
    fun monthRangeCoversWholeMonth() {
        val month = YearMonth.of(2026, 2)
        val start = DateRange.monthStartMillis(month)
        val end = DateRange.monthEndMillis(month)
        assertTrue("end after start", end > start)
        assertEquals(DateRange.toLocalDate(start).dayOfMonth, 1)
        assertEquals(DateRange.toLocalDate(end).monthValue, 2)
        assertEquals(DateRange.toLocalDate(end).dayOfMonth, 28)
    }

    @Test
    fun monthRangeEndsOneMillisecondBeforeNextMonth() {
        val month = YearMonth.of(2026, 3)
        val end = DateRange.monthEndMillis(month)
        val nextStart = DateRange.monthStartMillis(month.plusMonths(1))
        assertEquals(nextStart - 1, end)
    }

    @Test
    fun dayLabelsUseExpectedFormat() {
        val millis = DateRange.startOfDayMillis(LocalDate.of(2026, 12, 8))
        assertEquals("12月8日", DateRange.dayLabel(millis))
        assertEquals("2026-12-08", DateRange.fullDayLabel(millis))
    }

    @Test
    fun monthLabelUsesExpectedFormat() {
        assertEquals("2026 年 12 月", DateRange.monthLabel(YearMonth.of(2026, 12)))
    }

    @Test
    fun todayRangeCoversWholeLocalDay() {
        val today = LocalDate.of(2026, 12, 10)
        val (start, end) = DateRange.todayRangeMillis(today)
        val expectedStart = DateRange.startOfDayMillis(today)
        val expectedEnd = DateRange.startOfDayMillis(today.plusDays(1)) - 1
        assertEquals(expectedStart, start)
        assertEquals(expectedEnd, end)
        val midday = expectedStart + 8 * 60 * 60 * 1000L
        assertTrue(midday in start..end)
    }

    @Test
    fun lastSevenDaysRangeCoversSevenInclusiveDays() {
        val today = LocalDate.of(2026, 12, 10)
        val (start, end) = DateRange.lastSevenDaysRangeMillis(today)
        assertEquals(LocalDate.of(2026, 12, 4), DateRange.toLocalDate(start))
        assertEquals(LocalDate.of(2026, 12, 10), DateRange.toLocalDate(end))
        assertEquals(DateRange.startOfDayMillis(today.plusDays(1)) - 1, end)
    }

    @Test
    fun lastSevenDaysRangeCrossesMonthBoundary() {
        val today = LocalDate.of(2026, 3, 2)
        val (start, end) = DateRange.lastSevenDaysRangeMillis(today)
        assertEquals(LocalDate.of(2026, 2, 24), DateRange.toLocalDate(start))
        assertEquals(LocalDate.of(2026, 3, 2), DateRange.toLocalDate(end))
    }

    @Test
    fun periodDisplayLabelsUseExpectedFormat() {
        val today = LocalDate.of(2026, 12, 10)
        assertEquals("今天（12月10日）", DateRange.todayDisplayLabel(today))
        assertEquals("12月4日 - 12月10日", DateRange.lastSevenDaysDisplayLabel(today))
    }
}
