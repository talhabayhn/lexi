package dev.talhabayhan.lexi.reminder

import dev.talhabayhan.lexi.core.domain.reminder.ReminderText
import dev.talhabayhan.lexi.core.domain.reminder.ReminderTextProvider
import dev.talhabayhan.lexi.core.domain.reminder.ReminderVariant
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguage
import dev.talhabayhan.lexi.shared.generated.resources.Res
import dev.talhabayhan.lexi.shared.generated.resources.notif_channel_name
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.jetbrains.compose.resources.MissingResourceException
import org.jetbrains.compose.resources.getString

/**
 * Resolves the reminder copy (`docs/copy/COPY.md` §1) in the clue language (ADR 0029). The copy of a language is the
 * Compose resource file `files/reminders/<code>.txt` (`key=value` lines): a notification is about the course the player
 * follows, and Compose string resources can only be read in the device language, so per-language files are how a new
 * clue language adds its copy without code. A language without a file, or a key missing in it, uses `en.txt`.
 * [readCopy] returns a file's text, or null when there is none (tests replace it).
 */
internal class ComposeReminderTextProvider(
    private val readCopy: suspend (code: String) -> String? = ::readBundledCopy,
) : ReminderTextProvider {
    private val lock = Mutex()
    private val copies = HashMap<String, Map<String, String>?>()

    override suspend fun text(variant: ReminderVariant, count: Int?, language: ClueLanguage?): ReminderText {
        val n = count?.toString().orEmpty()
        return ReminderText(
            title = lookup("${variant.key}_title", language).replace(COUNT_TOKEN, n),
            body = lookup("${variant.key}_body", language).replace(COUNT_TOKEN, n),
        )
    }

    override suspend fun wordText(word: String, meaning: String, index: Int, language: ClueLanguage?): ReminderText =
        ReminderText(
            title = lookup("notif_word_${index.mod(WORD_VARIANTS) + 1}_title", language),
            body = lookup("notif_word_body", language).replace(WORD_TOKEN, word).replace(MEANING_TOKEN, meaning),
        )

    /** Name of the Android notification channel (also used as the settings label), in the UI language. */
    suspend fun channelName(): String = getString(Res.string.notif_channel_name)

    private suspend fun lookup(key: String, language: ClueLanguage?): String =
        language?.let { copyOf(it.code)?.get(key) }
            ?: copyOf(FALLBACK_LANGUAGE)?.get(key)
            ?: error("reminder copy '$key' is missing in $FALLBACK_LANGUAGE.txt")

    private suspend fun copyOf(code: String): Map<String, String>? = lock.withLock {
        if (!copies.containsKey(code)) copies[code] = readCopy(code)?.let(::parseCopy)
        copies[code]
    }

    internal companion object {
        const val COUNT_TOKEN = "{n}"
        const val WORD_TOKEN = "{word}"
        const val MEANING_TOKEN = "{meaning}"
        const val WORD_VARIANTS = 3
        const val FALLBACK_LANGUAGE = "en"

        /** `key=value` lines; blank lines and `#` comments are skipped; the value is everything after the first `=`. */
        fun parseCopy(text: String): Map<String, String> = buildMap {
            text.lineSequence().map { it.trimEnd('\r') }.forEach { line ->
                if (line.isBlank() || line.startsWith('#')) return@forEach
                val separator = line.indexOf('=')
                if (separator > 0) put(line.substring(0, separator).trim(), line.substring(separator + 1))
            }
        }
    }
}

private suspend fun readBundledCopy(code: String): String? = try {
    Res.readBytes("files/reminders/$code.txt").decodeToString()
} catch (_: MissingResourceException) {
    null
}
