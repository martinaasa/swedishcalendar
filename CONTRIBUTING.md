# Contributing

Start with [the implementation brief](AGENTS.md), [acceptance criteria](GOAL.md)
and [development record](DEVELOPMENT.md). Use short-lived branches from
`main` and small Conventional Commits. Describe behaviour changes in the
commit subject, using `feat`, `fix`, `perf` or `revert`. Mark a breaking
change with `!` and explain migration. Regenerate [the changelog](CHANGELOG.md)
with `python3 scripts/changelog.py` from a checkout with full history and
all release tags. Run `python3 scripts/changelog.py --check` to verify it.

A calendar change needs primary evidence, its effective date, checks on both
sides of the transition and independent fixture updates. For a defect, first
add a regression that fails on the previous implementation. Keep the public
API, module boundary and absence of production dependencies under review.
Document decisions in [docs/decisions](docs/decisions). Use UTF-8 and British
English except for official names and established identifiers.

Follow [the test instructions](docs/testing.md). Include the revision, commands,
results, limitations, AI assistance and source provenance in the review.
Report security issues [privately](SECURITY.md). Release and access changes
require explicit maintainer approval.
