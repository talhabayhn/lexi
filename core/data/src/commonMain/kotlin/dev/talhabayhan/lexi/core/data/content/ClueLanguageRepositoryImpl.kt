package dev.talhabayhan.lexi.core.data.content

import dev.talhabayhan.lexi.core.data.db.Databases
import dev.talhabayhan.lexi.core.domain.config.FeatureFlags
import dev.talhabayhan.lexi.core.domain.platform.DeviceLanguage
import dev.talhabayhan.lexi.core.domain.repository.ClueLanguageRepository
import dev.talhabayhan.lexi.core.domain.repository.SettingsRepository
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguage
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguageUnavailableException
import dev.talhabayhan.lexi.core.domain.settings.resolveClueLanguage
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Available clue languages from content.db's `clue_language` table (read once: content and [flags] never change
 * while the app runs) and the current one from [settings], read per call (ADR 0029). The relevant-language rule's
 * target is English, the answer language of every card today.
 */
internal class ClueLanguageRepositoryImpl(
    databases: Databases,
    io: CoroutineDispatcher,
    private val settings: SettingsRepository,
    private val flags: FeatureFlags,
    private val deviceLanguage: DeviceLanguage,
) : ContentReader(databases, io),
    ClueLanguageRepository {
    private val availableLock = Mutex()
    private var available: List<ClueLanguage>? = null

    override suspend fun available(): List<ClueLanguage> = availableLock.withLock {
        available ?: read {
            val withSample = clueLanguagesOfCard(ClueLanguageRepository.SAMPLE_CARD.value).executeAsList().toSet()
            clueLanguages().executeAsList()
                // Shipping languages are complete (the compiler fails otherwise); a dev language needs the debug flag
                // and the sample card's clue, so the picker's preview works.
                .filter { it.shipping != 0L || (flags.devClueLanguages && it.lang in withSample) }
                .mapNotNull { ClueLanguage.ofCodeOrNull(it.lang) }
        }.also { available = it }
    }

    override suspend fun current(): ClueLanguage {
        val stored = settings.settings.first().clueLanguage
        val offered = available()
        if (stored != null && stored !in offered) throw ClueLanguageUnavailableException(stored, offered)
        // Nothing offered at all is broken content (the compiler requires a shipping language), not a player's choice.
        return checkNotNull(resolveClueLanguage(stored, offered, deviceLanguage.tag(), target = ClueLanguage.EN)) {
            "content.db offers no clue language"
        }
    }
}
