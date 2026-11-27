package com.bassmd.bihua.content

import kotlin.test.Test
import kotlin.test.assertEquals

class IosLruCacheTest {

    @Test
    fun dropsTheLeastRecentlyUsedEntry() {
        val cache = IosLruCache<Int, String>(2)
        assertEquals("one", cache.getOrPut(1) { "one" })
        assertEquals("two", cache.getOrPut(2) { "two" })

        // Touch 1 so 2 becomes the least recently used entry.
        assertEquals("one", cache.getOrPut(1) { "rebuilt-one" })
        assertEquals("three", cache.getOrPut(3) { "three" })
        assertEquals(2, cache.size)

        // 2 was evicted; 1 and 3 are still resident.
        assertEquals("one", cache.getOrPut(1) { "rebuilt-one-again" })
        assertEquals("three", cache.getOrPut(3) { "rebuilt-three" })
        assertEquals("rebuilt-two", cache.getOrPut(2) { "rebuilt-two" })
    }

    @Test
    fun aHitDoesNotRebuildTheValue() {
        val cache = IosLruCache<Int, String>(2)
        var builds = 0
        repeat(5) {
            cache.getOrPut(7) {
                builds++
                "value"
            }
        }
        assertEquals(1, builds)
    }
}
