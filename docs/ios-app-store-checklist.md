# iOS App Store checklist

Status: **1.0 approved**. Version 1.0.1, build 7 was submitted for App Review
on 6 December 2026 (submission `c56eacb5-55f0-4e52-afdf-a8f780f8a090`,
`WAITING_FOR_REVIEW`). The 1.0 submission was
`641800e4-28f5-40e6-859b-6fff8e4f9cf5`.
This is the list of questions App Store Connect and App Review ask, the answer
Bihua gives, and where the proof lives.

Plan: `docs/ios-kmp-plan.md`. The local listing draft is `store/ios-listing.md`
(never committed; `store/` is private).

## App information

| Question | Answer | Evidence |
|---|---|---|
| App name (30 chars) | Bihua | `iosApp/Bihua/Info.plist` |
| Subtitle (30 chars) | Characters by hand, offline | `store/ios-listing.md` |
| Primary category | Education | App Store Connect |
| Secondary category | None | — |
| Price | Free, no in-app purchase, no subscription, no donation link | App Store Connect |
| Copyright | © 2026 Jose Manuel Buslon | `NSHumanReadableCopyright` |
| Bundle id | `com.bassmd.bihua` | Xcode target |
| Version / build | 1.0.1 / 7 | `iosApp/project.yml`, App Store Connect |
| Devices | iPhone and iPad, universal, all orientations | `TARGETED_DEVICE_FAMILY=1,2` |
| Minimum iOS | 18.0 | deployment target |
| Release | Manual — goes live only when the owner releases it | App Store Connect |

## Age rating

| Question | Answer |
|---|---|
| Made for Kids / Kids Category | No |
| Age rating | **13+** (`TWELVE_PLUS`), mature dictionary content gated |
| Sexual content or nudity | Infrequent/Mild (mature dictionary words and definitions, off by default) |
| Profanity or crude humour | Infrequent/Mild |
| Alcohol, tobacco, or drugs | Infrequent/Mild (dictionary words) |
| Guns or other weapons | Infrequent/Mild (dictionary words) |
| Mature or suggestive themes | Infrequent/Mild |
| Horror/fear, violence, gambling, medical | None |
| User-generated content shared publicly | No |
| Messaging or chat | No |
| Advertising | No |
| Unrestricted web access | No |
| Shared Location (2026 descriptor) | No |
| Dating (2026 descriptor) | No |
| DSA trader status | **Yes — trader**, entered in App Store Connect |

## Privacy

| Question | Answer | Evidence |
|---|---|---|
| Privacy policy URL | `https://shadowsx3.github.io/bihua/privacy.html` | `docs/privacy.html` |
| Privacy choices URL | `https://shadowsx3.github.io/bihua/privacy.html#rights` | App Info localization |
| Support URL | `https://shadowsx3.github.io/bihua/support.html` | support page |
| Marketing URL | `https://shadowsx3.github.io/bihua/` | landing page |
| Data collected by the developer | None. No account, developer analytics, or ads. | Architecture |
| Third-party SDK | **Google ML Kit Digital Ink**, on-device; model downloads automatically (about 20 MB per script) | Podfile, build phase |
| App Privacy answer | **Yes** → Diagnostics (Other Diagnostic Data), Identifiers (Device ID), Usage Data (Product Interaction, Other Usage Data), **not linked**, **not tracking**, App Functionality + Analytics | App Store Connect, `docs/privacy-report-analysis.md` |
| Tracking | No; no advertising identifier, no ATT prompt | `PrivacyInfo.xcprivacy` (`NSPrivacyTracking=false`) |
| Tracking domains | None | manifest |
| Privacy manifest | Shipped at `iosApp/Bihua/PrivacyInfo.xcprivacy`; Google pods ship their own | build bundle |
| Required-reason APIs | User defaults (`CA92.1`), file timestamps (`C617.1`), disk space (`E174.1`), system boot time (`35F9.1`) | manifest |
| iCloud backup | Progress is outside iCloud backup; preferences may be included in the device backup. `UIFileSharingEnabled=false` | Info.plist, `PRIVACY.md` |

## Encryption and export compliance

| Question | Answer |
|---|---|
| Does the app use encryption? | Standard HTTPS only, for the automatic handwriting model download |
| Exempt? | Yes, `ITSAppUsesNonExemptEncryption=false` in Info.plist |
| Custom cryptography? | No |
| Local sync? | Absent on iOS (Android only) |

## Content rights and third-party content

| Question | Answer | Evidence |
|---|---|---|
| Does the app contain third-party content? | Yes — dictionary and stroke data from open licensed sources | `THIRD_PARTY_NOTICES.md`, `CONTENT-LICENSE.md` |
| Is the content licensed? | Yes; licences are listed under About → Licences and sources | About screen |
| Other platforms' names or logos in the app? | No. Android-only features are absent, not labelled (2.3.10) | string audit |

## Review notes (what App Review needs to know)

The submitted notes live in App Store Connect; the local copy is
`store/ios-listing.md`. In short:

1. No account, sign-in, purchase, subscription, name field, or ads. Open the app
   and it is ready; onboarding can be skipped.
2. The core loop works fully offline: Home → Learn, write, show answer, grade.
   Grading is self-assessed.
3. ML Kit Digital Ink runs on the device. The recognition model downloads
   automatically (about 20 MB per script) and then works offline; if it cannot
   download, local stroke/shape feedback keeps the app usable.
4. PDF progress report, worksheet PDF, spell quest, compare, study lists, and
   backup export/import are present.
5. Mature dictionary words and definitions are off by default and require a
   confirmation in Settings.
6. No local sync, home-screen widgets, foldable layouts, or crash attachment.

## Screenshots and artwork

- iPhone 6.9-inch: 7 captioned cards, 1320 × 2868.
- iPad 13-inch: the same 7 captioned cards, 2064 × 2752.
- Product-page header: 3840 × 1646.
- Search-results asset: 2880 × 1920.
- All flat RGB, no alpha; sources in `store/appstore-assets/final-1.0/` and
  `store/marketing/store-creative.html`. Upload record:
  `docs/appstore-connect-assets.md`.

## Current state

- App Store 1.0 is approved and released.
- 1.0.1 (7) is `VALID` on TestFlight and submitted for App Review.
- `iosApp/project.yml` now builds 7 for the next archive.

## Submission record

| Field | Value |
|---|---|
| Version | 1.0 |
| Build | 5 (`f7e0b627-d36e-4066-b497-7f06983072be`, `VALID`) |
| Submission | `641800e4-28f5-40e6-859b-6fff8e4f9cf5` |
| Submitted | 28 November 2026, 19:13 UTC |
| State | `WAITING_FOR_REVIEW` |
| Release | Manual |
