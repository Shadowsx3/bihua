# Privacy report analysis — TestFlight build 1.0 (5)

Source: `/tmp/bihua-asc-archive5/Bihua.xcarchive/Products/Applications/Bihua.app`,
exported from the Release archive uploaded to TestFlight on 28 Nov 2026.
Xcode’s Organizer “Generate Privacy Report” produces the PDF; this is the same
data read directly from every bundled `PrivacyInfo.xcprivacy`.

## App manifest (`Bihua.app/PrivacyInfo.xcprivacy`)

- Tracking: **false**; tracking domains: none.
- Collected data (all not linked, not tracking, App Functionality + Analytics):
  - Other Diagnostic Data
  - Device ID
  - Product Interaction
  - Other Usage Data
- Required-reason APIs:
  - User Defaults — `CA92.1`
  - File Timestamp — `C617.1`
  - Disk Space — `E174.1`
  - System Boot Time — `35F9.1`

This matches the App Privacy answers: diagnostics, identifiers, and usage data
through ML Kit, not linked, not tracking, App Functionality + Analytics.

## SDK manifests in the archive

| Bundle | Collected data | Accessed APIs |
|---|---|---|
| GoogleDataTransport | Other Diagnostic Data (Analytics only) | — |
| GoogleUtilities | — | File Timestamp `C617.1`, User Defaults `C56D.1` |
| GTMSessionFetcher | — | User Defaults `CA92.1` |
| GoogleToolboxForMac (+Logger) | — | User Defaults `CA92.1` |
| SSZipArchive | — | File Timestamp `0A2A.1` |
| FBLPromises, nanopb | — | — |

## Findings

1. **No contradiction between the manifest and App Privacy.** The app manifest
   carries all four declared rows; every row is not linked and not tracking.
2. **ML Kit ships no `PrivacyInfo.xcprivacy` of its own.** `MLKitCommon`,
   `MLKitDigitalInkRecognition`, `MLKitMDD`, and `GoogleMLKit` are statically
   linked and contribute no manifest bundle. The app manifest covers the data
   they process, and the TestFlight upload was accepted without ITMS-91053/
   91056 warnings. Residual risk: a future App Review privacy-report check will
   see the app-level rows but not an SDK-level manifest. Keep the app rows in
   sync with the policy and listing.
3. **GoogleDataTransport declares diagnostics for Analytics only**, while the
   app declares App Functionality + Analytics. The broader app purpose is
   correct: the SDK is used for model transport and diagnostics.
4. **Required-reason reasons are internally consistent**: app and SDKs use the
   standard User Defaults, File Timestamp, Disk Space, and Boot Time reasons.
   Xcode accepted the archive; no missing-reason warning was emitted.
5. **No sensitive categories:** no location, contacts, photos, audio, health,
   financial, messages, browsing, or advertising data. No ATT prompt and no
   tracking domains.

## Verdict

The submitted privacy declaration and the built app agree. The only residual
gap is that Google’s ML Kit frameworks themselves do not carry a privacy
manifest; the upload was accepted, so this is a monitoring item rather than a
current blocker.
