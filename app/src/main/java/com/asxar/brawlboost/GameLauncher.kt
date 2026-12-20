package com.asxar.brawlboost

import android.app.Activity
import android.content.Intent

class GameLauncher(private val activity: Activity) {
    companion object {
        const val BRAWL_PACKAGE = "com.supercell.brawlstars"
    }

    fun launch(): String {
        return try {
            val intent: Intent? = activity.packageManager.getLaunchIntentForPackage(BRAWL_PACKAGE)
            if (intent == null) {
                "Brawl Stars не найдена. Установи игру из официального магазина."
            } else {
                activity.startActivity(intent)
                "Запуск Brawl Stars..."
            }
        } catch (e: Exception) {
            "Ошибка запуска: ${e.message ?: "неизвестная ошибка"}"
        }
    }
}
