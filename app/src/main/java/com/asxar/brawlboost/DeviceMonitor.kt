package com.asxar.brawlboost

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.PowerManager
import android.view.WindowManager
import java.util.Locale

class DeviceMonitor(private val activity: Activity) {
    fun snapshot(): DeviceSnapshot {
        val am = activity.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val mem = ActivityManager.MemoryInfo()
        am.getMemoryInfo(mem)

        val display = if (Build.VERSION.SDK_INT >= 30) {
            activity.display
        } else {
            @Suppress("DEPRECATION")
            activity.windowManager.defaultDisplay
        }

        val rates = try {
            display?.supportedModes
                ?.map { it.refreshRate }
                ?.distinctBy { String.format(Locale.US, "%.1f", it) }
                ?.sorted()
                ?: emptyList()
        } catch (_: Exception) { emptyList() }

        val metrics = android.util.DisplayMetrics()
        @Suppress("DEPRECATION")
        activity.windowManager.defaultDisplay.getRealMetrics(metrics)

        val thermal = if (Build.VERSION.SDK_INT >= 29) {
            val pm = activity.getSystemService(Context.POWER_SERVICE) as PowerManager
            when (pm.currentThermalStatus) {
                PowerManager.THERMAL_STATUS_NONE -> "Норма"
                PowerManager.THERMAL_STATUS_LIGHT -> "Небольшой нагрев"
                PowerManager.THERMAL_STATUS_MODERATE -> "Умеренный нагрев"
                PowerManager.THERMAL_STATUS_SEVERE -> "Сильный нагрев"
                PowerManager.THERMAL_STATUS_CRITICAL -> "Критическая температура"
                PowerManager.THERMAL_STATUS_EMERGENCY -> "Аварийный нагрев"
                PowerManager.THERMAL_STATUS_SHUTDOWN -> "Перегрев"
                else -> "Недоступно"
            }
        } else "Требуется Android 10+"

        val currentRate = try { display?.refreshRate ?: 0f } catch (_: Exception) { 0f }

        return DeviceSnapshot(
            model = "${Build.MANUFACTURER} ${Build.MODEL}",
            android = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
            totalRamMb = mem.totalMem / 1048576L,
            availableRamMb = mem.availMem / 1048576L,
            resolution = "${metrics.widthPixels} × ${metrics.heightPixels}",
            currentRefreshRate = currentRate,
            supportedRefreshRates = rates,
            thermalStatus = thermal
        )
    }
}
