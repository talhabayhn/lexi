package dev.talhabayhan.lexi.feature.levels.picker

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
import dev.talhabayhan.lexi.core.domain.game.GameMode
import dev.talhabayhan.lexi.core.domain.model.Level
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Social reels footage (docs/social/reels.md), not a regression test: the category picker and its play dialog at 3x in
 * both UI languages, for `tools/store-graphics/social_reels.py`. Clips go to `build/social-footage/<lang>/<name>/`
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
        clip(
            lang,
            "picker",
            listOf(
                PickerSampleState to 1_200L,
                PickerSampleState.withDialog(GameMode.CLASSIC) to 1_400L,
                PickerSampleState.withDialog(GameMode.HARDCORE) to 1_600L,
            ),
        ) { CategoryPickerScreen(state = it, onIntent = {}) }
        still(lang, "PickerNat") {
            CategoryPickerScreen(state = PickerSampleState.copy(level = Level.NAT), onIntent = {})
        }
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
