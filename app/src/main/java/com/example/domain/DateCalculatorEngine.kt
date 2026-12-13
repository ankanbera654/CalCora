package com.example.domain

import java.util.Calendar
import java.util.GregorianCalendar
import java.util.Locale
import kotlin.math.abs

data class SimpleDate(
  val year: Int,
  val month: Int, // 1..12
  val day: Int,   // 1..31
) : Comparable<SimpleDate> {

  override fun compareTo(other: SimpleDate): Int {
    if (year != other.year) return year.compareTo(other.year)
    if (month != other.month) return month.compareTo(other.month)
    return day.compareTo(other.day)
  }

  fun formatDisplay(): String {
    val monthName = monthNames.getOrElse(month - 1) { "Jan" }
    return String.format(Locale.US, "%s %02d, %d", monthName, day, year)
  }

  fun formatIso(): String = String.format(Locale.US, "%04d-%02d-%02d", year, month, day)

  companion object {
    private val monthNames = listOf(
      "Jan", "Feb", "Mar", "Apr", "May", "Jun",
      "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )

    fun today(): SimpleDate {
      val cal = Calendar.getInstance()
      return SimpleDate(
        year = cal.get(Calendar.YEAR),
        month = cal.get(Calendar.MONTH) + 1,
        day = cal.get(Calendar.DAY_OF_MONTH),
      )
    }

    fun fromMillis(millis: Long): SimpleDate {
      val cal = Calendar.getInstance()
      cal.timeInMillis = millis
      return SimpleDate(
        year = cal.get(Calendar.YEAR),
        month = cal.get(Calendar.MONTH) + 1,
        day = cal.get(Calendar.DAY_OF_MONTH),
      )
    }
  }
}

enum class DateAddUnit(val label: String) {
  DAYS("Days"),
  WEEKS("Weeks"),
  MONTHS("Months"),
  YEARS("Years"),
}

data class DateDiffResult(
  val totalDays: Long,
  val years: Int,
  val months: Int,
  val days: Int,
  val weekdays: Long,
  val weekendDays: Long,
  val weeks: Long,
  val remainingDaysAfterWeeks: Long,
)

data class AgeResult(
  val years: Int,
  val months: Int,
  val days: Int,
  val totalDaysLived: Long,
  val bornDayOfWeek: String,
  val nextBirthdayDays: Long,
  val nextBirthdayMonths: Int,
  val nextBirthdayRemDays: Int,
)

data class TimeDurationResult(
  val hours: Int,
  val minutes: Int,
  val totalMinutes: Int,
  val decimalHours: Double,
  val crossesMidnight: Boolean,
)

object DateCalculatorEngine {

  private val dayOfWeekNames = listOf(
    "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"
  )

  fun isValidDate(year: Int, month: Int, day: Int): Boolean {
    if (year !in 1..9999 || month !in 1..12) return false
    val maxDays = daysInMonth(year, month)
    return day in 1..maxDays
  }

  fun daysInMonth(year: Int, month: Int): Int {
    val cal = GregorianCalendar(year, month - 1, 1)
    return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
  }

  fun dayOfWeekName(date: SimpleDate): String {
    val cal = toCalendar(date)
    val dow = cal.get(Calendar.DAY_OF_WEEK) // 1 = Sunday .. 7 = Saturday
    return dayOfWeekNames.getOrElse(dow - 1) { "Monday" }
  }

  fun toEpochDays(date: SimpleDate): Long {
    val cal = GregorianCalendar(date.year, date.month - 1, date.day)
    cal.set(Calendar.HOUR_OF_DAY, 12)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    return kotlin.math.floor(cal.timeInMillis / 86_400_000.0).toLong()
  }

  private fun toCalendar(date: SimpleDate): GregorianCalendar =
    GregorianCalendar(date.year, date.month - 1, date.day, 12, 0, 0)

  fun calculateDateDifference(start: SimpleDate, end: SimpleDate): DateDiffResult {
    val (from, to) = if (start <= end) start to end else end to start
    val totalDays = toEpochDays(to) - toEpochDays(from)

    // Calendar Y/M/D breakdown
    var years = to.year - from.year
    var months = to.month - from.month
    var days = to.day - from.day

    if (days < 0) {
      val prevMonth = if (to.month == 1) 12 else to.month - 1
      val prevYear = if (to.month == 1) to.year - 1 else to.year
      days += daysInMonth(prevYear, prevMonth)
      months -= 1
    }
    if (months < 0) {
      months += 12
      years -= 1
    }

    val weekdays = countWeekdays(from, to)
    val weekendDays = totalDays - weekdays

    return DateDiffResult(
      totalDays = totalDays,
      years = years,
      months = months,
      days = days,
      weekdays = weekdays,
      weekendDays = weekendDays,
      weeks = totalDays / 7L,
      remainingDaysAfterWeeks = totalDays % 7L,
    )
  }

  private fun countWeekdays(from: SimpleDate, to: SimpleDate): Long {
    val total = toEpochDays(to) - toEpochDays(from)
    if (total <= 0L) return 0L
    val fullWeeks = total / 7L
    var weekdays = fullWeeks * 5L
    val rem = (total % 7L).toInt()
    val cal = toCalendar(from)
    for (i in 0 until rem) {
      val dow = cal.get(Calendar.DAY_OF_WEEK)
      if (dow != Calendar.SATURDAY && dow != Calendar.SUNDAY) {
        weekdays++
      }
      cal.add(Calendar.DAY_OF_MONTH, 1)
    }
    return weekdays
  }

  fun addOrSubtract(
    date: SimpleDate,
    amount: Int,
    unit: DateAddUnit,
    isAdd: Boolean,
  ): SimpleDate {
    val delta = if (isAdd) amount else -amount
    val cal = toCalendar(date)
    when (unit) {
      DateAddUnit.DAYS -> cal.add(Calendar.DAY_OF_MONTH, delta)
      DateAddUnit.WEEKS -> cal.add(Calendar.WEEK_OF_YEAR, delta)
      DateAddUnit.MONTHS -> cal.add(Calendar.MONTH, delta)
      DateAddUnit.YEARS -> cal.add(Calendar.YEAR, delta)
    }
    return SimpleDate(
      year = cal.get(Calendar.YEAR),
      month = cal.get(Calendar.MONTH) + 1,
      day = cal.get(Calendar.DAY_OF_MONTH),
    )
  }

  fun calculateAge(dob: SimpleDate, referenceDate: SimpleDate = SimpleDate.today()): AgeResult? {
    if (dob > referenceDate) return null
    val diff = calculateDateDifference(dob, referenceDate)
    val bornDay = dayOfWeekName(dob)

    // Next birthday
    var nextYear = referenceDate.year
    val bdayDayThisYear = dob.day.coerceAtMost(daysInMonth(nextYear, dob.month))
    var nextBday = SimpleDate(nextYear, dob.month, bdayDayThisYear)
    if (nextBday < referenceDate) {
      nextYear += 1
      val bdayDayNextYear = dob.day.coerceAtMost(daysInMonth(nextYear, dob.month))
      nextBday = SimpleDate(nextYear, dob.month, bdayDayNextYear)
    }
    val nextDiff = calculateDateDifference(referenceDate, nextBday)

    return AgeResult(
      years = diff.years,
      months = diff.months,
      days = diff.days,
      totalDaysLived = diff.totalDays,
      bornDayOfWeek = bornDay,
      nextBirthdayDays = nextDiff.totalDays,
      nextBirthdayMonths = nextDiff.months,
      nextBirthdayRemDays = nextDiff.days,
    )
  }

  fun calculateTimeDuration(
    startHour: Int,
    startMinute: Int,
    endHour: Int,
    endMinute: Int,
  ): TimeDurationResult {
    val startTotal = startHour.coerceIn(0, 23) * 60 + startMinute.coerceIn(0, 59)
    val endTotal = endHour.coerceIn(0, 23) * 60 + endMinute.coerceIn(0, 59)
    val crossesMidnight = endTotal < startTotal
    val diffMinutes = if (crossesMidnight) (24 * 60 - startTotal) + endTotal else endTotal - startTotal
    return TimeDurationResult(
      hours = diffMinutes / 60,
      minutes = diffMinutes % 60,
      totalMinutes = diffMinutes,
      decimalHours = diffMinutes / 60.0,
      crossesMidnight = crossesMidnight,
    )
  }

  fun calculateWorkingDays(
    start: SimpleDate,
    end: SimpleDate,
    includeEndDay: Boolean = true,
  ): Long {
    val (from, to) = if (start <= end) start to end else end to start
    var count = countWeekdays(from, to)
    if (includeEndDay) {
      val endDow = toCalendar(to).get(Calendar.DAY_OF_WEEK)
      if (endDow != Calendar.SATURDAY && endDow != Calendar.SUNDAY) {
        count++
      }
    }
    return count
  }

  fun daysUntilTarget(target: SimpleDate, today: SimpleDate = SimpleDate.today()): Long =
    toEpochDays(target) - toEpochDays(today)
}
