package com.example.budget.util

import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter

object DateRange {
    val zone: ZoneId = ZoneId.systemDefault()
    private val monthLabel = DateTimeFormatter.ofPattern("yyyy 年 M 月")
    private val dayLabel = DateTimeFormatter.ofPattern("M月d日")
    private val fullDayLabel = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    fun monthStartMillis(month: YearMonth): Long =
        month.atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()

    fun monthEndMillis(month: YearMonth): Long =
        month.plusMonths(1).atDay(1).atStartOfDay(zone).toInstant().toEpochMilli() - 1

    fun todayMillis(): Long = LocalDate.now(zone).atStartOfDay(zone).toInstant().toEpochMilli()

    fun toLocalDate(millis: Long): LocalDate =
        Instant.ofEpochMilli(millis).atZone(zone).toLocalDate()

    fun startOfDayMillis(date: LocalDate): Long = date.atStartOfDay(zone).toInstant().toEpochMilli()

    fun endOfDayMillis(date: LocalDate): Long =
        date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli() - 1

    fun todayRangeMillis(today: LocalDate = LocalDate.now(zone)): Pair<Long, Long> =
        startOfDayMillis(today) to endOfDayMillis(today)

    fun lastSevenDaysRangeMillis(today: LocalDate = LocalDate.now(zone)): Pair<Long, Long> =
        startOfDayMillis(today.minusDays(6)) to endOfDayMillis(today)

    fun monthLabel(month: YearMonth): String = month.format(monthLabel)

    fun dayLabel(millis: Long): String = toLocalDate(millis).format(dayLabel)

    fun fullDayLabel(millis: Long): String = toLocalDate(millis).format(fullDayLabel)

    fun todayDisplayLabel(today: LocalDate = LocalDate.now(zone)): String =
        "今天（${today.format(dayLabel)}）"

    fun lastSevenDaysDisplayLabel(today: LocalDate = LocalDate.now(zone)): String =
        "${today.minusDays(6).format(dayLabel)} - ${today.format(dayLabel)}"

    fun currentMonth(): YearMonth = YearMonth.now(zone)
}
