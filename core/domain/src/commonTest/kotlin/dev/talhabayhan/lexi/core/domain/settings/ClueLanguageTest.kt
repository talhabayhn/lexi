package dev.talhabayhan.lexi.core.domain.settings

import dev.talhabayhan.lexi.core.domain.game.GameConfig
import dev.talhabayhan.lexi.core.domain.game.GameMode
import dev.talhabayhan.lexi.core.domain.game.SavedGame
import dev.talhabayhan.lexi.core.domain.game.SavedGameCodec
import dev.talhabayhan.lexi.core.domain.model.Level
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull

class ClueLanguageTest {
    private val tr = ClueLanguage.TR
    private val en = ClueLanguage.EN
    private val de = ClueLanguage("de")

    @Test
    fun code_isALowercaseIsoCode() {
        assertEquals("tr", tr.code)
        assertEquals(ClueLanguage("de"), de)
        assertFailsWith<IllegalArgumentException> { ClueLanguage("TR") }
        assertFailsWith<IllegalArgumentException> { ClueLanguage("") }
        assertFailsWith<IllegalArgumentException> { ClueLanguage("en-US") }
        assertNull(ClueLanguage.ofCodeOrNull("TR"))
        assertNull(ClueLanguage.ofCodeOrNull(null))
        assertEquals(en, ClueLanguage.ofCodeOrNull("en"))
    }

    @Test
    fun localeTag_givesItsLanguagePart() {
        assertEquals(tr, ClueLanguage.ofLocaleTagOrNull("tr-TR"))
        assertEquals(en, ClueLanguage.ofLocaleTagOrNull("en_US"))
        assertEquals(ClueLanguage("pt"), ClueLanguage.ofLocaleTagOrNull("PT-br"))
        assertNull(ClueLanguage.ofLocaleTagOrNull(""))
        assertNull(ClueLanguage.ofLocaleTagOrNull("und-1"))
    }

    @Test
    fun resolve_keepsAnAvailableStoredLanguage() {
        assertEquals(en, resolveClueLanguage(en, listOf(tr, en), deviceLanguageTag = "tr-TR", target = en))
        assertEquals(tr, resolveClueLanguage(tr, listOf(tr, en), deviceLanguageTag = "de-DE", target = en))
    }

    @Test
    fun resolve_withoutAStoredLanguage_prefersTheDeviceLanguage() {
        assertEquals(tr, resolveClueLanguage(null, listOf(en, tr), deviceLanguageTag = "tr-TR", target = en))
        assertEquals(de, resolveClueLanguage(null, listOf(tr, en, de), deviceLanguageTag = "de_AT", target = en))
    }

    @Test
    fun resolve_fallsBackToTheTargetLanguage_thenToTheFirstAvailable() {
        assertEquals(en, resolveClueLanguage(null, listOf(tr, en), deviceLanguageTag = "ja-JP", target = en))
        // Release today: only Turkish ships, so an English device still gets Turkish.
        assertEquals(tr, resolveClueLanguage(null, listOf(tr), deviceLanguageTag = "en-US", target = en))
        assertEquals(tr, resolveClueLanguage(null, listOf(tr), deviceLanguageTag = "", target = en))
    }

    @Test
    fun resolve_replacesAStoredLanguageThatIsNoLongerAvailable() {
        // The player closed the clue-language sheet without a choice (owner decision 1).
        assertEquals(tr, resolveClueLanguage(de, listOf(tr, en), deviceLanguageTag = "tr-TR", target = en))
        assertEquals(en, resolveClueLanguage(de, listOf(tr, en), deviceLanguageTag = "de-DE", target = en))
    }

    @Test
    fun resolve_withNothingAvailable_isNull() {
        assertNull(resolveClueLanguage(tr, emptyList(), deviceLanguageTag = "tr-TR", target = en))
    }

    @Test
    fun unavailableError_namesTheLanguage() {
        val error = ClueLanguageUnavailableException(de, listOf(tr))

        assertEquals(de, error.language)
        assertEquals("clue language 'de' is not available (available: tr)", error.message)
    }

    @Test
    fun savedGame_keepsItsLanguage_andOldSnapshotsReadAsTurkish() {
        val saved = SavedGame(
            seed = 1L,
            mode = GameMode.CLASSIC,
            level = Level.A1,
            slots = emptyList(),
            jokers = GameConfig().jokerStartPack,
        )
        val english = saved.copy(clueLanguage = en)

        assertEquals(english, SavedGameCodec.decodeOrNull(SavedGameCodec.encode(english)))
        assertEquals(en, english.clueLanguageOrLegacy)
        // A snapshot from before 1.2 has no language field and was played with Turkish clues.
        val old = checkNotNull(SavedGameCodec.decodeOrNull(SavedGameCodec.encode(saved)))
        assertNull(old.clueLanguage)
        assertEquals(tr, old.clueLanguageOrLegacy)
        assertFalse("clueLanguage" in SavedGameCodec.encode(saved))
    }
}
