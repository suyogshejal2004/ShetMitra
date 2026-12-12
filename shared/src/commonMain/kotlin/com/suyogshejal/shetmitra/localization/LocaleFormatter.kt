package com.suyogshejal.shetmitra.localization

/**
 * Locale-aware formatting utilities for numbers, percentages, currency, dates,
 * and agricultural measurements across all KMP targets.
 */
expect object LocaleFormatter {
    fun formatDecimal(value: Double, fractionDigits: Int = 2, language: AppLanguage): String
    fun formatPercent(fraction: Double, fractionDigits: Int = 0, language: AppLanguage): String
    fun formatCurrency(amount: Double, currencyCode: String = "INR", language: AppLanguage): String
    fun formatDate(year: Int, month: Int, day: Int, language: AppLanguage): String
}

internal object BasicLocaleFormatter {
    fun formatDecimal(value: Double, fractionDigits: Int): String {
        val clamped = fractionDigits.coerceIn(0, 6)
        var factor = 1.0
        repeat(clamped) { factor *= 10.0 }
        val scaled = kotlin.math.round(value * factor).toLong()
        if (clamped == 0) return scaled.toString()
        val divisor = factor.toLong()
        val intPart = scaled / divisor
        val fracPart = kotlin.math.abs(scaled % divisor).toString().padStart(clamped, '0')
        return "$intPart.$fracPart"
    }

    fun formatPercent(fraction: Double, fractionDigits: Int): String =
        "${formatDecimal(fraction * 100.0, fractionDigits)}%"

    fun currencySymbol(currencyCode: String): String = when (currencyCode.uppercase()) {
        "INR" -> "₹"
        "USD" -> "$"
        "EUR" -> "€"
        else -> "$currencyCode "
    }

    fun formatCurrency(amount: Double, currencyCode: String): String =
        "${currencySymbol(currencyCode)}${formatDecimal(amount, 2)}"

    fun formatDate(year: Int, month: Int, day: Int): String =
        "$year-${month.toString().padStart(2, '0')}-${day.toString().padStart(2, '0')}"
}
