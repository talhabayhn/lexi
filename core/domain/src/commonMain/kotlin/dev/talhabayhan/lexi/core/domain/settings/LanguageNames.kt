package dev.talhabayhan.lexi.core.domain.settings

/**
 * Endonyms of clue languages: each language's name in itself ("Türkçe", "English"). Proper names, not translations,
 * so they live here and not in string resources (owner decision 2 of `docs/plans/PHASE2-PLAN.md` 2B). The name in the
 * UI language ("İngilizce", "Turkish") is a Compose string resource `language_name_<code>` in the UI layer; a code
 * without that resource shows the endonym only. Which languages are offered comes from the content
 * (`ClueLanguageRepository.available`), never from this table: a missing entry falls back to the code.
 */
public object LanguageNames {
    private val endonyms: Map<String, String> = mapOf(
        "ar" to "العربية",
        "de" to "Deutsch",
        "en" to "English",
        "es" to "Español",
        "fa" to "فارسی",
        "fr" to "Français",
        "hi" to "हिन्दी",
        "id" to "Bahasa Indonesia",
        "it" to "Italiano",
        "ja" to "日本語",
        "ko" to "한국어",
        "nl" to "Nederlands",
        "pl" to "Polski",
        "pt" to "Português",
        "ru" to "Русский",
        "tr" to "Türkçe",
        "uk" to "Українська",
        "vi" to "Tiếng Việt",
        "zh" to "中文",
    )

    /** The codes this table knows, sorted. */
    public val codes: Set<String> get() = endonyms.keys

    /** The endonym of [language], or null when the table has none. */
    public fun endonym(language: ClueLanguage): String? = endonyms[language.code]

    /** The endonym of [language], or its code in capitals ("DA") when the table has none, so a new language shows. */
    public fun endonymOrCode(language: ClueLanguage): String = endonym(language) ?: language.code.uppercase()
}
