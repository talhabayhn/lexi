package dev.talhabayhan.lexi.tools.contentcompiler

import java.text.Normalizer
import java.util.Locale

/**
 * Word matching for answers, clues and blocklist terms (`CONTENT.md` §3): [normalize] is case- and
 * diacritic-insensitive (answer leaks, English terms); [normalizeLocal] keeps diacritics because they change the
 * meaning in other languages (Turkish `sık`/`şık`/`sik` are different words).
 */
object TextMatch {
    private val MARKS = Regex("\\p{Mn}+")
    private val SPACES = Regex("\\s+")

    /** Lowercase, strip diacritics (`ş`→`s`, `İ`/`ı`→`i`, `é`→`e`), collapse whitespace. */
    fun normalize(text: String): String = Normalizer.normalize(text.lowercase(Locale.ROOT), Normalizer.Form.NFD)
        .replace(MARKS, "")
        .replace('ı', 'i')
        .replace(SPACES, " ")

    /** Case folding of language [lang] (Turkish: `İ`→`i`, `I`→`ı`), diacritics kept, whitespace collapsed. */
    fun normalizeLocal(text: String, lang: String): String =
        Normalizer.normalize(text, Normalizer.Form.NFC).lowercase(Locale.forLanguageTag(lang)).replace(SPACES, " ")

    /** [phrase] occurs in [text] as whole word(s). */
    fun containsWords(text: String, phrase: String): Boolean =
        pattern(phrase, wholeWord = true).containsMatchIn(normalize(text))

    /** Like [containsWords], but with [normalizeLocal] (blocklist terms of a clue language other than English). */
    fun containsLocalWords(text: String, phrase: String, lang: String): Boolean {
        val fold = { value: String -> normalizeLocal(value, lang) }
        return pattern(phrase, wholeWord = true, fold = fold).containsMatchIn(fold(text))
    }

    /** [phrase] occurs in [text] at the start of a word (`zebra` matches `zebralar`). */
    fun containsWordStart(text: String, phrase: String): Boolean =
        pattern(phrase, wholeWord = false).containsMatchIn(normalize(text))

    private fun pattern(phrase: String, wholeWord: Boolean, fold: (String) -> String = ::normalize): Regex {
        val words = fold(phrase).trim().split(' ').joinToString("\\s+") { Regex.escape(it) }
        val end = if (wholeWord) "(?![\\p{L}\\p{N}])" else ""
        return Regex("(?<![\\p{L}\\p{N}])$words$end")
    }
}
