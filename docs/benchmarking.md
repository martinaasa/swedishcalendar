# Choosing a working-day strategy

Run the comparison from the repository root on Linux with Bash, Python 3 and JDK 25 on `PATH`.

```sh
benchmarks/run.sh
```

The wrapper resolves JMH 1.37 from [the isolated POM](../benchmarks/pom.xml). The script compiles production sources separately with `--release 25`, then compiles the harness on the class path with annotation processing enabled. Neither JMH nor the experiment's indexes are part of the library. An offline run can set `JMH_CP` to an absolute class path produced by the same Maven dependency goal.

## What the comparison covers

Four experiments and the production API apply the library's working-day policy between 1 January 2000 inclusive and 1 January 2100 exclusive. Using one shared rule oracle isolates data structure costs. The comparison cannot establish historical correctness.

| Strategy | Query implementation | Extra index payload per calendar |
| --- | --- | ---: |
| API | Use the public calendar methods including range construction and conversion to and from day indices | 0 B |
| DIRECT | Construct a date and call `WORKING_DAYS.includes` or its customised counterpart for each day examined | 0 B |
| ANNUAL | Precompute one boolean array per year. Count slices of the relevant arrays | 36,525 B |
| BITS | Use `BitSet`, step between set bits and count using the cardinality of a copy of the range | 4,568 B |
| PREFIX | Store a cumulative `int` per day plus a sentinel. Subtract two totals for counts and binary search for offsets | 146,104 B |

Payload counts array elements, assuming one byte per boolean, and the allocated word capacity for bits. It excludes object headers, alignment, references and shared calendar objects. Temporary allocations are measured separately.

The [equivalence check](../benchmarks/src/measurement/CalendarBenchmark.java) runs before JMH. A mismatch fails the command. It compares all 36,525 dates in both the base and customised calendars, every annual total, all timed range counts and ordered lists, the cold count and both directions of both offsets against the library API. The precomputation methods are private experiments valid only within this window.

- Classification uses a moving cursor with stride 37 across the century. A second trial uses four threads with private cursors reading a single shared instance.
- Count and enumeration start on 1 January 2000 and cover a day, seven days, January, a leap year, ten years or a century. The one-day window is a Saturday holiday and enumerates no entries. Enumeration returns an immutable list of dates.
- The annual query computes a checksum over 100 individual calendar-year counts. Arithmetic skips the start at 1 January 2050 and moves one or 10,000 working days in either direction.
- Warm trials reuse prepared indexes. The cold count builds a fresh strategy and counts the century each time. This isolates first-use cost with an already running JVM.
- Customisation explicitly includes 1 January 2000 and excludes 3 January 2000. It returns a fresh strategy including any full index rebuild. Incremental updates and index sharing between calendar variants are outside this comparison.

## Measurement protocol

| Command | JMH forks per case | Warm-up | Measurement |
| --- | ---: | --- | --- |
| `benchmarks/run.sh` | 2 | 3 × 500 ms | 5 × 500 ms |
| `benchmarks/run.sh --ci` | 1 | 2 × 100 ms | 3 × 100 ms |
| `benchmarks/run.sh --local` | 0, two separate JVM launches for the entire suite | 2 × 100 ms | 3 × 100 ms |

Each trial measures average time and throughput separately with G1 and `-Xms256m -Xmx512m`. The GC profiler supplies normalised allocation during average-time trials. JMH 1.37 can issue a warning on JDK 25 for its own use of `sun.misc.Unsafe`. Keep that dependency isolated.

Each invocation prints a unique directory under `benchmarks/target/`. Keep its `environment.txt`, `equivalence.txt`, `run-*.log`, raw `results-*.json` and `summary.csv` together. The environment file records source hashes as well as the Git revision so uncommitted experiments are identifiable. Recompute the table with `python3 benchmarks/summary.py benchmarks/target/run.EXAMPLE/results-*.json`, replacing the directory with the one printed. The summary converts microseconds into nanoseconds and operations per microsecond into operations per second. It takes the median of run scores when there are two launches. Inspect the raw distributions before acting on small differences.

## Exploratory run on 15 December 2026

The [complete scores](../benchmarks/results/summary.csv) come from `benchmarks/run.sh --local` on an Ubuntu 26.04 x86-64 host with a Ryzen 7 3700X, 16 logical processors, about 30 GiB of RAM and Ubuntu OpenJDK 25.0.5.1+2. Maven 3.9.12 resolved the isolated POM from a local cache. The [input hashes](../benchmarks/results/inputs.sha256) identify the exact working-tree sources and harness used during development. The raw files were generated locally in `benchmarks/target/run.0kStvaYY/`. [Checksums](../benchmarks/results/outputs.sha256) identify the original JSON files. Generated directories are ignored by Git.

Equivalence passed for all five implementations before timing. Each of the two JVM launches measured 105 configurations in two modes. This session could not open sockets for JMH's fork controller. Cases within a launch therefore share compiler history. Concurrent development activity and short iterations also contribute noise. Use these results for broad comparisons and repeat with the default forked settings on a quiet host before drawing close performance distinctions.

The harness supplies integer day positions to the strategies. Each indexed variant that operates on these integers directly saves conversion work. The production variant pays for date and range construction. The results describe these workloads, including harness costs. They do not predict the exact latency of an application that already holds date objects.

| Measurement | DIRECT | ANNUAL | BITS | PREFIX | API |
| --- | ---: | ---: | ---: | ---: | ---: |
| Single-thread classification, ns/op | 168 | 22.7 | 5.12 | 5.26 | 161 |
| Four-thread classification, million ops/s | 23.6 | 162 | 664 | 765 | 26.1 |
| Add 10,000 working days, µs/op | 2,094 | 342 | 54.6 | 0.032 | 209 |
| Subtract 10,000 working days, µs/op | 2,144 | 357 | 45.8 | 0.033 | 135 |
| Warm century count, µs/op | 4,426 | 18.0 | 1.11 | 0.0043 | 5,106 |
| Cold century count, ms/op | 5.54 | 5.45 | 5.42 | 5.44 | 4.92 |
| Cold century count allocation, MB/op | 2.27 | 2.31 | 2.28 | 2.42 | 2.27 |
| Century enumeration, ms/op | 5.79 | 1.43 | 0.589 | 0.654 | 5.78 |
| Customisation, µs/op | 0.086 | 5,318 | 5,209 | 5,959 | 0.083 |

## Decision

Keep direct rule evaluation for individual dates and range traversal. For long offsets, skip complete calendar years using a computed count of weekdays, distinct closures and effective overrides. This cut observed latency for 10,000-day offsets by roughly an order of magnitude relative to direct scanning. It adds no retained day index. The cost of the same approach on a one-day forward move was comparable to direct scanning, around 0.28 µs in both cases.

Repeated long counts are a clear weakness of direct traversal. Prefix sums make warm counts and large offsets cheap. A bit set is compact and particularly effective for enumeration. Both trade setup cost and retained storage for speed on repeated queries over a fixed window. The public API has no fixed working window or assumed reuse pattern. Building a new century index on every customisation took over 5 ms here, while making two overrides in the API took less than 0.1 µs. Revisit indexing if real workloads repeatedly query the same long spans and can amortise construction.

## Forked check on 15 December 2026

A subsequent `benchmarks/run.sh --ci` in a normal terminal completed all
210 trials. The [forked results](../benchmarks/results/forked.csv) use the
same host, JDK, heap, GC and [source hashes](../benchmarks/results/inputs.sha256)
as the exploratory run. The temporary source export had no Git metadata.
The input manifest and the JAR digest tie it to the verified build.
See [raw JSON digest](../benchmarks/results/forked.sha256) for
`benchmarks/target/run.xskDUCGw/results-1.json`. Its neighbouring log records
JVM flags, the five equivalence checks and all measured iterations.

The API averaged 203 µs forwards and 150 µs backwards at 10,000 working
days, compared with 2,126 µs and 2,030 µs for direct scanning. Four threads
classified 28.7 million dates per second through the API. A cold century
count cost 5.21 ms and allocated about 2.27 MB. The prefix strategy took
5.37 ms and 2.42 MB cold, then 1.48 ns for the specific warm count.
That warm case reads two precomputed totals for a fixed span. It is
especially sensitive to compiler optimisation. Customising the calendar
took about 100 ns through the API and 7.55 ms when rebuilding a prefix index.
These short forked measurements support the same design choice. They
are unsuitable for establishing small differences between close scores.
