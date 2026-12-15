package com.amienigma.noctis.features.launcher

import android.content.Context
import android.content.SharedPreferences

/**
 * FocusModeEngine - Kotlin implementation for NOCTIS Android launcher
 * Handles focus sessions, DND integration, and allowed apps.
 */
class FocusModeEngine(private val context: Context) {
    private var active = false
    private var sessionStart: Long = 0
    private var durationMs: Long = 25 * 60 * 1000
    private val allowedApps = mutableSetOf<String>()
    private val prefs: SharedPreferences = context.getSharedPreferences("focus_mode", Context.MODE_PRIVATE)

    fun start(allowed: List<String> = emptyList(), minutes: Int = 25): Map<String, Any> {
        active = true
        sessionStart = System.currentTimeMillis()
        durationMs = minutes * 60 * 1000L
        allowedApps.clear()
        allowedApps.addAll(allowed)
        saveState()
        return mapOf(
            "status" to "started",
            "endsAt" to (sessionStart + durationMs)
        )
    }

    fun stop(): Map<String, Any> {
        if (!active) return mapOf("status" to "idle")
        val actual = System.currentTimeMillis() - sessionStart
        active = false
        allowedApps.clear()
        saveState()
        return mapOf("status" to "stopped", "duration" to actual)
    }

    fun isAppAllowed(packageName: String): Boolean {
        if (!active) return true
        if (System.currentTimeMillis() > sessionStart + durationMs) {
            stop()
            return true
        }
        return allowedApps.isEmpty() || allowedApps.contains(packageName)
    }

    fun getRemainingMs(): Long {
        if (!active) return 0
        return maxOf(0, sessionStart + durationMs - System.currentTimeMillis())
    }

    fun addAllowed(packageName: String) {
        allowedApps.add(packageName)
        saveState()
    }

    private fun saveState() {
        prefs.edit()
            .putBoolean("active", active)
            .putLong("sessionStart", sessionStart)
            .putLong("durationMs", durationMs)
            .putStringSet("allowed", allowedApps)
            .apply()
    }

    fun restore() {
        active = prefs.getBoolean("active", false)
        sessionStart = prefs.getLong("sessionStart", 0)
        durationMs = prefs.getLong("durationMs", 25 * 60 * 1000L)
        allowedApps.clear()
        prefs.getStringSet("allowed", emptySet())?.let { allowedApps.addAll(it) }
    }
}
