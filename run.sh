#!/usr/bin/env bash
# Run CollabHub (builds first if the jar is missing). Requires Java 11+.
set -e
cd "$(dirname "$0")"
if [ ! -f CollabHub.jar ]; then
  ./build.sh
fi
exec java -jar CollabHub.jar "$@"
