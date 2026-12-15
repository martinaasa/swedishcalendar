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
            grep -q '^  <version>0.1.0-SNAPSHOT</version>$' pom.xml
            sed -i 's|^  <version>0.1.0-SNAPSHOT</version>$|  <version>1.0.0</version>|' pom.xml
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
    test ! -e target/candidate
    cp -R "$temp/a/target/staging" target/candidate
fi
