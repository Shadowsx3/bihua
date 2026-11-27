package com.bassmd.bihua.content

import androidx.compose.runtime.staticCompositionLocalOf

/** The one thing the shared ink layers need from a platform content store. */
interface GuideSource {
    suspend fun guide(characterId: String): CharacterGuide?
}

val LocalGuideSource = staticCompositionLocalOf<GuideSource?> { null }
