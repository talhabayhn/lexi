package dev.talhabayhan.lexi.core.domain.text

import dev.talhabayhan.lexi.core.domain.settings.ClueLanguage

/**
 * Case and letter folding for the notebook search: text and needle are folded the same way, so a match ignores what a
 * player cannot easily type. The rule depends on the clue language the text is in (ADR 0029): languages with a dotted
 * and a dotless i ([DOTTED_I_LANGUAGES]) fold İ, I and ı to a plain i, so "İstanbul" is found by "istanbul"; every
 * other language only lowercases, where I and i are one letter and ı is a different one.
 */
public object SearchFolding {
    /** Clue languages whose alphabet has both a dotted and a dotless i (Turkish, Azerbaijani). */
    private val DOTTED_I_LANGUAGES: Set<String> = setOf("tr", "az")

    public fun fold(text: String, language: ClueLanguage): String = if (language.code in DOTTED_I_LANGUAGES) {
        text.replace('İ', 'i').replace('I', 'i').replace('ı', 'i').lowercase()
    } else {
        text.lowercase()
    }
}
