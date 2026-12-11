package dev.talhabayhan.lexi.core.data.content

import dev.talhabayhan.lexi.core.data.testing.ContentFixture.FixtureCard
import dev.talhabayhan.lexi.core.data.testing.ContentFixture.FixturePack
import dev.talhabayhan.lexi.core.data.testing.TestDatabases
import dev.talhabayhan.lexi.core.domain.config.FeatureFlags
import dev.talhabayhan.lexi.core.domain.model.CardId
import dev.talhabayhan.lexi.core.domain.model.CategoryId
import dev.talhabayhan.lexi.core.domain.model.ExamPackId
import dev.talhabayhan.lexi.core.domain.model.Level
import dev.talhabayhan.lexi.core.domain.platform.DeviceLanguage
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguage
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguageUnavailableException
import dev.talhabayhan.lexi.core.domain.settings.Settings
import dev.talhabayhan.lexi.core.testing.FakeSettingsRepository
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/** ADR 0029 / Phase 2 task 2.3: clues in the chosen language, read per query, never a silent Turkish fallback. */
class ClueLanguageRepositoryTest {
    private val io = StandardTestDispatcher()
    private val en = ClueLanguage.EN
    private val tr = ClueLanguage.TR

    private fun card(
        id: String,
        answer: String,
        enClue: Boolean = true,
        level: String = "A1",
        packOnly: Boolean = false,
    ) = FixtureCard(
        id,
        answer,
        level = level,
        packOnly = packOnly,
        otherClues = if (enClue) mapOf("en" to ("${answer.lowercase()} clue" to null)) else emptyMap(),
    )

    private val db = TestDatabases(
        io = io,
        cards = listOf(
            card("a1-kitchen", "KITCHEN"),
            card("a1-apple", "APPLE"),
            card("a1-bread", "BREAD", enClue = false),
            card("b1-exam", "EXAM", level = "B1", packOnly = true),
        ),
        packs = listOf(FixturePack("toefl", "TOEFL", sort = 1, cards = mapOf("b1-exam" to null))),
        clueLanguages = mapOf("tr" to true, "en" to false),
    )
    private val settings = FakeSettingsRepository()

    private fun languages(debug: Boolean = true, device: String = "tr-TR") = ClueLanguageRepositoryImpl(
        db.databases,
        io,
        settings,
        FeatureFlags(devClueLanguages = debug),
        DeviceLanguage { device },
    )

    private fun cards(debug: Boolean = true, device: String = "tr-TR") =
        CardRepositoryImpl(db.databases, io, languages(debug, device))

    private suspend fun store(language: ClueLanguage?) = settings.update { it.copy(clueLanguage = language) }

    @AfterTest
    fun close() = db.close()

    @Test
    fun `an English card comes with its English clue`() = runTest(io) {
        store(en)

        val pool = cards().wheelPool(Level.A1, CategoryId.MIXED)

        assertEquals(listOf("a1-apple", "a1-kitchen"), pool.map { it.id.value })
        assertEquals("apple clue", pool.first().clue)
    }

    @Test
    fun `a stored language this release build doesn't offer is an error, never Turkish`() = runTest(io) {
        store(en)
        val repository = cards(debug = false)

        val error = assertFailsWith<ClueLanguageUnavailableException> { repository.wheelPool(Level.A1) }
        assertEquals(en, error.language)
        assertEquals(listOf(tr), error.available)
        assertFailsWith<ClueLanguageUnavailableException> { repository.levelCards() }
        assertFailsWith<ClueLanguageUnavailableException> { repository.cards(listOf(CardId("a1-apple"))) }
        val packs = ExamPackRepositoryImpl(db.databases, io, languages(debug = false))
        assertFailsWith<ClueLanguageUnavailableException> { packs.cards(ExamPackId("toefl")) }
    }

    @Test
    fun `a stored language missing from the content is an error in debug builds too`() = runTest(io) {
        store(ClueLanguage("de"))

        assertFailsWith<ClueLanguageUnavailableException> { cards(debug = true).wheelPool(Level.A1) }
    }

    @Test
    fun `the language is read per query, and the level card cache is kept per language`() = runTest(io) {
        val repository = cards()
        store(tr)
        assertEquals("ipucu apple", repository.levelCards().first().clue)

        store(en)
        assertEquals("apple clue", repository.levelCards().first().clue)
        assertEquals("apple clue", repository.wheelPool(Level.A1).first().clue)
    }

    @Test
    fun `an explicit language wins over the setting, as a saved game needs`() = runTest(io) {
        store(tr)
        val repository = cards()

        assertEquals("apple clue", repository.cards(listOf(CardId("a1-apple")), en).single().clue)
        assertEquals("apple clue", repository.levelCards(en).first().clue)
        assertEquals("ipucu apple", repository.levelCards().first().clue)
        val packs = ExamPackRepositoryImpl(db.databases, io, languages())
        assertEquals("exam clue", packs.cards(ExamPackId("toefl"), en).single().card.clue)
        assertEquals("ipucu exam", packs.cards(ExamPackId("toefl")).single().card.clue)
    }

    @Test
    fun `release builds offer shipping languages only, debug builds dev languages too`() = runTest(io) {
        assertEquals(listOf(tr), languages(debug = false).available())
        assertEquals(listOf(tr, en), languages(debug = true).available())
    }

    @Test
    fun `without a stored language the relevant-language rule applies and nothing is stored`() = runTest(io) {
        store(null)

        assertEquals(tr, languages(debug = true, device = "tr-TR").current())
        assertEquals(en, languages(debug = true, device = "en-US").current())
        // Release: English is not offered yet, so an English device gets the only shipping language.
        assertEquals(tr, languages(debug = false, device = "en-US").current())
        assertEquals(null, settings.settings.value.clueLanguage)
    }

    @Test
    fun `with English shipping a release build offers both and a fresh install follows the device language`() =
        runTest(io) {
            val shipping = TestDatabases(
                io = io,
                cards = listOf(card("a1-kitchen", "KITCHEN")),
                clueLanguages = mapOf("tr" to true, "en" to true),
            )
            fun release(device: String) = ClueLanguageRepositoryImpl(
                shipping.databases,
                io,
                settings,
                FeatureFlags(devClueLanguages = false),
                DeviceLanguage { device },
            )
            store(null)

            assertEquals(setOf(tr, en), release("tr-TR").available().toSet())
            assertEquals(tr, release("tr-TR").current())
            assertEquals(en, release("en-US").current())
            assertEquals(en, release("en-GB").current())
            // No clues in the device language: the target language (English), not Turkish.
            assertEquals(en, release("fr-FR").current())
            // A stored Turkish (every pre-1.2 install, 2.17) is kept on an English device.
            store(tr)
            assertEquals(tr, release("en-US").current())
            shipping.close()
        }

    @Test
    fun `a stored language is used as stored`() = runTest(io) {
        settings.update { Settings(clueLanguage = tr) }

        assertEquals(tr, languages(debug = true, device = "en-US").current())
    }

    @Test
    fun `a language with content files is offered with no code change`() = runTest(io) {
        // Task 2.12: "da" is in no code table; its clue_language row and sample clue are enough.
        val danish = ClueLanguage("da")
        val content = TestDatabases(
            io = io,
            cards = listOf(
                FixtureCard("a1-kitchen", "KITCHEN", otherClues = mapOf("da" to ("et rum til madlavning" to null))),
                FixtureCard("a1-apple", "APPLE", otherClues = mapOf("da" to ("en rund frugt" to null))),
            ),
            clueLanguages = mapOf("tr" to true, "da" to false),
        )
        try {
            fun repository(debug: Boolean) = ClueLanguageRepositoryImpl(
                content.databases,
                io,
                settings,
                FeatureFlags(devClueLanguages = debug),
                DeviceLanguage {
                    "da-DK"
                },
            )

            assertEquals(listOf(tr, danish), repository(debug = true).available())
            assertEquals(listOf(tr), repository(debug = false).available())
            assertEquals(danish, repository(debug = true).current())
            store(danish)
            val apple = CardRepositoryImpl(content.databases, io, repository(debug = true)).wheelPool(Level.A1).first()
            assertEquals("en rund frugt", apple.clue)
        } finally {
            content.close()
        }
    }

    @Test
    fun `a dev language without the sample card's clue is not offered`() = runTest(io) {
        val content = TestDatabases(
            io = io,
            cards = listOf(
                FixtureCard("a1-kitchen", "KITCHEN"),
                FixtureCard("a1-apple", "APPLE", otherClues = mapOf("en" to ("a round fruit" to null))),
            ),
            clueLanguages = mapOf("tr" to true, "en" to false),
        )
        try {
            val repository =
                ClueLanguageRepositoryImpl(
                    content.databases,
                    io,
                    settings,
                    FeatureFlags(devClueLanguages = true),
                    DeviceLanguage {
                        "en"
                    },
                )

            assertEquals(listOf(tr), repository.available())
        } finally {
            content.close()
        }
    }
}
