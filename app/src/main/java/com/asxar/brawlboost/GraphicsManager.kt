package com.asxar.brawlboost

import android.content.Context

class GraphicsManager(context: Context) {
    private val prefs = context.getSharedPreferences("asxar_settings", Context.MODE_PRIVATE)

    fun savePreset(preset: GraphicsPreset) {
        prefs.edit().putString("graphics_preset", preset.name).apply()
    }

    fun loadPreset(): GraphicsPreset {
        val raw = prefs.getString("graphics_preset", GraphicsPreset.BALANCED.name)
        return runCatching { GraphicsPreset.valueOf(raw ?: GraphicsPreset.BALANCED.name) }
            .getOrDefault(GraphicsPreset.BALANCED)
    }

    fun saveTargetFps(fps: Int) {
        prefs.edit().putInt("target_fps", fps).apply()
    }

    fun loadTargetFps(): Int = prefs.getInt("target_fps", 60)

    fun reset() {
        prefs.edit().clear().apply()
    }

    fun presetExplanation(preset: GraphicsPreset): String =
        when (preset) {
            GraphicsPreset.POTATO -> "Сохранён профиль POTATO. Он влияет на настройки лаунчера, не на внутреннюю графику Brawl Stars."
            GraphicsPreset.LOW -> "Сохранён профиль LOW. Внутренние текстуры игры не изменяются."
            GraphicsPreset.BALANCED -> "Сохранён профиль BALANCED."
            GraphicsPreset.HIGH -> "Сохранён профиль HIGH."
            GraphicsPreset.ULTRA -> "Сохранён профиль ULTRA."
            GraphicsPreset.CUSTOM -> "Выбран CUSTOM. Внутренние параметры игры доступны только если сама игра их предоставляет."
        }
}
