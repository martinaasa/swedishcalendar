package swedishcalendar;

import static java.time.DayOfWeek.SATURDAY;
import static swedishcalendar.AnnualRule.easterOffset;
import static swedishcalendar.AnnualRule.fixed;
import static swedishcalendar.AnnualRule.onOrAfter;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.Year;
import java.util.Locale;
import java.util.Optional;

/** Named Swedish public holidays. Ordinary Sundays have no name in this enumeration. */
public enum SwedishPublicHoliday {
    /** 1 January. */
    NEW_YEARS_DAY("Nyårsdagen", "New Year's Day", fixed(1, 1)),
    /** 6 January. */
    EPIPHANY("Trettondedag jul", "Epiphany", fixed(1, 6)),
    /** Friday before Easter Sunday. */
    GOOD_FRIDAY("Långfredagen", "Good Friday", easterOffset(-2)),
    /** Easter Sunday by the Gregorian computus. */
    EASTER_SUNDAY("Påskdagen", "Easter Sunday", easterOffset(0)),
    /** Monday after Easter Sunday. */
    EASTER_MONDAY("Annandag påsk", "Easter Monday", easterOffset(1)),
    /** 1 May. */
    MAY_DAY("Första maj", "May Day", fixed(5, 1)),
    /** The 39th day after Easter Sunday. */
    ASCENSION_DAY("Kristi himmelsfärdsdag", "Ascension Day", easterOffset(39)),
    /** Seven weeks after Easter Sunday. */
    WHIT_SUNDAY("Pingstdagen", "Whit Sunday", easterOffset(49)),
    /** The day after Whit Sunday, through 2004. */
    WHIT_MONDAY("Annandag pingst", "Whit Monday", easterOffset(50)),
    /** 6 June, from 2005. */
    NATIONAL_DAY("Nationaldagen", "National Day", fixed(6, 6)),
    /** Saturday on or after 20 June. */
    MIDSUMMER_DAY("Midsommardagen", "Midsummer Day", onOrAfter(6, 20, SATURDAY)),
    /** Saturday on or after 31 October. */
    ALL_SAINTS_DAY("Alla helgons dag", "All Saints' Day", onOrAfter(10, 31, SATURDAY)),
    /** 25 December. */
    CHRISTMAS_DAY("Juldagen", "Christmas Day", fixed(12, 25)),
    /** 26 December. */
    BOXING_DAY("Annandag jul", "Boxing Day", fixed(12, 26));

    private final String swedish;
    private final String english;
    private final AnnualRule rule;

    SwedishPublicHoliday(String swedish, String english, AnnualRule rule) {
        this.swedish = swedish;
        this.english = english;
        this.rule = rule;
    }

    /**
     * Selects the Swedish or British English name irrespective of region.
     *
     * @param locale a locale with language sv or en
     * @return the localised name
     * @throws IllegalArgumentException if the language is unsupported, including the root locale
     * @throws NullPointerException if the locale is null
     */
    public String getDisplayName(Locale locale) {
        return AnnualRule.displayName(locale, swedish, english);
    }

    /**
     * Calculates this holiday in the supplied ISO year.
     *
     * @param year the ISO year
     * @return the date, or an empty optional if the name did not apply that year
     * @throws DateTimeException if the year is outside 1990–9999
     * @throws NullPointerException if the year is null
     */
    public Optional<LocalDate> getDate(Year year) {
        return getDate(year.getValue());
    }

    /**
     * Calculates this holiday in the supplied year.
     *
     * @param year the year number
     * @return the date, or an empty optional if the name did not apply that year
     * @throws DateTimeException if the year is outside 1990–9999
     */
    public Optional<LocalDate> getDate(int year) {
        SwedishCalendar.checkedYear(year);
        return applies(year) ? Optional.of(rule.in(year)) : Optional.empty();
    }

    private boolean applies(int year) {
        return switch (this) {
            case WHIT_MONDAY -> year < 2005;
            case NATIONAL_DAY -> year >= 2005;
            default -> true;
        };
    }

    boolean matches(LocalDate date) {
        return applies(date.getYear()) && rule.matches(date);
    }
}
