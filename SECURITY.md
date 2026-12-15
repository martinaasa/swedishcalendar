# Security

The first stable release is in preparation. Security fixes target the latest
stable major version once released. Use [private vulnerability reporting](https://github.com/martinaasa/swedish-calendar/security/advisories/new)
if enabled. Otherwise ask the maintainer for a private channel without
disclosing the issue publicly. Include affected versions, observed impact
and a minimal reproduction with no personal data, tokens or signing material.

Use the pinned wrapper and review changes to dependency versions, action
commits and release scripts. Never put signing keys in the repository.
The maintainer should restrict the `central` environment to protected main,
require independent approval and rotate exposed credentials immediately.
See [release recovery](docs/releasing.md).
