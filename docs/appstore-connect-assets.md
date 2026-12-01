# App Store Connect assets — Bihua 1.0

App Store Connect app **6839862816** (`com.bassmd.bihua`), version **1.0**,
localization **en-US** (id `1a3956a7-4050-49d2-a56a-53e764ed49ab`).

## Uploaded gallery (28 Nov 2026)

| Slot | API display type | Pixel size | Images |
|---|---|---|---|
| iPhone 6.9″ | `APP_IPHONE_67` | 1320 × 2868 | 7 |
| iPad 13″ | `APP_IPAD_PRO_3GEN_129` | 2064 × 2752 | 7 |

Order on both: Home → Characters → character detail → Dictionary → Practice →
Progress → Settings.

The API enum has no `APP_IPHONE_69`; `APP_IPHONE_67` is the current large-iPhone
slot and accepts 1320 × 2868 images (processed to `COMPLETE`).

Source renders: `store/appstore-assets/final-1.0/{iphone,ipad}/`. They are
composed from real captures with the warm caption band from
`store/marketing/cards-store.html`; every file is flat RGB with no alpha.

## Product page header and search results

| Placement | API type | Size | Source |
|---|---|---|---|
| Product page header | `PRODUCT_PAGE_HEADER_ASSET` | 3840 × 1646 (21:9) | `store/marketing/store-creative.html` |
| Search results | `APP_STORE_SEARCH_RESULTS_ASSET` | 2880 × 1920 (3:2) | same page, `?layout=vertical` |

Both were uploaded to Asset Library as `CREATIVE_ASSETS`, processed to
`PREPARE_FOR_SUBMISSION`, and placed on the en-US localization; the placements
are `ACTIVE` and travel with version 1.0 when it is submitted. Key artwork
(mascot, wordmark, headline) sits inside the documented safe areas.

## Build and submission

- TestFlight build 5 (`f7e0b627-d36e-4066-b497-7f06983072be`) is `VALID` and
  attached to version 1.0.
- TestFlight build 6 (`b5a0448c-0eb5-4693-92bb-7ca84c2bad74`) is `VALID` for
  1.0.1; it was not submitted for review.
- TestFlight build 7 (`d8d6af98-b357-45db-9a83-9609fcc4d7cb`) is `VALID` for
  1.0.1; it carries the post-6 fixes and was not submitted for review.
- Review submission `641800e4-28f5-40e6-859b-6fff8e4f9cf5`, submitted
  28 November 2026 19:13 UTC, state `WAITING_FOR_REVIEW`, manual release.

## Re-upload

1. Re-render the captioned cards (Chrome, window size equals the slot size).
2. Flatten any alpha with `swift tools/flatten-png.swift`.
3. Delete the existing screenshot sets and re-create them with
   `APP_IPHONE_67` / `APP_IPAD_PRO_3GEN_129`.
4. POST each screenshot, PUT the upload operations, then PATCH `uploaded` with
   the MD5 checksum.
5. Poll the set until every asset is `COMPLETE`.

The gallery is the same on build 1 and build 2; none of the quest changes
touch the captured screens.

The working uploader used the App Store Connect API key `HM4T2LU99K` with
issuer `d9189924-bbf1-4751-8303-c35ef0040af1`. No review submission is made by
any of these steps.
