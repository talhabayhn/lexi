package dev.talhabayhan.lexi.feature.notebook

import com.github.takahirom.roborazzi.captureRoboImage
import dev.talhabayhan.lexi.core.designsystem.theme.LexiTheme
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * End-to-end English check (ROADMAP 1.2 Phase 4), step 6: the notebook on an English device in an English course:
 * English definitions, the plain "Search words" hint, and the word detail without an example translation.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "en-w390dp-h844dp-xhdpi")
class EnglishCourseScreenshotTest {

    @Test
    fun notebook() = capture("EnglishCourse6Notebook", NotebookSampleEnglishState)

    @Test
    fun notebookDetail() =
        capture("EnglishCourse6NotebookDetail", NotebookSampleEnglishState.copy(detail = NotebookSampleEnglishDetail))

    private fun capture(name: String, state: NotebookUiState) {
        captureRoboImage("src/androidHostTest/screenshots/$name.png") {
            LexiTheme(reducedMotion = false) { NotebookScreen(state = state, onIntent = {}) }
        }
    }
}
