package dev.talhabayhan.lexi.feature.home

import com.github.takahirom.roborazzi.captureRoboImage
import dev.talhabayhan.lexi.core.designsystem.theme.LexiTheme
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguage
import dev.talhabayhan.lexi.core.domain.settings.CourseClueLanguage
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * End-to-end English check (ROADMAP 1.2 Phase 4), step 3: Home on an English device in an English course (clue
 * languages {tr, en}, English chosen). The invite text is checked in `HomeScreenBehaviourTest`.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "en-w390dp-h844dp-xhdpi")
class EnglishCourseScreenshotTest {

    @Test
    fun home() {
        val state = HomeSampleState.copy(courseClueLanguage = CourseClueLanguage(ClueLanguage.EN, isTarget = true))
        captureRoboImage("src/androidHostTest/screenshots/EnglishCourse3Home.png") {
            LexiTheme(reducedMotion = false) { HomeScreen(state = state, onIntent = {}) }
        }
    }
}
