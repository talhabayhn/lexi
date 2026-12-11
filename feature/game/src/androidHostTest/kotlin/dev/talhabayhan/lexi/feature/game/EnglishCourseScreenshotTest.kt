package dev.talhabayhan.lexi.feature.game

import com.github.takahirom.roborazzi.captureRoboImage
import dev.talhabayhan.lexi.core.designsystem.theme.LexiTheme
import dev.talhabayhan.lexi.feature.game.result.ResultSamples
import dev.talhabayhan.lexi.feature.game.result.ResultScreen
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * End-to-end English check (ROADMAP 1.2 Phase 4), English device and clue language English: the level test with an
 * English clue, the game board with an English clue and the result with the English clues of the reviewed words
 * (`content/clues/en`). Onboarding, Home and the notebook are the other steps (`EnglishCourseScreenshotTest` there).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "en-w390dp-h844dp-xhdpi")
class EnglishCourseScreenshotTest {

    @Test
    fun levelTest() =
        captureGame("EnglishCourse2LevelTest", LevelTestSamples.midTestEnglish, LevelTestSamples.midTestClock)

    @Test
    fun gameBoard() = captureGame("EnglishCourse4Game", GameSamples.english, GameSamples.designClock)

    @Test
    fun result() {
        captureRoboImage("src/androidHostTest/screenshots/EnglishCourse5Result.png") {
            LexiTheme(reducedMotion = false) { ResultScreen(state = ResultSamples.english, onIntent = {}) }
        }
    }

    private fun captureGame(name: String, state: GameUiState, clock: GameClockUi) {
        captureRoboImage("src/androidHostTest/screenshots/$name.png") {
            LexiTheme(reducedMotion = false) { GameScreen(state = state, clock = { clock }, onIntent = {}) }
        }
    }
}
