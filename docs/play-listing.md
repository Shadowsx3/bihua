# Play listing — canonical copy

Tracked record of the Google Play listing. The paste source is
`store/listing.md` (local, tracked); the plain-text boxes are
`store/short-description.txt` and `store/full-description.txt`. If this page and
those files disagree, the store files win and this page must be updated.

Last checked: 27 November 2026, Android 1.1.2 (versionCode 23).

## Canonical values

| Field | Value | Length |
| --- | --- | --- |
| App name | Bihua: Character Writing | 24 / 30 |
| Short description | Practise Chinese, Japanese and Korean handwriting with stroke feedback. | 71 / 80 |
| Full description | See `store/full-description.txt` | 2,877 / 4,000 |
| Category | Education | — |

The full description is 484 words and 34 lines. Counts include spaces and line
breaks and exclude the trailing newline.

## Tags (five)

1. Language education
2. Education
3. Dictionary
4. Pronunciation
5. Study guide

## URLs and contact

- Developer email: manuelbuslon22@gmail.com
- Website: https://shadowsx3.github.io/bihua/
- Support: https://shadowsx3.github.io/bihua/support.html
- Privacy policy: https://shadowsx3.github.io/bihua/privacy.html
- Terms of service: https://shadowsx3.github.io/bihua/terms.html

## Claim boundary

The full description may claim only current behaviour: four courses
(Simplified 3,180; Traditional 3,163; Japanese 2,286; Korean 2,239), handwriting
from a cue, stroke and shape feedback, FSRS-7 or SBD scheduling, the dictionary,
character detail, compare, word practice, worksheet PDF, progress PDF, spell
quest and grimoire, local progress, explicit backup export/import, and on-device
ML Kit with an optional ~20 MB model per script.

Do not add: sync, widgets, foldables, accounts, ads, in-app purchases,
MIT/open-source claims, the old 1,387 spell count, SQLite, or cloud claims.
Those are either absent from the shared binary or deliberately kept out of the
store copy. Keep the spell section to "ten chapters" without a spell total.

## Paste checklist

- [ ] App name: `Bihua: Character Writing`.
- [ ] Short description: paste `store/short-description.txt`; confirm 71
      characters in the Console counter.
- [ ] Full description: paste `store/full-description.txt`; confirm 2,877
      characters and no formatting loss.
- [ ] Category: Education.
- [ ] Tags: select the five above; drop any tag Play no longer offers.
- [ ] Store settings: developer email, website, support, privacy, and terms
      URLs match the list above and return HTTP 200.
- [ ] Graphics: upload from `store/play-assets/` only; this page does not
      duplicate assets.
- [ ] Release notes: use `store/release-notes-1.1.2.txt`, not the description.
- [ ] Data safety: follow `store/PLAY-CONSOLE-POLICY.md`; declare ML Kit
      diagnostics as recorded there.
- [ ] No excluded claim from the boundary list appears in any field.
- [ ] After publishing, open the live listing and diff the short and full copy
      against the store files.

This resolves AppDadz finding O1: the 71-character short description matches the
version quoted in the review and replaces the stale variants in the store files,
including the 78-character and 130-character copies.

## Mirrors that must match

- `store/listing.md`
- `store/short-description.txt`
- `store/full-description.txt`
- `store/play-assets/listing.md`
- `store/play-assets/full-description.txt`
- `store/translations/listing-en-US.csv`
