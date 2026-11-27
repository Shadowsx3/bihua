package com.bassmd.bihua.learn

import com.bassmd.bihua.content.LearnItem
import com.bassmd.bihua.fsrs.FsrsGrade
import com.bassmd.bihua.ink.InkState

/** The four FSRS ratings. The learner picks one; the engine can only suggest. */
enum class Grade(val label: String, val countsAsLearned: Boolean) {
    AGAIN("Again", countsAsLearned = false),
    HARD("Hard", countsAsLearned = false),
    GOOD("Good", countsAsLearned = true),
    EASY("Easy", countsAsLearned = true);

    fun toFsrs(): FsrsGrade = when (this) {
        AGAIN -> FsrsGrade.AGAIN
        HARD -> FsrsGrade.HARD
        GOOD -> FsrsGrade.GOOD
        EASY -> FsrsGrade.EASY
    }
}

fun Grade.available(onlyAgainAndGood: Boolean): Boolean =
    !onlyAgainAndGood || this == Grade.AGAIN || this == Grade.GOOD

data class GradeSuggestion(val grade: Grade)

fun interface GradeRecommender {
    fun recommend(target: LearnItem, ink: InkState): GradeSuggestion?
}

object NoRecommender : GradeRecommender {
    override fun recommend(target: LearnItem, ink: InkState): GradeSuggestion? = null
}
