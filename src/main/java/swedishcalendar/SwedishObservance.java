package swedishcalendar;

import static java.time.DayOfWeek.SUNDAY;
import static swedishcalendar.AnnualRule.easterOffset;
import static swedishcalendar.AnnualRule.fixed;
import static swedishcalendar.AnnualRule.onOrAfter;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.Year;
import java.util.Locale;

/** Selected Swedish observances. An observance alone confers no public holiday status. */
public enum SwedishObservance {
    /** 47 days before Easter Sunday. */
    SHROVE_TUESDAY("Fettisdagen", "Shrove Tuesday", easterOffset(-47)),
    /** Thursday before Easter Sunday. */
    MAUNDY_THURSDAY("Skärtorsdagen", "Maundy Thursday", easterOffset(-3)),
    /** 30 April. */
    WALPURGIS_EVE("Valborgsmässoafton", "Walpurgis Eve", fixed(4, 30)),
    /** 13 December. */
    SAINT_LUCYS_DAY("Lucia", "Saint Lucy's Day", fixed(12, 13)),
    /** Sunday on or after 27 November. */
    FIRST_SUNDAY_OF_ADVENT("Första advent", "First Sunday of Advent", onOrAfter(11, 27, SUNDAY)),
    /** One week after the first Sunday of Advent. */
    SECOND_SUNDAY_OF_ADVENT("Andra advent", "Second Sunday of Advent", onOrAfter(12, 4, SUNDAY)),
    /** Two weeks after the first Sunday of Advent. */
    THIRD_SUNDAY_OF_ADVENT("Tredje advent", "Third Sunday of Advent", onOrAfter(12, 11, SUNDAY)),
    /** Three weeks after the first Sunday of Advent. */
    FOURTH_SUNDAY_OF_ADVENT("Fjärde advent", "Fourth Sunday of Advent", onOrAfter(12, 18, SUNDAY));

    private final String swedish;
    private final String english;
    private final AnnualRule rule;

    SwedishObservance(String swedish, String english, AnnualRule rule) {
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
     * Calculates this observance in the supplied ISO year.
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
     * Calculates this observance in the supplied year.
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
