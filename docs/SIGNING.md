# Signing plan (pre-publication)

## Current state

All development builds, including the final v1.2.4, are signed with a
**persistent local debug key** (signature scheme v2). That was deliberate
during development so each new build could install over the previous one
without deleting app data. A debug key must **not** be used for public
distribution.

No release keystore has been created yet, and the final APK’s signing has
not been changed. Creating the keystore is a maintainer decision because
the maintainer must store its password safely.

## Plan before the first public release

1. The maintainer creates a dedicated Voxify release keystore, for example:

   ```bash
   keytool -genkeypair -v \
     -keystore voxify-release.keystore \
     -alias voxify \
     -keyalg RSA -keysize 4096 -validity 10000
   ```

   Use a strong, unique password and store it in a password manager. The
   keystore file and password are **never** committed to Git, uploaded to
   GitHub, or shared in issues/chat. `.gitignore` already excludes
   `*.keystore`, `*.jks`, and signing property files.

2. Back up the keystore in at least two separate safe places (for example
   an encrypted offline copy plus the password manager). Losing the key
   means future updates can no longer install over existing installs.

3. Configure the release build to read signing credentials from a local,
   uncommitted properties file or environment variables — never hard-code
   passwords in the repository. (This is a build-configuration step for
   publication time; the final application code is not changed by this
   staging work.)

4. Sign the first public release with the new key and record its SHA-256
   checksum in the release notes.

## Consequence of switching keys

Android only allows an update to install over an existing app when the
signing certificate matches. Switching from the development debug key to
the release key therefore requires **one clean reinstall** for anyone who
installed a development build (app data is removed). Doing this before the
first public release means public users never face that break: every public
update after that uses the same release key and installs in place.

## Decision needed

Maintainer approval to create the release keystore, and confirmation of
where the keystore and password will be backed up. Until then, signing
remains exactly as in v1.2.4.

## Exact steps for the maintainer (password is created by the maintainer)

No release keystore or password has been created by anyone else. When the
maintainer is ready, on a trusted computer with JDK 21 installed:

1. Create a strong, unique password in a password manager first (for
   example 24+ random characters). Do not send it in chat, email, or Git.
2. Create the keystore outside any Git repository, for example in a
   private folder that is never committed:

   ```bash
   mkdir -p ~/voxify-signing-private
   keytool -genkeypair -v \
     -keystore ~/voxify-signing-private/voxify-release.keystore \
     -alias voxify \
     -keyalg RSA -keysize 4096 -validity 10000
   ```

   Enter the password from the password manager when prompted. For the
   name/organization questions, use the public project identity the
   maintainer wants on the certificate; it becomes part of the signing
   certificate shown to anyone who inspects the APK.
3. Verify and record the certificate fingerprint (safe to publish):

   ```bash
   keytool -list -v \
     -keystore ~/voxify-signing-private/voxify-release.keystore \
     -alias voxify
   ```
4. Back up the keystore file in at least two separate safe places (for
   example an encrypted USB drive kept offline plus an encrypted cloud
   vault), and keep the password only in the password manager. Test that
   one backup copy opens with `keytool -list` before relying on it.
5. Never commit the keystore, password, or private key to GitHub. The
   staged `.gitignore` already excludes `*.keystore`, `*.jks`, `*.p12`,
   `keystore.properties`, and `signing.properties`.
6. Only after the maintainer approves publication: configure the release
   build to read signing credentials from a local uncommitted properties
   file or environment variables, sign the first public v1.2.4 release
   with this key, and publish its SHA-256 checksum in the release notes.
   The development-signed final APK is not re-signed or replaced during
   preparation.

## Phone-only option (Termux)

If the maintainer has no computer, the keystore can be created on the
Android phone itself with Termux (install Termux from F-Droid or the
official GitHub releases, not the outdated Play Store build):

```bash
pkg update
pkg install openjdk-21
mkdir -p ~/voxify-signing-private
keytool -genkeypair -v \
  -keystore ~/voxify-signing-private/voxify-release.keystore \
  -alias voxify \
  -keyalg RSA -keysize 4096 -validity 10000 \
  -dname "CN=Voxify Lite, O=numoforge, C=ID"
```

The password is typed by the maintainer in Termux only and stored in a
password manager; it is never sent in chat or committed. Afterwards,
copy the keystore to two separate safe backups (for example the phone
plus an encrypted cloud vault or password-manager attachment) and verify
a backup opens with `keytool -list`.

## Release keystore created

At the maintainer's explicit request, the release keystore was generated
for her (alias `voxify`, RSA 4096, validity 10000 days,
`CN=Voxify Lite, O=numoforge, C=ID`) and handed over with its password
for storage in her password manager and two separate backups. The
keystore and password themselves are never committed to this repository.

Certificate SHA-256 fingerprint (safe to publish):

```
A0:58:91:F8:E7:23:99:D1:D5:F2:A1:77:2F:2E:07:3F:84:1D:1B:B3:EC:69:4C:C1:15:55:6A:E6:1D:01:FC:66
```
