# Play Console upload — Bihua 1.1.5 (versionCode 26)

**Status: uploaded and submitted for review on 6 December 2026** from the AAB
below (SHA-256 `1800cc5e…`). Keep it in closed testing; do not start a
production rollout until the review and the closed-test smoke are done.

The AAB is uploaded by hand. The artifact below was rebuilt from the final
2 December 2026 tree and passed `scripts/play-audit.sh` (versionCode 26,
target 37, arm64-only, upload-key signed). It includes the 1.1.5 content fixes
(Hangul names, kana/Hanja checks, polyphonic readings), the scrolling and backup
work, the tour accessibility window, the asynchronous iOS first load, 48 dp
calendar days, the backup nudge, bulk actions and reset, the spoken-label and
contrast checks, and the legacy cleanup.
1.1.4 (25) is already in the closed test; do not upload it again.

## Artifact

- AAB: `store/play-assets/final-1.1.5/bihua-1.1.5.aab`
- AAB SHA-256:
  `1800cc5ea0bca639d635cec0fc72af4eea84fe3e9fb50fbae8eaf65504ec9a87`
- Size: 24 MB
- `targetSdk` / `compileSdk`: 37, `minSdk` 29, arm64-v8a
- Signature: `CN=Bihua, OU=Mobile, O=Shadowsx3` (`jarsigner -verify` reports
  “jar verified”)
- Release name: `1.1.5 closed test`
- Release notes: `store/release-notes-1.1.5.txt` (`<en-US>` block)
- Screenshots/assets: reuse the `store/play-assets/ready-1.1.2/` gallery; the
  patch does not change the store-visible screens. Update the Settings caption
  only if you recapture it.

Do not reuse a hash from an earlier build. A source or resource change makes the
old binary stale. The older `upload-1.1.2/` folder is historical and must not be
uploaded: its AAB is target 36 and predates the word-practice fix.

## Upload order

Upload the AAB from `store/play-assets/final-1.1.5/`. Upload images from `store/play-assets/ready-1.1.2/`. The **filename prefix is the
gallery order**; the first image becomes the cover.

### 1-phone (7, 1080 × 1920)

`01-home.png`, `02-characters.png`, `03-practice.png`, `04-dictionary.png`,
`05-worksheet.png`, `06-progress.png`, `07-spell-quest.png`

### 2-tablet-10-inch (5, 2560 × 1600)

`01-home.png`, `02-characters.png`, `03-practice.png`, `04-progress.png`,
`05-settings.png`

### 3-tablet-7-inch (5, 1920 × 1200)

`01-home.png`, `02-characters.png`, `03-practice.png`, `04-progress.png`,
`05-settings.png`

### 4-foldable (3)

`01-1x1-home.png` (2208 × 2208), `02-4x3.png` (2400 × 1800),
`03-outer-10x16.png` (1080 × 1728)

### 5-graphics

`01-icon-512.png` (512 × 512), `02-feature-graphic-1024x500.png`
(1024 × 500)

If the console shows a single Tablet slot instead of 7-inch and 10-inch
slots, upload the 10-inch set there.

Run `scripts/verify-store-assets.sh` before uploading; it checks the folder
counts and rejects any alpha channel.

## Release notes to paste

Use the `<en-US>` block in `store/release-notes-1.1.5.txt`.

## After upload

- Do not submit for review. The owner approves the review submission
  explicitly.
- Keep the build in the closed test track until the App Store and Play first
  submissions are approved together.
