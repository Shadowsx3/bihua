package com.bassmd.bihua.content

/**
 * A tiny access-ordered cache for the iOS content repositories.
 *
 * Kotlin/Native's [LinkedHashMap] is a final typealias for [HashMap] and has no
 * `removeEldestEntry`, so recency is tracked explicitly. These caches are tiny
 * (two content modes, six guide shards), so the linear touch is free.
 */
internal class IosLruCache<K : Any, V : Any>(private val maxSize: Int) {
    private val values = HashMap<K, V>()
    private val order = ArrayList<K>(maxSize)

    fun getOrPut(key: K, create: () -> V): V {
        values[key]?.let { value ->
            order.remove(key)
            order.add(key)
            return value
        }
        val value = create()
        values[key] = value
        order.add(key)
        while (order.size > maxSize) {
            values.remove(order.removeAt(0))
        }
        return value
    }

    /** Visible for tests: the number of resident entries. */
    val size: Int get() = values.size
}
