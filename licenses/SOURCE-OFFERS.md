# Source offers and modification notes

This file records the source locations and modification statements that the
Arphic, LGPL, GFDL, and MPL terms require. The app's own code is MIT-licensed;
the data and libraries below keep their own terms.

## Arphic-derived graphics (Make Me a Hanzi)

- Original: <https://github.com/skishore/makemeahanzi>, `graphics.txt`.
- Upstream font source named by the Arphic Public License: Arphic PL KaitiM GB
  and Arphic PL UKai.
- Copyright (C) 1999 Arphic Technology Co., Ltd.
- Modification: Bihua extracts the `strokes` and `medians` values, normalises
  the SVG path strings and coordinates, and stores them as rows in
  `bihua_content.db`. The app does not ship the original `graphics.txt`.
- The modified Arphic-derived tables are distributed with the app under the
  Arphic Public License. The preferred form for modification (the original
  `graphics.txt`, the extraction script in `tools/import/build_content_db.py`,
  and the generated SQLite rows) is available from the project source
  repository and on request at
  <https://github.com/Shadowsx3/bihua/issues>. The repository also publishes
  the app code and the content build scripts.

## Make Me a Hanzi dictionary (LGPL-3.0-or-later)

- Original: <https://github.com/skishore/makemeahanzi>, `dictionary.txt`.
- Copyright Shaunak Kishore and contributors. Derived from Unihan and CJKlib.
- Modification: Bihua extracts the definition, decomposition, radical, and
  etymology fields and stores them as rows in `bihua_content.db`.
- The LGPL-3.0-or-later data and the GPL-3.0 text it incorporates are included
  in this directory. The preferred form for modification (the original
  `dictionary.txt` and `tools/import/build_content_db.py`) is available from the
  project repository and on request at
  <https://github.com/Shadowsx3/bihua/issues>.
- The data is used as a compiled SQLite database. The app does not prevent
  replacement of the data file for a modified build; the build scripts and
  schema are published so a modified database can be produced and used.

## Korean Wiktionary extract (CC BY-SA 3.0 and GFDL)

- Original: <https://kaikki.org/dictionary/Korean/>, 2026-10-30 extract, from
  English Wiktionary.
- Copyright Wiktionary contributors; extraction by Tatu Ylonen / kaikki.org.
- Modification: Korean entries, Hanja spellings, and English glosses are
  selected and normalised into SQLite rows.
- The CC BY-SA 3.0 and GFDL-1.3 texts are included in this directory. The
  extract's upstream URL and the project's content build scripts are the
  corresponding source locations.

## OkHttp Public Suffix List (MPL-2.0)

- The Public Suffix List is bundled inside OkHttp 4.12.0. Bihua does not modify
  it.
- The MPL-2.0 text is included in this directory. OkHttp's source and the
  unmodified list are available at <https://github.com/square/okhttp> and
  <https://publicsuffix.org>. The APK also carries OkHttp's own NOTICE file.

## FSRS-7 parameters (BSD-3-Clause) and formulas (CC0)

- Bihua's FSRS-7 implementation is original Kotlin code. It follows the
  formulas published in the awesome-fsrs wiki, which is CC0.
- The 34 default parameters are the fsrs-rs FSRS-7 defaults. fsrs-rs is
  BSD-3-Clause; its licence text is included in this directory.
- Source: <https://github.com/open-spaced-repetition/fsrs-rs>.

## ML Kit

ML Kit is proprietary Google SDK code, not an open-source library. It is used
under the Google ML Kit Terms of Service, which incorporate the Google APIs
Terms of Service. Android builds bundle the third-party licence files that the
ML Kit, Play services, and DataTransport AARs supply. iOS builds bundle the
CocoaPods acknowledgements and each installed pod's licence file. Google's
copyright notices are preserved.
