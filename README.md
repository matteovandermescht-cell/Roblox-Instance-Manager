# Roblox Instance Manager (RIM)

Native Android dashboard prototype built with Kotlin and Jetpack Compose.

## Current scope
- Dashboard UI for listing and monitoring instance entries.
- Local CPU/RAM display where Android exposes the relevant process information.
- Foreground-service architecture can be evaluated for persistent monitoring.

## Important platform limitation
Android apps are sandboxed. A normal APK cannot freely clone Roblox's private app data, create independent Roblox installations, or guarantee that multiple Roblox clients can run invisibly in the background. This project will not bypass Roblox safeguards, Android isolation, or account/security controls. Actual Roblox multi-client support must be validated against supported Android and Roblox behavior before it is represented as working.

## Build
Open this project in Android Studio and run the `app` configuration. The first prototype is a dashboard only; it does not launch Roblox clients.
