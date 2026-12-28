# Lunaris — Android Visual Overlay

Отдельное Android-приложение с плавающим прицелом поверх других приложений.

## Возможности
- Прицел поверх окон Android (требуется разрешение «Поверх других приложений»).
- Настройка цвета и размера прицела.
- Включение и выключение оверлея.
- Режим Potato с упрощённым рендерингом прицела.

## Сборка
Открой папку `lunaris-visuals` в Android Studio или собери через Gradle:
`gradle --no-daemon :app:assembleDebug`

Для сборки используется Java 17; цели компиляции Java и Kotlin также выставлены на JVM 17.

APK появится в `app/build/outputs/apk/debug/app-debug.apk`.
