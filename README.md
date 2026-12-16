# REDLINE Client

Fabric client-side visual/interface mod for Minecraft Java 1.21.11.

## Requirements
- Java 21
- Fabric Loader 0.18+
- Fabric API

## Implemented
- Enter opens/closes the REDLINE ClickGUI.
- Black/red responsive interface and working category navigation.
- Toggleable visual preferences for HUD, projectile trails, particles, menu motion and low-effects mode.
- Settings persist in config/redline-client.properties.
- The screen does not pause single-player gameplay.

## Important
The current toggles store preferences; they do not yet draw the FPS/coordinates/armor HUD,
projectile paths, particles, anime artwork, or custom sky. Those renderers and runtime
optimizations still need implementation and in-game testing. The existing Minecraft sky
is not replaced. This project intentionally contains no combat automation, movement
automation, anti-cheat bypass, or gameplay-advantage functions.

Build with Java 21 and Gradle. Output: build/libs/.
