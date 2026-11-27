package com.bassmd.bihua.content

import androidx.compose.runtime.staticCompositionLocalOf

/** Glyph variants, so a practice answer also accepts the form the learner knows. */
interface VariantSource {
    suspend fun variants(character: String): Set<String>
}

val LocalVariantSource = staticCompositionLocalOf<VariantSource?> { null }
