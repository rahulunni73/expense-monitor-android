package com.lazycoder.expensemonitor.domain

import com.lazycoder.expensemonitor.data.local.CategoryIds

/** Words and phrases that point at a built-in category, used by [VoiceTransactionParser].
 * A phrase matches only as a whole, so "water bill" does not make every "bill" water.
 * User-created categories have no entry and are matched by their own name. */
object CategorySynonyms {
    private fun words(list: String): List<String> = list.split(",").map { it.trim() }

    val byCategoryId: Map<String, List<String>> = mapOf(
        "cat2-housing-rent" to words("house rent, room rent"),
        "cat2-housing-maintenance" to words("maintenance, society maintenance, society fees"),
        "cat2-housing-property-tax" to words("property tax, building tax"),

        "cat2-groceries" to words("grocery, supermarket, kirana"),
        "cat2-groceries-provisions" to words("rice, atta, dal, oil, spices, provision"),
        "cat2-groceries-fruits-veg" to words("vegetables, vegetable, fruits, fruit"),
        "cat2-groceries-milk-eggs" to words("milk, eggs, egg, curd, dairy"),

        "cat2-eating-out" to words("restaurant, hotel food, dining, cafe"),
        "cat2-eating-out-meals" to words("lunch, dinner, breakfast, meal"),
        "cat2-eating-out-tea-snacks" to words("tea, coffee, snacks, juice"),
        "cat2-eating-out-delivery" to words("swiggy, zomato, delivery"),

        "cat2-utilities-electricity" to words("current bill, power bill, kseb"),
        "cat2-utilities-water" to words("water bill"),
        "cat2-utilities-gas" to words("gas, lpg, cylinder"),

        "cat2-mobile-internet-recharge" to words("recharge, mobile bill, phone bill"),
        "cat2-mobile-internet-wifi" to words("wifi, internet, broadband"),
        "cat2-mobile-internet-tv" to words("dth, tv, cable"),

        "cat2-transport" to words("travel, metro"),
        "cat2-transport-fuel" to words("petrol, diesel, cng"),
        "cat2-transport-bus-train" to words("bus, train"),
        "cat2-transport-auto-cab" to words("auto, cab, taxi, uber, ola"),
        "cat2-transport-vehicle-service" to words("bike service, car service, servicing"),
        "cat2-transport-parking-tolls" to words("parking, toll, tolls"),

        "cat2-home-upkeep-repairs" to words("repair, plumber, electrician"),
        "cat2-home-upkeep-cleaning" to words("cleaning, detergent"),
        "cat2-home-upkeep-domestic-help" to words("maid, servant"),

        "cat2-health" to words("hospital, medical, gym, fitness, dentist"),
        "cat2-health-medicines" to words("medicine, pharmacy, tablets"),
        "cat2-health-doctor" to words("doctor, consultation"),
        "cat2-health-lab-tests" to words("lab test, blood test, scan, checkup"),

        "cat2-education" to words("childcare, daycare"),
        "cat2-education-fees" to words("school fees, college fees, tuition"),
        "cat2-education-books" to words("book, stationery"),
        "cat2-education-courses" to words("course, class"),

        "cat2-shopping" to words("shopping, mall"),
        "cat2-shopping-clothes" to words("clothes, dress, shoes, footwear"),
        "cat2-shopping-personal-care" to words("salon, haircut, cosmetics"),
        "cat2-shopping-electronics" to words("phone, laptop, gadget, mobile phone"),
        "cat2-shopping-home-items" to words("furniture, utensils"),

        "cat2-entertainment" to words("party, game, concert"),
        "cat2-entertainment-outings" to words("movie, cinema, outing"),
        "cat2-entertainment-subscriptions" to words("subscription, netflix, spotify, prime, streaming"),
        "cat2-entertainment-trips" to words("trip, vacation, tour, holiday, flight, hotel"),

        "cat2-family-gifts-family" to words("family, amma, achan, parents"),
        "cat2-family-gifts-gifts" to words("gift, wedding gift"),
        "cat2-family-gifts-festivals" to words("festival, donation, temple, church, onam, vishu, diwali, christmas, eid"),

        CategoryIds.LOAN_EMI to words("emi, loan, installment, instalment"),
        CategoryIds.CARD_BILL to words("credit card, card bill"),
        CategoryIds.INTEREST_CHARGES to words("interest, bank charges, late fee, penalty, fine"),
        CategoryIds.CHIT_SAVINGS to words("chit, chitty"),
        CategoryIds.INSURANCE to words("insurance, premium, lic"),
        CategoryIds.SAVINGS to words("sip, mutual fund, deposit, ppf"),

        "cat-salary" to words("salary, paycheck, wages, payroll"),
        "cat-freelance" to words("freelance, client, invoice, business, consulting, gig"),
        "cat-investments" to words("dividend, stocks, mutual fund, returns, shares"),
        "cat-gifts" to words("gift, bonus, cashback, refund, prize"),
        CategoryIds.INTEREST_RECEIVED to words("interest")
    )
}
