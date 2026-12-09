package dev.talhabayhan.lexi.core.domain.settings

import dev.talhabayhan.lexi.core.domain.repository.ClueLanguageRepository
import dev.talhabayhan.lexi.core.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.first

/**
 * Makes sure a clue language is stored: when none is, the one the relevant-language rule picks is stored (never an
 * existing value). Both ways of finishing the onboarding run it right before `setOnboardingCompleted(true)`, because
 * onboarding done with nothing stored reads as Turkish for good (2.17). It throws when the language can't be resolved
 * or stored; the caller then does not finish.
 */
public class EnsureClueLanguageStored(
    private val settings: SettingsRepository,
    private val clueLanguages: ClueLanguageRepository,
) {
    public suspend operator fun invoke() {
        if (settings.settings.first().clueLanguage != null) return
        val rule = clueLanguages.current()
        settings.update { it.copy(clueLanguage = it.clueLanguage ?: rule) }
    }
}
