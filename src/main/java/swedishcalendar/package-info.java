/**
 * Immutable Swedish calendar data for ISO dates from 1990 through 9999 inclusive.
 * All operations reject null arguments and null elements with {@link NullPointerException}.
 * A date, year or result outside the supported interval causes a
 * {@link java.time.DateTimeException}. Numeric overflow causes an {@link ArithmeticException}.
 * Collections are immutable. Date sequences are chronological and distinct.
 */
package swedishcalendar;
