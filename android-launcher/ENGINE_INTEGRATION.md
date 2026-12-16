# REDLINE Minecraft runtime integration

## Decision

Use Amethyst-Android as the Android Java Edition runtime/launcher foundation instead of implementing a JVM, LWJGL, audio, rendering, controls, version installation, and authentication stack from scratch.

Upstream: https://github.com/AngelAuraMC/Amethyst-Android

Amethyst is based on PojavLauncher, supports modern Minecraft versions and Forge/Fabric, and is licensed under LGPL-3.0. REDLINE must preserve required license notices, provide corresponding source for modifications to LGPL components, and keep third-party notices intact. Review every dependency's license before redistribution.

## Required integration work

1. Replace the current Compose-only shell as the app entry point with the Amethyst Android application/runtime modules, retaining REDLINE branding and UI only where it does not break upstream runtime flows.
2. Keep the upstream JVM/runtime, renderer, input, audio, game process lifecycle, version installer, and native libraries intact.
3. Verify the target Minecraft 1.21.11 + NeoForge 21.11.48 profile on ARM64 Android before declaring support.
4. Use the upstream Microsoft/Minecraft account flow. Do not implement a fake username-only session or collect Microsoft passwords in REDLINE.
5. Preserve the normal Minecraft multiplayer server list and protocol. Authenticated servers require a valid licensed Minecraft account; offline profiles do not bypass that requirement.
6. Install the pinned REDLINE performance profile into the selected game instance only after checking each mod's loader/version compatibility.
7. Build a debug APK in GitHub Actions, then test install, sign-in, launch, world join, multiplayer server list, and clean exit on a physical ARM64 device.

## Current state

The existing android-launcher Compose app is only a UI shell. It does not launch Minecraft. The performance-pack workflow downloads JAR assets for the shell's file-copy feature, but this does not provide a Minecraft runtime.

The PLAY action now reports that the engine is not connected rather than claiming that an offline profile is ready. Microsoft sign-in is not implemented yet.

## Acceptance criteria

- Launches actual Minecraft Java, not a mock screen.
- Microsoft sign-in completes through the upstream supported flow.
- Can install and launch the target Minecraft version.
- Standard multiplayer list is available; authenticated servers are accessed only with a valid account.
- NeoForge and the REDLINE performance profile are verified on-device.
- APK build and runtime tests pass before release.