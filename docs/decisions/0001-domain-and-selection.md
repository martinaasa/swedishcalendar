# 1. Supported dates and business selections

Accepted for the first candidate, 15 December 2026.

Use `LocalDate` and an internal half-open range. A fence of 1 January 10000
is representable internally and never emitted. A shared empty range makes
all empty representations equal. The supported lower bound is the start of
the public holiday law. The upper bound keeps results within four-digit years.

Annual rules are either fixed, relative to Easter, or based on weekday
windows. Use integer Meeus/Jones/Butcher computus in the library and an
independently implemented Oudin calculation for fixtures. Immutable enum
results preserve declaration order even when dates collide. The calendar
stores only explicit override decisions, including redundant ones, so either
order of conflicting updates can be diagnosed.

For offsets, select by positive one-based rank. Reject unrepresentable
magnitudes with checked arithmetic, then compare the rank against remaining
civil days before searching. A larger-than-year rank permits skipping a
complete year. Count weekdays in that year, deduct distinct weekday closures
and adjust for explicit decisions. The comparison is strictly greater than
366 because a caller may include every day of a leap year. Materialise a list
only after its last required position has been found. For short searches use
the same eligibility predicate as for direct queries. This avoids shared
caches and keeps concurrent reads independent.

[Measurements](../benchmarking.md) support annual skipping for large offsets.
Repeated long counts are slower than a prebuilt prefix index. Reconsider
indexing when representative usage demonstrates enough reuse.
