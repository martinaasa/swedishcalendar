package measurement;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.List;
import swedishcalendar.BusinessCalendar;
import swedishcalendar.DateRange;

/** Closed experiment over a century. Day indices and end-exclusive bounds are internal. */
abstract class Strategy {
    static final LocalDate START = LocalDate.of(2000, 1, 1);
    static final int SIZE = index(START.plusYears(100));

    enum Kind {
        DIRECT, ANNUAL, BITS, PREFIX, API;

        Strategy build(BusinessCalendar calendar) {
            return switch (this) {
                case DIRECT -> new Direct(calendar);
                case API -> new Library(calendar);
                case ANNUAL -> new Annual(calendar);
                case BITS -> new Bits(calendar);
                case PREFIX -> new Prefix(calendar);
            };
        }
    }

    static int index(LocalDate date) {
        return Math.toIntExact(date.toEpochDay() - START.toEpochDay());
    }

    abstract boolean includes(int day);

    // Primitive index storage in bytes, excluding object headers, references and alignment.
    abstract int payload();

    int count(int start, int end) {
        int result = 0;
        for (int i = start; i < end; i++) {
            if (includes(i)) {
                result++;
            }
        }
        return result;
    }

    int step(int day, int direction) {
        do {
            day += direction;
        } while (day >= 0 && day < SIZE && !includes(day));
        return day;
    }

    int add(int day, int offset) {
        int sign = Integer.signum(offset);
        for (int i = 0; i < Math.abs(offset); i++) {
            day = step(day, sign);
        }
        return day;
    }

    List<LocalDate> dates(int start, int end) {
        List<LocalDate> result = new ArrayList<>();
        for (int day = start; day < end; day++) {
            if (includes(day)) {
                result.add(START.plusDays(day));
            }
        }
        return List.copyOf(result);
    }

    private static class Direct extends Strategy {
        final BusinessCalendar calendar;

        Direct(BusinessCalendar calendar) {
            this.calendar = calendar;
        }

        @Override boolean includes(int day) {
            return calendar.includes(START.plusDays(day));
        }

        @Override int payload() {
            return 0;
        }
    }

    private static final class Library extends Direct {
        Library(BusinessCalendar calendar) {
            super(calendar);
        }

        @Override int count(int start, int end) {
            return Math.toIntExact(calendar.count(range(start, end)));
        }

        @Override List<LocalDate> dates(int start, int end) {
            return calendar.dates(range(start, end));
        }

        @Override int add(int day, int offset) {
            return index(calendar.plusDays(START.plusDays(day), offset));
        }

        private DateRange range(int start, int end) {
            return DateRange.closedOpen(START.plusDays(start), START.plusDays(end));
        }
    }

    private static final class Annual extends Strategy {
        private final boolean[][] years = new boolean[100][];

        Annual(BusinessCalendar calendar) {
            for (int y = 0; y < years.length; y++) {
                LocalDate first = START.plusYears(y);
                boolean[] year = new boolean[first.lengthOfYear()];
                for (int i = 0; i < year.length; i++) {
                    year[i] = calendar.includes(first.plusDays(i));
                }
                years[y] = year;
            }
        }

        @Override boolean includes(int day) {
            LocalDate date = START.plusDays(day);
            return years[date.getYear() - START.getYear()][date.getDayOfYear() - 1];
        }

        @Override int payload() {
            return Arrays.stream(years).mapToInt(year -> year.length).sum();
        }

        @Override int count(int start, int end) {
            LocalDate date = START.plusDays(start);
            int year = date.getYear() - START.getYear();
            int offset = date.getDayOfYear() - 1;
            int result = 0;
            while (start < end) {
                boolean[] block = years[year++];
                int limit = Math.min(offset + end - start, block.length);
                start += limit - offset;
                for (int i = offset; i < limit; i++) {
                    if (block[i]) {
                        result++;
                    }
                }
                offset = 0;
            }
            return result;
        }
    }

    private static final class Bits extends Strategy {
        private final BitSet days = new BitSet(SIZE);

        Bits(BusinessCalendar calendar) {
            for (int i = 0; i < SIZE; i++) {
                if (calendar.includes(START.plusDays(i))) {
                    days.set(i);
                }
            }
        }

        @Override boolean includes(int day) {
            return days.get(day);
        }

        @Override int payload() {
            return days.size() / Byte.SIZE;
        }

        @Override int count(int start, int end) {
            return days.get(start, end).cardinality();
        }

        @Override int step(int day, int direction) {
            return direction < 0 ? days.previousSetBit(day - 1) : days.nextSetBit(day + 1);
        }

        @Override List<LocalDate> dates(int start, int end) {
            List<LocalDate> result = new ArrayList<>();
            for (int i = days.nextSetBit(start); i >= 0 && i < end; i = days.nextSetBit(i + 1)) {
                result.add(START.plusDays(i));
            }
            return List.copyOf(result);
        }
    }

    private static final class Prefix extends Strategy {
        private final int[] sums = new int[SIZE + 1];

        Prefix(BusinessCalendar calendar) {
            for (int i = 0; i < SIZE; i++) {
                sums[i + 1] = sums[i] + (calendar.includes(START.plusDays(i)) ? 1 : 0);
            }
        }

        @Override boolean includes(int day) {
            return sums[day + 1] > sums[day];
        }

        @Override int payload() {
            return sums.length * Integer.BYTES;
        }

        @Override int count(int start, int end) {
            return sums[end] - sums[start];
        }

        @Override int add(int day, int offset) {
            if (offset == 0) {
                return day;
            }
            int rank = offset > 0 ? sums[day + 1] + offset : sums[day] + offset + 1;
            int low = 0;
            int high = SIZE;
            while (low < high) {
                int middle = (low + high) >>> 1;
                if (sums[middle + 1] < rank) {
                    low = middle + 1;
                } else {
                    high = middle;
                }
            }
            return low;
        }
    }
}
