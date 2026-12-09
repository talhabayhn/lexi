package dev.talhabayhan.lexi.feature.game

import co.touchlab.kermit.Logger
import dev.talhabayhan.lexi.core.domain.daily.DailyPlayState
import dev.talhabayhan.lexi.core.domain.daily.GetDailyWheel
import dev.talhabayhan.lexi.core.domain.game.CardHistory
import dev.talhabayhan.lexi.core.domain.game.GameConfig
import dev.talhabayhan.lexi.core.domain.game.GameEngine
import dev.talhabayhan.lexi.core.domain.game.GameMode
import dev.talhabayhan.lexi.core.domain.game.SavedGameCodec
import dev.talhabayhan.lexi.core.domain.game.WheelGenerator
import dev.talhabayhan.lexi.core.domain.model.CategoryId
import dev.talhabayhan.lexi.core.domain.random.SeededRandom
import dev.talhabayhan.lexi.core.domain.repository.CardRepository
import dev.talhabayhan.lexi.core.domain.repository.ClueLanguageRepository
import dev.talhabayhan.lexi.core.domain.repository.EntitlementRepository
import dev.talhabayhan.lexi.core.domain.repository.ExamPackRepository
import dev.talhabayhan.lexi.core.domain.repository.JokerRepository
import dev.talhabayhan.lexi.core.domain.repository.ProgressRepository
import dev.talhabayhan.lexi.core.domain.repository.SettingsRepository
import dev.talhabayhan.lexi.core.domain.srs.Srs
import dev.talhabayhan.lexi.core.domain.telemetry.CrashReporter
import dev.talhabayhan.lexi.core.domain.time.AppClock
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

/** Result of opening a game ([GameLoader.open]). */
internal sealed interface Opened {
    /**
     * A playable game: [ui] is its first screen state ([GameUiMapper.map]); [snapshot] is the [SavedGameCodec] JSON
     * of a new game for the `SavedStateHandle` (null for a restored game, whose snapshot is already there).
     * [dailyEpochDay] is the day a new Daily wheel was built for (`DailyPlayState.Ready.epochDay`), null otherwise.
     */
    data class Ready(
        val engine: GameEngine,
        val session: GameSession,
        val restored: Boolean,
        val ui: GameUiState,
        val snapshot: String?,
        val dailyEpochDay: Long? = null,
    ) : Opened

    data object Abandoned : Opened

    data object NoCards : Opened

    data object Failed : Opened
}

/**
 * Opens a game for a [GameRoute], for the [GameViewModel] and the [GamePreparer]. The repositories do their database
 * work on their IO dispatcher; the CPU work (wheel generation, `GameEngine.newGame`, the restore replay, the first UI
 * mapping and the snapshot encoding) runs on [cpu], never on the main thread. One seed per new game, drawn exactly as
 * before, so the engine stays deterministic. A new game reads every card in one clue language ([clueLanguages]'
 * current one, kept in its snapshot); a restored game reads them in its own (ADR 0029).
 */
internal class GameLoader(
    private val cards: CardRepository,
    private val progress: ProgressRepository,
    private val jokers: JokerRepository,
    private val settings: SettingsRepository,
    private val appClock: AppClock,
    private val config: GameConfig,
    private val seeds: SeedSource,
    private val crashReporter: CrashReporter,
    private val getDailyWheel: GetDailyWheel? = null,
    private val examPacks: ExamPackRepository? = null,
    private val entitlements: EntitlementRepository? = null,
    private val clueLanguages: ClueLanguageRepository? = null,
    private val cpu: CoroutineDispatcher = Dispatchers.Default,
) {
    /**
     * The Classic and Hardcore time limits of a game (`GAME_RULES.md` §5). A game that already started keeps its own
     * ([storedClassic] / [storedHardcore]; a game saved before Hardcore took the chosen time has no Hardcore value and
     * keeps the fixed 180 s). A new game takes the route's time, else the stored choice, if it is an option; both
     * modes get the same chosen time.
     */
    suspend fun timeLimits(route: GameRoute, storedClassic: Int?, storedHardcore: Int?): TimeLimits {
        if (storedClassic != null) {
            return TimeLimits(storedClassic, storedHardcore ?: config.hardcoreTimeLimitSeconds)
        }
        val options = config.classicTimeLimitOptionsSeconds
        val chosen = route.time?.takeIf { it in options }
            ?: settings.settings.first().classicTimeLimitSeconds.takeIf { it in options }
            ?: config.classicTimeLimitSeconds
        return TimeLimits(classic = chosen, hardcore = chosen)
    }

    /**
     * Restores [saved] (the snapshot JSON) or starts a new game for [route]. A read failure throws (a retry keeps the
     * saved game); [Opened.Abandoned] when a card of the saved game left the content or a review has nothing due,
     * [Opened.NoCards] for a wheel without cards (never recorded).
     */
    suspend fun open(route: GameRoute, limits: TimeLimits, saved: String?): Opened = withContext(cpu) {
        val engine = GameEngine(
            config.copy(classicTimeLimitSeconds = limits.classic, hardcoreTimeLimitSeconds = limits.hardcore),
        )
        val savedGame = saved?.let(SavedGameCodec::decodeOrNull)
        if (savedGame == null) {
            newSession(route, engine)
        } else {
            GameSession.restore(engine, savedGame, cards.cards(savedGame.cardIds, savedGame.clueLanguageOrLegacy))
                ?.let { ready(engine, it, restored = true) }
                ?: Opened.Abandoned
        }
    }

    /** A new game for [route] with its chosen time limits; a failure is [Opened.Failed], never thrown. */
    suspend fun openNew(route: GameRoute): Opened = try {
        open(route, timeLimits(route, storedClassic = null, storedHardcore = null), saved = null)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        log.e(e) { "game not prepared" }
        crashReporter.recordException(e, "game not prepared")
        Opened.Failed
    }

    /** A new game; [Opened.Abandoned] when a review wheel has no due card, [Opened.NoCards] for an empty wheel. */
    private suspend fun newSession(route: GameRoute, engine: GameEngine): Opened {
        val mode = route.gameMode
        val category = route.categoryId ?: CategoryId.MIXED
        var seed = seeds.nextSeed()
        val random = SeededRandom(seed).derive(WheelGenerator.SEED_PURPOSE)
        var level = route.gameLevel
        var dailyEpochDay: Long? = null
        // Null only without the repository (tests): the card reads then use their own current language.
        val language = clueLanguages?.current()
        val wheel = when {
            mode == GameMode.REVIEW -> {
                // Review (GAME_RULES.md §1, §10): the due notebook cards of any level; the route's level is a placeholder.
                val today = appClock.epochDay(appClock.nowMs())
                val due = Srs.dueCards(progress.observeAll().first(), today)
                val reviewWheel = WheelGenerator.review(cards.cards(due, language), random, config)
                level = reviewWheel.slots.firstNotNullOfOrNull { it.card?.level } ?: return Opened.Abandoned
                reviewWheel
            }

            mode == GameMode.DAILY -> {
                val dailyWheelLoader = getDailyWheel ?: return Opened.Failed
                when (val dailyState = dailyWheelLoader(level, language = language)) {
                    is DailyPlayState.Ready -> {
                        seed = dailyState.seed
                        dailyEpochDay = dailyState.epochDay
                        dailyState.wheel
                    }

                    is DailyPlayState.AlreadyPlayed -> return Opened.Abandoned

                    DailyPlayState.NoCards -> return Opened.NoCards
                }
            }

            route.packId != null -> {
                // Exam pack (GAME_RULES.md §1): the pack's cards of any level; a locked Pro pack never loads.
                val packs = examPacks ?: return Opened.Failed
                val pack = packs.packs().firstOrNull { it.id == route.packId } ?: return Opened.NoCards
                val hasPro = entitlements?.isPro?.first() ?: false
                if (pack.isLocked(hasPro)) return Opened.Failed
                val history = CardHistory(progress.lastSeenMs(), appClock.nowMs())
                val pool = packs.cards(pack.id, language).map { it.card }.distinctBy { it.id }
                val packWheel = WheelGenerator.pack(pool, random, history, config)
                level = packWheel.slots.firstNotNullOfOrNull { it.card?.level } ?: return Opened.NoCards
                packWheel
            }

            else -> {
                val history = if (mode.usesCardHistory) {
                    CardHistory(progress.lastSeenMs(), appClock.nowMs())
                } else {
                    CardHistory.NONE
                }
                WheelGenerator.generate(
                    // The whole level: a category wheel falls back to the level's other cards on a letter whose
                    // category cards were all seen recently, and a thin category fills its missing letters from them
                    // (GAME_RULES §1); generate() filters by category itself.
                    pool = cards.wheelPool(level, language = language),
                    level = level,
                    category = category,
                    mode = mode,
                    random = random,
                    history = history,
                    config = config,
                )
            }
        }
        // The engine would end such a wheel at Start (EMPTY_WHEEL); it is not a game, so nothing is recorded.
        if (wheel.playableSlots.isEmpty()) return Opened.NoCards
        // Grants once per install (no-op afterwards), so a preparation that is never shown changes nothing else.
        jokers.grantStartPack(config.jokerStartPack)
        val inventory = jokers.observeInventory().first()
        val initial = engine.newGame(seed = seed, mode = mode, level = level, wheel = wheel, jokers = inventory)
        val session = GameSession.start(engine, initial, language)
        return ready(engine, session, restored = false, dailyEpochDay = dailyEpochDay)
    }

    private fun ready(engine: GameEngine, session: GameSession, restored: Boolean, dailyEpochDay: Long? = null) =
        Opened.Ready(
            engine = engine,
            session = session,
            restored = restored,
            ui = GameUiMapper.map(session.state, engine),
            snapshot = if (restored) null else SavedGameCodec.encode(session.saved),
            dailyEpochDay = dailyEpochDay,
        )

    private companion object {
        val log = Logger.withTag("GameLoader")
    }
}

/** Total seconds of a Classic and of a Hardcore game (`GAME_RULES.md` §5). */
internal data class TimeLimits(val classic: Int, val hardcore: Int)
