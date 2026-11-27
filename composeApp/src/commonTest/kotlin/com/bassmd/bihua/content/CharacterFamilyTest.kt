package com.bassmd.bihua.content

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CharacterFamilyTest {

    private fun entry(character: String, level: Int = 1) = CharacterEntry(
        id = "${StudyMode.SIMPLIFIED.name}:$character",
        character = character,
        reading = "",
        meaning = "",
        mode = StudyMode.SIMPLIFIED,
        level = level,
    )

    private fun meta(
        radical: String = "",
        phonetic: String = "",
        semantic: String = "",
    ) = CharacterMeta(
        radical = radical,
        decomposition = "",
        etymology = "",
        phonetic = phonetic,
        semantic = semantic,
    )

    @Test
    fun phoneticFamilyWinsOverRadicalAndKeepsCourseOrder() {
        val target = meta(radical = "女", phonetic = "马")
        val candidates = listOf(
            entry("妈", level = 2),
            entry("吗", level = 1),
            entry("好", level = 1),
        )
        val metas = mapOf(
            "妈" to meta(radical = "女", phonetic = "马"),
            "吗" to meta(radical = "口", phonetic = "马"),
            "好" to meta(radical = "女", phonetic = "子"),
        )

        val family = buildCharacterFamily(target, candidates, { metas[it.character] })

        assertEquals("马", family?.part)
        assertEquals("sound", family?.role)
        assertEquals(listOf("吗", "妈"), family?.members?.map { it.character })
    }

    @Test
    fun radicalFamilyIsTheFallback() {
        val target = meta(radical = "爫")
        val candidates = listOf(entry("爱", 3), entry("采", 2), entry("友", 1))
        val metas = mapOf(
            "爱" to meta(radical = "爫"),
            "采" to meta(radical = "爫"),
            "友" to meta(radical = "又"),
        )

        val family = buildCharacterFamily(target, candidates, { metas[it.character] })

        assertEquals("radical", family?.role)
        assertEquals(listOf("采", "爱"), family?.members?.map { it.character })
    }

    @Test
    fun emptyFamilyAndMissingMetaReturnNull() {
        assertNull(buildCharacterFamily(meta(), listOf(entry("爱")), { null }))
        assertNull(
            buildCharacterFamily(meta(radical = "女"), listOf(entry("爱")), { null }),
        )
    }

    @Test
    fun limitCapsTheReturnedMembers() {
        val target = meta(radical = "木")
        val candidates = (1..30).map { entry("木$it", it) }
        val metas = candidates.associate { it.character to meta(radical = "木") }

        val family = buildCharacterFamily(target, candidates, { metas[it.character] }, limit = 4)

        assertEquals(4, family?.members?.size)
    }
}
