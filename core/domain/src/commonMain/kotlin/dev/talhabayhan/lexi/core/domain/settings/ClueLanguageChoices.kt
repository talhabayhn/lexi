package dev.talhabayhan.lexi.core.domain.settings

import dev.talhabayhan.lexi.core.domain.config.FeatureFlags
import dev.talhabayhan.lexi.core.domain.model.forLanguage
import dev.talhabayhan.lexi.core.domain.platform.DeviceLanguage
import dev.talhabayhan.lexi.core.domain.repository.CardRepository
import dev.talhabayhan.lexi.core.domain.repository.ClueLanguageRepository
import dev.talhabayhan.lexi.core.domain.repository.ExamPackRepository

/**
 * One language of the clue language picker (`docs/design/clue-language-notes.md`): its [sample] is the clue of
 * [ClueLanguageRepository.SAMPLE_CARD] in it, read from the content (null when the card has none), and [isTarget] says
 * the clue language is also the answer language ("find the word from an English definition"). [sampleLetter] is the
 * letter of that card, shown on the preview's chip (read from the card; [ClueLanguageRepository.SAMPLE_LETTER] when none
 * was read).
 */
public data class ClueLanguageChoice(
    val language: ClueLanguage,
    val sample: String?,
    val isTarget: Boolean,
    val sampleLetter: Char = ClueLanguageRepository.SAMPLE_LETTER,
)

/** An exam pack that is played in exactly one clue language (e.g. LGS), for the sheet's pack note. */
public data class ClueLanguagePack(val titles: Map<String, String>, val language: ClueLanguage) {
    /** The title in [uiLanguage]: that row, else English, else the first row. */
    public fun title(uiLanguage: String): String = titles.forLanguage(uiLanguage)
}

/**
 * Everything the clue language picker shows (onboarding step 1, the settings sheet, the sheet over Home).
 * [all] is in the sheet's order, [relevant] the onboarding cards' languages (device language, then the target), and
 * [packs] the offered packs tied to a single clue language. [target] is the answer language ("Learning"); [fallback]
 * is what [resolveClueLanguage] picks when nothing is stored (device language, else target, else the first offered).
 */
public data class ClueLanguageChoices(
    val all: List<ClueLanguageChoice>,
    val relevant: List<ClueLanguage>,
    val packs: List<ClueLanguagePack> = emptyList(),
    val target: ClueLanguage = ClueLanguage.EN,
    val fallback: ClueLanguage? = relevant.firstOrNull() ?: all.firstOrNull()?.language,
) {
    /**
     * The new picker UI needs a real choice: with fewer than two languages the screens keep the single-language
     * settings row and onboarding step 1 (release gating, no flag).
     */
    public val offersChoice: Boolean get() = all.size >= 2

    /** The language in use: [stored] when it is offered, else [fallback] (the stored one may be missing from a build). */
    public fun effective(stored: ClueLanguage?): ClueLanguage? = stored?.takeIf { choice(it) != null } ?: fallback

    /** The language's entry, or null when it is not offered. */
    public fun choice(language: ClueLanguage): ClueLanguageChoice? = all.firstOrNull { it.language == language }

    /**
     * The cards of onboarding step 1: the [relevant] languages, or only [selected] when it is none of them (a pick
     * from the sheet). One card means the single-card layout.
     */
    public fun cards(selected: ClueLanguage?): List<ClueLanguageChoice> {
        val shown = if (selected != null && selected !in relevant) listOf(selected) else relevant
        return shown.mapNotNull(::choice)
    }

    /** Whether the full list has a language that [cards] does not show ("Choose another clue language ›"). */
    public fun hasMoreThan(cards: List<ClueLanguageChoice>): Boolean =
        all.any { offered -> cards.none { it == offered } }

    /** The pack note of the sheet: the first pack tied to [uiLanguage] alone; null for players of other languages. */
    public fun packNote(uiLanguage: String): ClueLanguagePack? = packs.firstOrNull { it.language.code == uiLanguage }
}

/**
 * Reads the [ClueLanguageChoices]: the available languages (content, `FeatureFlags.devClueLanguages`), their sample
 * clues and the packs restricted to one clue language. The target language of every card is English today.
 */
public class LoadClueLanguageChoices(
    private val clueLanguages: ClueLanguageRepository,
    private val cards: CardRepository,
    private val examPacks: ExamPackRepository,
    private val deviceLanguage: DeviceLanguage,
    private val flags: FeatureFlags = FeatureFlags(),
    private val target: ClueLanguage = ClueLanguage.EN,
) {
    public suspend operator fun invoke(): ClueLanguageChoices {
        val available = clueLanguages.available()
        val device = deviceLanguage.tag()
        val order = clueLanguageSheetOrder(available, device, target)
        val sampleId = ClueLanguageRepository.SAMPLE_CARD
        // With one language there is nothing to choose and no preview: no content read at all.
        val offersChoice = available.size >= 2
        val choices = order.map { language ->
            val sample = if (offersChoice) cards.cards(listOf(sampleId), language).firstOrNull() else null
            ClueLanguageChoice(
                language = language,
                sample = sample?.clue?.takeIf { it.isNotBlank() },
                isTarget = language == target,
                sampleLetter = sample?.letter ?: ClueLanguageRepository.SAMPLE_LETTER,
            )
        }
        val packs = if (!offersChoice) {
            emptyList()
        } else {
            examPacks.packs()
                .filter { flags.proEnabled || !it.isPro }
                .mapNotNull { pack ->
                    pack.clueLanguages.singleOrNull()
                        ?.let(ClueLanguage::ofCodeOrNull)
                        ?.takeIf { it in available }
                        ?.let { ClueLanguagePack(pack.titles, it) }
                }
        }
        return ClueLanguageChoices(
            all = choices,
            relevant = relevantClueLanguages(available, device, target),
            packs = packs,
            target = target,
            fallback = resolveClueLanguage(stored = null, available, device, target),
        )
    }
}
