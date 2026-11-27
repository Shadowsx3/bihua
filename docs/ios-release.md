# iOS release runbook (first build)

This is the local, reproducible path from the tested tree to App Store Connect.
Nothing here uploads by itself; the upload is a separate, confirmed action.

## Before archiving

1. `make verify-ui` is green on iPhone and iPad simulators.
2. `make ios-content-check` is green.
3. `make compliance` is green; no widget `.appex`, no App Group. The archive
   links the ML Kit digital-ink pod for device handwriting.
4. The live policy matches the binary:
   - Privacy policy: <https://shadowsx3.github.io/bihua/privacy.html>
   - User privacy choices: <https://shadowsx3.github.io/bihua/privacy.html#rights>
5. App Store Connect:
   - **Data Collection:** “Yes.” Declare Diagnostics (Other Diagnostic Data),
     Identifiers (Device ID), and Usage Data (Product Interaction, Other Usage
     Data), all not linked and not tracking, for App Functionality + Analytics.
   - **Age rating:** **13+** with Infrequent/Mild Sexual Content and Nudity;
     Shared Location: No, Dating: No. Mature glosses are off by default and
     gated.
   - **DSA trader status:** **Yes — trader**; public EU contact details and ToS
     `https://shadowsx3.github.io/bihua/terms.html`.
   - Privacy policy URL and choices URL above.
   - Screenshots from `.qa/ios/store/` for an iPhone with Dynamic Island
     (medium display) and an iPad 13-inch, captured from the test build.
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

Export currently stops with:

```text
error: exportArchive No Accounts
error: No profiles for 'com.bassmd.bihua' were found
```

That is an account/provisioning blocker, not a code failure. Sign in under
Xcode → Settings → Accounts, enable automatic signing for `com.bassmd.bihua`,
and re-run the script. The first iOS build needs no App Group, widget, or
foldable capability; the ML Kit digital-ink pod is linked for device builds.

## Upload

Use Xcode Organizer, Transporter, or `altool` with an App Store Connect API key.
The key file and issuer id stay outside the repository (`*.p8` is ignored).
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

The first iOS build has no widgets, local sync, foldables, or crash attachment.
It includes the full Android lesson and practice screens, word practice, spell
quest and grimoire, compare, PDF reports, the worksheet PDF, sounds, and the ML
Kit reader with its optional model download. Remaining deferred work is tracked
in `docs/ios-feature-parity.md`.
