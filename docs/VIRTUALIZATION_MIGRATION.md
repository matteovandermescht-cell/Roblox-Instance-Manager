# RIM Virtualization Migration

## Goal
RIM must install an APK into an app-hosted virtual environment and launch it from inside RIM. The current Compose windows are previews only and are not an implementation of app cloning.

## Selected technical direction
Evaluate VirtuAndroid as the candidate runtime:
- Upstream: https://github.com/virtuandroid/VirtuAndroid
- Its Gradle project is multi-module: app, virtual-core, launcher, xposed-core, shared-helper.
- The upstream app initializes VirtualCore from its Application subclass and installs APKs through VirtualCore.
- It includes native components and currently targets compileSdk/targetSdk 37, with arm64-v8a support.
- Upstream is GPL-3.0; any redistribution must preserve the license and corresponding source obligations.

## Integration constraints
RIM is currently a small single-app Compose project. VirtuAndroid is a complete Android application/runtime, not a drop-in dependency. Integration therefore requires a controlled migration of the application shell, manifest, Application initialization, Gradle modules, native build configuration, and app-install/launch UI.

Do not claim compatibility with Roblox until tested on a physical Android 17 device. Do not add code intended to bypass Roblox anti-cheat, Play Integrity, signature checks, or other app security controls.

## Milestones
1. Pin and audit a specific upstream revision and its license/native build requirements.
2. Integrate the virtual runtime into the RIM application build without silently dropping required upstream modules.
3. Replace mock windows with real virtual-app install/list/launch operations.
4. Validate with a harmless test APK on arm64 Android 17.
5. Test Roblox installation and launch separately; report any incompatibility accurately.
6. Only after single-instance stability, investigate multiple isolated virtual users and window presentation.

## Current status
- RIM Build 16 compiles and produces a debug APK, but it contains the old demo UI, not a working virtual-app runtime.
- No real app cloning has been implemented yet.
