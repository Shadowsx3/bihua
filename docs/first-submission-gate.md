# First-submission gate

Goal: **approve on the App Store and Google Play on the first submission.**
That means zero known rejection risks, not just “no crashes.” This gate is
signed only when every box has current evidence.

## A. Product completeness

- [ ] Every visible control does something real; no stubs, dead rows, or fake
      success states.
- [ ] Every deferred feature is hidden and absent from metadata.
- [ ] Onboarding, Home, lesson, practice, word practice, characters, dictionary,
      compare, quest, progress, settings, backup, report, and PDFs work on both
      platforms.
- [ ] Fresh install, populated state, reset, relaunch, and offline first run.
- [ ] No placeholder copy, TODO text, test data, debug overlays, or QA banners in
      the release build.
- [ ] Backup export/import round-trip; malformed file rejected without data loss.
- [ ] ML Kit model download, failure, retry, offline, and ready-state.

## B. Apple hard gates

- [ ] No crash on iPhone/iPad, portrait/landscape, light/dark, AX3/AX5.
- [ ] App Privacy answers match the binary: ML Kit diagnostics/identifiers/usage,
      not linked, not tracking.
- [ ] Archive privacy report has no unresolved required-reason or third-party SDK
      warning (ML Kit manifest/signature).
- [ ] Export compliance, encryption=false, no ATT, no tracking domains.
- [ ] Age 13+, mature content gated, copyright, category, trader status.
- [ ] Privacy/support/terms links return 200 and match the submitted build.
- [ ] App Store screenshots are current, accurate, and contain no Android copy.
- [ ] iPad runs all screens, multitasking on, no letterboxing.
- [ ] Native tab reselect, safe areas, keyboard, rotation, VoiceOver basics.
- [ ] Review notes explain ML Kit download, PDFs, quest, self-grading, and absent
      sync/widgets.

## C. Google Play hard gates

- [ ] Data safety matches ML Kit and local data exactly; no “No data collected.”
- [ ] Content rating questionnaire reflects gated mature dictionary content.
- [ ] Target audience and Families answers are consistent (not enrolled).
- [ ] Permissions all declared and justified; no unused sensitive permission.
- [ ] Target API 37, AAB, 64-bit, signed with Play App Signing.
- [ ] Adaptive quality: phone, tablet, fold, multi-window; no letterboxing.
- [ ] Foldable screenshots (1:1, 4:3, folded 10:16) and phone/tablet set.
- [ ] App access, ads, IAP, news, health, financial, gambling answers correct.
- [ ] Privacy policy live and matching the submitted build.
- [ ] No broken store listing claims (sync/widgets/PDF depth must not be promised
      if absent).

## D. Evidence and reviewers

- [ ] App Store reviewer pass on the final build, zero P0/P1.
- [ ] Google Play reviewer pass on the final build, zero P0/P1.
- [ ] Every P2 is either fixed or explicitly accepted with a reason.
- [ ] Second reviewer pass on the fixed build; no new regressions.
- [ ] Full unit suites, focused UI suites, and real-device smoke tests green.
- [ ] `make compliance` green against the final target-37 APK.
- [ ] Archive/TestFlight upload and clean-device internal install.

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
