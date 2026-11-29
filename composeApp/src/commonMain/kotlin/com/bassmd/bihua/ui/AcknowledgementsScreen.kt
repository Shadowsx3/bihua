@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.bassmd.bihua.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.bassmd.bihua.ui.components.SoftCard
import com.bassmd.bihua.ui.theme.InkDark
import com.bassmd.bihua.ui.theme.InkSoft
import com.bassmd.bihua.ui.theme.Mint
import com.bassmd.bihua.ui.theme.SkyInk

/** One third-party component shown on the acknowledgements page. */
data class Acknowledgement(
    val title: String,
    val licence: String,
    val attribution: String,
    val url: String? = null,
)

/** A named section of related components. */
data class AcknowledgementGroup(
    val title: String,
    val note: String? = null,
    val entries: List<Acknowledgement>,
)

/** A full licence or notice text that ships in the app bundle. */
data class LicenceDocument(
    val title: String,
    val file: String,
)

private const val APP_COPYRIGHT = "© 2026 Jose Manuel Buslon"

/**
 * The complete rendered notice for both clients. It lists every runtime,
 * dataset, and artwork source in the repository notice, not only the
 * dependencies of the device the learner is holding: the app ships on Android
 * and iOS, and a licence page that silently changes with the platform is harder
 * to audit.
 */
fun acknowledgementGroups(includeAndroidRuntime: Boolean = true): List<AcknowledgementGroup> = listOf(
    AcknowledgementGroup(
        title = "Shared Kotlin runtime",
        note = "Linked into both the Android app and the iOS framework.",
        entries = listOf(
            Acknowledgement(
                "Kotlin standard library and Kotlin/Native runtime",
                "Apache License 2.0",
                "Kotlin 2.2.21, JetBrains",
                "https://kotlinlang.org",
            ),
            Acknowledgement(
                "kotlinx-coroutines",
                "Apache License 2.0",
                "1.10.2, JetBrains",
                "https://github.com/Kotlin/kotlinx.coroutines",
            ),
            Acknowledgement(
                "kotlinx-datetime",
                "Apache License 2.0",
                "0.7.1, JetBrains",
                "https://github.com/Kotlin/kotlinx-datetime",
            ),
            Acknowledgement(
                "kotlinx-serialization-json",
                "Apache License 2.0",
                "1.7.3, JetBrains",
                "https://github.com/Kotlin/kotlinx.serialization",
            ),
        ),
    ),
    AcknowledgementGroup(
        title = "Content and data",
        note = "The database is a compilation. Each source keeps its own licence.",
        entries = listOf(
            Acknowledgement(
                "HSK 3.0 character and word lists",
                "CC BY-SA 4.0",
                "Gushi, November 2025; derived from the official HSK 3.0 syllabus. Extracted and normalised into SQLite.",
                "https://gushichinese.com/hsk-3.0/downloads",
            ),
            Acknowledgement(
                "ivankra/hsk30 cross-check and writing set",
                "MIT",
                "2023 Ivan Krasilnikov; 2021 Shawky; 2021 Pleco Inc. Merged with the HSK list.",
                "https://github.com/ivankra/hsk30",
            ),
            Acknowledgement(
                "Make Me a Hanzi graphics",
                "Arphic Public License",
                "© 1999 Arphic Technology Co., Ltd. Derived from Arphic PL KaitiM GB and PL UKai. Stroke paths and medians encoded as SQLite rows.",
                "https://github.com/skishore/makemeahanzi",
            ),
            Acknowledgement(
                "Make Me a Hanzi dictionary",
                "LGPL-3.0-or-later",
                "© Shaunak Kishore and contributors. Derived from Unihan and CJKlib. Dictionary fields encoded as SQLite rows; source offer in the notices.",
                "https://github.com/skishore/makemeahanzi",
            ),
            Acknowledgement(
                "KanjiVG",
                "CC BY-SA 3.0",
                "Ulrich Apel and contributors, release r20260714. SVG paths extracted into SQLite rows.",
                "https://kanjivg.tagaini.net",
            ),
            Acknowledgement(
                "KANJIDIC2",
                "CC BY-SA 4.0",
                "Electronic Dictionary Research and Development Group (EDRDG). Joyo subset extracted into SQLite.",
                "https://www.edrdg.org/kanjidic/kanjidic2.xml.gz",
            ),
            Acknowledgement(
                "JMdict",
                "CC BY-SA 4.0",
                "Electronic Dictionary Research and Development Group (EDRDG). Word rows normalised.",
                "https://www.edrdg.org/pub/Nihongo/JMdict_e.gz",
            ),
            Acknowledgement(
                "CC-CEDICT",
                "CC BY-SA 4.0",
                "MDBG and CC-CEDICT contributors; continues the CEDICT project started by Paul Denisowski. Word rows extracted into SQLite.",
                "https://www.mdbg.net/chinese/dictionary?page=cedict",
            ),
            Acknowledgement(
                "Unihan Database",
                "Unicode License V3",
                "© 1991-2026 Unicode, Inc., UCD 2026-07-31. Only the properties used by the app were extracted.",
                "https://www.unicode.org/charts/unihan.html",
            ),
            Acknowledgement(
                "Korean Wiktionary extract",
                "CC BY-SA 3.0 and GFDL",
                "Wiktionary contributors; extraction by Tatu Ylonen / kaikki.org, 2026-10-30. Korean entries normalised.",
                "https://kaikki.org/dictionary/Korean/",
            ),
            Acknowledgement(
                "FrequencyWords Korean",
                "CC BY-SA 4.0",
                "Hermit Dave and contributors, 2018 list (50,000 entries). Ranking data only.",
                "https://github.com/hermitdave/FrequencyWords",
            ),
            Acknowledgement(
                "FrequencyWords Japanese",
                "CC BY-SA 4.0",
                "Hermit Dave and contributors, 2016 list (50,000 entries). Ranking data only.",
                "https://github.com/hermitdave/FrequencyWords",
            ),
        ),
    ),
    AcknowledgementGroup(
        title = "Android runtime",
        note = "Android 1.1.2. Not installed on iOS devices.",
        entries = listOf(
            Acknowledgement(
                "AndroidX Core, AppCompat, Activity, Lifecycle, DataStore, WorkManager, Window, SavedState, ProfileInstaller, Room, SQLite, Emoji2, Fragment and transitives",
                "Apache License 2.0",
                "Google and the AndroidX contributors",
                "https://developer.android.com/jetpack/androidx",
            ),
            Acknowledgement(
                "Jetpack Compose runtime, UI, foundation, animation, and Material3",
                "Apache License 2.0",
                "Compose UI 1.9.4 and Material3 1.4.0, Google",
                "https://developer.android.com/jetpack/compose",
            ),
            Acknowledgement(
                "Material Icons Core and Extended",
                "Apache License 2.0",
                "1.7.6, Google. Used as interface icons, not as Bihua branding.",
                "https://fonts.google.com/icons",
            ),
            Acknowledgement(
                "OkHttp, okhttp-tls, and Okio",
                "Apache License 2.0",
                "OkHttp 4.12.0 and Okio 3.6.0, Square",
                "https://square.github.io/okhttp/",
            ),
            Acknowledgement(
                "Public Suffix List bundled in OkHttp",
                "Mozilla Public License 2.0",
                "OkHttp carries the list and its NOTICE. The MPL text and source location are in the notices.",
                "https://publicsuffix.org",
            ),
            Acknowledgement(
                "Google ML Kit Digital Ink Recognition",
                "Google ML Kit Terms of Service",
                "ML Kit digital-ink-recognition 19.0.0, common 18.11.0, digital-ink-common 16.0.0, Google. Proprietary SDK, not open source.",
                "https://developers.google.com/ml-kit/terms",
            ),
            Acknowledgement(
                "Google Play services and Google DataTransport",
                "Google SDK terms with bundled OSS notices",
                "Play services base 18.5.0, tasks 18.2.0, basement 18.4.0; Firebase components 16.1.0; DataTransport API 2.2.1, runtime 2.2.6, backend-cct 2.3.3. The AAR third-party notices are bundled under Full texts.",
                "https://developers.google.com/android/guides/overview",
            ),
            Acknowledgement(
                "Android TextToSpeech",
                "Android platform terms",
                "Speaks with the device's installed voices. Bihua bundles no voice data and uses no cloud speech service.",
                null,
            ),
        ),
    ),
    AcknowledgementGroup(
        title = "iOS runtime",
        note = "iOS 1.0. Not installed on Android devices.",
        entries = listOf(
            Acknowledgement(
                "Compose Multiplatform runtime, foundation, UI, and Material3",
                "Apache License 2.0",
                "Compose Multiplatform 1.9.3, Material3 1.9.0, JetBrains",
                "https://www.jetbrains.com/compose-multiplatform/",
            ),
            Acknowledgement(
                "Compose Multiplatform Material Icons Extended",
                "Apache License 2.0",
                "1.7.3, JetBrains and Google. Used as interface icons, not as Bihua branding.",
                "https://fonts.google.com/icons",
            ),
            Acknowledgement(
                "Skiko",
                "Apache License 2.0",
                "0.9.22.2, JetBrains",
                "https://github.com/JetBrains/skiko",
            ),
            Acknowledgement(
                "Skia, embedded through Skiko",
                "BSD 3-Clause",
                "© 2011 Google Inc. The BSD notice is reproduced in the bundled licence texts.",
                "https://github.com/google/skia/blob/main/LICENSE",
            ),
            Acknowledgement(
                "GoogleMLKit umbrella and Digital Ink Recognition",
                "Google ML Kit Terms of Service",
                "GoogleMLKit 9.0.0; MLKitDigitalInkRecognition 8.0.0; MLKitCommon 14.0.0; MLKitMDD 10.0.0, Google. Proprietary SDK, not open source.",
                "https://developers.google.com/ml-kit/terms",
            ),
            Acknowledgement(
                "GoogleDataTransport, GoogleToolboxForMac, GoogleUtilities, GTMSessionFetcher, and PromisesObjC",
                "Apache License 2.0",
                "GoogleDataTransport 10.1.1; GoogleToolboxForMac 4.2.1; GoogleUtilities 8.1.5; GTMSessionFetcher 3.5.0; PromisesObjC 2.4.1",
                "https://github.com/google/promises",
            ),
            Acknowledgement(
                "nanopb",
                "zlib licence",
                "3.30910.0, Petteri Aimonen and contributors",
                "https://github.com/nanopb/nanopb",
            ),
            Acknowledgement(
                "SSZipArchive",
                "MIT",
                "2.6.0, ZipArchive contributors",
                "https://github.com/ZipArchive/ZipArchive",
            ),
            Acknowledgement(
                "SF Symbols, UIKit, and system fonts",
                "Apple system terms",
                "Used only in the iOS interface. Bihua redistributes no Apple symbol or font files.",
                "https://developer.apple.com/design/resources/",
            ),
        ),
    ),
    AcknowledgementGroup(
        title = "Scheduling research",
        entries = listOf(
            Acknowledgement(
                "FSRS-7",
                "Original Kotlin implementation; formulas CC0; default parameters BSD-3-Clause",
                "Algorithm by Jarrett Ye and the open-spaced-repetition contributors. Bihua follows the CC0 awesome-fsrs wiki formulas and pins the fsrs-rs FSRS-7 default weights; both licence texts are bundled.",
                "https://github.com/open-spaced-repetition/fsrs-rs",
            ),
            Acknowledgement(
                "SBD memory model",
                "Published research; implementation original",
                "A. Schill, Interpretable Memory Models for Spaced Repetition (2026). The paper is cited, not bundled.",
                "https://doi.org/10.5281/zenodo.22727105",
            ),
        ),
    ),
    AcknowledgementGroup(
        title = "Artwork, fonts, and icons",
        entries = listOf(
            Acknowledgement(
                "Bihua icon, mascot, pet looks, widget art, and interface illustrations",
                "Original works; all rights reserved",
                "$APP_COPYRIGHT. Not part of the MIT licence and not relicensed as open content.",
                "https://github.com/Shadowsx3/bihua",
            ),
            Acknowledgement(
                "Bundled fonts",
                "None",
                "Android and iOS use system fonts. Bihua redistributes no font files.",
                null,
            ),
            Acknowledgement(
                "spellbook.csv and puzzle_parts.db",
                "Original authored content",
                "The characters they reference come from the content database and keep its source licences.",
                "https://github.com/Shadowsx3/bihua",
            ),
        ),
    ),
).filter { includeAndroidRuntime || it.title != "Android runtime" }

/** Full texts shipped in both app bundles. */
fun licenceDocuments(): List<LicenceDocument> = listOf(
    LicenceDocument("Third-party notices", "THIRD_PARTY_NOTICES.md"),
    LicenceDocument("Apache License 2.0", "Apache-2.0.txt"),
    LicenceDocument("Arphic Public License", "Arphic-Public-License.txt"),
    LicenceDocument("CC BY-SA 3.0", "CC-BY-SA-3.0.txt"),
    LicenceDocument("CC BY-SA 4.0", "CC-BY-SA-4.0.txt"),
    LicenceDocument("LGPL-3.0", "LGPL-3.0.txt"),
    LicenceDocument("GPL-3.0", "GPL-3.0.txt"),
    LicenceDocument("GFDL-1.3", "GFDL-1.3.txt"),
    LicenceDocument("MPL-2.0", "MPL-2.0.txt"),
    LicenceDocument("BSD 3-Clause (Skia)", "BSD-3-Clause-Skia.txt"),
    LicenceDocument("BSD 3-Clause (fsrs-rs)", "BSD-3-Clause-fsrs-rs.txt"),
    LicenceDocument("zlib (nanopb)", "Zlib-nanopb.txt"),
    LicenceDocument("MIT (Bihua)", "MIT-Bihua.txt"),
    LicenceDocument("MIT (ivankra/hsk30)", "MIT-ivankra-hsk30.txt"),
    LicenceDocument("MIT (SSZipArchive)", "MIT-SSZipArchive.txt"),
    LicenceDocument("Unicode License V3", "Unicode-License.txt"),
    LicenceDocument("Source offers and modifications", "SOURCE-OFFERS.md"),
)

/**
 * The acknowledgements page. It opens from Settings -> About on both clients.
 * [loadDocument] receives a file name from [documents] and returns its text, or
 * null when that build does not carry the file. IO stays on the caller's
 * dispatcher.
 */
@Composable
fun AcknowledgementsScreen(
    title: String,
    versionLabel: String,
    documents: List<LicenceDocument>,
    loadDocument: suspend (String) -> String?,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    groups: List<AcknowledgementGroup> = acknowledgementGroups(),
) {
    var showTexts by rememberSaveable { mutableStateOf(false) }
    var selectedFile by rememberSaveable { mutableStateOf<String?>(null) }

    val heading = when {
        selectedFile != null -> "Licence text"
        showTexts -> "Full licence texts"
        else -> title
    }
    val back: () -> Unit = when {
        selectedFile != null -> ({ selectedFile = null })
        showTexts -> ({ showTexts = false })
        else -> onClose
    }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = 16.dp, top = 12.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = back) {
                Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
            }
            Column(Modifier.weight(1f)) {
                Text(heading, style = MaterialTheme.typography.headlineSmall, color = InkDark)
                Text(
                    "Bihua $versionLabel",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSoft,
                )
            }
        }
        when {
            selectedFile != null -> LicenceTextViewer(
                title = documents.firstOrNull { it.file == selectedFile }?.title ?: selectedFile.orEmpty(),
                file = selectedFile.orEmpty(),
                loadDocument = loadDocument,
                onClose = onClose,
                modifier = Modifier.weight(1f),
            )
            showTexts -> LicenceTextList(
                documents = documents,
                onOpen = { selectedFile = it },
                onClose = { showTexts = false },
                modifier = Modifier.weight(1f),
            )
            else -> AcknowledgementsList(
                versionLabel = versionLabel,
                groups = groups,
                onOpenTexts = { showTexts = true },
                onClose = onClose,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun AcknowledgementsList(
    versionLabel: String,
    groups: List<AcknowledgementGroup>,
    onOpenTexts: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uriHandler = LocalUriHandler.current
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 8.dp,
            bottom = 28.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            SoftCard(Modifier.fillMaxWidth(), color = Mint.copy(alpha = 0.18f)) {
                Column {
                    Text(
                        "Bihua $versionLabel",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkDark,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Application code: MIT License, $APP_COPYRIGHT.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSoft,
                    )
                    Text(
                        "The original artwork, selection, and arrangement are $APP_COPYRIGHT. " +
                            "The bundled data stays under its source licences.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSoft,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "This page covers both clients. Only the runtime for this device is installed. " +
                            "The full texts below ship inside the app.",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSoft,
                    )
                }
            }
        }
        groups.forEach { group ->
            item {
                Column(Modifier.padding(top = 6.dp)) {
                    Text(group.title, style = MaterialTheme.typography.titleMedium, color = InkDark)
                    group.note?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall, color = InkSoft)
                    }
                }
            }
            items(group.entries) { entry ->
                SoftCard(Modifier.fillMaxWidth()) {
                    Column {
                        Text(entry.title, style = MaterialTheme.typography.titleSmall, color = InkDark)
                        Text(entry.licence, style = MaterialTheme.typography.labelSmall, color = SkyInk)
                        Text(entry.attribution, style = MaterialTheme.typography.bodySmall, color = InkSoft)
                        entry.url?.let { url ->
                            TextButton(onClick = { uriHandler.openUri(url) }) {
                                Text(url, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
        item {
            Text(
                "ML Kit is governed by the Google ML Kit Terms of Service, which incorporate the Google APIs Terms of Service. " +
                    "Recognition runs on the device; ML Kit may contact Google for models and diagnostics.",
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft,
            )
            TextButton(onClick = { uriHandler.openUri("https://developers.google.com/ml-kit/terms") }) {
                Text("ML Kit Terms of Service")
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onOpenTexts) { Text("Full texts") }
                TextButton(onClick = onClose) { Text("Close") }
            }
        }
    }
}

@Composable
private fun LicenceTextList(
    documents: List<LicenceDocument>,
    onOpen: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 8.dp,
            bottom = 28.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        items(documents) { document ->
            Column {
                TextButton(
                    onClick = { onOpen(document.file) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        document.title,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkDark,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                HorizontalDivider(color = InkSoft.copy(alpha = 0.12f))
            }
        }
        item {
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onClose) { Text("Close") }
        }
    }
}

@Composable
private fun LicenceTextViewer(
    title: String,
    file: String,
    loadDocument: suspend (String) -> String?,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val result by produceState<Result<String?>?>(initialValue = null, file) {
        value = runCatching { loadDocument(file) }
    }
    val text = result?.getOrNull()
    when {
        result == null -> Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            CircularProgressIndicator()
        }
        text.isNullOrBlank() -> Column(modifier = modifier.padding(20.dp)) {
            Text(
                "$title is not available in this build.",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSoft,
            )
            TextButton(onClick = onClose) { Text("Close") }
        }
        else -> {
            val paragraphs = remember(text) {
                text.split(Regex("\\n\\s*\\n"))
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
            }
            LazyColumn(
                modifier = modifier.fillMaxWidth(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = 8.dp,
                    bottom = 28.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    Text(title, style = MaterialTheme.typography.titleMedium, color = InkDark)
                }
                items(paragraphs) { paragraph ->
                    Text(
                        paragraph,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSoft,
                        fontFamily = FontFamily.Monospace,
                    )
                }
                item {
                    TextButton(onClick = onClose) { Text("Close") }
                }
            }
        }
    }
}
