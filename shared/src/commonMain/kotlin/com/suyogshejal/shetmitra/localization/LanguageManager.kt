package com.suyogshejal.shetmitra.localization

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Persists the user's selected [AppLanguage] tag across app restarts.
 */
interface LanguageStorage {
    fun readLanguageTag(): String?
    fun writeLanguageTag(tag: String?)
}

/**
 * In-memory [LanguageStorage] for previews and unit tests.
 */
class InMemoryLanguageStorage(initialTag: String? = null) : LanguageStorage {
    private var savedTag: String? = initialTag

    override fun readLanguageTag(): String? = savedTag

    override fun writeLanguageTag(tag: String?) {
        savedTag = tag
    }
}

/**
 * Platform bridge for reading the system locale and applying an in-app locale override.
 */
interface PlatformLocaleHandler {
    fun getSystemLanguageTag(): String
    fun applyLocale(language: AppLanguage)
}

/**
 * Coordinates the active [AppLanguage], persistence, and platform locale synchronization
 * without global mutable state.
 */
class LanguageManager(
    private val storage: LanguageStorage,
    private val platformHandler: PlatformLocaleHandler,
) {
    private val _selectedLanguage = MutableStateFlow(
        AppLanguage.fromTag(storage.readLanguageTag())
    )
    val selectedLanguage: StateFlow<AppLanguage> = _selectedLanguage.asStateFlow()

    init {
        val initial = _selectedLanguage.value
        if (initial != AppLanguage.SYSTEM) {
            platformHandler.applyLocale(initial)
        }
    }

    fun selectLanguage(language: AppLanguage) {
        if (_selectedLanguage.value == language) return
        storage.writeLanguageTag(language.tag)
        platformHandler.applyLocale(language)
        _selectedLanguage.value = language
    }

    /**
     * Resolves the concrete [AppLanguage] (never [AppLanguage.SYSTEM]) used for formatting
     * and display when [AppLanguage.SYSTEM] is selected.
     */
    fun resolveEffectiveLanguage(selected: AppLanguage = _selectedLanguage.value): AppLanguage {
        return if (selected == AppLanguage.SYSTEM) {
            AppLanguage.resolveSystemTag(platformHandler.getSystemLanguageTag())
        } else {
            selected
        }
    }
}

expect fun createPlatformLanguageManager(): LanguageManager
