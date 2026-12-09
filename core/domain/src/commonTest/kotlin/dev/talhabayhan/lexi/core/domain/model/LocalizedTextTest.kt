package dev.talhabayhan.lexi.core.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LocalizedTextTest {
    private val names = linkedMapOf("tr" to "Ev", "en" to "Home")

    @Test
    fun `the requested language wins`() {
        assertEquals("Ev", names.forLanguage("tr"))
        assertEquals("Home", names.forLanguage("en"))
    }

    @Test
    fun `an unknown language falls back to English`() {
        assertEquals("Home", names.forLanguage("de"))
    }

    @Test
    fun `without English the first row is used`() {
        assertEquals("Haus", linkedMapOf("de" to "Haus", "tr" to "Ev").forLanguage("fr"))
    }

    @Test
    fun `a blank requested row falls back to English before any other row`() {
        assertEquals("Home", linkedMapOf("de" to " ", "tr" to "Ev", "en" to "Home").forLanguage("de"))
    }

    @Test
    fun `a blank text counts as missing`() {
        assertEquals("Home", linkedMapOf("tr" to " ", "en" to "Home").forLanguage("tr"))
    }

    @Test
    fun `no rows give an empty text`() {
        assertEquals("", emptyMap<String, String>().forLanguage("tr"))
    }

    @Test
    fun `a category picks its name by language`() {
        val category = Category(CategoryId("home"), names, setOf(Level.A1), sort = 1, isPro = false)
        assertEquals("Ev", category.name("tr"))
        assertEquals("Home", category.name("fr"))
    }

    @Test
    fun `a pack with no clue languages is offered in every language`() {
        val pack = ExamPack(ExamPackId("toefl"), isPro = true, sort = 0)
        assertTrue(pack.isOfferedIn("tr"))
        assertTrue(pack.isOfferedIn("de"))
    }

    @Test
    fun `a pack with clue languages is offered only in them`() {
        val pack = ExamPack(ExamPackId("lgs"), isPro = false, sort = 0, clueLanguages = setOf("tr"))
        assertTrue(pack.isOfferedIn("tr"))
        assertFalse(pack.isOfferedIn("en"))
    }

    @Test
    fun `a pack picks title and description by language`() {
        val pack = ExamPack(
            ExamPackId("lgs"),
            isPro = false,
            sort = 0,
            titles = mapOf("tr" to "LGS İngilizce", "en" to "LGS English"),
            descriptions = mapOf("tr" to "8. sınıf"),
        )
        assertEquals("LGS İngilizce", pack.title("tr"))
        assertEquals("LGS English", pack.title("de"))
        assertEquals("8. sınıf", pack.description("tr"))
        assertEquals("", pack.description("en"))
    }
}
