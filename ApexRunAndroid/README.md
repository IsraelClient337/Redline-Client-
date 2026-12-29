# APEX RUN for Android

This is a standalone Android WebView shell for the APEX RUN browser game. Its HTML, JavaScript, Three.js runtime, and car GLB are packaged locally, so the game does not need network access after installation. The Android app intercepts its internal HTTPS asset origin and rejects external resources.

## Build

The GitHub Actions workflow `Build APEX RUN Android APK` builds a debug APK on pushes, pull requests, or manual dispatch. Download `app-debug.apk` from the workflow run's **APEX-RUN-Android-APK** artifact.

The package id is `com.apexrun.mobile`; minimum Android version is API 23. The app launches in landscape and uses the same keyboard/touch controls as the browser game.

## Assets and licensing

The bundled concept car and Three.js license notices are in `app/src/main/assets/www/models/cars/ATTRIBUTION.md` and `app/src/main/assets/www/vendor/THREE-LICENSE.txt`. The Minecraft mod at the repository root is not part of this Android app.
