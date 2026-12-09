package dev.talhabayhan.lexi.feature.game

import com.github.takahirom.roborazzi.captureRoboImage
import dev.talhabayhan.lexi.core.designsystem.component.AnswerSlotState
import dev.talhabayhan.lexi.core.designsystem.component.LetterKeyState
import dev.talhabayhan.lexi.core.designsystem.theme.LexiTheme
import dev.talhabayhan.lexi.core.designsystem.theme.LexiViewport
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * English clues (ADR 0029, B1 pilot playtest): the five longest pilot clues (55–60 characters, the 60 cap) on the
 * smallest phone (320 × 568) at 100 % and 200 % font size, and at 360 × 640. The board caps the font at 1.15×, so
 * the clue keeps to its area and never pushes the keys; at 320 × 568 these clues are cut to two lines with an
 * ellipsis even at the 12sp minimum (gate report, `docs/content-review/en/B1-pilot/gates.md`). Copies live in
 * `docs/content-review/en/B1-pilot/shots/`.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "en-w320dp-h568dp-xhdpi")
class EnglishClueScreenshotTest {

    @Test
    fun longestClues() = LONGEST.forEach { (answer, clue) -> capture("EnglishClue_${answer}_w320h568", answer, clue) }

    @Test
    @Config(fontScale = 2.0f)
    fun longestCluesFontScale200() =
        LONGEST.forEach { (answer, clue) -> capture("EnglishClue_${answer}_w320h568_fontScale200", answer, clue) }

    /** The next phone size up, to see whether a cut clue is a 320 × 568-only problem. */
    @Test
    @Config(qualifiers = "en-w360dp-h640dp-xhdpi")
    fun longestCluesW360() =
        LONGEST.forEach { (answer, clue) -> capture("EnglishClue_${answer}_w360h640", answer, clue) }

    private fun capture(name: String, answer: String, clue: String) {
        captureRoboImage("src/androidHostTest/screenshots/$name.png") {
            LexiTheme(reducedMotion = false) {
                LexiViewport {
                    GameScreen(state = english(answer, clue), clock = { GameSamples.designClock }, onIntent = {})
                }
            }
        }
    }

    private fun english(answer: String, clue: String): GameUiState {
        val turn = requireNotNull(GameSamples.design.turn)
        val keys = (answer + FILLER).take(minOf(answer.length + FILLER.length, MAX_KEYS))
        return GameSamples.design.copy(
            turn = turn.copy(
                letter = answer.first(),
                clue = clue,
                example = null,
                letterCount = answer.length,
                words = persistentListOf(
                    answer.indices.map { index ->
                        AnswerCellUi(null, if (index == 0) AnswerSlotState.Active else AnswerSlotState.Empty)
                    }.toImmutableList(),
                ),
                keys = keys.reversed().map { KeyUi(it, LetterKeyState.Normal) }.toImmutableList(),
            ),
        )
    }

    private companion object {
        const val FILLER = "BKY"
        const val MAX_KEYS = 15

        /** `content/clues/en/` pilot clues, longest first (`en_pilot.py check` caps clues at 60 characters). */
        val LONGEST = listOf(
            "SURGERY" to "an operation in a hospital where a doctor cuts the body open",
            "OSTRICH" to "a very large bird with a long neck that is not able to fly",
            "INFECTION" to "an illness you get when tiny living things enter your body",
            "CERTIFICATE" to "a paper that shows you finished a course or passed an exam",
            "CRIMINAL" to "someone who steals, hurts people or does other bad things",
        )
    }
}
