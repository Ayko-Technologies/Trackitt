# Releasing Trackitt

## Signing keys

Signing keys never go in this repository. Gradle reads them from `~/.config/trackitt/signing/` (or the directory given with `-Ptrackitt.signingDir=...`), or from `TRACKITT_*` environment variables in CI:

| File | Used for | Without it |
|---|---|---|
| `trackitt-dev.keystore` | Debug builds | The machine's own debug key |
| `release-credentials.properties` (`storeFile`, `storePassword`, `keyAlias`, `keyPassword`) | Release builds | Release builds are unsigned |

**Use one shared dev key on every machine.** Android only installs an update over an app signed with the same key. A debug build from a machine with a different key can't be installed over another one without uninstalling it, and that erases the app's data.

**Never lose the release key.** Apps signed with it can only be updated by builds signed with it. Keep the keystore and its passwords in a password manager, with an offline copy. Both keystores and their passwords are stored in the maintainers' password manager ("Trackitt app signing keys"; the keystores are base64 text fields).

## Releases

1. Bump `versionCode` and `versionName` in `app/build.gradle.kts`.
2. Write the release notes for people installing the app in `docs/releases/vX.Y.Z.md`: what's new, the privacy promise, and how to install.
3. Merge to `main`, then push a tag such as `v0.2.0` on that commit.

The release workflow then builds `assembleRelease` signed with the release key. It refuses to release if:

- the signing secrets are missing; there is no unsigned or debug-signed fallback
- the APK's version doesn't match the tag
- the APK isn't signed with the Trackitt certificate
- the APK asks for internet access

It drafts a GitHub release from the notes file and appends the APK's SHA-256 checksum and the certificate fingerprint. A maintainer reads the draft over and publishes it.

These repository secrets must be set:

- `TRACKITT_RELEASE_KEYSTORE_BASE64`: `base64 -w0 trackitt-release.keystore`
- `TRACKITT_RELEASE_STORE_PASSWORD`, `TRACKITT_RELEASE_KEY_ALIAS`, `TRACKITT_RELEASE_KEY_PASSWORD`
- Optionally `TRACKITT_DEV_KEYSTORE_BASE64`, so CI debug builds share the dev key.

The release certificate's SHA-256 fingerprint, which users can check, is in the README and in `.github/workflows/release.yml`.

Moving a phone from a debug build to a release build changes the signing key, so the app must be reinstalled once. Back up first (Settings > Back up now), uninstall, install the release and restore it (Settings > Restore from a backup). Debug builds say this under Settings > Version. The 0.1.0–0.1.2 previews can't save a backup file, so people on them reinstall and Trackitt rebuilds from their SMS; the install guide on the website says so.

Never commit a keystore, `local.properties`, database export, or secret to Git.
