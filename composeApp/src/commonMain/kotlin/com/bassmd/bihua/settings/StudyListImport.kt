package com.bassmd.bihua.settings

import com.bassmd.bihua.content.CharacterEntry

data class StudyListImportResult(
    val name: String,
    val characterIds: List<String>,
    val found: List<CharacterEntry>,
    /** Words from the file that are not in the current course. */
    val words: List<String>,
    val duplicates: Int,
    val skipped: Int,
)

/**
 * Reads a list file. Accepts one character per line, the first CSV/TSV column,
 * or JSON. Words are kept as words for word lists; their characters are added
 * to the character part of the same import.
 *
 * The parser lives in commonMain so iOS accepts exactly the same files Android
 * does. Platform shells only read the bytes and pass the text in.
 */
object StudyListImport {
    private val scriptRanges = listOf(
        0x3400..0x4DBF,
        0x4E00..0x9FFF,
        0x3040..0x30FF,
        0xAC00..0xD7AF,
        0xF900..0xFAFF,
    )
    private val itemKeys = setOf(
        "character", "characters", "char", "word", "words", "text", "list", "items",
        "hanzi", "kanji", "hangul", "glyph", "glyphs",
    )
    private val nameKeys = setOf("name", "title")

    fun parse(
        text: String,
        fileName: String,
        characters: List<CharacterEntry>,
    ): StudyListImportResult {
        val byGlyph = characters.associateBy { it.character }
        val byId = characters.associateBy { it.id }
        val extension = fileName.substringAfterLast('.', "").lowercase()
        val collector = Collector(byGlyph)
        var jsonName: String? = null
        when (extension) {
            "json" -> jsonName = JsonScanner(text, collector).scan()
            "tsv" -> readLines(text, '\t', collector)
            else -> readLines(text, ',', collector)
        }
        val cleanName = jsonName?.takeIf { it.isNotBlank() }
            ?: fileName.substringBeforeLast('.')
                .replace('-', ' ')
                .replace('_', ' ')
                .trim()
                .replaceFirstChar { it.uppercase() }
                .ifBlank { "Imported list" }
        val words = collector.words.filter { word ->
            word.all { char -> byGlyph.containsKey(char.toString()) }
        }
        return StudyListImportResult(
            name = cleanName.take(StudyLists.MAX_NAME),
            characterIds = collector.ids.toList(),
            found = collector.ids.mapNotNull { byId[it] },
            words = words,
            duplicates = collector.duplicates,
            skipped = collector.skipped,
        )
    }

    private fun readLines(text: String, delimiter: Char, collector: Collector) {
        text.lineSequence().forEach { raw ->
            // Windows editors often add a byte-order mark. Without this, the
            // first character of the file would be skipped.
            val line = raw.removePrefix("\uFEFF").trim()
            if (line.isEmpty() || line.startsWith("#") || line.startsWith("//")) return@forEach
            collector.add(firstField(line, delimiter))
        }
    }

    private class Collector(private val byGlyph: Map<String, CharacterEntry>) {
        val ids = LinkedHashSet<String>()
        val words = LinkedHashSet<String>()
        var duplicates = 0
        var skipped = 0

        fun add(value: String) {
            var glyphs = 0
            var index = 0
            while (index < value.length) {
                val char = value[index]
                val code = char.code
                val width = if (char.isHighSurrogate() && index + 1 < value.length) 2 else 1
                if (scriptRanges.any { code in it }) {
                    glyphs++
                    val glyph = value.substring(index, index + width)
                    val entry = byGlyph[glyph]
                    when {
                        entry == null -> skipped++
                        !ids.add(entry.id) -> duplicates++
                    }
                }
                index += width
            }
            val word = value.trim()
            if (glyphs > 1) words += word
        }
    }

    /** A small streaming JSON reader: strings only, no whole-document buffering. */
    private class JsonScanner(
        private val text: String,
        private val collector: Collector,
    ) {
        private var index = 0
        private var name: String? = null
        private var finishedName = false

        fun scan(): String? {
            val stack = ArrayList<Ctx>()
            var pendingKey: String? = null
            var valueKey: String? = null
            var expectingValue = false
            while (index < text.length) {
                when (val char = text[index]) {
                    '{' -> {
                        stack += Ctx.OBJECT
                        expectingValue = false
                        valueKey = pendingKey
                        pendingKey = null
                    }
                    '[' -> {
                        stack += Ctx.ARRAY
                        expectingValue = false
                        valueKey = pendingKey
                        pendingKey = null
                    }
                    '}', ']' -> {
                        if (stack.isNotEmpty()) stack.removeAt(stack.lastIndex)
                        expectingValue = false
                        valueKey = null
                    }
                    ':' -> expectingValue = true
                    '"' -> {
                        index++
                        val string = readString()
                        val inObject = stack.lastOrNull() == Ctx.OBJECT
                        if (inObject && !expectingValue) {
                            pendingKey = string
                            expectingValue = true
                        } else {
                            val key = if (inObject) valueKey ?: pendingKey else null
                            if (key == null || key in itemKeys) {
                                collector.add(string)
                            }
                            // Only the root object names the list. Word objects
                            // often have their own "name" field.
                            if (key in nameKeys && !finishedName && stack.size <= 1) {
                                name = string
                                finishedName = true
                            }
                            if (inObject) {
                                expectingValue = false
                                pendingKey = null
                                valueKey = null
                            }
                        }
                        continue
                    }
                    ',' -> {
                        expectingValue = false
                        valueKey = null
                    }
                }
                index++
            }
            return name
        }

        /** Reads after the opening quote; leaves [index] just past the closing quote. */
        private fun readString(): String {
            val out = StringBuilder()
            while (index < text.length) {
                val char = text[index]
                when (char) {
                    '"' -> {
                        index++
                        return out.toString()
                    }
                    '\\' -> {
                        index++
                        if (index >= text.length) return out.toString()
                        when (val escape = text[index]) {
                            'n' -> out.append('\n')
                            't' -> out.append('\t')
                            'r' -> out.append('\r')
                            'b' -> out.append('\b')
                            'f' -> out.append('\u000C')
                            'u' -> {
                                val end = (index + 5).coerceAtMost(text.length)
                                if (end > index + 1) {
                                    text.substring(index + 1, end).toIntOrNull(16)?.let {
                                        out.append(it.toChar())
                                    }
                                }
                                index = end - 1
                            }
                            else -> out.append(escape)
                        }
                    }
                    else -> out.append(char)
                }
                index++
            }
            return out.toString()
        }

        private enum class Ctx { OBJECT, ARRAY }
    }

    private fun firstField(line: String, delimiter: Char): String {
        if (!line.startsWith('"')) return line.substringBefore(delimiter).trim()
        val out = StringBuilder()
        var index = 1
        while (index < line.length) {
            val char = line[index]
            if (char == '"') {
                if (index + 1 < line.length && line[index + 1] == '"') {
                    out.append('"')
                    index += 2
                } else {
                    break
                }
            } else {
                out.append(char)
                index++
            }
        }
        return out.toString().trim()
    }
}
