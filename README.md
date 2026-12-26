# Roblox Instance Manager (RIM)

Native Android dashboard prototype built with Kotlin and Jetpack Compose, plus a static web dashboard.

## Current Android features
- Ten configurable app slots.
- Slot assignments are saved locally on the phone.
- Two- or three-column launch layout presets.
- Each slot can request Android launch bounds for the assigned app using the public ActivityOptions.setLaunchBounds API.
- If Android rejects or ignores the requested bounds, RIM falls back to a normal app launch.

## Important Android limitations
- RIM can request a launch rectangle; it cannot force Samsung/Android to enable freeform windows globally or override an app that does not support resizing.
- The target app's launch mode and task behavior decide whether a launch creates a new task or reuses an existing one. Repeated launch requests do not guarantee independent app processes or separate sessions.
- Ten slots are management slots, not a promise of ten simultaneous Roblox clients.
- Independent copies require Android-supported separate profiles/installation identities. RIM does not bypass Android app sandboxing, app signatures, or Roblox safeguards.

## Build
GitHub Actions builds a debug APK on pushes to `main`. Download it from the successful workflow run's Artifacts section. The current Android app is a local dashboard; it does not create cloud Android devices.
