# REDLINE bundled performance mods

The Android build workflow downloads the pinned Modrinth pack release `Ul6L0cRc`
(Optimization, Minecraft 1.21.11 + NeoForge) and embeds its client-side JAR files
inside the APK at `assets/mods/`. The app's **INSTALL MODS TO MINECRAFT FOLDER**
action copies those bundled JARs into a `mods` directory under a folder selected
through Android's Storage Access Framework.

Important limitations:
- The launcher shell still does not contain a Minecraft Java runtime, account sign-in,
  version installer, or game launch integration.
- Android requires the user to select the target game folder; the app cannot silently
  write into another launcher's private app directory.
- The pinned pack is a third-party Modrinth project. Its component licenses and
  compatibility are governed by their respective authors.
