package swedishcalendar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static swedishcalendar.SwedishCalendar.*;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.Year;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** Checks all dates against reference-data/annual.csv, generated independently of this library. */
class IndependentCalendarTest {
    @Test
    void easterMatchesIndependentComputusAcrossSupportedYears() throws IOException {
        var input = getClass().getResourceAsStream("/reference-data/easter.txt");
        assertNotNull(input);
        try (var rows = new BufferedReader(new InputStreamReader(input, StandardCharsets.US_ASCII))) {
            for (int year = 1990; year <= 9999; year++) {
                var expected = LocalDate.parse(rows.readLine());
                assertEquals(year, expected.getYear());
                assertEquals(Optional.of(expected), SwedishPublicHoliday.EASTER_SUNDAY.getDate(year));
            }
            assertNull(rows.readLine());
        }
    }

    @Test
    void matchesEveryDayInTheReferenceYears() throws IOException {
        var input = getClass().getResourceAsStream("/reference-data/annual.csv");
        assertNotNull(input);
        try (var rows = new BufferedReader(new InputStreamReader(input, StandardCharsets.US_ASCII))) {
            var header = rows.readLine().split(",");
            int checked = 0;
            for (int year = 1990; year <= 2199; year++) {
                checked += checkYear(year, header, rows.readLine());
            }
            assertEquals(76_701, checked);
            assertEquals(365, checkYear(9999, header, rows.readLine()));
            assertNull(rows.readLine());
        }
    }

    private static int checkYear(int year, String[] header, String row) {
        var fields = row.split(",");
        assertEquals(year, Integer.parseInt(fields[0]));
        assertEquals(header.length, fields.length);
        var status = fields[1];
        assertEquals(Year.of(year).length(), status.length());

        Map<LocalDate, List<SwedishPublicHoliday>> holidays = new HashMap<>();
        Map<LocalDate, List<SwedishHolidayEve>> eves = new HashMap<>();
        Map<LocalDate, List<SwedishObservance>> observances = new HashMap<>();
        int column = 2;
        for (var event : SwedishPublicHoliday.values()) {
            assertEquals(event.name(), header[column]);
            String field = fields[column++];
            var expected = field.equals("-") ? Optional.<LocalDate>empty()
                    : Optional.of(LocalDate.parse(year + "-" + field));
            assertEquals(expected, event.getDate(year), event.name());
            assertEquals(expected, event.getDate(Year.of(year)), event.name());
            expected.ifPresent(d -> holidays.computeIfAbsent(d, k -> new ArrayList<>()).add(event));
        }
        for (var event : SwedishHolidayEve.values()) {
            assertEquals(event.name(), header[column]);
            var date = LocalDate.parse(year + "-" + fields[column++]);
            assertEquals(date, event.getDate(year), event.name());
            assertEquals(date, event.getDate(Year.of(year)), event.name());
            eves.computeIfAbsent(date, k -> new ArrayList<>()).add(event);
        }
        for (var event : SwedishObservance.values()) {
            assertEquals(event.name(), header[column]);
            var date = LocalDate.parse(year + "-" + fields[column++]);
            assertEquals(date, event.getDate(year), event.name());
            assertEquals(date, event.getDate(Year.of(year)), event.name());
            observances.computeIfAbsent(date, k -> new ArrayList<>()).add(event);
        }
        assertEquals(header.length, column);
        for (int i = 0; i < status.length(); i++) {
            var date = LocalDate.ofYearDay(year, i + 1);
            checkDay(date, status.charAt(i), holidays.getOrDefault(date, List.of()),
                    eves.getOrDefault(date, List.of()), observances.getOrDefault(date, List.of()));
        }
        return status.length();
    }

    private static void checkDay(LocalDate date, char status, List<SwedishPublicHoliday> holidays,
            List<SwedishHolidayEve> eves, List<SwedishObservance> observances) {
        var info = getDateInfo(date);
        String label = date.toString();
        boolean weekend = status == 'U' || status == 'S';
        boolean publicHoliday = status == 'U' || !holidays.isEmpty();
        assertEquals(date, info.date(), label);
        assertEquals(date.getDayOfWeek(), info.dayOfWeek(), label);
        assertEquals(holidays, List.copyOf(info.namedHolidays()), label);
        assertEquals(eves, List.copyOf(info.holidayEves()), label);
        assertEquals(observances, List.copyOf(info.observances()), label);
        assertEquals(weekend, info.isWeekend(), label);
        assertEquals(publicHoliday, info.isPublicHoliday(), label);
        assertEquals(!holidays.isEmpty(), info.isNamedHoliday(), label);
        assertEquals(!eves.isEmpty(), info.isHolidayEve(), label);
        assertEquals(!observances.isEmpty(), info.isObservance(), label);
        assertEquals(holidays, List.copyOf(getNamedHolidays(date)), label);
        assertEquals(eves, List.copyOf(getHolidayEves(date)), label);
        assertEquals(observances, List.copyOf(getObservances(date)), label);
        assertEquals(weekend, isWeekend(date), label);
        assertEquals(publicHoliday, isPublicHoliday(date), label);
        assertEquals(!holidays.isEmpty(), isNamedHoliday(date), label);
        assertEquals(!eves.isEmpty(), isHolidayEve(date), label);
        assertEquals(!observances.isEmpty(), isObservance(date), label);
        assertEquals(status == 'W' || status == 'E', HOLIDAY_FREE_WEEKDAYS.includes(date), label);
        assertEquals(status == 'W', isWorkingDay(date), label);
        assertEquals(status == 'W', WORKING_DAYS.includes(date), label);
        assertEquals(status == 'W', isBankingDay(date), label);
        assertEquals(status == 'W', BANKING_DAYS.includes(date), label);
    }
}
