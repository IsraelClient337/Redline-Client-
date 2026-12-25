# Lunaris FPS — Godot port

This is the new Godot 4 mobile prototype. The previous Unity project remains untouched in `lunaris-fps/`; this port lives in `lunaris-godot/`.

## Engine
- Godot 4.4.x
- GDScript
- Mobile-compatible GL Compatibility renderer
- Android landscape, fullscreen, 90 FPS request (device-dependent)

## Current prototype
- Procedural training yard, cover blocks, perimeter walls and lighting.
- First-person controller with touch look, left-side movement zone, jump, crouch and aim.
- Procedural rifle view model, hitscan fire, ammo and reload.
- Five simple bots with pursuit and damage; kills award local Gold.
- Local profile save, weapon skin selection and rank ladder foundations.
- HUD with health, kills, Gold and ammunition.

## Important
This is a first Godot port, not a finished CS2/Standoff 2-level game. The generated geometry, bot AI, animation, match flow and UI still need iteration and device testing. No APK is claimed until an Android export actually succeeds. 90 FPS and a 200 MB package are targets, not guarantees.

## Open
Open this folder in Godot 4.4.x and run `scenes/main.tscn`. For Android, install Godot export templates and Android SDK/JDK, configure an Android export preset, then export APK.
