package com.kakeibo.storage

interface Storage {

    fun save(key: String, value: String)

    fun load(key: String): String?
}
