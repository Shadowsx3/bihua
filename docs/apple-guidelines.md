# Apple guidelines for Bihua (iOS)

**Authoritative Apple checklist for the Bihua iOS app.** Reviewed 27 November
2026 against Apple's live App Review Guidelines, Human Interface Guidelines, App
Privacy pages, App Store Connect help, and TestFlight/DSA pages. Apple's
guidelines are living documents; re-check the linked page before every
submission.

This file is the source of truth for Apple-guideline status. It supersedes the
Apple-specific status claims in `docs/compliance.md`,
`docs/ios-app-store-checklist.md`, `docs/ios-design-guidelines.md`, and
`docs/ios-release.md` where they disagree. Those pages remain useful for the
automated audit and the detailed release runbook; fix them when they conflict
with this file rather than treating an old "done" as evidence.

## Applies to Bihua

- **Product:** Bihua 1.0 (build 1), bundle `com.bassmd.bihua`, Education,
  free, iPhone and iPad, minimum iOS 18.0. Source:
  `iosApp/project.yml`, `iosApp/Bihua.xcodeproj/project.pbxproj`.
- **No account, no sign-in, no IAP/subscription/donation, no ads, no ad ID, no
  developer analytics or crash SDK, no tracking and no ATT prompt.** Source:
  `docs/compliance.md`, `PRIVACY.md`, `docs/privacy.html`; confirmed by the
  absence of StoreKit/AdSupport/ATT imports and by `make compliance`.
- **Local-first:** progress, notes, settings, and study lists stay in the app
  container. Export is a user-initiated Files/share-sheet action. Optional
  local reminders are scheduled with `UNUserNotificationCenter`; there is no
  server component.
- **One third-party data processor:** Google ML Kit Digital Ink (pod
  `GoogleMLKit/DigitalInkRecognition ~> 9.0`). It runs recognition on device,
  downloads an optional recognition model, and may send limited SDK
  diagnostics. **App Privacy must be answered "Yes"** for Diagnostics,
  Identifiers, and Usage Data, not linked and not tracking, for App
  Functionality and Analytics. This is a declaration to confirm in App Store
  Connect, not something the binary proves by itself.
- **Age claim:** **13+**. Mature dictionary glosses exist but are off by
  default and gated; under Apple's 2026 rating values, infrequent/mild sexual
  content or nudity maps to 13+, not 16+. Set 13+ in the App Store Connect
  questionnaire and record it there; see **M-4**.
- **Devices:** iPhone and iPad only. No widgets, no watchOS/tvOS/visionOS app,
  no Mac Catalyst, no foldable target, and no local sync in 1.0. Source:
  `TARGETED_DEVICE_FAMILY = "1,2"`, no `.appex`, no App Group, and
  `capabilities.widgets/localSync/foldables = false`.
- **Shell:** native `UITabBarController` with five tabs and one
  `UINavigationController` per tab; Compose renders the content inside each
  native screen. It is not a Compose-drawn tab bar. Source:
  `iosApp/Bihua/RootTabs.swift`.
- **Store readiness:** not shippable yet. Export/upload is blocked by missing
  signing profiles, no TestFlight device pass has been recorded, final App
  Store screenshots are absent, and the DSA trader answer is confirmed but not
  yet entered in App Store Connect. The local iOS listing now matches the
  current binary.

Android/Google Play is out of scope here. Play answers remain in
`docs/compliance.md` and `docs/dsa-trader.md`.

## How to read the checklist

| Status | Meaning |
|---|---|
| **Pass** | Evidence exists in the current tree or in a check run during this review. |
| **Gap** | Missing, contradictory, or not evidenced. The action column says what closes it. |
| **N/A** | The guideline does not apply because the feature is absent by design. |
| **Verify** | The answer is a store declaration. Confirm it in App Store Connect; it is not a pass until the submitted answer is recorded. |

`Owner` is a role, not a person: **App owner** = Shadowsx3, **iOS** = the iOS
workstream, **QA** = device/accessibility testing, **Release** = archive,
signing, upload, and store metadata.

## 1. Safety

| ID | Requirement and source | Bihua action / evidence | Status | Owner |
|---|---|---|---|---|
| S-1 | No objectionable content; mature material must be appropriate and controlled ([ARC 1.1](https://developer.apple.com/app-store/review/guidelines/#objectionable-content)). | 52 mature dictionary glosses exist. `includeMatureContent` defaults to `false` (`settings/Models.kt:278`); enabling it requires the confirmation dialog in `ui/SettingsScreen.kt:532-552`; the dictionary filters on the setting. | **Pass** | App owner |
| S-2 | User-generated public content needs filtering, reporting, blocking, and contact info ([ARC 1.2](https://developer.apple.com/app-store/review/guidelines/#user-generated-content)). | No public UGC, sharing feed, chat, or public profile. Notes, lists, and backups stay local. | **N/A** | App owner |
| S-3 | Kids Category has extra rules; "for kids" wording is reserved ([ARC 1.3](https://developer.apple.com/app-store/review/guidelines/#kids-category), [ARC 2.3.8](https://developer.apple.com/app-store/review/guidelines/#accurate-metadata)). | Not enrolled in Kids, not made for kids, and metadata does not use "for kids/children". The claimed audience is general study, not children. | **Pass** | App owner |
| S-4 | No physical harm, medical claims, or dangerous use ([ARC 1.4](https://developer.apple.com/app-store/review/guidelines/#physical-harm)). | Handwriting study aid; no health measurement, diagnosis, treatment, or safety-critical claim. | **N/A** | App owner |
| S-5 | Provide an easy way to contact the developer; support URL must work ([ARC 1.5](https://developer.apple.com/app-store/review/guidelines/#developer-information)). | `https://shadowsx3.github.io/bihua/support.html` returns 200 and is linked from About (`IosShell.kt:1030-1031`). | **Pass** | App owner |
| S-6 | Handle user information securely ([ARC 1.6](https://developer.apple.com/app-store/review/guidelines/#data-security), [ARC 5.1.1](https://developer.apple.com/app-store/review/guidelines/#data-collection-and-storage)). | No account credentials; study data stays in the app container; exports only leave through the system Files/share sheet the learner chooses; no developer server receives notes or history. | **Pass** | iOS |

## 2. Performance

| ID | Requirement and source | Bihua action / evidence | Status | Owner |
|---|---|---|---|---|
| P-1 | Submit a final, complete, tested build with no placeholders or half-finished flows ([ARC 2.1](https://developer.apple.com/app-store/review/guidelines/#app-completeness)). | Settings, study tools, tour, compare, mnemonic studio, lists, backup, XP/resume, and a11y batches have landed. Open completeness items are tracked in `docs/ios-parity-todo.md` (progress scoping, report composer, PDF depth). No current archive exists under `build/ios`. | **Gap** | iOS / Release |
| P-2 | Metadata and review notes must accurately describe the binary ([ARC 2.3](https://developer.apple.com/app-store/review/guidelines/#accurate-metadata), [ARC 2.3.1](https://developer.apple.com/app-store/review/guidelines/#accurate-metadata)). | `store/ios-listing.md` now states the optional ML Kit model download, PDF progress reports, the worksheet PDF, spell quest, compare, and the features that are absent (sync, widgets, foldables, crash attachment). The listing matches the binary; enter the same text in App Store Connect review notes. | **Pass** | App owner / Release |
| P-3 | Use public APIs and do not download executable code that changes features ([ARC 2.5.1](https://developer.apple.com/app-store/review/guidelines/#software-requirements), [ARC 2.5.2](https://developer.apple.com/app-store/review/guidelines/#software-requirements)). | Compose/Skia, UIKit, AVFoundation, UniformTypeIdentifiers, UserNotifications, and ML Kit are public frameworks. The automatic download is ML model data, not executable app code; the content database is bundled. | **Pass** | iOS |
| P-4 | iPhone apps should run on iPad whenever possible ([ARC 2.4.1](https://developer.apple.com/app-store/review/guidelines/#hardware-compatibility)). | `TARGETED_DEVICE_FAMILY = "1,2"`; iPad has all four orientations; `UIRequiresFullScreen = false`. `make compliance` reports "iOS iPhone and iPad target" and "iOS iPad multitasking". | **Pass** | iOS |
| P-5 | Support the declared minimum OS; ship on a current SDK ([ARC 2.5.1](https://developer.apple.com/app-store/review/guidelines/#software-requirements)). | `project.yml` and the Xcode project set `IPHONEOS_DEPLOYMENT_TARGET = 18.0`; README badges iOS 18+; `docs/ios-app-store-checklist.md` also says 18.0. The app-side answer is iOS 18.0 everywhere. | **Pass** | iOS |
| P-6 | Core functionality must work offline/on IPv6-only networks; no dead backend ([ARC 2.1](https://developer.apple.com/app-store/review/guidelines/#app-completeness), [ARC 2.5.5](https://developer.apple.com/app-store/review/guidelines/#software-requirements)). | First run reaches Home and a review without network; content is bundled. Network is used only for the optional ML Kit model/download and SDK traffic. No developer-run backend. The clean offline device run is still required in R-5. | **Pass** | iOS / QA |
| P-7 | Widgets, extensions, and notifications must relate to the app; absent features must not be faked ([ARC 2.5.16](https://developer.apple.com/app-store/review/guidelines/#software-requirements), [ARC 2.3.10](https://developer.apple.com/app-store/review/guidelines/#accurate-metadata)). | No widget extension, App Group, `.appex`, sync UI, or foldable layout in the first build. `iosApp/BihuaWidgets` exists as deferred source but is not an Xcode target and is not embedded. The in-app UI does not label Android-only features. | **N/A** | iOS |

## 3. Business

| ID | Requirement and source | Bihua action / evidence | Status | Owner |
|---|---|---|---|---|
| B-1 | Unlocking digital features requires In-App Purchase; no external purchase steering ([ARC 3.1.1](https://developer.apple.com/app-store/review/guidelines/#in-app-purchase)). | Free app, no IAP, no subscription, no donation link, no external purchase link, no license key. Everything is included. | **N/A** | App owner |
| B-2 | Ad-supported apps must follow ad content/targeting rules ([ARC 2.5.18](https://developer.apple.com/app-store/review/guidelines/#software-requirements)). | No ads, no ad SDK, no advertising identifier, no ATT prompt. | **N/A** | App owner |
| B-3 | Do not require login when account features are not significant; offer account deletion if accounts exist ([ARC 4.8](https://developer.apple.com/app-store/review/guidelines/#login-services), [ARC 5.1.1(v)](https://developer.apple.com/app-store/review/guidelines/#data-collection-and-storage)). | No account, sign-in, social login, or account deletion surface. The app is usable on first launch. | **N/A** | App owner |
| B-4 | Choose the right category, price, and copyright; keep them accurate ([ARC 2.3.5](https://developer.apple.com/app-store/review/guidelines/#accurate-metadata)). | Intended: Education, Free, © 2026 Jose Manuel Buslon. Confirm the App Store Connect record shows the same and that no secondary category is set. | **Verify** | Release |
| B-5 | Use third-party content only with rights and attribution ([ARC 2.3.9](https://developer.apple.com/app-store/review/guidelines/#accurate-metadata), [ARC 5.2](https://developer.apple.com/app-store/review/guidelines/#intellectual-property)). | Dictionary/stroke sources are licensed; licences are in `THIRD_PARTY_NOTICES.md`, `CONTENT-LICENSE.md`, and About → Licences. No third-party marks or other apps' imagery in the UI. | **Pass** | App owner |

## 4. Design

| ID | Requirement and source | Bihua action / evidence | Status | Owner |
|---|---|---|---|---|
| D-1 | Use a tab bar for top-level navigation, with labels and familiar icons ([HIG Tab bars](https://developer.apple.com/design/human-interface-guidelines/tab-bars)). | Native `UITabBarController` with Home, Characters, Practice, Progress, Settings; each has a title and SF Symbol; one `UINavigationController` per tab (`RootTabs.swift:10-15, 215-219`). Compose renders content, not the tab bar. | **Pass** | iOS |
| D-2 | Preserve each tab's state; tapping the selected tab should return to its root ([HIG Tab bars](https://developer.apple.com/design/human-interface-guidelines/tab-bars)). | Each tab keeps its own `UINavigationController`; `BihuaTabBarController.tabBarController(_:shouldSelect:)` pops the selected tab to its root. It stands down when a sheet is presented, onboarding is visible, or a quest/review owns the screen. UI tests: `testReselectingATabReturnsItToItsRoot`, `testReselectingATabDoesNotTearDownAnImmersiveFlow`. | **Pass** | iOS |
| D-3 | Use native push navigation and the interactive swipe-back gesture ([HIG Navigation and search](https://developer.apple.com/design/human-interface-guidelines/navigation-and-search)). | `RootNavigationController` keeps a native back button, re-enables `interactivePopGestureRecognizer`, and prevents popping the root (`RootTabs.swift:256-295`). | **Pass** | iOS |
| D-4 | Use system sheets/alerts for modal tasks and destructive confirmations; one sheet at a time ([HIG Sheets](https://developer.apple.com/design/human-interface-guidelines/sheets)). | Destructive confirmations now present a real `UIAlertController` through the `NativeConfirmation` platform seam: Start over, delete study list, and discard lesson. Android keeps its Compose dialog. Import previews, mature-content, and other non-destructive choice dialogs are still Compose, so the broader modal-task conversion is not finished. | **Gap** | iOS / Design |
| D-5 | Support Dynamic Type, including Accessibility sizes ([HIG Typography](https://developer.apple.com/design/human-interface-guidelines/typography), [HIG Accessibility](https://developer.apple.com/design/human-interface-guidelines/accessibility)). | `DynamicType.kt` maps all 12 `UIContentSizeCategory` values (xS–AX5) and listens for `UIContentSizeCategoryDidChangeNotification`; `MainViewController.kt:29` wraps the app in `IosDynamicType`. The full layout audit at AX sizes is A-1. | **Pass** | iOS |
| D-6 | Respect the system appearance; avoid a redundant app-only appearance switch ([HIG Dark Mode](https://developer.apple.com/design/human-interface-guidelines/dark-mode)). | Default is `ThemeMode.SYSTEM` (`settings/Models.kt:236`); Light/Dark are explicit overrides; appearance updates live and the shell applies it to the tab/navigation chrome (`RootTabs.swift:87-112`). A `-theme-dark` UI test exists. Contrast is A-4. | **Pass** | iOS |
| D-7 | Prefer system controls and native feedback over Material controls/ripples ([HIG Buttons](https://developer.apple.com/design/human-interface-guidelines/buttons)). | Destructive actions no longer use a Compose dialog: they present the system alert (D-4). Switches, segmented controls, the study-list overflow menu, and press ripples inside shared screens are still Compose, so this remains design debt rather than a review blocker. | **Gap** | iOS / Design |
| D-8 | Use the share sheet and document picker; do not build a custom file browser ([ARC 2.5.15](https://developer.apple.com/app-store/review/guidelines/#software-requirements)). | `UIActivityViewController` for JSON/PDF/worksheet; `UIDocumentPickerViewController` for JSON import, with the iPad popover anchored (`RootTabs.swift:25-45, 76-85`). | **Pass** | iOS |
| D-9 | Request notification permission in context; notifications must relate to the app ([HIG Privacy](https://developer.apple.com/design/human-interface-guidelines/privacy), [ARC 4.5.4](https://developer.apple.com/app-store/review/guidelines/#apple-sites-and-services)). | `IosReminders.apply` calls `requestAuthorization` only when reminders are enabled and days are selected; notifications are local weekday reminders, not marketing (`platform/IosReminders.kt:26-47`). | **Pass** | iOS |
| D-10 | Respect safe areas, keyboard, rotation, and multitasking ([HIG Layout](https://developer.apple.com/design/human-interface-guidelines/layout)). | Safe-area pass on iPhone 17 and iPad Pro 11-inch portrait/landscape covers Home, Characters, Practice, Progress, Settings, Character detail, Dictionary, Study lists, Report, onboarding, lesson, word practice, and the quest; Settings search and Dictionary search keep their fields above the keyboard; the floating tab bar reserves its real height. Evidence: `.qa/hig/`. Stage Manager resize and the remaining pushed flows still need a dedicated capture. | **Gap** | QA / iOS |
| D-11 | Adapt to iPad size classes; use a readable width and consider a sidebar ([HIG Tab bars](https://developer.apple.com/design/human-interface-guidelines/tab-bars), [HIG Layout](https://developer.apple.com/design/human-interface-guidelines/layout)). | iPad Characters now uses a real two-pane grid + detail at ≥700×600, with selection and filters preserved; narrow widths keep the pushed detail. A 13-inch/Stage Manager review is still required. A native sidebar is implemented. | **Pass** | Design / QA |
| D-12 | Do not include other mobile platforms' names, icons, or imagery ([ARC 2.3.10](https://developer.apple.com/app-store/review/guidelines/#accurate-metadata)). | No "Android" string in the iOS Swift UI; `make compliance` passes "no Android/Play wording in iOS Swift UI". Latent risk: shared `GuidedTour.kt:204` says "free on Google Play", but the tour is hidden on iOS in 1.0. Gate that string before enabling the tour. | **Pass** | iOS |

## 5. Legal / Privacy

| ID | Requirement and source | Bihua action / evidence | Status | Owner |
|---|---|---|---|---|
| L-1 | Link a public privacy policy in App Store Connect and inside the app ([ARC 5.1.1(i)](https://developer.apple.com/app-store/review/guidelines/#data-collection-and-storage)). | `https://shadowsx3.github.io/bihua/privacy.html` returns 200; About → Privacy policy opens it (`IosShell.kt:1027-1029`); `make compliance` checks the in-app link. | **Pass** | App owner |
| L-2 | Policy must state what is collected, third parties, retention/deletion, and how to withdraw consent ([ARC 5.1.1(i)](https://developer.apple.com/app-store/review/guidelines/#data-collection-and-storage)). | `PRIVACY.md` and `docs/privacy.html` cover local storage, no account/ads/developer analytics, ML Kit diagnostics, the automatic model download, iOS permissions, retention, reset/uninstall, and rights/contact. | **Pass** | App owner |
| L-3 | Support URL must be public and current ([ARC 1.5](https://developer.apple.com/app-store/review/guidelines/#developer-information)). | `https://shadowsx3.github.io/bihua/support.html` returns 200 and is linked from About. | **Pass** | App owner |
| L-4 | Terms URL must be public/HTTPS/stable where a trader declaration requires it ([DSA help](https://developer.apple.com/help/app-store-connect/manage-compliance-information/manage-european-union-digital-services-act-trader-requirements/)). | `https://shadowsx3.github.io/bihua/terms.html` returns 200, has an effective date of 27 November 2026, and covers Android and iOS. | **Pass** | App owner |
| L-5 | Disclose all data collected by the app and third-party SDKs; "Yes" means data leaves the device ([App Privacy details](https://developer.apple.com/app-store/app-privacy-details/)). | Declare **Yes** for Diagnostics → Other Diagnostic Data; Identifiers → Device ID; Usage Data → Product Interaction and Other Usage Data. All **not linked**, **not tracking**, purposes **App Functionality + Analytics**, through ML Kit only. Confirm the exact four rows in App Store Connect. | **Done** (owner confirmed the four rows, 28 Nov 2026) | Release |
| L-6 | Tracking requires ATT and declared tracking domains; no fingerprinting ([App Privacy details](https://developer.apple.com/app-store/app-privacy-details/), [Required reason APIs](https://developer.apple.com/documentation/bundleresources/describing-use-of-required-reason-api)). | No ATT prompt, no advertising identifier, no tracking domains; `NSPrivacyTracking = false`, `NSPrivacyTrackingDomains` empty. | **Pass** | iOS |
| L-7 | Ship a privacy manifest with required-reason API declarations ([Privacy manifest files](https://developer.apple.com/documentation/bundleresources/privacy-manifest-files)). | `iosApp/Bihua/PrivacyInfo.xcprivacy` ships in the app target and declares user defaults, file timestamps, disk space, and system boot time. `make compliance` checks all four. | **Pass** | iOS |
| L-8 | Every required-reason API use must have an approved reason ([Required reason APIs](https://developer.apple.com/documentation/bundleresources/describing-use-of-required-reason-api)). | Manifest reasons: UserDefaults `CA92.1`, file timestamp `C617.1`, disk space `E174.1`, boot time `35F9.1`. Confirm the Xcode privacy report after archiving; remove any reason the report does not need. | **Pass** | iOS |
| L-9 | Third-party SDKs that require a manifest/signature must ship one ([Third-party SDK requirements](https://developer.apple.com/support/third-party-SDK-requirements/)). | The ML Kit frameworks themselves ship no `PrivacyInfo.xcprivacy`; only GoogleDataTransport declares Other Diagnostic Data. The app manifest now declares the full four-row ML Kit data set so the archive report is not empty. The combined archive privacy report and any ITMS-91053/91056 messages are still required before upload. | **Gap** | Release |
| L-10 | Request only data needed for core functionality; use out-of-process pickers ([ARC 5.1.1(ii)-(iii)](https://developer.apple.com/app-store/review/guidelines/#data-collection-and-storage)). | Info.plist has no camera, microphone, photo library, contacts, location, local network, or tracking usage strings. The only runtime permission is notifications. Files import uses the system picker. | **Pass** | iOS |
| L-11 | Answer export compliance accurately ([App Store Connect export compliance](https://developer.apple.com/help/app-store-connect/manage-app-information/manage-export-compliance/)). | `ITSAppUsesNonExemptEncryption = false`; standard HTTPS only for the automatic model download; no custom cryptography, VPN, or proprietary encryption. | **Pass** | Release |
| L-12 | Explain retention and deletion; do not retain data without a basis ([ARC 5.1.1(i)](https://developer.apple.com/app-store/review/guidelines/#data-collection-and-storage)). | No account and no developer copy of study data. Settings → Start over / uninstall removes local data; backup files are user-controlled. | **Pass** | App owner |
| L-13 | Declare DSA trader status in App Store Connect; EU distribution shows verified trader contact details ([DSA help](https://developer.apple.com/help/app-store-connect/manage-compliance-information/manage-european-union-digital-services-act-trader-requirements/)). | Decision confirmed: **Yes — trader**. `docs/dsa-trader.md` records the trader decision for both stores and the public ToS URL `https://shadowsx3.github.io/bihua/terms.html`. Enter trader status and the EU contact details in App Store Connect; that entry is the only remaining step. | **Done** (owner entered **Yes — trader**, 28 Nov 2026) | App owner / Release |
| L-14 | Provide a privacy-choices URL where users can manage/delete data ([App Privacy details](https://developer.apple.com/app-store/app-privacy-details/)). | `https://shadowsx3.github.io/bihua/privacy.html#rights` returns 200 and explains local deletion/contact. | **Pass** | App owner |

## 6. Accessibility

| ID | Requirement and source | Bihua action / evidence | Status | Owner |
|---|---|---|---|---|
| A-1 | Text must remain usable at large Dynamic Type sizes, up to AX5 ([HIG Accessibility](https://developer.apple.com/design/human-interface-guidelines/accessibility), [HIG Typography](https://developer.apple.com/design/human-interface-guidelines/typography)). | The 12-category scale is implemented (D-5). The a11y batch fixed AX3 clipping in Practice, memory levels, lesson, word cues, character detail, calendar, and search; a final AX5 pass across every screen is still not recorded. | **Gap** | QA / Design |
| A-2 | Every control needs a spoken label, value, and hint where needed ([HIG Accessibility](https://developer.apple.com/design/human-interface-guidelines/accessibility)). | Shared Compose UI has 251 semantics/contentDescription references, the Dictionary toolbar button has a label, and the a11y batch added missing labels (word eraser, mnemonic switches) and a quest live region. A full VoiceOver walkthrough is still not recorded. | **Gap** | QA / iOS |
| A-3 | Hit regions must be at least 44x44 pt ([HIG Buttons](https://developer.apple.com/design/human-interface-guidelines/buttons)). | The a11y batch raised stroke playback, word tools, lesson/quest controls, grimoire pager, chips, calendar, and action rows to 44/48. A final device tap-target pass is still required. | **Gap** | QA / Design |
| A-4 | Support Increase Contrast, Bold Text, Button Shapes, and legible light/dark contrast ([HIG Accessibility](https://developer.apple.com/design/human-interface-guidelines/accessibility), [HIG Dark Mode](https://developer.apple.com/design/human-interface-guidelines/dark-mode)). | No evidence that the Compose theme reads these settings or that body/secondary/disabled contrast was checked in both appearances. Capture light/dark comparisons with Increase Contrast on. | **Gap** | QA / Design |
| A-5 | Respect the system Reduce Motion setting ([HIG Accessibility](https://developer.apple.com/design/human-interface-guidelines/accessibility)). | `IosAccessibility` mirrors `UIAccessibilityIsReduceMotionEnabled`; the Swift shell seeds it at launch and observes `UIAccessibilityReduceMotionStatusDidChangeNotification`. The shared quest, tour, lesson reveal, and word-practice motion read `effectiveReduceMotion(inAppSetting)`, which ORs the system flag with the in-app switch, so the in-app setting can only add reduction. Tested by `IosAccessibilityTest`. | **Pass** | iOS |
| A-6 | VoiceOver order, rotor navigation, and custom actions for canvas controls ([HIG Accessibility](https://developer.apple.com/design/human-interface-guidelines/accessibility)). | Design checklist still asks for Check/Show answer/Undo/Clear custom actions, heading/form rotor support, and no focus traps in sheets. Not evidenced. | **Gap** | QA / iOS |
| A-7 | Accessibility Nutrition Labels must reflect features you actually support ([HIG Accessibility](https://developer.apple.com/design/human-interface-guidelines/accessibility)). | Optional App Store Connect labels. Do not claim VoiceOver, Larger Text, or Contrast until A-1–A-6 pass. | **N/A** | Release |

## 7. Metadata / Screenshots

| ID | Requirement and source | Bihua action / evidence | Status | Owner |
|---|---|---|---|---|
| M-1 | App name ≤ 30 characters; subtitle accurate and ≤ 30 characters ([ARC 2.3.7](https://developer.apple.com/app-store/review/guidelines/#accurate-metadata)). | Name "Bihua" (5); subtitle "Characters by hand, offline" (27). | **Pass** | App owner |
| M-2 | Description, promotional text, and keywords must be accurate and within limits ([ARC 2.3](https://developer.apple.com/app-store/review/guidelines/#accurate-metadata)). | Keywords are 93/100 characters; promotional text is 142/170; the description matches the shipped study app and does not promise widgets/sync. Re-read after final scope is frozen. | **Pass** | App owner |
| M-3 | Category, price, and copyright must match the product ([ARC 2.3.5](https://developer.apple.com/app-store/review/guidelines/#accurate-metadata)). | Intended Education, Free, © 2026 Jose Manuel Buslon. Confirm in App Store Connect and keep the copyright string identical to Info.plist. | **Verify** | Release |
| M-4 | Answer the age-rating questionnaire honestly; ratings map from declared content ([ARC 2.3.6](https://developer.apple.com/app-store/review/guidelines/#accurate-metadata), [Age-rating values](https://developer.apple.com/help/app-store-connect/reference/app-information/age-ratings-values-and-definitions)). | Target rating is **13+** with "Infrequent/Mild Sexual Content and Nudity" (52 mature dictionary entries, off by default and gated). Under the 2026 values, infrequent sexual content/nudity maps to 13+; 13+ is the selected tier; 16+ is reserved for frequent mature/suggestive themes or unrestricted web access, which this app does not have. Answer Shared Location: No, Dating: No. Record the submitted answer in App Store Connect. | **Done** (owner selected 13+ with Infrequent/Mild Sexual Content and Nudity, 28 Nov 2026) | App owner / Release |
| M-5 | Supply screenshots for the required device sizes ([Screenshot specifications](https://developer.apple.com/help/app-store-connect/reference/app-information/screenshot-specifications)). | No final iOS App Store screenshots exist in the tree (`.qa/ios/store/` is absent). The current spec requires at least one **iPhone with Dynamic Island (medium display)** screenshot and one **iPad 13-inch** screenshot; the checklist and release runbook now say the same. | **Gap** | Release / QA |
| M-6 | Screenshots must show the app in use, not splash/login/title art ([ARC 2.3.3](https://developer.apple.com/app-store/review/guidelines/#accurate-metadata)). | Capture Home, review, dictionary, Characters, Practice, stroke order, and Progress from the frozen build; light and dark; no widget imagery, no Mnemonic palace, no Android/Play imagery, no mature glosses. | **Gap** | Release / QA |
| M-7 | App icon: 1024×1024, no alpha, appropriate content ([ARC 2.3.8](https://developer.apple.com/app-store/review/guidelines/#accurate-metadata)). | `AppIcon-1024.png` is 1024×1024 and `hasAlpha: no` (`sips`). Confirm the final mark and that it contains no third-party/Apple imagery. | **Pass** | App owner |
| M-8 | No other mobile platform names, icons, or imagery in metadata ([ARC 2.3.10](https://developer.apple.com/app-store/review/guidelines/#accurate-metadata)). | Listing and screenshots contain no Android/Play badge or Android-only feature callouts. Keep the Play feature graphic out of App Store assets. | **Pass** | App owner |
| M-9 | Review notes must explain non-obvious features and match the binary ([ARC 2.3.1](https://developer.apple.com/app-store/review/guidelines/#accurate-metadata)). | `store/ios-listing.md` now states the automatic ~20 MB ML Kit model download, the PDF progress report and worksheet PDF, spell quest, compare, gated mature glosses, no account/IAP/ads, and that sync/widgets/foldables/crash attachment are absent. Enter the same notes in App Store Connect. | **Verify** | App owner / Release |
| M-10 | Privacy, support, marketing, and privacy-choices URLs must work ([ARC 5.1.1](https://developer.apple.com/app-store/review/guidelines/#data-collection-and-storage), [App Privacy details](https://developer.apple.com/app-store/app-privacy-details/)). | Privacy, support, terms, marketing root, and `privacy.html#rights` all return 200. Confirm the exact fields in App Store Connect. | **Pass** | Release |
| M-11 | "What's New" must describe meaningful changes ([ARC 2.3.12](https://developer.apple.com/app-store/review/guidelines/#accurate-metadata)). | `store/ios-listing.md:71-77` lists four courses, writing review, dictionary, Characters, Practice, stroke order, Compare, PDFs, spell quest, lists, backup, sounds, reminders. Matches the intended 1.0 scope; recheck after Settings lands. | **Pass** | App owner |
| M-12 | Version/build must be valid and unique in App Store Connect ([App Store Connect help](https://developer.apple.com/help/app-store-connect/)). | `MARKETING_VERSION = 1.0`, `CURRENT_PROJECT_VERSION = 1` in both project.yml and the Xcode project. Do not reuse build 1 after an upload. | **Pass** | Release |
| M-13 | App name must be unique and not infringe trademarks ([ARC 2.3.7](https://developer.apple.com/app-store/review/guidelines/#accurate-metadata), [ARC 5.2.1](https://developer.apple.com/app-store/review/guidelines/#intellectual-property)). | "Bihua" is short and product-specific, but availability/trademark is a store/legal check. Confirm the name is available in App Store Connect and that no confusingly similar Education app owns it. | **Verify** | App owner |

## 8. TestFlight / Release

| ID | Requirement and source | Bihua action / evidence | Status | Owner |
|---|---|---|---|---|
| R-1 | Archive a Release build from the final tree ([ARC 2.1](https://developer.apple.com/app-store/review/guidelines/#app-completeness)). | `build/ios/Bihua.xcarchive` is absent right now. `scripts/ios-archive.sh` exists and installs ML Kit with `BIHUA_MLKIT=1`; regenerate the archive only after the Settings workstream lands. | **Gap** | Release |
| R-2 | Signing and provisioning must be valid for App Store distribution ([App Store Connect help](https://developer.apple.com/help/app-store-connect/)). | `docs/ios-release.md:42-51` records export failing with `No Accounts` and `No profiles for 'com.bassmd.bihua'`. Sign in to Xcode, enable automatic signing, and export again. | **Gap** | Release |
| R-3 | Upload the build to App Store Connect before TestFlight/submission ([TestFlight](https://developer.apple.com/testflight/)). | No upload has been recorded. Generate an IPA, upload with Xcode Organizer/Transporter/altool, and wait for processing. | **Gap** | Release |
| R-4 | Run an internal TestFlight group on the review devices ([TestFlight](https://developer.apple.com/testflight/)). | No internal group or TestFlight build is recorded. Create the group and install build 1. | **Gap** | Release |
| R-5 | Test on a real iPhone and iPad, including a clean offline first run ([ARC 2.1](https://developer.apple.com/app-store/review/guidelines/#app-completeness), [ARC 2.4.1](https://developer.apple.com/app-store/review/guidelines/#hardware-compatibility)). | The runbook requires onboarding → Home → Learn 5 new → write → reveal → grade → relaunch → progress kept with no network. Not evidenced on device. | **Gap** | QA |
| R-6 | Beta builds must be intended for distribution and may need Beta App Review ([ARC 2.2](https://developer.apple.com/app-store/review/guidelines/#beta-testing), [TestFlight](https://developer.apple.com/testflight/)). | Internal-only testing does not require Beta App Review. If external testers are added, complete Beta App Review and provide test information/contact. | **N/A** | Release |
| R-7 | Build with a current SDK and a unique build number ([ARC 2.5.1](https://developer.apple.com/app-store/review/guidelines/#software-requirements), [App Store Connect help](https://developer.apple.com/help/app-store-connect/)). | Docs say Xcode 27.2 and the iOS 26 SDK; build 2. Archive with the iOS 26 SDK, build 2; build 1 and 2 are TestFlight only, never submitted for review. | **Verify** | Release |
| R-8 | Run the archive privacy report and resolve any ITMS warnings ([Privacy manifest files](https://developer.apple.com/documentation/bundleresources/privacy-manifest-files), [Third-party SDK requirements](https://developer.apple.com/support/third-party-SDK-requirements/)). | No archive means no combined privacy report. Check required-reason API coverage and ML Kit manifest/signature before upload; do not ignore ITMS-91053/91056. | **Gap** | Release |
| R-9 | Release docs must agree with the binary and with each other ([ARC 2.3](https://developer.apple.com/app-store/review/guidelines/#accurate-metadata)). | Aligned in this pass: minimum iOS is 18.0 in README, checklist, and release runbook; DSA is trader in `docs/dsa-trader.md` and `docs/compliance.md`; listing, README, landing page, and parity table include ML Kit, PDF, spell quest, and compare; age is 13+. Remaining variance is store-entry only (App Store Connect answers, screenshots). | **Pass** | Release |
| R-10 | Automated compliance checks must be green ([ARC 2.3.10](https://developer.apple.com/app-store/review/guidelines/#accurate-metadata)). | `scripts/compliance.sh` was run during this review: **all checks passed**, including iPhone/iPad target, iOS 18.0, privacy manifest, no sensitive permission strings, no widget/App Group, opaque 1024 icon, in-app privacy link, and no Android wording in Swift. | **Pass** | Release |

## Do not ship until

These are the concrete blockers in the current tree. Each one is tied to an item
above; none is a "nice to have".

1. **R-2/R-3 — Fix signing and upload.** Export currently fails with `No
   Accounts` / no profiles. Create the App Store distribution profile, export
   the IPA, and upload build 1.
2. **R-1 — Rebuild the archive after the Settings refactor lands.** The tree
   currently has an untracked `SettingsScreen.kt` and a deleted
   `SettingsOverviewScreen.kt`; do not archive a half-merged Settings flow.
3. **R-4/R-5 — Do the TestFlight and real-device pass.** Internal TestFlight on
   a real iPhone and iPad, including a clean first run with no network and a
   relaunch that keeps progress.
4. **M-5/M-6 — Capture the required screenshots.** At least one iPhone with
   Dynamic Island (medium display) and one iPad 13-inch, from the frozen build,
   showing the app in use; add light/dark and the promised screens.
5. **P-2/M-9 — Enter the corrected review notes in App Store Connect.** The
   local listing is fixed. Paste the same notes: optional ~20 MB ML Kit model
   download, PDF reports, spell quest, compare, gated mature glosses, no
   account, no IAP, no ads, and iPhone/iPad testing.
6. **L-13 — Enter DSA trader status.** The decision is confirmed **Yes —
   trader** in `docs/dsa-trader.md`. Enter the trader answer, the public EU
   contact details, and `https://shadowsx3.github.io/bihua/terms.html` in App
   Store Connect.
7. **M-4 — Set the age rating to 13+.** Answer the 2026 questionnaire with
   Infrequent/Mild Sexual Content and Nudity, Shared Location: No, Dating: No.
   Do not select 16+ or use a higher-rating override; the declared content maps
   to 13+.
8. **L-5/L-9/R-8 — Confirm App Privacy and the ML Kit manifest.** Enter the
   four App Privacy rows (Diagnostics/Other Diagnostic Data, Identifiers/Device
   ID, Usage Data/Product Interaction, Usage Data/Other Usage Data), all not
   linked/not tracking, App Functionality + Analytics. Then inspect the archive
   privacy report and ML Kit's own manifest/signature.
9. **A-1–A-6 — Finish the accessibility pass.** Dynamic Type at AX5, VoiceOver
   labels for icon-only and ink controls, 44×44 pt targets, system Reduce
   Motion, Increase Contrast/Bold Text, and rotor/custom actions. No
   Accessibility Nutrition Label before this passes.
10. **M-7 — Confirm the final icon.** The file is technically valid (1024,
    opaque), but the final mark must be approved before upload.

## Verify in App Store Connect

These are declarations, not code facts. Mark them Pass only after the submitted
answer is recorded:

- App Privacy: **Yes**; the four ML Kit data rows; not linked; not tracking;
  App Functionality + Analytics.
- Age rating: 13+ with Infrequent/Mild Sexual Content and Nudity; Shared
  Location and Dating both No.
- DSA trader status: **Yes — trader**, EU contact details, and the ToS URL
  `https://shadowsx3.github.io/bihua/terms.html`.
- Price (Free), primary category (Education), secondary category (none), and
  copyright.
- App name availability and trademark check.
- Export compliance (`ITSAppUsesNonExemptEncryption = false`).
- Screenshot slots and review contact/test information.
- External TestFlight Beta App Review, only if external testers are used.

## Source register

Checked 27 November 2026:

- App Review Guidelines: <https://developer.apple.com/app-store/review/guidelines/>
- HIG — Tab bars: <https://developer.apple.com/design/human-interface-guidelines/tab-bars>
- HIG — Navigation and search: <https://developer.apple.com/design/human-interface-guidelines/navigation-and-search>
- HIG — Sheets: <https://developer.apple.com/design/human-interface-guidelines/sheets>
- HIG — Accessibility: <https://developer.apple.com/design/human-interface-guidelines/accessibility>
- HIG — Typography: <https://developer.apple.com/design/human-interface-guidelines/typography>
- HIG — Dark Mode: <https://developer.apple.com/design/human-interface-guidelines/dark-mode>
- HIG — Buttons (44×44 pt): <https://developer.apple.com/design/human-interface-guidelines/buttons>
- HIG — Layout: <https://developer.apple.com/design/human-interface-guidelines/layout>
- App Privacy details: <https://developer.apple.com/app-store/app-privacy-details/>
- Privacy manifest files: <https://developer.apple.com/documentation/bundleresources/privacy-manifest-files>
- Required-reason APIs: <https://developer.apple.com/documentation/bundleresources/describing-use-of-required-reason-api>
- Third-party SDK requirements: <https://developer.apple.com/support/third-party-SDK-requirements/>
- Age rating setup: <https://developer.apple.com/help/app-store-connect/manage-app-information/set-an-app-age-rating/>
- Age rating values and definitions: <https://developer.apple.com/help/app-store-connect/reference/app-information/age-ratings-values-and-definitions>
- Screenshot specifications: <https://developer.apple.com/help/app-store-connect/reference/app-information/screenshot-specifications>
- App Store assets: <https://developer.apple.com/help/app-store-connect/manage-app-information/manage-your-app-store-assets>
- Export compliance: <https://developer.apple.com/help/app-store-connect/manage-app-information/manage-export-compliance/>
- TestFlight: <https://developer.apple.com/testflight/>
- DSA trader requirements: <https://developer.apple.com/help/app-store-connect/manage-compliance-information/manage-european-union-digital-services-act-trader-requirements/>

## Maintenance

- Re-check the source register before every submission; Apple changes rating
  descriptors, screenshot sizes, SDK requirements, and privacy rules.
- When a feature changes, update the matching row and its evidence path in the
  same change. Do not leave a "Pass" pointing at deleted code.
- `make compliance` is necessary but not sufficient: it does not run the
  accessibility matrix, confirm App Store Connect answers, or replace a
  real-device TestFlight pass.
