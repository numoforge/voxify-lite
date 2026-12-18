# Voxify Lite v1.2.5

A small maintenance release with two fixes. No features, interface, or
playback behavior were changed.

## Fixes

- **About page language:** the About page description and attribution line
  now follow the app language (English / Indonesian). Previously they were
  always shown in Indonesian, even for English-language users.
- **Issue tracker:** "Report a problem → Open the issue tracker" now opens
  the Voxify Lite repository
  (https://github.com/numoforge/voxify-lite/issues) instead of the upstream
  Blazify repository, so reports reach the right project.

## Download

- APK asset: `Voxify-Lite-v1.2.5.apk` (universal: arm64-v8a, armeabi-v7a,
  x86, x86_64), Android 8.0+ (minSdk 26)
- SHA-256: `523ae00e33afa41c80374bcaf0955ec88ea43b573e414afc83e7277e0393dded`
- Signing certificate SHA-256 fingerprint:
  `a05891f8e72399d1d5f2a1772f2e073f841d1bb3ec694cc115556ae61d01fc66`

## Install / update

Updating from v1.2.4 installs over the previous version without deleting
app data (same release signing key). If you previously installed a
development build signed with a different debug key, uninstall it once
before installing this release.

## Attribution and license

Voxify Lite is a trimmed fork of Blazify, which is based on Metrolist and
InnerTune. Original copyright and attribution are preserved in `LICENSE`
and `NOTICE`, and the app keeps a small attribution line on its About
screen. This program is free software under the GNU General Public License
v3.0 (or any later version). Source code for this release is the tagged
tree in this repository.
