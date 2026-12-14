package dev.talhabayhan.lexi.core.domain.repository

import dev.talhabayhan.lexi.core.domain.model.Card
import dev.talhabayhan.lexi.core.domain.model.CardId
import dev.talhabayhan.lexi.core.domain.model.Category
import dev.talhabayhan.lexi.core.domain.model.CategoryId
import dev.talhabayhan.lexi.core.domain.model.ContentIndex
import dev.talhabayhan.lexi.core.domain.model.ExamPack
import dev.talhabayhan.lexi.core.domain.model.ExamPackCard
import dev.talhabayhan.lexi.core.domain.model.ExamPackId
import dev.talhabayhan.lexi.core.domain.model.Level
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguage
import kotlinx.coroutines.CancellationException

/**
 * Cards of the bundled content (`ARCHITECTURE.md` §6). Content never changes while the app runs, so reads are
 * one-shot. Broken rows are skipped, never thrown (`ARCHITECTURE.md` §10).
 *
 * Clues come in the `language` given, or with null in [ClueLanguageRepository.current], read per call: a changed
 * setting applies from the next read (the next wheel), and a saved game passes its own language. With null, a stored
 * language this build doesn't offer throws `ClueLanguageUnavailableException` (no silent fallback, ADR 0029). A card
 * without a clue in the language is not returned.
 */
public interface CardRepository {
    /**
     * Cards of [level] in [category] ([CategoryId.MIXED] = all categories), sorted by id. Exam-pack-only cards are
     * never included. `WheelGenerator.generate` gets the whole level ([CategoryId.MIXED]) even for a category wheel:
     * it filters by category itself and needs the level's other cards for the category fallback (`GAME_RULES.md` §1).
     */
    public suspend fun wheelPool(
        level: Level,
        category: CategoryId = CategoryId.MIXED,
        language: ClueLanguage? = null,
    ): List<Card>

    /** Every level card (no exam-pack-only cards), e.g. the level-test pool. */
    public suspend fun levelCards(language: ClueLanguage? = null): List<Card>

    /** Cards by id of any kind (notebook, review wheel, exam packs), sorted by id; unknown ids are skipped. */
    public suspend fun cards(ids: Collection<CardId>, language: ClueLanguage? = null): List<Card>

    /**
     * Level and letter of every level card plus the card count per level, read with one slim query (no clues) and
     * kept in memory: the content is read-only at runtime. Prefer this over [levelCards] when only ids are needed.
     */
    public suspend fun contentIndex(): ContentIndex

    /** Level card count per level (no exam-pack-only cards), for `Stats.levelProgress`. */
    public suspend fun levelTotals(): Map<Level, Int>

    /**
     * Category of every card of [level] (no exam-pack-only cards), by card id: the category cards' totals (group and
     * count) and, with the player's progress, their learned counts (`Stats.categoryProgress`). Light: no clues.
     */
    public suspend fun categoryOfCards(level: Level): Map<CardId, CategoryId>

    /**
     * Ids of every card (exam-pack-only cards included) that has a clue in [language] (null =
     * [ClueLanguageRepository.current]): the cards [cards] can return in it. Due counts (Home, review reminders) count
     * only these, like the notebook and the review wheel. Light: no clues; kept in memory per language.
     */
    public suspend fun idsWithClue(language: ClueLanguage? = null): Set<CardId>
}

public interface CategoryRepository {
    /** Categories in display order, incl. the virtual [CategoryId.MIXED]; only those of [level] when given. */
    public suspend fun categories(level: Level? = null): List<Category>
}

public interface ExamPackRepository {
    /** Packs in display order (empty when content.db was compiled without packs). */
    public suspend fun packs(): List<ExamPack>

    /**
     * Cards of [pack] by unit, then id; includes the pack's exam-pack-only cards. Clues in [language] as in
     * [CardRepository] (null = [ClueLanguageRepository.current]).
     */
    public suspend fun cards(pack: ExamPackId, language: ClueLanguage? = null): List<ExamPackCard>

    /** Ids of every card of [pack] (light: no clues), for its card count and the player's progress in it. */
    public suspend fun cardIds(pack: ExamPackId): List<CardId>
}

/** Clue languages of the bundled content (ADR 0029): which ones this build offers and which one reads use now. */
public interface ClueLanguageRepository {
    /**
     * The clue languages this build offers, from content.db's `clue_language` table (a new language needs content
     * only): every shipping language, plus in builds with `FeatureFlags.devClueLanguages` the dev languages that have
     * the sample card's clue (the picker's preview). Shipping languages first, then by code.
     */
    public suspend fun available(): List<ClueLanguage>

    /**
     * The language clue reads use now: the stored one (`Settings.clueLanguage`). None stored ⇒ `resolveClueLanguage`
     * over [available] (not stored). A stored language not in [available] throws `ClueLanguageUnavailableException`,
     * never falls back.
     */
    public suspend fun current(): ClueLanguage

    public companion object {
        /** The card whose clue previews a language in the picker; every shipping language has it (compiler, 2.14). */
        public val SAMPLE_CARD: CardId = CardId("a1-kitchen")

        /** The letter chip of the preview before a card is read: the wheel letter of the sample card. */
        public const val SAMPLE_LETTER: Char = 'K'
    }
}

/** [ClueLanguageRepository.current], or null when it can't be read (e.g. for an analytics parameter). */
public suspend fun ClueLanguageRepository.currentOrNull(): ClueLanguage? = try {
    current()
} catch (e: CancellationException) {
    throw e
} catch (@Suppress("TooGenericExceptionCaught") e: Exception) {
    null
}

public interface ContentVersionRepository {
    /** `meta.contentVersion` of the installed content.db. */
    public suspend fun contentVersion(): Long
}
