package com.bassmd.bihua.backup

/**
 * A read-only view of the tables in Android's `progress.db` that have an iOS
 * equivalent. The reader understands the SQLite file format directly, so an
 * Android zip can be imported without linking the Android database.
 */
data class AndroidCardRow(
    val id: String,
    val characterId: String,
    val glyphGroupId: String,
    val mode: String,
    val sLong: Double,
    val sShort: Double,
    val difficulty: Double,
    val dueAtMs: Long,
    val lastReviewAtMs: Long,
    val reps: Int,
    val lapses: Int,
    val introducedAtMs: Long,
    val knownDots: Int,
    val lastGrade: Int,
    val sbdLogS: Double?,
    val sbdGrade: Double?,
    val sbdN: Double?,
)

data class AndroidReviewRow(
    val id: Long,
    val cardId: String,
    val characterId: String,
    val reviewedAtMs: Long,
    val grade: Int,
    val intervalDays: Double,
    val reverted: Boolean,
    val elapsedMs: Long,
    val task: String,
    val strokes: Int,
    val reason: String,
)

data class AndroidNoteRow(
    val characterId: String,
    val text: String,
    val updatedAtMs: Long,
)

data class AndroidMnemonicRow(
    val mode: String,
    val character: String,
    val part1: String,
    val part2: String,
    val part3: String,
    val person: String,
    val place: String,
    val action: String,
    val story: String,
    val strength: Int,
    val updatedAtMs: Long,
)

data class AndroidPalacePegRow(
    val mode: String,
    val kind: String,
    val label: String,
    val note: String,
    val updatedAtMs: Long,
)

data class AndroidQuestMetRow(
    val mode: String,
    val character: String,
    val metAtMs: Long,
)

data class AndroidQuestRoadRow(
    val mode: String,
    val chapter: Int,
)

data class AndroidWordPracticeRow(
    val mode: String,
    val word: String,
    val reading: String,
    val meaning: String,
    val practicedAtMs: Long,
    val completions: Int,
    val mature: Boolean,
)

data class AndroidConfusionRow(
    val seenId: String,
    val wroteId: String,
    val count: Int,
    val lastAtMs: Long,
)

data class AndroidProgressSnapshot(
    val cards: List<AndroidCardRow>,
    val reviews: List<AndroidReviewRow>,
    val notes: List<AndroidNoteRow>,
    val mnemonics: List<AndroidMnemonicRow>,
    val palace: List<AndroidPalacePegRow>,
    val questMet: List<AndroidQuestMetRow>,
    val questRoad: List<AndroidQuestRoadRow>,
    val wordPractice: List<AndroidWordPracticeRow>,
    val confusions: List<AndroidConfusionRow> = emptyList(),
    /** Tables or headers Android writes that iOS intentionally does not keep. */
    val unsupported: List<String>,
)

object AndroidProgressDatabase {

    private val knownTables = setOf(
        "android_metadata",
        "card",
        "review_log",
        "note",
        "mnemonic",
        "palace_peg",
        "spell_quest_met",
        "spell_quest_road",
        "word_practice",
        "confusion",
    )

    /** Android-only tables. XP is derived from the review history on iOS. */
    private val androidOnlyTables = setOf("xp_log", "player")

    /**
     * Throws [BackupException] when the file is not a readable SQLite database.
     * Only tables with an iOS equivalent are decoded; everything else is
     * reported in [AndroidProgressSnapshot.unsupported].
     */
    fun read(bytes: ByteArray): AndroidProgressSnapshot {
        val db = SqliteDatabase(bytes)
        val tables = db.tables()
        if ("card" !in tables) {
            throw BackupException("This backup's progress database has no card table.")
        }
        val unsupported = buildList {
            tables.keys
                .filter { it !in knownTables }
                .sorted()
                .forEach { add(if (it in androidOnlyTables) "$it (Android only)" else "$it (unknown)") }
        }
        return AndroidProgressSnapshot(
            cards = db.rows(tables, "card").mapNotNull { row ->
                val id = row.string("id")
                if (id.isBlank()) return@mapNotNull null
                AndroidCardRow(
                    id = id,
                    characterId = row.string("character_id"),
                    glyphGroupId = row.string("glyph_group_id"),
                    mode = row.string("mode"),
                    sLong = row.double("s_long"),
                    sShort = row.double("s_short"),
                    difficulty = row.double("difficulty"),
                    dueAtMs = row.long("due_at"),
                    lastReviewAtMs = row.long("last_review_at"),
                    reps = row.int("reps"),
                    lapses = row.int("lapses"),
                    introducedAtMs = row.long("introduced_at"),
                    knownDots = row.int("known_dots"),
                    lastGrade = row.int("last_grade"),
                    sbdLogS = row.nullableDouble("sbd_log_s"),
                    sbdGrade = row.nullableDouble("sbd_grade"),
                    sbdN = row.nullableDouble("sbd_n"),
                )
            },
            reviews = db.rows(tables, "review_log").mapNotNull { row ->
                val cardId = row.string("card_id")
                val characterId = row.string("character_id")
                if (cardId.isBlank() || characterId.isBlank()) return@mapNotNull null
                AndroidReviewRow(
                    id = row.long("id"),
                    cardId = cardId,
                    characterId = characterId,
                    reviewedAtMs = row.long("reviewed_at"),
                    grade = row.int("grade"),
                    intervalDays = row.double("interval_days"),
                    reverted = row.int("reverted") != 0,
                    elapsedMs = row.long("elapsed_ms"),
                    task = row.string("task").ifBlank { "WRITE" },
                    strokes = row.int("strokes"),
                    reason = row.string("reason"),
                )
            },
            notes = db.rows(tables, "note").mapNotNull { row ->
                val id = row.string("character_id")
                if (id.isBlank()) return@mapNotNull null
                AndroidNoteRow(
                    characterId = id,
                    text = row.string("text"),
                    updatedAtMs = row.long("updated_at"),
                )
            },
            mnemonics = db.rows(tables, "mnemonic").mapNotNull { row ->
                val mode = row.string("mode")
                val character = row.string("character")
                if (mode.isBlank() || character.isBlank()) return@mapNotNull null
                AndroidMnemonicRow(
                    mode = mode,
                    character = character,
                    part1 = row.string("part1"),
                    part2 = row.string("part2"),
                    part3 = row.string("part3"),
                    person = row.string("person"),
                    place = row.string("place"),
                    action = row.string("action"),
                    story = row.string("story"),
                    strength = row.int("strength"),
                    updatedAtMs = row.long("updated_at"),
                )
            },
            palace = db.rows(tables, "palace_peg").mapNotNull { row ->
                val mode = row.string("mode")
                val kind = row.string("kind")
                val label = row.string("label")
                if (mode.isBlank() || kind.isBlank() || label.isBlank()) return@mapNotNull null
                AndroidPalacePegRow(
                    mode = mode,
                    kind = kind,
                    label = label,
                    note = row.string("note"),
                    updatedAtMs = row.long("updated_at"),
                )
            },
            questMet = db.rows(tables, "spell_quest_met").mapNotNull { row ->
                val mode = row.string("mode")
                val character = row.string("character")
                if (mode.isBlank() || character.isBlank()) return@mapNotNull null
                AndroidQuestMetRow(mode = mode, character = character, metAtMs = row.long("met_at"))
            },
            questRoad = db.rows(tables, "spell_quest_road").mapNotNull { row ->
                val mode = row.string("mode")
                if (mode.isBlank()) return@mapNotNull null
                AndroidQuestRoadRow(mode = mode, chapter = row.int("chapter"))
            },
            wordPractice = db.rows(tables, "word_practice").mapNotNull { row ->
                val mode = row.string("mode")
                val word = row.string("word")
                if (mode.isBlank() || word.isBlank()) return@mapNotNull null
                AndroidWordPracticeRow(
                    mode = mode,
                    word = word,
                    reading = row.string("reading"),
                    meaning = row.string("meaning"),
                    practicedAtMs = row.long("practiced_at"),
                    completions = row.int("completions"),
                    mature = row.int("mature") != 0,
                )
            },
            confusions = db.rows(tables, "confusion").mapNotNull { row ->
                val seenId = row.string("seen_id")
                val wroteId = row.string("wrote_id")
                if (seenId.isBlank() || wroteId.isBlank()) return@mapNotNull null
                AndroidConfusionRow(
                    seenId = seenId,
                    wroteId = wroteId,
                    count = row.int("count"),
                    lastAtMs = row.long("last_at"),
                )
            },
            unsupported = unsupported,
        )
    }

    private fun SqliteDatabase.rows(
        tables: Map<String, Table>,
        name: String,
    ): List<Map<String, Any?>> {
        val table = tables[name] ?: return emptyList()
        return rows(table.rootPage, table.columns, table.rowidAlias)
    }
}

private data class Table(
    val rootPage: Int,
    val columns: List<String>,
    /** `INTEGER PRIMARY KEY` is an alias for the rowid and is stored as NULL. */
    val rowidAlias: String?,
)

/**
 * A minimal SQLite reader for table b-trees: enough to read a VACUUM INTO
 * snapshot, including overflow pages and the common scalar types. It never
 * writes, so a malformed or hostile file can only fail the import.
 */
private class SqliteDatabase(private val bytes: ByteArray) {
    private val pageSize: Int
    private val usableSize: Int
    private val textEncoding: Int

    init {
        if (bytes.size < 512 || bytes.copyOfRange(0, 16).decodeToString() != "SQLite format 3\u0000") {
            throw BackupException("This backup's progress database is not a SQLite file.")
        }
        val declared = be16(16)
        pageSize = if (declared == 1) 65536 else declared
        val reserved = bytes[20].toInt() and 0xff
        usableSize = pageSize - reserved
        textEncoding = be32(56).toInt()
        if (pageSize < 512 || pageSize > 65536 || (pageSize and (pageSize - 1)) != 0) {
            throw BackupException("This backup's progress database has an invalid page size.")
        }
        if (textEncoding != 1) {
            throw BackupException("This backup's progress database uses an unsupported text encoding.")
        }
    }

    fun tables(): Map<String, Table> {
        val master = rows(1, listOf("type", "name", "tbl_name", "rootpage", "sql"), null)
        val out = linkedMapOf<String, Table>()
        master.forEach { row ->
            if (row.string("type") != "table") return@forEach
            val name = row.string("name")
            if (name.startsWith("sqlite_")) return@forEach
            val root = row.int("rootpage")
            if (root <= 0) return@forEach
            val sql = row.string("sql")
            out[name] = Table(root, columnNames(sql), rowidAlias(sql))
        }
        return out
    }

    fun rows(
        rootPage: Int,
        columns: List<String>,
        rowidAlias: String?,
    ): List<Map<String, Any?>> {
        val out = ArrayList<Map<String, Any?>>()
        walk(rootPage, columns, rowidAlias, out)
        return out
    }

    private fun walk(
        page: Int,
        columns: List<String>,
        rowidAlias: String?,
        out: MutableList<Map<String, Any?>>,
    ) {
        val pageStart = pageOffset(page)
        val header = if (page == 1) pageStart + 100 else pageStart
        when (bytes[header].toInt() and 0xff) {
            0x0D -> {
                val cells = be16(header + 3)
                val pointers = header + 8
                for (index in 0 until cells) {
                    val cell = pageStart + be16(pointers + index * 2)
                    readCell(cell, columns, rowidAlias, out)
                }
            }
            0x05 -> {
                val cells = be16(header + 3)
                val pointers = header + 12
                for (index in 0 until cells) {
                    val cell = pageStart + be16(pointers + index * 2)
                    walk(be32(cell).toInt(), columns, rowidAlias, out)
                }
                walk(be32(header + 8).toInt(), columns, rowidAlias, out)
            }
            0x0A, 0x02 -> Unit
            else -> throw BackupException("This backup's progress database is damaged.")
        }
    }

    private fun readCell(
        cell: Int,
        columns: List<String>,
        rowidAlias: String?,
        out: MutableList<Map<String, Any?>>,
    ) {
        val payloadSize = varint(cell)
        val rowId = varint(payloadSize.second)
        if (payloadSize.first <= 0) return
        val payload = payload(
            rowId.second,
            payloadSize.first.toInt(),
        )
        val row = record(payload, columns)
        if (rowidAlias != null && row[rowidAlias] == null) {
            row[rowidAlias] = rowId.first
        }
        out += row
    }

    /** Handles SQLite's local-payload split and the overflow page chain. */
    private fun payload(start: Int, size: Int): ByteArray {
        if (size < 0 || size > 64 * 1024 * 1024) {
            throw BackupException("This backup's progress database has a corrupt row.")
        }
        val maxLocal = usableSize - 35
        val minLocal = ((usableSize - 12) * 32 / 255) - 23
        val local = if (size <= maxLocal) {
            size
        } else {
            val k = minLocal + ((size - minLocal) % (usableSize - 4))
            if (k <= maxLocal) k else minLocal
        }
        val out = ByteArray(size)
        if (start + local > bytes.size) throw BackupException("This backup's progress database is damaged.")
        bytes.copyInto(out, 0, start, start + local)
        var copied = local
        if (copied < size) {
            var overflow = be32(start + local).toInt()
            var guard = 0
            while (copied < size && overflow > 0) {
                if (guard++ > 1_000_000) throw BackupException("This backup's progress database is damaged.")
                val at = pageOffset(overflow) + 4
                val take = minOf(usableSize - 4, size - copied)
                if (at + take > bytes.size) throw BackupException("This backup's progress database is damaged.")
                bytes.copyInto(out, copied, at, at + take)
                copied += take
                overflow = be32(pageOffset(overflow)).toInt()
            }
        }
        if (copied < size) throw BackupException("This backup's progress database is damaged.")
        return out
    }

    private fun record(payload: ByteArray, columns: List<String>): MutableMap<String, Any?> {
        val headerStart = 0
        val headerSize = payload.varintAt(0)
        if (headerSize.first <= 0 || headerSize.first > payload.size) {
            throw BackupException("This backup's progress database has a corrupt row.")
        }
        val types = ArrayList<Long>()
        var at = headerSize.second
        val typesEnd = headerSize.first.toInt()
        while (at < typesEnd) {
            val serial = payload.varintAt(at)
            types += serial.first
            at = serial.second
        }
        var valueAt = typesEnd
        val row = HashMap<String, Any?>(columns.size)
        types.forEachIndexed { index, serial ->
            val column = columns.getOrNull(index) ?: return@forEachIndexed
            val (value, next) = payload.value(serial, valueAt)
            row[column] = value
            valueAt = next
        }
        return row
    }

    private fun ByteArray.value(serial: Long, at: Int): Pair<Any?, Int> {
        return when {
            serial == 0L -> null to at
            serial in 1L..6L -> {
                val size = when (serial) {
                    1L -> 1
                    2L -> 2
                    3L -> 3
                    4L -> 4
                    5L -> 6
                    else -> 8
                }
                var value = 0L
                for (index in 0 until size) {
                    value = (value shl 8) or (this[at + index].toLong() and 0xff)
                }
                // Sign-extend values shorter than 8 bytes.
                if (size < 8) {
                    val shift = 64 - size * 8
                    value = (value shl shift) shr shift
                }
                value to (at + size)
            }
            serial == 7L -> {
                var bits = 0L
                for (index in 0 until 8) {
                    bits = (bits shl 8) or (this[at + index].toLong() and 0xff)
                }
                Double.fromBits(bits) to (at + 8)
            }
            serial == 8L -> 0L to at
            serial == 9L -> 1L to at
            serial >= 12L -> {
                val length = if (serial % 2 == 0L) {
                    ((serial - 12) / 2).toInt()
                } else {
                    ((serial - 13) / 2).toInt()
                }
                if (at + length > size) {
                    throw BackupException("This backup's progress database has a corrupt row.")
                }
                val data = copyOfRange(at, at + length)
                val value: Any = if (serial % 2 == 0L) data else data.decodeToString()
                value to (at + length)
            }
            else -> null to at
        }
    }

    private fun rowidAlias(sql: String): String? {
        if (sql.isBlank()) return null
        val open = sql.indexOf('(')
        if (open < 0) return null
        val definitions = definitions(sql, open)
        return definitions.firstNotNullOfOrNull { definition ->
            val name = firstToken(definition.trim())
            if (name.isBlank()) return@firstNotNullOfOrNull null
            if (name.uppercase() in setOf("CONSTRAINT", "PRIMARY", "UNIQUE", "CHECK", "FOREIGN")) {
                return@firstNotNullOfOrNull null
            }
            val upper = definition.uppercase()
            if ("INTEGER" in upper && "PRIMARY KEY" in upper) name.lowercase() else null
        }
    }

    private fun columnNames(sql: String): List<String> {
        if (sql.isBlank()) return emptyList()
        val open = sql.indexOf('(')
        if (open < 0) return emptyList()
        return definitions(sql, open).mapNotNull { definition ->
            val name = firstToken(definition.trim())
            if (name.isBlank()) return@mapNotNull null
            if (name.uppercase() in setOf("CONSTRAINT", "PRIMARY", "UNIQUE", "CHECK", "FOREIGN")) {
                null
            } else {
                name.lowercase()
            }
        }
    }

    private fun definitions(sql: String, open: Int): List<String> {
        val parts = ArrayList<String>()
        val current = StringBuilder()
        var depth = 0
        var quote: Char? = null
        var index = open + 1
        while (index < sql.length) {
            val char = sql[index]
            when {
                quote != null -> {
                    current.append(char)
                    if (char == quote) quote = null
                }
                char == '\'' || char == '"' || char == '`' -> {
                    quote = char
                    current.append(char)
                }
                char == '(' -> {
                    depth++
                    current.append(char)
                }
                char == ')' -> {
                    if (depth == 0) break
                    depth--
                    current.append(char)
                }
                char == ',' && depth == 0 -> {
                    parts += current.toString()
                    current.clear()
                }
                else -> current.append(char)
            }
            index++
        }
        if (current.isNotBlank()) parts += current.toString()
        return parts
    }

    private fun firstToken(text: String): String {
        if (text.isEmpty()) return ""
        val quote = text.first()
        if (quote == '"' || quote == '`' || quote == '[') {
            val close = if (quote == '[') ']' else quote
            val end = text.indexOf(close, 1)
            return if (end > 0) text.substring(1, end) else ""
        }
        return text.takeWhile { !it.isWhitespace() && it != '(' }
    }

    private fun pageOffset(page: Int): Int {
        if (page <= 0) throw BackupException("This backup's progress database is damaged.")
        val offset = (page - 1).toLong() * pageSize
        if (offset < 0 || offset + pageSize > bytes.size) {
            throw BackupException("This backup's progress database is damaged.")
        }
        return offset.toInt()
    }

    private fun be16(at: Int): Int {
        if (at + 2 > bytes.size) throw BackupException("This backup's progress database is damaged.")
        return ((bytes[at].toInt() and 0xff) shl 8) or (bytes[at + 1].toInt() and 0xff)
    }

    private fun be32(at: Int): Long {
        if (at + 4 > bytes.size) throw BackupException("This backup's progress database is damaged.")
        return ((bytes[at].toLong() and 0xff) shl 24) or
            ((bytes[at + 1].toLong() and 0xff) shl 16) or
            ((bytes[at + 2].toLong() and 0xff) shl 8) or
            (bytes[at + 3].toLong() and 0xff)
    }

    private fun varint(at: Int): Pair<Long, Int> = bytes.varintAt(at)

    private fun ByteArray.varintAt(start: Int): Pair<Long, Int> {
        var value = 0uL
        var index = start
        for (part in 0..8) {
            if (index >= size) throw BackupException("This backup's progress database is damaged.")
            val byte = this[index].toInt() and 0xff
            index++
            if (part == 8) {
                value = (value shl 8) or byte.toULong()
                break
            }
            value = (value shl 7) or (byte and 0x7f).toULong()
            if (byte and 0x80 == 0) break
        }
        return value.toLong() to index
    }
}

private fun Map<String, Any?>.string(key: String): String =
    (this[key] as? String).orEmpty()

private fun Map<String, Any?>.long(key: String): Long = when (val value = this[key]) {
    is Long -> value
    is Int -> value.toLong()
    is Double -> value.toLong()
    else -> 0L
}

private fun Map<String, Any?>.int(key: String): Int = long(key).toInt()

private fun Map<String, Any?>.double(key: String): Double = when (val value = this[key]) {
    is Double -> value
    is Long -> value.toDouble()
    is Int -> value.toDouble()
    else -> 0.0
}

private fun Map<String, Any?>.nullableDouble(key: String): Double? =
    if (this[key] == null) null else double(key)
