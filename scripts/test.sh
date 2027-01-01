#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
bash scripts/build.sh
rm -rf build/test-classes
mkdir -p build/test-classes
tests=()
while IFS= read -r -d '' file; do
    tests+=("$file")
done < <(find src/test/java -name '*.java' -print0)
if command -v javac >/dev/null 2>&1; then
    javac --release 17 -encoding UTF-8 -cp build/classes -d build/test-classes "${tests[@]}"
else
    java -m jdk.compiler/com.sun.tools.javac.Main -source 17 -target 17 -encoding UTF-8 -cp build/classes -d build/test-classes "${tests[@]}"
fi
java -cp build/classes:build/test-classes todo.AcceptanceTests
if [[ -f src/test/java/todo/RepositoryTests.java ]]; then
    java -cp build/classes:build/test-classes todo.RepositoryTests
fi
