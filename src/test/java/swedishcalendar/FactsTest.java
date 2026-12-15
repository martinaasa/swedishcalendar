package swedishcalendar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static swedishcalendar.SwedishCalendar.*;

import java.time.DateTimeException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.Year;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Function;
import org.junit.jupiter.api.Test;

class FactsTest {
    private static final LocalDate COLLISION = LocalDate.of(2008, 5, 1);

    @Test
    void multipleNamesPreservedButCountedOnce() {
        var facts = getDateInfo(COLLISION);
        assertEquals(COLLISION, facts.date());
        assertEquals(DayOfWeek.THURSDAY, facts.dayOfWeek());
        assertEquals(List.of(SwedishPublicHoliday.MAY_DAY, SwedishPublicHoliday.ASCENSION_DAY),
                List.copyOf(facts.namedHolidays()));
        assertTrue(facts.isNamedHoliday());
        assertTrue(facts.isPublicHoliday());
        assertFalse(facts.isWeekend());
        assertFalse(facts.isHolidayEve());
        assertFalse(facts.isObservance());
        assertFalse(isWorkingDay(COLLISION));
        assertFalse(isBankingDay(COLLISION));
        var singleton = DateRange.closed(COLLISION, COLLISION);
        assertEquals(1, countPublicHolidays(singleton));
        assertEquals(1, countNamedHolidays(singleton));
        assertEquals(List.of(COLLISION), namedHolidays(singleton));
        assertEquals(List.of(COLLISION), publicHolidays(singleton));
        assertThrows(UnsupportedOperationException.class, () -> facts.namedHolidays().clear());
        assertThrows(UnsupportedOperationException.class,
                () -> facts.namedHolidays().iterator().remove());
    }

    @Test
    void sundayAndSaturdayHaveDifferentStatus() {
        var saturday = getDateInfo(LocalDate.of(2026, 8, 1));
        var sunday = getDateInfo(saturday.date().plusDays(1));
        assertTrue(saturday.isWeekend());
        assertFalse(saturday.isPublicHoliday());
        assertFalse(saturday.isNamedHoliday());
        assertTrue(sunday.isWeekend());
        assertTrue(sunday.isPublicHoliday());
        assertFalse(sunday.isNamedHoliday());
        assertEquals(Set.of(), sunday.namedHolidays());
        assertThrows(UnsupportedOperationException.class,
                () -> sunday.namedHolidays().add(SwedishPublicHoliday.MAY_DAY));
    }

    @Test
    void factualValuesRemainIndependentOfOverrides() {
        var eve = LocalDate.of(2026, 1, 5);
        var original = getDateInfo(eve);
        var customised = WORKING_DAYS.excluding(eve);
        assertTrue(isWorkingDay(eve));
        assertTrue(isBankingDay(eve));
        assertFalse(customised.includes(eve));
        assertTrue(original.isHolidayEve());
        assertEquals(Set.of(SwedishHolidayEve.EPIPHANY_EVE), original.holidayEves());
        assertThrows(UnsupportedOperationException.class, () -> original.holidayEves().clear());
        assertEquals(original, getDateInfo(LocalDate.parse("2026-01-05")));
        assertEquals(original.hashCode(), getDateInfo(eve).hashCode());
        assertNotEquals(original, getDateInfo(COLLISION));
        assertNotEquals(original, (Object) eve);
        assertNotEquals(original, null);
        assertTrue(original.toString().contains("2026-01-05"));

        // The third Sunday in Advent and Lucia coincide in 2026.
        var lucia = getDateInfo(LocalDate.of(2026, 12, 13));
        assertTrue(lucia.isObservance());
        assertEquals(List.of(SwedishObservance.SAINT_LUCYS_DAY,
                SwedishObservance.THIRD_SUNDAY_OF_ADVENT), List.copyOf(lucia.observances()));
        assertThrows(UnsupportedOperationException.class, () -> lucia.observances().clear());
    }

    @Test
    void calendarYearKeysDisperseInHashBasedCollections() {
        // A date-indexed map must avoid concentrating an entire year in a single bucket.
        var year = DateRange.ofYear(2000);
        assertEquals(year.lengthInDays(), year.stream().map(SwedishCalendar::getDateInfo)
                .mapToInt(DateInfo::hashCode).distinct().count());
    }

    @Test
    void dateListsAreDistinctOrderedAndUnmodifiable() {
        var month = DateRange.ofMonth(2026, 12);
        var weekends = december(5, 6, 12, 13, 19, 20, 26, 27);
        var holidays = december(6, 13, 20, 25, 26, 27);
        var named = december(25, 26);
        var eves = december(24, 31);
        var observances = december(6, 13, 20);
        assertEquals(weekends, weekendDays(month));
        assertEquals(holidays, publicHolidays(month));
        assertEquals(named, namedHolidays(month));
        assertEquals(eves, holidayEves(month));
        assertEquals(observances, observances(month));
        assertEquals(weekends, streamWeekendDays(month).toList());
        assertEquals(holidays, streamPublicHolidays(month).toList());
        assertEquals(named, streamNamedHolidays(month).toList());
        assertEquals(eves, streamHolidayEves(month).toList());
        assertEquals(observances, streamObservances(month).toList());
        assertEquals(weekends.size(), countWeekendDays(month));
        assertEquals(holidays.size(), countPublicHolidays(month));
        assertEquals(named.size(), countNamedHolidays(month));
        assertEquals(eves.size(), countHolidayEves(month));
        assertEquals(observances.size(), countObservances(month));

        for (var dates : List.of(weekendDays(month), publicHolidays(month), namedHolidays(month),
                holidayEves(month), observances(month))) {
            assertThrows(UnsupportedOperationException.class, dates::clear);
        }

        var empty = DateRange.open(MIN_DATE, MIN_DATE);
        assertTrue(weekendDays(empty).isEmpty());
        assertTrue(publicHolidays(empty).isEmpty());
        assertTrue(namedHolidays(empty).isEmpty());
        assertTrue(holidayEves(empty).isEmpty());
        assertTrue(observances(empty).isEmpty());
    }

    private static List<LocalDate> december(Integer... days) {
        return List.of(days).stream().map(d -> LocalDate.of(2026, 12, d)).toList();
    }

    @Test
    void everyEntryPointChecksItsArgument() {
        List<Function<LocalDate, ?>> dateQueries = List.of(
                SwedishCalendar::isWeekend, SwedishCalendar::isPublicHoliday,
                SwedishCalendar::isNamedHoliday, SwedishCalendar::isHolidayEve,
                SwedishCalendar::isObservance, SwedishCalendar::isWorkingDay,
                SwedishCalendar::isBankingDay, SwedishCalendar::getDateInfo,
                SwedishCalendar::getNamedHolidays, SwedishCalendar::getHolidayEves,
                SwedishCalendar::getObservances);
        for (var query : dateQueries) {
            assertThrows(NullPointerException.class, () -> query.apply(null));
            for (var bad : List.of(MIN_DATE.minusDays(1), MAX_DATE.plusDays(1),
                    LocalDate.MIN, LocalDate.MAX)) {
                assertThrows(DateTimeException.class, () -> query.apply(bad));
            }
        }
        List<Function<DateRange, ?>> rangeQueries = List.of(
                SwedishCalendar::weekendDays, SwedishCalendar::publicHolidays,
                SwedishCalendar::namedHolidays, SwedishCalendar::holidayEves,
                SwedishCalendar::observances, SwedishCalendar::countWeekendDays,
                SwedishCalendar::countPublicHolidays, SwedishCalendar::countNamedHolidays,
                SwedishCalendar::countHolidayEves, SwedishCalendar::countObservances,
                SwedishCalendar::streamWeekendDays, SwedishCalendar::streamPublicHolidays,
                SwedishCalendar::streamNamedHolidays, SwedishCalendar::streamHolidayEves,
                SwedishCalendar::streamObservances);
        for (var query : rangeQueries) {
            assertThrows(NullPointerException.class, () -> query.apply(null));
        }
    }

    @Test
    void overlappingDatesAtHistoricalTransition() {
        var whitMonday = SwedishPublicHoliday.WHIT_MONDAY;
        var nationalDay = SwedishPublicHoliday.NATIONAL_DAY;
        assertEquals(LocalDate.of(2004, 5, 31), whitMonday.getDate(2004).orElseThrow());
        assertTrue(whitMonday.getDate(2005).isEmpty());
        assertFalse(isPublicHoliday(LocalDate.of(2005, 5, 16)));
        assertTrue(nationalDay.getDate(2004).isEmpty());
        assertFalse(isNamedHoliday(LocalDate.of(2004, 6, 6)));
        assertTrue(isPublicHoliday(LocalDate.of(2004, 6, 6))); // Sunday
        assertEquals(LocalDate.of(2005, 6, 6), nationalDay.getDate(2005).orElseThrow());
        assertTrue(isNamedHoliday(LocalDate.of(2005, 6, 6)));
    }

    @Test
    void annualQueriesAgreeAtBoundsAndRejectUnsupportedYears() {
        for (var holiday : SwedishPublicHoliday.values()) {
            checkYears(holiday::getDate, holiday::getDate);
        }
        for (var eve : SwedishHolidayEve.values()) {
            checkYears(eve::getDate, eve::getDate);
        }
        for (var observance : SwedishObservance.values()) {
            checkYears(observance::getDate, observance::getDate);
        }
    }

    private static void checkYears(Function<Integer, ?> primitive, Function<Year, ?> object) {
        for (int year : List.of(1990, 2004, 2005, 9999)) {
            assertEquals(primitive.apply(year), object.apply(Year.of(year)));
        }
        for (int year : List.of(1989, 10000)) {
            assertThrows(DateTimeException.class, () -> object.apply(Year.of(year)));
            assertThrows(DateTimeException.class, () -> primitive.apply(year));
        }
        assertThrows(NullPointerException.class, () -> object.apply(null));
    }

    @Test
    void languageAloneSelectsTheDisplayName() {
        checkName(SwedishPublicHoliday.NEW_YEARS_DAY::getDisplayName, "Nyårsdagen",
                "New Year's Day");
        checkName(SwedishPublicHoliday.EPIPHANY::getDisplayName, "Trettondedag jul", "Epiphany");
        checkName(SwedishPublicHoliday.GOOD_FRIDAY::getDisplayName, "Långfredagen", "Good Friday");
        checkName(SwedishPublicHoliday.EASTER_SUNDAY::getDisplayName, "Påskdagen", "Easter Sunday");
        checkName(SwedishPublicHoliday.EASTER_MONDAY::getDisplayName, "Annandag påsk",
                "Easter Monday");
        checkName(SwedishPublicHoliday.MAY_DAY::getDisplayName, "Första maj", "May Day");
        checkName(SwedishPublicHoliday.ASCENSION_DAY::getDisplayName, "Kristi himmelsfärdsdag",
                "Ascension Day");
        checkName(SwedishPublicHoliday.WHIT_SUNDAY::getDisplayName, "Pingstdagen", "Whit Sunday");
        checkName(SwedishPublicHoliday.WHIT_MONDAY::getDisplayName, "Annandag pingst",
                "Whit Monday");
        checkName(SwedishPublicHoliday.NATIONAL_DAY::getDisplayName, "Nationaldagen",
                "National Day");
        checkName(SwedishPublicHoliday.MIDSUMMER_DAY::getDisplayName, "Midsommardagen",
                "Midsummer Day");
        checkName(SwedishPublicHoliday.ALL_SAINTS_DAY::getDisplayName, "Alla helgons dag",
                "All Saints' Day");
        checkName(SwedishPublicHoliday.CHRISTMAS_DAY::getDisplayName, "Juldagen", "Christmas Day");
        checkName(SwedishPublicHoliday.BOXING_DAY::getDisplayName, "Annandag jul", "Boxing Day");

        checkName(SwedishHolidayEve.EPIPHANY_EVE::getDisplayName, "Trettondagsafton",
                "Epiphany Eve");
        checkName(SwedishHolidayEve.EASTER_EVE::getDisplayName, "Påskafton", "Easter Eve");
        checkName(SwedishHolidayEve.WHIT_EVE::getDisplayName, "Pingstafton", "Whit Eve");
        checkName(SwedishHolidayEve.MIDSUMMER_EVE::getDisplayName, "Midsommarafton",
                "Midsummer Eve");
        checkName(SwedishHolidayEve.CHRISTMAS_EVE::getDisplayName, "Julafton", "Christmas Eve");
        checkName(SwedishHolidayEve.NEW_YEARS_EVE::getDisplayName, "Nyårsafton", "New Year's Eve");

        checkName(SwedishObservance.SHROVE_TUESDAY::getDisplayName, "Fettisdagen", "Shrove Tuesday");
        checkName(SwedishObservance.MAUNDY_THURSDAY::getDisplayName, "Skärtorsdagen",
                "Maundy Thursday");
        checkName(SwedishObservance.WALPURGIS_EVE::getDisplayName, "Valborgsmässoafton",
                "Walpurgis Eve");
        checkName(SwedishObservance.SAINT_LUCYS_DAY::getDisplayName, "Lucia", "Saint Lucy's Day");
        checkName(SwedishObservance.FIRST_SUNDAY_OF_ADVENT::getDisplayName, "Första advent",
                "First Sunday of Advent");
        checkName(SwedishObservance.SECOND_SUNDAY_OF_ADVENT::getDisplayName, "Andra advent",
                "Second Sunday of Advent");
        checkName(SwedishObservance.THIRD_SUNDAY_OF_ADVENT::getDisplayName, "Tredje advent",
                "Third Sunday of Advent");
        checkName(SwedishObservance.FOURTH_SUNDAY_OF_ADVENT::getDisplayName, "Fjärde advent",
                "Fourth Sunday of Advent");
    }

    private static void checkName(Function<Locale, String> display, String sv, String en) {
        assertEquals(sv, display.apply(Locale.of("sv")));
        assertEquals(sv, display.apply(Locale.forLanguageTag("sv-FI-u-ca-iso8601")));
        assertEquals(en, display.apply(Locale.ENGLISH));
        assertEquals(en, display.apply(Locale.UK));
        assertEquals(en, display.apply(Locale.US));
        assertThrows(IllegalArgumentException.class, () -> display.apply(Locale.ROOT));
        assertThrows(IllegalArgumentException.class, () -> display.apply(Locale.FRENCH));
        assertThrows(NullPointerException.class, () -> display.apply(null));
    }
}
