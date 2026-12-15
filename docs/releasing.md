# Release procedure

The maintainer controls all public changes. No steps here grant approval.

## Release 1.0.0

The first stable release, [v1.0.0](https://github.com/martinaasa/swedishcalendar/releases/tag/v1.0.0),
points to `e413cdd17e54d5e3e88442219b6609238e3dcb81`. The source POM retains
`0.1.0-SNAPSHOT`. The candidate build sets the version to `1.0.0` in clean
exports. The coordinates are `se.martinaasa:swedish-calendar:1.0.0`.

| Verification | Value |
| --- | --- |
| Binary JAR SHA-256 | `502546660c57b14a8418ddcca62934c19470c6d4bbf8949530e716e3d8683739` |
| Signing key fingerprint | `C11A F55C B2B2 68DC DEB2 E1EB 60FF 9E6F 8A0C C9AE` |

The GitHub release provides unsigned downloads. For Maven Central, the
maintainer submitted a locally signed bundle through the Central Portal
on 15 December 2026. The bundle came from the `unsigned` artefact of
[run 49650191768](https://github.com/martinaasa/swedishcalendar/actions/runs/49650191768).
All five detached signatures and 20 checksums passed verification after
extraction. The maintainer waived independent approval for this release
only. The GitHub signing and staging job was skipped.

## Preparing the next version

Apply [Semantic Versioning](https://semver.org/) to the public API, describe
calendar behaviour changes and migration implications, and use a major
release for a new Java LTS baseline. Use 1.0.0 as the first japicmp baseline
and review behavioural differences separately. Before building, update the
version guards in `scripts/reproduce.sh` and `.github/workflows/release.yml`.
The paths below illustrate the 1.0.0 build.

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
   `bash scripts/mutation.sh`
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
