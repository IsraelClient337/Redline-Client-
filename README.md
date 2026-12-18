# SKYLINE Client

Fabric client-side visual/interface mod for Minecraft Java 1.21.11.

## Requirements
- Java 21
- Fabric Loader 0.18+
- Fabric API

## Implemented in source
- Enter opens/closes the SKYLINE ClickGUI.
- Dark navy/blue responsive interface with HUD, Render, Effects, Interface and Performance categories.
- Toggleable FPS, coordinates and armor-count HUD elements.
- HUD is drawn in-game and can be individually toggled in ClickGUI.
- Settings persist as JSON in config/redline-client.json.
- The GUI does not pause single-player gameplay.

## Not implemented yet
Projectile path rendering, custom sky, anime artwork, main-menu replacement, notifications,
full module/keybind/configuration managers, and actual runtime performance profiles remain
future work and must be tested before being described as complete.

The project intentionally contains no combat automation, movement automation,
anti-cheat bypass, or gameplay-advantage functions. The existing Minecraft sky is not replaced.

## Build
Use Java 21 and Gradle. Output JARs are written to build/libs/.
GitHub Actions uploads the SKYLINE-Client-JAR artifact after a successful build.
