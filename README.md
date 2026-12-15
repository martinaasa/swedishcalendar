# Swedish Calendar

[![Maven Central](https://img.shields.io/maven-central/v/se.martinaasa/swedish-calendar)](https://central.sonatype.com/artifact/se.martinaasa/swedish-calendar)
[![Java 25+](https://img.shields.io/badge/Java-25%2B-orange)](#installation)
[![MIT licence](https://img.shields.io/badge/License-MIT-green)](LICENSE)
[![Build and verify](https://github.com/martinaasa/swedishcalendar/actions/workflows/build.yml/badge.svg?branch=main)](https://github.com/martinaasa/swedishcalendar/actions/workflows/build.yml?query=branch%3Amain)

Find Swedish holidays, count working days and adjust ISO dates on Java 25.
The library is immutable and thread-safe and uses only `java.base`. It needs
no network, data files, time zone or default locale.

## Installation

[Swedish Calendar 1.0.0](https://github.com/martinaasa/swedishcalendar/releases/tag/v1.0.0)
is the first stable release. It requires Java 25 and has no runtime dependencies
outside the JDK. For JPMS add `requires swedishcalendar;` to your module.

Use the following coordinates with Maven Central. If your build cannot yet
resolve 1.0.0, download the [binary JAR](https://github.com/martinaasa/swedishcalendar/releases/download/v1.0.0/swedish-calendar-1.0.0.jar)
and add it to your class path or module path. Check its SHA-256 against the
[release record](docs/releasing.md#release-100).

Maven

```xml
<dependency>
  <groupId>se.martinaasa</groupId>
  <artifactId>swedish-calendar</artifactId>
  <version>1.0.0</version>
</dependency>
```

Gradle Kotlin DSL

```kotlin
implementation("se.martinaasa:swedish-calendar:1.0.0")
```

## Count from a date in Java

The tenth working day including 15 December 2026 is 30 December.
Starting strictly afterwards moves the answer into January.

```java
package example;

import static swedishcalendar.SwedishCalendar.*;
import java.time.LocalDate;
import swedishcalendar.DateRange;

public final class Example {
    public static void main(String[] args) {
        LocalDate d = LocalDate.of(2026, 12, 15);
        assert WORKING_DAYS.nthDayOnOrAfter(d, 10).equals(LocalDate.of(2026, 12, 30));
        assert d.with(WORKING_DAYS.plusDays(10)).equals(LocalDate.of(2027, 1, 4));
        assert countPublicHolidays(DateRange.ofMonth(2026, 12)) == 6;
        LocalDate start = LocalDate.of(2026, 12, 3);
        LocalDate adjusted = WORKING_DAYS.nextOrSame(start.plusWeeks(3));
        assert adjusted.equals(LocalDate.of(2026, 12, 28));
    }
}
```

## Inspect coinciding holidays in Kotlin

```kotlin
import java.time.LocalDate
import java.util.Locale
import swedishcalendar.SwedishCalendar

fun main() {
    val date = LocalDate.of(2008, 5, 1)
    val holidays = SwedishCalendar.getNamedHolidays(date)
    val names = holidays.map { it.getDisplayName(Locale.forLanguageTag("sv-SE")) }
    check(names == listOf("Första maj", "Kristi himmelsfärdsdag"))
    val extra = SwedishCalendar.WORKING_DAYS.including(date)
    check(extra.includes(date) && SwedishCalendar.isPublicHoliday(date))
}
```

## Which dates count?

- Every Sunday is a public holiday. Ordinary Saturdays are weekend days.
  Unnamed Sundays have an empty set of names. A date with two names counts once.
- `HOLIDAY_FREE_WEEKDAYS` excludes weekends and public holidays.
  `WORKING_DAYS` also excludes Midsummer Eve, Christmas Eve and New Year's Eve.
  This convention leaves ordinary bridge days eligible.
- `BANKING_DAYS` follows a separate RIX-RTGS definition with the same current
  exclusions. Historical operation, especially before 2008, is incompletely
  documented. Check settlement, cut-offs and exceptional closures separately.
- `including` and `excluding` return derived calendars. An opposite decision
  conflicts even if the earlier one agreed with the original calendar.
  Overrides leave the date's facts intact.

The supported interval is **1 January 1990 through 31 December 9999**.
Whit Monday applied through 2004 and National Day applies from 2005.
Future dates project current rules. See the [primary sources and historical
limits](docs/sources.md), including [Lag (1989:253) om allmänna helgdagar](https://www.riksdagen.se/sv/dokument-och-lagar/dokument/svensk-forfattningssamling/lag-1989253-om-allmanna-helgdagar_sfs-1989-253/).

`DateRange` supports open, closed and half-open bounds. Lists are immutable
and chronological even for backward searches. Use streams for large intervals.
Offsets skip the start except for zero, which always keeps it. Ordinals start
at one and include an eligible start. An impossible selection or unsupported
date raises `DateTimeException`. The magnitude of `Long.MIN_VALUE` overflows
and raises `ArithmeticException`. Names use the locale language, Swedish
(`sv`) or British English (`en`). Other languages and the root locale are rejected.

## Example of a statutory time limit

Suppose a three-week period starts on 3 December 2026 and
[2 § lag (1930:173) om beräkning av lagstadgad tid](https://www.riksdagen.se/sv/dokument-och-lagar/dokument/svensk-forfattningssamling/lag-1930173-om-berakning-av-lagstadgad-tid_sfs-1930-173/)
applies. Three calendar weeks end on Christmas Eve, 24 December.
The Java example uses `WORKING_DAYS.nextOrSame(start.plusWeeks(3))`.

| Unadjusted date in December 2026 | Reason | Result |
| --- | --- | --- |
| Thursday 24 | Christmas Eve | Monday 28 |
| Friday 25 | Public holiday | Monday 28 |
| Saturday 26 | Saturday and Boxing Day | Monday 28 |
| Monday 28 | Eligible weekday | Monday 28 |

For an ordinary Saturday, 19 December, the result is Monday 21 December.
The caller must establish the start, applicable version of the law, exceptions
(including certain detention proceedings) and any special rules. This example
cannot establish a legal deadline. Employment agreements, payroll, scheduling
and time zones are outside the library's scope.

## Documentation and development

Download the [1.0.0 Javadoc archive](https://github.com/martinaasa/swedishcalendar/releases/download/v1.0.0/swedish-calendar-1.0.0-javadoc.jar),
extract it and open `index.html`. For a development build, run
`./mvnw clean verify` followed by `bash scripts/verify.sh` and open
`target/apidocs/index.html`. See the [changelog](CHANGELOG.md), [testing](docs/testing.md),
[benchmarking](docs/benchmarking.md), [development evidence](DEVELOPMENT.md)
and [contributing](CONTRIBUTING.md).

Martin Aasa defined the brief. OpenAI Codex agents wrote and reviewed code,
tests, source notes and build tooling. The [development record](DEVELOPMENT.md)
distinguishes automated checks, agent reviews and outstanding human decisions.

[MIT licence](LICENSE) © 2026 Martin Aasa
