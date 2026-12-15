package swedishcalendar;

import static org.junit.jupiter.api.Assertions.*;
import static swedishcalendar.SwedishCalendar.*;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class BusinessCalendarTest {
    private static final LocalDate FRI = LocalDate.of(2026, 12, 18);
    private static final LocalDate SAT = FRI.plusDays(1);
    private static final LocalDate MON = FRI.plusDays(3);
    private static final BusinessCalendar DAYS = WORKING_DAYS;

    @Test
    void searchesBothWaysAndAdjusts() {
        assertEquals(MON, DAYS.next(FRI));
        assertEquals(FRI, DAYS.previous(MON));
        assertEquals(MON, DAYS.nextOrSame(SAT));
        assertEquals(FRI, DAYS.previousOrSame(SAT));
        assertEquals(MON, DAYS.nextOrSame(MON));
        assertEquals(FRI, DAYS.previousOrSame(FRI));
        assertEquals(SAT, DAYS.plusDays(SAT, 0));
        assertEquals(SAT, DAYS.minusDays(SAT, 0));
        assertEquals(FRI, DAYS.plusDays(SAT, -1));
        assertEquals(MON, DAYS.minusDays(SAT, -1));
        assertEquals(FRI, DAYS.minusDays(MON, 1));
        for (LocalDate day : List.of(FRI, SAT, MON)) {
            var calendar = DAYS.including(SAT).excluding(MON);
            assertEquals(calendar.next(day), day.with(calendar.next()));
            assertEquals(calendar.previous(day), day.with(calendar.previous()));
            assertEquals(calendar.nextOrSame(day), day.with(calendar.nextOrSame()));
            assertEquals(calendar.previousOrSame(day), day.with(calendar.previousOrSame()));
            for (long offset : List.of(-5L, 0L, 4L)) {
                assertEquals(calendar.plusDays(day, offset), day.with(calendar.plusDays(offset)));
                assertEquals(calendar.minusDays(day, offset), day.with(calendar.minusDays(offset)));
            }
        }
    }

    @Test
    void chronologicalListsAndRanges() {
        var pair = List.of(FRI, MON);
        assertEquals(pair, DAYS.nextDays(FRI.minusDays(1), 2));
        assertEquals(pair, DAYS.previousDays(MON.plusDays(1), 2));
        assertEquals(pair, DAYS.daysOnOrAfter(FRI, 2));
        assertEquals(pair, DAYS.daysOnOrBefore(MON, 2));
        assertEquals(List.of(FRI), DAYS.daysOnOrBefore(SAT, 1));
        assertEquals(List.of(MON), DAYS.daysOnOrAfter(SAT, 1));
        assertEquals(List.of(), DAYS.nextDays(MAX_DATE, 0));
        assertEquals(List.of(), DAYS.previousDays(MIN_DATE, 0));
        assertEquals(List.of(), DAYS.daysOnOrAfter(MAX_DATE, 0));
        assertEquals(List.of(), DAYS.daysOnOrBefore(MIN_DATE, 0));
        var range = DateRange.closed(FRI, MON);
        assertEquals(pair, DAYS.dates(range));
        assertEquals(pair, DAYS.stream(range).toList());
        assertEquals(2, DAYS.count(range));
        assertEquals(Optional.of(FRI), DAYS.first(range));
        assertEquals(Optional.of(MON), DAYS.last(range));
        assertThrows(UnsupportedOperationException.class, () -> DAYS.dates(range).clear());
        assertThrows(UnsupportedOperationException.class, () -> DAYS.previousDays(SAT, 2).clear());
        for (var empty : List.of(DateRange.open(FRI, MON), DateRange.open(FRI, FRI))) {
            assertEquals(0, DAYS.count(empty));
            assertTrue(DAYS.dates(empty).isEmpty());
            assertTrue(DAYS.first(empty).isEmpty());
            assertTrue(DAYS.last(empty).isEmpty());
        }
    }

    @Test
    void overridesArePersistentAtomicAndDefensive() {
        LocalDate[] included = {SAT, FRI, SAT};
        var excluded = new ArrayList<>(List.of(MON, MON));
        var custom = DAYS.including(included).excluding(excluded);
        included[0] = MON;
        excluded.clear();
        assertTrue(custom.includes(SAT));
        assertFalse(custom.includes(MON));
        assertTrue(custom.including(SAT).includes(SAT));
        assertFalse(custom.excluding(MON).includes(MON));
        assertFalse(DAYS.includes(SAT));
        assertTrue(DAYS.includes(MON));
        assertTrue(isWeekend(SAT));
        assertTrue(isWorkingDay(MON));
        var ex = assertThrows(IllegalArgumentException.class,
                () -> custom.excluding(SAT, FRI.minusDays(1), FRI, SAT));
        assertTrue(ex.getMessage().contains("[2026-12-18, 2026-12-19]"));
        assertTrue(custom.includes(FRI.minusDays(1)));
        assertThrows(IllegalArgumentException.class, () -> custom.including(List.of(MON)));
        assertThrows(IllegalArgumentException.class, () -> DAYS.excluding(SAT).including(SAT));
        assertThrows(IllegalArgumentException.class, () -> DAYS.including(FRI).excluding(FRI));
        assertTrue(DAYS.including(MIN_DATE).includes(MIN_DATE));
        assertFalse(DAYS.including().excluding().includes(MIN_DATE));
    }

    @Test
    void nullsAndInvalidInputs() {
        assertThrows(NullPointerException.class, () -> DAYS.including((LocalDate[]) null));
        assertThrows(NullPointerException.class, () -> DAYS.excluding((LocalDate[]) null));
        assertThrows(NullPointerException.class, () -> DAYS.including((Collection<LocalDate>) null));
        assertThrows(NullPointerException.class, () -> DAYS.excluding((Collection<LocalDate>) null));
        assertThrows(NullPointerException.class, () -> DAYS.including(SAT, null));
        assertThrows(NullPointerException.class, () -> DAYS.excluding(Arrays.asList(SAT, null)));
        assertThrows(NullPointerException.class, () -> DAYS.includes(null));
        assertThrows(NullPointerException.class, () -> DAYS.previous(null));
        assertThrows(NullPointerException.class, () -> DAYS.next(null));
        assertThrows(NullPointerException.class, () -> DAYS.nextOrSame(null));
        assertThrows(NullPointerException.class, () -> DAYS.previousOrSame(null));
        assertThrows(NullPointerException.class, () -> DAYS.plusDays(null, 0));
        assertThrows(NullPointerException.class, () -> DAYS.minusDays(null, 0));
        assertThrows(NullPointerException.class, () -> DAYS.nthDayOnOrAfter(null, 1));
        assertThrows(NullPointerException.class, () -> DAYS.nthDayOnOrBefore(null, 1));
        assertThrows(NullPointerException.class, () -> DAYS.nextDays(null, 0));
        assertThrows(NullPointerException.class, () -> DAYS.previousDays(null, 0));
        assertThrows(NullPointerException.class, () -> DAYS.daysOnOrAfter(null, 0));
        assertThrows(NullPointerException.class, () -> DAYS.daysOnOrBefore(null, 0));
        assertThrows(NullPointerException.class, () -> DAYS.dates(null));
        assertThrows(NullPointerException.class, () -> DAYS.count(null));
        assertThrows(NullPointerException.class, () -> DAYS.stream(null));
        assertThrows(NullPointerException.class, () -> DAYS.first(null));
        assertThrows(NullPointerException.class, () -> DAYS.last(null));
        assertThrows(IllegalArgumentException.class, () -> DAYS.nextDays(FRI, -1));
        assertThrows(IllegalArgumentException.class, () -> DAYS.previousDays(FRI, -1));
        assertThrows(IllegalArgumentException.class, () -> DAYS.daysOnOrAfter(FRI, -1));
        assertThrows(IllegalArgumentException.class, () -> DAYS.daysOnOrBefore(FRI, -1));
        assertThrows(IllegalArgumentException.class, () -> DAYS.nthDayOnOrAfter(FRI, 0));
        assertThrows(IllegalArgumentException.class, () -> DAYS.nthDayOnOrBefore(FRI, -1));
    }

    @Test
    void boundsAndOverflow() {
        var outside = MIN_DATE.minusDays(1);
        assertThrows(DateTimeException.class, () -> DAYS.including(outside));
        assertThrows(DateTimeException.class, () -> DAYS.excluding(MAX_DATE.plusDays(1)));
        assertThrows(DateTimeException.class, () -> DAYS.includes(outside));
        assertThrows(DateTimeException.class, () -> DAYS.next(outside));
        assertThrows(DateTimeException.class, () -> DAYS.plusDays(outside, 0));
        assertThrows(DateTimeException.class, () -> DAYS.daysOnOrAfter(outside, 0));
        assertThrows(DateTimeException.class, () -> DAYS.previous(MIN_DATE));
        assertThrows(DateTimeException.class, () -> DAYS.next(MAX_DATE));
        assertThrows(DateTimeException.class, () -> DAYS.previousOrSame(MIN_DATE));
        assertThrows(DateTimeException.class, () -> DAYS.nextOrSame(MAX_DATE));
        assertThrows(DateTimeException.class, () -> MAX_DATE.with(DAYS.next()));
        assertThrows(DateTimeException.class, () -> DAYS.previousDays(MIN_DATE.plusDays(1), 1));
        assertThrows(DateTimeException.class, () -> DAYS.nextDays(MAX_DATE.minusDays(1), 1));
        assertThrows(DateTimeException.class, () -> DAYS.plusDays(FRI, Long.MAX_VALUE));
        assertThrows(DateTimeException.class, () -> DAYS.minusDays(FRI, Long.MAX_VALUE));
        assertThrows(ArithmeticException.class, () -> DAYS.plusDays(FRI, Long.MIN_VALUE));
        assertThrows(ArithmeticException.class, () -> DAYS.minusDays(FRI, Long.MIN_VALUE));
        assertThrows(DateTimeException.class, () -> DAYS.nthDayOnOrAfter(FRI, Long.MAX_VALUE));
        assertThrows(IllegalArgumentException.class, () -> DAYS.nthDayOnOrBefore(FRI, Long.MIN_VALUE));
        assertThrows(DateTimeException.class, () -> DAYS.nextDays(MIN_DATE, Integer.MAX_VALUE));
        assertThrows(DateTimeException.class, () -> DAYS.previousDays(MAX_DATE, Integer.MAX_VALUE));
        assertThrows(DateTimeException.class, () -> DAYS.daysOnOrBefore(MAX_DATE, 2_500_000));
        var edges = DAYS.including(MIN_DATE, MAX_DATE);
        assertEquals(MIN_DATE, edges.previous(MIN_DATE.plusDays(1)));
        assertEquals(MAX_DATE, edges.next(MAX_DATE.minusDays(1)));
        assertEquals(MAX_DATE, edges.nthDayOnOrAfter(MAX_DATE, 1));
        assertEquals(MIN_DATE, edges.nthDayOnOrBefore(MIN_DATE, 1));
    }

    @Test
    void fullYearsAgreeWithEnumerationIncludingLeapDaysCollisionsAndOverrides() {
        var range = DateRange.closed(MIN_DATE, LocalDate.of(2101, 12, 31));
        var customised = DAYS.including(LocalDate.of(2008, 5, 1), FRI, MIN_DATE)
                .excluding(MON, SAT, LocalDate.of(2025, 12, 31))
                .excluding(DateRange.ofYear(2098).stream().toList())
                .including(DateRange.ofYear(2099).stream().toList());
        for (var calendar : List.of(DAYS, HOLIDAY_FREE_WEEKDAYS, customised)) {
            var expected = calendar.dates(range);
            for (int n : List.of(366, 367, 1000, expected.size())) {
                assertEquals(expected.get(n - 1), calendar.nthDayOnOrAfter(MIN_DATE, n));
                assertEquals(expected.get(expected.size() - n),
                        calendar.nthDayOnOrBefore(LocalDate.of(2101, 12, 31), n));
            }
        }
    }

    @Test
    void allDaysOfALeapYearCanBeEligible() {
        var days = DateRange.ofYear(2000).stream().toList();
        var all = DAYS.including(days);
        assertEquals(days.getLast(), all.nthDayOnOrAfter(days.getFirst(), 366));
        assertEquals(days.getFirst(), all.nthDayOnOrBefore(days.getLast(), 366));
        assertEquals(all.next(days.getLast()), all.nthDayOnOrAfter(days.getFirst(), 367));
        assertEquals(all.previous(days.getFirst()), all.nthDayOnOrBefore(days.getLast(), 367));
    }

    @Test
    void concurrentReadersShareAnImmutableCalendar() throws Exception {
        var calendar = DAYS.including(SAT).excluding(MON);
        try (var pool = Executors.newFixedThreadPool(4)) {
            var results = IntStream.range(0, 100).mapToObj(i -> pool.submit(() -> {
                assertTrue(getDateInfo(SAT).isWeekend());
                assertEquals(List.of(FRI, SAT), calendar.daysOnOrBefore(MON, 2));
                return calendar.next(SAT);
            })).toList();
            for (var result : results) {
                assertEquals(MON.plusDays(1), result.get());
            }
        }
    }
}
