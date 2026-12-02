# Bihua iOS listing (local draft, never committed)

Status: P0 draft for the eventual 1.0. Nothing here is published. `store/` is
private. Keep answers consistent with `docs/ios-app-store-checklist.md`,
`PRIVACY.md`, and the About screen.

## App information

- Name: Bihua
- Subtitle: Characters by hand, offline
- Bundle id: `com.bassmd.bihua`
- Primary category: Education
- Secondary category: None
- Price: Free. No in-app purchases, no subscription, no donation link.
- Age rating: 13+ (Infrequent/Mild Sexual Content and Nudity; mature glosses
  off by default and gated). Shared Location: No. Dating: No.
- Copyright: © 2026 Jose Manuel Buslon. All rights reserved.
- Content rights: the app includes third-party dictionary and stroke data
  (CC-CEDICT, KanjiVG, Make Me a Hanzi, JMdict/Korean sources). Licences and
  attribution are in `THIRD_PARTY_NOTICES.md`; the app does not include
  user-generated public content.
- Support URL: https://shadowsx3.github.io/bihua/support.html
- Privacy policy URL: https://shadowsx3.github.io/bihua/privacy.html
- User privacy choices URL: https://shadowsx3.github.io/bihua/privacy.html#rights
- Marketing URL: https://shadowsx3.github.io/bihua/
- Version 1.0.1, build 7. iPhone and iPad, iOS 18.0+.

## Promotional text (135 characters)

Write characters from memory. Four courses, a guide that fades, and a schedule that waits for you. No account, no ads, no subscription.

## Description (as submitted)

Bihua is a writing app for Chinese, Japanese, and Korean characters. You get a cue, a blank canvas, and a guide that fades as the character becomes familiar. Then you write it from memory and choose the grade.

Writing is the default task, because producing a character from memory is what makes it stick. Pronunciation and meaning checks are optional, and you can turn either one on without turning writing off.

Four courses: Simplified Chinese, Traditional Chinese, Japanese, and Korean, including Hangul and Hanja. Characters are the study items. Words, readings, and meanings are context.

A schedule that explains itself: FSRS-7 or SBD, with a target recall you choose. A hard review comes back sooner. An easy one moves out. You can fit the model to your own history.

Practice that is not a second queue: word practice, paper check, drawing drills, and a spell quest that turns a clean cast into light. None of it creates cards or review debt.

A dictionary that teaches: readings, meanings, stroke order, components, example words, and a direct path into writing practice.

Print real practice: A4 or Letter worksheets with numbered models, tracing cells, and grids, ready for a printer.

Private by default. Progress, notes, and history stay on the device. The handwriting hint downloads its reader once, about 20 MB, and then works without a connection. Without it, Check still gives local stroke and shape feedback.

Everything is included. Works with a stylus or your finger, on iPhone and iPad.

No account, no ads, no subscription, and no developer analytics.

## Keywords (100 characters)

handwriting,Chinese,Japanese,Korean,characters,kanji,hanzi,hangeul,offline,flashcards,writing

## What's new (version 1.0.1)

Import the Android `.zip` backup directly from Files, reliable weekday
reminders, a count-free iOS reminder that stays truthful, and fixes to the
lesson queue, XP ledger, paused sessions, and progress recovery. It also fixes
the Korean ㅇ reading crash, caps very large worksheets, limits imported text
files, and clamps hostile imported chart dates.

Build 7 adds a backup reminder with one-tap access, larger calendar day
targets, bulk character actions (mark known, suspend, reset) with a real
single-character reset, and a guided tour that now reads cleanly with
VoiceOver and TalkBack. The first release added four courses, the
writing-first review loop, the offline dictionary, the character browser,
free practice, stroke order, compare, progress with a PDF report, a printable
practice sheet, spell quest and grimoire, study lists, backup export/import,
sounds, and optional local reminders.

## App Privacy answers

- App Privacy is **Yes**: Google ML Kit processes the SDK data below. The
  developer does not collect study data, and there is no developer server.
- App Privacy: **Yes → Diagnostics, Identifiers, Usage Data**, not linked and
  not tracking, for App Functionality and Analytics (Google ML Kit SDK:
  on-device recognition, automatic model download, limited diagnostics).
- Android separately declares the same ML Kit SDK data in Play Data safety.
- Tracking: no. No advertising identifier, no ATT prompt.
- Data linked to the user: none (no account).
- Privacy manifest: `iosApp/Bihua/PrivacyInfo.xcprivacy`, plus the pods' own
  manifests.
- Required-reason APIs: user defaults (CA92.1), file timestamps, disk space,
  system boot time.

## Review notes (as submitted)

Bihua is a local, offline study app for Chinese, Japanese, and Korean characters. There is no account, subscription, purchase, or advertising, so no sign-in is required; every feature is available immediately.

HOW TO REVIEW THE CORE FLOW
1. On first launch, tap "Skip setup" (or complete the short onboarding).
2. On Home, tap "Learn 5 new" (or "Start studying").
3. The lesson asks you to write the character from memory. Write any stroke on the canvas with a finger or Apple Pencil, then tap "Show answer" and choose a grade. Grading is self-assessed; the app never grades for you.
4. The Characters tab contains the course grid, dictionary, stroke order, compare, and study tools. Settings → Writing shows the handwriting model state.

HANDWRITING MODEL
Bihua uses Google ML Kit Digital Ink entirely on the device. The recognition model, about 20 MB per script, downloads automatically for the active script over HTTPS and then works offline. If the download is unavailable, the app remains fully usable: "Check" falls back to a local stroke and shape comparison. Ink, notes, review history, and study lists never leave the device, and the developer receives no analytics.

OTHER FLOWS
Progress exports a PDF report. Settings → Data exports and imports a JSON backup, including the Android `.zip` backup in 1.0.1 and later. Practice sheets produce an A4 or Letter PDF. The optional Spell quest is extra practice and is never graded.

CONTENT
The four courses include a dictionary with a small number of mature glosses. Mature content is off by default and requires a confirmation before it can be shown.

Tested on iPhone and iPad, iOS 18 and later, portrait and landscape. On iPad the five main sections appear in a sidebar.

## Open before submission

- Archive, export, and TestFlight: done (build 1.0 (1), valid). App Store
  review submission is **held until the owner explicitly approves**.
- Privacy, support, and terms pages are deployed and describe ML Kit.
- Age rating 13+, DSA trader status, and App Privacy were entered in App Store
  Connect by the owner.
- Still open: full iPad UI suite on the final build, ML Kit recognition and
  first-run offline on device, backup round-trip with a malformed file, and a
  recorded VoiceOver / Increase Contrast pass.
- Confirm the final 1024 icon before submission.
- Keep `make compliance` green; it fails on "Android" or Play imagery in the
  iOS UI.
