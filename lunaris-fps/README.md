# Lunaris FPS — mobile prototype

A separate Unity URP Android FPS prototype in the existing REDLINE repository. It does not replace or modify the Minecraft Fabric client.

## Source features
- Landscape mobile bootstrap and a 90 FPS target request.
- Multi-touch movement and camera-look areas.
- Generated mobile HUD: crosshair, health/ammo readouts, held-fire, aim, jump, crouch, reload and inspect controls.
- First-person greybox rifle with hitscan firing, magazine/reserve ammo, reload, aim-aware spread and optional headshot multiplier.
- CharacterController movement, jump, crouch and gravity.
- Offline training bots with pursuit, facing, line-of-sight checks and timed damage.
- Player/target health, target respawn, local Gold and cosmetic inventory.
- 20 cosmetic catalog entries, local unlock/equip state and material tint application.
- Separate local rating tracks for Duel, Wingman and Competitive; Team Deathmatch score tracking and match result rewards.

## Generate a starter scene
1. Open the Unity project in Unity Editor with URP.
2. Wait for script compilation to finish.
3. Choose `Lunaris > Build Starter FPS Scene` from the Unity menu.
4. Open `Assets/LunarisFPS/Scenes/Lunaris_Training.unity`.
5. Press Play to inspect the greybox training scene. The generator creates the player, prototype rifle, five simple bots, EventSystem, mobile HUD and touch controls.

The generated scene is a functional starting layout, not a finished art level. The project uses legacy Unity UI Text and StandaloneInputModule; confirm Active Input Handling supports the legacy input module.

## Important limitations
This is source code, not a finished game or APK. The editor scene builder and scripts have not been run in Unity in this environment and have not been tested on the target phone. There are no finished production maps, detailed weapon/player models, UV-mapped skin textures, final animation clips, full CT/T team and round economy, bomb planting/defusal, complete mode rules, matchmaking, or online services. Bot movement is a simple prototype and does not use a baked NavMesh. The local profile/rating can be edited by the device owner and is not secure competitive data. The 90 FPS value is only a request; actual performance must be measured on the target device.

## Manual setup notes
For a custom scene, add a player root with CharacterController, camera pivot, main camera, MobileFPSInput and LunarisPlayerController. Add LunarisSceneWiring to a scene object, add WeaponHitscan to the weapon object, and add TargetHealth to targets. Use the generated scene as the wiring reference. Real weapon rigs, Animator clips and material textures must be authored/imported separately.
