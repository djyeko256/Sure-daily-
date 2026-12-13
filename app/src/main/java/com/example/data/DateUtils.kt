package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object DateUtils {
  private const val ISO_PATTERN = "yyyy-MM-dd"
  private const val SHORT_PATTERN = "MMM d"

  fun todayDateKey(): String = dateKeyDaysAgo(0)

  fun dateKeyDaysAgo(daysAgo: Int): String {
    val calendar = Calendar.getInstance()
    calendar.add(Calendar.DAY_OF_YEAR, -daysAgo)
    return SimpleDateFormat(ISO_PATTERN, Locale.US).format(calendar.time)
  }

  fun formatDisplayDate(dateKey: String): String {
    val today = todayDateKey()
    val yesterday = dateKeyDaysAgo(1)
    return when (dateKey) {
      today -> "Today"
      yesterday -> "Yesterday"
      else -> {
        val parser = SimpleDateFormat(ISO_PATTERN, Locale.US)
        val formatter = SimpleDateFormat(SHORT_PATTERN, Locale.US)
        val parsed = runCatching { parser.parse(dateKey) }.getOrNull()
        if (parsed != null) formatter.format(parsed) else dateKey
      }
    }
  }

  fun formatShortAxisDate(dateKey: String): String {
    val parser = SimpleDateFormat(ISO_PATTERN, Locale.US)
    val formatter = SimpleDateFormat("M/d", Locale.US)
    val parsed = runCatching { parser.parse(dateKey) }.getOrNull()
    return if (parsed != null) formatter.format(parsed) else dateKey
  }
}
