package com.suyogshejal.shetmitra.localization

import kotlin.test.Test
import kotlin.test.assertEquals

private class FakePlatformLocaleHandler(
    var systemTag: String = "en-US",
) : PlatformLocaleHandler {
    val appliedLanguages = mutableListOf<AppLanguage>()

    override fun getSystemLanguageTag(): String = systemTag

    override fun applyLocale(language: AppLanguage) {
        appliedLanguages.add(language)
    }
}

class LocalizationTest {
    @Test
    fun switchesLanguagesAndPersistsAcrossRestart() {
        val storage = InMemoryLanguageStorage()
        val handler = FakePlatformLocaleHandler(systemTag = "en-US")
        val manager = LanguageManager(storage, handler)

        assertEquals(AppLanguage.SYSTEM, manager.selectedLanguage.value)
        assertEquals(AppLanguage.ENGLISH, manager.resolveEffectiveLanguage())

        manager.selectLanguage(AppLanguage.MARATHI)
        assertEquals(AppLanguage.MARATHI, manager.selectedLanguage.value)
        assertEquals("mr", storage.readLanguageTag())
        assertEquals(AppLanguage.MARATHI, manager.resolveEffectiveLanguage())

        manager.selectLanguage(AppLanguage.HINDI)
        assertEquals(AppLanguage.HINDI, manager.selectedLanguage.value)
        assertEquals("hi", storage.readLanguageTag())

        // Simulate app restart with same persisted storage
        val restartedHandler = FakePlatformLocaleHandler(systemTag = "en-US")
        val restartedManager = LanguageManager(storage, restartedHandler)
        assertEquals(AppLanguage.HINDI, restartedManager.selectedLanguage.value)
        assertEquals(AppLanguage.HINDI, restartedManager.resolveEffectiveLanguage())
        assertEquals(listOf(AppLanguage.HINDI), restartedHandler.appliedLanguages)
    }

    @Test
    fun systemDefaultFollowsDeviceAndFallsBackToEnglishForUnsupportedLocale() {
        val storage = InMemoryLanguageStorage()
        val handler = FakePlatformLocaleHandler(systemTag = "mr-IN")
        val manager = LanguageManager(storage, handler)

        assertEquals(AppLanguage.SYSTEM, manager.selectedLanguage.value)
        assertEquals(AppLanguage.MARATHI, manager.resolveEffectiveLanguage())

        handler.systemTag = "hi_IN"
        assertEquals(AppLanguage.HINDI, manager.resolveEffectiveLanguage())

        handler.systemTag = "fr-FR"
        assertEquals(AppLanguage.ENGLISH, manager.resolveEffectiveLanguage())
    }

    @Test
    fun unknownPersistedTagFallsBackToSystem() {
        assertEquals(AppLanguage.SYSTEM, AppLanguage.fromTag(null))
        assertEquals(AppLanguage.SYSTEM, AppLanguage.fromTag(""))
        assertEquals(AppLanguage.SYSTEM, AppLanguage.fromTag("xx-unknown"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromTag("EN"))
        assertEquals(AppLanguage.HINDI, AppLanguage.fromTag("hi"))
        assertEquals(AppLanguage.MARATHI, AppLanguage.fromTag("mr"))
    }
}
