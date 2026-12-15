# Development evidence

The [brief](AGENTS.md), [goal](GOAL.md), [engineering requirements](docs/requirements.md),
[calendar rules](docs/calendar-rules.md) and [API contract](docs/api-design.md)
governed the development of 1.0.0. Martin Aasa chose Java 25, the supported dates, public
contracts, MIT licence, release coordinates and quality thresholds. Codex
implemented the library and automated checks. The [release record](docs/releasing.md#release-100)
covers the tagged build, signing and manual submission.

## Measurement record, 15 December 2026

The implementation starts from `de43669`. Commit `39c041c` introduced the
library, tests, consumers and benchmarks. The GitHub project is
[martinaasa/swedishcalendar](https://github.com/martinaasa/swedishcalendar).
Repository links follow the confirmed origin. The Maven artifactId remains
`swedish-calendar`. Updating the POM links changed the JAR digest because
Maven embeds the POM. Use the revision file in each reproduction
directory for the precise revision of that run. Recompute counts with
`python3 scripts/metrics.py` after verification. Physical Java lines include
comments and blanks. Generated files, Python and the JMH harness are separate.

| Item | Observed value |
| --- | --- |
| Host | Ubuntu 26.04.1 x86-64, Ryzen 7 3700X, 16 logical processors, 30 GiB RAM |
| Toolchain | OpenJDK 25.0.5.1+2, Maven 3.9.12 via Wrapper 3.3.4, Kotlin 2.3.0 |
| Java source | 10 production files, 1,381 lines. 7 test files, 824 lines |
| Surefire | 27 Jupiter tests and 1 jqwik property, 0 failures, errors or skips |
| Property | 500 generated checks, seed 199020052100. These belong to one test |
| Independent fixtures | 77,066 fully classified dates and 7,799 additional Easter dates |
| Navigation invariants | 76,701 dates on three standard calendars, all within the fixture interval |
| JaCoCo 0.8.14 | 283/283 lines, 144/144 branches across all production logic |
| Maven PIT 1.20.3 | 251/262 killed (95.80%), 11 survivors, zero uncovered or unresolved |
| PIT 1.20.3, isolated Gregor engine | 254/262 killed (96.95%), eight reviewed survivors, zero unresolved |
| 0.1.0-SNAPSHOT JAR | 24,831 bytes, SHA-256 `0c253589561a2ae86a7d211dbda0bb5a68c0c1d24728e6d5ab0534d8cb046ee2` |
| 1.0.0 release JAR | 24,800 bytes, SHA-256 `502546660c57b14a8418ddcca62934c19470c6d4bbf8949530e716e3d8683739` |
| Production dependencies | 0 in the POM, only java.base required by the binary |

See [testing](docs/testing.md) for reproduction commands and report paths,
[benchmarking](docs/benchmarking.md) for latency, allocation and throughput,
and [release preparation](docs/releasing.md) for the unsigned bundle.
Two exploratory JVM launches and a forked JMH run verified equivalent
inputs before timing. The API took about 203 µs in the forked run to advance 10,000 working
days versus 2,126 µs for direct scanning. Prefix indexes were fastest for
repeated long counts at a cost of construction and retained memory.
[Decisions](docs/decisions/0001-domain-and-selection.md) record the choice.

## Review and limitations

- The evidence agent independently derived and tested fixtures, checked the
  law, reviewed API and implementation and prepared five CI workflows. The
  2005 amendment commenced on 1 April. No rule mismatch was found. A medium-severity
  limitation in the [banking evidence](docs/sources.md) concerns
  continuous historical operation, especially before 2008.
- The facts agent implemented annual rules, localised enums, date facts
  and their focused tests. It reviewed range and business code and ran the
  default PIT Gregor mutators with standard interceptors in isolated JVMs.
  A medium test gap exposed by mutation testing concerned a 366-day leap
  year with every date included. A dedicated regression now kills the
  boundary mutant.
- Three surviving candidate predicates in AnnualRule only force extra exact
  comparisons. Three direction boundaries cannot differ when the sign is
  always +1 or −1. Division and multiplication by that sign agree for the
  bounded day difference. Changing addition to subtraction in DateRange's
  hash changes hash values while preserving the equality contract. All
  eight remain in the denominator. No exclusions were added.
- The Maven profile also reports three null-return mutations in the fixed,
  weekday and Easter rule factories (AnnualRule lines 16, 22 and 28). They
  are genuine changes. The enums retain the rules built during class
  initialisation. Running each mutation in a fresh JVM before the enum
  constants initialise makes the Christmas acceptance test fail for all
  three. They count as survivors in the official Maven result. PIT's own
  probe count is 283/284 lines. The line and branch gate uses JaCoCo's
  independent counters.
- The benchmark agent implemented and measured the four alternatives
  and the API, cross-checked long offsets and reviewed trade-offs.
  The coordinating agent implemented ranges, business calendars, build,
  packaging, release workflow, consumer examples, navigation, property and
  acceptance checks, and reconciled the reviews. No open high or critical
  defects were identified.
- An initial JPMS build failure was fixed with [build-only ASM](docs/decisions/0002-build-and-releases.md).
  Strict javac, Kotlin compilation and Javadoc passed. The JVM reports
  native-access and deprecated Unsafe warnings from Kotlin tooling and an
  Unsafe warning from JMH. No such dependency is shipped in the library.
- The restricted sandbox disallows loopback sockets. The first standard
  Maven PIT run used a separate terminal. A subsequent run with authorised
  socket access checked the 1.0.0 export directly. SHA-256 verification covered the POM, wrapper, sources, tests,
  fixtures, benchmark inputs and mutation checker. Compiled production
  and test classes matched the candidate byte for byte. The module
  descriptor carries the release version. The extra isolated PIT run
  helps diagnose survivors and does not increase the official score.
- A separate run against the 1.0.0 JAR expanded the independent annual
  generator over all 2,925,592 supported dates. Every classification
  matched. This is supplementary calculation evidence, including dates
  already counted above. It cannot verify future laws or historical
  settlement operations.
- The local checks do not establish hosted CI status, namespace control,
  signing or publication. There is no earlier release for a binary
  compatibility diff. Reviewers found no outstanding critical or high
  issues. Independent human review is still absent.
