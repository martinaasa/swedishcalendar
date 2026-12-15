package swedishcalendar;

import static swedishcalendar.SwedishCalendar.*;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.Year;
import java.time.temporal.TemporalAdjuster;
import java.time.temporal.TemporalAdjusters;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.NavigableMap;
import java.util.Optional;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Stream;

/**
 * An immutable weekday calendar with explicit date overrides. Derived calendars retain
 * every decision, including one which agrees with the original rule. Selections never
 * extend beyond the supported interval. An unattainable date or list causes a
 * {@link DateTimeException}. Offsets whose magnitude cannot be represented as a
 * positive long cause an {@link ArithmeticException}.
 *
 * @see SwedishCalendar#WORKING_DAYS
 * @see SwedishCalendar#BANKING_DAYS
 * @see SwedishCalendar#HOLIDAY_FREE_WEEKDAYS
 */
public final class BusinessCalendar {
    private final boolean excludeEves;
    private final NavigableMap<LocalDate, Boolean> decisions;

    BusinessCalendar(boolean excludeEves) {
        this(excludeEves, Collections.emptyNavigableMap());
    }

    private BusinessCalendar(boolean excludeEves, NavigableMap<LocalDate, Boolean> decisions) {
        this.excludeEves = excludeEves;
        this.decisions = decisions;
    }

    /**
     * Checks eligibility after applying any explicit decision.
     * @param date supported date
     * @return whether the calendar includes the date
     */
    public boolean includes(LocalDate date) {
        Boolean decision = decisions.get(checked(date));
        return decision != null ? decision : base(date);
    }

    private boolean base(LocalDate date) {
        return !isWeekend(date) && !isNamedHoliday(date)
                && !(excludeEves && isNonWorkingEve(date));
    }

    // Subtract distinct weekday closures, then apply only decisions that change the rule.
    private int yearSize(int year) {
        LocalDate first = LocalDate.of(year, 1, 1);
        int size = 52 * 5;
        for (int day = 364; day < first.lengthOfYear(); day++) {
            if (!isWeekend(first.plusDays(day))) {
                size++;
            }
        }
        var closures = new HashSet<LocalDate>();
        for (var holiday : SwedishPublicHoliday.values()) {
            holiday.getDate(year).ifPresent(closures::add);
        }
        if (excludeEves) {
            for (var eve : SwedishHolidayEve.values()) {
                closures.add(eve.getDate(year));
            }
        }
        for (LocalDate date : closures) {
            if (!isWeekend(date) && !base(date)) {
                size--;
            }
        }
        var last = Year.of(year).atDay(first.lengthOfYear());
        for (var entry : decisions.subMap(first, true, last, true).entrySet()) {
            if (entry.getValue() != base(entry.getKey())) {
                size += entry.getValue() ? 1 : -1;
            }
        }
        return size;
    }

    private LocalDate select(LocalDate start, long ordinal, int step, boolean inclusive) {
        checked(start);
        if (ordinal <= 0) {
            throw new IllegalArgumentException("Expected a positive ordinal");
        }
        LocalDate date = inclusive ? start : start.plusDays(step);
        LocalDate limit = step > 0 ? MAX_DATE : MIN_DATE;
        if (ordinal > (limit.toEpochDay() - date.toEpochDay()) * step + 1) {
            throw new DateTimeException("Insufficient calendar days");
        }
        while (true) {
            checked(date);
            if (ordinal > 366 && date.getDayOfYear() == (step > 0 ? 1 : date.lengthOfYear())) {
                ordinal -= yearSize(date.getYear());
                date = date.plusDays((long) step * date.lengthOfYear());
            } else {
                if (includes(date) && --ordinal == 0) {
                    return date;
                }
                date = date.plusDays(step);
            }
        }
    }

    /**
     * Moves strictly forwards.
     * @param date starting date
     * @return the nearest included date after the start
     */
    public LocalDate next(LocalDate date) {
        return select(date, 1, 1, false);
    }

    /**
     * Moves strictly backwards.
     * @param date starting date
     * @return the nearest included date before the start
     */
    public LocalDate previous(LocalDate date) {
        return select(date, 1, -1, false);
    }

    /**
     * Searches forwards including the start.
     * @param date starting date
     * @return the first included date on or after the start
     */
    public LocalDate nextOrSame(LocalDate date) {
        return nthDayOnOrAfter(date, 1);
    }

    /**
     * Searches backwards including the start.
     * @param date starting date
     * @return the last included date on or before the start
     */
    public LocalDate previousOrSame(LocalDate date) {
        return nthDayOnOrBefore(date, 1);
    }

    /**
     * Counts included days strictly after the start, reversing direction for negative offsets.
     * @param date starting date
     * @param days signed offset
     * @return the selected date, or the unchanged start for zero
     */
    public LocalDate plusDays(LocalDate date, long days) {
        checked(date);
        return days == 0 ? date : select(date, Math.absExact(days), Long.signum(days), false);
    }

    /**
     * Counts included days strictly before the start, reversing direction for negative offsets.
     * @param date starting date
     * @param days signed offset
     * @return the selected date, or the unchanged start for zero
     */
    public LocalDate minusDays(LocalDate date, long days) {
        return plusDays(checked(date), Math.negateExact(days));
    }

    /**
     * Counts forwards including an eligible start.
     * @param date starting date
     * @param ordinal one-based position
     * @return the selected date
     * @throws IllegalArgumentException for a non-positive ordinal
     */
    public LocalDate nthDayOnOrAfter(LocalDate date, long ordinal) {
        return select(date, ordinal, 1, true);
    }

    /**
     * Counts backwards including an eligible start.
     * @param date starting date
     * @param ordinal one-based position
     * @return the selected date
     * @throws IllegalArgumentException for a non-positive ordinal
     */
    public LocalDate nthDayOnOrBefore(LocalDate date, long ordinal) {
        return select(date, ordinal, -1, true);
    }

    private List<LocalDate> collect(LocalDate date, int count, int step, boolean inclusive) {
        checked(date);
        if (count == 0) {
            return List.of();
        }
        LocalDate end = select(date, count, step, inclusive);
        LocalDate start = inclusive ? date : date.plusDays(step);
        return dates(step > 0 ? DateRange.closed(start, end) : DateRange.closed(end, start));
    }

    /**
     * Selects the nearest included dates strictly after the start.
     * @param date starting date
     * @param count number of dates requested
     * @return an immutable chronological list, empty for zero
     * @throws IllegalArgumentException for a negative count
     */
    public List<LocalDate> nextDays(LocalDate date, int count) {
        return collect(date, count, 1, false);
    }

    /**
     * Selects the nearest included dates strictly before the start.
     * @param date starting date
     * @param count number of dates requested
     * @return an immutable chronological list, empty for zero
     * @throws IllegalArgumentException for a negative count
     */
    public List<LocalDate> previousDays(LocalDate date, int count) {
        return collect(date, count, -1, false);
    }

    /**
     * Selects the nearest included dates on or after the start.
     * @param date starting date
     * @param count number of dates requested
     * @return an immutable chronological list, empty for zero
     * @throws IllegalArgumentException for a negative count
     */
    public List<LocalDate> daysOnOrAfter(LocalDate date, int count) {
        return collect(date, count, 1, true);
    }

    /**
     * Selects the nearest included dates on or before the start.
     * @param date starting date
     * @param count number of dates requested
     * @return an immutable chronological list, empty for zero
     * @throws IllegalArgumentException for a negative count
     */
    public List<LocalDate> daysOnOrBefore(LocalDate date, int count) {
        return collect(date, count, -1, true);
    }

    /**
     * Counts included dates.
     * @param range search interval
     * @return the number of included dates
     */
    public long count(DateRange range) {
        return stream(range).count();
    }

    /**
     * Collects included dates.
     * @param range search interval
     * @return an immutable chronological list
     */
    public List<LocalDate> dates(DateRange range) {
        return stream(range).toList();
    }

    /**
     * Traverses included dates lazily.
     * @param range search interval
     * @return a fresh ordered stream, earliest first
     */
    public Stream<LocalDate> stream(DateRange range) {
        return range.stream().filter(this::includes);
    }

    /**
     * Searches from the lower endpoint.
     * @param range search interval
     * @return the earliest included date, or empty if none
     */
    public Optional<LocalDate> first(DateRange range) {
        return stream(range).findFirst();
    }

    /**
     * Searches from the upper endpoint.
     * @param range search interval
     * @return the latest included date, or empty if none
     */
    public Optional<LocalDate> last(DateRange range) {
        return range.backwards().filter(this::includes).findFirst();
    }

    private BusinessCalendar decide(Collection<LocalDate> dates, boolean include) {
        var copy = new TreeMap<>(decisions);
        var conflicts = new TreeSet<LocalDate>();
        for (LocalDate date : dates) {
            Boolean previous = copy.put(checked(date), include);
            if (previous != null && previous != include) {
                conflicts.add(date);
            }
        }
        if (!conflicts.isEmpty()) {
            throw new IllegalArgumentException("Conflicting decisions for " + conflicts);
        }
        return new BusinessCalendar(excludeEves, Collections.unmodifiableNavigableMap(copy));
    }

    /**
     * Derives a calendar including all supplied dates. Duplicate decisions are harmless.
     * @param dates supported dates to copy
     * @return a calendar retaining all previous decisions
     * @throws IllegalArgumentException listing all opposite decisions in date order
     */
    public BusinessCalendar including(LocalDate... dates) {
        return including(List.of(dates));
    }

    /**
     * Derives a calendar including all supplied dates. Duplicate decisions are harmless.
     * @param dates supported dates to copy
     * @return a calendar retaining all previous decisions
     * @throws IllegalArgumentException listing all opposite decisions in date order
     */
    public BusinessCalendar including(Collection<LocalDate> dates) {
        return decide(dates, true);
    }

    /**
     * Derives a calendar excluding all supplied dates. Duplicate decisions are harmless.
     * @param dates supported dates to copy
     * @return a calendar retaining all previous decisions
     * @throws IllegalArgumentException listing all opposite decisions in date order
     */
    public BusinessCalendar excluding(LocalDate... dates) {
        return excluding(List.of(dates));
    }

    /**
     * Derives a calendar excluding all supplied dates. Duplicate decisions are harmless.
     * @param dates supported dates to copy
     * @return a calendar retaining all previous decisions
     * @throws IllegalArgumentException listing all opposite decisions in date order
     */
    public BusinessCalendar excluding(Collection<LocalDate> dates) {
        return decide(dates, false);
    }

    /**
     * Creates an adjuster for the next included date.
     * @return an adjuster delegating to {@link #next(LocalDate)}
     */
    public TemporalAdjuster next() {
        return TemporalAdjusters.ofDateAdjuster(this::next);
    }

    /**
     * Creates an adjuster for the previous included date.
     * @return an adjuster delegating to {@link #previous(LocalDate)}
     */
    public TemporalAdjuster previous() {
        return TemporalAdjusters.ofDateAdjuster(this::previous);
    }

    /**
     * Creates an adjuster for the first included date on or after the input.
     * @return an adjuster delegating to {@link #nextOrSame(LocalDate)}
     */
    public TemporalAdjuster nextOrSame() {
        return TemporalAdjusters.ofDateAdjuster(this::nextOrSame);
    }

    /**
     * Creates an adjuster for the last included date on or before the input.
     * @return an adjuster delegating to {@link #previousOrSame(LocalDate)}
     */
    public TemporalAdjuster previousOrSame() {
        return TemporalAdjusters.ofDateAdjuster(this::previousOrSame);
    }

    /**
     * Creates an adjuster for the date after adding a signed offset.
     * @param days signed number of included days
     * @return an adjuster delegating to {@link #plusDays(LocalDate, long)}
     */
    public TemporalAdjuster plusDays(long days) {
        return TemporalAdjusters.ofDateAdjuster(date -> plusDays(date, days));
    }

    /**
     * Creates an adjuster for the date after subtracting a signed offset.
     * @param days signed number of included days
     * @return an adjuster delegating to {@link #minusDays(LocalDate, long)}
     */
    public TemporalAdjuster minusDays(long days) {
        return TemporalAdjusters.ofDateAdjuster(date -> minusDays(date, days));
    }
}
