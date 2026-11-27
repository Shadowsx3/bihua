package com.bassmd.bihua.progress

import com.bassmd.bihua.content.CharacterEntry
import com.bassmd.bihua.settings.AppSettings

/**
 * Card identity for a character. Android writes the prefixed key; iOS also
 * keeps native cards under the bare character id. Both fall back through the
 * same legacy keys so a shared card stays readable after sharing is toggled.
 */
object CardKey {

    fun preferred(character: CharacterEntry, settings: AppSettings): String =
        if (settings.effectiveSharing(character.glyphGroupId)) {
            "glyph:${character.glyphGroupId}"
        } else {
            "char:${character.id}"
        }

    /** The prefixed keys to try, most specific first. */
    fun fallbacks(character: CharacterEntry, settings: AppSettings): List<String> =
        listOf(
            preferred(character, settings),
            "char:${character.id}",
            "glyph:${character.glyphGroupId}",
        ).distinct()
}
