package dev.talhabayhan.lexi.core.domain.settings

import dev.talhabayhan.lexi.core.domain.repository.ClueLanguageRepository
import dev.talhabayhan.lexi.core.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.first

/**
 * Makes sure a clue language is stored: when none is, the one the relevant-language rule picks is stored (never an
 * existing value). The level test result runs it right before `setOnboardingCompleted(true)`, and the onboarding
 * screen's finish when its content read failed, because onboarding done with nothing stored reads as Turkish for good
 * (2.17). A pick made on step 1 whose background store failed is replaced by the rule's language on the level test
 * path. It throws when the language can't be resolved or stored; the caller then does not finish (no error is shown).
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
