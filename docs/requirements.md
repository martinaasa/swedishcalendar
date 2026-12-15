# Engineering and acceptance requirements

## Runtime

Use only standard Java and java.time. No runtime dependencies, configuration, network, external data, default locale, clock or zone assumptions. No production date tables, frameworks, reflection, Lombok or mutable global state. Calculate from rules. Keep public objects immutable and thread-safe. Avoid unbounded caches and linear iteration over impossible offsets. Keep internal details private. Exclude scheduling, payroll, collective agreements, time zones, international calendars and organisation-specific policies.

## Verification

- Use JUnit Jupiter and jqwik. Keep independent fixtures with provenance under src/test/resources/reference-data/. Cover full representative years, the 2004–05 transition, leap years including 2000 and 2100, movable feasts, collisions and both supported boundaries. Independently derive fixtures without calling production code. Investigate discrepancies against primary sources.
- Exercise every date from 1990 through 2199. Check classification, navigation minimality, idempotence of nextOrSame, count versus enumeration, adjacent partitions, ordinal/list consistency and inverse arithmetic from included dates. Separate mathematical properties from independent evidence.
- Test every public contract, all four interval forms, empty selections, nulls, invalid arguments, Long.MIN_VALUE and MAX_VALUE, concurrent reads, defensive copies, conflicting overrides in both orders, language variants and adjuster parity. Vary system locale and zone. Capture random seeds and reproduce failures.
- Require JaCoCo line and branch coverage of 100% for calendar logic and at least 95% each overall. PIT mutation score at least 95% for calendar logic. Investigate survivors and justify equivalent mutants. No cosmetic tests or silent exclusions. Require full meaningful public Javadoc and zero compiler or Javadoc warnings.
- Prefer Spotless, SpotBugs, Error Prone, Maven Enforcer and japicmp. Enforce zero production dependencies. Check API compatibility after the first release. Document local commands for every CI gate.
- Build the same commit twice in clean isolated directories with the same pinned toolchain and reproducible timestamps. Compare unsigned binary JAR bytes and SHA-256 automatically in CI. Investigate differences before release.

## Benchmarking

Use isolated JMH tooling. Verify identical results first. Compare direct computation, yearly precomputation, BitSet and prefix sums. Measure classification, yearly queries, arithmetic in both directions, range counts, enumeration and customisation. Include day, week, month, year, decade and century periods, small and large offsets, concurrent access and relevant cold/warm states. Report throughput, latency, allocation and memory with environment, JVM flags, forks, warm-up and measurement settings. Document trade-offs and retain the simplest justified production strategy.

## Evidence

Generate reproducible metrics for DEVELOPMENT.md where practical. Include revision, environment, commands, production and test lines, test and property execution counts, distinct dates by evidence type, coverage, mutation score, JAR bytes, dependency count, benchmark comparisons, independent findings, defects and limitations. Avoid double counting. Record human decisions and actual agent responsibilities. Label unavailable results explicitly. Keep review summaries concise and omit private conversations.
