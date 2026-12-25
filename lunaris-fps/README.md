# Lunaris FPS — mobile prototype

A separate Unity URP Android FPS prototype in the existing REDLINE repository. It does not replace or modify the Minecraft Fabric client.

## Current source features
- Landscape mobile bootstrap and frame-rate target request.
- Multi-touch input adapter for movement, camera look, fire, aim, jump, crouch, reload, inspect and weapon switching.\n- Generated mobile HUD with left movement zone, right look zone, held-fire and aim controls, jump/crouch/reload/inspect buttons, crosshair, health and ammo readouts.\n- Prototype first-person rifle mesh with hitscan weapon wiring in the generated training scene.
- CharacterController-based first-person movement with gravity, jump and crouch.
- Camera-relative look with pitch clamping.
- Hitscan weapon with magazine/reserve ammo, fire-rate limiting, reload coroutine, aim-aware spread and optional headshot multiplier.\n- Held-fire input repeats through the weapon fire-rate limiter, supporting automatic weapons as well as semi-auto weapons.
- Target health with damage/death events and optional timed respawn.\n- Basic offline bot brain with pursuit, facing, line-of-sight checks and timed damage.\n- Player health component and separate local rating tracks for Duel, Wingman and Competitive.\n- Match session score tracking, Team Deathmatch score limit, match results and Gold rewards.
- Animator trigger bridge for reload, inspect, fire, switching and aim.

## Generate a starter scene in Unity\n1. Open the project in Unity Editor.\n2. Ensure the `Assets/LunarisFPS/Scripts` folder and its scripts compile.\n3. From the Unity menu choose `Lunaris > Build Starter FPS Scene`.\n4. Open `Assets/LunarisFPS/Scenes/Lunaris_Training.unity`.\n5. The generator creates a greybox arena, primitive rifle, EventSystem, mobile HUD and touch controls. Replace prototype geometry and verify the generated scene in Play Mode; it is not final art or a complete game level.\n\n## Unity setup
1. Create a Unity 3D project with URP and add this folder under `Assets/LunarisFPS`.
2. Create a player root object. Add a `CharacterController`, `LunarisPlayerController`, and a child camera pivot with the main camera.
3. Create a scene object with `MobileFPSInput`; assign it to the player controller's Input field and assign the camera pivot.
4. Create a Canvas in Screen Space - Overlay. Add left and right touch areas. Forward pointer down/drag/up events to `BeginMove/DragMove/EndMove` and `BeginLook/DragLook/EndLook` respectively. The touch area scripts in this folder provide those event adapters.
5. Add UI buttons and connect pointer down/up to `FireDown/FireUp`, `AimDown/AimUp`; connect click events to `Jump`, `Crouch`, `Reload`, `Inspect` and `SwitchWeapon`.
6. Add `WeaponHitscan` to the weapon object. Assign the camera, optional Animator bridge, muzzle flash and audio source. Connect `MobileFPSInput.onFire` to `WeaponHitscan.Fire`, `onReload` to `WeaponHitscan.Reload`, and `onAimPressed/onAimReleased` to `WeaponHitscan.SetAiming(true/false)` using two small wrapper methods or a dedicated aim relay component. Set the target head collider tag to `Head` to enable the headshot multiplier. Hold the fire button and send pointer down/up to `FireDown/FireUp`; the weapon's RPM limiter controls the actual cadence.
7. Add `TargetHealth` to a target with colliders and renderers. Ensure the weapon's hit mask includes the target layer.
8. Add `LunarisMobileBootstrap` to a startup object. Set Android orientation to landscape in Player Settings.

## Offline profile and cosmetics foundation
- `LunarisProfile` stores Gold, kills, matches, owned cosmetics and equipped cosmetic IDs locally using PlayerPrefs.
- `CosmeticsCatalog` currently defines 20 cosmetic entries across AK-47, M4, AWP, Deagle, USP, knife and gloves categories, with rarity tiers and Gold prices.
- `WeaponSkinApplicator` applies an owned cosmetic tint through MaterialPropertyBlock without creating material instances.
- `CosmeticsShopUI` populates a scrollable shop list from a supplied Button prefab and lets the player purchase/equip catalog items.
- The current catalog is data and tint placeholders, not 20 finished 3D skin textures or weapon models. Real UV-mapped skin art, meshes, icons and inspect animations still need to be authored/imported. Profile data is local and can be edited by the device owner; it is not secure competitive online currency.

### Cosmetics UI wiring
1. Add `LunarisProfile` to a persistent scene object.
2. Create a shop panel with a ScrollRect content transform, a Button prefab containing a child legacy UI Text, and Gold/status Text fields.
3. Add `CosmeticsShopUI` and assign the profile, list root, button prefab, Gold label and status label.
4. Add `WeaponSkinApplicator` to each weapon model, assign its Renderer array and weapon ID (for example `ak47`), then connect it to the shop UI's selected weapon field.
5. The model's shader must expose the configured color property (default `_BaseColor`). This prototype tints the existing material; it does not replace texture maps.

## Animator
The weapon Animator Controller needs trigger parameters named `Reload`, `Inspect`, `Fire`, `Switch`, `AimOn`, and `AimOff`. Actual weapon meshes, rigging and animation clips are not included.

## Important limitations
This is source code, not a finished game. The editor scene builder creates a greybox training scene, and the bot/match/rating systems are early offline foundations. There are still no finished production maps, weapon/player art, polished animation clips, complete CT/T team and round economy, bomb objective, matchmaking, final mobile HUD, or Android APK. The generator and scripts have not been run in Unity in this environment and have not been tested on the target phone. The HUD uses Unity's legacy UI Text and StandaloneInputModule; confirm the project's Active Input Handling supports the legacy input module. The prototype has not been imported into Unity or tested on the target phone. The 90 FPS setting is only a request; actual performance must be measured on device.
