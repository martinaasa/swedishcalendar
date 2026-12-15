# Calendar evidence

Checked on 15 December 2026 against the [rule specification](calendar-rules.md).
The calendar uses Swedish civil dates in the Gregorian calendar. The upper
bound of 9999 is a calculation limit. Dates beyond the evidence below project
the same rules forward and may change with future legislation or practice.

## Public holidays

| Period | Evidence and consequence |
| --- | --- |
| From 1 January 1990 | [1988/89:KU29](https://www.riksdagen.se/sv/dokument-och-lagar/dokument/betankande/allmanna-helgdagar_gc01ku29/) gives the original provisions. [1997/98:KU9](https://www.riksdagen.se/sv/dokument-och-lagar/dokument/betankande/allmanna-helgdagar-m-m_gl01ku9/html/) confirms commencement and the old list, including Whit Monday. |
| From 1 April 2005 | [SFS 2004:1320, enacted text](https://rkrattsdb.gov.se/SFSdoc/04/041320.PDF) and [2004/05:KU6, decision of 1 December 2004](https://www.riksdagen.se/sv/dokument-och-lagar/dokument/betankande/nationaldagen-ny-helgdag_gs01ku6/) replace Whit Monday with National Day. The change can be applied by year because both affected dates in 2005, 16 May and 6 June, came after commencement. |
| Current consolidation through SFS 2004:1320 | [Lag (1989:253) om allmänna helgdagar, §§ 1–2](https://www.riksdagen.se/sv/dokument-och-lagar/dokument/svensk-forfattningssamling/lag-1989253-om-allmanna-helgdagar_sfs-1989-253/) specifies the days and dates. |

Every Sunday qualifies, including an otherwise unnamed Sunday. Saturday
alone does not qualify. The two movable Saturday windows are 20–26 June
and 31 October–6 November inclusive. Ascension is the sixth Thursday after
Easter, 39 days later. Pentecost is the seventh Sunday after Easter.
Names can coincide, as on 1 May 2008 (May Day and Ascension). Before the
amendment, 6 June could still be a public holiday for another reason.
For example, 6 June 2004 was a Sunday.

[Proposition 1988/89:114, p. 6](https://www.riksdagen.se/sv/dokument-och-lagar/dokument/proposition/om-allmanna-helgdagar_gc03114/)
explains the ecclesiastical full moon used with 21 March. Astronomical
observations and local time are irrelevant to the calculation. An independent
[Oudin calculation](https://aa.usno.navy.mil/faq/easter) supplies test dates.
The [fixture notes](../src/test/resources/reference-data/README.md) distinguish
these calculations from comparisons with published calendars.

## Banking and working days

The Riksbank's [current documentation index](https://www.riksbank.se/sv/betalningar--kontanter/betalningssystemet-rix/villkor-och-anvisningar/anvisningar-och-systemdokumentation-rix-rtgs/)
links to [Anvisningar RIX-RTGS, November 2026, appendix 1, p. 57](https://www.riksbank.se/globalassets/media/rix/rix-inst-rtgs/svenska/anvisningar-rix-rtgs.pdf#page=57).
The definition of *Bankdag* agrees with [September 2023, p. 58](https://www.riksbank.se/globalassets/media/rix/rix-inst-rtgs/svenska/anvisningar-rix-rtgs-25-september-2023.pdf#page=58).
Both exclude weekends, all public holidays capable of falling on weekdays,
and the eves of Midsummer, Christmas and New Year. The industry body
[Finance Sweden, published 30 November 2026](https://www.financesweden.se/for-bankkunder/oevriga-fragor/bankfria-helgdagar-2026-och-2027/)
lists the corresponding closures for 2026 and 2027.

Additional historical evidence supports this convention in specific contexts.

- [Riksbank certificate terms, October 2008, p. 1](https://archive.riksbank.se/Pagefolders/37083/nr45_Lanevillkor_Riksbankscertifikat.pdf#page=1) exclude weekends, Swedish public holidays and those three eves.
- [RBFS 2013:1, p. 1](https://archive.riksbank.se/Documents/Riksbanken/Forfattningssamling/2013/rbfs_2013_1_sve.pdf#page=1) enumerates the corresponding dates. [Riksbank corporate bond terms, effective 9 September 2020](https://www.riksbank.se/globalassets/media/penningpolitik/villkor-foretagscertifikat/eng/general-terms-and-conditions-for-the-riksbanks-purchases-of-corporate-bonds-via-bilateral-purchase-procedure-2020_1.pdf#page=1) also use the three eves.
- [Lag (1936:81) om skuldebrev, § 5 as amended by SFS 1974:759](https://www.riksdagen.se/sv/dokument-och-lagar/dokument/svensk-forfattningssamling/lag-193681-om-skuldebrev_sfs-1936-81/) gives Saturday and the three eves equivalent treatment to public holidays within that statute. Its scope is debt instruments.

**Evidence gap.** The sources do not establish continuous historical RIX
operations or rule changes for every year since 1990. In particular, coverage
before 2008 is a reconstruction. `BANKING_DAYS` applies the weekend and
three-eve exclusions with the public holidays in force on each date,
including Whit Monday through 2004. Confirm any historical settlement date
against records for the relevant service. The calendar says nothing about
individual bank branches, exceptional closures, payment cut-offs or RIX-INST.

`WORKING_DAYS` is a library convention. It currently produces the same dates
as the banking definition. Bridge days stay eligible. The narrower set of
exclusions for `HOLIDAY_FREE_WEEKDAYS` leaves weekday eves eligible unless a
public holiday also applies.

## Eves and observances

The project selects six eves and eight observances. Each eve is the day
before its namesake. The selection and display names are project conventions.
Neither category in itself confers public holiday status.

- [Kyrkoordning för Svenska kyrkan, 1 January 2026](https://www.svenskakyrkan.se/filer/500263/Kyrkoordning%20f%C3%B6r%20Svenska%20kyrkan%20%28lydelse%201%20januari%202026%29.pdf#page=63) gives Maundy Thursday and the four Sundays before Christmas Day. Counting backwards yields the first Advent Sunday between 27 November and 3 December.
- [Fettisdagen](https://www.nordiskamuseet.se/utforska/hogtider/fettisdagen/) precedes Ash Wednesday. [Svenska kyrkan, Fastan](https://www.svenskakyrkan.se/faringso/kyrkarets-parlor-fastan) counts 46 days from Ash Wednesday through Easter Eve, so Shrove Tuesday falls 47 days before Easter.
- Nordiska museet documents [Valborgsmässoafton](https://www.nordiskamuseet.se/utforska/hogtider/valborgsmassoafton/) on 30 April and [Lucia](https://www.nordiskamuseet.se/utforska/hogtider/lucia/) on 13 December.

## Statutory time limits

[Lag (1930:173) om beräkning av lagstadgad tid, §§ 1–2](https://www.riksdagen.se/sv/dokument-och-lagar/dokument/svensk-forfattningssamling/lag-1930173-om-berakning-av-lagstadgad-tid_sfs-1930-173/)
supports the README's conditional example. A period in weeks ends on the
corresponding weekday. Where § 2 applies, the act may be performed on the
next working day if the deadline falls on a weekend, a public holiday or
one of the three specified eves. The text consulted lists amendments through
SFS 2026:1659 and displays alternative versions of § 2 with commencement
subject to a government decision. Check the applicable version, exceptions
(including certain detention proceedings), special rules and starting date
for the particular matter. The library cannot determine legal applicability.
