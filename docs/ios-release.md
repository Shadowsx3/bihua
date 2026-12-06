# iOS release runbook (first build)

This is the local, reproducible path from the tested tree to App Store Connect.
Nothing here uploads by itself; the upload is a separate, confirmed action.

## Before archiving

1. `make verify-ui` is green on iPhone and iPad simulators.
2. `make ios-content-check` is green.
3. `make compliance` is green; no widget `.appex`, no App Group. ML Kit is in
   the build and its four App Privacy rows apply.
4. The live policy matches the binary:
   - Privacy policy: <https://shadowsx3.github.io/bihua/privacy.html>
   - User privacy choices: <https://shadowsx3.github.io/bihua/privacy.html#rights>
5. App Store Connect:
   - **Data Collection:** **Yes** — Diagnostics (Other Diagnostic Data),
     Identifiers (Device ID), Usage Data (Product Interaction + Other Usage
     Data); not linked, not tracking; App Functionality + Analytics.
   - **Age rating:** 13+ (mature words and definitions are off by default and gated).
   - Privacy policy URL and choices URL above.
   - Screenshots from `.qa/ios/store/iPhone-17-Pro-Max/` and
     `.qa/ios/store/iPad-Pro-13-inch-M5/`, captured from the test build.
6. Clean install test with no network: onboarding → Home → Learn 5 new →
   write → reveal → grade → relaunch → progress kept.

## Archive and export

```bash
DEVELOPMENT_TEAM=DUST62RX27 scripts/ios-archive.sh
```

The script generates the Xcode project, archives `Release`, writes an
`ExportOptions.plist` for App Store Connect, and exports the IPA to
`build/ios/export/`.

The archive itself succeeds on the tested tree:

```bash
build/ios/Bihua.xcarchive
```

Export uses an App Store Connect API key plus the distribution identity in the
login keychain. The distribution certificate and App Store profile are created
through the API when missing. The iOS app needs no App Group or widget
capability; ML Kit is linked for the handwriting reader.

## Upload

Use Xcode Organizer, Transporter, or `altool` with an App Store Connect API key.
The key file and issuer id stay outside the repository (`*.p8` is ignored).

Current state (6 Dec): 1.0.1 (7) was submitted for App Review
(`c56eacb5-55f0-4e52-afdf-a8f780f8a090`, `WAITING_FOR_REVIEW`). The build is
`VALID` on TestFlight (delivery `d8d6af98-b357-45db-9a83-9609fcc4d7cb`). The
1.0.1 version was created on 6 Dec; its en-US metadata, 7 iPhone and 7 iPad
screenshots, and review notes were inherited from 1.0, and the short What's New
note was set. Build 7 includes the post-6 hardening (tour window, async first
load, calendar targets, backup nudge, bulk/reset, a11y and legacy cleanup).
The key id from the filename is only half of the credential; the issuer id and
the provider public id are in App Store Connect → Users and Access →
Integrations. `altool` needs the issuer id; Transporter can use the key after it
is installed.

```bash
xcrun altool --upload-app -f build/ios/export/Bihua.ipa -t ios \
  --apiKey "$ASC_KEY_ID" --apiIssuer "$ASC_ISSUER_ID"
```

Then create an internal TestFlight group and test on the device that will be
used for review, including a clean install with no network.

## What not to claim

The iOS app has no widgets, local sync, foldables, or crash attachment. PDF
reports, the worksheet PDF, spell quest, compare, the ML Kit reader, and sounds
are present. Parity is complete; the intentional absences are listed in
`README.md`. Version 1.0 build 5 was submitted for App Review on 28 November
2026 and is waiting for review, with a manual release.

## Submit 1.0.1 (7)

The binary is already on TestFlight (`d8d6af98-b357-45db-9a83-9609fcc4d7cb`,
`VALID`). To submit, in App Store Connect:

1. My Apps → Bihua → **+ Version** → `1.0.1`.
2. Attach build **7** (1.0.1).
3. What's New: copy the 1.0.1 block from `store/ios-listing.md`.
4. Review notes: no account or sign-in; the app is offline-first; the
   handwriting reader is an optional ~20 MB on-device download, and the app
   works without it; progress stays on the device and exports/imports through
   Files.
5. Confirm App Privacy and age rating still match build 7 (unchanged from 1.0).
6. Submit for review. Do not submit from the command line; the owner makes the
   final call.
