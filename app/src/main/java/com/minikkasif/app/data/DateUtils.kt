package com.minikkasif.app.data

import java.util.Calendar
import java.util.Locale

/**
 * Tarih işlemleri bilinçli olarak `java.util.Calendar` ile yapılır.
 * minSdk 23'te `java.time` desugaring gerektirdiği için ek bağımlılık istemiyoruz.
 */
object DateUtils {

    private val weekdays = arrayOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz")

    fun key(cal: Calendar): String = String.format(
        Locale.US,
        "%04d-%02d-%02d",
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH) + 1,
        cal.get(Calendar.DAY_OF_MONTH)
    )

    fun todayKey(): String = key(Calendar.getInstance())

    fun keyAt(epochMillis: Long): String = key(
        Calendar.getInstance().apply { timeInMillis = epochMillis }
    )

    fun parse(key: String?): Calendar? {
        if (key == null) return null
        val parts = key.split("-")
        if (parts.size != 3) return null
        val year = parts[0].toIntOrNull() ?: return null
        val month = parts[1].toIntOrNull() ?: return null
        val day = parts[2].toIntOrNull() ?: return null
        if (year !in 1970..2100 || month !in 1..12 || day !in 1..31) return null

        val cal = Calendar.getInstance()
        cal.clear()
        cal.isLenient = false
        return try {
            cal.set(year, month - 1, day)
            if (cal.get(Calendar.YEAR) != year ||
                cal.get(Calendar.MONTH) != month - 1 ||
                cal.get(Calendar.DAY_OF_MONTH) != day
            ) {
                null
            } else {
                cal
            }
        } catch (_: Exception) {
            null
        }
    }

    fun validDay(key: String?): Boolean = parse(key) != null

    fun addDays(cal: Calendar, amount: Int): Calendar {
        val copy = cal.clone() as Calendar
        copy.add(Calendar.DAY_OF_YEAR, amount)
        return copy
    }

    fun addDays(key: String, amount: Int): String? {
        val cal = parse(key) ?: return null
        return key(addDays(cal, amount))
    }

    fun lastDays(count: Int): List<String> {
        val today = Calendar.getInstance()
        return (count - 1 downTo 0).map { key(addDays(today, -it)) }
    }

    fun weekdayIndex(key: String): Int {
        val cal = parse(key) ?: return 0
        return (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7
    }

    fun weekdayLabel(key: String): String = weekdays[weekdayIndex(key)]

    fun shortDate(key: String): String {
        val cal = parse(key) ?: return key
        return String.format(
            Locale.US,
            "%02d.%02d",
            cal.get(Calendar.DAY_OF_MONTH),
            cal.get(Calendar.MONTH) + 1
        )
    }

    fun dayOfYear(key: String = todayKey()): Int {
        val cal = parse(key) ?: Calendar.getInstance()
        return cal.get(Calendar.DAY_OF_YEAR)
    }

    /** Kalan süreyi duvar saati gibi biçimler: 29:59 */
    fun formatClock(remainingMillis: Long): String {
        val totalSeconds = ((remainingMillis.coerceAtLeast(0L) + 999L) / 1000L)
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }

    fun timeAgo(timestamp: Long): String {
        val now = System.currentTimeMillis()
        val diff = (now - timestamp).coerceAtLeast(0L)
        val minutes = diff / 60_000L
        if (minutes < 1) return "az önce"
        if (minutes < 60) return "$minutes dk önce"
        val hours = minutes / 60
        if (hours < 24) return "$hours sa önce"
        val days = hours / 24
        if (days == 1L) return "dün"
        if (days < 7) return "$days gün önce"
        return shortDate(keyAt(timestamp))
    }
}
