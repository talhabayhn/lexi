package dev.talhabayhan.lexi.core.domain.reminder

import dev.talhabayhan.lexi.core.domain.model.Card
import dev.talhabayhan.lexi.core.domain.model.CardId
import dev.talhabayhan.lexi.core.domain.random.SeededRandom

/**
 * Chooses the words that the next reminders teach ("kitchen — mutfak"). Pure and deterministic: the same ids and seed
 * give the same words on every device. Due notebook words come first, then the other answered words; no word appears
 * twice. OS notifications have fixed text, so [RescheduleReminders] picks one word per reminder of the coming week.
 */
public object ReminderWordPicker {
    /** Reminders that show a word are scheduled for today .. today + 6. */
    public const val WINDOW_DAYS: Int = 7

    /**
     * Longest meaning shown in a notification (the content's longest clue, `CardRules.MAX_CLUE_LENGTH`); longer ones
     * are cut after a whole word and end with an ellipsis.
     */
    public const val MAX_MEANING_CHARS: Int = 60

    /** Extra candidates drawn so skipped (sensitive, removed) cards can be replaced. */
    public const val SPARE_CANDIDATES: Int = 8

    /** Content tags that keep a card out of notifications, which show on the lock screen. */
    public val EXCLUDED_TAGS: Set<String> = setOf("sensitive", "mature")

    private const val ELLIPSIS = "…"

    /** Up to [count] distinct ids: [due] (shuffled) first, then [answered] without the due ones (shuffled). */
    public fun pick(due: Collection<CardId>, answered: Collection<CardId>, count: Int, seed: Long): List<CardId> {
        if (count <= 0) return emptyList()
        val rng = SeededRandom(seed)
        val dueSorted = due.distinct().sortedBy { it.value }
        val dueSet = dueSorted.toSet()
        val rest = answered.distinct().filter { it !in dueSet }.sortedBy { it.value }
        return (rng.derive("due").shuffled(dueSorted) + rng.derive("answered").shuffled(rest)).take(count)
    }

    /** A card may appear in a notification: no excluded tag, a real answer and clue. */
    public fun isShowable(card: Card): Boolean =
        card.tags.none { it in EXCLUDED_TAGS } && card.answer.isNotBlank() && card.clue.isNotBlank()

    /** The English answer as written in the notification: "KITCHEN" ⇒ "kitchen". */
    public fun displayWord(answer: String): String = answer.trim().lowercase()

    /**
     * The clue in the clue language, trimmed and cut to [MAX_MEANING_CHARS] with the ellipsis: after the last whole
     * word that fits, or mid-word when that would keep less than half.
     */
    public fun displayMeaning(clue: String): String {
        val text = clue.trim()
        if (text.length <= MAX_MEANING_CHARS) return text
        val cut = text.take(MAX_MEANING_CHARS - ELLIPSIS.length + 1)
        val space = cut.lastIndexOf(' ')
        val kept = if (space >= MAX_MEANING_CHARS / 2) cut.take(space) else cut.dropLast(1)
        return kept.trimEnd().trimEnd(',', ';', ':', '—', '-').trimEnd() + ELLIPSIS
    }
}
