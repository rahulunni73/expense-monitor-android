package com.lazycoder.expensemonitor.domain

/** Hand-maintained keyword list per seeded default category id, used by
 * [VoiceTransactionParser] for fuzzy category matching against a speech transcript.
 * User-created custom categories have no entry here and fall back to name-word matching
 * only — expected, not a gap to fill. */
object CategorySynonyms {
    val byCategoryId: Map<String, List<String>> = mapOf(
        // Fixed & Obligatory Commitments
        "cat-housing" to listOf(
            "rent", "maintenance", "society maintenance", "society fees",
            "property tax", "home loan emi"
        ),
        "cat-utility-infrastructure" to listOf(
            "wifi", "internet", "broadband", "mobile bill", "phone bill", "dth",
            "cable", "recharge"
        ),
        "cat-financial" to listOf(
            "credit card", "tax", "fine", "penalty", "legal", "bank charges", "fees",
            "late fee", "interest payment"
        ),
        "cat-financial-security" to listOf(
            "insurance", "sip", "premium", "life insurance", "health insurance",
            "term insurance", "mutual fund"
        ),
        // Variable Necessities
        "cat-food" to listOf(
            "groceries", "grocery", "rice", "atta", "dal", "oil", "spices",
            "supermarket", "kirana", "provisions"
        ),
        "cat-fresh-foods" to listOf(
            "vegetables", "fruits", "milk", "dairy", "meat", "fish", "eggs", "bread"
        ),
        "cat-household-energy" to listOf(
            "electricity", "power bill", "gas", "lpg", "cylinder", "water bill"
        ),
        "cat-transport" to listOf(
            "uber", "ola", "taxi", "cab", "fuel", "petrol", "diesel", "bus", "train",
            "auto", "metro", "parking", "toll"
        ),
        "cat-health" to listOf(
            "doctor", "medicine", "pharmacy", "gym", "hospital", "medical",
            "checkup", "dentist", "fitness"
        ),
        "cat-education" to listOf(
            "course", "book", "tuition", "school fees", "supplies", "stationery",
            "daycare", "childcare"
        ),

        // Discretionary & Lifestyle
        "cat-dining-out" to listOf(
            "lunch", "dinner", "breakfast", "restaurant", "swiggy", "zomato",
            "dining", "snacks", "coffee", "tea", "cafe"
        ),
        "cat-entertainment" to listOf(
            "movie", "netflix", "spotify", "prime", "game", "concert", "outing",
            "party", "streaming", "subscription"
        ),
        "cat-shopping" to listOf(
            "clothes", "salon", "haircut", "shopping", "mall", "cosmetics",
            "personal care"
        ),
        "cat-travel" to listOf(
            "flight", "hotel", "vacation", "trip", "travel", "tourism", "holiday"
        ),
        "cat-festivals-gifting" to listOf(
            "gift", "festival", "diwali", "wedding gift", "celebration"
        ),
        "cat-gadgets" to listOf(
            "phone", "laptop", "electronics", "gadget", "mobile phone", "upgrade"
        ),

        "cat-loan-chit-payments" to listOf(
            "emi", "loan payment", "chit", "installment", "instalment"
        ),

        // Income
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
