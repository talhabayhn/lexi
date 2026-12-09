package dev.talhabayhan.lexi.core.domain.settings

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AppLanguageTest {
    @Test
    fun `language enum maps to the right locale tags`() {
        assertNull(AppLanguage.SYSTEM.localeTag)
        assertEquals("tr", AppLanguage.TR.localeTag)
        assertEquals("en", AppLanguage.EN.localeTag)
    }

    @Test
    fun `a chosen language wins over the device language`() {
        assertEquals("tr", AppLanguage.TR.languageCode("en-US"))
        assertEquals("en", AppLanguage.EN.languageCode("tr-TR"))
    }

    @Test
    fun `the system language follows the device language`() {
        assertEquals("tr", AppLanguage.SYSTEM.languageCode("tr-TR"))
        assertEquals("tr", AppLanguage.SYSTEM.languageCode("tr"))
        assertEquals("en", AppLanguage.SYSTEM.languageCode("en-US"))
        assertEquals("de", AppLanguage.SYSTEM.languageCode("de_DE"))
    }

    @Test
    fun `an undetermined device language falls back to English`() {
        assertEquals("en", AppLanguage.SYSTEM.languageCode("und"))
        assertEquals("en", AppLanguage.SYSTEM.languageCode(""))
    }
}
