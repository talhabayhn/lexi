package dev.talhabayhan.lexi.core.domain.text

import dev.talhabayhan.lexi.core.domain.settings.ClueLanguage
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class SearchFoldingTest {
    private val tr = ClueLanguage.TR
    private val en = ClueLanguage.EN

    @Test
    fun `Turkish folding maps dotted and dotless i to plain i`() {
        assertEquals("istanbul", SearchFolding.fold("İstanbul", tr))
        assertEquals("ilik", SearchFolding.fold("ILIK", tr))
        assertEquals("ilik", SearchFolding.fold("ılık", tr))
    }

    @Test
    fun `Turkish folding keeps the other Turkish letters`() {
        assertEquals("iğne şeker çay", SearchFolding.fold("İĞNE Şeker ÇAY", tr))
    }

    @Test
    fun `English folding only lowercases`() {
        assertEquals("island", SearchFolding.fold("ISLAND", en))
        assertEquals("island", SearchFolding.fold("Island", en))
    }

    @Test
    fun `English folding does not merge dotless i with i`() {
        assertNotEquals(SearchFolding.fold("ılık", en), SearchFolding.fold("ilik", en))
    }

    @Test
    fun `a language without its own rule only lowercases`() {
        assertEquals("ısı", SearchFolding.fold("ısı", ClueLanguage("de")))
        assertEquals("island", SearchFolding.fold("ISLAND", ClueLanguage("de")))
    }

    @Test
    fun `folding is idempotent`() {
        listOf(tr, en).forEach { language ->
            val once = SearchFolding.fold("İĞNE Iron ılık", language)
            assertEquals(once, SearchFolding.fold(once, language))
        }
    }
}
