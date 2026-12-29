FROM mcr.microsoft.com/devcontainers/java:1-21-bookworm

SHELL ["/bin/bash", "-o", "pipefail", "-c"]

ARG ANDROID_TOOLS_VERSION=15859902
ARG ANDROID_TOOLS_SHA256=4e4c464f145a7512b57d088ac6c278c03c9eea610886b35a5e0804e74eedf583
ARG OPENCODE_VERSION=2.7.0
ARG GRADLE_VERSION=9.1.0
ARG GRADLE_SHA256=a17ddd85a26b6a7f5ddb71ff8b05fc5104c0202c6e64782429790c933686c806

ENV ANDROID_HOME=/opt/android-sdk
ENV ANDROID_SDK_ROOT=${ANDROID_HOME}
ENV GRADLE_HOME=/opt/gradle/gradle-${GRADLE_VERSION}
ENV PATH=${GRADLE_HOME}/bin:${ANDROID_HOME}/cmdline-tools/latest/bin:${ANDROID_HOME}/platform-tools:/home/vscode/.opencode/bin:${PATH}

USER root
# Yarn is unused; remove its stale package source from the base image.
RUN rm -f /etc/apt/sources.list.d/yarn.list /etc/apt/sources.list.d/yarn.sources \
    && apt-get update \
    && apt-get install -y --no-install-recommends ca-certificates curl unzip libatomic1 \
    && rm -rf /var/lib/apt/lists/*

RUN curl --fail --show-error --location --retry 3 \
      "https://services.gradle.org/distributions/gradle-${GRADLE_VERSION}-bin.zip" \
      --output /tmp/gradle.zip \
    && echo "${GRADLE_SHA256}  /tmp/gradle.zip" | sha256sum --check --strict \
    && mkdir -p /opt/gradle \
    && unzip -q /tmp/gradle.zip -d /opt/gradle \
    && rm /tmp/gradle.zip

RUN curl --fail --show-error --location --retry 3 \
      "https://dl.google.com/android/repository/commandlinetools-linux-${ANDROID_TOOLS_VERSION}_latest.zip" \
      --output /tmp/android-tools.zip \
    && echo "${ANDROID_TOOLS_SHA256}  /tmp/android-tools.zip" | sha256sum --check --strict \
    && mkdir -p "${ANDROID_HOME}/cmdline-tools" \
    && unzip -q /tmp/android-tools.zip -d "${ANDROID_HOME}/cmdline-tools" \
    && mv "${ANDROID_HOME}/cmdline-tools/cmdline-tools" "${ANDROID_HOME}/cmdline-tools/latest" \
    && rm /tmp/android-tools.zip \
    && sdkmanager --sdk_root="${ANDROID_HOME}" --licenses < <(yes) > /dev/null \
    && sdkmanager --sdk_root="${ANDROID_HOME}" \
      "platform-tools" "platforms;android-36" "build-tools;36.0.0" \
    && test -f "${ANDROID_HOME}/platforms/android-36/android.jar" \
    && test -x "${ANDROID_HOME}/platform-tools/adb" \
    && chown -R vscode:vscode "${ANDROID_HOME}"

USER vscode
RUN curl --fail --show-error --location --retry 3 https://opencode.ai/v2/install \
      --output /tmp/install-opencode.sh \
    && bash /tmp/install-opencode.sh --version "${OPENCODE_VERSION}" --no-modify-path \
    && rm /tmp/install-opencode.sh \
    && opencode --version
