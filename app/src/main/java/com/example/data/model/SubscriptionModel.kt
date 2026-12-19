package com.example.data.model

import java.util.Locale

const val SUBSCRIPTION_AMOUNT_USD = "3.99"
const val SUBSCRIPTION_CURRENCY_USD = "USD"

data class LocalizedSubscriptionPrice(
    val amount: String = SUBSCRIPTION_AMOUNT_USD,
    val currencyCode: String = SUBSCRIPTION_CURRENCY_USD,
    val symbol: String = "$",
    val zeroAmount: String = "0.00"
) {
    val displayPrice: String
        get() = "\u2066$amount $currencyCode\u2069"

    val plainDisplayPrice: String
        get() = "$amount $currencyCode"

    fun formattedMonthly(isArabic: Boolean): String =
        if (isArabic) "\u2066$amount $currencyCode\u2069 / شهرياً"
        else "$amount $currencyCode / month"
}

/**
 * Single unified currency policy (USD only).
 * All legacy non-USD conversions (including 39 DHS / MAD, GBP, EUR) were removed
 * to ensure 100% currency consistency across all screens and Google Play documentation.
 */
object SubscriptionPricing {
    private val UNIFIED_USD_PRICE = LocalizedSubscriptionPrice(
        amount = SUBSCRIPTION_AMOUNT_USD,
        currencyCode = SUBSCRIPTION_CURRENCY_USD,
        symbol = "$",
        zeroAmount = "0.00"
    )

    @Suppress("UNUSED_PARAMETER")
    fun forLocale(locale: Locale = Locale.getDefault()): LocalizedSubscriptionPrice =
        UNIFIED_USD_PRICE
}
