package com.kakeibo.storage

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class StorageTest {

    @Test
    fun inMemoryStorage_roundTrip() {
        val map = mutableMapOf<String, String>()
        val storage = object : Storage {
            override fun save(key: String, value: String) {
                map[key] = value
            }
            override fun load(key: String): String? {
                return map[key]
            }
        }

        storage.save("receipt:1", "JPY 1200")
        assertEquals("JPY 1200", storage.load("receipt:1"))
        assertNull(storage.load("missing"))
    }
}
