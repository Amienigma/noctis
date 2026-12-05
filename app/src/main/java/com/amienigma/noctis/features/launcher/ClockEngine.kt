package com.amienigma.noctis.features.launcher

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * ClockEngine - Advanced clock, calendar, and time display for NOCTIS OS
 * Handles multiple time formats, world clocks, and alarm integration.
 */
class ClockEngine {
    private var format24Hour: Boolean = true
    private var showSeconds: Boolean = false
    private var timezone: String = "America/Chicago"
    private val alarms = mutableListOf<Alarm>()
    private val worldClocks = mutableListOf<WorldClock>()

    data class Alarm(
        val id: String,
        val hour: Int,
        val minute: Int,
        val label: String,
        val enabled: Boolean = true,
        val days: List<Int> = listOf(1, 2, 3, 4, 5) // Mon-Fri
    )

    data class WorldClock(
        val city: String,
        val timezone: String,
        val offset: Int
    )

    fun getCurrentTime(): String {
        val now = LocalDateTime.now()
        val pattern = buildString {
            append(if (format24Hour) "HH" else "hh")
            append(":mm")
            if (showSeconds) append(":ss")
            if (!format24Hour) append(" a")
        }
        return now.format(DateTimeFormatter.ofPattern(pattern, Locale.getDefault()))
    }

    fun getDate(): String {
        val now = LocalDateTime.now()
        return now.format(DateTimeFormatter.ofPattern("EEEE, MMMM d", Locale.getDefault()))
    }

    fun setFormat24Hour(enabled: Boolean) {
        format24Hour = enabled
    }

    fun setShowSeconds(enabled: Boolean) {
        showSeconds = enabled
    }

    fun addAlarm(hour: Int, minute: Int, label: String): Alarm {
        val alarm = Alarm(
            id = "alarm_${System.currentTimeMillis()}",
            hour = hour.coerceIn(0, 23),
            minute = minute.coerceIn(0, 59),
            label = label
        )
        alarms.add(alarm)
        return alarm
    }

    fun removeAlarm(id: String): Boolean {
        return alarms.removeIf { it.id == id }
    }

    fun getAlarms(): List<Alarm> = alarms.toList()

    fun toggleAlarm(id: String): Boolean {
        val alarm = alarms.find { it.id == id } ?: return false
        val index = alarms.indexOf(alarm)
        alarms[index] = alarm.copy(enabled = !alarm.enabled)
        return true
    }

    fun addWorldClock(city: String, timezone: String, offset: Int) {
        worldClocks.add(WorldClock(city, timezone, offset))
    }

    fun getWorldClocks(): List<WorldClock> = worldClocks.toList()

    fun getTimeForTimezone(timezone: String): String {
        // Simplified - in real app would use ZoneId
        return getCurrentTime()
    }

    fun getUpcomingAlarms(limit: Int = 3): List<Alarm> {
        return alarms.filter { it.enabled }.take(limit)
    }

    fun formatTime(hour: Int, minute: Int): String {
        val h = if (format24Hour) hour else if (hour == 0) 12 else if (hour > 12) hour - 12 else hour
        val ampm = if (!format24Hour) if (hour < 12) " AM" else " PM" else ""
        return String.format("%02d:%02d%s", h, minute, ampm)
    }

    fun getSecondsUntil(hour: Int, minute: Int): Long {
        val now = LocalDateTime.now()
        val target = now.withHour(hour).withMinute(minute).withSecond(0)
        val adjusted = if (target.isBefore(now)) target.plusDays(1) else target
        return java.time.Duration.between(now, adjusted).seconds
    }
}
