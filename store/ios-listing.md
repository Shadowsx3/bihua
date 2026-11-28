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

## Promotional text (170 characters)

Write Chinese, Japanese, and Korean characters by hand. A calm, offline
notebook with a real dictionary and a schedule that remembers for you.

## Description

Write Chinese, Japanese, and Korean characters by hand. Bihua shows a cue, you
write on paper-like ink, then reveal the reference and grade the attempt
honestly. A spaced schedule brings the character back just before you forget it.

Four courses: Simplified Chinese, Traditional Chinese, Japanese kanji with kana,
and Korean Hangul with Hanja. Switch any time, and each course keeps its own
schedule.

No account. No ads. No subscription. Everything is included.

Writing first. The review asks for the shape from memory, not for a multiple
choice. Reveal the reference when you are ready and choose Again, Hard, Good, or
Easy. The schedule adapts to that answer. A stroke-order view plays the
reference one stroke at a time when you want to check the order.

A real offline dictionary. Search meanings, readings, and words for the active
course. Characters can be browsed, filtered by status, and read in detail.

Practice without pressure. A separate ink pad with an optional reference never
changes your schedule.

Progress that tells the truth. Study days, known characters, reviews, and a
practice calendar stay on the device. Export a clean progress PDF when you want
a record you can keep or share.

Your data stays yours. Progress, notes, and settings live in the app's local
storage, and Settings → Data can export a JSON backup for another device. There
is no account to create, no developer analytics, and no advertising. A local
reminder is optional and requested only when you turn it on.

Bihua is made by one person in Uruguay, with care.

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

## Review notes

Bihua has no account, purchase, or ads. Open it and start. The first run works
fully offline: reach Home, tap Learn 5 new, write on the ink pad, reveal the
reference, and grade the attempt. The build includes the ML Kit Digital Ink
reader: the optional recognition model downloads about 20 MB per script, and
the app still works without it. It also includes the PDF progress report, the
worksheet PDF, spell quest and grimoire, and compare. Local sync, foldable
layouts, home-screen widgets, and crash attachment are absent from this build
and are not labelled inside the app. Mature dictionary glosses are off by
default and gated. Please test on both iPhone and iPad, portrait and landscape.

## Screenshots

- iPhone 6.9-inch: 7 captioned cards (1320×2868) — Home, Characters, detail,
  Dictionary, Practice, Progress, Settings.
- iPad 13-inch: the same 7 captioned cards with the iPad sidebar (2064×2752).
- Real captures with a warm caption band, from the same source revision as the
  TestFlight build. No splash, no widget imagery, no Mnemonic palace, no error
  or empty states. Sources: `store/appstore-assets/final-1.0/`.
- The Dictionary image shows real results for a search, not the suggestion
  state.
- Every file is flat RGB with no alpha channel; `scripts/verify-store-assets.sh`
  fails on alpha, wrong dimensions, or a missing screen.
- The icon is 1024 x 1024 with no alpha; re-render from the vector source before
  submission.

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
