#!/usr/bin/env sh
set -eu

APP_HOME=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
GRADLE_VERSION=8.9
GRADLE_CACHE="${GRADLE_USER_HOME:-$HOME/.gradle}/assets-market-gradle-${GRADLE_VERSION}"
GRADLE_EXECUTABLE="${GRADLE_CACHE}/bin/gradle"

if [ ! -x "$GRADLE_EXECUTABLE" ]; then
    CACHE_PARENT=$(dirname "$GRADLE_CACHE")
    ZIP_FILE="${TMPDIR:-/tmp}/gradle-${GRADLE_VERSION}-bin.zip"
    mkdir -p "$CACHE_PARENT"

    if command -v curl >/dev/null 2>&1; then
        curl -fsSL "https://services.gradle.org/distributions/gradle-${GRADLE_VERSION}-bin.zip" -o "$ZIP_FILE"
    elif command -v wget >/dev/null 2>&1; then
        wget -q "https://services.gradle.org/distributions/gradle-${GRADLE_VERSION}-bin.zip" -O "$ZIP_FILE"
    else
        echo "Install curl or wget to download Gradle." >&2
        exit 1
    fi

    unzip -q -o "$ZIP_FILE" -d "$CACHE_PARENT"
    mv "${CACHE_PARENT}/gradle-${GRADLE_VERSION}" "$GRADLE_CACHE"
    rm -f "$ZIP_FILE"
fi

exec "$GRADLE_EXECUTABLE" -p "$APP_HOME" "$@"
