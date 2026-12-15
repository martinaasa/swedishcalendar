# Security

Security fixes target the latest stable major version, currently 1.x.
Use [private vulnerability reporting](https://github.com/martinaasa/swedishcalendar/security/advisories/new)
if enabled. Otherwise ask the maintainer for a private channel without
disclosing the issue publicly. Include affected versions, observed impact
and a minimal reproduction with no personal data, tokens or signing material.

Use the pinned wrapper and review changes to dependency versions, action
commits and release scripts. Never put signing keys in the repository.
The maintainer signs locally and uploads the verified bundle manually.
Keep the private key and passphrase off GitHub. This process requires
no GitHub environment secrets or Central API token. Rotate exposed
credentials immediately.
See [release recovery](docs/releasing.md).
