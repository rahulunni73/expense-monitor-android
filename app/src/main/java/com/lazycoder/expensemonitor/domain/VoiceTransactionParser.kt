package com.lazycoder.expensemonitor.domain

import com.lazycoder.expensemonitor.data.local.CategoryIds
import com.lazycoder.expensemonitor.data.local.defaultCategories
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

    private val builtInNames = defaultCategories.associate { it.id to it.name }
    private val AMOUNT_REGEX = Regex("""\d+(?:\.\d+)?""")
    private val INCOME_KEYWORDS = listOf("received", "got", "earned")
    private val CURRENCY_WORD_REGEX = Regex("""\b(rupees|rs|inr)\b""", RegexOption.IGNORE_CASE)

    fun parse(transcript: String, categories: List<Category>): Result {
        val amountMatch = AMOUNT_REGEX.find(transcript)
        val type = inferType(transcript)
        // Borrowing and lending is recorded from Debts, never by voice.
        val candidates = categories.filter {
            it.type == type && it.id != CategoryIds.BORROW_LEND && it.parentId != CategoryIds.BORROW_LEND
        }
        val category = matchCategory(transcript, candidates)
        val note = buildNote(transcript, amountMatch)
        return Result(amountMatch?.value?.toDoubleOrNull(), type, category, note)
    }

    // "spent"/"paid"/"bought" and the "no keyword matched" case both resolve to EXPENSE
    // per spec, so only the INCOME keywords need an explicit check.
    private fun inferType(transcript: String): CategoryType {
        val words = wordsOf(transcript)
        return if (INCOME_KEYWORDS.any { it in words }) CategoryType.INCOME else CategoryType.EXPENSE
    }

    /** The longest phrase heard wins ("health insurance" over "health"); on a tie the
     * user's own naming wins, then a subcategory over its main category. */
    private fun matchCategory(transcript: String, candidates: List<Category>): Category? {
        val spoken = " ${normalise(transcript)} "
        return candidates
            .mapNotNull { category ->
                val longest = phrasesFor(category).filter { " $it " in spoken }.maxOfOrNull { it.length }
                longest?.let { category to it }
            }
            .maxWithOrNull(
                compareBy<Pair<Category, Int>>(
                    { it.second },
                    { hasOwnName(it.first) },
                    { it.first.parentId != null }
                )
            )
            ?.first
    }

    private fun phrasesFor(category: Category): List<String> {
        val ownWords = if (hasOwnName(category)) {
            wordsOf(category.name).filter { it.length > 2 && it != "and" }
        } else {
            emptyList()
        }
        val synonyms = CategorySynonyms.byCategoryId[category.id].orEmpty().map(::normalise)
        return (listOf(normalise(category.name)) + ownWords + synonyms).filter { it.isNotBlank() }
    }

    // Added or renamed by the user, so any word of the name is a fair match.
    private fun hasOwnName(category: Category): Boolean = builtInNames[category.id] != category.name

    private fun normalise(text: String): String =
        text.lowercase().split(Regex("""\W+""")).filterNot { it.isBlank() }.joinToString(" ")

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
