package com.bassmd.bihua.content

import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The dictionary placeholder promises `xuexi` finds 学习. Search runs against
 * the shipped content database, so this also guards the SQL parameter count.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ContentRepositorySearchTest {

    @Test
    fun koreanRomanisationFindsTheWord() = runBlocking {
        val repository = SqliteContentRepository(ApplicationProvider.getApplicationContext())
        try {
            val words = repository.searchWords(StudyMode.KOREAN, "annyeong")
            assertTrue(
                "annyeong did not find 안녕: $words",
                words.any { it.reading == "안녕" },
            )
        } finally {
            repository.close()
        }
    }

    @Test
    fun likeWildcardsAreTreatedAsLiteralText() = runBlocking {
        val repository = SqliteContentRepository(ApplicationProvider.getApplicationContext())
        try {
            listOf("_", "%").forEach { query ->
                val words = repository.searchWords(StudyMode.SIMPLIFIED, query)
                assertTrue("$query matched ${words.size} words as a wildcard", words.isEmpty())
            }
        } finally {
            repository.close()
        }
    }

    @Test
    fun tonelessMultiSyllablePinyinFindsTheWord() = runBlocking {
        val repository = SqliteContentRepository(ApplicationProvider.getApplicationContext())
        try {
            listOf("xuexi", "xue2xi2", "xue2 xi2", "xué xí", "xuéxí").forEach { query ->
                val words = repository.searchWords(StudyMode.SIMPLIFIED, query).map { it.word }
                assertTrue("$query did not find 学习: $words", "学习" in words)
            }
        } finally {
            repository.close()
        }
    }
}
