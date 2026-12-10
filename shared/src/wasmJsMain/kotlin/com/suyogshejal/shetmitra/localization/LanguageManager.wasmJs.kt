package com.suyogshejal.shetmitra.localization

private const val KEY_LANGUAGE_TAG = "shetmitra_app_language_tag"

class WasmLanguageStorage : LanguageStorage {
    private val fallback = InMemoryLanguageStorage()

    override fun readLanguageTag(): String? = fallback.readLanguageTag()

    override fun writeLanguageTag(tag: String?) {
        fallback.writeLanguageTag(tag)
    }
}

private class WasmPlatformLocaleHandler : PlatformLocaleHandler {
    override fun getSystemLanguageTag(): String = "en"

    override fun applyLocale(language: AppLanguage) {
        // WasmJs target uses Compose Resources environment directly.
    }
}

actual fun createPlatformLanguageManager(): LanguageManager {
    return LanguageManager(
        storage = WasmLanguageStorage(),
        platformHandler = WasmPlatformLocaleHandler(),
    )
}
