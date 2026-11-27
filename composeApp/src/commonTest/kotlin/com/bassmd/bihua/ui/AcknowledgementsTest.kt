package com.bassmd.bihua.ui

import kotlin.test.Test
import kotlin.test.assertTrue

class AcknowledgementsTest {
    private val groups = acknowledgementGroups()
    private val titles = groups.flatMap { group -> group.entries.map { it.title } }

    @Test
    fun everyRequiredRuntimeAndDatasetIsListed() {
        val required = listOf(
            "Kotlin standard library and Kotlin/Native runtime",
            "AndroidX",
            "Jetpack Compose",
            "Skiko",
            "Skia",
            "Google ML Kit Digital Ink Recognition",
            "GoogleMLKit umbrella",
            "HSK 3.0",
            "Make Me a Hanzi",
            "KanjiVG",
            "KANJIDIC2",
            "JMdict",
            "CC-CEDICT",
            "Unihan",
            "Korean Wiktionary",
            "FrequencyWords Korean",
            "FrequencyWords Japanese",
            "FSRS-7",
            "SBD memory model",
        )
        required.forEach { needle ->
            assertTrue(
                titles.any { it.contains(needle, ignoreCase = true) },
                "notice list is missing $needle",
            )
        }
    }

    @Test
    fun appCopyrightUsesTheLegalName() {
        val copyrightText = groups
            .flatMap { it.entries }
            .joinToString(" ") { "${it.title} ${it.licence} ${it.attribution}" }
        assertTrue(copyrightText.contains("© 2026 Jose Manuel Buslon"))
        assertTrue(!copyrightText.contains("© 2026 Shadowsx3"))
    }

    @Test
    fun fullTextsCoverEveryLicenceTheAuditRequires() {
        val files = licenceDocuments().map { it.file }.toSet()
        val required = setOf(
            "Apache-2.0.txt",
            "Arphic-Public-License.txt",
            "CC-BY-SA-3.0.txt",
            "CC-BY-SA-4.0.txt",
            "LGPL-3.0.txt",
            "GPL-3.0.txt",
            "GFDL-1.3.txt",
            "MPL-2.0.txt",
            "BSD-3-Clause-Skia.txt",
            "BSD-3-Clause-fsrs-rs.txt",
            "Zlib-nanopb.txt",
            "MIT-Bihua.txt",
            "MIT-ivankra-hsk30.txt",
            "MIT-SSZipArchive.txt",
            "Unicode-License.txt",
            "SOURCE-OFFERS.md",
        )
        assertTrue(files.containsAll(required), "missing documents: ${required - files}")
    }

    @Test
    fun fsrsDoesNotClaimAnUnconfirmedMitLicence() {
        val fsrs = groups.flatMap { it.entries }.first { it.title == "FSRS-7" }
        assertTrue(fsrs.licence.contains("BSD-3-Clause"))
        assertTrue(!fsrs.licence.contains("MIT"))
    }
}
