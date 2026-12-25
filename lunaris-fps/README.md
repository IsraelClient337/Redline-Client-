# Lunaris FPS — offline Android prototype

A separate Unity URP Android FPS prototype in the existing REDLINE repository. It does not replace or modify the Minecraft Fabric client. Current scope is an offline visual/gameplay prototype; bots are intentionally simple test opponents and there are no online services.

## Current prototype source
- Landscape mobile bootstrap and a 90 FPS target request.
- Multi-touch movement and camera-look zones; look deltas are accumulated between frames.
- Generated mobile HUD: crosshair, health/ammo readouts, held-fire, aim, jump, crouch, reload and inspect controls.
- Procedural first-person rifle viewmodel with receiver, handguard, barrel, optic, magazine, stock, tactical gloves and sleeves.
- Hitscan firing, magazine/reserve ammo, reload, camera FOV aiming transition, hip-fire/aim spread and target damage.
- Player kills register with the local match session, score and Gold reward system.
- CharacterController movement, jump, crouch and gravity.
- Five offline prototype bots with simple pursuit/line-of-sight/attack logic and basic CT/T-inspired character silhouettes.
- Procedural industrial training yard: warehouse, loading bay, shipping containers, cover, crates, barrels, perimeter walls, ground markings, directional sunlight, ambient lighting, skybox and fog.
- Player/target health, target respawn, local Gold and cosmetic inventory foundations.
- Separate local rating tracks for Duel, Wingman and Competitive; Team Deathmatch score tracking and match result rewards.

## Generate the visual test scene
1. Open the Unity project in Unity Editor with URP.
2. Wait for script compilation to finish.
3. Choose `Lunaris > Build Starter FPS Scene` from the Unity menu.
4. Open `Assets/LunarisFPS/Scenes/Lunaris_Training.unity`.
5. Press Play to inspect the offline greybox/art-direction prototype on desktop, then make an Android build for touch-device testing.

The environment, rifle and bot visuals are generated from primitive meshes and procedural materials. They are a first visual pass, not final photogrammetry-quality art, production character rigs, or finished weapon assets. They let the scene show composition, lighting, scale, weapon framing and the mobile HUD before final art is imported.

## Not implemented yet
- Production-quality textured maps, detailed UV-mapped character/weapon models, final animation clips, polished VFX and sound.
- Full CT/T match rules, working 1v1/2v2/5v5 offline match simulation, full economy/buy phase, bomb planting/defusal and complete mode flow.
- Full weapon inventory and functional weapon switching.
- Final cosmetic rendering and complete profile/shop screens.
- Online services, matchmaking, accounts or server-authoritative rating.

## Build and test status
This repository contains source code and an Editor scene generator, not a finished APK. The scripts and generated scene have not yet been imported/run in Unity in this environment, and no Android APK or target-phone performance test has been produced. The 90 FPS setting is a request only; actual FPS on the Tecno Spark 40 Pro Plus must be measured in a built player. Unity Editor with Android Build Support is required to produce the APK.

The GitHub Actions Android workflow uses Unity 2022.3.62f1 and requires a valid repository Actions secret named `UNITY_LICENSE`. It uploads the resulting APK as the `Lunaris-FPS-Android-APK` workflow artifact when the build succeeds.

## Input setup
The generated UI uses legacy Unity UI Text and StandaloneInputModule. Confirm the project's Active Input Handling setting includes the legacy Input Manager (or Both) before testing the generated scene.
