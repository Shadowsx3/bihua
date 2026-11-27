# Bihua — Third-Party Notices

Bihua is an offline handwriting study app. The application code is MIT-licensed.
The bundled content database is a compilation of the open datasets below; it is
**not** covered by the application code licence. This file covers the Android
1.1.2 (versionCode 23) and iOS 1.0 (build 1) builds. The detailed audit, the
missing notices, and the release checklist are in
[`docs/third-party-licenses.md`](docs/third-party-licenses.md).

## Content and data

Each source below keeps its own licence. The generated `bihua_content.db` is a
compilation; the original selection, arrangement, and app code are
© 2026 Jose Manuel Buslon. The database as a whole is not relicensed under the app's MIT
licence.

### HSK 3.0 character and word lists
- Source: Gushi, <https://gushichinese.com/hsk-3.0/downloads> (November 2025)
- Licence: Creative Commons Attribution-ShareAlike 4.0 International
- Copyright: Gushi; the list is derived from the official HSK 3.0 syllabus.
- Used for: Simplified/Traditional character levels, pinyin, meanings, and word context.
- Changes: levels, readings, meanings, and word rows were extracted and
  normalised into SQLite.

### ivankra/hsk30
- Source: <https://github.com/ivankra/hsk30>
- Licence: MIT
- Copyright: 2023 Ivan Krasilnikov; 2021 Shawky; 2021 Pleco Inc.
- Used for: HSK cross-check, Traditional forms, and the 1,200-character writing set.
- Changes: character rows were merged with the HSK list and the writing flag was
  retained.

### Make Me a Hanzi
- Source: <https://github.com/skishore/makemeahanzi>
- Graphics: Arphic Public License. Copyright (C) 1999 Arphic Technology Co., Ltd.
  The graphics are derived from the Arphic PL KaitiM GB and Arphic PL UKai fonts.
- Dictionary: GNU Lesser General Public License, version 3 or later.
  Copyright Shaunak Kishore and contributors. The dictionary is derived from
  Unihan and CJKlib.
- Used for: Chinese stroke paths, radicals, decomposition, and etymology hints.
- Changes: stroke paths, medians, radicals, decomposition, and etymology fields
  were extracted from `graphics.txt` and `dictionary.txt` and encoded as SQLite
  rows. The Arphic-derived graphics remain under the Arphic terms; the
  dictionary remains under LGPL-3.0-or-later.

### KanjiVG
- Source: <https://kanjivg.tagaini.net>, release r20260714
- Licence: Creative Commons Attribution-ShareAlike 3.0 Unported
- Copyright: Ulrich Apel and contributors.
- Used for: Japanese kanji and kana stroke paths.
- Changes: SVG stroke paths were extracted and normalised into SQLite rows.

### KANJIDIC2
- Source: <https://www.edrdg.org/kanjidic/kanjidic2.xml.gz>
- Licence: Creative Commons Attribution-ShareAlike 4.0 International
- Copyright: Electronic Dictionary Research and Development Group (EDRDG).
- Used for: Jōyō readings, meanings, grades, and stroke counts.
- Changes: the Jōyō subset and the fields used by the app were extracted into
  SQLite.

### JMdict
- Source: <https://www.edrdg.org/pub/Nihongo/JMdict_e.gz>
- Licence: Creative Commons Attribution-ShareAlike 4.0 International
- Copyright: Electronic Dictionary Research and Development Group (EDRDG).
- Used for: Japanese word examples.
- Changes: the word rows used by the app were extracted and normalised.

### CC-CEDICT
- Source: <https://www.mdbg.net/chinese/dictionary?page=cedict>
- Licence: Creative Commons Attribution-ShareAlike 4.0 International
- Copyright: MDBG and CC-CEDICT contributors. CC-CEDICT continues the CEDICT
  project started by Paul Denisowski.
- Used for: Chinese word context and Traditional word pairs.
- Changes: word, reading, and gloss rows were extracted into SQLite.

### Unihan Database
- Source: <https://www.unicode.org/charts/unihan.html>, UCD 2026-07-31
- Licence: Unicode License V3
- Copyright © 1991–2026 Unicode, Inc.
- Used for: variant relations, Kangxi radicals, Korean Hanja education list,
  Korean readings, Korean definitions, and stroke counts.
- Changes: only the properties used by the app were extracted.

### Korean Wiktionary extract
- Source: <https://kaikki.org/dictionary/Korean/> from English Wiktionary,
  2026-10-30 extract.
- Licence: Creative Commons Attribution-ShareAlike 3.0 Unported and GFDL.
- Copyright: Wiktionary contributors; extraction by Tatu Ylönen / kaikki.org.
- Used for: Korean word examples, Hanja spellings, and English glosses.
- Changes: Korean entries and the fields used by the app were extracted and
  normalised.

### FrequencyWords
- Source: <https://github.com/hermitdave/FrequencyWords>
- Licence: Creative Commons Attribution-ShareAlike 4.0 International for the
  word lists (MIT for the generator code).
- Copyright: Hermit Dave and contributors.
- Used for: ranking common Korean and Japanese word examples.
- Lists: Korean 2018 (50,000 entries) and Japanese 2016 (50,000 entries).
- Changes: the ranked lists were intersected with the dictionary entries and
  stored as ranking data.

## Runtime and libraries

### Shared Kotlin

- Kotlin standard library and Kotlin/Native runtime 2.2.21 — Apache License 2.0.
- kotlinx-coroutines 1.10.2 — Apache License 2.0.
- kotlinx-datetime 0.7.1 — Apache License 2.0.
- kotlinx-serialization-json 1.7.3 — Apache License 2.0.

### Android

- AndroidX Core 1.15.0, AppCompat 1.7.0, Activity 1.9.3, Lifecycle 2.9.4,
  DataStore 1.1.2, WorkManager 2.7.0, Window 1.3.0, SavedState 1.3.3,
  ProfileInstaller 1.4.0, Room 2.2.5, SQLite 2.1.0, Emoji2 1.4.0, Fragment
  1.5.4, and the other AndroidX transitives — Apache License 2.0.
- Jetpack Compose runtime, UI, foundation, and animation 1.9.4; Material3
  1.4.0; Material Icons Core and Extended 1.7.6 — Apache License 2.0.
- OkHttp and okhttp-tls 4.12.0; Okio 3.6.0 — Apache License 2.0.
- The Public Suffix List bundled in OkHttp — Mozilla Public License 2.0. The
  OkHttp NOTICE and the MPL-2.0 text are included in the APK.
- Google ML Kit Digital Ink Recognition 19.0.0, ML Kit common 18.11.0, and
  digital-ink-common 16.0.0 — Google ML Kit Terms of Service, incorporating the
  Google APIs Terms of Service.
- Google Play services base 18.5.0, tasks 18.2.0, and basement 18.4.0; Firebase
  components 16.1.0, encoders 16.1.0, encoders-json 17.1.0, and annotations
  16.0.0; Google DataTransport API 2.2.1, runtime 2.2.6, and CCT backend 2.3.3
  — Google SDK terms, with the open-source notices supplied in the AARs. The
  build extracts every non-empty `third_party_licenses.txt` and
  `third_party_licenses.json` from those AARs into the APK/AAB and the in-app
  notice viewer.
- Android TextToSpeech reads aloud with the device's installed voices. Bihua
  does not use a cloud speech service and does not bundle voice data.

### iOS

- Kotlin/Native runtime 2.2.21 — Apache License 2.0.
- Compose Multiplatform runtime, foundation, and UI 1.9.3; Material3 1.9.0;
  Material Icons Extended 1.7.3 — Apache License 2.0.
- Skiko 0.9.22.2 — Apache License 2.0. Skiko embeds Skia, which is
  BSD-3-Clause; the Skia notice is included with the iOS app bundle and the
  in-app licence screen.
- GoogleMLKit 9.0.0 (umbrella) pulls MLKitDigitalInkRecognition 8.0.0,
  MLKitCommon 14.0.0, and MLKitMDD 10.0.0 — Google ML Kit Terms of Service.
- GoogleDataTransport 10.1.1, GoogleToolboxForMac 4.2.1, GoogleUtilities 8.1.5,
  GTMSessionFetcher 3.5.0, and PromisesObjC 2.4.1 — Apache License 2.0.
- nanopb 3.30910.0 — zlib licence.
- SSZipArchive 2.6.0 — MIT licence.

### Scheduling research

- FSRS / FSRS-7 — algorithm by Jarrett Ye and the open-spaced-repetition
  contributors. Bihua's Kotlin implementation is original. It follows the
  awesome-fsrs wiki formulae, which are CC0, and pins the fsrs-rs FSRS-7
  default parameters, which are BSD-3-Clause. The fsrs-rs BSD text is included
  in `licenses/`; the source offer note is in `licenses/SOURCE-OFFERS.md`.
- SBD memory model — A. Schill, *Interpretable Memory Models for Spaced
  Repetition* (2026), <https://doi.org/10.5281/zenodo.22727105>. The paper is
  cited, not bundled; Bihua's implementation is original.

## Artwork, fonts, and icons

- The Bihua app icon, mascot, twelve pet looks, widget art, and interface
  illustrations are original works drawn in vector or Compose. They are
  © 2026 Jose Manuel Buslon and are not part of the MIT licence.
- No third-party font files are bundled. Android uses the platform's system
  fonts and iOS uses the system font. No font is redistributed by Bihua.
- Material Icons Core and Extended are Apache License 2.0. They are used as
  interface icons, not as Bihua branding.
- SF Symbols are Apple system symbols, used only in the iOS interface under
  Apple's terms. They are not redistributed as app assets.
- `spellbook.csv` (1,387 spells) and `puzzle_parts.db` are original authored
  content. The characters they reference come from the content database and
  keep the content licences above.
- Store screenshots, the feature graphic, and marketing art are original or
  use system-font rendering. They are not third-party artwork; verify any
  device frame or system UI before upload.

## ML Kit terms and data

Google ML Kit Digital Ink is proprietary SDK code, not an open-source library.
It is governed by the [ML Kit Terms of Service](https://developers.google.com/ml-kit/terms),
which incorporate the Google APIs Terms of Service.

- Recognition runs on the device. The ink and recognition candidates are not
  sent to Google.
- ML Kit may contact Google for bug fixes, updated models, and accelerator
  compatibility, and may send performance and usage metrics to Google. The app
  must tell users about this processing; see `PRIVACY.md` and
  `docs/privacy.html`.
- ML Kit may download a recognition model for the active script. The download
  is optional and about 20 MB per script.
- Do not reverse engineer or extract the ML Kit source except where applicable
  law expressly permits it. Preserve Google's copyright notices.

## Where the notices are available

- **Android:** the licence texts, this notice, and the Google SDK
  `third_party_licenses.txt`/`.json` files are bundled under `assets/licenses/`.
  The release build generates that directory from `licenses/` and the resolved
  Google AARs, so the APK/AAB cannot drift from the repository copy. The app
  shows **Settings → About → Licences and sources**, with the full runtime list
  and a **Full texts** viewer.
- **iOS 1.0:** **Settings → About → Acknowledgements and licences** opens the
  same notice list and text viewer. The app bundle's `Licenses/` directory is
  filled by an Xcode post-build step from `licenses/`, this notice, the
  CocoaPods acknowledgements, and each installed pod's own licence file.
- Both in-app screens list the content datasets, shared Kotlin, Android, and
  iOS runtimes, Skia, ML Kit, the ML Kit terms link, and the app copyright.

## Source offers and modification notes

`licenses/SOURCE-OFFERS.md` records the Arphic change statement and source
offer, the LGPL-3.0 preferred-form and replacement note, the GFDL attribution
and source locations, the MPL source location, and the confirmed FSRS source
mapping. The modified data is distributed in the app; the original downloads
and build scripts are public in the project repository, and the preferred form
for modification is available on request at
<https://github.com/Shadowsx3/bihua/issues>.

## Full licence texts

Included in `licenses/` and in both app bundles:

- `licenses/Apache-2.0.txt`
- `licenses/Arphic-Public-License.txt`
- `licenses/CC-BY-SA-3.0.txt`
- `licenses/CC-BY-SA-4.0.txt`
- `licenses/LGPL-3.0.txt`
- `licenses/GPL-3.0.txt`
- `licenses/GFDL-1.3.txt`
- `licenses/MPL-2.0.txt`
- `licenses/BSD-3-Clause-Skia.txt`
- `licenses/BSD-3-Clause-fsrs-rs.txt`
- `licenses/Zlib-nanopb.txt`
- `licenses/MIT-Bihua.txt`
- `licenses/MIT-ivankra-hsk30.txt`
- `licenses/MIT-SSZipArchive.txt`
- `licenses/Unicode-License.txt`
- `licenses/SOURCE-OFFERS.md`

The ML Kit terms are linked, not copied as a file:
<https://developers.google.com/ml-kit/terms>. The Android build adds each
Google AAR's own `third_party_licenses.txt` and `.json` under
`assets/licenses/google/`, and the iOS bundle adds the CocoaPods
acknowledgements and pod licence files under `Licenses/Pods/`.

## Copyright

The Bihua application code is MIT-licensed, copyright © 2026 Jose Manuel Buslon. The
original artwork, selection, and arrangement are also © 2026 Jose Manuel Buslon. The
third-party content and libraries remain © their respective authors and are
used under the licences above. Nothing in this notice transfers ownership of
that third-party material.
