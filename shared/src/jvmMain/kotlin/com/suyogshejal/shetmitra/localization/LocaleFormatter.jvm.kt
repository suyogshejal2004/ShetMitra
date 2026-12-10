package com.suyogshejal.shetmitra.localization

import java.text.DateFormat
import java.text.NumberFormat
import java.util.Calendar
import java.util.Currency
import java.util.Locale

actual object LocaleFormatter {
    private fun toJavaLocale(language: AppLanguage): Locale {
        val code = language.languageCode ?: AppLanguage.DEFAULT.languageCode!!
        val region = language.regionCode ?: AppLanguage.DEFAULT.regionCode!!
        return Locale.Builder().setLanguage(code).setRegion(region).build()
    }

    actual fun formatDecimal(value: Double, fractionDigits: Int, language: AppLanguage): String {
        val formatter = NumberFormat.getNumberInstance(toJavaLocale(language)).apply {
            minimumFractionDigits = fractionDigits
            maximumFractionDigits = fractionDigits
        }
        return formatter.format(value)
    }

    actual fun formatPercent(fraction: Double, fractionDigits: Int, language: AppLanguage): String {
        val formatter = NumberFormat.getPercentInstance(toJavaLocale(language)).apply {
            minimumFractionDigits = fractionDigits
            maximumFractionDigits = fractionDigits
        }
        return formatter.format(fraction)
    }

    actual fun formatCurrency(amount: Double, currencyCode: String, language: AppLanguage): String {
        val formatter = NumberFormat.getCurrencyInstance(toJavaLocale(language))
        runCatching { formatter.currency = Currency.getInstance(currencyCode) }
        return formatter.format(amount)
    }

    actual fun formatDate(year: Int, month: Int, day: Int, language: AppLanguage): String {
        val calendar = Calendar.getInstance().apply {
            clear()
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, (month - 1).coerceIn(0, 11))
            set(Calendar.DAY_OF_MONTH, day)
        }
        return DateFormat.getDateInstance(DateFormat.MEDIUM, toJavaLocale(language))
            .format(calendar.time)
    }
}
