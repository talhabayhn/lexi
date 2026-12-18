package dev.talhabayhan.lexi.feature.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.runComposeUiTest
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.RoborazziTaskType
import com.github.takahirom.roborazzi.captureRoboImage
import dev.talhabayhan.lexi.core.designsystem.theme.LexiTheme
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguage
import dev.talhabayhan.lexi.core.domain.settings.CourseClueLanguage
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Social reels footage (docs/social/reels.md), not a regression test: the home screen and its daily card at 3x in both
 * UI languages, for `tools/store-graphics/social_reels.py`. Clips go to `build/social-footage/<lang>/<name>/`
 * (`frame_NNNN.png`, `frames.txt` "index durationMs", `marks.txt`), stills to `build/social-
 * footage/<lang>/<name>.png`. Runs only with `LEXI_SOCIAL_FOOTAGE=1`.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "tr-w390dp-h844dp-xxhdpi")
class SocialFootageCapture {

    @Before
    fun onlyForSocial() = assumeTrue(System.getenv("LEXI_SOCIAL_FOOTAGE") == "1")

    @Test
    fun turkish() = capture("tr")

    @Test
    @Config(qualifiers = "en-w390dp-h844dp-xxhdpi")
    fun english() = capture("en")

    private fun capture(lang: String) {
        val home = if (lang == "en") {
            HomeSampleState.copy(
                courseClueLanguage = CourseClueLanguage(ClueLanguage.EN, isTarget = true),
                examPackTitles = emptyList(),
            )
        } else {
            HomeSampleState
        }
        still(lang, "Home") { HomeScreen(state = home, onIntent = {}) }
        val daily = DailyCardState.AlreadyPlayed(score = 310, hoursUntilNext = 6, minutesUntilNext = 42)
        val played = home.copy(dailyState = daily)
        still(lang, "HomeDailyPlayed") { HomeScreen(state = played, onIntent = {}) }
    }

    private fun still(lang: String, name: String, content: @Composable () -> Unit) {
        val path = "$ROOT/$lang/$name.png"
        captureRoboImage(path, roborazziOptions = RECORD) { LexiTheme(reducedMotion = false) { content() } }
    }

    /** Shows each state in turn: the change is captured every 33 ms for [ANIM_MS], then held as one frame. */
    private fun <S> clip(lang: String, name: String, states: List<Pair<S, Long>>, content: @Composable (S) -> Unit) =
        runComposeUiTest {
            val dir = File("$ROOT/$lang/$name")
            dir.mkdirs()
            dir.listFiles()?.forEach { it.delete() }
            mainClock.autoAdvance = false
            var state by mutableStateOf(states.first().first)
            setContent { LexiTheme(reducedMotion = false) { content(state) } }
            val frames = StringBuilder()
            val marks = StringBuilder()
            var frame = 0
            var elapsed = 0L
            fun shot(ms: Long) {
                mainClock.advanceTimeBy(ms)
                elapsed += ms
                val path = File(dir, "frame_%04d.png".format(frame)).path
                onRoot().captureRoboImage(path, roborazziOptions = RECORD)
                frames.appendLine("$frame $ms")
                frame++
            }
            states.forEachIndexed { index, (next, holdMs) ->
                if (index > 0) {
                    runOnUiThread {
                        state = next
                        Snapshot.sendApplyNotifications()
                    }
                    marks.appendLine("$elapsed state$index")
                    repeat((ANIM_MS / STEP_MS).toInt()) { shot(STEP_MS) }
                }
                shot(holdMs)
            }
            File(dir, "frames.txt").writeText(frames.toString())
            File(dir, "marks.txt").writeText(marks.toString())
            File(dir, "sounds.txt").writeText("")
        }

    private companion object {
        const val ROOT = "build/social-footage"

        /** Always writes the file, whatever Roborazzi task runs (these are footage, not goldens). */
        val RECORD = RoborazziOptions(taskType = RoborazziTaskType.Record)
        const val STEP_MS = 33L
        const val ANIM_MS = 660L
    }
}
