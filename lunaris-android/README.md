# Lunaris Client — Android companion

A standalone Android companion overlay for Standoff 2. This project is built with Kotlin and Android Gradle Plugin; it does not modify the game.

## Included in this build
- Dark navy/black panel with red accent and movable floating **L** launcher.
- Tabs for Tools, Visuals, and Settings.
- Session stopwatch with start, pause, and reset.
- Locally persisted appearance preferences: compact panel, status text, red/blue accent, and floating-button size.
- Launch button for the installed Standoff 2 package.
- Explicit Android overlay permission flow and foreground-service notification.
- Stop-overlay and hide-floating-button controls.

## Scope and safety
This is a companion overlay only. It does not inject into Standoff 2, inspect game memory or network traffic, automate aiming/firing, reveal hidden players, or bypass anti-cheat. The panel controls affect Lunaris itself, not the game's internal state. No AimBot/ESP feature is implemented or represented as working.

## Build requirements
- Android Studio with Android Gradle Plugin 8.7.3
- JDK 17
- Gradle 8.9
- Android SDK 35
- Minimum Android API 26

Build the debug APK:
```bash
gradle -p lunaris-android :app:assembleDebug --no-daemon
```

Output:
`lunaris-android/app/build/outputs/apk/debug/app-debug.apk`

## Install and test
1. Install the APK and open **Lunaris Client**.
2. Grant **Display over other apps** when Android prompts.
3. Tap **Enable floating panel** to show the draggable L bubble.
4. Tap the bubble to open/close the panel; drag it to reposition.
5. Test stopwatch controls and appearance settings.
6. Tap **Launch Standoff 2** to open the installed game.
7. Use **Stop overlay** to stop the foreground service.

Android may show a foreground-service notification while the overlay is running. Overlay permission is controlled by Android and can be revoked in system settings.
