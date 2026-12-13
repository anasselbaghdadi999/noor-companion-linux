#!/bin/sh
# Build nour-companion_<version>_<arch>.deb from the staged Compose desktop app.
#
# Requirements: JDK 17+ (jlink), dpkg-deb, and the Gradle wrapper (Gradle
# 8.10.2, downloaded on first use).
#
# The private runtime is linked with the jlink from $JAVA_HOME (or PATH). Use
# a JDK whose runtime libraries target old glibc, such as Eclipse Temurin;
# distribution JDKs on recent releases (e.g. Ubuntu 24.04) link against the
# host glibc and produce a package that will not start on Ubuntu 22.04.
# Usage: JAVA_HOME=/path/to/jdk ./packaging/build-deb.sh
set -eu

HERE=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
ROOT=$(dirname -- "$HERE")
cd "$ROOT"

# Oldest glibc the package supports (Ubuntu 22.04, Debian 12).
TARGET_GLIBC=2.35

# The application version lives only in Main.kt.
VERSION=$(sed -n 's/.*const val APP_VERSION = "\([^"]*\)".*/\1/p' \
    desktopApp/src/main/kotlin/com/example/desktop/Main.kt)
if [ -z "$VERSION" ]; then
    echo "build-deb: could not read APP_VERSION from Main.kt" >&2
    exit 1
fi

# Derive the Debian architecture from the build host.
ARCH=$(dpkg --print-architecture)

GRADLE_BIN="${GRADLE_BIN:-./gradlew}"
STAGE="$ROOT/build-deb"
APP="$STAGE/opt/nour-companion"
OUT_DIR="$ROOT/dist"
OUT="$OUT_DIR/nour-companion_${VERSION}_${ARCH}.deb"

echo "==> Compiling and staging the application ($VERSION, $ARCH)"
"$GRADLE_BIN" :desktopApp:stageApp --console=plain

echo "==> Preparing package tree"
rm -rf "$STAGE"
mkdir -p "$APP/app" \
    "$STAGE/usr/bin" \
    "$STAGE/usr/share/applications" \
    "$STAGE/usr/share/metainfo" \
    "$STAGE/usr/lib/systemd/user" \
    "$STAGE/usr/share/doc/nour-companion" \
    "$STAGE/DEBIAN"
chmod 755 "$STAGE"

cp desktopApp/build/app/nour-companion.jar "$APP/app/"
cp -a desktopApp/build/app/lib "$APP/app/lib"
find "$APP/app" -type d -exec chmod 755 {} +
find "$APP/app" -type f -exec chmod 644 {} +

echo "==> Building private runtime"
if [ -n "${JAVA_HOME:-}" ]; then
    JLINK="$JAVA_HOME/bin/jlink"
else
    JLINK=$(command -v jlink || true)
fi
if [ -z "${JLINK:-}" ] || [ ! -x "$JLINK" ]; then
    echo "build-deb: jlink not found; set JAVA_HOME to a JDK 17+ installation" >&2
    exit 1
fi
"$JLINK" \
    --add-modules java.base,java.desktop,java.instrument,java.net.http,java.sql,jdk.jfr,jdk.unsupported,jdk.crypto.ec,jdk.localedata \
    --strip-debug --no-header-files --no-man-pages --compress=2 \
    --output "$APP/runtime"

# Reject runtimes linked against a newer glibc than the package advertises.
# Scan every ELF file in the runtime, not just *.so: the launcher
# (bin/java) and helpers such as lib/jspawnhelper link against glibc too.
GLIBC_MAX=$(find "$APP/runtime" -type f -exec sh -c '
    for f do
        [ "$(od -An -tx1 -N4 "$f" | tr -d " \n")" = "7f454c46" ] || continue
        grep -aoh "GLIBC_[0-9.]*" "$f" 2>/dev/null || true
    done
' sh {} + | sed 's/^GLIBC_//' | sort -Vu | tail -n 1)
if [ -z "$GLIBC_MAX" ]; then
    echo "build-deb: could not determine the runtime's glibc requirement" >&2
    exit 1
fi
if [ "$(printf '%s\n%s\n' "$TARGET_GLIBC" "$GLIBC_MAX" | sort -V | tail -n 1)" != "$TARGET_GLIBC" ]; then
    echo "build-deb: bundled runtime requires glibc $GLIBC_MAX, above the $TARGET_GLIBC baseline" >&2
    echo "build-deb: rebuild with a portable JDK such as Eclipse Temurin (JAVA_HOME=...)" >&2
    exit 1
fi
echo "    runtime glibc requirement: $GLIBC_MAX (baseline $TARGET_GLIBC)"

echo "==> Installing launcher, desktop entry, icons and systemd unit"
install -m 755 packaging/nour-companion "$STAGE/usr/bin/nour-companion"
install -m 644 packaging/nour-companion.desktop "$STAGE/usr/share/applications/nour-companion.desktop"
sed "s/__VERSION__/$VERSION/g" packaging/nour-companion.metainfo.xml \
    > "$STAGE/usr/share/metainfo/nour-companion.metainfo.xml"
install -m 644 packaging/systemd/nour-companion.service "$STAGE/usr/lib/systemd/user/nour-companion.service"
for size in 16 22 24 32 48 64 128 256 512; do
    install -Dm644 "packaging/icons/nour-companion-${size}.png" \
        "$STAGE/usr/share/icons/hicolor/${size}x${size}/apps/nour-companion.png"
done

echo "==> Installing documentation"
install -m 644 packaging/copyright "$STAGE/usr/share/doc/nour-companion/copyright"
gzip -9n -c packaging/deb/changelog > "$STAGE/usr/share/doc/nour-companion/changelog.Debian.gz"
chmod 644 "$STAGE/usr/share/doc/nour-companion/changelog.Debian.gz"

echo "==> Writing control metadata"
INSTALLED_SIZE=$(du -sk "$STAGE/opt" "$STAGE/usr" | awk '{s += $1} END {print s}')
sed -e "s/__INSTALLED_SIZE__/$INSTALLED_SIZE/" \
    -e "s/__VERSION__/$VERSION/" \
    -e "s/__ARCH__/$ARCH/" packaging/deb/control > "$STAGE/DEBIAN/control"
install -m 755 packaging/deb/postinst "$STAGE/DEBIAN/postinst"
install -m 755 packaging/deb/prerm "$STAGE/DEBIAN/prerm"
install -m 755 packaging/deb/postrm "$STAGE/DEBIAN/postrm"

# Normalise modes: no group/other writes in /opt or /usr.
chmod -R go-w "$STAGE"
chmod 755 "$STAGE"

(cd "$STAGE" && find opt usr -type f -print0 | sort -z | xargs -0 md5sum) > "$STAGE/DEBIAN/md5sums"
chmod 644 "$STAGE/DEBIAN/md5sums" "$STAGE/DEBIAN/control"

mkdir -p "$OUT_DIR"
rm -f "$OUT"
echo "==> Building $OUT"
dpkg-deb --build --root-owner-group "$STAGE" "$OUT"

echo "==> Package contents"
dpkg-deb --info "$OUT"
echo
echo "Built: $OUT ($(du -h "$OUT" | cut -f1))"
