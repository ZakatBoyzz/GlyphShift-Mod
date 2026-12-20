#!/usr/bin/env sh
# Small Gradle bootstrapper for this project (keeps the project independent of a preinstalled Gradle).
set -eu
VERSION="8.12.1"
BASE="${GRADLE_USER_HOME:-$HOME/.gradle}/glyphshift-bootstrap"
HOME_DIR="$BASE/gradle-$VERSION"
ZIP="$BASE/gradle-$VERSION-bin.zip"
if [ ! -x "$HOME_DIR/bin/gradle" ]; then
  if command -v gradle >/dev/null 2>&1; then
    exec gradle "$@"
  fi
  mkdir -p "$BASE"
  if [ ! -f "$ZIP" ]; then
    if command -v curl >/dev/null 2>&1; then
      curl -fL "https://services.gradle.org/distributions/gradle-$VERSION-bin.zip" -o "$ZIP"
    elif command -v wget >/dev/null 2>&1; then
      wget -O "$ZIP" "https://services.gradle.org/distributions/gradle-$VERSION-bin.zip"
    else
      echo "Please install Gradle $VERSION or install curl/wget and unzip." >&2
      exit 1
    fi
  fi
  if ! command -v unzip >/dev/null 2>&1; then
    echo "Please install unzip, then run this script again." >&2
    exit 1
  fi
  unzip -q -o "$ZIP" -d "$BASE"
fi
exec "$HOME_DIR/bin/gradle" "$@"
