# Public API contract

All types live in swedishcalendar. Classes are final with no public constructors. Signatures below use d for LocalDate, r for DateRange, n for long offsets or ordinals and k for int list sizes. Expand grouped names into separate methods. Return immutable collections, chronological unique dates, enum sets in declaration order and lazy ordered Stream<LocalDate> results. Never return null.

## SwedishCalendar (static)

- BusinessCalendar constants WORKING_DAYS, BANKING_DAYS, HOLIDAY_FREE_WEEKDAYS and LocalDate constants MIN_DATE, MAX_DATE.
- boolean isWeekend(d), isPublicHoliday(d), isNamedHoliday(d), isHolidayEve(d), isObservance(d), isWorkingDay(d), isBankingDay(d). Last two delegate to the predefined calendars.
- DateInfo getDateInfo(d). Set<SwedishPublicHoliday> getNamedHolidays(d), Set<SwedishHolidayEve> getHolidayEves(d), Set<SwedishObservance> getObservances(d).
- For each of publicHolidays, namedHolidays, holidayEves, observances and weekendDays provide List<LocalDate> name(r), long countName(r) and Stream<LocalDate> streamName(r), e.g. countPublicHolidays and streamPublicHolidays. Count dates once regardless of overlapping rules.

## DateInfo and enums

DateInfo has a package-private constructor and immutable value semantics. Expose date(), dayOfWeek(), namedHolidays(), holidayEves(), observances() and the first five classification methods above without arguments. Keep all factual classifications independent of overrides.

Use the three enums and constants in calendar-rules.md. Each provides String getDisplayName(Locale) using the language only. All sv locales use Swedish and all en locales use British English. Reject other languages including ROOT. Provide getDate(Year) and getDate(int) on each enum. SwedishPublicHoliday returns Optional<LocalDate>, empty only for historically inapplicable names. Eves and observances return LocalDate.

## DateRange

Static factories closed(a,b), closedOpen(a,b), openClosed(a,b), open(a,b) with LocalDate boundaries correspond to [a,b], [a,b), (a,b], (a,b). Validate both supplied dates and reject a > b before normalising. Equal endpoints give a singleton only for closed. Other cases with no included dates are empty. Never overflow at either limit.

Support ofYear(Year), ofYear(int), ofMonth(YearMonth), ofMonth(int year, int month) for full periods. Expose boolean contains(d), boolean isEmpty(), long lengthInDays(), Stream<LocalDate> stream(). Equality and hashing depend on the dates represented. All empty ranges compare equal. Provide a readable toString().

## BusinessCalendar

- boolean includes(d). LocalDate next(d), previous(d) search strictly. nextOrSame(d), previousOrSame(d) allow the input.
- LocalDate plusDays(d,n), minusDays(d,n) skip the start for non-zero offsets. Negative offsets reverse direction. Zero always returns the input, even on a holiday. Handle extreme offsets promptly.
- LocalDate nthDayOnOrAfter(d,n), nthDayOnOrBefore(d,n) use one-based ordinals and include eligible starts.
- List<LocalDate> nextDays(d,k), previousDays(d,k) exclude the start. daysOnOrAfter(d,k), daysOnOrBefore(d,k) include eligible starts. Select the nearest k qualifying dates in the requested direction and return them chronologically, including backward selections. Zero gives an empty list. Fail if fewer than k exist within bounds.
- long count(r), List<LocalDate> dates(r), Stream<LocalDate> stream(r), Optional<LocalDate> first(r), last(r). Empty selections give zero, empty collections or streams and empty optionals respectively.
- BusinessCalendar including and excluding each accept LocalDate... or Collection<LocalDate>. Copy inputs, permit duplicate identical overrides and retain redundant explicit decisions. Reject opposite explicit decisions in either order, even when the first agreed with the base. Validate atomically and list all conflicts chronologically. Preserve the original calendar and date facts. No reset or custom predicates.
- TemporalAdjuster next(), nextOrSame(), previous(), previousOrSame(), plusDays(n), minusDays(n) delegate to the same calculations. Verify LocalDate.with(adjuster) parity.

## Exceptions

NullPointerException for null inputs or elements. IllegalArgumentException for reversed bounds, conflicts, non-positive ordinals, negative list sizes and unsupported languages. DateTimeException for unsupported dates or unattainable results. ArithmeticException for numeric overflow. Validate before iterating or allocating large lists.

## Acceptance examples

Use static imports from swedishcalendar.SwedishCalendar. For d = 2026-12-15, WORKING_DAYS.daysOnOrAfter(d,10) ends on 30 December. nextDays(d,10) ends on 4 January 2027. Verify nthDayOnOrAfter and plusDays agree with the respective last dates. For 2008-05-01 retain MAY_DAY and ASCENSION_DAY but count one date. For an ordinary Sunday return an empty named set and true from isPublicHoliday.
