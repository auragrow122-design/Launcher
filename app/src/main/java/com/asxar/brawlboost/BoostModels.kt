package com.asxar.brawlboost

enum class GraphicsPreset(val title: String, val description: String) {
    POTATO("POTATO", "Минимальная нагрузка (профиль лаунчера)"),
    LOW("LOW", "Низкая нагрузка (профиль лаунчера)"),
    BALANCED("BALANCED", "Сбалансированный профиль"),
    HIGH("HIGH", "Высокий профиль"),
    ULTRA("ULTRA", "Максимальный профиль лаунчера"),
    CUSTOM("CUSTOM", "Пользовательские настройки")
}

data class DeviceSnapshot(
    val model: String,
    val android: String,
    val totalRamMb: Long,
    val availableRamMb: Long,
    val resolution: String,
    val currentRefreshRate: Float,
    val supportedRefreshRates: List<Float>,
    val thermalStatus: String
)

data class FeatureStatus(
    val title: String,
    val status: String,
    val detail: String
)
