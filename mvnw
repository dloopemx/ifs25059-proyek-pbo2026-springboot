#!/bin/sh
# Minimal Maven wrapper: uses .mvn/wrapper/apache-maven-<ver>, then a system "mvn",
# otherwise downloads Maven. Works in a bare JDK container (no curl/wget/unzip needed:
# falls back to Java for download and the JDK "jar" tool for extraction).
set -eu
BASE_DIR="$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)"
MAVEN_VERSION="3.9.11"
DIST_DIR="$BASE_DIR/.mvn/wrapper"
MAVEN_HOME="$DIST_DIR/apache-maven-$MAVEN_VERSION"
LOCAL_MAVEN="$MAVEN_HOME/bin/mvn"

if [ -f "$LOCAL_MAVEN" ]; then chmod +x "$LOCAL_MAVEN"; exec "$LOCAL_MAVEN" -f "$BASE_DIR/pom.xml" "$@"; fi
if command -v mvn >/dev/null 2>&1; then exec mvn -f "$BASE_DIR/pom.xml" "$@"; fi

URL="${MVNW_REPOURL:-https://repo.maven.apache.org/maven2}/org/apache/maven/apache-maven/$MAVEN_VERSION/apache-maven-$MAVEN_VERSION-bin.zip"
mkdir -p "$DIST_DIR"
ARCHIVE="$DIST_DIR/apache-maven-$MAVEN_VERSION-bin.zip"
echo "Mengunduh Apache Maven $MAVEN_VERSION dari $URL ..."

if command -v curl >/dev/null 2>&1; then
  curl -fsSL "$URL" -o "$ARCHIVE"
elif command -v wget >/dev/null 2>&1; then
  wget -q "$URL" -O "$ARCHIVE"
else
  # Java 11+ can run a single source file directly.
  cat > "$DIST_DIR/Download.java" <<'JAVA'
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
public class Download {
    public static void main(String[] args) throws Exception {
        HttpClient client = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).build();
        HttpResponse<Path> response = client.send(HttpRequest.newBuilder(URI.create(args[0])).build(),
                HttpResponse.BodyHandlers.ofFile(Path.of(args[1])));
        if (response.statusCode() != 200) throw new IllegalStateException("HTTP " + response.statusCode() + " untuk " + args[0]);
    }
}
JAVA
  java "$DIST_DIR/Download.java" "$URL" "$ARCHIVE"
  rm -f "$DIST_DIR/Download.java"
fi

if command -v unzip >/dev/null 2>&1; then
  unzip -q -o "$ARCHIVE" -d "$DIST_DIR"
else
  (cd "$DIST_DIR" && jar xf "$ARCHIVE")
fi
rm -f "$ARCHIVE"
chmod +x "$LOCAL_MAVEN"
exec "$LOCAL_MAVEN" -f "$BASE_DIR/pom.xml" "$@"
