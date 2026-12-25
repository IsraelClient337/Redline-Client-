# Lunaris FPS — Rust / Bevy

Separate Rust implementation of Lunaris FPS. The Unity project and the Godot prototype are intentionally left untouched.

## Current prototype scope
- Bevy 0.14-based 3D first-person scene
- Training arena with walls and cover
- First-person camera and simple weapon model
- Keyboard/mouse controls for desktop testing
- Basic touch movement/look input path
- Five pursuing target bots
- Hitscan-style firing, ammo and reload timer
- Minimal HUD with ammo and kill counter

## Android target
The package is configured for ARM64 Android (com.lunaris.fps). The Android build still needs a verified toolchain run and on-device testing. Touch zones and rendering performance must be tuned on the actual Tecno Spark 40 Pro Plus.

## Not yet implemented
This is a prototype, not a finished CS2/Standoff 2 equivalent. It does not yet include full weapon animations, multiple weapon classes, grenades, CT/T round logic, bomb/defuse mode, matchmaking, online multiplayer, ranked seasons, or a complete shop/inventory UI. No 80–90 FPS or APK-size guarantee is made before device testing.

## Build
Desktop: cargo run --release

Android: configure Rust Android target, Android SDK/NDK and the Bevy NativeActivity build toolchain before exporting the APK.
