package dev.talhabayhan.lexi.feature.settings

import androidx.compose.runtime.Composable
import com.github.takahirom.roborazzi.captureRoboImage
import dev.talhabayhan.lexi.core.designsystem.theme.LexiTheme
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguage
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguageChoice
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguageChoices
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguagePack
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The settings DİL section with the clue language picker and its sheet, against
 * `docs/design/screens/26-settings-clue-language-sheet.png` (TR UI) and `26b-…-en.png` (EN UI): English and Turkish
 * offered, English stored; the TR sheet also names the LGS pack (a pack tied to the UI language alone).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "tr-w390dp-h844dp-xhdpi")
class ClueLanguageScreenshotTest {
    private val en = ClueLanguage.EN
    private val tr = ClueLanguage.TR
    private val lgs = ClueLanguagePack(mapOf("tr" to "LGS", "en" to "LGS English"), tr)

    private val choices = ClueLanguageChoices(
        all = listOf(
            ClueLanguageChoice(en, "the room where you cook food", isTarget = true),
            ClueLanguageChoice(tr, "yemek pişirilen ev bölümü", isTarget = false),
        ),
        relevant = listOf(en, tr),
        packs = listOf(lgs),
    )
    private val page = SettingsUiState(clueChoices = choices, storedClueLanguage = en)
    private val sheet = page.copy(clueSheetVisible = true)

    @Test
    fun pickerRows() = capture("SettingsClueLanguage", page)

    @Test
    fun sheet() = capture("SettingsClueLanguageSheet", sheet)

    @Test
    @Config(qualifiers = "en-w390dp-h844dp-xhdpi")
    fun pickerRowsEn() = capture("SettingsClueLanguageEn", page)

    @Test
    @Config(qualifiers = "en-w390dp-h844dp-xhdpi")
    fun sheetEn() = capture("SettingsClueLanguageSheetEn", sheet)

    @Test
    @Config(qualifiers = "tr-w320dp-h568dp-xhdpi")
    fun sheet320() = capture("SettingsClueLanguageSheet_w320h568", sheet)

    @Test
    @Config(qualifiers = "tr-w390dp-h844dp-xhdpi", fontScale = 2.0f)
    fun sheetFontScale200() = capture("SettingsClueLanguageSheet_fontScale200", sheet)

    private fun capture(name: String, state: SettingsUiState) = capture(name) {
        SettingsScreen(state = state, onIntent = {})
    }

    private fun capture(name: String, content: @Composable () -> Unit) {
        captureRoboImage("src/androidHostTest/screenshots/$name.png") {
            LexiTheme(reducedMotion = false, content = content)
        }
    }
}
