#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "${BASH_SOURCE[0]}")/.."

# A new Docker cache volume starts out owned by root.
sudo chown "$(id -u):$(id -g)" \
    "${GRADLE_USER_HOME}" \
    "${HOME}/.config/opencode" \
    "${HOME}/.local/share/opencode"

java -version
adb version
opencode --version
node --version
npm --version
gradle --version

if [[ -f gradlew ]]; then
    chmod +x gradlew
fi

cat <<'MESSAGE'

Unicon's environment is ready for native Kotlin Android development.

Start OpenCode: opencode

In OpenCode, use /connect to choose your model provider.
Connect your MCP server, then ask OpenCode to develop the app from the design.
JDK 21, Gradle 9.1.0, Android SDK 36, ADB, and Node.js are ready.
MESSAGE
