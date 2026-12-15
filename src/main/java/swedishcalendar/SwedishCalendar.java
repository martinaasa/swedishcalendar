package swedishcalendar;

import java.time.DateTimeException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Stream;

/**
 * Swedish date facts and standard business calendars for 1990–9999 inclusive.
 * All dates use the ISO Gregorian calendar. Future dates project the rules in this version.
 * The factual queries preserve overlapping names independently of business calendar overrides.
 * All arguments are required.
 */
public final class SwedishCalendar {
    /** First supported date, 1 January 1990. */
    public static final LocalDate MIN_DATE = LocalDate.of(1990, 1, 1);

    /** Last supported date, 31 December 9999. */
    public static final LocalDate MAX_DATE = LocalDate.of(9999, 12, 31);

    /**
     * Monday to Friday excluding public holidays, Midsummer Eve, Christmas Eve and New Year's Eve.
     * This convention includes ordinary bridge days.
     */
    public static final BusinessCalendar WORKING_DAYS = new BusinessCalendar(true);

    /**
     * Banking day convention based on the Riksbank definition. Excludes weekends, public holidays,
     * Midsummer Eve, Christmas Eve and New Year's Eve. Historical coverage is a projection where
     * historical banking rules could not be established.
     */
    public static final BusinessCalendar BANKING_DAYS = new BusinessCalendar(true);

    /** Monday to Friday excluding public holidays, with no additional exclusions for eves. */
    public static final BusinessCalendar HOLIDAY_FREE_WEEKDAYS = new BusinessCalendar(false);

    private static final List<SwedishPublicHoliday> HOLIDAYS = List.of(SwedishPublicHoliday.values());
    private static final List<SwedishHolidayEve> EVES = List.of(SwedishHolidayEve.values());
    private static final List<SwedishObservance> OBSERVANCES = List.of(SwedishObservance.values());

    private SwedishCalendar() {}

    static int checkedYear(int year) {
        if (year < MIN_DATE.getYear() || year > MAX_DATE.getYear()) {
            throw new DateTimeException("Expected a year from 1990 through 9999, got " + year);
        }
        return year;
    }

    static LocalDate checked(LocalDate date) {
        checkedYear(date.getYear());
        return date;
    }

    static boolean isNonWorkingEve(LocalDate date) {
        return SwedishHolidayEve.MIDSUMMER_EVE.matches(date)
                || SwedishHolidayEve.CHRISTMAS_EVE.matches(date)
                || SwedishHolidayEve.NEW_YEARS_EVE.matches(date);
    }

    private static <E extends Enum<E>> Set<E> matching(Class<E> type, Predicate<E> matches) {
        var result = EnumSet.allOf(type);
        result.removeIf(matches.negate());
        return Collections.unmodifiableSet(result);
    }

    /**
     * Tests whether the date is a Saturday or Sunday.
     *
     * @param date the ISO date to classify
     * @return true if the date is a Saturday or Sunday
     * @throws DateTimeException if the date is outside 1990–9999
     */
    public static boolean isWeekend(LocalDate date) {
        DayOfWeek day = checked(date).getDayOfWeek();
        return day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY;
    }

    /**
     * Tests whether the date is a public holiday, including every Sunday.
     *
     * @param date the ISO date to classify
     * @return true if the date is a public holiday, including every Sunday
     * @throws DateTimeException if the date is outside 1990–9999
     */
    public static boolean isPublicHoliday(LocalDate date) {
        return checked(date).getDayOfWeek() == DayOfWeek.SUNDAY || isNamedHoliday(date);
    }

    /**
     * Tests whether the date is a named public holiday.
     *
     * @param date the ISO date to classify
     * @return true if the date is a named public holiday
     * @throws DateTimeException if the date is outside 1990–9999
     */
    public static boolean isNamedHoliday(LocalDate date) {
        checked(date);
        for (var entry : HOLIDAYS) {
            if (entry.matches(date)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Tests whether the date is a holiday eve.
     *
     * @param date the ISO date to classify
     * @return true if the date is a holiday eve
     * @throws DateTimeException if the date is outside 1990–9999
     */
    public static boolean isHolidayEve(LocalDate date) {
        checked(date);
        for (var entry : EVES) {
            if (entry.matches(date)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Tests whether the date is an observance.
     *
     * @param date the ISO date to classify
     * @return true if the date is an observance
     * @throws DateTimeException if the date is outside 1990–9999
     */
    public static boolean isObservance(LocalDate date) {
        checked(date);
        for (var entry : OBSERVANCES) {
            if (entry.matches(date)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Tests whether the date is included in {@link #WORKING_DAYS}.
     *
     * @param date the ISO date to classify
     * @return true if the date is included in {@link #WORKING_DAYS}
     * @throws DateTimeException if the date is outside 1990–9999
     */
    public static boolean isWorkingDay(LocalDate date) {
        return WORKING_DAYS.includes(date);
    }

    /**
     * Tests whether the date is included in {@link #BANKING_DAYS}.
     *
     * @param date the ISO date to classify
     * @return true if the date is included in {@link #BANKING_DAYS}
     * @throws DateTimeException if the date is outside 1990–9999
     */
    public static boolean isBankingDay(LocalDate date) {
        return BANKING_DAYS.includes(date);
    }

    /**
     * Returns the date facts independent of any business calendar for this date.
     *
     * @param date the ISO date to classify
     * @return the immutable facts for this date
     * @throws DateTimeException if the date is outside 1990–9999
     */
    public static DateInfo getDateInfo(LocalDate date) {
        return new DateInfo(date);
    }

    /**
     * Returns the named public holidays for this date.
     *
     * @param date the ISO date to classify
     * @return an immutable set in declaration order, empty if there are no matches
     * @throws DateTimeException if the date is outside 1990–9999
     */
    public static Set<SwedishPublicHoliday> getNamedHolidays(LocalDate date) {
        checked(date);
        return matching(SwedishPublicHoliday.class, entry -> entry.matches(date));
    }

    /**
     * Returns the holiday eves for this date.
     *
     * @param date the ISO date to classify
     * @return an immutable set in declaration order, empty if there are no matches
     * @throws DateTimeException if the date is outside 1990–9999
     */
    public static Set<SwedishHolidayEve> getHolidayEves(LocalDate date) {
        checked(date);
        return matching(SwedishHolidayEve.class, entry -> entry.matches(date));
    }

    /**
     * Returns the observances for this date.
     *
     * @param date the ISO date to classify
     * @return an immutable set in declaration order, empty if there are no matches
     * @throws DateTimeException if the date is outside 1990–9999
     */
    public static Set<SwedishObservance> getObservances(LocalDate date) {
        checked(date);
        return matching(SwedishObservance.class, entry -> entry.matches(date));
    }

    /**
     * Lists public holidays including Sundays in the range.
     *
     * @param range the dates to examine
     * @return an immutable chronological list of distinct matching dates
     */
    public static List<LocalDate> publicHolidays(DateRange range) {
        return streamPublicHolidays(range).toList();
    }

    /**
     * Counts public holidays including Sundays in the range.
     *
     * @param range the dates to examine
     * @return the number of distinct matching dates
     */
    public static long countPublicHolidays(DateRange range) {
        return streamPublicHolidays(range).count();
    }

    /**
     * Streams public holidays including Sundays in the range.
     *
     * @param range the dates to examine
     * @return a lazy chronological stream of distinct matching dates
     */
    public static Stream<LocalDate> streamPublicHolidays(DateRange range) {
        return range.stream().filter(SwedishCalendar::isPublicHoliday);
    }

    /**
     * Lists dates with one or more named public holidays in the range.
     *
     * @param range the dates to examine
     * @return an immutable chronological list of distinct matching dates
     */
    public static List<LocalDate> namedHolidays(DateRange range) {
        return streamNamedHolidays(range).toList();
    }

    /**
     * Counts dates with one or more named public holidays in the range.
     *
     * @param range the dates to examine
     * @return the number of distinct matching dates
     */
    public static long countNamedHolidays(DateRange range) {
        return streamNamedHolidays(range).count();
    }

    /**
     * Streams dates with one or more named public holidays in the range.
     *
     * @param range the dates to examine
     * @return a lazy chronological stream of distinct matching dates
     */
    public static Stream<LocalDate> streamNamedHolidays(DateRange range) {
        return range.stream().filter(SwedishCalendar::isNamedHoliday);
    }

    /**
     * Lists dates with one or more holiday eves in the range.
     *
     * @param range the dates to examine
     * @return an immutable chronological list of distinct matching dates
     */
    public static List<LocalDate> holidayEves(DateRange range) {
        return streamHolidayEves(range).toList();
    }

    /**
     * Counts dates with one or more holiday eves in the range.
     *
     * @param range the dates to examine
     * @return the number of distinct matching dates
     */
    public static long countHolidayEves(DateRange range) {
        return streamHolidayEves(range).count();
    }

    /**
     * Streams dates with one or more holiday eves in the range.
     *
     * @param range the dates to examine
     * @return a lazy chronological stream of distinct matching dates
     */
    public static Stream<LocalDate> streamHolidayEves(DateRange range) {
        return range.stream().filter(SwedishCalendar::isHolidayEve);
    }

    /**
     * Lists dates with one or more observances in the range.
     *
     * @param range the dates to examine
     * @return an immutable chronological list of distinct matching dates
     */
    public static List<LocalDate> observances(DateRange range) {
        return streamObservances(range).toList();
    }

    /**
     * Counts dates with one or more observances in the range.
     *
     * @param range the dates to examine
     * @return the number of distinct matching dates
     */
    public static long countObservances(DateRange range) {
        return streamObservances(range).count();
    }

    /**
     * Streams dates with one or more observances in the range.
     *
     * @param range the dates to examine
     * @return a lazy chronological stream of distinct matching dates
     */
    public static Stream<LocalDate> streamObservances(DateRange range) {
        return range.stream().filter(SwedishCalendar::isObservance);
    }

    /**
     * Lists Saturdays and Sundays in the range.
     *
     * @param range the dates to examine
     * @return an immutable chronological list of distinct matching dates
     */
    public static List<LocalDate> weekendDays(DateRange range) {
        return streamWeekendDays(range).toList();
    }

    /**
     * Counts Saturdays and Sundays in the range.
     *
     * @param range the dates to examine
     * @return the number of distinct matching dates
     */
    public static long countWeekendDays(DateRange range) {
        return streamWeekendDays(range).count();
    }

    /**
     * Streams Saturdays and Sundays in the range.
     *
     * @param range the dates to examine
     * @return a lazy chronological stream of distinct matching dates
     */
    public static Stream<LocalDate> streamWeekendDays(DateRange range) {
        return range.stream().filter(SwedishCalendar::isWeekend);
    }
}
