# iOS App Store checklist

Status: iOS 1.0 is feature-complete for the first scope; nothing here is
uploaded. This is the list of questions App Store Connect and App Review ask,
the answer Bihua will give, and where the proof lives.

Plan: `docs/ios-kmp-plan.md`. The local listing draft is `store/ios-listing.md`
(never committed; `store/` is private).

## App information

| Question | Answer | Evidence |
|---|---|---|
| App name (30 chars) | Bihua | `iosApp/Bihua/Info.plist` |
| Subtitle (30 chars) | Characters by hand, offline | `store/ios-listing.md` |
| Primary category | Education | `LSApplicationCategoryType` |
| Secondary category | None | — |
| Price | Free, no in-app purchase, no subscription, no donation link | Plan D9 |
| Copyright | © 2026 Jose Manuel Buslon | `NSHumanReadableCopyright` |
| Bundle id | `com.bassmd.bihua` | Xcode target |
| Version / build | 1.0 / 1 | Xcode project |
| Devices | iPhone and iPad, universal, all orientations | `TARGETED_DEVICE_FAMILY=1,2`, Info.plist |
| Minimum iOS | 18.0 | deployment target |

## Age rating

| Question | Answer |
|---|---|
| Made for Kids / Kids Category | No |
| Content rights | Yes, third-party dictionary and stroke data; licences in `THIRD_PARTY_NOTICES.md` | `THIRD_PARTY_NOTICES.md` |
| Age rating | 13+ |
| Sexual content or nudity | Infrequent/Mild (52 mature dictionary entries, off by default and gated) |
| Profanity or crude humour | No |
| Horror/fear | No |
| Violence | No |
| Alcohol, tobacco, drugs | No |
| Gambling | No |
| Medical/treatment information | No |
| User-generated content shared publicly | No |
| Messaging or chat | No |
| Advertising | No |
| Unrestricted web access | No |
| Shared Location (2026 descriptor) | No |
| Dating (2026 descriptor) | No |
| Social media capability | No, so the Declared Age Range API is not required |

Avoid 18+: several regions now block 18+ downloads without adult confirmation.

## Privacy

| Question | Answer | Evidence |
|---|---|---|
| Privacy policy URL | `https://shadowsx3.github.io/bihua/privacy.html`, now rewritten for Android and iOS (26 November 2026) | `docs/privacy.html`, `PRIVACY.md` |
| Support URL | `https://shadowsx3.github.io/bihua/support.html` | support page |
| Marketing URL | `https://shadowsx3.github.io/bihua/` | landing page |
| Data collected by the developer | None. No name, photo, account, developer analytics, or ads. | Architecture; `docs/compliance.md` |
| Third-party SDK collection | Google ML Kit Digital Ink: on-device recognition, optional model download, and limited SDK diagnostics/usage data. | Podfile, build phase |
| Data linked to the user | No. No account, no identity link, and the SDK data is not linked to the learner. | App Privacy answers |
| App Privacy answer | **Yes** → Diagnostics (Other Diagnostic Data), Identifiers (Device ID), Usage Data (Product Interaction, Other Usage Data); not linked, not tracking; App Functionality + Analytics. | App Privacy answers |
| Tracking | No; no advertising identifier, no ATT prompt | `PrivacyInfo.xcprivacy` (`NSPrivacyTracking=false`) |
| Tracking domains | None | manifest |
| Privacy manifest | Shipped at `iosApp/Bihua/PrivacyInfo.xcprivacy`; the ML Kit pods ship their own | build bundle |
| Required-reason APIs | User defaults (`CA92.1`), file timestamps (`C617.1`), disk space (`E174.1`), system boot time (`35F9.1`). Trim with the first ITMS-91053 report | manifest |
| iCloud backup | App data is written outside iCloud backup and `UIFileSharingEnabled=false` | Info.plist, Files seam |

## Encryption and export compliance

| Question | Answer |
|---|---|
| Does the app use encryption? | Standard HTTPS only for the optional model download |
| Exempt? | Yes, `ITSAppUsesNonExemptEncryption=false` in Info.plist |
| Custom cryptography? | No |
| Local sync? | Absent on iOS (Android only) |

## Content rights and third-party content

| Question | Answer | Evidence |
|---|---|---|
| Does the app contain third-party content? | Dictionary and character data come from open licensed sources; no third-party marks in the app | `THIRD_PARTY_NOTICES.md`, `CONTENT-LICENSE.md` |
| Is the content licensed? | Yes; licences are listed in the app under About → Licences and sources | About screen |
| Does the app show other platforms' names or logos? | No. Android-only features are absent, not labelled inside the app (2.3.10) | string audit test to add |
| Does the report composer print platform metadata? | On iOS it prints `iOS` and the device model, never Android | P4/P5 |

## Review notes (what App Review needs to know)

1. Bihua has no account, sign-in, purchase, subscription, name field, or ads.
   The profile is a built-in drawn pet; no photo library is used. Open the app
   and it is ready.
2. The first launch works fully offline: reach Home, tap Learn 5 new, write on
   the ink pad, reveal the reference, and grade the attempt.
3. The iOS build uses the ML Kit reader for handwriting evidence and still
   leaves the grade to the learner. The model downloads about 20 MB per script;
   the app works without it. ML Kit's limited SDK diagnostics are declared in
   App Privacy and the live policy.
4. Local sync, home-screen widgets, foldable layouts, and crash attachment are
   absent from this build, not shown as "Android only" inside the app. The
   deferred WidgetKit code is not an Xcode target.
5. The app is universal: test on iPhone and iPad, portrait and landscape. The
   profile uses drawn pet looks and asks for no personal data.
6. Mature dictionary glosses are off by default and gated behind a
   confirmation; the rating is 13+.
7. Privacy policy: https://shadowsx3.github.io/bihua/privacy.html
   Choices: https://shadowsx3.github.io/bihua/privacy.html#rights
8. App Privacy: **Yes → Diagnostics, Identifiers, Usage Data**, not linked and
   not tracking, for App Functionality and Analytics. Android declares the same
   ML Kit SDK data in Play Data safety.

## Screenshots and artwork

- iPhone with Dynamic Island (medium display) and iPad 13-inch, light and dark,
  from the frozen build.
- Real captures of Home, the review loop, the dictionary, Characters, Practice,
  stroke order, and Progress. No splash, no widget imagery, no Mnemonic palace.
- App icon: 1024 × 1024, no alpha. Confirm the final mark before submission.
- Feature graphic is Play-only and must not be reused as an App Store asset.

## DSA trader status (EU)

Required for EU distribution. Apps without it are removed from all 27 EU
storefronts. **Decision: Yes — trader.** Declare trader in App Store Connect,
publish the EU contact details, and use the public ToS
`https://shadowsx3.github.io/bihua/terms.html`. This is a store declaration;
mark it verified in App Store Connect only after the answer is saved. See
`docs/dsa-trader.md`.

## Build and submission gates

- Built with Xcode 26+ and the iOS 26 SDK (Xcode 27.2 here).
- No downloaded executable code; the content database is bundled.
- Public APIs only (Compose, Skia, UIKit, AVFoundation, ML Kit).
- `PrivacyInfo.xcprivacy` is inside the app bundle.
- `CADisableMinimumFrameDurationOnPhone=true` is in `Info.plist` for 120 Hz
  iPhones; Compose enforces it at launch.
- No other platform's name, icon, or imagery in the iOS UI or metadata.
- TestFlight build runs on a real iPhone and iPad before submission.
- `docs/privacy.html` names iOS storage, permissions, and no-iCloud behaviour.
- `store/ios-listing.md` is current and local.

## Known gaps for the first submission

- ML Kit's digital-ink framework has no arm64 iOS Simulator slice, so the
  simulator build omits the pod (`BIHUA_MLKIT=1 pod install` for device work).
  Rosetta 2 is installed; the iOS 26.5 runtime is still arm64-only, so an
  x86_64 simulator app cannot run. Recognition is proven on the connected
  iPhone (zh-Hans, 一); real-stroke and iPad accuracy still need the P4 seam.
- The Apple Developer Program is renewed through 27 November 2027 (team
  `DUST62RX27`). A paired iPhone 17e (iOS 27.2) and a paired iPad (9th
  generation), both with Developer Mode on, are connected. The login keychain
  has an Apple Development identity, so signed Debug builds run on both.
  TestFlight is unblocked once the archive is ready.
- The local privacy page and landing are updated for both platforms. The live
  GitHub Pages copy must be deployed before the listing is sent for review.
