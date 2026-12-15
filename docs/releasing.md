# Release procedure

The maintainer reviews the build, signs locally with GnuPG and publishes
manually through the Central Portal. This is the standard procedure for
the single-maintainer project. A second reviewer is optional. Public
changes still require explicit maintainer approval.

## Release 1.0.0

The first stable release, [v1.0.0](https://github.com/martinaasa/swedishcalendar/releases/tag/v1.0.0),
points to `e413cdd17e54d5e3e88442219b6609238e3dcb81`. The POM at that tag contains
`0.1.0-SNAPSHOT`. That candidate build set the version to `1.0.0` in clean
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
extraction. The GitHub signing and staging job was skipped.

## Preparing the next version

Apply [Semantic Versioning](https://semver.org/) to the public API, describe
calendar behaviour changes and migration implications, and use a major
release for a new Java LTS baseline. Use 1.0.0 as the first japicmp baseline
and review behavioural differences separately.

Set the root project's version in `pom.xml` to the next intended release
with a `-SNAPSHOT` suffix. Commit this change before the dry run.
For example, `1.0.1-SNAPSHOT` produces `1.0.1`. Both local and hosted
candidate builds read the committed POM and require a numeric
`MAJOR.MINOR.PATCH-SNAPSHOT` without leading zeroes. A normal build keeps
the snapshot suffix. After publication, advance the POM to the next
development version. No script or workflow edits are needed.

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
   the copy. Use a fresh checkout for a new run. Check the version in
   `target/candidate-version` against the intended release. This file stays
   outside the bundle and supplies the optional signing job with the version.
3. From the first candidate tree in `target/reproduction.*/a`, run
   `bash scripts/mutation.sh`
   and `sha256sum -c binary.sha256`. Review survivors and confirm original
   results. The staged candidate is separate from this build.
4. Inspect the module descriptor, documentation, test counts and checksums.
   The bundle has a binary, sources, Javadoc, POM and CycloneDX JSON in
   `se/martinaasa/swedish-calendar/<version>/`. The binary JAR contains the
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
  servers. Confirm the full fingerprint before signing.

## Local signing and manual publication

1. Confirm all hosted checks passed on the selected commit, including
   CodeQL and forked benchmarks. Run the [release workflow](../.github/workflows/release.yml)
   on `main` with that full SHA and **leave `stage` unchecked**. Verify the
   run revision and download its `unsigned` artefact into a private directory.
2. Check the five files listed above and their MD5, SHA-1, SHA-256 and
   SHA-512 digests. Reject unexpected files or symbolic links. Compare the
   binary SHA-256 with the local dry run and repeat the metadata checks.
3. Work on a copy. For each of the five primary files, set `file` to its
   path and `fingerprint` to the verified full signing fingerprint. Run
   `gpg --local-user "${fingerprint}!" --digest-algo SHA256 --armor --detach-sign "$file"`.
   Use Pinentry for the passphrase. Leave checksum files unsigned.
4. Create a ZIP with `se/` at the root. Test it with `unzip -t` and extract
   into a fresh directory. Confirm exactly 30 files, recheck all 20 digests
   and verify all five signatures in a separate keyring using the published
   public key. Check each `VALIDSIG` fingerprint. Record the ZIP SHA-256.
5. The maintainer uploads the ZIP to [Central Deployments](https://central.sonatype.com/publishing/deployments)
   and records the deployment ID. After `VALIDATED`, confirm the coordinates
   and select **Publish**. Wait for `PUBLISHED`, download the public files
   and verify the signatures, coordinates and consumers. Record the source
   revision, version substitution and hashes in the release notes.

The optional GitHub signing job is outside this procedure. Before adopting
it, restrict the `central` environment to protected `main`, require an
independent reviewer and prevent self-review.

## Recovery

If a check fails before upload, stop and fix it on a reviewed revision.
After an interrupted upload, look up the deployment ID and status before
retrying. Inspect validation errors, drop a failed or unwanted unpublished
deployment, correct the inputs and rebuild. If publication is in progress,
wait for a terminal state or contact Central support. Published versions are
[immutable](https://central.sonatype.org/faq/can-i-change-a-component/).
Issue a new version with release notes for a published defect. Revoke any
exposed token or key and review deployment history before resuming.
