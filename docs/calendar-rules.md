# Swedish calendar rules

Use the ISO Gregorian calendar from 1990 through 9999. Record source versions, effective dates and assumptions. Project the latest known rules forward. Verify historical rules independently before claiming coverage.

## Public holidays

Use [Lag (1989:253) om allmänna helgdagar, §§ 1–2](https://www.riksdagen.se/sv/dokument-och-lagar/dokument/svensk-forfattningssamling/lag-1989253-om-allmanna-helgdagar_sfs-1989-253/) and [the 2005 transition](https://www.riksdagen.se/sv/dokument-och-lagar/dokument/betankande/nationaldagen-ny-helgdag_gs01ku6/). Every Sunday is a public holiday. Ordinary Saturdays are not. Preserve every named match. Use a documented integer Gregorian computus for Easter Sunday E.

| SwedishPublicHoliday | Swedish display name | Rule |
|---|---|---|
| NEW_YEARS_DAY | Nyårsdagen | 1 January |
| EPIPHANY | Trettondedag jul | 6 January |
| GOOD_FRIDAY | Långfredagen | E − 2 |
| EASTER_SUNDAY | Påskdagen | E |
| EASTER_MONDAY | Annandag påsk | E + 1 |
| MAY_DAY | Första maj | 1 May |
| ASCENSION_DAY | Kristi himmelsfärdsdag | E + 39 |
| WHIT_SUNDAY | Pingstdagen | E + 49 |
| WHIT_MONDAY | Annandag pingst | E + 50 through 2004 |
| NATIONAL_DAY | Nationaldagen | 6 June from 2005 |
| MIDSUMMER_DAY | Midsommardagen | Saturday on or after 20 June |
| ALL_SAINTS_DAY | Alla helgons dag | Saturday on or after 31 October |
| CHRISTMAS_DAY | Juldagen | 25 December |
| BOXING_DAY | Annandag jul | 26 December |

## SwedishHolidayEve

EPIPHANY_EVE (Trettondagsafton, 5 January), EASTER_EVE (Påskafton, E − 1), WHIT_EVE (Pingstafton, E + 48), MIDSUMMER_EVE (Midsommarafton, day before Midsummer Day), CHRISTMAS_EVE (Julafton, 24 December), NEW_YEARS_EVE (Nyårsafton, 31 December).

## SwedishObservance

SHROVE_TUESDAY (Fettisdagen, E − 47), MAUNDY_THURSDAY (Skärtorsdagen, E − 3), WALPURGIS_EVE (Valborgsmässoafton, 30 April), SAINT_LUCYS_DAY (Lucia, 13 December). FIRST_SUNDAY_OF_ADVENT, SECOND_SUNDAY_OF_ADVENT, THIRD_SUNDAY_OF_ADVENT and FOURTH_SUNDAY_OF_ADVENT are Första, Andra, Tredje and Fjärde advent. Start on the Sunday on or after 27 November and advance weekly. No other observances.

## Calendars

HOLIDAY_FREE_WEEKDAYS includes Monday to Friday except public holidays. WORKING_DAYS additionally excludes Midsummer Eve, Christmas Eve and New Year's Eve. This is a library convention. Bridge days remain eligible. BANKING_DAYS has a separate definition. Check the [Riksbank RIX-RTGS definition, p. 58](https://www.riksbank.se/globalassets/media/rix/rix-inst-rtgs/svenska/anvisningar-rix-rtgs-25-september-2023.pdf#page=58) against current and historical rules. Expected modern exclusions match WORKING_DAYS. Flag gaps in historical evidence before release. Eves and observances alone confer no public holiday status.

## README example

Link to [2 § lag (1930:173) om beräkning av lagstadgad tid](https://www.riksdagen.se/sv/dokument-och-lagar/dokument/svensk-forfattningssamling/lag-1930173-om-berakning-av-lagstadgad-tid_sfs-1930-173/). Show WORKING_DAYS.nextOrSame(start.plusWeeks(3)) for an applicable deadline. Starting 3 December 2026 gives 24 December, adjusted to 28 December. Also show Saturday, public holiday and unchanged weekday cases. Explain exceptions and caller responsibility. Provide no legal deadline API.
