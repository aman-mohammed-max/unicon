# Unicon

**An AI-assisted icon-pack studio for Android.** Create a visual direction, generate
and refine icons for your apps, then keep, export, or back up your packs.

[![Open in GitHub Codespaces](https://github.com/codespaces/badge.svg)](https://codespaces.new/aman-mohammed-max/unicon)
[![Release APK workflow](https://github.com/aman-mohammed-max/unicon/actions/workflows/release-apk.yml/badge.svg)](https://github.com/aman-mohammed-max/unicon/actions/workflows/release-apk.yml)

> **Early alpha:** Unicon is under active development. Screens, provider support,
> and launcher integrations may change between releases.

## What you can do

- Create and manage icon packs in a local library.
- Start from a visual style or write a custom prompt; tune the finish, palette,
  shape, and optional skills.
- Preview a small set of icons, select launchable apps from your device, and
  generate a pack with a connected AI provider.
- Review and redesign individual icons, compare variants, and adjust a batch for
  style and contrast.
- Export icon images and pack archives, or back up and restore packs, skills, and
  drafts with ZIP files.
- Follow Android's light/dark appearance and use Material You colors when enabled.

## AI providers and privacy

Connect an OpenAI API key (including the app's ChatGPT-labeled option), Gemini,
Anthropic for prompt assistance, or a custom OpenAI-compatible endpoint. Image
generation depends on the provider and model you configure; Anthropic is text-only
in the current app. You need your own provider credentials and may be charged by
that provider.

Provider credentials are stored locally in the app's private storage and encrypted
with Android Keystore. AI requests go to the provider you select, so review that
provider's data and privacy terms. Unicon does not include API keys in the source.

## Launcher limitations

Android does not let an app universally replace other apps' icons. Unicon can save
or export generated images and request a pinned home-screen shortcut (the launcher
shows a confirmation and the shortcut does not replace the original app icon).
Launcher-specific theme flows vary; full installable icon-pack APK generation is
not currently provided.

## Install

Download an available APK from [GitHub Releases](https://github.com/aman-mohammed-max/unicon/releases).
Unicon requires Android 8.0 (API 26) or later. The current app version is
`1.0.0-alpha.1`. Release APKs are signed only when the repository's release-signing
secrets are configured; otherwise the workflow can produce an unsigned APK. For
local testing, build and install the debug APK using the commands below.

## Build and test

Requirements: JDK 21 and Android SDK Platform 36. The Gradle wrapper is included.

```sh
# Build a debug APK
./gradlew :app:assembleDebug

# Run unit tests and lint
./gradlew :app:testDebugUnitTest :app:lintDebug

# Build a release APK
./gradlew :app:assembleRelease
```

The debug APK is written to `app/build/outputs/apk/debug/`. Release builds are
unsigned unless `UNICON_KEYSTORE_PATH`, `UNICON_KEYSTORE_PASSWORD`,
`UNICON_KEY_ALIAS`, and `UNICON_KEY_PASSWORD` are set. Keep signing files and
credentials out of source control.

GitHub Actions runs verification on branch pushes and pull requests. Pushing a
`v*.*.*` tag builds a release; tags containing a hyphen (such as
`v1.0.0-alpha.1`) are published as prereleases.

## Development

Unicon is a native Kotlin app built with Jetpack Compose Material 3. The connected
OpenPencil document is the source of truth for screen layout and flows; project
guidance for Android implementation is in [`AGENTS.md`](AGENTS.md).

You can also open the project in GitHub Codespaces. Codespaces has no Android
emulator or direct access to your computer's USB devices; use a local Android
Studio setup or a separately configured ADB connection for device testing.
