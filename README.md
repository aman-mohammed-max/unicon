# Unicon

**An open-source AI icon-pack studio for Android.** Design a visual direction,
generate and refine custom icons for your installed apps, then export or back up
your packs.

[![Release APK workflow](https://github.com/aman-mohammed-max/unicon/actions/workflows/release-apk.yml/badge.svg)](https://github.com/aman-mohammed-max/unicon/actions/workflows/release-apk.yml)
[![Latest release](https://img.shields.io/github/v/release/aman-mohammed-max/unicon?include_prereleases)](https://github.com/aman-mohammed-max/unicon/releases)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
[![Open in GitHub Codespaces](https://github.com/codespaces/badge.svg)](https://codespaces.new/aman-mohammed-max/unicon)

> **Early alpha (`1.0.0-alpha`):** Unicon is under active development. Screens,
> provider support, and launcher integrations may change between releases.

## Features

- **Guided pack creation** — start from a style preset or write a custom prompt,
  then tune the finish, palette, icon shape, and optional skills. Preview six
  sample icons before choosing apps.
- **AI-powered icon generation** — connect an image-capable provider, select
  installed apps, generate icons with progress tracking, and resume unfinished
  batches later.
- **Pack studio** — browse icons by category, redesign individual icons, compare
  generated variations, and apply batch style, color, shape, and contrast changes.
- **Installed-app selection** — search your launchable apps and generate icons
  for unthemed selections or refresh an existing pack.
- **Skills** — write reusable style guidance, import Markdown skills from a file
  or URL, and mark defaults for new packs.
- **Local library** — search, rename, duplicate, and delete packs stored on your
  device.
- **Export and backup** — save a pack's PNG icons as a ZIP archive, export all
  packs, skills, and drafts to a backup ZIP, and import with keep-both or replace
  handling. API credentials are never included in backups.
- **Android integration** — follow system light/dark mode, use Material You dynamic
  colors on Android 12+, extract wallpaper palette colors, and open supported
  launcher icon-pack settings. The app also supports pinning individual app
  shortcuts with generated icons.

## How it works

1. **Connect a provider** in AI Connection and test the credentials.
2. **Describe your pack**: choose a style, prompt, color palette, icon shape,
   skills, or let the app auto-describe a direction.
3. **Preview six icons** and iterate on the prompt before generating a full pack.
4. **Choose installed apps** and generate their icons in the selected theme.
5. **Refine in Pack Studio**: redesign individual icons, pick variations, or
   apply batch style changes.
6. **Apply, export, or back up** the finished pack.

## AI providers

| Provider | Image generation | Prompt assistance | Notes |
| --- | --- | --- | --- |
| ChatGPT | Yes | Yes | OpenAI account/API token |
| OpenAI | Yes | Yes | Standard OpenAI API key |
| Gemini | Yes | Yes | Google AI API key |
| Anthropic | No | Yes | Text-only prompt assistance |
| Custom endpoint | Yes | Yes | OpenAI-compatible base URL, text model, and image model |

Image generation supports models that return images through the provider's API.
You provide your own credentials, and the provider may charge for usage.

### Privacy and credentials

- API keys are stored in the app's private storage and encrypted with Android
  Keystore. They are not included in source control or Unicon backups.
- Pack data, generated icons, skills, and drafts stay on the device.
- AI requests are sent directly to the provider you select. Review that
  provider's data and privacy terms before sending prompts or app information.
- The app requests internet access only for provider requests and linked skill
  downloads.

## Launcher limitations

Android does not allow an app to universally replace other apps' launcher icons.
Unicon can:

- Open supported launcher icon-pack or theme settings when the launcher exposes
  the relevant action (for example Lawnchair, Nova Launcher, or Niagara Launcher).
- Request a pinned home-screen shortcut for a single app using its generated
  icon. Android asks for confirmation, and the shortcut does not replace the
  original app icon.

Pixel Launcher only supports single-app pinned shortcuts, not third-party icon
packs. Unicon does not currently build a standalone installable icon-pack APK;
use PNG export for other launchers or workflows.

## Install

Download the latest APK from [GitHub Releases](https://github.com/aman-mohammed-max/unicon/releases).

- Requires **Android 8.0 (API 26)** or newer.
- Current app version: **`1.0.0-alpha`** (`versionCode 3`).
- Release APKs use the repository's production signing secrets when configured.
  Otherwise, the workflow signs the test release APK with a debug key so it can
  be installed on a device. Configure signing secrets for production builds and
  stable upgrades.
- For local testing, build and install the debug APK with the Gradle commands
  below.

## Build and test

Requirements:

- JDK 21
- Android SDK Platform 36
- The repository's Gradle wrapper (`./gradlew`)

```sh
# Build a debug APK
./gradlew :app:assembleDebug

# Run unit tests and lint
./gradlew :app:testDebugUnitTest :app:lintDebug

# Run the same verification as CI, plus the debug APK
./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug

# Build a release APK
./gradlew :app:assembleRelease
```

The debug APK is written to `app/build/outputs/apk/debug/`; release APKs are
written to `app/build/outputs/apk/release/`.

Release builds use production signing when all four signing variables are
provided; otherwise they fall back to the Android debug signing key so the APK
remains installable for local testing:

```sh
export UNICON_KEYSTORE_PATH=/path/to/release.jks
export UNICON_KEYSTORE_PASSWORD=...
export UNICON_KEY_ALIAS=...
export UNICON_KEY_PASSWORD=...
```

Never commit keystores, `local.properties`, or credentials.

## GitHub Actions and releases

The [`Release APK`](.github/workflows/release-apk.yml) workflow:

- Runs unit tests, `lintDebug`, and `assembleDebug` on branch pushes and pull
  requests, then uploads the `unicon-debug-apk` artifact.
- Runs the release build on pushes to `main`, manual dispatches, and `v*.*.*`
  tags, uploading `unicon-release-apk`.
- Verifies that the release APK is signed before uploading it.
- On `v*.*.*` tags, publishes a GitHub Release with the signed release APK. Tags
  containing a hyphen (such as `v1.0.0-alpha`) are marked as prereleases.

To sign release APKs in CI, configure these repository secrets:

- `ANDROID_KEYSTORE_BASE64` — base64-encoded release keystore
- `UNICON_KEYSTORE_PASSWORD`
- `UNICON_KEY_ALIAS`
- `UNICON_KEY_PASSWORD`

Without these secrets, the workflow signs the release APK with a temporary
debug key so the downloaded APK is installable. That fallback is meant for
testing; configure production secrets before distributing updates that must
upgrade over an existing install.

## Tech stack and project layout

Unicon is a native Kotlin app built with Jetpack Compose and Material 3. It uses
AndroidX Navigation Compose, Kotlinx Serialization, and OkHttp. The project uses
AGP 9.0.1, Kotlin/Compose compiler 2.2.10, `compileSdk = 36`, `targetSdk = 36`,
and `minSdk = 26`.

```text
app/src/main/java/com/amanm/unicon/
├── data/
│   ├── ai/          Provider requests and the icon-generation prompt
│   ├── crypto/      Android Keystore credential storage
│   ├── local/       Pack storage, icon rendering, and skill parsing
│   ├── model/       Serializable app, pack, provider, and backup models
│   └── platform/    Installed apps, launchers, backups, and wallpaper palette
└── ui/
    ├── components/  Shared Compose components
    ├── screens/     Onboarding, library, provider, studio, settings, and backup
    ├── theme/       Material 3 colors, typography, and shapes
    ├── UniconApp.kt
    └── UniconViewModel.kt
```

User-facing text lives in Android string resources under `app/src/main/res/values/`.
The connected OpenPencil design is the source of truth for screen layout and
flows; Android implementation guidance is in [`AGENTS.md`](AGENTS.md).

## Development notes

- GitHub Codespaces has no Android emulator or direct access to local USB devices.
  Use Android Studio locally, or connect to a separately configured device with
  ADB for device testing.
- Keep features aligned with the connected OpenPencil design rather than
  inventing new screens or nonfunctional controls.
- Explain platform limitations in the UI instead of adding controls that cannot
  work on Android.
- Add dependencies only when a requested feature needs them, and keep
  user-facing strings in Android resources.

## License

Unicon is released under the [MIT License](LICENSE).
