package com.asxar.brawlboost

import android.app.Activity
import android.os.Build
import android.view.WindowManager
import kotlin.math.abs

class FPSManager(private val activity: Activity) {
    /**
     * Requests a refresh rate for THIS launcher window only.
     * Android/game policy may ignore this request. It does not unlock FPS in another app.
     */
    fun requestLauncherRefreshRate(targetHz: Int): String {
        val display = if (Build.VERSION.SDK_INT >= 30) {
            activity.display
        } else {
            @Suppress("DEPRECATION")
            activity.windowManager.defaultDisplay
        } ?: return "Не удалось определить дисплей"

        val supported = try { display.supportedModes.map { it.refreshRate } }
        catch (_: Exception) { emptyList() }

        val match = supported.firstOrNull { abs(it - targetHz) < 1.5f }
            ?: return "$targetHz Hz не поддерживается дисплеем"

        return try {
            val attrs = activity.window.attributes
            attrs.preferredRefreshRate = match
            activity.window.attributes = attrs
            "Запрошено $targetHz Hz для окна лаунчера"
        } catch (e: Exception) {
            "Android не применил запрос: ${e.message ?: "ошибка"}"
        }
    }

    fun clearRequest(): String {
        return try {
            val attrs = activity.window.attributes
            attrs.preferredRefreshRate = 0f
            activity.window.attributes = attrs
            "Автоматический режим дисплея для лаунчера"
        } catch (e: Exception) {
            "Не удалось сбросить режим: ${e.message ?: "ошибка"}"
        }
    }
}
