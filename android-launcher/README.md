# REDLINE CLIENT for Android

REDLINE CLIENT is the planned branded Android launcher for Minecraft Java Edition. The app identity and user-facing branding are REDLINE CLIENT.

## Current implementation status

- Red/black Jetpack Compose launcher shell.
- Draggable menu button layout with local persistence.
- Folder picker and helper workflow for copying the pinned performance profile's mod JARs.
- PLAY explicitly reports that the Minecraft engine is not connected yet.
- Microsoft authentication, actual game process launch, version installation, and verified multiplayer support are not implemented in this shell.

## Runtime integration plan

The Android Java runtime will be integrated using the Amethyst-Android / PojavLauncher open-source project as a technical foundation, subject to its LGPL-3.0 license and the licenses of all bundled dependencies. The REDLINE interface will retain its own name, icon, colors, and navigation. Required upstream copyright notices, license texts, and source-availability obligations will be preserved in the distribution and source repository.

Upstream project: https://github.com/AngelAuraMC/Amethyst-Android

## Multiplayer

ReallyWorld, FunTime, and other authenticated Minecraft servers require a valid Microsoft/Minecraft Java account. A local nickname or offline profile does not replace account authentication. REDLINE must use the supported upstream sign-in flow; it must never request or store a Microsoft password directly.

## Target profile

- Minecraft Java 1.21.11
- NeoForge 21.11.48 (pending device compatibility verification)
- REDLINE performance profile (each mod's compatibility must be verified before release)

## Build

Run the GitHub Actions workflow **Build REDLINE Android Launcher** or execute `gradle assembleDebug` in this directory with Android SDK installed.

A successful APK compilation alone does not prove Minecraft runtime or server connectivity. Those require physical-device testing on ARM64 Android.


## APK build status

The current APK is a launcher UI prototype only. It does not yet embed or launch a Minecraft Java runtime. Do not describe this APK as a playable Minecraft client until the Amethyst/Pojav runtime, account flow, and device testing are integrated.
