# Lunaris FPS — mobile prototype

A separate Unity URP Android FPS prototype in the existing REDLINE repository. It does not replace or modify the Minecraft Fabric client.

## Current source features
- Landscape mobile bootstrap and frame-rate target request.
- Multi-touch input adapter for movement, camera look, fire, aim, jump, crouch, reload, inspect and weapon switching.
- CharacterController-based first-person movement with gravity, jump and crouch.
- Camera-relative look with pitch clamping.
- Hitscan weapon with magazine/reserve ammo, fire-rate limiting, reload coroutine and raycast damage.
- Target health with damage/death events and optional timed respawn.
- Animator trigger bridge for reload, inspect, fire, switching and aim.

## Unity setup
1. Create a Unity 3D project with URP and add this folder under `Assets/LunarisFPS`.
2. Create a player root object. Add a `CharacterController`, `LunarisPlayerController`, and a child camera pivot with the main camera.
3. Create a scene object with `MobileFPSInput`; assign it to the player controller's Input field and assign the camera pivot.
4. Create a Canvas in Screen Space - Overlay. Add left and right touch areas. Forward pointer down/drag/up events to `BeginMove/DragMove/EndMove` and `BeginLook/DragLook/EndLook` respectively. The touch area scripts in this folder provide those event adapters.
5. Add UI buttons and connect pointer down/up to `FireDown/FireUp`, `AimDown/AimUp`; connect click events to `Jump`, `Crouch`, `Reload`, `Inspect` and `SwitchWeapon`.
6. Add `WeaponHitscan` to the weapon object. Assign the camera, optional Animator bridge, muzzle flash and audio source. Connect the input events to `Fire` and `Reload`.
7. Add `TargetHealth` to a target with colliders and renderers. Ensure the weapon's hit mask includes the target layer.
8. Add `LunarisMobileBootstrap` to a startup object. Set Android orientation to landscape in Player Settings.

## Animator
The weapon Animator Controller needs trigger parameters named `Reload`, `Inspect`, `Fire`, `Switch`, `AimOn`, and `AimOff`. Actual weapon meshes, rigging and animation clips are not included.

## Important limitations
This is source code, not a finished game. There is no authored Unity scene, finished map, production weapon/player art, bots, team/round/economy systems, matchmaking, profile progression, or Android APK yet. The prototype has not been imported into Unity or tested on the target phone. The 90 FPS setting is only a request; actual performance must be measured on device.
