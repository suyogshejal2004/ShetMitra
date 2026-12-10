package com.suyogshejal.shetmitra.localization

import java.util.Locale
import java.util.prefs.Preferences

private const val KEY_LANGUAGE_TAG = "app_language_tag"

class JvmLanguageStorage : LanguageStorage {
    private val prefs: Preferences =
        Preferences.userRoot().node("com.suyogshejal.shetmitra.localization")

    override fun readLanguageTag(): String? = prefs.get(KEY_LANGUAGE_TAG, null)

    override fun writeLanguageTag(tag: String?) {
        if (tag == null) prefs.remove(KEY_LANGUAGE_TAG) else prefs.put(KEY_LANGUAGE_TAG, tag)
    }
}

private class JvmPlatformLocaleHandler(
    private val systemDefaultLocale: Locale = Locale.getDefault(),
) : PlatformLocaleHandler {
    override fun getSystemLanguageTag(): String = systemDefaultLocale.toLanguageTag()

    override fun applyLocale(language: AppLanguage) {
        val target = if (language == AppLanguage.SYSTEM) {
            systemDefaultLocale
        } else {
            Locale.Builder()
                .setLanguage(language.languageCode ?: "en")
                .apply { language.regionCode?.let { setRegion(it) } }
                .build()
        }
        Locale.setDefault(target)
    }
}

actual fun createPlatformLanguageManager(): LanguageManager {
    return LanguageManager(
        storage = JvmLanguageStorage(),
        platformHandler = JvmPlatformLocaleHandler(),
    )
}
