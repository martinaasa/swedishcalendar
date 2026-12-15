package swedishcalendar;

import static java.time.DayOfWeek.FRIDAY;
import static swedishcalendar.AnnualRule.easterOffset;
import static swedishcalendar.AnnualRule.fixed;
import static swedishcalendar.AnnualRule.onOrAfter;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.Year;
import java.util.Locale;

/** Swedish holiday eves. An eve alone confers no public holiday status. */
public enum SwedishHolidayEve {
    /** 5 January. */
    EPIPHANY_EVE("Trettondagsafton", "Epiphany Eve", fixed(1, 5)),
    /** Saturday before Easter Sunday. */
    EASTER_EVE("Påskafton", "Easter Eve", easterOffset(-1)),
    /** Saturday before Whit Sunday. */
    WHIT_EVE("Pingstafton", "Whit Eve", easterOffset(48)),
    /** Friday before Midsummer Day. */
    MIDSUMMER_EVE("Midsommarafton", "Midsummer Eve", onOrAfter(6, 19, FRIDAY)),
    /** 24 December. */
    CHRISTMAS_EVE("Julafton", "Christmas Eve", fixed(12, 24)),
    /** 31 December. */
    NEW_YEARS_EVE("Nyårsafton", "New Year's Eve", fixed(12, 31));

    private final String swedish;
    private final String english;
    private final AnnualRule rule;

    SwedishHolidayEve(String swedish, String english, AnnualRule rule) {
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
     * Calculates this eve in the supplied ISO year.
     *
     * @param year the ISO year
     * @return the date in that year
     * @throws DateTimeException if the year is outside 1990–9999
     * @throws NullPointerException if the year is null
     */
    public LocalDate getDate(Year year) {
        return getDate(year.getValue());
    }

    /**
     * Calculates this eve in the supplied year.
     *
     * @param year the year number
     * @return the date in that year
     * @throws DateTimeException if the year is outside 1990–9999
     */
    public LocalDate getDate(int year) {
        return rule.in(SwedishCalendar.checkedYear(year));
    }

    boolean matches(LocalDate date) {
        return rule.matches(date);
    }
}
