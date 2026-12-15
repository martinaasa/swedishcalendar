# Goal for swedish-calendar 1.0.0

Deliver a locally verified release candidate for `se.martinaasa:swedish-calendar` from the current repository. The Java package and JPMS module are both `swedishcalendar`. Keep the development version at `0.1.0-SNAPSHOT` until release preparation requires a local candidate version.

## Working agreement

Read [AGENTS.md](AGENTS.md), [requirements](docs/requirements.md), [calendar rules](docs/calendar-rules.md) and [API design](docs/api-design.md) before changing files. These documents govern implementation and acceptance. Track each requirement against a test, inspection or other evidence. Preserve unrelated work.

Work autonomously across phases. Delegate independent verification and review where available. Resolve defects, add regression tests and rerun affected checks. Continue independent work when blocked. Never relax a gate, silently change a contract or count a skipped check as passing.

Never execute sudo, request elevated execution or use another privilege escalation mechanism. If a privileged change is essential, give the maintainer the exact commands, purpose and verification steps. Wait for confirmation and recheck the result before relying on it.

Keep work local. Do not push, publish, deploy Pages, upload to Central, create public tags, change remote settings or access signing secrets. Configure workflows without triggering external releases.

## Acceptance checks

- [ ] Implement every approved API and calendar rule for 1990–9999. Verify both Java 25 class-path and module-path consumers and the documented Kotlin examples. Check the published POM and JAR for zero production dependencies.
- [ ] Verify rule sources, effective dates and historical coverage independently. Distinguish evidence from projections. Test every day in 1990–2199 and document independent fixture provenance separately from invariant checks.
- [ ] Exercise the complete contract, including overlapping holidays, inclusive and exclusive starts, all interval forms, conflicting overrides in both orders, localisation, concurrency, boundary dates and extreme offsets.
- [ ] Pass unit, property and regression tests. Meet 100% line and branch coverage of calendar logic, at least 95% each overall and at least 95% mutation score on calendar logic. Investigate survivors and report justified exclusions.
- [ ] Pass formatting, static analysis, dependency enforcement and documentation checks. Document every public API element. Require zero compiler and Javadoc warnings. Record the absence of a baseline for the first compatibility comparison.
- [ ] Run the specified JMH comparison after proving equivalent results. Record the environment, raw result locations, trade-offs and chosen implementation.
- [ ] Complete the required documentation, including the statutory deadline example, primary sources, development methodology, reproducible metrics and release recovery instructions.
- [ ] Configure and validate CI, dependency updates, security analysis, Javadoc, SBOM and approval-controlled releases. Distinguish local workflow validation from hosted execution.
- [ ] Review requirements and implementation independently where possible. Record findings, severity and fixes. Resolve critical and high findings. Identify any missing independent review.
- [ ] Run `./mvnw clean verify` and every separate applicable verification profile against the final revision. Build that revision twice in isolated clean directories with the same pinned tools. Compare unsigned binary JAR bytes and SHA-256 digests.
- [ ] Inspect the binary, sources, Javadoc, POM, module descriptor, SBOM and checksums. Dry-run release preparation locally. Leave real signing, namespace verification requiring account access, hosted execution and publication to the maintainer.

## Completion report

For every acceptance check, report the status, command or inspection, result and evidence path. Include the revision, toolchain, test totals, coverage and mutation results, JAR size, dependency count, reproducibility hashes, benchmark summary, review findings and remaining manual release steps. Review the final diff and reconcile all four governing documents.

Declare local completion only when every required local check passes. External release steps deliberately reserved for the maintainer may remain pending. If a required check remains blocked after all independent work is exhausted, report the goal as blocked, identify the smallest action needed and provide the exact command to resume verification. Never claim publication or hosted verification from a local dry run.
