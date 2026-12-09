package dev.talhabayhan.lexi.core.domain.settings

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ClueLanguageChoicesTest {
    private val tr = ClueLanguage.TR
    private val en = ClueLanguage.EN
    private val fr = ClueLanguage("fr")
    private val de = ClueLanguage("de")

    @Test
    fun relevant_isTheDeviceLanguageThenTheTarget() {
        assertEquals(listOf(tr, en), relevantClueLanguages(listOf(en, tr), "tr-TR", target = en))
        assertEquals(listOf(fr, en), relevantClueLanguages(listOf(tr, en, fr), "fr-FR", target = en))
    }

    @Test
    fun relevant_collapsesDuplicates_andSkipsLanguagesNotAvailable() {
        assertEquals(listOf(en), relevantClueLanguages(listOf(tr, en), "en-US", target = en))
        // French device, no French clues yet: the target only.
        assertEquals(listOf(en), relevantClueLanguages(listOf(tr, en), "fr-FR", target = en))
        assertEquals(emptyList(), relevantClueLanguages(listOf(tr), "fr-FR", target = en))
    }

    @Test
    fun sheetOrder_isDevice_target_thenAlphabeticalByEndonym() {
        // Endonyms: Deutsch, English, Français, Türkçe.
        val available = listOf(tr, fr, de, en)
        assertEquals(listOf(tr, en, de, fr), clueLanguageSheetOrder(available, "tr-TR", target = en))
        assertEquals(listOf(en, de, fr, tr), clueLanguageSheetOrder(available, "en-GB", target = en))
        assertEquals(listOf(fr, en, de, tr), clueLanguageSheetOrder(available, "fr", target = en))
    }

    private fun choices(languages: List<ClueLanguage>, relevant: List<ClueLanguage> = languages) = ClueLanguageChoices(
        all = languages.map { ClueLanguageChoice(it, sample = "clue $it", isTarget = it == en) },
        relevant = relevant,
    )

    @Test
    fun offersChoice_needsTwoLanguages() {
        assertFalse(choices(listOf(tr)).offersChoice)
        assertFalse(choices(emptyList()).offersChoice)
        assertTrue(choices(listOf(tr, en)).offersChoice)
    }

    @Test
    fun cards_areTheRelevantLanguages_orOnlyAPickedOtherOne() {
        val all = choices(listOf(tr, en, fr), relevant = listOf(tr, en))
        assertEquals(listOf(tr, en), all.cards(selected = null).map { it.language })
        assertEquals(listOf(tr, en), all.cards(selected = en).map { it.language })
        // A pick from the sheet that is not a card replaces the cards by a single one.
        assertEquals(listOf(fr), all.cards(selected = fr).map { it.language })
    }

    @Test
    fun hasMoreThan_isTrueOnlyWhenTheListHoldsALanguageNotOnScreen() {
        val three = choices(listOf(tr, en, fr), relevant = listOf(tr, en))
        assertTrue(three.hasMoreThan(three.cards(null)))
        // The single card of a picked language leaves the others behind "choose another".
        assertTrue(three.hasMoreThan(three.cards(fr)))
        val two = choices(listOf(tr, en))
        assertFalse(two.hasMoreThan(two.cards(null)))
        val english = choices(listOf(en, tr), relevant = listOf(en))
        assertTrue(english.hasMoreThan(english.cards(null)))
    }

    @Test
    fun effective_isTheStoredLanguageWhenOffered_elseTheRelevantOne() {
        val all = choices(listOf(tr, en, fr), relevant = listOf(tr, en))
        assertEquals(fr, all.effective(fr))
        assertEquals(tr, all.effective(null))
        assertEquals(tr, all.effective(de))
        // Nothing relevant on this device: the first one offered.
        assertEquals(fr, choices(listOf(fr, tr), relevant = emptyList()).effective(null))
        assertNull(choices(emptyList()).effective(null))
    }

    @Test
    fun packNote_onlyForAPackTiedToTheUiLanguage() {
        val lgs = ClueLanguagePack(mapOf("tr" to "LGS", "en" to "LGS English"), tr)
        val withPack = choices(listOf(tr, en)).copy(packs = listOf(lgs))
        assertEquals(lgs, withPack.packNote("tr"))
        assertNull(withPack.packNote("en"))
        assertNull(choices(listOf(tr, en)).packNote("tr"))
    }

    @Test
    fun packTitle_followsTheUiLanguage() {
        val lgs = ClueLanguagePack(mapOf("tr" to "LGS İngilizce", "en" to "LGS English"), tr)
        assertEquals("LGS İngilizce", lgs.title("tr"))
        assertEquals("LGS English", lgs.title("de"))
    }
}
