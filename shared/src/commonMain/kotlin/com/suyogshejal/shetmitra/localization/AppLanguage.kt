package com.suyogshejal.shetmitra.localization

/**
 * Supported in-app language selections for ShetkariMitra.
 *
 * [SYSTEM] follows the device/browser locale and falls back to [ENGLISH] when the
 * system language does not have a dedicated translation.
 */
enum class AppLanguage(
    val tag: String?,
    val languageCode: String?,
    val regionCode: String?,
) {
    SYSTEM(tag = null, languageCode = null, regionCode = null),
    ENGLISH(tag = "en", languageCode = "en", regionCode = "IN"),
    HINDI(tag = "hi", languageCode = "hi", regionCode = "IN"),
    MARATHI(tag = "mr", languageCode = "mr", regionCode = "IN");

    companion object {
        val DEFAULT: AppLanguage = ENGLISH

        /** Languages with explicit translations (excluding [SYSTEM]). */
        val supportedLanguages: List<AppLanguage> = listOf(ENGLISH, HINDI, MARATHI)

        fun fromTag(tag: String?): AppLanguage {
            if (tag.isNullOrBlank()) return SYSTEM
            val normalized = tag.trim().lowercase()
            return entries.firstOrNull { it.tag == normalized } ?: SYSTEM
        }

        /**
         * Resolves a raw BCP-47/system locale tag (e.g. "mr-IN", "hi_IN", "fr-FR")
         * to a supported [AppLanguage], falling back to [DEFAULT] ([ENGLISH]).
         */
        fun resolveSystemTag(systemTag: String?): AppLanguage {
            if (systemTag.isNullOrBlank()) return DEFAULT
            val primarySubtag = systemTag
                .trim()
                .lowercase()
                .substringBefore('-')
                .substringBefore('_')
            return supportedLanguages.firstOrNull { it.languageCode == primarySubtag } ?: DEFAULT
        }
    }
}
