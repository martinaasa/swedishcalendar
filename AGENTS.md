# swedish-calendar · implementation brief 0.5

Read [requirements](docs/requirements.md), [calendar rules](docs/calendar-rules.md) and [API contract](docs/api-design.md) before editing. These four files form the implementation brief. The brief version is independent of the library version.

## Mission and authority

Build and verify a release candidate for martinaasa/swedish-calendar. Start from the existing repository, preserve unrelated work and proceed through all phases without routine approval stops. Resolve internal design choices autonomously. Ask about contradictory requirements, changes to scope, licence, public contracts, calendar definitions, quality gates or production dependencies. Continue independent work while blocked.

You may install development tools, delegate independent work, run tests and benchmarks, create local Conventional Commits and prepare workflows. Use main and short-lived branches. Obtain explicit approval before pushing, publishing, tagging publicly, changing access or visibility, or performing destructive operations. Keep credentials and signing keys out of the repository.

## Identity and build

- MIT, Martin Aasa. Maven coordinates `se.martinaasa:swedish-calendar`. Start at 0.1.0-SNAPSHOT and prepare 1.0.0 as the first stable release.
- Java package and JPMS module are both `swedishcalendar`. Put public sources in src/main/java/swedishcalendar/ and module-info.java in src/main/java/. Declare `module swedishcalendar { exports swedishcalendar; }`. Export no internals. Verify consumers on the class path and module path.
- Java 25 baseline. Adopt each new generally available Java LTS as a new major release after toolchain verification. No preview, incubator or internal JDK APIs.
- Maven Wrapper, pinned stable versions, UTF-8, British English throughout except Swedish names, official titles and established identifiers. Keep the published library independent of build and benchmark tooling.

## Workflow

1. Check source history and calendar evidence. Establish the build, acceptance tests and independent fixtures before optimising.
2. Implement date facts, ranges, calendars, overrides, adjusters and localisation. Keep calculations pure and shared. Review the diff against each public contract.
3. Run ./mvnw clean verify and all separate quality profiles. Investigate failures, preserve regression tests and rerun after changes. Use independent reviewers when available for rules, fixtures, API, performance and code. Resolve disagreements with evidence. Record severity and resolve critical and high findings before release.
4. Produce README.md with Maven and Gradle installation, tested Java and Kotlin examples, boundaries, sources, limitations, AI disclosure and Javadoc links. Add MIT LICENSE, CONTRIBUTING.md, SECURITY.md, automated CHANGELOG.md, DEVELOPMENT.md and docs/{testing,benchmarking,releasing}.md. Record major decisions under docs/decisions/.
5. Configure GitHub Actions for builds, separate mutation and benchmark jobs, CodeQL, Javadoc on GitHub Pages and explicitly approved release publication. Pin external actions to immutable commits, minimise permissions and isolate secrets from untrusted builds. Configure Renovate.
6. Apply SemVer and compare against the previous release when available. Document behavioural changes. Prepare binary, sources, Javadoc, POM, SBOM, checksums and signing workflow. Verify current Central requirements, namespace ownership and release recovery steps. Dry-run locally. Report tests, actual results, unresolved findings and any missing credentials. Stop before publication.

Never invent measurements, source verification or reviews. Do not weaken tests to match defects. Document any equivalent tool substitutions needed for Java compatibility.
