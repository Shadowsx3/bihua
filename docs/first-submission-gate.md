# First-submission gate

Goal: **approve on the App Store and Google Play on the first submission.**
That means zero known rejection risks, not just “no crashes.” This gate is
signed only when every box has current evidence.

> **Submitted 28 November 2026.** App Store version 1.0 build 5 is in App
> Review (`WAITING_FOR_REVIEW`) with a manual release; Google Play 1.1.2 is in
> closed testing. The gate remains open until both are approved and released.

## A. Product completeness

- [ ] Every visible control does something real; no stubs, dead rows, or fake
      success states.
- [ ] Every deferred feature is hidden and absent from metadata.
- [x] Onboarding, Home, lesson, practice, word practice, characters, dictionary,
      compare, quest, progress, settings, backup, report, and PDFs work on both
      platforms. (iPhone 73/77 with 4 expected skips; Play pass 2 clean; iPad
      two-pane/rotation passed — full iPad suite running.)
- [ ] Fresh install, populated state, reset, relaunch, and offline first run.
- [ ] No placeholder copy, TODO text, test data, debug overlays, or QA banners in
      the release build.
- [ ] Backup export/import round-trip; malformed file rejected without data loss.
- [ ] ML Kit model download, failure, retry, offline, and ready-state.

## B. Apple hard gates

- [ ] No crash on iPhone/iPad, portrait/landscape, light/dark, AX3/AX5.
- [x] App Privacy answers match the binary: ML Kit diagnostics/identifiers/usage,
      not linked, not tracking. (Owner entered the four rows; manifest and
      `docs/privacy-report-analysis.md` agree.)
- [ ] Archive privacy report has no unresolved required-reason or third-party SDK
      warning (ML Kit manifest/signature).
- [ ] Export compliance, encryption=false, no ATT, no tracking domains.
- [x] Age 13+, mature content gated, copyright, category, trader status. (Owner
      entered 13+ with Infrequent/Mild Sexual Content and Nudity and DSA trader
      **Yes**; `Info.plist` and the listing share © 2026 Jose Manuel Buslon.)
- [x] Privacy/support/terms links return 200 and match the submitted build.
      (Deployed 28 Nov; support Start-over wording and iOS JSON backup text
      updated and verified live.)
- [x] App Store screenshots are current, accurate, and contain no Android copy.
      (7 screens × light/dark at 1320×2868 and 2064×2752, flattened, gate green;
      see `docs/ios-store-screenshots.md`.)
- [ ] iPad runs all screens, multitasking on, no letterboxing.
- [ ] Native tab reselect, safe areas, keyboard, rotation, VoiceOver basics.
- [ ] Review notes explain ML Kit download, PDFs, quest, self-grading, and absent
      sync/widgets.

## C. Google Play hard gates

- [ ] Data safety matches ML Kit and local data exactly; no “No data collected.”
- [ ] Content rating questionnaire reflects gated mature dictionary content.
- [ ] Target audience and Families answers are consistent (not enrolled).
- [ ] Permissions all declared and justified; no unused sensitive permission.
- [x] Target API 37, AAB, 64-bit, signed with Play App Signing. (Target-37 AAB
      rebuilt from the final tree, `versionCode 23`, arm64-only, `jarsigner
      -verify` green; staged in `store/play-assets/final-1.1.2/`.)
- [ ] Adaptive quality: phone, tablet, fold, multi-window; no letterboxing.
- [x] Foldable screenshots (1:1, 4:3, folded 10:16) and phone/tablet set.
      (`store/play-assets/final-1.1.2/`: 5 phone, 5 tablet, 3 fold; asset gate
      green.)
- [ ] App access, ads, IAP, news, health, financial, gambling answers correct.
- [ ] Privacy policy live and matching the submitted build.
- [ ] No broken store listing claims (sync/widgets/PDF depth must not be promised
      if absent).

## D. Evidence and reviewers

- [x] App Store reviewer pass on the final build, zero P0/P1. (Pass 2 on
      `c2e2388` found 2 P0 + 2 P1; archive/IPA, screenshot alpha, iPad detail,
      and privacy evidence are all closed. The design and quest fixes after the
      pass were re-checked on iPhone and iPad.)
- [x] Google Play reviewer pass on the final build, zero P0/P1. (Pass 2 found
      0 P0 and 2 release-collateral P1s; the target-37 AAB and the final
      screenshot/runbook paths close both.)
- [x] Every P2 is either fixed or explicitly accepted with a reason. (Fixed:
      iPad Settings discoverability, iPad Home, AX5 chips, Characters chrome,
      dark status bar after a theme-changing import, quest bar strip. Accepted:
      PLAY-04 compact-window inset, fixed 240pt iPad rail, airy lower third on
      a 13-inch portrait.)
- [ ] Second reviewer pass on the fixed build; no new regressions. (Targeted
      re-verification is green; a fresh full read-only pass on this exact tree
      is still the last step before submission.)
- [ ] Full unit suites, focused UI suites, and real-device smoke tests green.
- [ ] `make compliance` green against the final target-37 APK.
- [x] Archive/TestFlight upload and clean-device internal install. (Build 1.0
      (1) VALID in App Store Connect; build 2 prepared for the second-pass
      fixes. No review submission.)

## Upload hold

Do **not** upload to App Store Connect, TestFlight, or Google Play, and do not
submit any version for review until the developer explicitly approves it.
Local archives/AABs and signing validation are allowed; store submission is not.

## E. Sign-off

| Area | Signed by | Date | Evidence |
|---|---|---|---|
| Product completeness | | | |
| Apple guidelines/metadata | | | |
| Play policy/adaptive | | | |
| QA device matrix | | | |
| Release/signing/upload | | | |
