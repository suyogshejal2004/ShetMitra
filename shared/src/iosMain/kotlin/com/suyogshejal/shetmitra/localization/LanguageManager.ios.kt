package com.suyogshejal.shetmitra.localization

import platform.Foundation.NSLocale
import platform.Foundation.NSUserDefaults
import platform.Foundation.preferredLanguages

private const val KEY_LANGUAGE_TAG = "shetmitra_app_language_tag"
private const val APPLE_LANGUAGES_KEY = "AppleLanguages"

class IosLanguageStorage(
    private val defaults: NSUserDefaults = NSUserDefaults.standardUserDefaults,
) : LanguageStorage {
    override fun readLanguageTag(): String? = defaults.stringForKey(KEY_LANGUAGE_TAG)

    override fun writeLanguageTag(tag: String?) {
        if (tag == null) {
            defaults.removeObjectForKey(KEY_LANGUAGE_TAG)
        } else {
            defaults.setObject(tag, forKey = KEY_LANGUAGE_TAG)
        }
    }
}

private class IosPlatformLocaleHandler(
    private val defaults: NSUserDefaults = NSUserDefaults.standardUserDefaults,
) : PlatformLocaleHandler {
    override fun getSystemLanguageTag(): String {
        val preferred = NSLocale.preferredLanguages.firstOrNull() as? String
        return preferred ?: "en"
    }

    override fun applyLocale(language: AppLanguage) {
        if (language == AppLanguage.SYSTEM) {
            defaults.removeObjectForKey(APPLE_LANGUAGES_KEY)
        } else {
            val code = language.languageCode ?: "en"
            defaults.setObject(listOf(code), forKey = APPLE_LANGUAGES_KEY)
        }
    }
}

actual fun createPlatformLanguageManager(): LanguageManager {
    return LanguageManager(
        storage = IosLanguageStorage(),
        platformHandler = IosPlatformLocaleHandler(),
    )
}
