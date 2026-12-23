# Lunaris feature gap audit — SoupVisuals 1.21.11-3.2.0

This is an independent feature-parity plan based on the class inventory in the supplied SoupVisuals JAR and the current Lunaris source on `redline/rebuild-clean`. It does not copy SoupVisuals implementation code. A class name is evidence that a component exists in the archive, not proof of its runtime quality or exact user-facing behavior.

## Existing Lunaris coverage to preserve

- Combat/PvP: KillAura, Aim Assist, TriggerBot, Criticals, Auto Weapon, Auto Totem, Target Selector, Combo Counter, hit particles, clan protection, CPS counter.
- Visuals/world: Player ESP, X-Ray, Fulbright, player hitboxes, tracers, Target ESP, Player Chams, China Hat, projectile trails, player trails, jump circles/effects, motion blur, atmosphere fog/snow/rain/stars/portal/dust/ash/color grading.
- HUD: FPS, coordinates, armor, ping, direction, speed, biome, world time, Target HUD, Array List, Keystrokes, CPS/Ping display, Inventory HUD, Potion Status, Player Radar, particles, PvP Status HUD (totem/pearl/apple counts and armor durability), target distance, attack cooldown, duel info, projectile trajectories.
- Movement/player: Step, Parkour, Inventory Move, Speed, Elytra Fly, No Slow, Safe Walk, Auto Jump, Jesus, Air Jump, Spider, No Fall, Auto Respawn.
- Client/UI/audio/performance: searchable themed GUI, transparency and animations, keybinds for core toggles, hit sounds, Entity Culling, player optimization, particle limiter, Dynamic FPS, low graphics profile and FPS monitor; bundled Sodium, Lithium, FerriteCore, ImmediatelyFast, Entity Culling, More Culling, BadOptimizations, ScalableLux and related dependencies.

## SoupVisuals inventory mapped against Lunaris

### HUD
| SoupVisuals component | Lunaris status | Next action |
|---|---|---|
| Armor | Present | Preserve; verify durability/slot display |
| BossBars | Missing as a dedicated module | Add toggleable boss-bar HUD/visibility controls |
| Consumable | Partial | Add dedicated consumable counter/status |
| CoolDowns | Present | Preserve; verify item cooldown coverage |
| CrossHair | Missing as a dedicated custom module | Add configurable crosshair renderer/settings |
| HotBar | Partial (vanilla HUD remains) | Add configurable hotbar presentation |
| HotKeys | Partial (Keystrokes exists) | Add configurable key display/positions |
| Icons | Partial | Add icon-based HUD option |
| Inventory | Present | Preserve |
| ItemOverlay | Missing as a dedicated module | Add item overlay controls |
| ModulesList | Present as Array List | Preserve; improve sorting/animation |
| NoFire | Missing | Add fire-overlay suppression toggle |
| Notifications | Missing as a dedicated module | Add module-toggle/event notification queue |
| PlayerInfo | Partial (some values exist separately) | Add compact player-info panel |
| Potions | Present | Preserve |
| ScoreBoard | Missing as a dedicated module | Add scoreboard visibility/layout controls |
| TabList | Missing as a dedicated module | Add tab-list visibility/layout controls |
| TargetHud | Present | Preserve; improve presentation/options |
| TotemPop | Partial (totem count only) | Add pop detection and pop notification/counter |
| Watermark | Partial (branding exists, dedicated draggable module not confirmed) | Add draggable Lunaris watermark |

### Other
- Present: AspectRatio, HandTweaks, HitSounds, KillEffect.
- Missing: EndCrystal, NameProtect, Trinket.
- Action: implement missing items independently; inspect exact behavior/settings before exposing toggles.

### Particles
- Present/partial: general particle option and HitParticles.
- Missing as dedicated systems: AmbientParticles, HitBubbles, TotemParticles, FireFly particle type and particle batch controls.
- Action: implement bounded particle emitters with strict per-frame budgets and a global quality/limit setting; ensure disabled modules stop spawning and release state.

### Visuals
- Present: ChinaHat, Hitboxes, TargetRender/Target ESP, Trails, JumpCircles; player chams and hand offsets are represented by Lunaris features/dependencies.
- Missing/partial: BlockHighLight, FriendsTargetRender, dedicated HandsShader.
- Action: add block highlight options and friend-aware target rendering; do not duplicate existing hitbox/target/trail modules.

### World
- Present/partial: Bright via Fulbright; Fog via atmosphere fog; No Fog via worldNoFog.
- Missing: GPS, Light controls, Time controls.
- Action: implement waypoint/distance HUD and safe client-side light/time visual controls, keeping world state/server authority unchanged.

### Client / MCTiers
- Present/partial: keybinds and GUI themes/search.
- Missing: FakePlayer, Language selector, standalone Theme module parity, MCTiers Balancer.
- Action: assess compatibility and user value; keep these separate from the core client until their runtime behavior can be validated.

## Implementation order

1. Finish parity on low-risk HUD/visual utilities: watermark, notifications, consumable/player info, custom crosshair, NoFire, scoreboard/tab-list controls.
2. Add particle systems with hard budgets and quality presets suitable for Android devices.
3. Add block highlight, friend-aware target rendering, GPS/waypoints and world visual controls.
4. Add remaining utility/client modules only after checking API compatibility and avoiding duplicated features.
5. Validate every module end-to-end: setting persists, toggle visibly changes behavior, disabling restores vanilla state, no per-tick/per-frame unbounded allocations, no exceptions in logs.
6. Build the Fabric 1.21.11 / Java 21 artifact and inspect GitHub Actions/build logs before calling it ready.

## Safety and compatibility notes

- Keep the existing Lunaris module set and configuration keys; additions must be additive and backward-compatible.
- Do not enable combat automation by default. Do not change the current safe startup behavior that forces KillAura off.
- Performance controls must have measurable effects, restore original Minecraft settings when disabled, and avoid claiming that bundled dependencies alone guarantee higher FPS.
- SoupVisuals JAR declares license `SOUP-1.0`. This plan uses its module inventory only as a reference; no SoupVisuals bytecode, assets, or implementation code is copied.
