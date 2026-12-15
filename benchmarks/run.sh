#!/usr/bin/env bash
# Run from any directory. The private project supplies only JMH dependencies.
set -euo pipefail
cd "$(dirname "$0")/.."
runs=1
case "${1:-}" in
    --local) runs=2; options=(-f 0 -wi 2 -i 3 -w 100ms -r 100ms) ;;
    --ci) options=(-f 1 -wi 2 -i 3 -w 100ms -r 100ms) ;;
    '') options=(-f 2 -wi 3 -i 5 -w 500ms -r 500ms) ;;
    *) echo "Use $0 [--ci|--local]" >&2; exit 2 ;;
esac
mkdir -p benchmarks/target
out=$(mktemp -d "$PWD/benchmarks/target/run.XXXXXXXX")
echo "Evidence directory: $out"
if [[ -z "${JMH_CP:-}" ]]; then
    ./mvnw -B -ntp -f benchmarks/pom.xml \
        org.apache.maven.plugins:maven-dependency-plugin:3.8.1:build-classpath \
        -Dmdep.outputFile="$out/classpath"
    JMH_CP=$(cat "$out/classpath")
fi
flags=(-Xms256m -Xmx512m -XX:+UseG1GC)
{
    git rev-parse HEAD || echo "No revision available"
    git status --short -- src/main/java benchmarks || true
    sha256sum src/main/java/{module-info.java,swedishcalendar/*.java} benchmarks/{run.sh,summary.py,pom.xml,src/measurement/*.java}
    uname -smr
    grep -m1 'model name' /proc/cpuinfo
    grep MemTotal /proc/meminfo
    nproc
    java -version
    echo "${flags[*]} ${options[*]} runs=$runs"
} > "$out/environment.txt" 2>&1
javac -Werror --release 25 -d "$out/library" src/main/java/{module-info.java,swedishcalendar/*.java}
javac -Werror --release 25 -proc:full -cp "$out/library:$JMH_CP" \
    -d "$out/harness" benchmarks/src/measurement/*.java
run=(java "${flags[@]}" -cp "$out/harness:$out/library:$JMH_CP")
"${run[@]}" measurement.CalendarBenchmark | tee "$out/equivalence.txt"
for ((i = 1; i <= runs; i++)); do
    "${run[@]}" org.openjdk.jmh.Main 'measurement.CalendarBenchmark.*' -foe true \
        -prof gc -rf json -rff "$out/results-$i.json" "${options[@]}" > "$out/run-$i.log" 2>&1 || {
        tail -n 50 "$out/run-$i.log" >&2
        exit 1
    }
done
python3 benchmarks/summary.py "$out"/results-*.json | tee "$out/summary.csv"
