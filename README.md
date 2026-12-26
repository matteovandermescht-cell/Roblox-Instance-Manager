# Roblox Instance Manager (RIM)

Native Android dashboard prototype built with Kotlin and Jetpack Compose, plus a static web dashboard.

## Free-first architecture
- **GitHub Actions:** build and test the Android APK.
- **GitHub Pages:** host the static RIM dashboard at no hosting cost for a public repository.
- **Android app:** local dashboard and app-launch prototype.
- **Cloud runtime:** not connected yet. No free provider is assumed to offer persistent Android/Roblox instances.

## Dashboard
The static dashboard is in `docs/index.html`. The Pages workflow deploys it automatically after pushes to `main` that change `docs/**`. In repository Settings → Pages, set the build/deployment source to **GitHub Actions** once.

## Important limits
GitHub Pages hosts static files; it does not run Android containers. GitHub Actions runners are temporary CI machines, not persistent Android devices. The free-first project does not start paid resources, ask for billing details, or claim cloud instances are online.

Android apps are sandboxed. A normal APK cannot freely clone Roblox private app data, create independent Roblox installations, or guarantee multiple Roblox clients in the background. This project will not bypass Roblox safeguards, Android isolation, or account/security controls. Actual multi-client support must be validated against supported Android and Roblox behavior.

## Build
Open this project in Android Studio and run the `app` configuration. GitHub Actions builds a debug APK on pushes to `main`. The current Android app is a local dashboard prototype; it does not create cloud Android devices.
