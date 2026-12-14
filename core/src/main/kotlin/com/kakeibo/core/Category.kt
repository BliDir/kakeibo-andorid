package com.kakeibo.core

enum class Category(val ja: String, val en: String) {
    groceries("食料品", "Groceries"),
    dining("外食", "Dining"),
    transport("交通", "Transport"),
    household("日用品", "Household"),
    kids("子ども", "Kids"),
    health("医療", "Health"),
    shopping("買い物", "Shopping"),
    utilities("光熱・通信", "Utilities"),
    other("その他", "Other");

    val jaName: String get() = ja
    val enName: String get() = en

    fun displayName(locale: java.util.Locale): String =
        if (locale.language == "ja") ja else en
}
