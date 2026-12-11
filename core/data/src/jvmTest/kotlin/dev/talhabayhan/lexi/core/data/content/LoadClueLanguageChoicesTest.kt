package dev.talhabayhan.lexi.core.data.content

import dev.talhabayhan.lexi.core.data.testing.ContentFixture.FixtureCard
import dev.talhabayhan.lexi.core.data.testing.ContentFixture.FixturePack
import dev.talhabayhan.lexi.core.data.testing.TestDatabases
import dev.talhabayhan.lexi.core.domain.config.FeatureFlags
import dev.talhabayhan.lexi.core.domain.platform.DeviceLanguage
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguage
import dev.talhabayhan.lexi.core.domain.settings.LoadClueLanguageChoices
import dev.talhabayhan.lexi.core.testing.FakeSettingsRepository
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Phase 2C-2: the picker's data comes from the content alone (no per-language code or strings). */
class LoadClueLanguageChoicesTest {
    private val io = StandardTestDispatcher()
    private val tr = ClueLanguage.TR
    private val en = ClueLanguage.EN

    private val db = TestDatabases(
        io = io,
        cards = listOf(
            FixtureCard("a1-kitchen", "KITCHEN", otherClues = mapOf("en" to ("the room where you cook food" to null))),
            FixtureCard("a1-apple", "APPLE", otherClues = mapOf("en" to ("a round fruit" to null))),
            FixtureCard("b1-exam", "EXAM", level = "B1", packOnly = true),
        ),
        packs = listOf(
            FixturePack("lgs", "LGS", sort = 1, cards = mapOf("b1-exam" to null), clueLanguages = "tr"),
            FixturePack("toefl", "TOEFL", sort = 2, cards = mapOf("b1-exam" to null)),
        ),
        clueLanguages = mapOf("tr" to true, "en" to false),
    )

    /** The fixture packs are Pro ones, so [pro] decides whether the build lists them. */
    private fun load(debug: Boolean = true, device: String = "tr-TR", pro: Boolean = true): LoadClueLanguageChoices {
        val flags = FeatureFlags(devClueLanguages = debug, proEnabled = pro)
        val deviceLanguage = DeviceLanguage { device }
        val languages = ClueLanguageRepositoryImpl(db.databases, io, FakeSettingsRepository(), flags, deviceLanguage)
        return LoadClueLanguageChoices(
            clueLanguages = languages,
            cards = CardRepositoryImpl(db.databases, io, languages),
            examPacks = ExamPackRepositoryImpl(db.databases, io, languages),
            deviceLanguage = deviceLanguage,
            flags = flags,
        )
    }

    @AfterTest
    fun close() = db.close()

    @Test
    fun `every offered language comes with the sample card's clue read from the content`() = runTest(io) {
        val choices = load()()

        assertEquals(listOf(tr, en), choices.all.map { it.language })
        assertEquals("ipucu kitchen", choices.choice(tr)?.sample)
        assertEquals("the room where you cook food", choices.choice(en)?.sample)
        assertEquals(listOf(false, true), choices.all.map { it.isTarget })
        assertTrue(choices.offersChoice)
    }

    @Test
    fun `the preview chip's letter is the wheel letter of the sample card`() = runTest(io) {
        val other = TestDatabases(
            io = io,
            cards = listOf(
                FixtureCard(
                    "a1-kitchen",
                    "KITCHEN",
                    letter = 'I',
                    rule = "CONTAINS",
                    otherClues = mapOf("en" to ("the room where you cook food" to null)),
                ),
            ),
            clueLanguages = mapOf("tr" to true, "en" to false),
        )
        val flags = FeatureFlags(devClueLanguages = true)
        val deviceLanguage = DeviceLanguage { "tr-TR" }
        val languages = ClueLanguageRepositoryImpl(other.databases, io, FakeSettingsRepository(), flags, deviceLanguage)
        val loader = LoadClueLanguageChoices(
            clueLanguages = languages,
            cards = CardRepositoryImpl(other.databases, io, languages),
            examPacks = ExamPackRepositoryImpl(other.databases, io, languages),
            deviceLanguage = deviceLanguage,
            flags = flags,
        )

        assertEquals(listOf('I', 'I'), loader().all.map { it.sampleLetter })
        other.close()
    }

    @Test
    fun `a Turkish device sees Turkish then English cards, an English device the English one`() = runTest(io) {
        assertEquals(listOf(tr, en), load(device = "tr-TR")().relevant)
        assertEquals(listOf(en), load(device = "en-US")().relevant)
        assertEquals(listOf(en), load(device = "fr-FR")().relevant)
    }

    @Test
    fun `the sheet lists the device language first`() = runTest(io) {
        assertEquals(listOf(en, tr), load(device = "en-US")().all.map { it.language })
        assertEquals(listOf(tr, en), load(device = "tr-TR")().all.map { it.language })
    }

    @Test
    fun `a release build offers one language, so no choice and no pack note`() = runTest(io) {
        val choices = load(debug = false)()

        assertEquals(listOf(tr), choices.all.map { it.language })
        assertFalse(choices.offersChoice)
        assertTrue(choices.packs.isEmpty())
        // Nothing to preview with one language: no sample is read.
        assertNull(choices.all.single().sample)
    }

    @Test
    fun `the 1_2 release build ships English too, so it offers the choice and picks by device language`() =
        runTest(io) {
            val shipping = TestDatabases(
                io = io,
                cards = listOf(
                    FixtureCard(
                        "a1-kitchen",
                        "KITCHEN",
                        otherClues = mapOf("en" to ("the room where you cook food" to null)),
                    ),
                ),
                clueLanguages = mapOf("tr" to true, "en" to true),
            )
            fun release(device: String): LoadClueLanguageChoices {
                val flags = FeatureFlags(devClueLanguages = false, proEnabled = false)
                val deviceLanguage = DeviceLanguage { device }
                val languages =
                    ClueLanguageRepositoryImpl(shipping.databases, io, FakeSettingsRepository(), flags, deviceLanguage)
                return LoadClueLanguageChoices(
                    clueLanguages = languages,
                    cards = CardRepositoryImpl(shipping.databases, io, languages),
                    examPacks = ExamPackRepositoryImpl(shipping.databases, io, languages),
                    deviceLanguage = deviceLanguage,
                    flags = flags,
                )
            }

            val turkish = release("tr-TR")()
            // The picker shows in onboarding and Settings (no flag: two languages offered).
            assertTrue(turkish.offersChoice)
            assertEquals(listOf(tr, en), turkish.relevant)
            assertEquals(tr, turkish.fallback)
            assertEquals("the room where you cook food", turkish.choice(en)?.sample)
            val english = release("en-US")()
            assertEquals(listOf(en), english.relevant)
            assertEquals(en, english.fallback)
            assertEquals(en, release("de-DE")().fallback)
            shipping.close()
        }

    @Test
    fun `only a pack tied to exactly one clue language is listed for the pack note`() = runTest(io) {
        val choices = load()()

        assertEquals(listOf(tr), choices.packs.map { it.language })
        assertEquals("LGS", choices.packs.single().title("tr"))
        assertEquals(tr, choices.packNote("tr")?.language)
        assertNull(choices.packNote("en"))
    }

    @Test
    fun `a Pro pack the build does not list is not named in the pack note`() = runTest(io) {
        assertTrue(load(pro = false)().packs.isEmpty())
    }
}
