# Unicon

Unicon is an open-source Android AI icon pack maker. The user will connect the
OpenPencil MCP server to OpenCode. Read the current Unicon design through that MCP
before implementing screens; the design is the source of truth for layout and flows.

Build a native Android app using Kotlin and official Jetpack Compose Material 3.
Keep the project small. Add dependencies only when a requested feature needs them.
Use Android APIs and AndroidX for platform behavior, accessibility, insets, and lifecycle.
Respect system light/dark mode and use dynamic Material colors on Android 12+.
Keep user-facing strings in Android resources.

The intended flow includes a local pack library, AI connection, describing a pack,
generating icons for selected installed apps, a pack studio, redesigning one icon,
batch style and contrast, installed-app selection, applying or saving packs,
settings, and backup. Follow the connected design rather than inventing screens.
Keep provider credentials out of source control. Use supported Android and provider
APIs, and explain platform limitations instead of adding nonfunctional controls.

## Commands

- Build: `./gradlew :app:assembleDebug`
- Lint: `./gradlew :app:lintDebug`
- Release bundle: `./gradlew :app:bundleRelease` (configure release signing separately)

The container provides Gradle 9.1.0 to bootstrap a wrapper once the app is created.
A compatible starting point is AGP 9.0.1 with Kotlin/Compose compiler 2.2.10 and
compileSdk 36. Once generated, use the checked-in wrapper. AGP 9 includes Kotlin;
do not add the legacy
`org.jetbrains.kotlin.android` plugin. Keep the Compose compiler plugin compatible
with AGP's Kotlin version. Do not commit credentials, local.properties, or keystores.
