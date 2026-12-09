package dev.talhabayhan.lexi.feature.onboarding

import com.github.takahirom.roborazzi.captureRoboImage
import dev.talhabayhan.lexi.core.designsystem.theme.LexiTheme
import dev.talhabayhan.lexi.core.designsystem.theme.LexiViewport
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguage
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguageChoice
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguageChoices
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Step 1 with the clue language picker against `docs/design/screens/25-onboarding-clue-language.png` (device
 * Turkish: two cards, Turkish selected, "Başka bir dil seç ›" because a third language exists) and
 * `25b-onboarding-clue-language-en.png` (device English: one card under the compact illustration). The sample clues are
 * what the content returns for `a1-kitchen`.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "tr-w390dp-h844dp-xhdpi")
class ClueLanguageStepScreenshotTest {
    private val tr = ClueLanguage.TR
    private val en = ClueLanguage.EN
    private val fr = ClueLanguage("fr")

    private val kitchenTr = "yemek pişirilen ev bölümü"
    private val kitchenEn = "the room where you cook food"

    /** Turkish device: Türkçe and English cards, and French behind "choose another". */
    private val turkishDevice = ClueLanguageChoices(
        all = listOf(
            ClueLanguageChoice(tr, kitchenTr, isTarget = false),
            ClueLanguageChoice(en, kitchenEn, isTarget = true),
            ClueLanguageChoice(fr, "la pièce où l'on prépare les repas", isTarget = false),
        ),
        relevant = listOf(tr, en),
    )

    /** English device: one card; Turkish and French are behind "choose another". */
    private val englishDevice = ClueLanguageChoices(
        all = listOf(
            ClueLanguageChoice(en, kitchenEn, isTarget = true),
            ClueLanguageChoice(fr, "la pièce où l'on prépare les repas", isTarget = false),
            ClueLanguageChoice(tr, kitchenTr, isTarget = false),
        ),
        relevant = listOf(en),
    )

    private fun picker(choices: ClueLanguageChoices, selected: ClueLanguage, sheetVisible: Boolean = false) =
        OnboardingUiState(clueStep = ClueStepState.Picker(choices, selected, sheetVisible))

    private val twoCards = picker(turkishDevice, tr)
    private val oneCard = picker(englishDevice, en)

    @Test
    fun twoCards() = capture("OnboardingClueLanguage", twoCards)

    @Test
    fun twoCardsSecondSelected() = capture("OnboardingClueLanguageEnSelected", picker(turkishDevice, en))

    @Test
    @Config(qualifiers = "en-w390dp-h844dp-xhdpi")
    fun oneCardEn() = capture("OnboardingClueLanguageEn", oneCard)

    @Test
    fun oneCardTr() = capture("OnboardingClueLanguageSingleTr", picker(turkishDevice, fr))

    @Test
    fun sheet() = capture("OnboardingClueLanguageSheet", picker(turkishDevice, tr, sheetVisible = true))

    @Test
    @Config(qualifiers = "en-w390dp-h844dp-xhdpi")
    fun sheetEn() = capture("OnboardingClueLanguageSheetEn", picker(englishDevice, en, sheetVisible = true))

    @Test
    fun loading() = capture("OnboardingClueLanguageLoading", OnboardingUiState(clueStep = ClueStepState.Loading))

    @Test
    @Config(qualifiers = "tr-w320dp-h568dp-xhdpi")
    fun twoCards_w320h568() = capture("OnboardingClueLanguage_w320h568", twoCards)

    @Test
    @Config(qualifiers = "en-w320dp-h568dp-xhdpi")
    fun oneCard_w320h568() = capture("OnboardingClueLanguageEn_w320h568", oneCard)

    @Test
    @Config(qualifiers = "tr-w320dp-h568dp-xhdpi", fontScale = 2.0f)
    fun twoCards_w320h568FontScale200() = capture("OnboardingClueLanguage_w320h568_fontScale200", twoCards)

    @Test
    @Config(qualifiers = "tr-w390dp-h844dp-xhdpi", fontScale = 2.0f)
    fun twoCards_fontScale200() = capture("OnboardingClueLanguage_fontScale200", twoCards)

    @Test
    @Config(qualifiers = "en-w390dp-h844dp-xhdpi", fontScale = 2.0f)
    fun oneCard_fontScale200() = capture("OnboardingClueLanguageEn_fontScale200", oneCard)

    @Test
    @Config(qualifiers = "tr-w360dp-h640dp-xhdpi")
    fun twoCards_w360h640() = capture("OnboardingClueLanguage_w360h640", twoCards)

    private fun capture(name: String, state: OnboardingUiState) {
        captureRoboImage("src/androidHostTest/screenshots/$name.png") {
            LexiTheme(reducedMotion = false) {
                LexiViewport { OnboardingScreen(state = state, onIntent = {}) }
            }
        }
    }
}
