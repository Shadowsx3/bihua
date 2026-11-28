# Play Console upload — Bihua 1.1.2 (versionCode 23)

The AAB is uploaded by hand. The artifact below was rebuilt from the final
shared tree on 28 November 2026 and passed `make play-audit` (versionCode 23,
target 37, arm64-only, upload-key signed). Record the same SHA-256 in
`store/play-assets/README.md` before upload.

## Artifact

- AAB: `store/play-assets/final-1.1.2/bihua-1.1.2.aab`
- AAB SHA-256:
  `c7acfa3fd0a79ce34c925a2fcb76de4d6271c1be11df32a16dc1831c2530841f`
- Size: 24 MB
- `targetSdk` / `compileSdk`: 37, `minSdk` 29, arm64-v8a
- Signature: `CN=Bihua, OU=Mobile, O=Shadowsx3` (`jarsigner -verify` reports
  “jar verified”)
- Release name: `1.1.2 closed test`
- Release notes: `store/release-notes-1.1.2.txt` (`<en-US>` block)

Do not reuse a hash from an earlier build. A source or resource change makes the
old binary stale. The older `upload-1.1.2/` folder is historical and must not be
uploaded: its AAB is target 36 and predates the word-practice fix.

## Upload order

Upload from `store/play-assets/ready-1.1.2/`. The **filename prefix is the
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

Use the `<en-US>` block in `store/release-notes-1.1.2.txt`.

## After upload

- Do not submit for review. The owner approves the review submission
  explicitly.
- Keep the build in the closed test track until the App Store and Play first
  submissions are approved together.
