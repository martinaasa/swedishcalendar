# Independent reference dates

The generator uses only Python's standard library. It consumes no Java output.
The committed dates are test inputs, so running the Java tests requires no
Python installation or network connection.

From the repository root, regenerate and compare with the committed files.

```sh
python3 src/test/resources/reference-data/generate.py
git diff --exit-code -- src/test/resources/reference-data
```

## Evidence

Sources were checked on 15 December 2026. See [calendar evidence](../../../../docs/sources.md)
for the legislative periods and limits of the banking reconstruction.

- The generator uses the [US Naval Observatory's description of Oudin's 1940 algorithm](https://aa.usno.navy.mil/faq/easter). It converts the corrected lunar and weekday terms to days after 21 March. The production implementation uses a different formulation (Meeus/Jones/Butcher).
- For 1990–2099, 110 Easter dates were read independently from the [US Census Bureau table, revised 12 September 2025](https://www.census.gov/data/software/x13as/genhol/easter-dates.html). The generator checks a pinned SHA-256 digest calculated from those published dates, each in ascending ISO `YYYY-MM-DD` form with a single LF including the last line. The later dates are calculations only.
- For 2026 and 2027, weekday bank closures are checked against the two lists from [Finance Sweden](https://www.financesweden.se/for-bankkunder/oevriga-fragor/bankfria-helgdagar-2026-och-2027/), keeping Monday to Friday dates in month-day order. The lists verify the announced schedule, without establishing actual operations.
- All other classifications are independent derivations of the rules, including the April 2005 legal change. The generator enumerates Sundays and Saturdays, indexes Sundays for Easter offsets and takes the last four Sundays before Christmas for Advent. Calendar conventions and projected dates remain assumptions even when both implementations agree.

## File format and counts

`annual.csv` covers each day of 1990–2199 (76,701 dates) and 9999
(365 dates). The status field contains one letter per day starting on
1 January. In precedence order, U represents Sunday, S Saturday, H a weekday
public holiday, E a weekday excluded by the three-eve convention and W a
working and banking day. The remaining fields use `MM-DD` or `-` for a
historically inapplicable holiday. Each event has a separate column, so
coincidences retain every applicable name. The annual rows include the
leap year 2000, the non-leap year 2100 and the May Day collision of 2008.

`easter.txt` contains one ISO Easter Sunday per year from 1990 through 9999.
Of these 8,010 dates, 211 are already covered by annual rows. Together the
two fixtures cover 84,865 distinct dates, of which 77,066 receive a full
classification check and 7,799 receive an Easter-only check.
`IndependentCalendarTest` verifies row counts, order and values. Arithmetic
invariants and property tests belong to separate evidence and do not increase
these fixture counts.
