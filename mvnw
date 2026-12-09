#!/bin/sh
set -eu
BASE_DIR="$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)"
MAVEN_VERSION="3.9.11"
LOCAL_MAVEN="$BASE_DIR/.mvn/wrapper/apache-maven-$MAVEN_VERSION/bin/mvn"
if [ -x "$LOCAL_MAVEN" ]; then exec "$LOCAL_MAVEN" -f "$BASE_DIR/pom.xml" "$@"; fi
if command -v mvn >/dev/null 2>&1; then exec mvn -f "$BASE_DIR/pom.xml" "$@"; fi
if ! command -v curl >/dev/null 2>&1 || ! command -v unzip >/dev/null 2>&1; then
  echo "Maven $MAVEN_VERSION belum tersedia. Pasang Maven atau sediakan curl + unzip agar wrapper dapat mengunduhnya." >&2
  exit 1
fi
DIST_DIR="$BASE_DIR/.mvn/wrapper"
mkdir -p "$DIST_DIR"
ARCHIVE="$DIST_DIR/apache-maven-$MAVEN_VERSION-bin.zip"
URL="https://archive.apache.org/dist/maven/maven-3/$MAVEN_VERSION/binaries/apache-maven-$MAVEN_VERSION-bin.zip"
echo "Mengunduh Apache Maven $MAVEN_VERSION..."
curl -fL "$URL" -o "$ARCHIVE"
unzip -q -o "$ARCHIVE" -d "$DIST_DIR"
exec "$LOCAL_MAVEN" -f "$BASE_DIR/pom.xml" "$@"
