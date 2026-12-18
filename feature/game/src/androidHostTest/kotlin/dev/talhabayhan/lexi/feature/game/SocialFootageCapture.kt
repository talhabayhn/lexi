package dev.talhabayhan.lexi.feature.game

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.runComposeUiTest
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.RoborazziTaskType
import com.github.takahirom.roborazzi.captureRoboImage
import dev.talhabayhan.lexi.core.designsystem.component.AnswerSlotState
import dev.talhabayhan.lexi.core.designsystem.component.LetterKeyState
import dev.talhabayhan.lexi.core.designsystem.component.WheelLetterState
import dev.talhabayhan.lexi.core.designsystem.component.WheelLetterUi
import dev.talhabayhan.lexi.core.designsystem.feedback.LocalHaptics
import dev.talhabayhan.lexi.core.designsystem.feedback.LocalSoundPlayer
import dev.talhabayhan.lexi.core.designsystem.theme.LexiTheme
import dev.talhabayhan.lexi.core.domain.game.GameMode
import dev.talhabayhan.lexi.core.domain.game.KeyboardGenerator
import dev.talhabayhan.lexi.core.domain.model.LetterRule
import dev.talhabayhan.lexi.core.domain.model.Level
import dev.talhabayhan.lexi.core.domain.model.PartOfSpeech
import dev.talhabayhan.lexi.core.domain.platform.AppLinks
import dev.talhabayhan.lexi.core.domain.random.SeededRandom
import dev.talhabayhan.lexi.feature.game.components.DuelHudUi
import dev.talhabayhan.lexi.feature.game.components.rememberGameMotion
import dev.talhabayhan.lexi.feature.game.duel.DuelHandoverCard
import dev.talhabayhan.lexi.feature.game.duel.DuelHandoverSample
import dev.talhabayhan.lexi.feature.game.duel.DuelPlayerUi
import dev.talhabayhan.lexi.feature.game.duel.DuelPreviousUi
import dev.talhabayhan.lexi.feature.game.duel.DuelResultSamples
import dev.talhabayhan.lexi.feature.game.duel.DuelResultScreen
import dev.talhabayhan.lexi.feature.game.duel.DuelSetupSample
import dev.talhabayhan.lexi.feature.game.duel.DuelSetupScreen
import dev.talhabayhan.lexi.feature.game.result.ResultSamples
import dev.talhabayhan.lexi.feature.game.result.ResultScreen
import dev.talhabayhan.lexi.feature.game.result.share.ShareCard
import dev.talhabayhan.lexi.feature.game.result.share.ShareCardSamples
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.launch
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Social reels footage (docs/social/reels.md), not a regression test: the real game, duel, result and joker screens
 * played frame by frame at 3x, in both UI languages, for `tools/store-graphics/social_reels.py`.
 *
 * Animated scenes go to `build/social-footage/<lang>/<scene>/`: `frame_NNNN.png`, `frames.txt` ("index durationMs",
 * so idle stretches are one frame), `sounds.txt` ("ms sound") and `marks.txt` ("ms label") for the overlays.
 * Stills go to `build/social-footage/<lang>/<name>.png`. Runs only with `LEXI_SOCIAL_FOOTAGE=1`.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "tr-w390dp-h844dp-xxhdpi")
class SocialFootageCapture {

    @Before
    fun onlyForSocial() = assumeTrue(System.getenv("LEXI_SOCIAL_FOOTAGE") == "1")

    @Test
    fun guessTr() = guess("tr")

    @Test
    @Config(qualifiers = "en-w390dp-h844dp-xxhdpi")
    fun guessEn() = guess("en")

    @Test
    fun duelTr() = duel("tr", listOf("Ayşe", "Can"))

    @Test
    @Config(qualifiers = "en-w390dp-h844dp-xxhdpi")
    fun duelEn() = duel("en", listOf("Emma", "Leo"))

    @Test
    fun jokerTr() = joker("tr")

    @Test
    @Config(qualifiers = "en-w390dp-h844dp-xxhdpi")
    fun jokerEn() = joker("en")

    @Test
    fun wrongTr() = wrong("tr")

    @Test
    @Config(qualifiers = "en-w390dp-h844dp-xxhdpi")
    fun wrongEn() = wrong("en")

    @Test
    fun stillsTr() = stills("tr")

    @Test
    @Config(qualifiers = "en-w390dp-h844dp-xxhdpi")
    fun stillsEn() = stills("en")

    @Test
    @Config(qualifiers = "tr-w432dp-h540dp-xxhdpi")
    fun shareCardTr() = still("tr", "ShareCardDaily") {
        ShareCard(ShareCardSamples.daily, link = AppLinks.landing("tr"))
    }

    @Test
    @Config(qualifiers = "en-w432dp-h540dp-xxhdpi")
    fun shareCardEn() = still("en", "ShareCardDaily") {
        ShareCard(ShareCardSamples.daily, link = AppLinks.LANDING)
    }

    // --- Guess the word: five words from A2 to Native per video, typed letter by letter on the real board.

    private fun guess(lang: String) {
        GUESS_SETS.forEachIndexed { index, words ->
            runComposeUiTest {
                val reel = Reel(this, File("$ROOT/$lang/guess${index + 1}"))
                val first = words.first()
                val board = Board(reel, boardState(lang, first, typed = 0, score = 0, done = emptyList()))
                board.show()
                var score = 0
                val done = mutableListOf<Char>()
                words.forEachIndexed { i, word ->
                    reel.mark("think$i")
                    reel.idle(THINK_MS)
                    reel.mark("type$i")
                    board.type(lang, word, score, done)
                    reel.idle(TYPED_HOLD_MS)
                    done += word.answer.first()
                    score += POINTS
                    val next = words.getOrNull(i + 1)
                    reel.mark("correct$i")
                    val shown = next ?: word
                    val typed = if (next == null) word.answer.length else 0
                    board.update(boardState(lang, shown, typed = typed, score = score, done = done))
                    board.effect(GameEffect.Correct(word.answer.first(), points = POINTS), "correct")
                    if (next != null) board.effect(GameEffect.Advanced(next.answer.first()), null)
                    reel.animate(CORRECT_MS)
                    if (i == 2) {
                        board.effect(GameEffect.ComboReached(3), "combo")
                        reel.animate(COMBO_MS)
                    }
                }
                reel.idle(END_HOLD_MS)
                reel.finish()
            }
        }
    }

    // --- Duel: player one answers, the phone is handed over, player two plays; then setup and result stills.

    private fun duel(lang: String, names: List<String>) {
        runComposeUiTest {
            val reel = Reel(this, File("$ROOT/$lang/duel"))
            val first = DUEL_WORDS[0]
            var hud by mutableStateOf(hudOf(names, active = 0, correct = listOf(9, 8), waitingMs = 118_000L))
            var handover by mutableStateOf(false)
            val card = DuelHandoverSample.copy(
                player = 1,
                remainingMs = 118_000L,
                lettersLeft = 17,
                previous = DuelPreviousUi(player = 0, correct = 10, wrong = 1),
            )
            val board = Board(
                reel,
                boardState(lang, first, typed = 0, score = 0, done = DUEL_DONE[0]),
                duelHud = { hud },
                overlay = { if (handover) DuelHandoverCard(card, names = names, onIntent = {}) },
            )
            board.clockMs = 96_000L
            board.show()
            reel.mark("p1")
            reel.idle(DUEL_THINK_MS)
            board.type(lang, first, 0, DUEL_DONE[0])
            reel.idle(TYPED_HOLD_MS)
            board.answered(lang, first, DUEL_DONE[0])
            reel.run { hud = hudOf(names, active = 0, correct = listOf(10, 8), waitingMs = 118_000L) }
            reel.animate(CORRECT_MS)
            reel.idle(600L)
            reel.mark("handover")
            reel.run { handover = true }
            reel.animate(400L)
            reel.idle(HANDOVER_MS)
            reel.mark("p2")
            val second = DUEL_WORDS[1]
            reel.run {
                handover = false
                hud = hudOf(names, active = 1, correct = listOf(10, 8), waitingMs = 95_000L)
            }
            board.clockMs = 118_000L
            board.update(boardState(lang, second, typed = 0, score = 0, done = DUEL_DONE[1]))
            reel.animate(300L)
            reel.idle(DUEL_THINK_MS)
            board.type(lang, second, 0, DUEL_DONE[1])
            reel.idle(TYPED_HOLD_MS)
            board.answered(lang, second, DUEL_DONE[1])
            reel.run { hud = hudOf(names, active = 1, correct = listOf(10, 9), waitingMs = 95_000L) }
            reel.animate(CORRECT_MS)
            reel.idle(END_HOLD_MS)
            reel.finish()
        }
        still(lang, "DuelSetup") {
            DuelSetupScreen(DuelSetupSample.copy(names = names.toImmutableList()), onIntent = {})
        }
        still(lang, "DuelResult") {
            val sample = DuelResultSamples.tieBreakWrong
            DuelResultScreen(
                sample.copy(players = sample.players.mapIndexed { i, p -> p.copy(name = names[i]) }),
                onPlayAgain = {},
                onHome = {},
            )
        }
    }

    // --- Jokers: the sheet slides up over the board.

    private fun joker(lang: String) {
        runComposeUiTest {
            val reel = Reel(this, File("$ROOT/$lang/joker"))
            val base = if (lang == "en") GameSamples.english else GameSamples.design
            val sheet = if (lang == "en") GameSamples.englishJokerSheet else GameSamples.jokerSheet
            val board = Board(reel, base)
            board.clockMs = 91_000L
            board.show()
            reel.idle(900L)
            reel.mark("open")
            board.update(sheet)
            reel.animate(500L)
            reel.idle(2_500L)
            reel.finish()
        }
    }

    // --- A missed word: wrong reveal (the word goes to the notebook).

    private fun wrong(lang: String) {
        runComposeUiTest {
            val reel = Reel(this, File("$ROOT/$lang/wrong"))
            val base = if (lang == "en") GameSamples.english else GameSamples.design
            val reveal = GameSamples.wrongReveal.let {
                if (lang == "en") it.copy(turn = it.turn?.copy(clue = GameSamples.ENGLISH_CLUE)) else it
            }
            val board = Board(reel, base)
            board.show()
            reel.idle(900L)
            reel.mark("wrong")
            board.update(reveal)
            board.effect(GameEffect.Wrong('K'), "wrong")
            reel.animate(900L)
            reel.idle(1_800L)
            reel.finish()
        }
    }

    private fun stills(lang: String) {
        val en = lang == "en"
        still(lang, "Result") {
            ResultScreen(state = if (en) ResultSamples.english else ResultSamples.design, onIntent = {})
        }
        still(lang, "ResultDaily") {
            val result = if (en) ResultSamples.english else ResultSamples.design
            ResultScreen(state = result.copy(mode = GameMode.DAILY), onIntent = {})
        }
        still(lang, "ExampleJoker") {
            GameScreen(
                state = GameSamples.exampleJoker.let {
                    if (en) it.copy(turn = it.turn?.copy(clue = GameSamples.ENGLISH_CLUE)) else it
                },
                clock = { GameSamples.designClock },
                onIntent = {},
            )
        }
        still(lang, "LevelTest") {
            GameScreen(
                state = if (en) LevelTestSamples.midTestEnglish else LevelTestSamples.midTest,
                clock = { LevelTestSamples.midTestClock },
                onIntent = {},
            )
        }
    }

    private fun still(lang: String, name: String, content: @Composable () -> Unit) {
        val path = "$ROOT/$lang/$name.png"
        captureRoboImage(path, roborazziOptions = RECORD) { LexiTheme(reducedMotion = false) { content() } }
    }

    /** Frame recorder: [animate] captures every 33 ms, [idle] one frame per second of the HUD clock. */
    private class Reel(val test: ComposeUiTest, private val dir: File) {
        var elapsedMs = 0L
        private var frame = 0
        private val frames = StringBuilder()
        private val sounds = StringBuilder()
        private val marks = StringBuilder()
        var onTick: (Long) -> Unit = {}

        init {
            dir.mkdirs()
            dir.listFiles()?.forEach { it.delete() }
            test.mainClock.autoAdvance = false
        }

        fun run(block: () -> Unit) = test.runOnUiThread {
            block()
            Snapshot.sendApplyNotifications()
        }

        fun sound(name: String) = sounds.appendLine("$elapsedMs $name")

        fun mark(label: String) = marks.appendLine("$elapsedMs $label")

        fun animate(durationMs: Long) {
            val end = elapsedMs + durationMs
            while (elapsedMs < end) step(STEP_MS)
        }

        fun idle(durationMs: Long) {
            val end = elapsedMs + durationMs
            while (elapsedMs < end) {
                val toSecond = 1_000L - (elapsedMs % 1_000L)
                step(minOf(toSecond, end - elapsedMs))
            }
        }

        private fun step(ms: Long) {
            test.mainClock.advanceTimeBy(ms)
            elapsedMs += ms
            onTick(elapsedMs)
            val path = File(dir, "frame_%04d.png".format(frame)).path
            test.onRoot().captureRoboImage(path, roborazziOptions = RECORD)
            frames.appendLine("$frame $ms")
            frame++
        }

        fun finish() {
            File(dir, "frames.txt").writeText(frames.toString())
            File(dir, "sounds.txt").writeText(sounds.toString())
            File(dir, "marks.txt").writeText(marks.toString())
        }
    }

    /** The real GameScreen with app motion, a counting-down HUD clock and the app's sounds logged. */
    private class Board(
        private val reel: Reel,
        initial: GameUiState,
        private val duelHud: () -> DuelHudUi? = { null },
        private val overlay: @Composable () -> Unit = {},
    ) {
        private var state by mutableStateOf(initial)
        private var clock by mutableStateOf(clockAt(START_MS))
        private val harness = MotionHarness()
        private var clockStartedAt = 0L

        /** The HUD clock's value now; it counts down from here as frames are captured. */
        var clockMs = START_MS
            set(value) {
                field = value
                clockStartedAt = reel.elapsedMs
                reel.run { clock = clockAt(value) }
            }

        fun show() {
            reel.test.setContent {
                CompositionLocalProvider(
                    LocalHaptics provides RecordingFeedback().hapticsPlayer,
                    LocalSoundPlayer provides RecordingFeedback().soundPlayer,
                ) {
                    LexiTheme(reducedMotion = false) {
                        harness.motion = rememberGameMotion(LexiTheme.motion)
                        harness.scope = rememberCoroutineScope()
                        Box(Modifier.fillMaxSize()) {
                            GameScreen(
                                state = state,
                                clock = { clock },
                                onIntent = {},
                                motion = harness.motion,
                                duelHud = duelHud(),
                            )
                            overlay()
                        }
                    }
                }
            }
            clockStartedAt = reel.elapsedMs
            reel.onTick = { elapsed ->
                val tick = clockAt(clockMs - (elapsed - clockStartedAt))
                if (tick.wholeSeconds != clock.wholeSeconds) reel.run { clock = tick }
            }
            reel.run { clock = clockAt(clockMs) }
        }

        fun update(next: GameUiState) = reel.run { state = next }

        fun effect(effect: GameEffect, sound: String?) {
            reel.run { harness.scope.launch { harness.motion.play(effect) } }
            if (sound != null) reel.sound(sound)
        }

        /** The word is complete: its chip turns correct (#3) and the score pops. */
        fun answered(lang: String, word: SocialWord, done: List<Char>) {
            update(boardState(lang, word, typed = word.answer.length, score = 0, done = done + word.answer.first()))
            effect(GameEffect.Correct(word.answer.first(), points = POINTS), "correct")
        }

        fun type(lang: String, word: SocialWord, score: Int, done: List<Char>) {
            val keys = keysFor(word)
            val used = BooleanArray(keys.size)
            word.answer.forEachIndexed { index, letter ->
                val keyIndex = keys.indices.first { keys[it] == letter && !used[it] }
                used[keyIndex] = true
                update(boardState(lang, word, typed = index + 1, score = score, done = done))
                effect(GameEffect.LetterPlaced(index, keyIndex, letter), "place")
                reel.animate(LETTER_MS)
            }
        }
    }

    internal data class SocialWord(
        val answer: String,
        val level: Level,
        val pos: PartOfSpeech,
        val en: String,
        val tr: String,
    )

    private companion object {
        const val ROOT = "build/social-footage"

        /** Always writes the file, whatever Roborazzi task runs (these are footage, not goldens). */
        val RECORD = RoborazziOptions(taskType = RoborazziTaskType.Record)
        const val STEP_MS = 33L
        const val START_MS = 168_000L
        const val TOTAL_MS = 180_000L
        const val THINK_MS = 2_600L
        const val DUEL_THINK_MS = 1_400L
        const val LETTER_MS = 198L
        const val TYPED_HOLD_MS = 300L
        const val CORRECT_MS = 760L
        const val COMBO_MS = 1_400L
        const val HANDOVER_MS = 2_000L
        const val END_HOLD_MS = 900L
        const val POINTS = 10
        const val SEED = 20_261_218L

        val GUESS_SETS = listOf(
            listOf(
                SocialWord(
                    "DESSERT",
                    Level.A2,
                    PartOfSpeech.NOUN,
                    "sweet food that you eat at the end of a meal",
                    "yemekten sonra yenen tatlı",
                ),
                SocialWord(
                    "SATISFIED",
                    Level.B1,
                    PartOfSpeech.ADJ,
                    "pleased because you got what you wanted",
                    "durumdan memnun olan",
                ),
                SocialWord(
                    "REVENUE",
                    Level.B2,
                    PartOfSpeech.NOUN,
                    "the total money a business takes in from sales",
                    "bir şirketin geliri",
                ),
                SocialWord(
                    "ENDORSE",
                    Level.C1,
                    PartOfSpeech.VERB,
                    "to say in public that you support a person or product",
                    "bir kişiyi veya ürünü açıkça desteklemek",
                ),
                SocialWord(
                    "BADGER",
                    Level.NAT,
                    PartOfSpeech.VERB,
                    "to keep asking someone for something again and again",
                    "bir şey için birinin başının etini yemek",
                ),
            ),
            listOf(
                SocialWord(
                    "ENVELOPE",
                    Level.A2,
                    PartOfSpeech.NOUN,
                    "a flat paper bag you put a letter in",
                    "mektubu içine koyduğumuz kâğıt zarf",
                ),
                SocialWord(
                    "PROVIDE",
                    Level.B1,
                    PartOfSpeech.VERB,
                    "to give people what they need",
                    "ihtiyacı olan şeyi sağlamak",
                ),
                SocialWord(
                    "CLASH",
                    Level.B2,
                    PartOfSpeech.NOUN,
                    "a sudden fight or argument between two groups",
                    "taraflar arasında ani ve sert çatışma",
                ),
                SocialWord(
                    "OFFSIDE",
                    Level.C1,
                    PartOfSpeech.ADJ,
                    "in soccer, in a position not allowed by the rules",
                    "futbolda kural dışı ileri konumda olan",
                ),
                SocialWord(
                    "ACQUIESCE",
                    Level.NAT,
                    PartOfSpeech.VERB,
                    "to accept something quietly without arguing, though unhappy",
                    "itiraz etmeden, gönülsüzce razı olmak",
                ),
            ),
            listOf(
                SocialWord(
                    "SLEEPY",
                    Level.A2,
                    PartOfSpeech.ADJ,
                    "tired and wanting to go to bed",
                    "uykusu gelmiş",
                ),
                SocialWord(
                    "AUDIENCE",
                    Level.B1,
                    PartOfSpeech.NOUN,
                    "the people who watch or listen to a show or concert",
                    "konser veya oyunu izleyen seyirci topluluğu",
                ),
                SocialWord(
                    "NORM",
                    Level.B2,
                    PartOfSpeech.NOUN,
                    "the usual or expected way of behaving in a place",
                    "toplumda kabul gören davranış kuralı",
                ),
                SocialWord(
                    "TESTIMONY",
                    Level.C1,
                    PartOfSpeech.NOUN,
                    "a formal statement a witness makes to a judge",
                    "mahkemede verilen ifade",
                ),
                SocialWord(
                    "UNCANNY",
                    Level.NAT,
                    PartOfSpeech.ADJ,
                    "strange in a way that is hard to explain and a bit scary",
                    "(benzerlik) ürkütücü derecede, doğaüstü gibi",
                ),
            ),
        )

        val DUEL_WORDS = listOf(
            SocialWord(
                "WINDOW",
                Level.A1,
                PartOfSpeech.NOUN,
                "a glass part of a wall that you can see out of",
                "ışık girsin diye duvardaki camlı açıklık",
            ),
            SocialWord(
                "GARDEN",
                Level.A1,
                PartOfSpeech.NOUN,
                "the place next to a house with flowers and plants",
                "evin yanındaki çiçekli ve ağaçlı alan",
            ),
        )

        /** Letters each duel player has already answered (their own wheels). */
        val DUEL_DONE = listOf(
            "ABCDFGHJLMNOPRSTV".toList(),
            "ABCDEF".toList(),
        )

        fun hudOf(names: List<String>, active: Int, correct: List<Int>, waitingMs: Long) = DuelHudUi(
            players = names.indices.map { i ->
                DuelPlayerUi(names[i], correct[i], if (i == active) 0L else waitingMs)
            }.toImmutableList(),
            activePlayer = active,
        )

        fun keysFor(word: SocialWord): List<Char> {
            val letter = word.answer.first()
            val random = SeededRandom(SEED).derive(KeyboardGenerator.seedPurpose(letter))
            return KeyboardGenerator.generate(word.answer, random).map { it.letter }
        }

        fun clockAt(remainingMs: Long): GameClockUi {
            val ms = remainingMs.coerceAtLeast(0L)
            return GameClockUi(
                isTimed = true,
                remainingMs = ms,
                fraction = ms.toFloat() / TOTAL_MS,
                wholeSeconds = ((ms + 999) / 1000).toInt(),
                isWarning = false,
            )
        }

        fun boardState(lang: String, word: SocialWord, typed: Int, score: Int, done: List<Char>): GameUiState {
            val current = word.answer.first()
            val wheel = ('A'..'Z').map { letter ->
                val chip = when {
                    letter in done -> WheelLetterState.Correct
                    letter == current && typed < word.answer.length -> WheelLetterState.Current
                    letter == current -> WheelLetterState.Correct
                    else -> WheelLetterState.Todo
                }
                WheelLetterUi(letter, chip)
            }
            val keys = keysFor(word)
            val used = BooleanArray(keys.size)
            word.answer.take(typed).forEach { letter ->
                val index = keys.indices.first { keys[it] == letter && !used[it] }
                used[index] = true
            }
            val cells = word.answer.mapIndexed { index, letter ->
                when {
                    index < typed -> AnswerCellUi(letter, AnswerSlotState.Filled)
                    index == typed -> AnswerCellUi(null, AnswerSlotState.Active)
                    else -> AnswerCellUi(null, AnswerSlotState.Empty)
                }
            }
            return GameSamples.design.copy(
                wheel = wheel.toImmutableList(),
                score = score,
                turn = GameTurnUi(
                    letter = current,
                    rule = LetterRule.STARTS,
                    clue = if (lang == "en") word.en else word.tr,
                    partOfSpeech = word.pos,
                    level = word.level,
                    letterCount = word.answer.length,
                    words = persistentListOf(cells.toImmutableList()),
                    keys = keys.mapIndexed { index, key ->
                        KeyUi(key, if (used[index]) LetterKeyState.Used else LetterKeyState.Normal)
                    }.toImmutableList(),
                    isRevealing = false,
                ),
            )
        }
    }
}
