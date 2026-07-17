package com.cycleflow.util

import java.text.SimpleDateFormat
import java.util.*

object DateUtils {
    private val dbFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val displayFormat = SimpleDateFormat("MMM dd, yyyy", Locale.US)
    private val dayFormat = SimpleDateFormat("d", Locale.US)
    private val monthFormat = SimpleDateFormat("MMM", Locale.US)
    private val dayOfWeekFormat = SimpleDateFormat("EEE", Locale.US)
    private val fullDayFormat = SimpleDateFormat("EEEE", Locale.US)

    fun today(): String = dbFormat.format(Date())

    fun formatDisplay(dateStr: String): String {
        return try {
            val date = dbFormat.parse(dateStr)
            date?.let { displayFormat.format(it) } ?: dateStr
        } catch (e: Exception) { dateStr }
    }

    fun formatDay(dateStr: String): String {
        return try {
            val date = dbFormat.parse(dateStr)
            date?.let { dayFormat.format(it) } ?: dateStr
        } catch (e: Exception) { dateStr }
    }

    fun formatMonth(dateStr: String): String {
        return try {
            val date = dbFormat.parse(dateStr)
            date?.let { monthFormat.format(it) } ?: dateStr
        } catch (e: Exception) { dateStr }
    }

    fun formatDayOfWeek(dateStr: String): String {
        return try {
            val date = dbFormat.parse(dateStr)
            date?.let { dayOfWeekFormat.format(it) } ?: dateStr
        } catch (e: Exception) { dateStr }
    }

    fun parseDate(dateStr: String): Date? {
        return try { dbFormat.parse(dateStr) } catch (e: Exception) { null }
    }

    fun toDbString(date: Date): String = dbFormat.format(date)

    fun addDays(dateStr: String, days: Int): String {
        val cal = Calendar.getInstance()
        cal.time = parseDate(dateStr) ?: return dateStr
        cal.add(Calendar.DAY_OF_YEAR, days)
        return dbFormat.format(cal.time)
    }

    fun daysBetween(from: String, to: String): Int {
        val fromDate = parseDate(from) ?: return 0
        val toDate = parseDate(to) ?: return 0
        val diff = toDate.time - fromDate.time
        return (diff / (1000 * 60 * 60 * 24)).toInt()
    }

    fun getMonthDays(year: Int, month: Int): Int {
        val cal = Calendar.getInstance()
        cal.set(year, month, 1)
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    fun getFirstDayOfMonth(year: Int, month: Int): Int {
        val cal = Calendar.getInstance()
        cal.set(year, month, 1)
        return cal.get(Calendar.DAY_OF_WEEK)
    }

    fun getYearMonth(dateStr: String): Pair<Int, Int> {
        val date = parseDate(dateStr) ?: return Calendar.getInstance().let {
            it.get(Calendar.YEAR) to it.get(Calendar.MONTH)
        }
        val cal = Calendar.getInstance()
        cal.time = date
        return cal.get(Calendar.YEAR) to cal.get(Calendar.MONTH)
    }

    fun isToday(dateStr: String): Boolean = dateStr == today()

    fun isFuture(dateStr: String): Boolean {
        return daysBetween(today(), dateStr) > 0
    }

    fun isPast(dateStr: String): Boolean {
        return daysBetween(dateStr, today()) > 0
    }

    fun getWeekNumber(): Int {
        return Calendar.getInstance().get(Calendar.WEEK_OF_YEAR)
    }

    fun getDayOfYear(): Int {
        return Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
    }
}
