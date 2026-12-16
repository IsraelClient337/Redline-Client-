# REDLINE Android Launcher — initial shell

This is the first Android UI shell for the REDLINE launcher. It includes a dark red Minecraft-inspired home screen, draggable menu buttons, and local layout persistence.

**Important:** this initial build is not yet a functional Minecraft Java launcher. Minecraft runtime integration, version management, account/authentication flow, asset artwork, and in-game Fullbright client integration are not implemented in this shell. Fullbright must be implemented in the Minecraft client/mod layer; a standalone launcher toggle cannot change in-game lighting.

Build: run the GitHub Actions workflow **Build REDLINE Android Launcher** or execute `gradle assembleDebug` in this directory with Android SDK installed.
