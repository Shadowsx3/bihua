# Third-party licence and notice audit

**Audit date:** 27 November 2026
**Android build audited:** 1.1.2, versionCode 23
**iOS build audited:** 1.0, build 1
**Status:** **Not release-ready as a licensing package.** The code and data
licences are mostly identified, but the shipping binaries do not carry all of
the notices they are required to carry, and several licence texts are missing
from `licenses/`. See [Release blockers](#release-blockers).

This page is the detailed audit. `THIRD_PARTY_NOTICES.md` is the public-facing
notice; `licenses/` holds the full texts that are currently available. The
Android copy under `composeApp/src/androidMain/assets/licenses/` is a separate,
older copy and is not the source of truth.

## Scope and method

The audit covers:

- Gradle, Kotlin, Compose, Skiko, kotlinx, AndroidX, OkHttp, WorkManager,
  DataStore, and the Google ML Kit Android SDK; **no Ktor dependency was found
  in the resolved graph**;
- the iOS Kotlin framework and every CocoaPod in the ML Kit device build;
- bundled content: `bihua_content.db`, `puzzle_parts.db`, `spellbook.csv`;
- bundled art, launcher and widget assets, icons, and fonts;
- the repository notices, the Android in-app licences dialog, and the files
  actually present in the built APK/AAB and iOS app bundle.

Evidence used:

```bash
# Android resolved graph and actual shipped versions
JAVA_HOME=/opt/homebrew/opt/openjdk@21 ./gradlew :composeApp:dependencies \
  --configuration releaseRuntimeClasspath --console=plain
unzip -l composeApp/build/outputs/apk/release/composeApp-release.apk
unzip -p composeApp/build/outputs/apk/release/composeApp-release.apk \
  META-INF/androidx.compose.ui_ui.version

# iOS pod graph; the working-tree Podfile.lock is currently empty because the
# iOS workstream is mid-change, so the committed HEAD lock is the evidence.
git show HEAD:iosApp/Podfile.lock

# Podspec licence fields were checked in the local CocoaPods cache
~/Library/Caches/CocoaPods/Pods/Specs/Release/

# Content provenance and counts
tools/data/manifest.json
python3 -c 'import json; ...'   # counts and licences listed below
```

The resolved Android graph differs from the declared versions in a few places.
The table records what the APK contains, not only what
`gradle/libs.versions.toml` declares. For example, the Compose BOM is
`2024.12.01`, but the APK contains Compose UI/foundation/runtime `1.9.4` and
Material3 `1.4.0`; the app also carries Compose Multiplatform `1.9.3` for the
shared iOS code.

## Runtime components

### Android

| Component | Version | Licence | Platform | Obligations | Evidence path |
|---|---:|---|---|---|---|
| Kotlin standard library and runtime | 2.2.21 | Apache-2.0 | Android, iOS | Include the licence; preserve copyright and NOTICE text | `gradle/libs.versions.toml`; APK `META-INF` |
| Jetpack Compose runtime, UI, foundation, animation | 1.9.4 | Apache-2.0 | Android | Include the licence; preserve notices | APK `META-INF/androidx.compose.*.version` |
| Compose Material3 | 1.4.0 | Apache-2.0 | Android | Include the licence | APK `META-INF/androidx.compose.material3_material3.version` |
| Compose Material Icons Core and Extended | 1.7.6 | Apache-2.0 | Android | Include the licence; do not use the icons as app branding | APK `META-INF/androidx.compose.material_material-icons-*.version` |
| AndroidX Activity | 1.9.3 | Apache-2.0 | Android | Include the licence | APK `META-INF/androidx.activity_*.version` |
| AndroidX Lifecycle | 2.9.4 | Apache-2.0 | Android | Include the licence | APK `META-INF/androidx.lifecycle_*.version` |
| AndroidX Core, AppCompat, DataStore, WorkManager, Window, SavedState, ProfileInstaller, Room, SQLite, Emoji2, Fragment and other AndroidX transitives | Core 1.15.0; AppCompat 1.7.0; DataStore 1.1.2; WorkManager 2.7.0; Window 1.3.0; SavedState 1.3.3; ProfileInstaller 1.4.0; Room 2.2.5; SQLite 2.1.0; Emoji2 1.4.0; Fragment 1.5.4 | Apache-2.0 | Android | Include the licence; preserve any NOTICE files | APK `META-INF/androidx.*.version`; `composeApp/build.gradle.kts` |
| kotlinx-coroutines | 1.10.2 | Apache-2.0 | Android, iOS | Include the licence | `gradle/libs.versions.toml`; APK `META-INF/kotlinx_coroutines_*.version` |
| kotlinx-datetime | 0.7.1 | Apache-2.0 | Android, iOS | Include the licence | `gradle/libs.versions.toml` |
| kotlinx-serialization-json | 1.7.3 | Apache-2.0 | Android, iOS | Include the licence | `gradle/libs.versions.toml` |
| OkHttp and okhttp-tls | 4.12.0 | Apache-2.0 | Android | Include the licence; preserve notices | `gradle/libs.versions.toml` |
| Okio | 3.6.0 | Apache-2.0 | Android | Include the licence | resolved graph; APK |
| Public Suffix List, bundled in OkHttp | as shipped in OkHttp 4.12.0 | MPL-2.0 | Android | Include the MPL notice; make source available for modified MPL files | APK `okhttp3/internal/publicsuffix/NOTICE` |
| Google ML Kit Digital Ink Recognition | 19.0.0 | ML Kit Terms of Service, incorporating Google APIs Terms of Service | Android | Include the terms; preserve Google copyright; tell users about ML Kit metrics; no reverse engineering; complete Play Data safety | `gradle/libs.versions.toml`; `composeApp/build.gradle.kts` |
| ML Kit common and digital-ink-common | common 18.11.0; digital-ink-common 16.0.0 | ML Kit Terms of Service | Android | Same as ML Kit above | resolved graph; APK |
| Google Play services base, tasks, basement | base 18.5.0; tasks 18.2.0; basement 18.4.0 | Google APIs Terms of Service (Google SDK terms) | Android | Include the applicable Google terms; preserve notices | resolved graph; APK |
| Firebase components, encoders, encoders-json, annotations | components 16.1.0; encoders 16.1.0; encoders-json 17.1.0; annotations 16.0.0 | Google APIs Terms of Service for the Google SDK; bundled OSS notices in the AAR | Android | Preserve the AAR's third-party licence file | resolved graph; ML Kit AAR `third_party_licenses.txt` |
| Google DataTransport API, runtime, CCT backend | api 2.2.1; runtime 2.2.6; backend-cct 2.3.3 | Google APIs Terms of Service; bundled OSS notices in the AAR | Android | Preserve the AAR's third-party licence file | resolved graph; `transport-runtime` AAR |
| ML Kit and Google Play services AAR third-party notices | 87 entries in the ML Kit AAR; additional entries in Play services and DataTransport AARs | Mixed OSS and Google SDK terms | Android | **Must be surfaced to users.** The AARs ship `third_party_licenses.txt` and `third_party_licenses.json`; the built APK/AAB does not contain them | AAR files in the Gradle cache; APK/AAB file list |
| Android platform fonts and TextToSpeech voices | device OS | Android platform terms | Android | No redistribution by Bihua; voice data is handled by the device vendor | no font files in `composeApp/src` |

### iOS

The iOS build is a Kotlin/Native static framework plus CocoaPods. The pod graph
below is from the committed `iosApp/Podfile.lock` at HEAD. The Podfile only
installs ML Kit when `BIHUA_MLKIT=1`; a shipping App Store build must use that
flag, otherwise the listing's handwriting-recognition claim is false.

| Component | Version | Licence | Platform | Obligations | Evidence path |
|---|---:|---|---|---|---|
| Kotlin/Native runtime | 2.2.21 | Apache-2.0 | iOS | Include the licence; preserve notices | `gradle/libs.versions.toml`; `BihuaKit.framework` |
| Compose Multiplatform runtime, foundation, UI | 1.9.3 | Apache-2.0 | iOS | Include the licence; preserve notices | `composeApp/build.gradle.kts`; `BihuaKit.framework` |
| Compose Multiplatform Material3 | 1.9.0 | Apache-2.0 | iOS | Include the licence | `composeApp/build.gradle.kts`; resolved klibs |
| Compose Multiplatform Material Icons Extended | 1.7.3 | Apache-2.0 | iOS | Include the licence; do not use the icons as app branding | `composeApp/build.gradle.kts`; resolved klibs |
| Skiko | 0.9.22.2 | Apache-2.0 | iOS | Include the licence | `composeApp/build.gradle.kts`; resolved klibs |
| Skia, embedded in Skiko | as shipped in Skiko 0.9.22.2 | BSD-3-Clause | iOS | Reproduce the copyright notice, conditions, and disclaimer in the app or its documentation | no licence file in `BihuaKit.framework`; Skiko/Skia licences upstream |
| kotlinx-coroutines, kotlinx-datetime, kotlinx-serialization-json | 1.10.2; 0.7.1; 1.7.3 | Apache-2.0 | iOS | Include the licence | `gradle/libs.versions.toml`; `BihuaKit.framework` |
| GoogleMLKit umbrella pod | 9.0.0 | ML Kit Terms of Service | iOS | Include the terms; preserve Google copyright; tell users about ML Kit metrics; complete App Privacy | `iosApp/Podfile.lock`; `iosApp/Podfile` |
| MLKitDigitalInkRecognition | 8.0.0 | ML Kit Terms of Service | iOS | Same as ML Kit above | `iosApp/Podfile.lock`; podspec cache |
| MLKitCommon | 14.0.0 | ML Kit Terms of Service | iOS | Same as ML Kit above | `iosApp/Podfile.lock`; podspec cache |
| MLKitMDD model downloader | 10.0.0 | ML Kit Terms of Service | iOS | Same as ML Kit above | `iosApp/Podfile.lock`; podspec cache |
| GoogleDataTransport | 10.1.1 | Apache-2.0 | iOS | Include the licence; preserve notices | `iosApp/Podfile.lock`; podspec cache |
| GoogleToolboxForMac | 4.2.1 | Apache-2.0 | iOS | Include the licence; preserve notices | `iosApp/Podfile.lock`; podspec cache |
| GoogleUtilities | 8.1.5 | Apache-2.0 | iOS | Include the licence; preserve notices | `iosApp/Podfile.lock`; podspec cache |
| GTMSessionFetcher | 3.5.0 | Apache-2.0 | iOS | Include the licence; preserve notices | `iosApp/Podfile.lock`; podspec cache |
| nanopb | 3.30910.0 | zlib | iOS | Include the zlib notice; do not misrepresent the origin | `iosApp/Podfile.lock`; podspec cache |
| PromisesObjC | 2.4.1 | Apache-2.0 | iOS | Include the licence; preserve notices | `iosApp/Podfile.lock`; podspec cache |
| SSZipArchive | 2.6.0 | MIT | iOS | Include the copyright and permission notice | `iosApp/Podfile.lock`; podspec cache |
| SF Symbols, UIKit, and system fonts | device OS | Apple system terms | iOS | No redistribution; do not reuse Apple symbols outside an Apple-platform app | iOS UI; no bundled symbol files |

## Content and data

All counts and download URLs are from `tools/data/manifest.json`. The database
is generated by `tools/import/build_content_db.py`; the table records the
source, not each extracted column.

| Component | Version or extract | Licence | Platform | Obligations | Evidence path |
|---|---|---|---|---|---|
| HSK 3.0 character list | Gushi, November 2025; 3,088 characters | CC BY-SA 4.0 | Android, iOS | Attribute Gushi; link the licence; indicate changes; share-alike for adapted material | `tools/data/manifest.json`; `THIRD_PARTY_NOTICES.md` |
| HSK 3.0 word list | Gushi, November 2025; 11,000 words | CC BY-SA 4.0 | Android, iOS | Same as HSK characters | `tools/data/manifest.json` |
| ivankra/hsk30 cross-check and writing set | 3,000 characters | MIT | Android, iOS | Include the MIT copyright and permission notice | `licenses/MIT-ivankra-hsk30.txt`; `tools/data/manifest.json` |
| Make Me a Hanzi graphics | 9,574 graphics | Arphic Public License | Android, iOS | Retain the Arphic licence; mark modified files; make the modified graphics freely available under the Arphic terms | `licenses/Arphic-Public-License.txt`; `tools/data/manifest.json` |
| Make Me a Hanzi dictionary | 9,574 entries | LGPL-3.0-or-later | Android, iOS | Include LGPL and GPL-3.0 texts; provide the source offer and the preferred form for modification; allow replacement | `licenses/LGPL-3.0.txt`; missing GPL-3.0 text |
| KanjiVG | r20260714; 11,662 files | CC BY-SA 3.0 | Android, iOS | Attribute Ulrich Apel; link the licence; indicate changes; share-alike | `licenses/CC-BY-SA-3.0.txt`; `tools/data/manifest.json` |
| KANJIDIC2 | EDRDG; 13,108 entries | CC BY-SA 4.0 | Android, iOS | Attribute EDRDG; link the licence; indicate changes | `tools/data/manifest.json` |
| JMdict | EDRDG | CC BY-SA 4.0 | Android, iOS | Attribute EDRDG; link the licence; indicate changes | `tools/data/manifest.json` |
| CC-CEDICT | MDBG; 125,446 entries | CC BY-SA 4.0 | Android, iOS | Attribute MDBG and CC-CEDICT contributors; link the licence; indicate changes | `tools/data/manifest.json` |
| Unihan Database | Unicode UCD 2026-07-31 | Unicode License V3 | Android, iOS | Include the Unicode notice | `licenses/Unicode-License.txt`; `tools/data/manifest.json` |
| Korean Wiktionary extract via kaikki.org | 2026-10-30 extract; 64,457 entries | CC BY-SA 3.0 and GFDL | Android, iOS | Attribute Wiktionary contributors and kaikki.org; link both licences; include the GFDL text; indicate changes | `tools/data/manifest.json`; GFDL text missing |
| FrequencyWords Korean | 2018 list; 50,000 entries | CC BY-SA 4.0 | Android, iOS | Attribute Hermit Dave and contributors; link the licence; indicate changes | `tools/data/manifest.json` |
| FrequencyWords Japanese | 2016 list; 50,000 entries | CC BY-SA 4.0 | Android, iOS | Attribute Hermit Dave and contributors; link the licence; indicate changes | `tools/data/manifest.json`; currently missing from the notices and the in-app list |

## Bundled assets, art, fonts, and icons

| Component | Version or source | Licence | Platform | Obligations | Evidence path |
|---|---|---|---|---|---|
| Bihua application code | 1.1.2 Android; 1.0 iOS | MIT | Android, iOS | Include the MIT notice | `LICENSE`; `licenses/MIT-Bihua.txt` |
| Bihua app icon, mascot, pet looks, widget art | original vector and Compose drawings | © 2026 Shadowsx3; all rights reserved | Android, iOS | No third-party attribution; do not relicense the art as open content | `docs/assets/icon.svg`; `InkMascot`; `composeApp/src/androidMain/res/drawable*` |
| `spellbook.csv` | 1,387 spells, authored catalog | Original compilation; characters come from the content database | Android, iOS | No separate third-party licence; the underlying character data keeps its content licences | `tools/spells/build_spellbook.py`; `composeApp/src/androidMain/assets/spellbook.csv` |
| `puzzle_parts.db` | authored SQL; 35 families and 10 chapters | Original | Android, iOS | No separate third-party licence | `tools/spells/parts.sql`; `tools/spells/build_parts.py` |
| Bundled fonts | none; Android and iOS use system fonts | Android platform and Apple system terms | Android, iOS | No font redistribution; do not add a font without adding its licence | no `.ttf`, `.otf`, or `.woff` in the app trees |
| Material Icons Core and Extended | 1.7.6 Android; 1.7.3 iOS | Apache-2.0 | Android, iOS | Include the licence; do not present the icons as Bihua branding | `composeApp/build.gradle.kts` |
| SF Symbols | iOS system | Apple system terms | iOS | No redistribution; Apple-platform use only | iOS UI |
| Store screenshots, feature graphic, marketing art | original; system font rendering | © 2026 Shadowsx3 | Store listings | No third-party imagery; check any device frame or system UI | `store/`; `docs/assets/` |

## Notice files and their state

| File | State | Licence coverage | Evidence |
|---|---|---|---|
| `THIRD_PARTY_NOTICES.md` | Authoritative repository notice, updated by this audit | Content, Android and iOS runtime, art, fonts | repository root |
| `composeApp/src/androidMain/assets/licenses/THIRD_PARTY_NOTICES.md` | **Stale.** 4,191 bytes against 4,575 bytes at the root; missing the FSRS, SBD, and TextToSpeech lines. Cannot be edited by this docs-only change because it is under `composeApp/`. | Partial content notice | APK `assets/licenses/THIRD_PARTY_NOTICES.md` |
| `licenses/Apache-2.0.txt` | Present | Apache-2.0 | `licenses/` |
| `licenses/Arphic-Public-License.txt` | Present | Arphic | `licenses/` |
| `licenses/CC-BY-SA-3.0.txt` | Present | CC BY-SA 3.0 | `licenses/` |
| `licenses/CC-BY-SA-4.0.txt` | Present | CC BY-SA 4.0 | `licenses/` |
| `licenses/LGPL-3.0.txt` | Present, but only the LGPL supplement | LGPL-3.0-or-later needs GPL-3.0 too | `licenses/` |
| `licenses/MIT-Bihua.txt` | Present | Bihua code | `licenses/` |
| `licenses/MIT-ivankra-hsk30.txt` | Present | ivankra/hsk30 | `licenses/` |
| `licenses/Unicode-License.txt` | Present | Unicode V3 | `licenses/` |
| GPL-3.0 text | **Missing** | Required by LGPL-3.0 | not in `licenses/` |
| GFDL text | **Missing** | Required by the Korean Wiktionary extract | not in `licenses/` |
| MPL-2.0 text | **Missing** | Required by the OkHttp Public Suffix List | APK has the NOTICE only |
| BSD-3-Clause text | **Missing** | Required by Skia and fsrs-rs if its code or parameters are used | not in `licenses/` |
| zlib text | **Missing** | Required by nanopb | not in `licenses/` |
| MIT text for SSZipArchive | **Missing** | Required by SSZipArchive | not in `licenses/` |
| FSRS licence text | **Missing** | Depends on the actual source; see the FSRS note below | not in `licenses/` |
| ML Kit terms text | **Missing as a file**; linked in the Android in-app dialog | ML Kit Terms | `composeApp/.../SettingsScreen.kt`; terms URL |
| APK/AAB ML Kit `third_party_licenses.txt` | **Missing from the binary.** The ML Kit AAR contains 87 entries and a 1,062,780-byte text file; the APK/AAB has only `assets/licenses/*`, a few AndroidX `LICENSE.txt` files, and the OkHttp NOTICE | Many OSS licences | ML Kit AAR vs `unzip -l` of APK/AAB |
| iOS app bundle licences | **None.** `Bihua.app` contains no `licenses/` directory, no acknowledgement file, and no in-app licence screen | All content, pods, and Skia | `iosApp/DerivedData/.../Bihua.app` file list; `Pods-Bihua-acknowledgements.markdown` is an empty header |

## Release blockers

### Critical

1. **iOS ships no third-party notices at all.**
   The current iOS app bundle has no `licenses/` directory, no CocoaPods
   acknowledgements content, and no in-app licences screen. It contains
   dictionary and stroke data under CC BY-SA, Arphic, LGPL, and Unicode terms,
   plus ML Kit and Skia. The repository notice and the Android asset copy are
   not reachable to an iOS user. This needs an in-app "Third-party licences and
   sources" screen that lists the content sources and runtime components and
   opens the full texts, plus the texts in the bundle.

2. **Android drops the Google SDKs' third-party licence files.**
   The ML Kit AAR carries `third_party_licenses.json` with 87 components and a
   1,062,780-byte `third_party_licenses.txt`. Play services basement and
   DataTransport carry their own files. The built APK/AAB contains none of
   them; only the app's own `assets/licenses/*`, a few AndroidX
   `META-INF/.../LICENSE.txt` files, and the OkHttp Public Suffix NOTICE
   survive. Those AAR files are the attribution Google supplies for the
   open-source code inside the SDKs. Add them to the app's notices asset or
   merge them into the in-app licences screen, then verify the release APK/AAB
   again.

3. **The iOS pod graph is not reproducible from the current working tree.**
   `iosApp/Podfile.lock` currently lists no pods. The shipping App Store build
   must be produced with `BIHUA_MLKIT=1 pod install`, which restores the
   eleven pods audited above. Regenerate the lock and rerun this audit before
   archiving. Do not ship a build without ML Kit while the listing claims
   handwriting recognition.

### High

4. **Arphic Public License evidence is incomplete.**
   The Arphic licence requires a prominent notice in each modified file stating
   how and when it was changed, and requires the modifications to be made
   freely available under the Arphic terms. `bihua_content.db` contains
   Arphic-derived stroke graphics, but the database has no per-file change
   notice and no explicit Arphic source offer. Add the change statement and a
   source/download location, and have counsel confirm that the SQLite encoding
   satisfies "Freely Available".

5. **LGPL-3.0 and GFDL texts are incomplete.**
   `licenses/LGPL-3.0.txt` is only the LGPL supplement; LGPL-3.0 incorporates
   GPL-3.0. The Korean Wiktionary data is dual-licensed CC BY-SA 3.0 and GFDL,
   but no GFDL text is present. Add GPL-3.0 and GFDL-1.3 texts and a source
   offer for the LGPL dictionary data.

6. **Skia and other permissive notices are missing.**
   The iOS framework embeds Skia through Skiko. Skia is BSD-3-Clause and
   requires its copyright notice, conditions, and disclaimer in the
   documentation or materials. Skiko also carries Apache-2.0. No Skia notice
   is in the framework or the app. Add the BSD-3-Clause text and verify Skia's
   own bundled third-party notices for the exact Skiko build.

7. **Apple third-party SDK/privacy gate remains open.**
   GoogleDataTransport, GoogleToolboxForMac, GoogleUtilities, GTMSessionFetcher,
   nanopb, and Promises are on Apple's required privacy-manifest/signature
   list. The built device app does contain their `*_Privacy.bundle` manifests,
   but the archive privacy report and the ML Kit manifest/signature check still
   need to be run before upload. This is a release gate, not a licence cure.

### Medium

8. **FSRS licence provenance is ambiguous.**
   The previous notice said "FSRS / FSRS-7 — MIT". The Kotlin implementation
   says it follows the awesome-fsrs wiki formulas and pins the fsrs-rs default
   parameter set. The wiki is CC0, `py-fsrs` is MIT, and `fsrs-rs` is
   BSD-3-Clause. Confirm which source the parameters and any code came from,
   then cite the matching licence and include its text. The updated notice now
   records the ambiguity instead of asserting MIT; do not close this item until
   the source and text are confirmed.

9. **FrequencyWords Japanese is absent from the notices.**
   `tools/data/manifest.json` includes a 2016 Japanese list under CC BY-SA 4.0,
   but `THIRD_PARTY_NOTICES.md` and the Android in-app list only name Korean.
   Add the Japanese list and its attribution.

10. **The in-app Android notice is stale and incomplete.**
    The bundled copy predates the root notice. The licences dialog lists content
    sources and ML Kit, but not AndroidX, Compose, OkHttp, Skiko, or the
    transitive pods, and it has no full text for several licences. It also does
    not surface the ML Kit AAR notices. Sync it from the root notice and add the
    runtime sections.

11. **Bundled asset and database versions are not pinned in the notices.**
    The manifest has URLs, checksums, and counts; the notice names sources but
    not the KanjiVG release, Unihan release, or extract dates. Add the versions
    so a future audit can tell whether the notices still match the data.

### Low

12. **Store copy and repository copy should be linked explicitly.**
    The Play listing says "full credits inside Settings → About". That is true
    on Android but not on iOS. The iOS listing says licences are in
    `THIRD_PARTY_NOTICES.md`; that is a repository file, not an in-app screen.
    Once the iOS screen exists, keep the listing wording and the screen in sync.

No licence was found to be flatly incompatible with closed-source app
distribution. The mixed CC BY-SA 3.0/4.0, GFDL, Arphic, and LGPL data in one
SQLite file is a **legal-review item**, not a conclusion that the combination
is prohibited. Get written counsel review before the next store submission.

## What the store listings must say

### App Store

- **Content Rights:** answer **Yes, the app contains third-party content.**
  The content is licensed dictionary, character, and stroke data, not
  user-generated public content. Keep the explanation in the review notes and
  link `THIRD_PARTY_NOTICES.md`.
- **Copyright:** `© 2026 Shadowsx3`. This covers the original code, art, and
  compilation; it does not claim ownership of the third-party data.
- **App Privacy:** **Yes, we collect data from this app.** Declare, all not
  linked to the user and not used for tracking, with purposes App Functionality
  and Analytics:
  - Diagnostics → Other Diagnostic Data
  - Identifiers → Device ID
  - Usage Data → Product Interaction
  - Usage Data → Other Usage Data
  These come from ML Kit: device and app information, per-installation
  identifiers, performance metrics, API configuration, configured recognition
  languages, feature events, and error codes.
- **Review notes:** state that ML Kit runs on-device, that the ~20 MB
  per-script model download is optional, that the app works without it, and
  that ML Kit may contact Google for model updates and diagnostics. The ML Kit
  terms also require the app to inform users about Google's processing of ML
  Kit metrics; the privacy policy and review notes must say this.
- **Third-party SDK gate:** attach the archive privacy report and confirm the
  required Google pods carry privacy manifests and signatures. Do not ignore
  ITMS-91053/91056.
- **Marks and imagery:** do not use Apple, Google, or other third-party marks
  in a way that implies endorsement; SF Symbols are system UI, not app art.

### Google Play

- **Data safety:** declare the same ML Kit data. Google's ML Kit Android
  disclosure lists device information, app information, device or other
  identifiers, performance metrics, API configuration, input/output size,
  feature version, event type, error codes, and configured languages for
  digital ink. State that the data is collected, not shared with third parties,
  encrypted in transit with HTTPS, and used for App functionality and
  Analytics. Deletion is by uninstall or the in-app reset; there is no account.
- **Content and IP:** there is no separate Play "content rights" field for this
  app. The listing must not claim ownership of the open data, must keep the
  "open code, open data" wording accurate, and must link the notices. The app
  code is MIT; the database keeps its source licences.
- **Ads, purchases, accounts:** no ads, no ad ID, no IAP, no account. Keep the
  Data safety and content-rating answers consistent with that.
- **Permissions:** internet, network state, notifications, and WorkManager
  declarations only; no camera, microphone, location, photos, contacts, or
  all-files access. ML Kit is the only third-party SDK that processes data.
- **Privacy policy:** `https://shadowsx3.github.io/bihua/privacy.html` must be
  live before upload and must describe ML Kit's diagnostics and configured
  languages.

## ML Kit terms and the app's own copyright

- **ML Kit versions:** Android `com.google.mlkit:digital-ink-recognition:19.0.0`;
  iOS `GoogleMLKit/DigitalInkRecognition ~> 9.0`, resolving to
  `GoogleMLKit 9.0.0` and `MLKitDigitalInkRecognition 8.0.0`.
- **Terms:** <https://developers.google.com/ml-kit/terms>, incorporating the
  Google APIs Terms of Service. The terms say ML Kit runs on-device, may
  contact Google for bug fixes, models, and accelerator compatibility, and may
  send performance and usage metrics. The developer is responsible for telling
  users about that processing.
- **Restrictions:** do not reverse engineer or extract the SDK source except
  where law expressly permits it; preserve Google's copyright notices.
- **No open-source licence:** ML Kit is proprietary SDK code. Do not describe it
  as Apache-2.0 or MIT. The Apache-2.0 and BSD-3-Clause components are the
  pods/frameworks around it, not ML Kit itself.
- **App copyright:** the application code is MIT, copyright © 2026 Shadowsx3.
  The original artwork, selection, and arrangement are also © 2026 Shadowsx3.
  The bundled data remains © its respective authors and is used under the
  licences above. The store copyright line should be `© 2026 Shadowsx3`, not a
  claim over the third-party data.

## Before-release checklist

Run this after any dependency, pod, content, font, or artwork change.

- [ ] Freeze the release commit and record the Android versionCode/versionName
      and iOS version/build in this page.
- [ ] Run the Android dependency report and save it:
      `JAVA_HOME=/opt/homebrew/opt/openjdk@21 ./gradlew :composeApp:dependencies --configuration releaseRuntimeClasspath`.
- [ ] Reinstall the iOS pods with `BIHUA_MLKIT=1 pod install`; confirm the lock
      contains `GoogleMLKit 9.0.0`, `MLKitDigitalInkRecognition 8.0.0`,
      `MLKitCommon 14.0.0`, `MLKitMDD 10.0.0`, `GoogleDataTransport 10.1.1`,
      `GoogleToolboxForMac 4.2.1`, `GoogleUtilities 8.1.5`,
      `GTMSessionFetcher 3.5.0`, `nanopb 3.30910.0`, `PromisesObjC 2.4.1`, and
      `SSZipArchive 2.6.0`.
- [ ] Rebuild the release APK/AAB and the iOS archive. Confirm the binaries,
      not just the source tree, contain the notices.
- [ ] Compare the resolved graph with the tables above. Add a row for every new
      direct dependency and for any new transitive component with a different
      licence.
- [ ] Extract the ML Kit, Play services, and DataTransport
      `third_party_licenses.txt`/`.json` from the AARs and bundle them in the
      app. Verify they are present in the APK/AAB and reachable in the in-app
      licences screen.
- [ ] Confirm the iOS app bundle contains the licence texts and the in-app
      licences screen lists every content source, pod, Skia, and ML Kit.
- [ ] Confirm `licenses/` contains Apache-2.0, Arphic, CC BY-SA 3.0, CC BY-SA
      4.0, LGPL-3.0, GPL-3.0, GFDL-1.3, MPL-2.0, BSD-3-Clause, zlib, Unicode
      V3, the ivankra MIT text, the Bihua MIT text, and any FSRS/SSZipArchive
      MIT text that applies.
- [ ] Re-check the Arphic change notice and source offer, the LGPL source offer,
      and the GFDL attribution. Get counsel review for the mixed database.
- [ ] Re-check the App Store Content Rights answer, copyright field, App
      Privacy rows, and review notes. Re-check the Play Data safety answers and
      privacy-policy URL.
- [ ] Confirm no new font, icon set, image, stroke source, dictionary, or spell
      data was added without a manifest entry, a licence, and a notice.
- [ ] Run `make compliance`, `make play-audit`, `make check`, and the archive
      privacy report. Record the results with the release.
- [ ] Commit the updated `THIRD_PARTY_NOTICES.md`, `docs/third-party-licenses.md`,
      `licenses/`, and the synced in-app asset together, with a focused message.

## Source links

- ML Kit terms: <https://developers.google.com/ml-kit/terms>
- ML Kit Android data disclosure:
  <https://developers.google.com/ml-kit/android-data-disclosure>
- ML Kit iOS data disclosure:
  <https://developers.google.com/ml-kit/ios-data-disclosure>
- Apple third-party SDK requirements:
  <https://developer.apple.com/support/third-party-SDK-requirements/>
- Apple App Privacy details:
  <https://developer.apple.com/app-store/app-privacy-details/>
- Google Play Data safety:
  <https://support.google.com/googleplay/android-developer/answer/10787469>
- Skiko: <https://github.com/JetBrains/skiko>
- Skia licence: <https://github.com/google/skia/blob/main/LICENSE>
- fsrs-rs licence: <https://github.com/open-spaced-repetition/fsrs-rs/blob/main/LICENSE>
- py-fsrs licence: <https://github.com/open-spaced-repetition/py-fsrs/blob/main/LICENSE>
- awesome-fsrs wiki licence:
  <https://github.com/open-spaced-repetition/awesome-fsrs>
