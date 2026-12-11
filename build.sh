#!/usr/bin/env bash
# Build CollabHub (requires JDK 11+). Produces CollabHub.jar
set -e
cd "$(dirname "$0")"
rm -rf out
mkdir -p out
find src -name '*.java' > sources.txt
javac -encoding UTF-8 -d out @sources.txt
# Locate the jar tool (some installs only symlink java/javac onto PATH)
JAR_BIN="$(command -v jar || true)"
if [ -z "$JAR_BIN" ]; then
  JAVAC_REAL="$(readlink -f "$(command -v javac)")"
  JAR_BIN="$(dirname "$JAVAC_REAL")/jar"
fi
"$JAR_BIN" cfe CollabHub.jar collabhub.Main -C out collabhub
echo "Built CollabHub.jar — run it with: java -jar CollabHub.jar"
