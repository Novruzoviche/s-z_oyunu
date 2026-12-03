package com.example.data

import java.util.Locale

object AzLocale {
    val LOCALE: Locale = Locale("az", "AZ")

    val KEYBOARD_ROW_1: List<String> = listOf("Q", "Ü", "E", "R", "T", "Y", "U", "İ", "O", "P", "Ö")
    val KEYBOARD_ROW_2: List<String> = listOf("A", "S", "D", "F", "G", "H", "J", "K", "L", "I", "Ə")
    val KEYBOARD_ROW_3: List<String> = listOf("Z", "X", "C", "V", "B", "N", "M", "Ç", "Ş", "Ğ")

    val ALL_LETTERS: Set<Char> = (KEYBOARD_ROW_1 + KEYBOARD_ROW_2 + KEYBOARD_ROW_3)
        .map { it[0] }
        .toSet()

    fun upper(text: String): String = text.uppercase(LOCALE)

    fun lower(text: String): String = text.lowercase(LOCALE)

    fun isValidAnswer(word: String, expectedLength: Int): Boolean {
        val normalized = upper(word.trim())
        return normalized.length == expectedLength && normalized.all { it in ALL_LETTERS }
    }
}
