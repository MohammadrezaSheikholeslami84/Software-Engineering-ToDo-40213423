#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
rm -rf build/classes
mkdir -p build/classes
sources=()
while IFS= read -r -d '' file; do
    sources+=("$file")
done < <(find src/main/java -name '*.java' -print0)
if command -v javac >/dev/null 2>&1; then
    javac --release 17 -encoding UTF-8 -d build/classes "${sources[@]}"
else
    java -m jdk.compiler/com.sun.tools.javac.Main -source 17 -target 17 -encoding UTF-8 -d build/classes "${sources[@]}"
fi
if command -v jar >/dev/null 2>&1; then
    jar --create --file build/todo.jar --main-class todo.app.Main -C build/classes .
else
    java -m jdk.jartool/sun.tools.jar.Main --create --file build/todo.jar --main-class todo.app.Main -C build/classes .
fi
