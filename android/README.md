# REDLINE Client — Android

This directory contains REDLINE's independently written Android application and UI. It is not an Amethyst or Pojav launcher UI rebrand.

## Implemented in this development revision
- Original REDLINE red/black Android interface.
- Main navigation anchored at the bottom-left: PLAY, SETTINGS, ABOUT, CLICKGUI.
- Settings and About screens.
- ClickGUI toggle preferences persisted locally on the device.
- PLAY clearly reports that the game runtime is not connected yet; it does not pretend to download or launch Minecraft.

## Not yet implemented
- Extracted/embedded Android Java game runtime and its native graphics/input bridge.
- Minecraft 1.21.11 manifest/library/assets downloader.
- Fabric installation and launch integration.
- Real in-game HUD/visual modules.
- Original supplied background artwork (not currently present in this repository).

Pojav is being considered only as a source of runtime/graphics components, not as the launcher UI. Its upstream repository is discontinued and does not provide a clean standalone engine SDK, so runtime extraction and integration must be engineered and tested separately. Required upstream licenses and notices must be retained.

Build this Android UI development revision with Android SDK and Gradle: `gradle assembleDebug`. A successful build of this UI is not a completed playable REDLINE client.
