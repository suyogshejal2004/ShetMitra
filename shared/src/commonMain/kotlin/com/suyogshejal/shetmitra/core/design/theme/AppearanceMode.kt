package com.suyogshejal.shetmitra.core.design.theme

/**
 * Supported user appearance modes, independent of the selected color theme.
 */
enum class AppearanceMode(val tag: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        val DEFAULT: AppearanceMode = SYSTEM

        fun fromTag(tag: String?): AppearanceMode {
            if (tag.isNullOrBlank()) return DEFAULT
            val normalized = tag.trim().lowercase()
            return entries.firstOrNull { it.tag == normalized } ?: DEFAULT
        }
    }
}
