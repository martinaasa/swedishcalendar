package swedishcalendar;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.Locale;
import java.util.function.IntFunction;
import java.util.function.Predicate;

/**
 * An annual date calculation with a cheap candidate check for individual date queries.
 * Callers supply a validated year or date. Each rule stays within its Gregorian year.
 */
record AnnualRule(IntFunction<LocalDate> calculate, Predicate<LocalDate> candidate) {
    static AnnualRule fixed(int month, int day) {
        return new AnnualRule(year -> LocalDate.of(year, month, day),
                date -> date.getMonthValue() == month);
    }

    static AnnualRule onOrAfter(int month, int day, DayOfWeek weekday) {
        var adjuster = TemporalAdjusters.nextOrSame(weekday);
        return new AnnualRule(year -> LocalDate.of(year, month, day).with(adjuster),
                date -> date.getDayOfWeek() == weekday);
    }

    static AnnualRule easterOffset(int days) {
        var weekday = DayOfWeek.SUNDAY.plus(days);
        return new AnnualRule(year -> easterSunday(year).plusDays(days),
                date -> date.getDayOfWeek() == weekday);
    }

    LocalDate in(int year) {
        return calculate.apply(year);
    }

    boolean matches(LocalDate date) {
        return candidate.test(date) && date.equals(in(date.getYear()));
    }

    static String displayName(Locale locale, String swedish, String english) {
        return switch (locale.getLanguage()) {
            case "sv" -> swedish;
            case "en" -> english;
            default -> throw new IllegalArgumentException("Unsupported language in " + locale);
        };
    }

    // Anonymous Gregorian computus (Meeus/Jones/Butcher). All divisions are integer
    // quotients of non-negative quantities over the supported years.
    // https://www.cst.cam.ac.uk/teaching/0607/FoundsProg/problems.pdf#page=3
    private static LocalDate easterSunday(int year) {
        int cycle = year % 19;
        int century = year / 100;
        int within = year % 100;
        int lunarCorrection = (century - (century + 8) / 25 + 1) / 3;
        int epact = (19 * cycle + century - century / 4 - lunarCorrection + 15) % 30;
        int weekday = (32 + 2 * (century % 4) + 2 * (within / 4) - epact - within % 4) % 7;
        int correction = (cycle + 11 * epact + 22 * weekday) / 451;
        int encoded = epact + weekday - 7 * correction + 114;
        return LocalDate.of(year, encoded / 31, encoded % 31 + 1);
    }
}
