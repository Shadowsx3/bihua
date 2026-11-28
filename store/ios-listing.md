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
- Version 1.0, build 1. iPhone and iPad, iOS 18.0+.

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

## What's new (version 1.0)

First iPhone and iPad release. Four courses, the writing-first review loop, the
offline dictionary, the character browser, free practice, stroke order,
compare, progress with a PDF report, a printable practice sheet, spell quest
and grimoire, study lists, backup export/import, sounds, and optional local
reminders.

## App Privacy answers

- App Privacy is **Yes**: Google ML Kit processes the SDK data below. The
  developer does not collect study data, and there is no developer server.
- App Privacy: **Yes → Diagnostics, Identifiers, Usage Data**, not linked and
  not tracking, for App Functionality and Analytics (Google ML Kit SDK:
  on-device recognition, optional model download, limited diagnostics).
- Android separately declares the same ML Kit SDK data in Play Data safety.
- Tracking: no. No advertising identifier, no ATT prompt.
- Data linked to the user: none (no account).
- Privacy manifest: `iosApp/Bihua/PrivacyInfo.xcprivacy`, plus the pods' own
  manifests.
- Required-reason APIs: user defaults (CA92.1), file timestamps, disk space,
  system boot time.

## Review notes (as submitted)

No account and no purchase: open the app and start studying. Setup can be skipped.

The app works offline by default. Home, reviews, dictionary, practice, and worksheets need no connection. The handwriting hint downloads its reader once (about 20 MB) and then recognizes offline. If the download is skipped or the device is offline, Check falls back to local stroke and shape feedback and the app stays fully usable.

Handwriting recognition uses Google ML Kit and runs on the device. ML Kit may send limited diagnostics and usage data to Google. That is disclosed in App Privacy as Diagnostics and Usage Data, not linked to the user's identity and not used for tracking. No character, word, note, review, or ink stroke is transmitted, and the developer receives no analytics.

Mature dictionary words are off by default and require a confirmation dialog. The default experience shows none of them.

This build has no local sync, no home-screen widgets, and no crash attachment. Those are separate features and are not advertised anywhere in this version.

The report composer lets the learner send feedback through their own mail or messenger; nothing is sent automatically. See the privacy policy at https://shadowsx3.github.io/bihua/privacy.html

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
