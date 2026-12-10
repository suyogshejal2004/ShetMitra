package com.suyogshejal.shetmitra.localization

import android.content.Context
import android.content.SharedPreferences
import java.util.Locale

private const val PREFS_NAME = "shetmitra_localization_prefs"
private const val KEY_LANGUAGE_TAG = "app_language_tag"

class AndroidLanguageStorage(context: Context) : LanguageStorage {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun readLanguageTag(): String? = prefs.getString(KEY_LANGUAGE_TAG, null)

    override fun writeLanguageTag(tag: String?) {
        prefs.edit().apply {
            if (tag == null) remove(KEY_LANGUAGE_TAG) else putString(KEY_LANGUAGE_TAG, tag)
        }.apply()
    }
}

private class AndroidPlatformLocaleHandler(
    private val systemDefaultLocale: Locale = Locale.getDefault(),
) : PlatformLocaleHandler {
    override fun getSystemLanguageTag(): String = systemDefaultLocale.toLanguageTag()

    override fun applyLocale(language: AppLanguage) {
        val targetLocale = if (language == AppLanguage.SYSTEM) {
            systemDefaultLocale
        } else {
            Locale.Builder()
                .setLanguage(language.languageCode ?: "en")
                .apply { language.regionCode?.let { setRegion(it) } }
                .build()
        }
        Locale.setDefault(targetLocale)
    }
}

fun createAndroidLanguageManager(context: Context): LanguageManager {
    return LanguageManager(
        storage = AndroidLanguageStorage(context),
        platformHandler = AndroidPlatformLocaleHandler(),
    )
}

actual fun createPlatformLanguageManager(): LanguageManager {
    return LanguageManager(
        storage = InMemoryLanguageStorage(),
        platformHandler = AndroidPlatformLocaleHandler(),
    )
}
