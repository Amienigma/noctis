package com.amienigma.noctis.features.launcher

import android.content.Context
import android.content.Intent
import android.os.BatteryManager
import android.os.PowerManager

/**
 * BatteryEngine - Battery status, power saving, and optimization for NOCTIS launcher
 * Provides battery level monitoring, charging state, and power profile management.
 */
class BatteryEngine(private val context: Context) {
    private val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
    private val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager

    data class BatteryStatus(
        val level: Int,
        val isCharging: Boolean,
        val chargingType: String,
        val temperature: Float,
        val voltage: Int,
        val health: String,
        val powerSaveMode: Boolean
    )

    fun getStatus(): BatteryStatus {
        val level = batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        val intent = context.registerReceiver(null, android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
        val chargePlug = intent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, -1) ?: -1
        val chargingType = when (chargePlug) {
            BatteryManager.BATTERY_PLUGGED_USB -> "USB"
            BatteryManager.BATTERY_PLUGGED_AC -> "AC"
            BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Wireless"
            else -> "None"
        }
        val temp = (intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0) / 10.0f
        val voltage = intent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) ?: 0
        val healthInt = intent?.getIntExtra(BatteryManager.EXTRA_HEALTH, -1) ?: -1
        val health = when (healthInt) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "Good"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Overheat"
            BatteryManager.BATTERY_HEALTH_DEAD -> "Dead"
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Over Voltage"
            else -> "Unknown"
        }
        val powerSave = powerManager.isPowerSaveMode

        return BatteryStatus(level, isCharging, chargingType, temp, voltage, health, powerSave)
    }

    fun isLowBattery(): Boolean = getStatus().level <= 15

    fun isCriticalBattery(): Boolean = getStatus().level <= 5

    fun getEstimatedTimeRemaining(): Long {
        val status = getStatus()
        if (status.isCharging) return -1
        val drainRate = 5
        return ((status.level / drainRate) * 3600000L)
    }

    fun suggestPowerSaving(): List<String> {
        val suggestions = mutableListOf<String>()
        val status = getStatus()
        if (status.level < 30) suggestions.add("Enable power saving mode")
        if (status.temperature > 40) suggestions.add("Device is warm - reduce brightness")
        if (!status.powerSaveMode && status.level < 20) suggestions.add("Consider enabling battery saver")
        return suggestions
    }

    fun setPowerSaveMode(enabled: Boolean) {
        // Simulation hook - requires system permissions in production
    }

    enum class PowerProfile { PERFORMANCE, BALANCED, BATTERY_SAVER, ULTRA_SAVER }

    fun applyProfile(profile: PowerProfile) {
        when (profile) {
            PowerProfile.PERFORMANCE -> { /* high refresh */ }
            PowerProfile.BALANCED -> { /* default */ }
            PowerProfile.BATTERY_SAVER -> { /* reduce animations */ }
            PowerProfile.ULTRA_SAVER -> { /* grayscale, minimal */ }
        }
    }

    fun getCurrentProfile(): PowerProfile {
        return if (powerManager.isPowerSaveMode) PowerProfile.BATTERY_SAVER else PowerProfile.BALANCED
    }

    private val listeners = mutableListOf<(BatteryStatus) -> Unit>()

    fun addListener(listener: (BatteryStatus) -> Unit) {
        listeners.add(listener)
    }

    fun removeListener(listener: (BatteryStatus) -> Unit) {
        listeners.remove(listener)
    }

    fun notifyListeners() {
        val status = getStatus()
        listeners.forEach { it(status) }
    }
}
