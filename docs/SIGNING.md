# Signing

## Current state

Development builds, including the final v1.2.4 development APK, were signed
with a persistent local debug key (signature scheme v2) so each build could
install over the previous one without deleting app data. A debug key must
not be used for public distribution.

Public releases are signed with a dedicated Voxify release keystore
(alias `voxify`, RSA 4096, validity 10000 days,
`CN=Voxify Lite, O=numoforge, C=ID`), created at the maintainer's explicit
request and held only by the maintainer. The keystore file and its password
are never committed to this repository, uploaded as files, or shared in
issues or chat. `.gitignore` excludes `*.keystore`, `*.jks`, `*.p12`, and
signing property files.

Certificate SHA-256 fingerprint (safe to publish):

```
A0:58:91:F8:E7:23:99:D1:D5:F2:A1:77:2F:2E:07:3F:84:1D:1B:B3:EC:69:4C:C1:15:55:6A:E6:1D:01:FC:66
```

## How public builds are signed

Release builds run manually through the `Release build` GitHub Actions
workflow. The maintainer stores the keystore (base64-encoded) and its
credentials as encrypted repository secrets
(`RELEASE_KEYSTORE_BASE64`, `STORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`);
the workflow decodes the keystore inside the runner, builds
`:app:assembleFossRelease`, verifies the signature and SHA-256 checksum
with `apksigner`, and stores the signed APK as a workflow artifact for the
maintainer to review before any GitHub Release. Nothing is published
automatically.

Verified on 18 December 2026 (workflow run #3, 13m 58s on a standard
GitHub-hosted `ubuntu-latest` runner, R8 minification active):

- Release APK SHA-256:
  `66bb24a67deb173b97615f7fd9d3fb323e60e5262c76cd615e97b123b6f6356b`
- Signing certificate SHA-256 fingerprint:
  `a05891f8e72399d1d5f2a1772f2e073f841d1bb3ec694cc115556ae61d01fc66`

The fingerprint matches the maintainer's release keystore above, proving
the APK was signed with the correct release key. Actual RAM consumption
during the CI build was not recorded and is reported as not measured.

## Backup responsibility

The maintainer keeps the keystore backed up in at least two separate safe
places and the password in a password manager. Losing the keystore or its
password means future updates can no longer install over existing public
installs, so backups must be verified to open before they are relied on.

## Consequence of switching keys

Android only allows an update to install over an existing app when the
signing certificate matches. Switching from the development debug key to
the release key therefore requires **one clean reinstall** for anyone who
installed a development build (app data is removed). Public users who start
with the release-signed build never face that break: every later public
update uses the same release key and installs in place.
