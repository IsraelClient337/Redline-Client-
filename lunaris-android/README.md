# Lunaris Client (Android overlay)

Standalone Android companion app for launching Standoff 2 and showing a floating Lunaris control panel over other apps.

## Current scope
- Android 8.0+ (API 26+), Kotlin, Java 17.
- Launches the installed Standoff 2 app (com.axlebolt.standoff2) from Lunaris.
- Requests Android's "Display over other apps" permission.
- Provides a movable floating L button and a compact dark/red panel.
- Saves the sample panel toggle preferences locally.

This is an independent companion overlay. It does not modify Standoff 2, inject code, read game memory, automate gameplay, or bypass anti-cheat.

## Build
Open this folder in Android Studio and sync Gradle. Use Android Gradle Plugin 8.7.3 and JDK 17. Build the debug APK from the app module.

## First launch
1. Install and open Lunaris.
2. Grant the "Display over other apps" permission when prompted.
3. Tap Launch Standoff 2.
4. Use the floating L button to open or close the panel.
5. Choose Stop overlay in the panel to dismiss the floating control.

The overlay requires the user's explicit Android overlay permission. Launch it from the visible Lunaris activity; Android can restrict background service startup.
