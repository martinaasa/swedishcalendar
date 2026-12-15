#!/usr/bin/env bash
# Inspect a clean Maven build, generate documentation and run the README examples.
set -euo pipefail
cd "$(dirname "$0")/.."
version=$(python3 -c 'import xml.etree.ElementTree as ET; print(ET.parse("pom.xml").findtext("{*}version"))')
binary="target/swedish-calendar-$version.jar"
jar --describe-module --file "$binary" | tee target/module.txt
grep -Fx "exports swedishcalendar" target/module.txt
test "$(grep -c ^exports target/module.txt)" -eq 1
test "$(jdeps --print-module-deps "$binary")" = java.base
test -z "$(jdeps --jdk-internals "$binary")"
javadoc -quiet -Xdoclint:all -Werror -notimestamp -encoding UTF-8 -d target/apidocs \
    src/main/java/module-info.java src/main/java/swedishcalendar/*.java
mkdir -p target/consumer
python3 - <<'PY'
from pathlib import Path
import re
readme = Path("README.md").read_text()
for lang, name in (("java", "Example.java"), ("kotlin", "Example.kt")):
    code, = [s for s in re.findall(r"^`{3}" + lang + r"\n(.*?)^`{3}", readme, re.M | re.S)
             if 'main(' in s]
    Path("target/consumer", name).write_text(code)
PY
out=target/consumer
echo 'module consumer { requires swedishcalendar; }' > "$out/module-info.java"
javac --release 25 -Xlint:all -Werror -cp "$binary" -d "$out/plain" "$out/Example.java"
java -ea -cp "$binary:$out/plain" example.Example
javac --release 25 -Xlint:all -Werror --module-path "$binary" -d "$out/modular" "$out/"*.java
java -ea --module-path "$binary:$out/modular" -m consumer/example.Example
./mvnw -B -ntp -f examples/kotlin/pom.xml \
    org.apache.maven.plugins:maven-dependency-plugin:3.8.1:build-classpath \
    -Dmdep.outputFile="$PWD/$out/compiler"
compiler=$(cat "$out/compiler")
stdlib=$(tr : '\n' <<< "$compiler" | grep '/kotlin-stdlib-[0-9].*jar$')
java -cp "$compiler" org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
    -Werror -no-stdlib -no-reflect -jvm-target 25 -cp "$stdlib:$binary" \
    -d "$out/kotlin" "$out/Example.kt"
java -cp "$out/kotlin:$stdlib:$binary" ExampleKt
echo "Java class path, JPMS and Kotlin passed"
python3 scripts/package.py
