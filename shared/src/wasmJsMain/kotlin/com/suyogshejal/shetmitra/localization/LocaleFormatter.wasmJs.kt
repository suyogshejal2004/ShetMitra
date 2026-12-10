package com.suyogshejal.shetmitra.localization

actual object LocaleFormatter {
    actual fun formatDecimal(value: Double, fractionDigits: Int, language: AppLanguage): String =
        BasicLocaleFormatter.formatDecimal(value, fractionDigits)

    actual fun formatPercent(fraction: Double, fractionDigits: Int, language: AppLanguage): String =
        BasicLocaleFormatter.formatPercent(fraction, fractionDigits)

    actual fun formatCurrency(amount: Double, currencyCode: String, language: AppLanguage): String =
        BasicLocaleFormatter.formatCurrency(amount, currencyCode)

    actual fun formatDate(year: Int, month: Int, day: Int, language: AppLanguage): String =
        BasicLocaleFormatter.formatDate(year, month, day)
}
