# Teacher review guide — Chinese and Japanese

Bihua is being reviewed by Chinese and Japanese teachers. This is the review
surface, what is shipped, and what is intentionally out of scope.

## What the app teaches

- **Chinese (Simplified / Traditional):** HSK 1–9 character course, pinyin
  reading, English meaning, stroke order, example words.
- **Japanese:** hiragana, katakana, Jōyō kanji, readings in kana, English
  meaning, stroke order, example words.
- **Korean** is also shipped and can be reviewed the same way.

Content counts from the current build:

| Script | Characters | Words | Missing stroke guide |
|---|---:|---:|---:|
| Simplified | 3180 | 10,865 | 0 |
| Traditional | 3163 | 5,840 | 4 |
| Japanese | 2286 | 6,391 | 0 |
| Korean | 2239 | 11,266 | 447 (Hangul jamo) |

## Where to review

- **Characters tab** — search, status/level/frequency filters, collapsed level
  headers. Tap a character for detail.
- **Character detail** — character, reading, meaning, level, strokes, Details
  (frequency, radical, structure, etymology), example words, family/components,
  memory hook, review history.
- **Practice** — trace with the real stroke guide, play stroke order, write
  from memory; the check is evidence only, never an automatic grade.
- **Dictionary** — search by character, pinyin/reading, or English meaning.
- **Lesson** — Meet → Trace → Write, then the learner grades Again/Hard/Good/Easy.
- **Spell quest** — a game layer for writing practice; it is not graded and does
  not affect the schedule.
- **Settings → Course** — switch between Simplified, Traditional, Japanese,
  Korean.

## What we need reviewed

1. Reading and meaning accuracy, including tone marks, kana/okurigana, and
   English glosses.
2. Example word choice and reading; flag words that are archaic, misleading,
   or not the most useful example.
3. Level label (HSK, Jōyō, geup) and frequency ordering.
4. Stroke count, stroke order, and any character with no guide.
5. Missing, duplicate, or wrong entries.
6. UI wording in the study flow (for example “reading”, “meaning”, “check”).

## Intentional behaviour (not bugs)

- The learner self-grades; ML Kit provides handwriting evidence only.
- “Practice only” and quest results are not scheduled reviews.
- There is no account, sync, or automatic backup; backup is a manual file.
- Mature example words are hidden until enabled in Settings.
- iOS downloads the ML Kit ink model per script on first use.

## Review export

Run:

```bash
python3 scripts/teacher-review-export.py
```

It writes UTF-8 CSVs to `store/teacher-review/`:

- `characters_<script>.csv` — character, reading, meaning, level, strokes,
  guide strokes, frequency.
- `words_<script>.csv` — word, reading, meaning, mapped characters, levels, and
  an error column (word/character mismatch, unknown mapping).
- `README.txt` — counts and checklist.

## Feedback

- **In app:** Settings → Help → Send feedback (opens the support page).
- Include the script, character or word, what is shown, and the expected
  correction.
- For a batch review, send the edited CSV with a `correction` column and a
  `notes` column.

## Known gaps at review time

- The iOS in-app report composer with diagnostics is not built yet; feedback
  goes through the support link.
- The iOS progress/worksheet PDFs are simpler than Android’s.
- Japanese and Chinese content is source-derived; the review CSVs are the source
  of truth for what ships.
