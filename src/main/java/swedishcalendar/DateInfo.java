package swedishcalendar;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Set;

/**
 * Immutable facts about a supported date. Equality and the hash code depend on the date alone,
 * as the facts depend only on the date. Obtain instances via
 * {@link SwedishCalendar#getDateInfo(LocalDate)}.
 */
public final class DateInfo {
    private final LocalDate date;

    DateInfo(LocalDate date) {
        this.date = SwedishCalendar.checked(date);
    }

    /**
     * Returns the date described by these facts.
     *
     * @return the ISO date
     */
    public LocalDate date() {
        return date;
    }

    /**
     * Returns the day of the week.
     *
     * @return the ISO weekday
     */
    public DayOfWeek dayOfWeek() {
        return date.getDayOfWeek();
    }

    /**
     * Tests whether this date is a Saturday or Sunday.
     *
     * @return true if the date is a Saturday or Sunday
     */
    public boolean isWeekend() {
        return SwedishCalendar.isWeekend(date);
    }

    /**
     * Tests whether this date is a public holiday, including every Sunday.
     *
     * @return true if the date is a public holiday, including every Sunday
     */
    public boolean isPublicHoliday() {
        return SwedishCalendar.isPublicHoliday(date);
    }

    /**
     * Tests whether this date is a named public holiday.
     *
     * @return true if the date is a named public holiday
     */
    public boolean isNamedHoliday() {
        return SwedishCalendar.isNamedHoliday(date);
    }

    /**
     * Tests whether this date is a holiday eve.
     *
     * @return true if the date is a holiday eve
     */
    public boolean isHolidayEve() {
        return SwedishCalendar.isHolidayEve(date);
    }

    /**
     * Tests whether this date is an observance.
     *
     * @return true if the date is an observance
     */
    public boolean isObservance() {
        return SwedishCalendar.isObservance(date);
    }

    /**
     * Lists the named public holidays on this date.
     *
     * @return an immutable set in declaration order, empty if there are no matches
     */
    public Set<SwedishPublicHoliday> namedHolidays() {
        return SwedishCalendar.getNamedHolidays(date);
    }

    /**
     * Lists the holiday eves on this date.
     *
     * @return an immutable set in declaration order, empty if there are no matches
     */
    public Set<SwedishHolidayEve> holidayEves() {
        return SwedishCalendar.getHolidayEves(date);
    }

    /**
     * Lists the observances on this date.
     *
     * @return an immutable set in declaration order, empty if there are no matches
     */
    public Set<SwedishObservance> observances() {
        return SwedishCalendar.getObservances(date);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof DateInfo info && date.equals(info.date);
    }

    @Override
    public int hashCode() {
        return date.hashCode();
    }

    /** @return the represented date in ISO format */
    @Override
    public String toString() {
        return date.toString();
    }
}
