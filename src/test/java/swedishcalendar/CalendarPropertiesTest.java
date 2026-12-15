package swedishcalendar;

import static org.junit.jupiter.api.Assertions.*;
import static swedishcalendar.SwedishCalendar.*;

import java.time.LocalDate;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.IntRange;

class CalendarPropertiesTest {
    @Property(tries = 500, seed = "199020052100")
    void partitionAndOffsetLaws(@ForAll @IntRange(min = 2000, max = 9989) int year,
            @ForAll @IntRange(min = 1, max = 365) int day,
            @ForAll @IntRange(min = -1100, max = 1100) int offset) {
        LocalDate date = LocalDate.ofYearDay(year, day);
        var calendar = WORKING_DAYS.including(date).excluding(date.plusDays(1));
        var selected = calendar.plusDays(date, offset);
        assertEquals(date, calendar.minusDays(selected, offset));
        var a = offset < 0 ? selected : date;
        var b = offset < 0 ? date : selected;
        var whole = DateRange.closed(a, b);
        assertEquals(Math.abs(offset) + 1, calendar.count(whole));
        var midpoint = a.plusDays(whole.lengthInDays() / 2);
        assertEquals(countPublicHolidays(whole),
                countPublicHolidays(DateRange.closedOpen(a, midpoint))
                + countPublicHolidays(DateRange.closed(midpoint, b)));
    }
}
