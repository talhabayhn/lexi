package dev.talhabayhan.lexi.core.data.content

import dev.talhabayhan.lexi.core.data.testing.ContentFixture.FixtureCard
import dev.talhabayhan.lexi.core.data.testing.ContentFixture.FixturePack
import dev.talhabayhan.lexi.core.data.testing.TestDatabases
import dev.talhabayhan.lexi.core.domain.model.CardId
import dev.talhabayhan.lexi.core.domain.model.CategoryId
import dev.talhabayhan.lexi.core.domain.model.ExamPackId
import dev.talhabayhan.lexi.core.domain.model.LetterRule
import dev.talhabayhan.lexi.core.domain.model.Level
import dev.talhabayhan.lexi.core.domain.model.PartOfSpeech
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguage
import dev.talhabayhan.lexi.core.testing.FakeClueLanguageRepository
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class ContentRepositoriesTest {
    private val io = StandardTestDispatcher()
    private val db = TestDatabases(
        io = io,
        contentVersion = 4,
        cards = listOf(
            FixtureCard(
                "a1-apple",
                "APPLE",
                category = "food",
                tags = "fruit|red",
                otherClues = mapOf("en" to ("a red or green fruit" to null)),
            ),
            FixtureCard("a1-bread", "BREAD", category = "food", exampleTr = null),
            FixtureCard("a1-box", "BOX", category = "things", rule = "STARTS", pos = "noun"),
            FixtureCard("a1-six", "SIX", letter = 'X', rule = "CONTAINS", category = "things", pos = "adj"),
            FixtureCard("b1-bill", "BILL", level = "B1", category = "travel"),
            FixtureCard("b1-exam", "EXAM", level = "B1", category = "travel", packOnly = true),
            // Broken row (difficulty out of range): skipped, never thrown.
            FixtureCard("a1-cup", "CUP", category = "things", difficulty = 9),
        ),
        packs = listOf(
            FixturePack(
                "lgs",
                "LGS İngilizce",
                sort = 2,
                cards = mapOf("b1-exam" to "Ünite 2", "a1-apple" to "Ünite 1"),
                titleEn = "LGS English",
                descriptionTr = "8. sınıf",
                clueLanguages = "tr",
            ),
            FixturePack("yds", "YDS", sort = 1, cards = emptyMap()),
        ),
    )
    private val cards = CardRepositoryImpl(db.databases, io, FakeClueLanguageRepository())

    @AfterTest
    fun close() = db.close()

    @Test
    fun `wheel pool of a level and category is sorted by id and maps every column`() = runTest(io) {
        val pool = cards.wheelPool(Level.A1, CategoryId("things"))

        assertEquals(listOf("a1-box", "a1-six"), pool.map { it.id.value })
        val six = pool.last()
        assertEquals('X', six.letter)
        assertEquals(LetterRule.CONTAINS, six.rule)
        assertEquals(PartOfSpeech.ADJ, six.partOfSpeech)
        assertEquals("ipucu six", six.clue)
        assertEquals("An example with SIX.", six.example)
        assertEquals("Örnek.", six.exampleTranslation)
    }

    @Test
    fun `mixed wheel pool has every category of the level`() = runTest(io) {
        val pool = cards.wheelPool(Level.A1, CategoryId.MIXED)

        assertEquals(listOf("a1-apple", "a1-box", "a1-bread", "a1-six"), pool.map { it.id.value })
        assertEquals(setOf("fruit", "red"), pool.first().tags)
        assertNull(pool.single { it.id.value == "a1-bread" }.exampleTranslation)
    }

    @Test
    fun `exam-pack-only cards never reach level wheels or totals`() = runTest(io) {
        assertEquals(listOf("b1-bill"), cards.wheelPool(Level.B1).map { it.id.value })
        assertEquals(listOf("b1-bill"), cards.wheelPool(Level.B1, CategoryId("travel")).map { it.id.value })
        assertEquals(
            listOf("a1-apple", "a1-box", "a1-bread", "a1-six", "b1-bill"),
            cards.levelCards().map {
                it.id.value
            },
        )
        assertEquals(mapOf(Level.A1 to 5, Level.B1 to 1), cards.levelTotals())
    }

    @Test
    fun `content index holds level and letter of every level card without exam-pack-only cards`() = runTest(io) {
        val index = cards.contentIndex()

        assertEquals(mapOf(Level.A1 to 5, Level.B1 to 1), index.totals)
        assertEquals(Level.A1, index.levelOf[CardId("a1-cup")])
        assertEquals(Level.B1, index.levelOf[CardId("b1-bill")])
        assertEquals('X', index.letterOf[CardId("a1-six")])
        assertEquals(6, index.levelOf.size)
        assertEquals(null, index.levelOf[CardId("b1-exam")])
    }

    @Test
    fun `content index is read once and kept in memory`() = runTest(io) {
        val first = cards.contentIndex()

        assertSame(first, cards.contentIndex())
        assertEquals(first.totals, cards.levelTotals())
    }

    @Test
    fun `level cards are read once and kept in memory`() = runTest(io) {
        val first = cards.levelCards()

        assertSame(first, cards.levelCards())
    }

    @Test
    fun `category of cards covers one level without exam-pack-only cards`() = runTest(io) {
        val a1 = cards.categoryOfCards(Level.A1)

        assertEquals(
            mapOf(
                CardId("a1-apple") to CategoryId("food"),
                CardId("a1-box") to CategoryId("things"),
                CardId("a1-bread") to CategoryId("food"),
                CardId("a1-cup") to CategoryId("things"),
                CardId("a1-six") to CategoryId("things"),
            ),
            a1,
        )
        // The index reads ids only: a card with a broken column elsewhere still counts toward its category total.
        assertEquals(mapOf(CardId("b1-bill") to CategoryId("travel")), cards.categoryOfCards(Level.B1))
        assertEquals(emptyMap(), cards.categoryOfCards(Level.NAT))
    }

    @Test
    fun `ids with a clue cover every card with a clue in the language, exam-pack-only ones included`() = runTest(io) {
        val tr = cards.idsWithClue()

        assertEquals(7, tr.size)
        assertTrue(CardId("b1-exam") in tr)
        assertEquals(setOf(CardId("a1-apple")), cards.idsWithClue(ClueLanguage.EN))
        assertSame(tr, cards.idsWithClue(ClueLanguage.TR))
    }

    @Test
    fun `cards by id include exam-pack-only cards and skip unknown ids`() = runTest(io) {
        val found = cards.cards(listOf(CardId("b1-exam"), CardId("a1-apple"), CardId("gone")))

        assertEquals(listOf("a1-apple", "b1-exam"), found.map { it.id.value })
    }

    @Test
    fun `categories come in sort order, optionally for one level`() = runTest(io) {
        val categories = CategoryRepositoryImpl(db.databases, io)

        assertEquals(listOf("mixed", "food", "things", "travel"), categories.categories().map { it.id.value })
        assertEquals(listOf("mixed", "travel"), categories.categories(Level.B1).map { it.id.value })
        val travel = categories.categories(Level.B1).last()
        assertEquals(setOf(Level.B1), travel.levels)
        assertEquals(true, travel.isPro)
        assertEquals(mapOf("tr" to "Seyahat", "en" to "Travel"), travel.names)
        assertEquals("Travel", travel.name("de"))
    }

    @Test
    fun `exam packs and their cards by unit`() = runTest(io) {
        val packs = ExamPackRepositoryImpl(db.databases, io, FakeClueLanguageRepository())

        assertEquals(listOf("yds", "lgs"), packs.packs().map { it.id.value })
        val yds = packs.packs().first()
        assertEquals("yds", yds.id.value)
        assertEquals(mapOf("tr" to "YDS", "en" to "YDS"), yds.titles)
        assertEquals(emptySet(), yds.clueLanguages)
        assertEquals("A1-B1", yds.levelRange)
        assertEquals(100, yds.cardTarget)
        assertEquals(true, yds.isPro)
        val lgsPack = packs.packs().last()
        assertEquals("LGS İngilizce", lgsPack.title("tr"))
        assertEquals("LGS English", lgsPack.title("en"))
        assertEquals("8. sınıf", lgsPack.description("tr"))
        assertEquals("", lgsPack.description("en"))
        assertEquals(setOf("tr"), lgsPack.clueLanguages)
        val lgs = packs.cards(ExamPackId("lgs"))
        assertEquals(listOf("a1-apple" to "Ünite 1", "b1-exam" to "Ünite 2"), lgs.map { it.card.id.value to it.unit })
    }

    @Test
    fun `exam pack card ids include pack-only cards and an unknown pack has none`() = runTest(io) {
        val packs = ExamPackRepositoryImpl(db.databases, io, FakeClueLanguageRepository())

        assertEquals(listOf("a1-apple", "b1-exam"), packs.cardIds(ExamPackId("lgs")).map { it.value })
        assertEquals(emptyList(), packs.cardIds(ExamPackId("nope")))
    }

    @Test
    fun `content version comes from meta`() = runTest(io) {
        assertEquals(4L, ContentVersionRepositoryImpl(db.databases, io).contentVersion())
    }
}
