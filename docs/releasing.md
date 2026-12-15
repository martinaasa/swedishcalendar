# Release procedure

The maintainer controls all public changes. No steps here grant approval.
The first target is 1.0.0. Apply [Semantic Versioning](https://semver.org/)
to the public API, describe calendar behaviour changes and migration
implications, and use a major release for a new Java LTS baseline. For
subsequent releases compare the previous stable JAR with japicmp and
review behavioural differences separately. There is no prior release for
1.0.0. Update the version guards and release workflow for the next version.

## Local dry run

1. Review the [source limits](sources.md), [quality results](../DEVELOPMENT.md)
   and test and benchmark instructions. Resolve high and critical issues.
   Generate the changelog with full local history and commit the reviewed
   files. Record the full commit hash and confirm a clean worktree.
2. Run the [verification commands](testing.md). Save all reports. From a
   fresh checkout run `bash scripts/reproduce.sh --candidate`. This exports
   the same commit twice, replaces only the project version in each exported
   POM, and reruns verification, quality, packaging and consumer checks. It
   compares the binary bytes and SHA-256 files, then copies the unsigned
   repository layout to `target/candidate/`. A pre-existing candidate stops
   the copy. Use a fresh checkout for a new run.
3. From the first candidate tree in `target/reproduction.*/a`, run
   `./mvnw -B clean verify -Pmutation`, `python3 scripts/check-mutations.py`
   and `sha256sum -c binary.sha256`. Review survivors and confirm original
   results. The staged candidate is separate from this build.
4. Inspect the module descriptor, documentation, test counts and checksums.
   The bundle has a binary, sources, Javadoc, POM and CycloneDX JSON in
   `se/martinaasa/swedish-calendar/1.0.0/`. The binary JAR contains the
   licence, module descriptor and Maven metadata. Compare the embedded
   coordinates with the standalone POM and check the SBOM's root digest.
   No signatures or credentials are required for these local steps.

## Portal prerequisites and approval

Checked on 15 December 2026 against the Central Portal
[requirements](https://central.sonatype.org/publish/requirements/),
[namespace procedure](https://central.sonatype.org/register/namespace/),
[archive layout](https://central.sonatype.org/publish/publish-portal-upload/)
and [Publisher API](https://central.sonatype.org/publish/publish-portal-api/).
Recheck at release time.

- Confirm **se.martinaasa** is verified for the publishing account and the
  publisher has permission. It represents `martinaasa.se`. Complete the
  Portal's DNS TXT verification if required. Repository ownership alone
  cannot establish namespace control. Account verification remains manual.
- Confirm the SCM and project URLs, MIT licence, developer details and
  coordinates. Publish the signing public key using Central's supported key
  servers. Protect GitHub's `central` environment with required reviewers,
  no self-approval and a protected main branch. Store only environment
  secrets for the armoured private signing key (`CENTRAL_SIGNING_KEY`),
  passphrase (`CENTRAL_SIGNING_PASSPHRASE`) and base64-encoded Portal
  token username and password joined by a colon (`CENTRAL_BEARER`).
  Never pass secrets to pull requests or build jobs.
- After approval to push, require passing hosted checks on the reviewed
  SHA, including CodeQL and forked benchmarks. Enable GitHub Pages from
  Actions and install Renovate separately. No public tag is required
  for the dry run.
- Dispatch [the release workflow](../.github/workflows/release.yml) on main
  with the exact SHA. Leave `stage` false for an unsigned rehearsal.
  Compare checksums on matching JDK and Maven toolchains. Obtain explicit
  approval to stage, dispatch with `stage` true, inspect the unsigned
  artefact and approve the protected environment only for that revision.
  The signing job has no source checkout. It checks all four digests
  (MD5, SHA-1, SHA-256 and SHA-512), signs and verifies all five files
  and uploads a Maven-layout ZIP with `USER_MANAGED`. Signatures and
  checksums do not recursively sign one another.
- Record the returned deployment ID. Confirm `VALIDATED` in the Portal.
  The final Publish action is manual and requires separate explicit
  approval. Confirm `PUBLISHED`, retrieve the files independently and verify
  the signatures, coordinates and consumers. Only with approval, tag the
  reviewed source revision and record the deterministic version substitution
  and release hashes in the release notes.

## Recovery

If a check fails before upload, stop and fix it on a reviewed revision.
After an interrupted upload, look up the deployment ID and status before
retrying. Inspect validation errors, drop a failed or unwanted unpublished
deployment, correct the inputs and rebuild. If publication is in progress,
wait for a terminal state or contact Central support. Published versions are
[immutable](https://central.sonatype.org/faq/can-i-change-a-component/).
Issue a new version with release notes for a published defect. Revoke any
exposed token or key and review deployment history before resuming.
