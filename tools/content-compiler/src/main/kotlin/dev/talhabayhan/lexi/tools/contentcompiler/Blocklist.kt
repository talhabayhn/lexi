package dev.talhabayhan.lexi.tools.contentcompiler

import java.nio.file.Path

/**
 * Profanity/blocklist from `content/blocklist.txt`, one `[<lang>]` section per language, whole-word matching. Terms
 * of the answers' language ([ClueRules.TARGET_LANGUAGE]) are checked in `answer` and `example_en` and in clues of that
 * language, case- and diacritic-insensitive. Terms of any other language are checked in its clues and example
 * translations with that language's case folding and diacritics kept (`sik` must not flag `sık` or `şık`).
 * `#` starts a comment.
 */
class Blocklist(private val terms: Map<String, List<String>>) {

    /** Checks the card's own target-language columns; returns false when a term was found. */
    fun checkCard(row: CsvRow, diagnostics: Diagnostics): Boolean = check(
        ClueRules.TARGET_LANGUAGE,
        CARD_COLUMNS.map { it to row[it] },
        row.file,
        row.line,
        diagnostics,
    )

    /** Checks [fields] (column name → text) against the terms of [lang]; returns false when a term was found. */
    fun check(
        lang: String,
        fields: List<Pair<String, String>>,
        file: Path,
        line: Int,
        diagnostics: Diagnostics,
    ): Boolean {
        var clean = true
        val langTerms = terms[lang].orEmpty()
        for ((column, text) in fields) {
            langTerms.filter { matches(lang, text, it) }.forEach { term ->
                clean = false
                diagnostics.error(file, line, "blocklisted term '$term' in $column")
            }
        }
        return clean
    }

    private fun matches(lang: String, text: String, term: String): Boolean = if (lang == ClueRules.TARGET_LANGUAGE) {
        TextMatch.containsWords(text, term)
    } else {
        TextMatch.containsLocalWords(text, term, lang)
    }

    companion object {
        private val CARD_COLUMNS = listOf("answer", "example_en")
        private val SECTION = Regex("\\[(.+)]")

        val EMPTY = Blocklist(emptyMap())

        fun load(file: Path, diagnostics: Diagnostics): Blocklist {
            val text = CsvFiles.readUtf8(file, diagnostics) ?: return EMPTY
            val terms = linkedMapOf<String, MutableList<String>>()
            var section: MutableList<String>? = null
            text.lines().forEachIndexed { index, raw ->
                val line = raw.substringBefore('#').trim()
                val header = SECTION.matchEntire(line)?.groupValues?.get(1)
                when {
                    line.isEmpty() -> Unit

                    header != null -> if (ClueRules.LANGUAGE_CODE.matches(header)) {
                        section = terms.getOrPut(header) { mutableListOf() }
                    } else {
                        section = mutableListOf() // terms of a bad section are dropped, reported once here
                        diagnostics.error(file, index + 1, "section [$header] is not a lowercase language code")
                    }

                    section == null -> diagnostics.error(file, index + 1, "term before a [<lang>] section, e.g. [en]")

                    else -> section?.add(line)
                }
            }
            return Blocklist(terms)
        }
    }
}
