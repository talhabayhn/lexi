package dev.talhabayhan.lexi.feature.onboarding

import com.github.takahirom.roborazzi.captureRoboImage
import dev.talhabayhan.lexi.core.designsystem.theme.LexiTheme
import dev.talhabayhan.lexi.core.designsystem.theme.LexiViewport
import dev.talhabayhan.lexi.core.domain.platform.DeviceLanguage
import dev.talhabayhan.lexi.core.domain.repository.ClueLanguageRepository
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguage
import dev.talhabayhan.lexi.core.domain.settings.LoadClueLanguageChoices
import dev.talhabayhan.lexi.core.testing.FakeCardRepository
import dev.talhabayhan.lexi.core.testing.FakeClueLanguageRepository
import dev.talhabayhan.lexi.core.testing.FakeExamPackRepository
import dev.talhabayhan.lexi.core.testing.testCard
import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.assertEquals

/**
 * End-to-end English check, step 1 (ROADMAP 1.2 Phase 4): a build offering the clue languages {tr, en}. The picker's
 * choices come from the real [LoadClueLanguageChoices] over the content's sample clues, as `OnboardingViewModel`
 * reads them: an English device gets the single English card, a Turkish device the two cards. The next steps are in
 * `feature:game`, `feature:home` and `feature:notebook` (`EnglishCourseScreenshotTest`).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "en-w390dp-h844dp-xhdpi")
class EnglishCourseScreenshotTest {

    private fun picker(deviceTag: String): OnboardingUiState = runBlocking {
        val cards = FakeCardRepository(listOf(testCard("KITCHEN", id = ClueLanguageRepository.SAMPLE_CARD.value)))
        cards.cluesByLanguage[ClueLanguage.TR to ClueLanguageRepository.SAMPLE_CARD] = "yemek pişirilen ev bölümü"
        cards.cluesByLanguage[ClueLanguage.EN to ClueLanguageRepository.SAMPLE_CARD] =
            "the room in a house where you cook food"
        val languages = FakeClueLanguageRepository(available = listOf(ClueLanguage.TR, ClueLanguage.EN))
        val choices =
            LoadClueLanguageChoices(languages, cards, FakeExamPackRepository(), DeviceLanguage { deviceTag })()
        OnboardingUiState(clueStep = ClueStepState.Picker(choices, checkNotNull(choices.effective(null))))
    }

    @Test
    fun englishDeviceGetsOneEnglishCard() {
        val state = picker("en-US")
        val step = state.clueStep as ClueStepState.Picker
        assertEquals(ClueLanguage.EN, step.selected)
        assertEquals(listOf(ClueLanguage.EN), step.choices.cards(step.selected).map { it.language })
        capture("EnglishCourse1Onboarding", state)
    }

    @Test
    @Config(qualifiers = "tr-w390dp-h844dp-xhdpi")
    fun turkishDeviceGetsTwoCards() {
        val state = picker("tr-TR")
        val step = state.clueStep as ClueStepState.Picker
        assertEquals(ClueLanguage.TR, step.selected)
        assertEquals(listOf(ClueLanguage.TR, ClueLanguage.EN), step.choices.cards(step.selected).map { it.language })
        capture("EnglishCourse1OnboardingTrDevice", state)
    }

    private fun capture(name: String, state: OnboardingUiState) {
        captureRoboImage("src/androidHostTest/screenshots/$name.png") {
            LexiTheme(reducedMotion = false) {
                LexiViewport { OnboardingScreen(state = state, onIntent = {}) }
            }
        }
    }
}
