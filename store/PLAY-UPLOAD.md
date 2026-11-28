# Play Console upload — Bihua 1.1.2 (versionCode 23)

The AAB is uploaded by hand. The artifact below was rebuilt from the final
shared tree on 28 November 2026 and passed `make play-audit` (versionCode 23,
target 37, arm64-only, upload-key signed). Record the same SHA-256 in
`store/play-assets/README.md` before upload.

## Artifact

- AAB: `store/play-assets/final-1.1.2/bihua-1.1.2.aab`
- AAB SHA-256:
  `cab7ab2b27a6a8f6053c11ab7c93fd7f9f2cdbf5817ede4d06ecc7b90276f346`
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

Upload in this order so the first phone image becomes the listing cover. All
files live in `store/play-assets/final-1.1.2/`.

### Phone (7, captioned cards)

1. `bihua-1.1.2-phone-01-home.png` — write it from memory; today's plan
2. `bihua-1.1.2-phone-02-characters.png` — four scripts, one shelf
3. `bihua-1.1.2-phone-03-practice.png` — every stroke, in order
4. `bihua-1.1.2-phone-04-dictionary.png` — a dictionary that teaches
5. `bihua-1.1.2-phone-05-worksheet.png` — one tap, A4 PDF
6. `bihua-1.1.2-phone-06-progress.png` — the shape of your memory
7. `bihua-1.1.2-phone-07-spell-quest.png` — cast what you remember

### Feature graphic

`bihua-1.1.2-feature-graphic.png` (1024 × 500) replaces the old banner with
the current Practice screen.

### Tablet (5, 10-inch two-column)

1. `bihua-1.1.2-tablet-10-home.png`
2. `bihua-1.1.2-tablet-10-characters.png`
3. `bihua-1.1.2-tablet-10-practice.png`
4. `bihua-1.1.2-tablet-10-progress.png`
5. `bihua-1.1.2-tablet-10-settings.png`

### Foldable (3: 1:1, 4:3, folded 10:16)

1. `bihua-1.1.2-fold-1x1-home.png` (2208 × 2208)
2. `bihua-1.1.2-fold-4x3.png` (2400 × 1800)
3. `bihua-1.1.2-fold-outer-10x16-home.png` (1080 × 1728)

Run `scripts/verify-store-assets.sh` before opening the Play Console; it fails
on a missing phone/tablet/fold image, a wrong size, or a reversed navigation
bar.

## Release notes to paste

Use the `<en-US>` block in `store/release-notes-1.1.2.txt`.

## After upload

- Do not submit for review. The owner approves the review submission
  explicitly.
- Keep the build in the closed test track until the App Store and Play first
  submissions are approved together.
