# ASXAR BRAWL BOOST V4

Android-приложение на Kotlin + Jetpack Compose.

## Что реализовано
- Панель ASXAR BRAWL BOOST.
- Определение модели устройства, версии Android, разрешения, RAM.
- Определение поддерживаемых режимов обновления дисплея.
- Запрос preferredRefreshRate для собственного окна лаунчера.
- Сохранение выбранного целевого режима и графического профиля.
- Мониторинг доступной RAM и статуса температуры (Android 10+).
- Запуск установленного Brawl Stars по package id `com.supercell.brawlstars`.
- Сброс настроек.

## Важные технические границы
- Запрос частоты обновления применяется только к окну ASXAR, не к окну Brawl Stars.
- 120 Hz дисплея не гарантирует 120 FPS в игре.
- Обычное приложение не может достоверно измерить FPS другого приложения без специальных системных привилегий.
- Graphics Presets сохраняют профили лаунчера. Они не изменяют игровые текстуры, модели или внутреннее разрешение Brawl Stars.
- One Tap Boost применяет запрос частоты обновления к окну лаунчера; это не универсальный игровой FPS booster.

## Сборка
1. Установи Android Studio и JDK 17.
2. Открой папку `ASXAR_BRAWL_BOOST_V4` в Android Studio.
3. Дождись Gradle Sync.
4. Выбери Build → Build Bundle(s) / APK(s) → Build APK(s).
5. APK будет создан в `app/build/outputs/apk/debug/app-debug.apk`.

Проект использует Android Gradle Plugin 8.7.3, Kotlin 2.0.21 и compileSdk 35.
