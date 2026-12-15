# Testing and inspection

Use a complete OpenJDK 25 installation, Git, Bash, Python 3.10 or later,
GNU core utilities and tar, unzip, and curl or wget. Set `JAVA_HOME` for
this shell only if needed. Maven Central access is needed on first use.
PIT and forked JMH use loopback sockets.

In a restricted workspace, run `./mvnw -o clean verify` once the wrapper
and dependencies are cached in `~/.m2`. If anything is missing, request
network access for the same command without `-o`. Each extra profile or
separate POM may need its own initial download. If socket creation fails
with `Operation not permitted`, request permission to run the affected
PIT or JMH command outside the sandbox. Offline mode still needs loopback
for those checks. If the sandbox mounts `.git` read-only, request write
access for the specific authorised Git operation. Leave file modes intact.

Each CI job that uses Maven first runs `bash scripts/bootstrap-maven.sh`.
If the distribution download fails, the wrapper retries after 5, 15 and
30 seconds. Each download must match the pinned SHA-256 digest. The
retry loop covers only `./mvnw --version`.

From the project root on Linux, run these steps. Save reports before another
`clean`. The two profiles can also run together.

```sh
./mvnw clean verify
./mvnw -B verify -Pquality
bash scripts/verify.sh
python3 scripts/metrics.py
bash scripts/reproduce.sh
bash scripts/mutation.sh
bash benchmarks/run.sh --ci
```

- The default build compiles at release 25 with lint and warnings as errors.
  Surefire runs JUnit Jupiter and jqwik. JaCoCo requires zero missed lines
  and branches across the library. See `target/surefire-reports/` and
  `target/site/jacoco/index.html`. The quality profile adds dependency
  enforcement, Spotless whitespace checks and SpotBugs at low threshold
  and maximum effort. See `target/spotbugsXml.xml`.
- The verification script checks the module, dependency graph and
  archive contents, generates [Javadoc](../target/apidocs/index.html) with
  warnings as errors and extracts the complete Java and Kotlin programs
  from the README. It runs Java with assertions enabled both on the class
  path and as a separate module. The Kotlin compiler has a separate POM.
- The reproduction script exports HEAD twice. Commit changes before using it.
  `target/reproduction.*/` contains both logs, revision and SHA-256 files.
- PIT uses its default mutators on all production classes. Inspect
  `target/pit-reports/index.html` and `mutations.xml`. The Python check
  uses the exact killed fraction, requires at least 95% and fails for
  errors, timeouts or missing coverage. Investigate every survivor.
  The shared mutation script gives PIT a
  fixed 15 seconds above the scaled test duration because a mutant can
  bypass the weekday filter and repeat the Easter calculation on every
  date. The tests and score check run once. For a cached offline run use
  `MAVEN_ARGS=-o bash scripts/mutation.sh` with loopback access.
- [Benchmark instructions](benchmarking.md) describe equivalence checks
  and how to repeat the longer measurements.

## Behaviour and evidence

[Reference fixtures](../src/test/resources/reference-data/README.md) cover
independently calculated calendar facts. Regenerate them separately from
the Java implementation. The tests in [the test package](../src/test/java/swedishcalendar/)
serve distinct purposes.

| Test | Evidence |
| --- | --- |
| IndependentCalendarTest | Every day of 1990–2199 and 9999, both enum year overloads, all supported Easter dates |
| AcceptanceTest | Christmas navigation, overlap, ordinary Sunday, three-week deadline |
| FactsTest | Ordered names and immutable sets, language variants, counts, streams, validation |
| NavigationTest | 76,701 dates on three calendars, nearest eligible selections, inverse, partition, list and count laws |
| CalendarPropertiesTest | 500 generated mid-range cases, signed arithmetic with overrides, partitions |
| DateRangeTest | Four bound forms, period lengths, value semantics and validation |
| BusinessCalendarTest | Large offsets, whole leap year overrides, strict and inclusive navigation, conflicts, defensive copies, adjusters, concurrent reads |

The property seed is `199020052100`. Reproduce with
`./mvnw -Dtest=CalendarPropertiesTest test`. Record the original seed and
shrunk failing sample when changing properties. For locale independence run

```sh
TZ=Pacific/Kiritimati JAVA_TOOL_OPTIONS='-Duser.language=tr -Duser.country=TR -Duser.timezone=Pacific/Kiritimati' ./mvnw clean verify
```

GitHub runs build, mutation, benchmark, CodeQL and Pages jobs separately.
Local configuration checks cannot establish whether a hosted scanner,
publication service or branch protection is enabled.

## Interpreting the candidate reports

The standard Maven run killed 251 of 262 mutations (95.80%). It had no
timeouts, errors or uncovered mutants. Keep all 11 survivors in its score.
[Development evidence](../DEVELOPMENT.md) explains why three factory
mutations fail the existing tests in a separate JVM and how the other
eight affect the implementation. For the coverage gate, use the JaCoCo
report. PIT counts its own mutation instrumentation separately.
