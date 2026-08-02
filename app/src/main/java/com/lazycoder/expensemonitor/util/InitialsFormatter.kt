package com.lazycoder.expensemonitor.util

/** First letter of first word + first letter of last word, uppercased — shared by
 * Home's avatar and Profile's header photo placeholder. */
fun initialsFor(name: String?): String? {
    if (name.isNullOrBlank()) return null
    val words = name.trim().split(" ").filter { it.isNotBlank() }
    if (words.isEmpty()) return null
    val first = words.first().first().uppercaseChar()
    val last = words.last().first().uppercaseChar()
    return "$first$last"
}
