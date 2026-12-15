package swedishcalendar;

import static org.junit.jupiter.api.Assertions.*;
import static swedishcalendar.DateRange.*;
import static swedishcalendar.SwedishCalendar.*;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.Year;
import java.time.YearMonth;
import java.util.List;
import java.util.function.BiFunction;
import org.junit.jupiter.api.Test;

class DateRangeTest {
    @Test
    void equivalentFormsAndValueSemantics() {
        var a = LocalDate.of(2000, 2, 28);
        var b = a.plusDays(2);
        var whole = closed(a, b);
        assertEquals(3, whole.lengthInDays());
        assertEquals(List.of(a, a.plusDays(1), b), whole.stream().toList());
        assertEquals(whole, closedOpen(a, b.plusDays(1)));
        assertEquals(whole, openClosed(a.minusDays(1), b));
        assertEquals(whole, open(a.minusDays(1), b.plusDays(1)));
        assertEquals(whole.hashCode(), openClosed(a.minusDays(1), b).hashCode());
        assertEquals("[2000-02-28, 2000-03-01]", whole.toString());
        assertFalse(whole.isEmpty());
        assertNotEquals(whole, closed(a, a));
        assertNotEquals(whole, closed(b, b));
        assertNotEquals(whole, null);
        assertNotEquals(whole, a);
        assertTrue(whole.contains(a));
        assertTrue(whole.contains(b));
        assertFalse(whole.contains(a.minusDays(1)));
        assertFalse(whole.contains(b.plusDays(1)));
        assertEquals(List.of(a.plusDays(1)), open(a, b).stream().toList());
        assertEquals(List.of(a, a.plusDays(1)), closedOpen(a, b).stream().toList());
        assertEquals(List.of(a.plusDays(1), b), openClosed(a, b).stream().toList());
    }

    @Test
    void fullPeriodsAndEmptyNormalisation() {
        assertEquals(ofYear(Year.of(1990)), ofYear(1990));
        assertEquals(ofMonth(YearMonth.of(9999, 12)), ofMonth(9999, 12));
        assertEquals(366, ofYear(2000).lengthInDays());
        assertEquals(365, ofYear(2100).lengthInDays());
        assertEquals(29, ofMonth(2000, 2).lengthInDays());
        assertEquals(28, ofMonth(2100, 2).lengthInDays());
        var empty = open(MIN_DATE, MIN_DATE.plusDays(1));
        assertEquals("[]", empty.toString());
        assertFalse(empty.contains(MIN_DATE));
        for (var edge : List.of(MIN_DATE, MAX_DATE)) {
            assertEquals(List.of(edge), closed(edge, edge).stream().toList());
            for (var range : List.of(open(edge, edge), openClosed(edge, edge),
                    closedOpen(edge, edge))) {
                assertTrue(range.isEmpty());
                assertEquals(0, range.lengthInDays());
                assertEquals(0, range.stream().count());
                assertEquals(empty, range);
                assertEquals(empty.hashCode(), range.hashCode());
            }
        }
        assertEquals(MAX_DATE, closed(MIN_DATE, MAX_DATE).stream().skip(
                MAX_DATE.toEpochDay() - MIN_DATE.toEpochDay()).findFirst().orElseThrow());
    }

    @Test
    void commonRangeKeysDoNotCollapseIntoOneHashBucket() {
        var dates = ofYear(2026).stream().toList();
        assertTrue(dates.stream().map(day -> closed(day, day)).map(DateRange::hashCode)
                .distinct().count() > 1);
        assertTrue(dates.stream().map(day -> closed(day, MAX_DATE)).map(DateRange::hashCode)
                .distinct().count() > 1);
    }

    @Test
    void validationPrecedesNormalisation() {
        var outside = MAX_DATE.plusDays(1);
        for (var factory : List.<BiFunction<LocalDate, LocalDate, DateRange>>of(
                DateRange::closed, DateRange::open, DateRange::openClosed, DateRange::closedOpen)) {
            assertThrows(IllegalArgumentException.class, () -> factory.apply(MAX_DATE, MIN_DATE));
            assertThrows(NullPointerException.class, () -> factory.apply(null, MIN_DATE));
            assertThrows(NullPointerException.class, () -> factory.apply(MAX_DATE, null));
            assertThrows(DateTimeException.class, () -> factory.apply(MIN_DATE.minusDays(1), MIN_DATE));
            assertThrows(DateTimeException.class, () -> factory.apply(MAX_DATE, outside));
        }
        assertThrows(NullPointerException.class, () -> ofYear(null));
        assertThrows(NullPointerException.class, () -> ofMonth(null));
        assertThrows(NullPointerException.class, () -> ofYear(2000).contains(null));
        assertThrows(DateTimeException.class, () -> ofYear(1989));
        assertThrows(DateTimeException.class, () -> ofMonth(10000, 1));
        assertThrows(DateTimeException.class, () -> ofMonth(2026, 13));
        assertThrows(DateTimeException.class, () -> open(MIN_DATE, MIN_DATE).contains(outside));
    }
}
