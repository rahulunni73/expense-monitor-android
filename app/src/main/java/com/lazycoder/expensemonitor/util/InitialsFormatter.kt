package com.lazycoder.expensemonitor.util

/** First letter of the name, uppercased — shared by Home's avatar and Profile's header
 * photo placeholder. Always exactly one letter, not two-letter initials. */
fun initialsFor(name: String?): String? {
    if (name.isNullOrBlank()) return null
    val words = name.trim().split(" ").filter { it.isNotBlank() }
    val first = words.firstOrNull() ?: return null
    return first.first().uppercaseChar().toString()
}
