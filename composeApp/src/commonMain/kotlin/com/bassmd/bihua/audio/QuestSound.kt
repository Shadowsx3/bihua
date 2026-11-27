package com.bassmd.bihua.audio

import androidx.compose.runtime.staticCompositionLocalOf

/** The quiet cues the quest shares with the rest of the app. */
enum class QuestSound {
    TICK, POP, CAST, WRONG, GIFT, REVEAL, WALK, CHAPTER, TOUR_TALK, TOUR_NEXT, TOUR_DONE,
    CHECK, GRADE, SESSION,
}

val LocalQuestSound = staticCompositionLocalOf<(QuestSound) -> Unit> { {} }

/** A quiet app-wide cue sink, set by the screen that knows the platform player. */
object AppSound {
    var play: (QuestSound) -> Unit = {}
}
