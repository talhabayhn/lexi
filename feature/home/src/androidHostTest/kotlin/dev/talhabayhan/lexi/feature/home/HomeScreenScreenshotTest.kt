package dev.talhabayhan.lexi.feature.home

import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.RoborazziTaskType
import com.github.takahirom.roborazzi.captureRoboImage
import dev.talhabayhan.lexi.core.designsystem.theme.LexiTheme
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguage
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguageChoice
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguageChoices
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The video-flow Home at the size of `drafts/video-flow/home_v5.png` (390 × 844dp, xhdpi = 2×). Goldens are recorded on
 * CI (`screenshots-record`), never on macOS.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "tr-w390dp-h844dp-xhdpi")
class HomeScreenScreenshotTest {

    @Test
    fun designSample() = capture("HomeScreen", HomeSampleState)

    @Test
    fun homePreview() {
        // A review aid, not a golden: always written, never compared (verify has no reference for it).
        captureRoboImage("build/art-previews/home.png", roborazziOptions = PreviewOnly) {
            LexiTheme(reducedMotion = false) { HomeScreen(state = HomeSampleState, onIntent = {}) }
        }
    }

    @Test
    fun nothingPlayedYet() = capture("HomeScreenEmpty", HomeUiState())

    @Test
    fun dailyAlreadyPlayed() = capture(
        "HomeScreenDailyPlayed",
        HomeSampleState.copy(
            dailyState = DailyCardState.AlreadyPlayed(score = 310, hoursUntilNext = 6, minutesUntilNext = 42),
        ),
    )

    @Test
    fun dailyUnavailable() =
        capture("HomeScreenDailyUnavailable", HomeSampleState.copy(dailyState = DailyCardState.Unavailable))

    @Test
    fun giftNotice() = capture(
        "HomeScreenDailyGiftNotice",
        HomeSampleState.copy(dailyGiftNotice = DailyGiftNotice(DailyGiftNoticeType.Combined, 2)),
    )

    /** The sheet over Home for a stored clue language this build lacks (`clue-language-notes.md` §3). */
    private val unavailableLanguage = HomeSampleState.copy(
        unavailableClueLanguage = UnavailableClueLanguage(
            choices = ClueLanguageChoices(
                all = listOf(
                    ClueLanguageChoice(ClueLanguage.TR, "yemek pişirilen ev bölümü", isTarget = false),
                    ClueLanguageChoice(ClueLanguage.EN, "the room where you cook food", isTarget = true),
                ),
                relevant = listOf(ClueLanguage.TR, ClueLanguage.EN),
            ),
            fallback = ClueLanguage.TR,
        ),
    )

    @Test
    fun clueLanguageUnavailable() = capture("HomeScreenClueLanguageUnavailable", unavailableLanguage)

    @Test
    @Config(qualifiers = "en-w390dp-h844dp-xhdpi")
    fun clueLanguageUnavailableEn() = capture("HomeScreenClueLanguageUnavailableEn", unavailableLanguage)

    @Test
    @Config(qualifiers = "tr-w320dp-h568dp-xhdpi")
    fun clueLanguageUnavailable_w320h568() = capture("HomeScreenClueLanguageUnavailable_w320h568", unavailableLanguage)

    @Test
    @Config(qualifiers = "en-w390dp-h844dp-xhdpi")
    fun english() = capture("HomeScreenEn", HomeSampleState)

    @Test
    @Config(qualifiers = "tr-w320dp-h568dp-xhdpi", fontScale = 2.0f)
    fun smallPhoneLargeFont() = capture("HomeScreen_w320h568_fontScale200", HomeSampleState)

    @Test
    @Config(qualifiers = "tr-w360dp-h640dp-xhdpi", fontScale = 1.3f)
    fun w360FontScale130() = capture("HomeScreen_w360h640_fontScale130", HomeSampleState)

    private fun capture(name: String, state: HomeUiState) {
        captureRoboImage("src/androidHostTest/screenshots/$name.png") {
            LexiTheme(reducedMotion = false) { HomeScreen(state = state, onIntent = {}) }
        }
    }
}

private val PreviewOnly = RoborazziOptions(taskType = RoborazziTaskType.Record)
