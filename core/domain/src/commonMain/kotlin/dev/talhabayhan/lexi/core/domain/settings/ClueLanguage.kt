package dev.talhabayhan.lexi.core.domain.settings

import kotlinx.serialization.Serializable
import kotlin.jvm.JvmInline

/**
 * Language of clues and example translations (ADR 0029): a lowercase ISO 639 code such as `tr` or `en`. Which
 * languages exist comes from the content (`clue_language` in content.db), never from code, so a new language needs
 * content only. [TR] and [EN] are named for the migration of old installs and for the answer language; no code may
 * branch on "is Turkish".
 */
@Serializable
@JvmInline
public value class ClueLanguage(public val code: String) {
    init {
        require(CODE.matches(code)) { "clue language '$code' must be a lowercase ISO 639 code" }
    }

    public companion object {
        private val CODE = Regex("[a-z]{2,3}")

        /** The only clue language before 1.2: what existing installs and old saved games used. */
        public val TR: ClueLanguage = ClueLanguage("tr")

        /** English; also the answer (target) language of every card today. */
        public val EN: ClueLanguage = ClueLanguage("en")

        /** The language of [code], or null when it is not a valid code. */
        public fun ofCodeOrNull(code: String?): ClueLanguage? = code?.takeIf { CODE.matches(it) }?.let(::ClueLanguage)

        /**
         * The language part of a BCP 47 / POSIX locale tag (`tr-TR`, `en_US`, `pt-BR`), or null when it has none (or
         * is `und`, "undetermined").
         */
        public fun ofLocaleTagOrNull(tag: String): ClueLanguage? =
            ofCodeOrNull(tag.substringBefore('-').substringBefore('_').lowercase().takeIf { it != UNDETERMINED })

        private const val UNDETERMINED = "und"
    }
}

/**
 * The stored clue language is not offered by this build's content: release builds never fall back to another
 * language silently (ADR 0029). Until Phase 2C callers treat it like any read failure; from 2C the app asks the player
 * to choose again (the clue-language sheet over Home) and, if the sheet is closed without a choice, stores
 * [resolveClueLanguage]'s pick.
 */
public class ClueLanguageUnavailableException(
    public val language: ClueLanguage,
    public val available: List<ClueLanguage>,
) : IllegalStateException(
    "clue language '${language.code}' is not available (available: ${available.joinToString { it.code }})",
)

/**
 * The clue language to use (ADR 0029, owner decision 1 of `docs/plans/PHASE2-PLAN.md` 2B): [stored] when [available];
 * otherwise the relevant-language rule: the device language ([deviceLanguageTag], e.g. `tr-TR`) if available, else
 * the [target] (answer) language if available, else the first available one. Null only when nothing is available.
 * Pure: the caller stores the result when it should stick.
 */
public fun resolveClueLanguage(
    stored: ClueLanguage?,
    available: List<ClueLanguage>,
    deviceLanguageTag: String,
    target: ClueLanguage,
): ClueLanguage? {
    if (stored != null && stored in available) return stored
    val device = ClueLanguage.ofLocaleTagOrNull(deviceLanguageTag)
    return listOfNotNull(device, target).firstOrNull { it in available } ?: available.firstOrNull()
}

/**
 * The clue languages onboarding offers as cards (`docs/design/clue-language-notes.md` §0): the device language
 * ([deviceLanguageTag]) if it is in [available], then the [target] (answer) language if it is; duplicates collapse.
 * Empty when neither is available (the picker then lists everything behind "choose another").
 */
public fun relevantClueLanguages(
    available: List<ClueLanguage>,
    deviceLanguageTag: String,
    target: ClueLanguage,
): List<ClueLanguage> = listOfNotNull(ClueLanguage.ofLocaleTagOrNull(deviceLanguageTag), target)
    .filter { it in available }
    .distinct()

/**
 * The order of the clue language sheet: the device language, the [target] language, then the rest alphabetically by
 * endonym ([LanguageNames.endonymOrCode]); only languages in [available], each once.
 */
public fun clueLanguageSheetOrder(
    available: List<ClueLanguage>,
    deviceLanguageTag: String,
    target: ClueLanguage,
): List<ClueLanguage> {
    val first = relevantClueLanguages(available, deviceLanguageTag, target)
    val rest = available.distinct().filter { it !in first }.sortedBy { LanguageNames.endonymOrCode(it).lowercase() }
    return first + rest
}
