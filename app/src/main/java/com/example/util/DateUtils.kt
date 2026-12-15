package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object DateUtils {
    private val idLocale = Locale("id", "ID")

    val dayNamesFull = listOf(
        1 to "Senin",
        2 to "Selasa",
        3 to "Rabu",
        4 to "Kamis",
        5 to "Jumat",
        6 to "Sabtu",
        7 to "Minggu",
    )

    val dayNamesShort = listOf(
        1 to "Sen",
        2 to "Sel",
        3 to "Rab",
        4 to "Kam",
        5 to "Jum",
        6 to "Sab",
        7 to "Min",
    )

    val monthNames = listOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember",
    )

    private fun dateKeyFormatter(): SimpleDateFormat =
        SimpleDateFormat("yyyy-MM-dd", Locale.US)

    private fun shortDateFormatter(): SimpleDateFormat =
        SimpleDateFormat("d MMM", idLocale)

    private fun mediumDateFormatter(): SimpleDateFormat =
        SimpleDateFormat("d MMM yyyy", idLocale)

    private fun fullDateFormatter(): SimpleDateFormat =
        SimpleDateFormat("EEEE, d MMMM yyyy", idLocale)

    private fun timeFormatter(): SimpleDateFormat =
        SimpleDateFormat("HH:mm", Locale.US)

    fun todayDayOfWeek(): Int {
        val cal = Calendar.getInstance()
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 1
            Calendar.TUESDAY -> 2
            Calendar.WEDNESDAY -> 3
            Calendar.THURSDAY -> 4
            Calendar.FRIDAY -> 5
            Calendar.SATURDAY -> 6
            Calendar.SUNDAY -> 7
            else -> 1
        }
    }

    fun dayName(dayOfWeek: Int): String =
        dayNamesFull.firstOrNull { it.first == dayOfWeek }?.second ?: "Senin"

    fun dayShortName(dayOfWeek: Int): String =
        dayNamesShort.firstOrNull { it.first == dayOfWeek }?.second ?: "Sen"

    fun todayDateKey(): String = dateKeyFormatter().format(Date())

    fun dateKeyFromMillis(millis: Long): String = dateKeyFormatter().format(Date(millis))

    fun dateKeyOffset(daysOffset: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, daysOffset)
        return dateKeyFormatter().format(cal.time)
    }

    fun dateKeyFor(year: Int, monthZeroBased: Int, day: Int): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, day)
        }
        return dateKeyFormatter().format(cal.time)
    }

    fun parseDateKey(dateKey: String): Calendar? {
        return try {
            val date = dateKeyFormatter().parse(dateKey) ?: return null
            Calendar.getInstance().apply { time = date }
        } catch (_: Exception) {
            null
        }
    }

    fun millisFromDateKey(dateKey: String, hour: Int = 23, minute: Int = 59): Long {
        val cal = parseDateKey(dateKey) ?: Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, hour)
        cal.set(Calendar.MINUTE, minute)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun deadlineMillisOffset(daysOffset: Int, hour: Int = 23, minute: Int = 59): Long {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, daysOffset)
        cal.set(Calendar.HOUR_OF_DAY, hour)
        cal.set(Calendar.MINUTE, minute)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun formatFullDateToday(): String = fullDateFormatter().format(Date())

    fun formatShortDate(millis: Long): String = shortDateFormatter().format(Date(millis))

    fun formatMediumDate(millis: Long): String = mediumDateFormatter().format(Date(millis))

    fun formatDateKeyReadable(dateKey: String): String {
        val cal = parseDateKey(dateKey) ?: return dateKey
        return mediumDateFormatter().format(cal.time)
    }

    fun formatTime(millis: Long): String = timeFormatter().format(Date(millis))

    fun daysUntil(deadlineMillis: Long): Int {
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val target = Calendar.getInstance().apply {
            timeInMillis = deadlineMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val diffMillis = target.timeInMillis - today.timeInMillis
        return (diffMillis / (24L * 60L * 60L * 1000L)).toInt()
    }

    fun formatDeadlineBadge(deadlineMillis: Long): String {
        return when (val d = daysUntil(deadlineMillis)) {
            0 -> "Hari ini"
            1 -> "Besok"
            in 2..7 -> "$d hari lagi"
            -1 -> "Kemarin"
            in Int.MIN_VALUE..-2 -> "Terlambat ${abs(d)}h"
            else -> formatShortDate(deadlineMillis)
        }
    }

    fun getGreetingIndonesian(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 4..10 -> "Selamat pagi"
            in 11..14 -> "Selamat siang"
            in 15..17 -> "Selamat sore"
            else -> "Selamat malam"
        }
    }

    fun formatDuration(minutes: Int): String {
        if (minutes <= 0) return "0 mnt"
        val hours = minutes / 60
        val rem = minutes % 60
        return when {
            hours > 0 && rem > 0 -> "${hours}j ${rem}m"
            hours > 0 -> "${hours} jam"
            else -> "$rem mnt"
        }
    }

    fun formatTimer(seconds: Int): String {
        val mins = (seconds / 60).coerceAtLeast(0)
        val secs = (seconds % 60).coerceAtLeast(0)
        return String.format(Locale.US, "%02d:%02d", mins, secs)
    }

    /** Returns last 7 days as pairs of (dateKey, shortDayLabel). Oldest first, today last. */
    fun getLast7Days(): List<Pair<String, String>> {
        val result = mutableListOf<Pair<String, String>>()
        val fmt = dateKeyFormatter()
        for (i in 6 downTo 0) {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -i)
            val key = fmt.format(cal.time)
            val dow = when (cal.get(Calendar.DAY_OF_WEEK)) {
                Calendar.MONDAY -> 1
                Calendar.TUESDAY -> 2
                Calendar.WEDNESDAY -> 3
                Calendar.THURSDAY -> 4
                Calendar.FRIDAY -> 5
                Calendar.SATURDAY -> 6
                else -> 7
            }
            result.add(key to dayShortName(dow))
        }
        return result
    }

    fun monthLabel(year: Int, monthZeroBased: Int): String {
        val name = monthNames.getOrElse(monthZeroBased) { "Januari" }
        return "$name $year"
    }

    fun daysInMonth(year: Int, monthZeroBased: Int): Int {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    /** 0 = Monday .. 6 = Sunday offset for the 1st day of the given month. */
    fun firstDayOffsetMondayBased(year: Int, monthZeroBased: Int): Int {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            Calendar.SUNDAY -> 6
            else -> 0
        }
    }

    fun currentYearMonth(): Pair<Int, Int> {
        val cal = Calendar.getInstance()
        return cal.get(Calendar.YEAR) to cal.get(Calendar.MONTH)
    }
}
