package com.suyogshejal.shetmitra.localization

import kotlinx.browser.window

private const val KEY_LANGUAGE_TAG = "shetmitra_app_language_tag"

class JsLanguageStorage : LanguageStorage {
    override fun readLanguageTag(): String? = runCatching {
        window.localStorage.getItem(KEY_LANGUAGE_TAG)
    }.getOrNull()

    override fun writeLanguageTag(tag: String?) {
        runCatching {
            if (tag == null) {
                window.localStorage.removeItem(KEY_LANGUAGE_TAG)
            } else {
                window.localStorage.setItem(KEY_LANGUAGE_TAG, tag)
            }
        }
    }
}

private class JsPlatformLocaleHandler : PlatformLocaleHandler {
    override fun getSystemLanguageTag(): String = runCatching {
        window.navigator.language
    }.getOrDefault("en")

    override fun applyLocale(language: AppLanguage) {
        runCatching {
            val lang = language.languageCode ?: AppLanguage.resolveSystemTag(getSystemLanguageTag()).languageCode ?: "en"
            window.document.documentElement?.setAttribute("lang", lang)
        }
    }
}

actual fun createPlatformLanguageManager(): LanguageManager {
    return LanguageManager(
        storage = JsLanguageStorage(),
        platformHandler = JsPlatformLocaleHandler(),
    )
}
