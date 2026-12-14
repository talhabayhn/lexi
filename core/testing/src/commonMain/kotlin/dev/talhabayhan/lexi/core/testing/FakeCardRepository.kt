package dev.talhabayhan.lexi.core.testing

import dev.talhabayhan.lexi.core.domain.model.Card
import dev.talhabayhan.lexi.core.domain.model.CardId
import dev.talhabayhan.lexi.core.domain.model.CategoryId
import dev.talhabayhan.lexi.core.domain.model.ContentIndex
import dev.talhabayhan.lexi.core.domain.model.Level
import dev.talhabayhan.lexi.core.domain.repository.CardRepository
import dev.talhabayhan.lexi.core.domain.repository.ClueLanguageRepository
import dev.talhabayhan.lexi.core.domain.repository.ContentVersionRepository
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguage
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguageUnavailableException

/**
 * In-memory [CardRepository] over level [cards] (no exam-pack-only cards); results are sorted by id. While [failing]
 * is true every read throws [IllegalStateException] (an unreadable content database). Clues don't depend on the
 * language unless [cluesByLanguage] has one for a card; [languagesRead] records the language of each clue read (null =
 * the current one). [idsWithClue] has every card except those in [missingClues]; a null language there is resolved
 * through [clueLanguages] (TR without one).
 */
public class FakeCardRepository(
    cards: Collection<Card> = emptyList(),
    public var clueLanguages: ClueLanguageRepository? = null,
) : CardRepository {
    /** Failure injection: every read throws while true. */
    public var failing: Boolean = false

    /** Clues that differ per language: a read in the given language returns the text for that card id. */
    public val cluesByLanguage: MutableMap<Pair<ClueLanguage, CardId>, String> = mutableMapOf()

    /** The `language` argument of every clue read ([wheelPool], [levelCards], [cards]), in order. */
    public val languagesRead: MutableList<ClueLanguage?> = mutableListOf()

    /** Cards without a clue in a language (e.g. exam-pack-only cards in EN): left out of [idsWithClue]. */
    public val missingClues: MutableSet<Pair<ClueLanguage, CardId>> = mutableSetOf()

    /** Number of reads, failed ones included. */
    public var reads: Int = 0
        private set

    /** Replaceable, e.g. to simulate a content update that removed a card. */
    public var cards: List<Card> = cards.sortedBy { it.id.value }
        set(value) {
            field = value.sortedBy { it.id.value }
        }

    private fun read() {
        reads++
        check(!failing) { "injected content read failure" }
    }

    override suspend fun wheelPool(level: Level, category: CategoryId, language: ClueLanguage?): List<Card> =
        read().also { languagesRead += language }.let { cards }
            .filter { it.level == level && (category == CategoryId.MIXED || it.category == category) }

    override suspend fun levelCards(language: ClueLanguage?): List<Card> =
        read().also { languagesRead += language }.let { cards }

    override suspend fun cards(ids: Collection<CardId>, language: ClueLanguage?): List<Card> =
        read().also { languagesRead += language }.let { cards }.filter { it.id in ids }.map { card ->
            cluesByLanguage[language to card.id]?.let { card.copy(clue = it) } ?: card
        }

    override suspend fun contentIndex(): ContentIndex = read().let { cards }.let { all ->
        ContentIndex(
            totals = all.groupingBy { it.level }.eachCount(),
            levelOf = all.associate { it.id to it.level },
            letterOf = all.associate { it.id to it.letter },
        )
    }

    override suspend fun levelTotals(): Map<Level, Int> = read().let { cards }.groupingBy { it.level }.eachCount()

    override suspend fun categoryOfCards(level: Level): Map<CardId, CategoryId> =
        read().let { cards }.filter { it.level == level }.associate { it.id to it.category }

    override suspend fun idsWithClue(language: ClueLanguage?): Set<CardId> {
        read()
        val lang = language ?: clueLanguages?.current() ?: ClueLanguage.TR
        return cards.map { it.id }.filterTo(mutableSetOf()) { (lang to it) !in missingClues }
    }
}

/**
 * [ClueLanguageRepository] with fixed [available] languages and a [current] one (TR by default). While [unavailable]
 * is true [current] throws like a stored language this build does not offer.
 */
public class FakeClueLanguageRepository(
    public var current: ClueLanguage = ClueLanguage.TR,
    public var available: List<ClueLanguage> = listOf(current),
) : ClueLanguageRepository {
    /** Failure injection: [current] throws [ClueLanguageUnavailableException] while true. */
    public var unavailable: Boolean = false

    override suspend fun available(): List<ClueLanguage> = available

    override suspend fun current(): ClueLanguage {
        if (unavailable) throw ClueLanguageUnavailableException(current, available)
        return current
    }
}

public class FakeContentVersionRepository(public var version: Long = 1L) : ContentVersionRepository {
    override suspend fun contentVersion(): Long = version
}
