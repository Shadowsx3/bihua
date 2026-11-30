# Play Console policy and data answers

This is the answer sheet for the 1.1.2 upload (versionCode 23). It is
local-only, like the rest of `store/`. Keep it in step with the manifest, the
SDK list, and `docs/privacy.html`.

## Before you upload

1. Open **Policy and programs → App content**.
2. Complete or correct **Data safety** using the table below.
3. Review **Content rating**, **Target audience and content**, **Ads**, **App
   access**, and **Privacy policy**.
4. Deploy `docs/` so the privacy link serves the 1.1.2 policy, not the old
   1.0.5 page.
5. Upload the 1.1.2 AAB (versionCode 23) after the final signed build.
6. Add the current phone, tablet, and foldable screenshots.
7. Save the store listing, then review the release.

## Data safety

**Does your app collect or share any required user data types?** Yes.

| Data type | Collected | Shared | Ephemeral | Required | Purpose |
| --- | --- | --- | --- | --- | --- |
| Device or other IDs | Yes | No | No | Yes | Analytics |
| App info and performance: Diagnostics | Yes | No | No | Yes | Analytics |
| App activity: Other actions | Yes | No | No | Yes | Analytics |

- Google ML Kit sends per-installation identifiers, device and app information,
  performance metrics, API configuration, feature input/output size, feature
  version, event type, error codes, configured languages, and usage events.
  ML Kit uses Google's SDK transport for these diagnostics. Bihua does not
  include a separate analytics, crash-reporting, or advertising SDK.
- ML Kit uses HTTPS and says it does not share with third parties. Google is a
  service provider. Mark **not shared**.
- Do not select location, personal info, financial info, health, messages,
  photos or videos, audio, files and docs, calendar, contacts, or web browsing.
- The chosen pet stays on the device unless the learner starts an
  export or a settings sync.
- Study reminders are local notifications. They collect nothing.
- Android cloud backup and device-to-device app-data transfer are disabled in
  the manifest. Progress, notes, profile, models, and crash files are not copied
  into a Google backup or OS migration. Bihua has its own export and sync.
- **Encryption in transit: Yes.** ML Kit uses HTTPS. Local sync uses TLS with a
  per-session certificate pinned by a 10-character code. The code is checked
  during the handshake before the request is sent. The transfer qualifies for
  Google's end-to-end encryption exemption.
- **Data deletion: Yes.** Settings → Data → Start over, or uninstall. There is
  no account. Use <https://shadowsx3.github.io/bihua/privacy.html>.
- **Ephemeral: No.** Do not mark ML Kit as ephemeral. It sends retained
  diagnostics and usage analytics. Marking it ephemeral would hide it from the
  listing and contradict the privacy policy.

If the current form says **No data collected**, it is wrong. Change it before
promoting the release.

## Content rating

Answer the IARC questions honestly.

- Category: Education / Reference / Language learning.
- No sexual imagery, pornography, gambling mechanic, or violent game content.
- The dictionary includes references to sexual content, crude language, and
  other mature themes. The mature entries are off by default, require a
  confirmation, and are filtered from review cues, detail, search, recent
  practice, and word practice.
- Do not claim the dictionary has no mature content.
- The questionnaire should be redone whenever this content changes. Expect a
  rating such as Teen / PEGI 12.

## Target audience and content

- Target age: **13 and over** (Play Console currently shows 13+).
- Do not include under-13; that would enter the Families policy.
- 13–15 are included deliberately; the privacy policy keeps the
  “under the age of digital consent” parent/guardian caveat for countries where
  that is higher. Do not change this back to 16+ without the developer.
- Do not opt into the Families program unless the mature dictionary content and
  ML Kit diagnostics have been reviewed for that audience.

## App content declarations

| Question | Answer |
| --- | --- |
| Ads | No |
| App access | All functionality is available without a login or special access |
| In-app purchases | No |
| News app | No |
| Health app | No |
| Financial features | No |
| Government app | No |
| Gambling | No |
| Political advertising | No |
| COVID-19 contact tracing | No |
| Families program | Not participating |
| User-generated content | Notes and study list are local; no public sharing or social feed |
| Account deletion | No account; in-app reset and uninstall |
| Privacy policy | <https://shadowsx3.github.io/bihua/privacy.html> |
| Category | Education |

## Permissions and notifications

- Internet and network state: model downloads and local sync.
- POST_NOTIFICATIONS: requested only when the learner turns on study reminders.
  Reminders are off by default.
- ACCESS_LOCAL_NETWORK: requested only when the learner opens Sync on
  Android 17+; it is used for same-Wi-Fi device pairing.
- No location, camera, microphone, contacts, SMS, call log, external storage,
  advertising ID, or billing.
- WAKE_LOCK, RECEIVE_BOOT_COMPLETED, and FOREGROUND_SERVICE are transitive
  WorkManager declarations. The app does not start a foreground service directly.
- `usesCleartextTraffic` is absent. Local sync uses TLS.
- The avatar is a built-in drawn pet. No photo picker or photo-library permission
  is used.

## Privacy policy

- Local source: `docs/privacy.html`, version 1.1.2, last updated 26 November
  2026.
- Public URL: <https://shadowsx3.github.io/bihua/privacy.html>.
- The public page must be deployed before the upload. A policy that opens but
  describes an older build is a compliance gap.
- The policy covers local data, network actions, permissions, ML Kit
  diagnostics, sharing and retention, backups, crash reports, reminders,
  security, children and age, GDPR/UK GDPR rights and legal bases,
  international transfers, California, and contact.
- The same page now also describes the iOS app (Application Support, no iCloud
  backup, no local sync, the iOS permission set, and App Store App Privacy).
  The Play Data safety answers are unchanged; the iOS additions do not add a
  Play data type.

## Foldable screenshots

Upload 3 to 8. The required shapes are 1:1, 4:3, and 10:16. Use the current
`store/play-assets/final-1.1.2/` set. The Mnemonic palace is intentionally not shown.

## 1.1.5 values

- Version name: 1.1.5
- Version code: 26
- Release notes: `store/release-notes-1.1.5.txt` (`<en-US>` block)
- AAB: rebuild the signed bundle from the final tree before upload.
- Do not reuse the older hash after a new build. Record the final AAB and APK
  SHA-256 values in `store/play-assets/README.md` and
  `store/PLAY-UPLOAD.md`.
