# Lunaris

Fabric client-side mod for Minecraft Java 1.21.11.

## Requirements
- Java 21+
- Fabric Loader 0.18+
- Fabric API

## Included
- Compact movable and resizable ClickGUI.
- HUD, visual, movement, player, combat, sound and performance settings.
- View Model 1.0.8 and MidnightLib 1.10.1 are bundled inside the Lunaris JAR; press V in-game to open the hand editor.
- Miku Nakano + Anime Sky resource pack bundled in the client.
- Skyboxify is bundled as a nested Fabric mod to load OptiFine-style custom skyboxes from compatible resource packs.

## Build
Use Java 21 and Gradle. Output JARs are written to build/libs/ as `lunaris-client-<version>.jar`.


## Bundled performance stack (Minecraft 1.21.11 / Fabric)
- Sodium — terrain/chunk rendering engine.
- Lithium — game logic and tick optimizations.
- FerriteCore — reduced memory use.
- ImmediatelyFast — GUI, text, entity and immediate rendering.
- Entity Culling — skips entities and block entities hidden from view.
- More Culling — skips hidden block faces and model parts; Cloth Config is bundled as its config library.
- BadOptimizations — additional client-side optimizations.

These are pinned to Fabric-compatible 1.21.11 releases and bundled inside the Lunaris JAR. Actual gains vary with hardware, scene and other installed mods.
