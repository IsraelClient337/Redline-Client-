# Lunaris Client — integration branch

This branch starts the full-function transfer for Minecraft Java 1.21.11.

## Base and license

The build uses the complete upstream **LiquidBounce v0.35.3** source tree (Fabric, Minecraft 1.21.11, Java 21), then applies the Lunaris branding and yellow/black accent. LiquidBounce is GPL-3.0; this derivative is therefore distributed under GPL-3.0. The upstream source and its notices are retained, and the workflow publishes the corresponding patched source archive beside the JAR.

Upstream source: https://github.com/CCBlueX/LiquidBounce/tree/v0.35.3  
Upstream release: https://liquidbounce.net/download/v0.35.3

## What this brings into the Lunaris build

The full upstream module system, ClickGUI/theme system, module settings and keybinds, HUD elements, combat, movement, render, player, world, misc and utility modules are compiled from source rather than represented by placeholder toggles. The upstream 1.21.11 category enum already places Combat first.

The upstream build declares Sodium and Lithium as recommended Fabric mods; they are not falsely represented as embedded in the Lunaris JAR. Fabric Language Kotlin is also an upstream runtime requirement. Android/Blade Launcher compatibility and FPS gains still need device testing.

## Build

Run the GitHub Actions workflow **Build Lunaris Client (Minecraft 1.21.11)**. It compiles with Java 21 and uploads both the JAR and corresponding patched source archive.

This is an integration branch; it does not overwrite the existing main branch.
