# Israel Client

Fabric client-side mod for Minecraft Java 1.21.11.

## Requirements
- Java 21+
- Fabric Loader 0.18+
- Fabric API

## Included
- Compact movable and resizable ClickGUI.
- HUD, visual, movement, player, combat, sound and performance settings.
- Miku Nakano + Anime Sky resource pack bundled in the client.
- Skyboxify is bundled as a nested Fabric mod to load OptiFine-style custom skyboxes from compatible resource packs.

## Build
Use Java 21 and Gradle. Output JARs are written to build/libs/ as `israel-client-<version>.jar`.


## Bundled performance stack (Minecraft 1.21.11 / Fabric)
- Sodium — terrain/chunk rendering engine.
- Lithium — game logic and tick optimizations.
- FerriteCore — reduced memory use.
- ImmediatelyFast — GUI, text, entity and immediate rendering.
- Entity Culling — skips entities and block entities hidden from view.
- More Culling — skips hidden block faces and model parts; Cloth Config is bundled as its config library.
- BadOptimizations — additional client-side optimizations.

These are pinned to Fabric-compatible 1.21.11 releases and bundled inside the Israel Client JAR. Actual gains vary with hardware, scene and other installed mods.
