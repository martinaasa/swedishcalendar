#!/usr/bin/env bash
# Run from either the checkout or a versioned release export.
set -euo pipefail
cd "$(dirname "$0")/.."

# Removing an early exit can force millions of extra calendar calculations.
# Give shared runners 15 seconds of fixed headroom above PIT's scaled test time.
./mvnw -B clean verify -Pmutation -DtimeoutConstant=15000
python3 scripts/check-mutations.py
