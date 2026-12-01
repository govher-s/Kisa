#!/usr/bin/env bash
# Builds Kisa as a self-contained app (bundled Java, no Maven needed to run it)
# and, on Linux, adds a clickable "Kisa" icon to the desktop and the app menu.
#
#   Linux:   ./build-app.sh          -> dist/Kisa/bin/Kisa  + desktop shortcut
#   Windows: run in Git Bash         -> dist/Kisa/Kisa.exe
#   macOS:   ./build-app.sh          -> dist/Kisa.app
set -euo pipefail
cd "$(dirname "$0")"

mvn -q clean package

case "$(uname -s)" in
    Linux*)               OS=linux;   ICON=packaging/kisa.png ;;
    Darwin*)              OS=mac;     ICON=packaging/kisa.icns ;;
    MINGW*|MSYS*|CYGWIN*) OS=windows; ICON=packaging/kisa.ico ;;
    *) echo "Unsupported OS: $(uname -s)"; exit 1 ;;
esac

# (A plain string rather than an array: macOS still ships bash 3.2, which chokes on empty arrays.)
ICON_ARGS=""
[ -f "$ICON" ] && ICON_ARGS="--icon $ICON"

# jlink only needs the platform-specific JavaFX jars (e.g. javafx-base-21.0.5-linux.jar or
# ...-mac-aarch64.jar), not the empty "umbrella" ones (javafx-base-21.0.5.jar).
rm -rf target/javafx-mods
mkdir -p target/javafx-mods
find target/javafx -name 'javafx-*.[0-9]-*.jar' -exec cp {} target/javafx-mods/ \;

# Only kisa.jar goes into the app; JavaFX is baked into the bundled Java runtime.
mkdir -p target/app-input
cp target/kisa.jar target/app-input/

# Build a small Java runtime with only what Kisa needs (Java + JavaFX).
rm -rf target/runtime
jlink \
    --module-path target/javafx-mods \
    --add-modules java.base,java.desktop,jdk.unsupported,javafx.controls \
    --strip-debug --no-header-files --no-man-pages --strip-native-commands \
    --output target/runtime
# Some JDK builds (e.g. Debian's) ship huge debug-symbol files; the app doesn't need them.
find target/runtime -name '*.debuginfo' -delete

rm -rf dist
jpackage \
    --type app-image \
    --name Kisa \
    --app-version 1.0.0 \
    --input target/app-input --main-jar kisa.jar \
    --main-class com.kisa.App \
    --runtime-image target/runtime \
    --java-options "--enable-native-access=javafx.graphics" \
    $ICON_ARGS \
    --dest dist

if [ "$OS" = linux ]; then
    APP_DIR="$(pwd)/dist/Kisa"
    DESKTOP_ENTRY="[Desktop Entry]
Type=Application
Name=Kisa
Comment=Tasks with a cat that keeps you on time
Exec=\"$APP_DIR/bin/Kisa\"
Icon=$APP_DIR/lib/Kisa.png
Terminal=false
Categories=Office;Utility;
StartupWMClass=com.kisa.App"

    mkdir -p "$HOME/.local/share/applications"
    echo "$DESKTOP_ENTRY" > "$HOME/.local/share/applications/kisa.desktop"
    chmod +x "$HOME/.local/share/applications/kisa.desktop"

    DESKTOP_DIR="$(xdg-user-dir DESKTOP 2>/dev/null || echo "$HOME/Desktop")"
    if [ -d "$DESKTOP_DIR" ]; then
        echo "$DESKTOP_ENTRY" > "$DESKTOP_DIR/Kisa.desktop"
        chmod +x "$DESKTOP_DIR/Kisa.desktop"
        # Mark as trusted so the desktop launches it instead of opening it as text.
        gio set "$DESKTOP_DIR/Kisa.desktop" metadata::trusted true 2>/dev/null || true
    fi
    echo "Done. Double-click 'Kisa' on your desktop, or find it in the app menu."
elif [ "$OS" = mac ]; then
    echo "Done. Open dist/Kisa.app, or drag it into your Applications folder."
else
    echo "Done. The app is in dist/Kisa/ (double-click Kisa.exe)."
fi
