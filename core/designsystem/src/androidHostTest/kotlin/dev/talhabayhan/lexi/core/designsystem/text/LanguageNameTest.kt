package dev.talhabayhan.lexi.core.designsystem.text

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.runComposeUiTest
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguage
import dev.talhabayhan.lexi.core.domain.settings.LanguageNames
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class LanguageNameTest {
    @Test
    fun `every language of the endonym table has a name resource`() {
        assertEquals(LanguageNames.codes, languageNameResources.keys)
    }

    @Test
    @Config(sdk = [36], qualifiers = "tr")
    fun `names are in Turkish for a Turkish UI`() = runComposeUiTest {
        var names = emptyList<String>()
        setContent { names = listOf("tr", "en", "de").map { languageName(ClueLanguage(it)) } }

        assertEquals(listOf("Türkçe", "İngilizce", "Almanca"), names)
    }

    @Test
    @Config(sdk = [36], qualifiers = "en")
    fun `names are in English for an English UI`() = runComposeUiTest {
        var names = emptyList<String>()
        setContent { names = listOf("tr", "en", "de").map { languageName(ClueLanguage(it)) } }

        assertEquals(listOf("Turkish", "English", "German"), names)
    }

    @Test
    @Config(sdk = [36], qualifiers = "en")
    fun `a code without a resource shows its capitalised code`() = runComposeUiTest {
        var name = ""
        setContent { name = languageName(ClueLanguage("da")) }

        assertEquals("DA", name)
    }
}
