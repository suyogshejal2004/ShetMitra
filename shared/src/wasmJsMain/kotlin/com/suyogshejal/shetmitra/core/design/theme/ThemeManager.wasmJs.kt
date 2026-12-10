package com.suyogshejal.shetmitra.core.design.theme

class WasmThemeStorage : ThemeStorage {
    private val fallback = InMemoryThemeStorage()

    override fun readThemeId(): String? = fallback.readThemeId()
    override fun writeThemeId(id: String) = fallback.writeThemeId(id)
    override fun readAppearanceMode(): String? = fallback.readAppearanceMode()
    override fun writeAppearanceMode(mode: String) = fallback.writeAppearanceMode(mode)
}

actual fun createPlatformThemeManager(): ThemeManager =
    ThemeManager(storage = WasmThemeStorage())
