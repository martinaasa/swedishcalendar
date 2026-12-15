package swedishcalendar;

import static org.junit.jupiter.api.Assertions.*;
import static swedishcalendar.SwedishCalendar.*;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Checks navigation against sorted selections. Classification has its own fixture tests. */
class NavigationTest {
    @Test
    void everyDayFrom1990Through2199() {
        var end = LocalDate.of(2200, 1, 1);
        for (var calendar : List.of(WORKING_DAYS, BANKING_DAYS, HOLIDAY_FREE_WEEKDAYS)) {
            var sequence = calendar.dates(DateRange.closed(MIN_DATE, end.plusDays(20)));
            int position = 0;
            for (var date = MIN_DATE; date.isBefore(end); date = date.plusDays(1)) {
                var onOrAfter = sequence.get(position);
                boolean included = date.equals(onOrAfter);
                int after = included ? position + 1 : position;
                assertEquals(onOrAfter, calendar.nextOrSame(date));
                assertEquals(onOrAfter, calendar.nextOrSame(onOrAfter));
                assertEquals(sequence.get(after), calendar.next(date));
                assertEquals(sequence.get(position + 2), calendar.nthDayOnOrAfter(date, 3));
                assertEquals(sequence.subList(position, position + 3),
                        calendar.daysOnOrAfter(date, 3));
                assertEquals(sequence.subList(after, after + 3), calendar.nextDays(date, 3));
                if (position >= 3) {
                    assertEquals(sequence.get(position - 1), calendar.previous(date));
                    assertEquals(sequence.get(after - 1), calendar.previousOrSame(date));
                    assertEquals(sequence.get(after - 3), calendar.nthDayOnOrBefore(date, 3));
                    assertEquals(sequence.subList(after - 3, after), calendar.daysOnOrBefore(date, 3));
                    assertEquals(sequence.subList(position - 3, position), calendar.previousDays(date, 3));
                }
                if (included) {
                    assertEquals(date, calendar.minusDays(calendar.plusDays(date, 2), 2));
                    if (position >= 2) {
                        assertEquals(date, calendar.plusDays(calendar.minusDays(date, 2), 2));
                    }
                }
                var split = date.plusDays(2);
                var fence = date.plusDays(5);
                var range = DateRange.closedOpen(date, fence);
                long count = calendar.count(range);
                assertEquals(calendar.dates(range).size(), count);
                assertEquals(calendar.count(DateRange.closedOpen(date, split))
                        + calendar.count(DateRange.closedOpen(split, fence)), count);
                position = after;
            }
            assertEquals(position, calendar.count(DateRange.closedOpen(MIN_DATE, end)));
        }
    }
}
