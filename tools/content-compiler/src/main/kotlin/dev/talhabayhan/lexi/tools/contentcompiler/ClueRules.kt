package dev.talhabayhan.lexi.tools.contentcompiler

import dev.talhabayhan.lexi.core.domain.model.AnswerRules
import java.nio.file.Path

/**
 * Per-clue rules, the same for every clue language (`CONTENT.md` §1–§3, ADR 0029): not empty, at most
 * [CardRules.MAX_CLUE_LENGTH] characters, no answer leak ([ClueLeak]), no blocklisted term of that language, and an
 * example translation unless the clue language is the answers' language.
 */
object ClueRules {
    /** Language of the answers: ids without a prefix target English (ADR 0029). */
    const val TARGET_LANGUAGE = "en"

    /** The clue language kept in the card CSVs (`clue_tr`, `example_tr`); every other one lives in `clues/<lang>/`. */
    const val EMBEDDED_LANGUAGE = "tr"

    /** Card whose clue is the clue-language preview; every shipping language must have it (`clue-language-notes.md`). */
    const val SAMPLE_CARD_ID = "a1-kitchen"

    /** Lowercase BCP 47 code: `en`, `de`, `pt-br`. */
    val LANGUAGE_CODE = Regex("[a-z]{2,3}(-[a-z0-9]{2,8})*")

    val CLUE_COLUMNS = listOf("id", "clue", "example_translation")

    /**
     * Checks one clue; returns true when it has no error. [answer] is null when the card itself failed, so the leak
     * check is skipped. [clueField] and [exampleField] name the columns in messages.
     */
    @Suppress("LongParameterList")
    fun check(
        lang: String,
        clue: String,
        exampleTranslation: String,
        answer: String?,
        clueField: String,
        exampleField: String,
        file: Path,
        line: Int,
        blocklist: Blocklist,
        diagnostics: Diagnostics,
    ): Boolean {
        var ok = true
        fun error(message: String) {
            ok = false
            diagnostics.error(file, line, message)
        }
        when {
            clue.isEmpty() -> error("$clueField must not be empty")

            clue.length > CardRules.MAX_CLUE_LENGTH -> error(
                "$clueField is longer than ${CardRules.MAX_CLUE_LENGTH} characters (${clue.length})",
            )
        }
        if (answer != null && AnswerRules.isValid(answer) && clue.isNotEmpty()) {
            ClueLeak.check(lang, clue, answer, clueField).forEach {
                if (it.isError) error(it.message) else diagnostics.warning(file, line, it.message)
            }
        }
        when {
            lang != TARGET_LANGUAGE && exampleTranslation.isEmpty() -> error("$exampleField must not be empty")

            lang == TARGET_LANGUAGE && exampleTranslation.isNotEmpty() ->
                error("$exampleField must be empty: the clue is in the answers' language (no translation line)")
        }
        val clean = blocklist.check(
            lang,
            listOf(clueField to clue, exampleField to exampleTranslation),
            file,
            line,
            diagnostics,
        )
        return ok && clean
    }
}
