#!/usr/bin/env bash
# Build the same commit from two independent source trees. No checkout changes.
set -euo pipefail
cd "$(dirname "$0")/.."
rev=$(git rev-parse --verify HEAD)
mkdir -p target
temp=$(mktemp -d "$PWD/target/reproduction.XXXXXXXX")
echo "$rev" | tee "$temp/revision"
echo "Evidence in $temp"
for id in a b; do
    mkdir "$temp/$id"
    git archive "$rev" | tar -xf - -C "$temp/$id"
    (
        cd "$temp/$id"
        if [[ ${1:-} == --candidate ]]; then
            python3 - <<'PYTHON' > candidate-version
from pathlib import Path
import re
import xml.etree.ElementTree as ET

pom = Path("pom.xml")
data = pom.read_bytes()
snapshot = ET.fromstring(data).findtext("{*}version", "")
number = r"(?:0|[1-9][0-9]*)"
if not re.fullmatch(rf"{number}\.{number}\.{number}-SNAPSHOT", snapshot):
    raise SystemExit("Expected project version MAJOR.MINOR.PATCH-SNAPSHOT")
version = snapshot.removesuffix("-SNAPSHOT")
# Preserve the original XML formatting and all dependency and plugin versions.
old = f"<version>{snapshot}</version>".encode()
new = f"<version>{version}</version>".encode()
candidate = data.replace(old, new, 1)
if ET.fromstring(candidate).findtext("{*}version") != version:
    raise SystemExit("Could not isolate the project version in pom.xml")
pom.write_bytes(candidate)
print(version)
PYTHON
        fi
        ./mvnw -version
        ./mvnw -B -ntp clean verify -Pquality
        bash scripts/verify.sh
        sha256sum target/swedish-calendar-*.jar > binary.sha256
    ) 2>&1 | tee "$temp/$id.log"
done
cmp "$temp/a/target/"*.jar "$temp/b/target/"*.jar
cmp "$temp/a/binary.sha256" "$temp/b/binary.sha256"
cat "$temp/a/binary.sha256"
if [[ ${1:-} == --candidate ]]; then
    cmp "$temp/a/candidate-version" "$temp/b/candidate-version"
    version=$(cat "$temp/a/candidate-version")
    test -f "$temp/a/target/staging/se/martinaasa/swedish-calendar/$version/swedish-calendar-$version.jar"
    test ! -e target/candidate
    cp -R "$temp/a/target/staging" target/candidate
    echo "$version" > target/candidate-version
fi
