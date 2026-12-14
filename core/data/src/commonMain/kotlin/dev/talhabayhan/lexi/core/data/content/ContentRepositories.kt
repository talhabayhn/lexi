package dev.talhabayhan.lexi.core.data.content

import dev.talhabayhan.lexi.content.db.ContentReadsQueries
import dev.talhabayhan.lexi.core.data.db.ContentDatabaseInstaller
import dev.talhabayhan.lexi.core.data.db.Databases
import dev.talhabayhan.lexi.core.domain.model.Card
import dev.talhabayhan.lexi.core.domain.model.CardId
import dev.talhabayhan.lexi.core.domain.model.Category
import dev.talhabayhan.lexi.core.domain.model.CategoryId
import dev.talhabayhan.lexi.core.domain.model.ContentIndex
import dev.talhabayhan.lexi.core.domain.model.ExamPack
import dev.talhabayhan.lexi.core.domain.model.ExamPackCard
import dev.talhabayhan.lexi.core.domain.model.ExamPackId
import dev.talhabayhan.lexi.core.domain.model.Level
import dev.talhabayhan.lexi.core.domain.repository.CardRepository
import dev.talhabayhan.lexi.core.domain.repository.CategoryRepository
import dev.talhabayhan.lexi.core.domain.repository.ClueLanguageRepository
import dev.talhabayhan.lexi.core.domain.repository.ContentVersionRepository
import dev.talhabayhan.lexi.core.domain.repository.ExamPackRepository
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguage
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Shared plumbing: content queries, and the mapping of their rows, on the IO dispatcher (never on the main thread). */
internal abstract class ContentReader(private val databases: Databases, private val io: CoroutineDispatcher) {
    protected suspend fun <T> read(block: ContentReadsQueries.() -> T): T =
        withContext(io) { databases.content.get().contentReadsQueries.block() }
}

/**
 * Level/category queries filter `pack_only = 0` (`CONTENT.md` §1). Clues are read in the given language, else in
 * [ClueLanguageRepository.current] per call (ADR 0029). Broken rows are skipped and passed to [onBrokenCard] (crash
 * reporting is wired in M7).
 */
internal class CardRepositoryImpl(
    databases: Databases,
    io: CoroutineDispatcher,
    private val clueLanguages: ClueLanguageRepository,
    private val onBrokenCard: (Throwable) -> Unit = {},
) : ContentReader(databases, io),
    CardRepository {
    private val indexLock = Mutex()
    private var index: ContentIndex? = null
    private val levelCardsLock = Mutex()

    /** The last language's level cards; keyed by language, so a changed setting never serves the old clues. */
    private var cachedLevelCards: Pair<ClueLanguage, List<Card>>? = null
    private val idsWithClueLock = Mutex()
    private val cachedIdsWithClue = HashMap<ClueLanguage, Set<CardId>>()

    private suspend fun ClueLanguage?.orCurrent(): ClueLanguage = this ?: clueLanguages.current()

    override suspend fun wheelPool(level: Level, category: CategoryId, language: ClueLanguage?): List<Card> {
        val lang = language.orCurrent().code
        return read {
            if (category == CategoryId.MIXED) {
                levelCards(lang, level.name, ::cardRow).executeAsList()
            } else {
                levelCategoryCards(lang, level.name, category.value, ::cardRow).executeAsList()
            }.valid()
        }
    }

    // Read once and kept like the index: the Daily and the level test (warmed up by its intro) share the list.
    override suspend fun levelCards(language: ClueLanguage?): List<Card> {
        val lang = language.orCurrent()
        return levelCardsLock.withLock {
            cachedLevelCards?.takeIf { it.first == lang }?.second
                ?: read { allLevelCards(lang.code, ::cardRow).executeAsList().valid() }
                    .also { cachedLevelCards = lang to it }
        }
    }

    override suspend fun cards(ids: Collection<CardId>, language: ClueLanguage?): List<Card> {
        val lang = language.orCurrent().code
        return read {
            ids.map { it.value }.distinct().chunked(MAX_SQL_VARIABLES).flatMap { chunk ->
                cardsById(lang, chunk, ::cardRow).executeAsList()
            }.valid().sortedBy { it.id.value }
        }
    }

    // The content DB never changes while the app runs, so the index is read once and kept (a failed read is retried).
    override suspend fun contentIndex(): ContentIndex = indexLock.withLock {
        index ?: read {
            val levelOf = HashMap<CardId, Level>()
            val letterOf = HashMap<CardId, Char>()
            val totals = HashMap<Level, Int>()
            cardIndex().executeAsList().forEach { row ->
                val level = Level.entries.firstOrNull { it.name == row.level } ?: return@forEach
                val letter = row.letter.singleOrNull() ?: return@forEach
                val id = CardId(row.id)
                levelOf[id] = level
                letterOf[id] = letter
                totals[level] = (totals[level] ?: 0) + 1
            }
            ContentIndex(totals, levelOf, letterOf)
        }.also { index = it }
    }

    override suspend fun levelTotals(): Map<Level, Int> = contentIndex().totals

    override suspend fun categoryOfCards(level: Level): Map<CardId, CategoryId> = read {
        levelCardCategories(level.name).executeAsList().associate { CardId(it.id) to CategoryId(it.category_id) }
    }

    // Read-only content: one read per language, kept (a failed read is retried).
    override suspend fun idsWithClue(language: ClueLanguage?): Set<CardId> {
        val lang = language.orCurrent()
        return idsWithClueLock.withLock {
            cachedIdsWithClue.getOrPut(lang) {
                read { cardIdsWithClue(lang.code).executeAsList().mapTo(HashSet(), ::CardId) }
            }
        }
    }

    private fun List<Result<Card>>.valid(): List<Card> = mapNotNull { result ->
        result.onFailure(onBrokenCard).getOrNull()
    }
}

internal class CategoryRepositoryImpl(databases: Databases, io: CoroutineDispatcher) :
    ContentReader(databases, io),
    CategoryRepository {
    override suspend fun categories(level: Level?): List<Category> = read {
        val names = categoryNames().executeAsList().groupBy({ it.category_id }, { it.lang to it.name })
            .mapValues { (_, pairs) -> pairs.toMap() }
        categories { id, levels, sort, isPro ->
            Category(CategoryId(id), names[id].orEmpty(), levelsOf(levels), sort.toInt(), isPro != 0L)
        }.executeAsList().filter { level == null || level in it.levels }
    }
}

internal class ExamPackRepositoryImpl(
    databases: Databases,
    io: CoroutineDispatcher,
    private val clueLanguages: ClueLanguageRepository,
    private val onBrokenCard: (Throwable) -> Unit = {},
) : ContentReader(databases, io),
    ExamPackRepository {
    override suspend fun packs(): List<ExamPack> = read {
        val texts = examPackTexts().executeAsList().groupBy { it.pack_id }
        examPacks { id, isPro, sort, levelRange, cardTarget, freePreviewLetters, languages ->
            val rows = texts[id].orEmpty()
            ExamPack(
                id = ExamPackId(id),
                isPro = isPro != 0L,
                sort = sort.toInt(),
                titles = rows.associate { it.lang to it.title },
                descriptions = rows.filter { it.description.isNotEmpty() }.associate { it.lang to it.description },
                levelRange = levelRange,
                cardTarget = cardTarget.toInt(),
                freePreviewLetters = freePreviewLetters,
                clueLanguages = languages.split(CLUE_LANGUAGE_SEPARATOR).filter { it.isNotEmpty() }.toSet(),
            )
        }.executeAsList()
    }

    override suspend fun cards(pack: ExamPackId, language: ClueLanguage?): List<ExamPackCard> {
        val lang = (language ?: clueLanguages.current()).code
        return read { packCards(lang, pack) }
    }

    private fun ContentReadsQueries.packCards(lang: String, pack: ExamPackId): List<ExamPackCard> =
        examPackCards(lang, pack.value).executeAsList().mapNotNull { row ->
            cardOf(
                id = row.id,
                level = row.level,
                categoryId = row.category_id,
                answer = row.answer,
                letter = row.letter,
                rule = row.rule,
                pos = row.pos,
                exampleEn = row.example_en,
                difficulty = row.difficulty,
                tags = row.tags,
                clue = row.clue,
                exampleTranslation = row.example_translation,
            ).map { ExamPackCard(it, row.unit) }.onFailure(onBrokenCard).getOrNull()
        }

    override suspend fun cardIds(pack: ExamPackId): List<CardId> = read {
        examPackCardIds(pack.value).executeAsList().map(::CardId)
    }
}

internal class ContentVersionRepositoryImpl(databases: Databases, io: CoroutineDispatcher) :
    ContentReader(databases, io),
    ContentVersionRepository {
    override suspend fun contentVersion(): Long = read {
        metaValue(ContentDatabaseInstaller.CONTENT_VERSION_KEY).executeAsOneOrNull()?.toLongOrNull() ?: 0L
    }
}

/** Separator of the `exam_pack.clue_languages` codes (`tr|de`). */
private const val CLUE_LANGUAGE_SEPARATOR = '|'
