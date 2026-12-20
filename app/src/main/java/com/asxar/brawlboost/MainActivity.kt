package com.asxar.brawlboost

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val Bg = Color(0xFF090D16)
private val Panel = Color(0xFF151D2B)
private val Accent = Color(0xFF65E6B4)
private val Muted = Color(0xFF9BA9BA)

class MainActivity : ComponentActivity() {
    private lateinit var monitor: DeviceMonitor
    private lateinit var fpsManager: FPSManager
    private lateinit var graphicsManager: GraphicsManager
    private lateinit var gameLauncher: GameLauncher

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        monitor = DeviceMonitor(this)
        fpsManager = FPSManager(this)
        graphicsManager = GraphicsManager(this)
        gameLauncher = GameLauncher(this)

        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Accent,
                background = Bg,
                surface = Panel,
                onPrimary = Color(0xFF06120E),
                onBackground = Color.White,
                onSurface = Color.White
            )) {
                Dashboard(
                    monitor = monitor,
                    fpsManager = fpsManager,
                    graphicsManager = graphicsManager,
                    gameLauncher = gameLauncher
                )
            }
        }
    }
}

@Composable
private fun Dashboard(
    monitor: DeviceMonitor,
    fpsManager: FPSManager,
    graphicsManager: GraphicsManager,
    gameLauncher: GameLauncher
) {
    var device by remember { mutableStateOf(monitor.snapshot()) }
    var selectedFps by remember { mutableIntStateOf(graphicsManager.loadTargetFps()) }
    var preset by remember { mutableStateOf(graphicsManager.loadPreset()) }
    var message by remember { mutableStateOf("Система готова. Проверь совместимость устройства.") }
    var lastAction by remember { mutableStateOf("Ожидание") }

    LaunchedEffect(Unit) {
        while (true) {
            device = monitor.snapshot()
            delay(2500)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Bg),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text("ASXAR", color = Accent, fontSize = 15.sp, fontWeight = FontWeight.Black, letterSpacing = 4.sp)
                Text("BRAWL BOOST", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                Text("V4  •  ANDROID EDITION", color = Muted, fontSize = 11.sp, letterSpacing = 2.sp)
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard("DISPLAY", "${device.currentRefreshRate.toInt()} Hz", Modifier.weight(1f))
                MetricCard("RAM FREE", "${device.availableRamMb} MB", Modifier.weight(1f))
                MetricCard("THERMAL", device.thermalStatus, Modifier.weight(1f))
            }
        }

        item {
            SectionCard("FPS ENGINE", "Целевой режим лаунчера") {
                Text("Выбери частоту обновления для окна ASXAR. Это не разблокирует FPS в Brawl Stars.", color = Muted, fontSize = 12.sp)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(30, 60, 90, 120).forEach { value ->
                        FilterChip(
                            selected = selectedFps == value,
                            onClick = {
                                selectedFps = value
                                graphicsManager.saveTargetFps(value)
                            },
                            label = { Text("$value") }
                        )
                    }
                }
                Button(
                    onClick = {
                        message = fpsManager.requestLauncherRefreshRate(selectedFps)
                        lastAction = "Запрос ${selectedFps} Hz"
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("APPLY DISPLAY MODE") }
                OutlinedButton(
                    onClick = {
                        message = fpsManager.clearRequest()
                        lastAction = "Сброс частоты"
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("AUTO REFRESH RATE") }
                Text("Состояние: $lastAction", color = Accent, fontSize = 12.sp)
            }
        }

        item {
            SectionCard("GRAPHICS PRESETS", "Профиль настроек ASXAR") {
                Text("Профили сохраняются в лаунчере. Они не меняют текстуры или качество рендера самой игры.", color = Muted, fontSize = 12.sp)
                GraphicsPreset.values().toList().chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        pair.forEach { item ->
                            FilterChip(
                                selected = preset == item,
                                onClick = {
                                    preset = item
                                    graphicsManager.savePreset(item)
                                    message = graphicsManager.presetExplanation(item)
                                },
                                label = { Text(item.title) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
                Text(preset.description, color = Accent, fontSize = 12.sp)
            }
        }

        item {
            SectionCard("DEVICE MONITOR", "Информация устройства") {
                InfoLine("Модель", device.model)
                InfoLine("Android", device.android)
                InfoLine("Разрешение", device.resolution)
                InfoLine("Всего RAM", "${device.totalRamMb} MB")
                InfoLine("Свободно RAM", "${device.availableRamMb} MB")
                InfoLine("Текущий дисплей", "${"%.1f".format(device.currentRefreshRate)} Hz")
                InfoLine("Доступные режимы", device.supportedRefreshRates.joinToString { "${it.toInt()} Hz" }.ifBlank { "Не определены" })
                InfoLine("Температурный статус", device.thermalStatus)
                Text("Фактический FPS Brawl Stars: недоступен для обычного стороннего приложения без специального системного доступа.", color = Muted, fontSize = 11.sp)
            }
        }

        item {
            SectionCard("ONE TAP BOOST", "Быстрые действия") {
                Button(
                    onClick = {
                        val result = fpsManager.requestLauncherRefreshRate(selectedFps)
                        message = "Boost выполнен для окна лаунчера. $result"
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Bolt, null)
                    Spacer(Modifier.width(8.dp))
                    Text("ONE TAP BOOST")
                }
                Button(
                    onClick = { message = gameLauncher.launch() },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Accent)
                ) {
                    Icon(Icons.Default.SportsEsports, null)
                    Spacer(Modifier.width(8.dp))
                    Text("LAUNCH BRAWL STARS")
                }
                OutlinedButton(
                    onClick = {
                        graphicsManager.reset()
                        preset = GraphicsPreset.BALANCED
                        selectedFps = 60
                        message = "Настройки лаунчера сброшены."
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Refresh, null)
                    Spacer(Modifier.width(8.dp))
                    Text("RESTORE DEFAULTS")
                }
            }
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(14.dp)) {
                    Text("STATUS", color = Accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(Modifier.height(5.dp))
                    Text(message, color = Color.White, fontSize = 13.sp)
                }
            }
            Spacer(Modifier.height(12.dp))
            Text("ASXAR BRAWL BOOST • Built for Android", color = Muted, fontSize = 10.sp, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun MetricCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(13.dp)) {
        Column(Modifier.padding(10.dp)) {
            Text(title, color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(5.dp))
            Text(value, color = Accent, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SectionCard(title: String, subtitle: String, content: @Composable ColumnScope.() -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(title, color = Accent, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.3.sp)
            Text(subtitle, color = Muted, fontSize = 11.sp)
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
        Text(label, color = Muted, fontSize = 12.sp, modifier = Modifier.weight(0.42f))
        Text(value, color = Color.White, fontSize = 12.sp, modifier = Modifier.weight(0.58f))
    }
}
