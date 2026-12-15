"""Generate deterministic independent test data with Python 3 and its standard library."""

import hashlib
from datetime import date, timedelta
from pathlib import Path


def easter(year):
    """Oudin's ecclesiastical calculation as given by the US Naval Observatory."""
    century = year // 100
    cycle = year % 19
    correction = (century - 17) // 25
    i = (century - century // 4 - (century - correction) // 3 + 19 * cycle + 15) % 30
    if i == 29 or (i == 28 and cycle >= 11):
        i -= 1
    j = (year + year // 4 + i + 2 - century + century // 4) % 7
    return date(year, 3, 21) + timedelta(days=7 + i - j)


def published_checks():
    # Digest of the 110 independently published Census dates. See README.md.
    expected = "f7573280e096856b5ce90b1937a13a2656c3283d5b7ad604c268b63319939e36"
    dates = "".join(f"{easter(year)}\n" for year in range(1990, 2100))
    if hashlib.sha256(dates.encode("ascii")).hexdigest() != expected:
        raise ValueError("Check Easter against the US Census Bureau table")


def records(year):
    jan = date(year, 1, 1)
    dec = date(year, 12, 31)
    days = [jan + timedelta(days=i) for i in range((dec - jan).days + 1)]
    sundays = [d for d in days if d.weekday() == 6]
    saturdays = [d for d in days if d.weekday() == 5]
    sunday = easter(year)
    week = sundays.index(sunday)
    midsummer = next(d for d in saturdays if d >= date(year, 6, 20))
    christmas = date(year, 12, 25)
    advent = [d for d in sundays if d < christmas][-4:]
    day = timedelta(days=1)
    holidays = {
        "NEW_YEARS_DAY": jan,
        "EPIPHANY": date(year, 1, 6),
        "GOOD_FRIDAY": sunday - 2 * day,
        "EASTER_SUNDAY": sunday,
        "EASTER_MONDAY": sunday + day,
        "MAY_DAY": date(year, 5, 1),
        "ASCENSION_DAY": sundays[week + 6] - 3 * day,
        "WHIT_SUNDAY": sundays[week + 7],
        "WHIT_MONDAY": sundays[week + 7] + day if year < 2005 else None,
        "NATIONAL_DAY": date(year, 6, 6) if year >= 2005 else None,
        "MIDSUMMER_DAY": midsummer,
        "ALL_SAINTS_DAY": next(d for d in saturdays if d >= date(year, 10, 31)),
        "CHRISTMAS_DAY": christmas,
        "BOXING_DAY": christmas + day,
    }
    eves = {
        "EPIPHANY_EVE": holidays["EPIPHANY"] - day,
        "EASTER_EVE": sunday - day,
        "WHIT_EVE": holidays["WHIT_SUNDAY"] - day,
        "MIDSUMMER_EVE": midsummer - day,
        "CHRISTMAS_EVE": christmas - day,
        "NEW_YEARS_EVE": dec,
    }
    observances = {
        "SHROVE_TUESDAY": sundays[week - 7] + 2 * day,
        "MAUNDY_THURSDAY": holidays["GOOD_FRIDAY"] - day,
        "WALPURGIS_EVE": holidays["MAY_DAY"] - day,
        "SAINT_LUCYS_DAY": date(year, 12, 13),
        "FIRST_SUNDAY_OF_ADVENT": advent[0],
        "SECOND_SUNDAY_OF_ADVENT": advent[1],
        "THIRD_SUNDAY_OF_ADVENT": advent[2],
        "FOURTH_SUNDAY_OF_ADVENT": advent[3],
    }

    # Independent weekday closures from Finance Sweden's 2026 and 2027 lists.
    business_eves = {midsummer - day, christmas - day, dec}
    closed = set(holidays.values()) | business_eves
    published = {
        2026: "0101 0106 0403 0406 0501 0514 0619 1224 1225 1231",
        2027: "0101 0106 0326 0329 0506 0625 1224 1231",
    }
    if year in published:
        dates = " ".join(d.strftime("%m%d") for d in days if d.weekday() < 5 and d in closed)
        if dates != published[year]:
            raise ValueError(f"Check closures for {year} against Finance Sweden")

    def status(d):
        if d.weekday() == 6:
            return "U"
        if d.weekday() == 5:
            return "S"
        if d in holidays.values():
            return "H"
        if d in business_eves:
            return "E"
        return "W"

    events = {**holidays, **eves, **observances}
    if year == 1990:
        yield ",".join(["year", "status", *events])
    fields = [d.strftime("%m-%d") if d else "-" for d in events.values()]
    yield ",".join([str(year), "".join(map(status, days)), *fields])


if __name__ == "__main__":
    published_checks()
    rows = (line for y in [*range(1990, 2200), 9999] for line in records(y))
    Path(__file__).with_name("annual.csv").write_bytes(
        "".join(line + "\n" for line in rows).encode("ascii")
    )
    Path(__file__).with_name("easter.txt").write_bytes(
        "".join(f"{easter(y)}\n" for y in range(1990, 10000)).encode("ascii")
    )
