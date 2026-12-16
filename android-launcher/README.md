# REDLINE CLIENT for Android

REDLINE CLIENT is a branded Android launcher prototype for Minecraft Java Edition.

## Current implementation

- REDLINE dark-sky visual theme with a red horizon glow, stars, and layered silhouette background.
- REDLINE title and left-side menu: Play, Versions, Mods, Settings.
- Working navigation dialogs for version information, settings information, and bundled mod installation.
- Bundled performance-mod files are copied to a user-selected Minecraft `mods` folder.

## Important runtime status

The Android launcher UI is **not yet connected to the Minecraft Java runtime**. The Play button intentionally reports this instead of pretending to launch the game. Microsoft sign-in, in-app game version installation, launching Minecraft, and verified multiplayer support are not implemented in this UI build.

The separate runtime workflow currently builds an Amethyst-Android-based Java launcher with REDLINE display naming. It is not yet merged with this custom REDLINE Compose interface. Do not describe either APK as the finished integrated REDLINE client until the interface and runtime are connected and tested on an ARM64 Android device.

## Runtime integration plan

Use Amethyst-Android / PojavLauncher as the technical runtime foundation, subject to its LGPL-3.0 license and all dependency licenses. Preserve required upstream copyright notices, license texts, and source-availability obligations.

Upstream project: https://github.com/AngelAuraMC/Amethyst-Android

## Multiplayer

ReallyWorld, FunTime, and other authenticated Minecraft servers require a valid Microsoft/Minecraft Java account. A local nickname or offline profile does not replace account authentication. REDLINE must use the supported upstream sign-in flow and must never request or store a Microsoft password directly.

## Target profile

- Minecraft Java 1.21.11
- NeoForge 21.11.48 (pending device compatibility verification)
- REDLINE performance profile (each mod's compatibility must be verified before release)

## Build

Run the GitHub Actions workflow **Build REDLINE Android Launcher** or execute `gradle assembleDebug` in this directory with Android SDK installed.

A successful APK compilation alone does not prove Minecraft runtime or server connectivity. Those require physical-device testing on ARM64 Android.
