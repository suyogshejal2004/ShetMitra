package com.suyogshejal.shetmitra.localization

import platform.Foundation.NSCalendar
import platform.Foundation.NSDateComponents
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSDateFormatterMediumStyle
import platform.Foundation.NSDateFormatterNoStyle
import platform.Foundation.NSLocale
import platform.Foundation.NSNumber
import platform.Foundation.NSNumberFormatter
import platform.Foundation.NSNumberFormatterCurrencyStyle
import platform.Foundation.NSNumberFormatterDecimalStyle
import platform.Foundation.NSNumberFormatterPercentStyle

actual object LocaleFormatter {
    private fun toNsLocale(language: AppLanguage): NSLocale {
        val code = language.languageCode ?: AppLanguage.DEFAULT.languageCode!!
        val region = language.regionCode ?: AppLanguage.DEFAULT.regionCode!!
        return NSLocale(localeIdentifier = "${code}_$region")
    }

    actual fun formatDecimal(value: Double, fractionDigits: Int, language: AppLanguage): String {
        val formatter = NSNumberFormatter().apply {
            locale = toNsLocale(language)
            numberStyle = NSNumberFormatterDecimalStyle
            minimumFractionDigits = fractionDigits.toULong()
            maximumFractionDigits = fractionDigits.toULong()
        }
        return formatter.stringFromNumber(NSNumber(double = value)) ?: value.toString()
    }

    actual fun formatPercent(fraction: Double, fractionDigits: Int, language: AppLanguage): String {
        val formatter = NSNumberFormatter().apply {
            locale = toNsLocale(language)
            numberStyle = NSNumberFormatterPercentStyle
            minimumFractionDigits = fractionDigits.toULong()
            maximumFractionDigits = fractionDigits.toULong()
        }
        return formatter.stringFromNumber(NSNumber(double = fraction)) ?: "${(fraction * 100).toInt()}%"
    }

    actual fun formatCurrency(amount: Double, currencyCode: String, language: AppLanguage): String {
        val formatter = NSNumberFormatter().apply {
            locale = toNsLocale(language)
            numberStyle = NSNumberFormatterCurrencyStyle
            this.currencyCode = currencyCode
        }
        return formatter.stringFromNumber(NSNumber(double = amount)) ?: "$currencyCode $amount"
    }

    actual fun formatDate(year: Int, month: Int, day: Int, language: AppLanguage): String {
        val components = NSDateComponents().apply {
            this.year = year.toLong()
            this.month = month.toLong()
            this.day = day.toLong()
        }
        val date = NSCalendar.currentCalendar.dateFromComponents(components)
            ?: return "$year-${month.toString().padStart(2, '0')}-${day.toString().padStart(2, '0')}"
        val formatter = NSDateFormatter().apply {
            locale = toNsLocale(language)
            dateStyle = NSDateFormatterMediumStyle
            timeStyle = NSDateFormatterNoStyle
        }
        return formatter.stringFromDate(date)
    }
}
