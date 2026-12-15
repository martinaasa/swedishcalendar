#!/usr/bin/env bash
# Retry wrapper startup only. Every download still uses the pinned checksum.
set -euo pipefail
cd "$(dirname "$0")/.."

for delay in 5 15 30; do
    if ./mvnw --version; then
        exit 0
    fi
    echo "Maven startup failed. Retrying in $delay seconds." >&2
    sleep "$delay"
done
./mvnw --version
