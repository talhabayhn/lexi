package dev.talhabayhan.lexi.feature.game.duel

import dev.talhabayhan.lexi.core.domain.game.CardHistory
import dev.talhabayhan.lexi.core.domain.game.GameConfig
import dev.talhabayhan.lexi.core.domain.game.GameMode
import dev.talhabayhan.lexi.core.domain.game.MatchEngine
import dev.talhabayhan.lexi.core.domain.game.MatchState
import dev.talhabayhan.lexi.core.domain.game.WheelGenerator
import dev.talhabayhan.lexi.core.domain.model.CategoryId
import dev.talhabayhan.lexi.core.domain.model.Level
import dev.talhabayhan.lexi.core.domain.random.SeededRandom
import dev.talhabayhan.lexi.core.domain.repository.CardRepository
import dev.talhabayhan.lexi.core.domain.repository.ClueLanguageRepository
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguage
import dev.talhabayhan.lexi.feature.game.SeedSource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Builds a new hot-seat match (`GAME_RULES.md` §8, §13): one random match seed, each player's wheel from
 * `SeededRandom(MatchEngine.playerSeed(seed, i)).derive("wheel")` over the same level's mixed pool, without card history
 * (both wheels depend on the seed only). The clock per player is the setup's choice ([clockSeconds] as the match
 * engine's `duelClockSeconds`). CPU work runs on [cpu].
 */
internal class DuelLoader(
    private val cards: CardRepository,
    private val config: GameConfig,
    private val seeds: SeedSource,
    private val cpu: CoroutineDispatcher = Dispatchers.Default,
    private val clueLanguages: ClueLanguageRepository? = null,
) {
    /**
     * A new match, or null when a wheel has no playable letter (no cards for the level). Read failures throw. Both
     * wheels are read in one clue language, which the result and the answer review read again.
     */
    suspend fun open(level: Level, clockSeconds: Int): OpenedDuel? {
        // Null only without the repository (tests): the card reads then use their own current language.
        val language = clueLanguages?.current()
        val pool = cards.wheelPool(level, CategoryId.MIXED, language)
        return withContext(cpu) {
            val clock = clockSeconds.takeIf { it in config.duelClockOptionsSeconds } ?: config.duelClockSeconds
            val engine = MatchEngine(config.copy(duelClockSeconds = clock))
            val seed = seeds.nextSeed()
            val wheels = List(MatchEngine.PLAYERS) { index ->
                WheelGenerator.generate(
                    pool = pool,
                    level = level,
                    category = CategoryId.MIXED,
                    mode = GameMode.DUEL,
                    random = SeededRandom(MatchEngine.playerSeed(seed, index)).derive(WheelGenerator.SEED_PURPOSE),
                    history = CardHistory.NONE,
                    config = config,
                )
            }
            if (wheels.any {
                    it.playableSlots.isEmpty()
                }
            ) {
                null
            } else {
                OpenedDuel(engine, engine.newMatch(seed, level, wheels), language)
            }
        }
    }
}

/** A new match from [DuelLoader.open]: its [engine], the first [state] and the [clueLanguage] its cards were read in. */
internal data class OpenedDuel(val engine: MatchEngine, val state: MatchState, val clueLanguage: ClueLanguage?)
