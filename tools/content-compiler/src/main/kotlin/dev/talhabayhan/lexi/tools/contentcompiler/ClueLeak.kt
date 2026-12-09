package dev.talhabayhan.lexi.tools.contentcompiler

import dev.talhabayhan.lexi.core.domain.model.AnswerRules

/**
 * Answer-leak check of a clue (`CONTENT.md` §3, ADR 0029). A clue in another language than the answers gets the word
 * check: the answer at the start of a clue word, or as whole word(s) for answers under
 * [CardRules.CLUE_WORD_START_MIN_LETTERS] letters. A clue in the answers' own language ([ClueRules.TARGET_LANGUAGE])
 * gets [EnglishFamily] instead: inflected and derived forms, each content word of a multi-word answer (phrasal verbs,
 * idioms), and the answer inside a clue compound.
 */
object ClueLeak {
    data class Finding(val isError: Boolean, val message: String)

    fun check(lang: String, clue: String, answer: String, field: String): List<Finding> {
        val leak = Finding(true, "$field contains the answer '$answer'")
        if (lang != ClueRules.TARGET_LANGUAGE) {
            val wordLeak = if (AnswerRules.letterCount(answer) >= CardRules.CLUE_WORD_START_MIN_LETTERS) {
                TextMatch.containsWordStart(clue, answer)
            } else {
                TextMatch.containsWords(clue, answer)
            }
            return if (wordLeak) listOf(leak) else emptyList()
        }
        // English: word starts are not a leak by themselves (PLAN/plane, SING/single); the family check decides.
        val findings = EnglishFamily.check(clue, answer, field)
        val wholeAnswer = findings.none { it.isError } && TextMatch.containsWords(clue, answer)
        return if (wholeAnswer) listOf(leak) + findings else findings
    }
}

/**
 * English word-family leak check, deliberately small and rule-based (no dictionary data): two words are one family
 * when their [forms] meet. Forms strip one plural (`-s`, `-es`, `-ies`) and one suffix (`-ing`, `-ed`, `-er`, `-est`,
 * `-ly`, `-ness`, `-ment`, `-ion`), restoring a dropped `e`, a doubled consonant and `y`→`i`. Function words in the
 * clue are never a leak (`the` in a THING clue), and [OWN_WORDS] are words in their own right that only look derived
 * (`better` is not BET + `-er`). Irregular forms (`taught`) are not caught; the QA pipeline's blind solver covers them.
 */
internal object EnglishFamily {
    /** Answer words skipped in multi-word answers (`GIVE UP` checks `give` only). */
    private val PARTICLES = setOf(
        "a", "an", "the", "of", "to", "in", "on", "at", "by", "for", "with", "from", "as", "and", "or", "up", "down",
        "out", "off", "over", "away", "back", "about", "around", "through", "along", "across", "into", "onto",
        "after", "upon", "one", "oneself", "someone", "something", "it", "be", "is",
    )

    /** Clue words that never count as a leak: particles plus common function words. */
    private val FUNCTION_WORDS = PARTICLES + setOf(
        "but", "not", "are", "was", "were", "has", "had", "have", "can", "will", "his", "her", "its", "our", "you",
        "your", "who", "what", "that", "this", "these", "those", "when", "where", "which", "there", "than", "then",
        "some", "any", "all", "each", "very", "too", "more", "most",
    )

    /** Words that look like a suffix form of a shorter word but are not (checked as whole words only). */
    private val OWN_WORDS = setOf(
        "better", "bitter", "butter", "matter", "manner", "letter", "summer", "dinner", "hammer", "banner", "early",
        "station", "question", "news", "england", "partner", "handsome", "planet", "flower", "shower", "forest",
        "corner", "number", "water", "paper", "finger", "ginger", "hunger", "sister", "carpet", "offer", "order",
        "power", "tower", "mother", "father", "brother", "other", "ever", "never", "under", "belly", "lion", "onion",
    )
    private val SUFFIXES = listOf("ness", "ment", "ion", "ing", "est", "ed", "er", "ly")
    private const val VOWELS = "aeiou"
    private const val MIN_FORM = 3
    private const val MIN_COMPOUND_PART = 4
    private const val MIN_COMPOUND_REST = 3
    private val NON_LETTERS = Regex("[^\\p{L}]+")

    fun check(clue: String, answer: String, field: String): List<ClueLeak.Finding> {
        val words = TextMatch.normalize(answer).split(' ').filter { it.isNotEmpty() }
        val parts = words.filter { it !in PARTICLES }.ifEmpty { words }
        val tokens = TextMatch.normalize(clue).split(NON_LETTERS)
            .filter { it.isNotEmpty() && it !in FUNCTION_WORDS }
            .distinct()
        val findings = mutableListOf<ClueLeak.Finding>()
        for (part in parts) {
            for (token in tokens) {
                when {
                    sameFamily(part, token) -> findings += ClueLeak.Finding(
                        true,
                        "$field contains '$token', a form of '$part' in the answer '$answer'",
                    )

                    containsCompoundPart(token, part) -> findings += ClueLeak.Finding(
                        true,
                        "$field contains '$token', a compound with '$part' from the answer '$answer'",
                    )

                    words.size == 1 && containsCompoundPart(part, token) ->
                        findings += ClueLeak.Finding(
                            false,
                            "$field contains '$token', a part of the compound answer '$answer'",
                        )
                }
            }
        }
        return findings
    }

    fun sameFamily(a: String, b: String): Boolean = a == b || forms(a).any { it in forms(b) }

    /** [word] contains [part] at its start or end with at least [MIN_COMPOUND_REST] letters left (`bookshelf`/`book`). */
    private fun containsCompoundPart(word: String, part: String): Boolean {
        if (part.length < MIN_COMPOUND_PART || isOwnWord(word)) return false
        return forms(word).plus(word).any { form ->
            form.length - part.length >= MIN_COMPOUND_REST && (form.startsWith(part) || form.endsWith(part))
        }
    }

    private fun isOwnWord(word: String): Boolean = word in OWN_WORDS || plurals(word).any { it in OWN_WORDS }

    fun forms(word: String): Set<String> {
        if (isOwnWord(word)) return setOf(word) + plurals(word).filter { it in OWN_WORDS }
        val bases = mutableSetOf(word)
        bases += plurals(word)
        val out = bases.toMutableSet()
        bases.forEach { out += suffixForms(it) }
        return out.filter { it.length >= MIN_FORM }.toSet()
    }

    /**
     * Base words of [word] with one suffix stripped. The stem keeps at least three letters, except that a two-letter
     * consonant-final stem may take back its `e` (`used` → `use`, never `thing` → `th`). A three-letter
     * consonant-vowel-consonant stem before a vowel suffix only takes back its `e` (`cared` → `care`, not `car`):
     * the bare stem would have doubled its consonant (`carred`).
     */
    private fun suffixForms(word: String): Set<String> {
        val out = mutableSetOf<String>()
        for (suffix in SUFFIXES) {
            if (!word.endsWith(suffix)) continue
            val stem = word.dropLast(suffix.length)
            val vowelSuffix = suffix.first() in VOWELS
            if (stem.length == 2 && vowelSuffix && stem.last() !in VOWELS) out += stem + "e"
            if (stem.length < MIN_FORM) continue
            val cvc = stem.length == MIN_FORM && stem[0] !in VOWELS && stem[1] in VOWELS && stem[2] !in "aeiouwxy"
            if (!(vowelSuffix && cvc)) out += stem
            if (vowelSuffix) out += stem + "e"
            if (stem.last() == stem[stem.length - 2] && stem.last() !in VOWELS) out += stem.dropLast(1)
            if (stem.endsWith('i')) out += stem.dropLast(1) + "y"
        }
        return out
    }

    /** Singular candidates: `cities` → `city`, `boxes` → `box`, `shoes` → `shoe`, `cares` → `care`, `buses` → `bus`. */
    private fun plurals(word: String): List<String> = when {
        word.length > 4 && word.endsWith("ies") -> listOf(word.dropLast(3) + "y")

        word.length > 3 && word.endsWith("es") ->
            if (listOf("sh", "ch", "x", "z", "s", "o").any { word.dropLast(2).endsWith(it) }) {
                listOf(word.dropLast(2), word.dropLast(1))
            } else {
                listOf(word.dropLast(1))
            }

        word.length > 3 && word.endsWith('s') && listOf("ss", "us", "is").none { word.endsWith(it) } ->
            listOf(word.dropLast(1))

        else -> emptyList()
    }
}
