package dev.talhabayhan.lexi.core.domain.settings

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LanguageNamesTest {
    @Test
    fun endonyms_areEachLanguagesOwnName() {
        assertEquals("Türkçe", LanguageNames.endonym(ClueLanguage.TR))
        assertEquals("English", LanguageNames.endonym(ClueLanguage.EN))
        assertEquals("Deutsch", LanguageNames.endonym(ClueLanguage("de")))
    }

    @Test
    fun unknownCode_fallsBackToTheCode() {
        assertNull(LanguageNames.endonym(ClueLanguage("da")))
        assertEquals("DA", LanguageNames.endonymOrCode(ClueLanguage("da")))
        assertEquals("Español", LanguageNames.endonymOrCode(ClueLanguage("es")))
    }

    @Test
    fun everyCode_isAValidClueLanguageWithANonEmptyName() {
        assertTrue(LanguageNames.codes.containsAll(listOf("tr", "en")))
        LanguageNames.codes.forEach { code ->
            val language = ClueLanguage(code)
            assertTrue(LanguageNames.endonymOrCode(language).isNotBlank(), code)
        }
    }
}
