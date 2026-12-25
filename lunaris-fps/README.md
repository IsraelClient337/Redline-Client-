# Lunaris FPS — mobile prototype

This folder is a separate Unity prototype inside the existing REDLINE repository. It does not replace or modify the Minecraft Fabric client.

## Target
- Android, landscape orientation.
- Touch-first FPS controls inspired by common mobile shooters.
- Offline-first gameplay architecture.
- Weapon animation hooks for reload, inspect, fire, and switching.

## Unity setup
1. Create a Unity 3D project using URP.
2. Copy `Assets/LunarisFPS/Scripts` into the project's `Assets/LunarisFPS/Scripts`.
3. Add `LunarisMobileBootstrap` to a startup GameObject.
4. Add `MobileFPSInput` to a scene object and wire the UI references in the Inspector.
5. Add `WeaponAnimationController` beside the weapon Animator. Create Animator states/clips with triggers named:
   - `Reload`
   - `Inspect`
   - `Fire`
   - `Switch`
   - `AimOn`
   - `AimOff`

The scripts provide control and animation triggers, not finished 3D weapon models or animation clips. Those must be imported/created and connected in Unity.

## Mobile controls
- Left stick area: movement.
- Right look area: camera rotation.
- UI buttons: fire, aim, jump, crouch, reload, inspect, weapon switch.
- UI layout is configurable in the Unity Canvas; keep controls clear of the central view.

## Performance
The bootstrap requests a 90 FPS target and disables expensive default frame pacing where supported. Actual FPS depends on the scene, GPU, thermal limits, and asset complexity; 80–90 FPS must be measured on the target phone.

## Build status
Source foundation only. No Unity scene, licensed asset pack, Android APK, or device test is included yet.
