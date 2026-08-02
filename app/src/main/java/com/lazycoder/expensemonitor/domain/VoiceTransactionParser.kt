package com.lazycoder.expensemonitor.domain

import com.lazycoder.expensemonitor.data.local.entity.Category
import com.lazycoder.expensemonitor.data.local.entity.CategoryType

/** Pure, rule-based extraction of a transaction's fields from a voice transcript — no
 * AI/LLM involved, per spec §5.9. Platform-independent (no Android imports) so it's a
 * plain JVM-testable unit. */
object VoiceTransactionParser {

    data class Result(
        val amount: Double?,
        val type: CategoryType,
        val category: Category?,
        val note: String
    )

    private val AMOUNT_REGEX = Regex("""\d+(?:\.\d+)?""")
    private val INCOME_KEYWORDS = listOf("received", "got", "earned")
    private val CURRENCY_WORD_REGEX = Regex("""\b(rupees|rs|inr)\b""", RegexOption.IGNORE_CASE)

    fun parse(transcript: String, categories: List<Category>): Result {
        val amountMatch = AMOUNT_REGEX.find(transcript)
        val type = inferType(transcript)
        val category = matchCategory(transcript, categories.filter { it.type == type }.sortedBy { it.name })
        val note = buildNote(transcript, amountMatch)
        return Result(amountMatch?.value?.toDoubleOrNull(), type, category, note)
    }

    // "spent"/"paid"/"bought" and the "no keyword matched" case both resolve to EXPENSE
    // per spec, so only the INCOME keywords need an explicit check.
    private fun inferType(transcript: String): CategoryType {
        val words = wordsOf(transcript)
        return if (INCOME_KEYWORDS.any { it in words }) CategoryType.INCOME else CategoryType.EXPENSE
    }

    private fun matchCategory(transcript: String, candidates: List<Category>): Category? {
        val words = wordsOf(transcript)
        return candidates.firstOrNull { category ->
            val nameWords = wordsOf(category.name)
            val synonymWords = CategorySynonyms.byCategoryId[category.id].orEmpty()
                .flatMap { wordsOf(it) }
            (nameWords + synonymWords).any { it in words }
        }
    }

    private fun buildNote(transcript: String, amountMatch: MatchResult?): String {
        var result = transcript
        if (amountMatch != null) {
            result = result.removeRange(amountMatch.range)
        }
        result = result.replace(CURRENCY_WORD_REGEX, "")
        return result.trim().replace(Regex("""\s+"""), " ")
    }

    private fun wordsOf(text: String): Set<String> =
        text.lowercase().split(Regex("""\W+""")).filterNot { it.isBlank() }.toSet()
}
