package swedishcalendar;

import static swedishcalendar.SwedishCalendar.checked;

import java.time.LocalDate;
import java.time.Year;
import java.time.YearMonth;
import java.util.stream.Stream;

/**
 * An immutable interval of supported dates. Equality depends on the dates included,
 * so all empty intervals are equal. Both endpoints must be supported even if excluded.
 * A reversed interval causes an {@link IllegalArgumentException}.
 */
public final class DateRange {
    private static final DateRange EMPTY = new DateRange(LocalDate.EPOCH, LocalDate.EPOCH);

    private final LocalDate first;
    private final LocalDate fence;

    private DateRange(LocalDate first, LocalDate fence) {
        this.first = first;
        this.fence = fence;
    }

    private static DateRange between(LocalDate a, LocalDate b, int skip, int extend) {
        if (checked(a).isAfter(checked(b))) {
            throw new IllegalArgumentException("Start follows end");
        }
        LocalDate first = a.plusDays(skip);
        LocalDate fence = b.plusDays(extend);
        return first.isBefore(fence) ? new DateRange(first, fence) : EMPTY;
    }

    /**
     * Includes both endpoints, even if they coincide.
     * @param a lower endpoint
     * @param b upper endpoint
     * @return the closed interval
     */
    public static DateRange closed(LocalDate a, LocalDate b) {
        return between(a, b, 0, 1);
    }

    /**
     * Includes the lower endpoint and excludes the upper.
     * @param a lower endpoint
     * @param b upper endpoint
     * @return the interval, empty if the endpoints coincide
     */
    public static DateRange closedOpen(LocalDate a, LocalDate b) {
        return between(a, b, 0, 0);
    }

    /**
     * Excludes the lower endpoint and includes the upper.
     * @param a lower endpoint
     * @param b upper endpoint
     * @return the interval, empty if the endpoints coincide
     */
    public static DateRange openClosed(LocalDate a, LocalDate b) {
        return between(a, b, 1, 1);
    }

    /**
     * Excludes both endpoints.
     * @param a lower endpoint
     * @param b upper endpoint
     * @return the dates strictly between the endpoints
     */
    public static DateRange open(LocalDate a, LocalDate b) {
        return between(a, b, 1, 0);
    }

    /**
     * Selects a full calendar year.
     * @param year ISO year
     * @return every date in the year
     */
    public static DateRange ofYear(Year year) {
        return closed(year.atDay(1), year.atMonth(12).atEndOfMonth());
    }

    /**
     * Selects a full calendar year.
     * @param year ISO year number
     * @return every date in the year
     */
    public static DateRange ofYear(int year) {
        return ofYear(Year.of(year));
    }

    /**
     * Selects a full calendar month.
     * @param month ISO year and month
     * @return every date in the month
     */
    public static DateRange ofMonth(YearMonth month) {
        return closed(month.atDay(1), month.atEndOfMonth());
    }

    /**
     * Selects a full calendar month.
     * @param year ISO year number
     * @param month month from 1 to 12
     * @return every date in the month
     */
    public static DateRange ofMonth(int year, int month) {
        return ofMonth(YearMonth.of(year, month));
    }

    /**
     * Tests interval membership.
     * @param date supported date
     * @return whether the interval includes the date
     */
    public boolean contains(LocalDate date) {
        return !checked(date).isBefore(first) && date.isBefore(fence);
    }

    /**
     * Checks for an interval without dates.
     * @return whether no dates are included
     */
    public boolean isEmpty() {
        return this == EMPTY;
    }

    /**
     * Counts included dates.
     * @return the number of calendar days
     */
    public long lengthInDays() {
        return fence.toEpochDay() - first.toEpochDay();
    }

    /**
     * Traverses included dates lazily.
     * @return a fresh ordered stream, earliest first
     */
    public Stream<LocalDate> stream() {
        return first.datesUntil(fence);
    }

    Stream<LocalDate> backwards() {
        return Stream.iterate(fence.minusDays(1), date -> date.minusDays(1)).limit(lengthInDays());
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof DateRange range
                && first.equals(range.first) && fence.equals(range.fence);
    }

    @Override
    public int hashCode() {
        return 31 * first.hashCode() + fence.hashCode();
    }

    @Override
    public String toString() {
        return isEmpty() ? "[]" : "[" + first + ", " + fence.minusDays(1) + "]";
    }
}
