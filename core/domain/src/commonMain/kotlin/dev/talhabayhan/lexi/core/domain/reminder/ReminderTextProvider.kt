package dev.talhabayhan.lexi.core.domain.reminder

import dev.talhabayhan.lexi.core.domain.settings.ClueLanguage

/** Title and body of a reminder. */
public data class ReminderText(val title: String, val body: String)

/**
 * Resolves `<variant.key>_title` / `_body` (`docs/copy/COPY.md` §1), filling `{n}` with [count]. The copy is in the
 * clue language the player learns with (ADR 0029); a null or unsupported `language` gets the English copy. Implemented
 * in the app layer (Compose resource files); tests use `FakeReminderTextProvider`.
 */
public interface ReminderTextProvider {
    public suspend fun text(variant: ReminderVariant, count: Int?, language: ClueLanguage?): ReminderText

    /**
     * "Word in the reminder" copy (`notif_word_<n>`, COPY.md §1): [word] and [meaning] fill `{word}` / `{meaning}`;
     * [index] rotates through the title variants.
     */
    public suspend fun wordText(word: String, meaning: String, index: Int, language: ClueLanguage?): ReminderText
}
