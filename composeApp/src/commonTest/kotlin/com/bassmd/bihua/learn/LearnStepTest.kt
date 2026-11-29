package com.bassmd.bihua.learn

import kotlin.test.Test
import kotlin.test.assertEquals

class LearnStepTest {
    @Test
    fun aNewLessonBehindTheGradedCardAlwaysStartsWithMeet() {
        assertEquals(Step.INTRODUCE, stepAfterGrade(nextNeedsLesson = true))
    }

    @Test
    fun reviewsAndRetriesStartAtRecall() {
        assertEquals(Step.RECALL, stepAfterGrade(nextNeedsLesson = false))
    }
}
