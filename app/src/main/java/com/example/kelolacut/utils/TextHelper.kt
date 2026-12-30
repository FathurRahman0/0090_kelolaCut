package com.example.kelolacut.utils

// Inisial nama untuk avatar, contoh "Fathur Rahman" -> "FR"
fun initialsOf(name: String, maxLetters: Int = 2): String =
    name.trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(maxLetters)
        .joinToString("") { it.first().uppercase() }
