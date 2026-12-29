# Unicon

Development environment for a native Kotlin Android AI icon pack maker using
official Jetpack Compose Material 3. App development will happen in OpenCode using
the Unicon design connected through MCP.

[![Open in GitHub Codespaces](https://github.com/codespaces/badge.svg)](https://codespaces.new/aman-mohammed-max/unicon)

## Start developing

1. Open this repository in GitHub Codespaces on `main` using the **Unicon · Kotlin Android** configuration.
2. Wait for the first container build and automatic tool checks to finish.
3. Run `opencode` in the integrated terminal.
4. Use `/connect` to authenticate your AI provider. Run `opencode mcp add` in a terminal to connect your MCP server.
5. Ask OpenCode to read the Unicon design and implement the app. `AGENTS.md` gives it the Kotlin, official Material 3, and Android API requirements.

## Included tools

| Tool | Version / purpose |
| --- | --- |
| JDK | 21 |
| Gradle | 9.1.0; available to generate the app's Gradle wrapper |
| Android SDK | Platform 36 and build-tools 36.0.0 |
| Android platform-tools | ADB for device debugging |
| OpenCode | 2.7.0 |
| Node.js + npm | 22; available for MCP servers that use `npx` |

The default two-core / 8 GB Codespace is enough to start. Setup downloads official
Android and Gradle tools, verifies their SHA-256 checksums, and accepts the Android
SDK licenses needed to install the SDK.

Gradle downloads and OpenCode configuration/data persist in Docker volumes across
container rebuilds. Deleting the Codespace can remove its local volumes; keep source
changes pushed to GitHub. Store provider credentials in OpenCode's local configuration
or Codespaces secrets, never in this public repository.

## Building the app later

After OpenCode creates the Android project, use its checked-in wrapper:

```sh
./gradlew :app:assembleDebug
./gradlew :app:lintDebug
```

Download the debug APK from `app/build/outputs/apk/debug/` in the VS Code Explorer
and install it on your Android phone. The container has no emulator or desktop UI.
Live device debugging requires a private connection to your phone/local ADB host;
the browser editor cannot directly access your computer's USB devices.

Codespaces uses your GitHub compute and storage allowance. Stop the Codespace when
you finish working to conserve compute time.
