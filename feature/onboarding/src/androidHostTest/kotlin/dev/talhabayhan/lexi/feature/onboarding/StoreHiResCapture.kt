package dev.talhabayhan.lexi.feature.onboarding

import com.github.takahirom.roborazzi.captureRoboImage
import dev.talhabayhan.lexi.core.designsystem.theme.LexiTheme
import dev.talhabayhan.lexi.core.designsystem.theme.LexiViewport
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguage
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguageChoice
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguageChoices
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * High-resolution source for the Turkish store set (xxxhdpi = 4x, 1560 x 3376 px), not a regression test: onboarding
 * step 1 as a Turkish device sees it in 1.2, Türkçe and English cards with the `a1-kitchen` clues from the content
 * (`content/cards/A1/sample.csv`, `content/clues/en/A1`). Shows that the clue language is a choice
 * (`docs/store/conversion-1.2.md`). Written to `build/store-hires/tr/`; runs only with `LEXI_STORE_FOOTAGE=1`.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "tr-w390dp-h844dp-xxxhdpi")
class StoreHiResCapture {
    @Before
    fun onlyForStore() = assumeTrue(System.getenv("LEXI_STORE_FOOTAGE") == "1")

    @Test
    fun clueLanguageTr() {
        val choices = ClueLanguageChoices(
            all = listOf(
                ClueLanguageChoice(ClueLanguage.TR, "yemek pişirilen ev bölümü", isTarget = false),
                ClueLanguageChoice(ClueLanguage.EN, "the room in a house where you cook food", isTarget = true),
            ),
            relevant = listOf(ClueLanguage.TR, ClueLanguage.EN),
        )
        val state = OnboardingUiState(clueStep = ClueStepState.Picker(choices, ClueLanguage.TR, false))
        captureRoboImage("build/store-hires/tr/ClueLanguage.png") {
            LexiTheme(reducedMotion = false) {
                LexiViewport { OnboardingScreen(state = state, onIntent = {}) }
            }
        }
    }
}
