package com.qinglv.fit.ui.components

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

object DateUtils {
    private val monthDayFmt = DateTimeFormatter.ofPattern("M月d日")
    private val fullMonthFmt = DateTimeFormatter.ofPattern("yyyy年M月")
    private val shortAxisFmt = DateTimeFormatter.ofPattern("M/d")

    fun todayLabel(epochDay: Long): String {
        val date = LocalDate.ofEpochDay(epochDay)
        val week = when (date.dayOfWeek) {
            DayOfWeek.MONDAY -> "周一"
            DayOfWeek.TUESDAY -> "周二"
            DayOfWeek.WEDNESDAY -> "周三"
            DayOfWeek.THURSDAY -> "周四"
            DayOfWeek.FRIDAY -> "周五"
            DayOfWeek.SATURDAY -> "周六"
            DayOfWeek.SUNDAY -> "周日"
            null -> ""
        }
        return "${date.format(monthDayFmt)} · $week"
    }

    fun relativeOrDateLabel(epochDay: Long, todayEpochDay: Long): String {
        return when (todayEpochDay - epochDay) {
            0L -> "今天"
            1L -> "昨天"
            2L -> "前天"
            else -> {
                val d = LocalDate.ofEpochDay(epochDay)
                val today = LocalDate.ofEpochDay(todayEpochDay)
                if (d.year == today.year) d.format(monthDayFmt) else "${d.year}年${d.format(monthDayFmt)}"
            }
        }
    }

    fun shortDate(epochDay: Long): String = LocalDate.ofEpochDay(epochDay).format(shortAxisFmt)

    fun monthTitle(yearMonth: YearMonth): String = yearMonth.format(fullMonthFmt)
}
