package swedishcalendar;

import static org.junit.jupiter.api.Assertions.*;
import static swedishcalendar.SwedishCalendar.*;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class AcceptanceTest {
    @Test
    void tenWorkingDaysAcrossChristmas() {
        var start = LocalDate.of(2026, 12, 15);
        var inclusive = LocalDate.of(2026, 12, 30);
        var exclusive = LocalDate.of(2027, 1, 4);
        assertEquals(inclusive, WORKING_DAYS.daysOnOrAfter(start, 10).getLast());
        assertEquals(exclusive, WORKING_DAYS.nextDays(start, 10).getLast());
        assertEquals(inclusive, WORKING_DAYS.nthDayOnOrAfter(start, 10));
        assertEquals(exclusive, WORKING_DAYS.plusDays(start, 10));
    }

    @Test
    void collisionsAndOrdinarySundays() {
        var date = LocalDate.of(2008, 5, 1);
        assertEquals(List.of(SwedishPublicHoliday.MAY_DAY, SwedishPublicHoliday.ASCENSION_DAY),
                List.copyOf(getNamedHolidays(date)));
        var single = DateRange.closed(date, date);
        assertEquals(1, countPublicHolidays(single));
        assertEquals(1, countNamedHolidays(single));
        var sunday = LocalDate.of(2026, 12, 13);
        assertTrue(isPublicHoliday(sunday));
        assertTrue(getNamedHolidays(sunday).isEmpty());
    }

    @Test
    void deadlineExamples() {
        assertEquals(LocalDate.of(2026, 12, 28),
                WORKING_DAYS.nextOrSame(LocalDate.of(2026, 12, 3).plusWeeks(3)));
        for (int day : List.of(24, 25, 26, 27, 28)) {
            assertEquals(LocalDate.of(2026, 12, 28),
                    WORKING_DAYS.nextOrSame(LocalDate.of(2026, 12, day)));
        }
    }
}
