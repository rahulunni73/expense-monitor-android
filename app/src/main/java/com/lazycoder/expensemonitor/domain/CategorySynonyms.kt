package com.lazycoder.expensemonitor.domain

/** Hand-maintained keyword list per seeded default category id, used by
 * [VoiceTransactionParser] for fuzzy category matching against a speech transcript.
 * User-created custom categories have no entry here and fall back to name-word matching
 * only — expected, not a gap to fill. */
object CategorySynonyms {
    val byCategoryId: Map<String, List<String>> = mapOf(
        "cat-housing" to listOf(
            "rent", "electricity", "power bill", "water bill", "wifi", "internet",
            "maintenance", "gas", "utilities", "broadband"
        ),
        "cat-food" to listOf(
            "lunch", "dinner", "breakfast", "restaurant", "groceries", "grocery",
            "swiggy", "zomato", "food", "dining", "snacks", "coffee", "tea"
        ),
        "cat-transport" to listOf(
            "uber", "ola", "taxi", "cab", "fuel", "petrol", "diesel", "bus", "train",
            "auto", "metro", "parking", "toll"
        ),
        "cat-entertainment" to listOf(
            "movie", "netflix", "spotify", "prime", "game", "concert", "outing",
            "party", "streaming", "subscription"
        ),
        "cat-shopping" to listOf(
            "clothes", "amazon", "flipkart", "salon", "haircut", "shopping", "mall",
            "cosmetics", "personal care"
        ),
        "cat-health" to listOf(
            "doctor", "medicine", "pharmacy", "gym", "hospital", "medical",
            "checkup", "dentist", "fitness"
        ),
        "cat-financial" to listOf(
            "insurance", "tax", "fine", "penalty", "legal", "bank charges", "fees"
        ),
        "cat-education" to listOf(
            "course", "book", "tuition", "school fees", "office", "work",
            "supplies", "stationery"
        ),
        "cat-loan-chit-payments" to listOf(
            "emi", "loan payment", "chit", "installment", "instalment"
        ),
        "cat-salary" to listOf(
            "salary", "paycheck", "wages", "payroll"
        ),
        "cat-freelance" to listOf(
            "freelance", "client", "invoice", "business", "consulting", "gig"
        ),
        "cat-investments" to listOf(
            "dividend", "interest", "stocks", "mutual fund", "returns", "shares"
        ),
        "cat-gifts" to listOf(
            "gift", "bonus", "cashback", "refund", "prize"
        )
    )
}
