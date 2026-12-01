#!/usr/bin/env bash
# Opens Kisa with example tasks (one due in 10 min, one overdue) so you can see the alerts.
#
#   tools/demo.sh                 just open the demo
#   tools/demo.sh --screenshot N  wait N seconds (time to minimise other windows), open the demo,
#                                 save a full-screen screenshot to docs/screenshots/, then close it
set -euo pipefail
cd "$(dirname "$0")/.."

mvn -q compile dependency:copy-dependencies -DincludeGroupIds=org.openjfx -DoutputDirectory=target/javafx
MP=$(find target/javafx -name 'javafx-*.[0-9]-*.jar' | tr '\n' ':')
rm -rf target/demo && mkdir -p target/demo
javac --module-path "$MP" --add-modules javafx.controls -cp target/classes -d target/demo tools/Demo.java
RUN=(java --module-path "$MP" --add-modules javafx.controls --enable-native-access=javafx.graphics
     -cp target/demo:target/classes com.kisa.Demo)

if [ "${1:-}" = "--screenshot" ]; then
    WAIT="${2:-15}"
    for ((i = WAIT; i > 0; i--)); do echo "Screenshot in $i s - minimise windows you don't want in it"; sleep 1; done
    "${RUN[@]}" 2>/dev/null &
    PID=$!
    sleep 7
    OUT="docs/screenshots/06-alerts-on-desktop-full.png"
    import -window root "$OUT"
    echo "Saved $OUT"
    sleep 5
    kill "$PID" 2>/dev/null || true
else
    "${RUN[@]}" 2>/dev/null
fi
