package com.example.domain

import java.text.DateFormatSymbols
import java.util.Calendar
import java.util.Locale

data class CivilDate(
  val year: Int,
  val month: Int, // 1..12
  val dayOfMonth: Int, // 1..31
)

/**
 * Pure Kotlin + Calendar date utilities compatible with minSdk 24.
 * Uses civil epoch-day integers (days since 1970-01-01) so streak and heat-map
 * math is immune to DST and timezone offset shifts.
 */
object GardenDate {

  fun todayEpochDay(nowMillis: Long = System.currentTimeMillis()): Long {
    val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
    return toEpochDay(
      year = cal.get(Calendar.YEAR),
      month = cal.get(Calendar.MONTH) + 1,
      dayOfMonth = cal.get(Calendar.DAY_OF_MONTH),
    )
  }

  /**
   * Howard Hinnant civil-from-days / days-from-civil conversion.
   * Valid for all proleptic Gregorian dates.
   */
  fun toEpochDay(year: Int, month: Int, dayOfMonth: Int): Long {
    val y = if (month <= 2) year.toLong() - 1L else year.toLong()
    val era = (if (y >= 0) y else y - 399L) / 400L
    val yoe = y - era * 400L
    val m = month.toLong()
    val doy = (153L * (m + (if (m > 2) -3L else 9L)) + 2L) / 5L + dayOfMonth.toLong() - 1L
    val doe = yoe * 365L + yoe / 4L - yoe / 100L + doy
    return era * 146097L + doe - 719468L
  }

  fun fromEpochDay(epochDay: Long): CivilDate {
    val z = epochDay + 719468L
    val era = (if (z >= 0) z else z - 146096L) / 146097L
    val doe = z - era * 146097L
    val yoe = (doe - doe / 1460L + doe / 36524L - doe / 146096L) / 365L
    val y = yoe + era * 400L
    val doy = doe - (365L * yoe + yoe / 4L - yoe / 100L)
    val mp = (5L * doy + 2L) / 153L
    val d = doy - (153L * mp + 2L) / 5L + 1L
    val m = mp + (if (mp < 10) 3L else -9L)
    val finalYear = y + (if (m <= 2) 1L else 0L)
    return CivilDate(finalYear.toInt(), m.toInt(), d.toInt())
  }

  /**
   * Returns 0 for Sunday, 1 for Monday, ..., 6 for Saturday (1970-01-01 was Thursday = 4).
   */
  fun dayOfWeekSundayZero(epochDay: Long): Int {
    val mod = ((epochDay + 4L) % 7L + 7L) % 7L
    return mod.toInt()
  }

  fun daysInMonth(year: Int, month: Int): Int {
    return when (month) {
      1, 3, 5, 7, 8, 10, 12 -> 31
      4, 6, 9, 11 -> 30
      2 -> if (isLeapYear(year)) 29 else 28
      else -> 30
    }
  }

  fun isLeapYear(year: Int): Boolean =
    (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

  fun shiftMonth(year: Int, month: Int, deltaMonths: Int): Pair<Int, Int> {
    val totalMonths = year * 12 + (month - 1) + deltaMonths
    val newYear = Math.floorDiv(totalMonths, 12)
    val newMonth = Math.floorMod(totalMonths, 12) + 1
    return newYear to newMonth
  }

  fun formatMonthYear(year: Int, month: Int, locale: Locale = Locale.getDefault()): String {
    val months = DateFormatSymbols.getInstance(locale).months
    val monthName = months.getOrElse(month - 1) { "Month $month" }
    return "$monthName $year"
  }

  fun formatShortMonth(month: Int, locale: Locale = Locale.getDefault()): String {
    val months = DateFormatSymbols.getInstance(locale).shortMonths
    return months.getOrElse(month - 1) { "" }
  }

  fun formatReadableDate(epochDay: Long, locale: Locale = Locale.getDefault()): String {
    val civil = fromEpochDay(epochDay)
    val shortMonth = formatShortMonth(civil.month, locale)
    return "$shortMonth ${civil.dayOfMonth}, ${civil.year}"
  }

  fun formatTime(hour: Int, minute: Int): String {
    val period = if (hour < 12) "AM" else "PM"
    val displayHour = when {
      hour == 0 -> 12
      hour > 12 -> hour - 12
      else -> hour
    }
    val minPadded = minute.toString().padStart(2, '0')
    return "$displayHour:$minPadded $period"
  }
}
