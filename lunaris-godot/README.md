# Lunaris FPS — Godot port

The new Android-focused Godot port lives here. The earlier Unity project in `lunaris-fps/` is intentionally preserved and is not modified by this port.

## Engine and target
- Godot 4.4.1, GDScript
- GL Compatibility renderer for broad Android GPU support
- Android landscape orientation
- ARM64 Android export preset
- 90 FPS request; actual frame rate depends on the phone, scene complexity and thermal limits

## Implemented in this first source prototype
- Procedural 3D training yard with perimeter walls and cover.
- First-person CharacterBody3D controller.
- Left-side touch movement zone and right-side touch look.
- Touch HUD actions for fire, aim, jump, crouch, reload, skin selection and profile.
- Procedural rifle view model, raycast hitscan, magazine/reserve ammo and reload.
- Five simple pursuing bots with health and player damage.
- Local profile persistence, Gold rewards, basic weapon skin palette and rank ladder foundations.

## Still to build and test
This is a playable-prototype foundation, not a finished CS2/Standoff 2 equivalent. It does not yet contain polished character/weapon animations, multiple weapons, grenades, full CT/T round flow, TDM/1v1/2v2/5v5 match systems, economy/bomb objectives, complete inventory UI, settings, or online play. Art assets and gameplay require iteration and device testing.

## Open in Godot
Open this folder with Godot 4.4.1 and run `scenes/main.tscn`. The Android export preset is `Android`; install Godot 4.4.1 export templates and Android SDK/JDK for local exports.

## Automated Android build
GitHub Actions workflow: `.github/workflows/lunaris-godot-android.yml`. It uses the Godot CI container and does not require a Unity license. The workflow must complete successfully before an APK can be claimed as built. The 90 FPS and approximately 200 MB size goals are not yet verified.
