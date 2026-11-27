# Android QA findings — 2026-11-27

Local debug QA on `feat/android-qa`, based on `511a2dc`. No release build,
AAB, archive, or version bump was produced. Testing was stopped mid-run on
request, so the phone suite is partial and fold/tablet were not started.

## Build tested

| Item | Value |
|---|---|
| Source commit | `511a2dc936e0ccb8de539ac54d1f9f5a9e43e7e3` |
| Version | 1.1.2 (`versionCode` 23) |
| Variant | `:composeApp:assembleDebug` |
| APK used for journeys | `cb1f59cb4f2bdeb4a887367962458e5759eacc87bda56e0542685295dbb4ea7d` |
| First APK (before QA fix) | `992c7b1297153e889239bca057adb6019b6f812d5087b99bdacff68610b2216b` |

Build/version details: `.qa/android-qa/build-info.txt`.

## Profiles actually run

| AVD | Profile | Result |
|---|---|---|
| `voxbloom` | phone (1080×2400, 420 dpi) | smoke + partial `--full` |
| `bihua_fold` | fold-inner / fold-outer | **not run** (stop request) |
| `bihua_tablet` | tablet | **not run** (stop request) |

`voxbloom` was cold-booted headless with swiftshader. Fold and tablet AVDs
were never started; no profile was silently skipped as passed.

## Counts

| Run | Pass | Fail | Interrupted | Not run |
|---|---:|---:|---:|---:|
| `scripts/smoke.sh` (phone) | 1 | 0 after fix | 0 | 0 |
| `scripts/journey.sh --profile phone --full` | 10 | 2 | 1 | 111 of 124 |
| fold standard | 0 | 0 | 0 | 9 |
| fold-outer standard | 0 | 0 | 0 | 9 |
| tablet standard | 0 | 0 | 0 | 8 |

The smoke test had one initial failure (stale greeting selector, below) and
passed on rerun. Phone full scenarios completed: `fresh`, `day1`, `daily20`,
`daily80`, `navigation`, `navigation-deep`, `characters-scroll`,
`study-tools-pdf`, `monkey`, `resume`, `caught-up`, `completion`. `missed-week`
was interrupted during setup when testing stopped. The remaining 111 phone
scenarios were not run.

## Failures and classification

### 1. All seeded journeys — QA settings bridge missing — real debug build bug (fixed)

**Symptom:** every scenario except `fresh` failed during fixture setup with
`QA settings bridge did not confirm the write: no marker`.

**Cause:** after the KMP refactor, the debug-only `QaBridgeReceiver` class was
compiled into the APK, but its manifest lived in
`composeApp/src/androidDebug/AndroidManifest.xml`, which AGP's manifest merger
does not read. The installed package had no receiver, so the broadcast was
enqueued and never delivered.

**Classification:** real app/debug packaging bug (not a stale test selector,
not an emulator fault).

**Fix:** `composeApp/build.gradle.kts` now points the `debug` source-set
manifest at `src/androidDebug/AndroidManifest.xml`. The merged manifest lists
the receiver and seeding works.

**Evidence:** `.qa/android-qa/qa-bridge/evidence.txt`.

### 2. `phone/navigation-deep` — `not visible: Your name` — stale selector (fixed, unverified)

**Observed:** the Profile page renders correctly, but it deliberately has no
name field; it now shows **Your pet** and the pet/companion picker. The
scenario still expected `Your name`. This matches the documented product
change in `docs/backlog.md:274` (“Profile simplified for privacy and stores:
no name field…”).

**Classification:** stale test selector after an intentional UI change.

**Fix:** the Profile marker in `qa/scenarios.py` is now `Your pet`. Not rerun
because testing was stopped.

**Evidence:** `.qa/android-qa/navigation-deep/failed.png` and `failed.xml`.

### 3. `phone/characters-scroll` — `not visible: of 2 to Known` — stale selector (fixed, unverified)

**Observed:** character detail shows **“1 of 2 known”**. Both Android and
shared implementations already use the grammatical copy
(`CharactersScreen.kt:1266`, `CharactersOverviewScreen.kt:1200`); only the
scenario still expected the old `of 2 to Known` wording.

**Classification:** stale test selector; no app defect.

**Fix:** both scenario occurrences now wait for `of 2 known`. Not rerun because
testing was stopped.

**Evidence:** `.qa/android-qa/characters-scroll/failed.png` and `failed.xml`.

### 4. `scripts/smoke.sh` — `Home did not return` — stale selector (fixed, passed)

**Observed:** smoke returned to Home successfully, but waited for the literal
`Hello`. Home now uses the intentional time-aware greeting
(`Greeting.kt`: Good morning / Good afternoon / Good evening / Hi there).

**Classification:** stale smoke selector.

**Fix:** smoke accepts any of the four greetings; rerun passed end to end.

**Evidence:** `.qa/android-qa/smoke/initial-failure-home.png`,
`.qa/android-qa/smoke/initial-failure-home.xml`, `.qa/android-qa/smoke/pass.log`.

### 5. `phone/day1` first attempt — session did not start — environment/flake (fixed, passed on rerun)

**Observed:** on a cold app start while the ink-reader preparation banner was
up, the first tap on “Learn 5 new” was swallowed; Home stayed visible. A manual
tap and an immediate rerun both started the session.

**Classification:** environment/timing flake (cold Compose window), not an app
defect.

**Fix:** `start_session()` now retries the same primary action and re-checks
the session state instead of failing on the first swallowed tap.

**Evidence:** `.qa/android-qa/day1-cold-tap/initial-session-failed.png`,
`.qa/android-qa/day1-cold-tap/rerun-pass.log`.

No other failures occurred in the completed phone scenarios.

## Changes made

- `composeApp/build.gradle.kts` — merge the debug QA receiver manifest.
- `qa/driver.py` — time-aware Home greeting helper; `start_session()` retry.
- `qa/devices.py` — wait longer for the first QA broadcast (cold start) and
  surface a bridge failure immediately.
- `qa/scenarios.py` — use the greeting helper; Profile marker `Your pet`;
  character-detail copy `of 2 known`.
- `scripts/smoke.sh` — accept the time-aware Home greeting.
- `docs/android-qa-findings.md` — this report.

No production UI or behavior was changed. The only shared/build change is the
debug-only manifest wiring; release builds still do not contain the QA bridge.

## Visual QA

Per `docs/visual-qa-checklist.md`, the two failed screenshots were read back:

- Profile: pet picker is aligned, labels readable, no clipped or duplicate
  content; missing name field is intentional.
- Character detail: “1 of 2 known” is correct and legible; lower Details rows
  sit below the fold inside a scrollable page, not clipped by the nav bar.

No UI change was made, so no new visual baseline or checklist sweep was
required. Known landscape word-practice issues in `docs/android-ui-bugs.md`
(WP-01/WP-02) were **not exercised** by the phone-full preset and remain
unverified in this run.

## What remains

- Finish the interrupted phone suite (`missed-week` onward; 111 scenarios).
- Run fold-inner/fold-outer and tablet (`--standard`, or full per profile).
- Re-run `navigation-deep` and `characters-scroll` to confirm the selector
  updates.
- Re-run full suite once more after fixes.
- Investigate landscape word practice (WP-01/WP-02) separately; this run did
  not cover a landscape profile.

## Evidence

All copied under `.qa/android-qa/`:

- `build-info.txt`
- `qa-bridge/evidence.txt`
- `smoke/initial-failure-home.png`, `smoke/initial-failure-home.xml`,
  `smoke/pass.log`
- `navigation-deep/failed.png`, `navigation-deep/failed.xml`,
  `navigation-deep/error.txt`, `navigation-deep/result.json`
- `characters-scroll/failed.png`, `characters-scroll/failed.xml`,
  `characters-scroll/error.txt`, `characters-scroll/result.json`
- `day1-cold-tap/initial-session-failed.png`,
  `day1-cold-tap/initial-session-failed.xml`, `day1-cold-tap/run.log`,
  `day1-cold-tap/rerun-pass.log`
- `reports/phone-full-partial.log`
- `voxbloom-emulator.log`

Raw harness run: `.qa/runs/20261127-193649-31196/`.
