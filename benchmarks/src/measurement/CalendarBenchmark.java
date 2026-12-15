package measurement;

import static measurement.Strategy.SIZE;
import static measurement.Strategy.START;
import static measurement.Strategy.index;
import static swedishcalendar.SwedishCalendar.WORKING_DAYS;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Threads;
import swedishcalendar.BusinessCalendar;
import swedishcalendar.DateRange;

@BenchmarkMode({Mode.Throughput, Mode.AverageTime})
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@State(Scope.Benchmark)
public class CalendarBenchmark {
    private static final int MIDDLE = index(LocalDate.of(2050, 1, 1));

    public enum Span {
        DAY(1), WEEK(7), MONTH(31), YEAR(366), DECADE(index(START.plusYears(10))), CENTURY(SIZE);

        final int length;

        Span(int length) {
            this.length = length;
        }
    }

    @State(Scope.Thread)
    public static class Cursor {
        int position;

        int next() {
            position = (position + 37) % SIZE;
            return position;
        }
    }

    @State(Scope.Benchmark)
    public static class Window {
        @Param
        public Span span;
    }

    @State(Scope.Benchmark)
    public static class Distance {
        @Param({"1", "10000"})
        public int offset;
    }

    @Param({"DIRECT", "ANNUAL", "BITS", "PREFIX", "API"})
    public String method;

    private Strategy.Kind kind;
    private Strategy warm;

    @Setup
    public void prepare() {
        kind = Strategy.Kind.valueOf(method);
        warm = kind.build(WORKING_DAYS);
    }

    @Benchmark
    public boolean classify(Cursor cursor) {
        return warm.includes(cursor.next());
    }

    @Benchmark
    @Threads(4)
    public boolean concurrent(Cursor cursor) {
        return warm.includes(cursor.next());
    }

    @Benchmark
    public int count(Window window) {
        return warm.count(0, window.span.length);
    }

    @Benchmark
    public List<LocalDate> enumerate(Window window) {
        return warm.dates(0, window.span.length);
    }

    @Benchmark
    public LocalDate forward(Distance distance) {
        return START.plusDays(warm.add(MIDDLE, distance.offset));
    }

    @Benchmark
    public LocalDate backward(Distance distance) {
        return START.plusDays(warm.add(MIDDLE, -distance.offset));
    }

    @Benchmark
    public int annualTotals() {
        int checksum = 0;
        int from = 0;
        for (int year = 1; year <= 100; year++) {
            int to = index(START.plusYears(year));
            checksum = 31 * checksum + warm.count(from, to);
            from = to;
        }
        return checksum;
    }

    @Benchmark
    public int coldCount() {
        return kind.build(WORKING_DAYS).count(0, SIZE);
    }

    private static BusinessCalendar customised() {
        return WORKING_DAYS.including(START).excluding(START.plusDays(2));
    }

    @Benchmark
    public Object customise() {
        return kind.build(customised());
    }

    private static void equal(Object expected, Object result) {
        if (!expected.equals(result)) {
            throw new AssertionError("Expected " + expected + ", got " + result);
        }
    }

    /** Refuse to time a strategy unless its measured inputs agree with the library. */
    public static void main(String[] args) {
        for (Strategy.Kind kind : Strategy.Kind.values()) {
            CalendarBenchmark trial = new CalendarBenchmark();
            trial.method = kind.name();
            trial.prepare();
            Strategy custom = (Strategy) trial.customise();
            BusinessCalendar overrides = customised();
            for (int day = 0; day < SIZE; day++) {
                LocalDate date = START.plusDays(day);
                equal(WORKING_DAYS.includes(date), trial.warm.includes(day));
                equal(overrides.includes(date), custom.includes(day));
            }
            int checksum = 0;
            for (int y = 0; y < 100; y++) {
                int count = Math.toIntExact(WORKING_DAYS.count(DateRange.ofYear(2000 + y)));
                equal(count, trial.warm.count(index(START.plusYears(y)), index(START.plusYears(y + 1))));
                checksum = 31 * checksum + count;
            }
            equal(checksum, trial.annualTotals());
            for (Span span : Span.values()) {
                Window window = new Window();
                window.span = span;
                List<LocalDate> expected = WORKING_DAYS.dates(DateRange.closedOpen(START, START.plusDays(span.length)));
                equal(expected, trial.enumerate(window));
                equal(expected.size(), trial.count(window));
                if (span == Span.CENTURY) {
                    equal(expected.size(), trial.coldCount());
                }
            }
            for (int offset : new int[] {1, 10000}) {
                Distance distance = new Distance();
                distance.offset = offset;
                LocalDate pivot = START.plusDays(MIDDLE);
                equal(WORKING_DAYS.plusDays(pivot, offset), trial.forward(distance));
                equal(WORKING_DAYS.minusDays(pivot, offset), trial.backward(distance));
            }
            System.out.printf("%s verified for %,d days, index payload %,d bytes%n",
                    kind, SIZE, trial.warm.payload());
        }
    }
}
