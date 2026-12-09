package dev.talhabayhan.lexi.core.domain.model

/** The language every table falls back to when a text has no row for the requested language (ADR 0029). */
private const val FALLBACK_LANGUAGE = "en"

/**
 * The text for [language] (an ISO 639 code, e.g. the UI language) from a per-language table: the row for [language],
 * else the English row, else the first row; empty when there is none. A blank text counts as missing. Content names
 * (categories, exam packs) live in such tables, so a new language needs content only (`docs/plans/PHASE2-PLAN.md`).
 */
public fun Map<String, String>.forLanguage(language: String): String =
    this[language]?.takeIf { it.isNotBlank() }
        ?: this[FALLBACK_LANGUAGE]?.takeIf { it.isNotBlank() }
        ?: values.firstOrNull { it.isNotBlank() }
        ?: ""
