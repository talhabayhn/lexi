package dev.talhabayhan.lexi.core.domain.daily

import dev.talhabayhan.lexi.core.domain.game.GameMode
import dev.talhabayhan.lexi.core.domain.game.WheelGenerator
import dev.talhabayhan.lexi.core.domain.model.CategoryId
import dev.talhabayhan.lexi.core.domain.model.Level
import dev.talhabayhan.lexi.core.domain.random.SeededRandom
import dev.talhabayhan.lexi.core.domain.repository.CardRepository
import dev.talhabayhan.lexi.core.domain.repository.ContentVersionRepository
import dev.talhabayhan.lexi.core.domain.repository.DailyRepository
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguage
import dev.talhabayhan.lexi.core.domain.time.AppClock

/**
 * Builds or checks the status of the shared daily wheel (`GAME_RULES.md` §5).
 * Deterministic: ignores card history so every player gets the identical wheel for the same date + contentVersion.
 * The clue language only changes the clues ([language], null = the current one; `CardRepository.levelCards`).
 */
public class GetDailyWheel(
    private val cards: CardRepository,
    private val contentVersion: ContentVersionRepository,
    private val daily: DailyRepository,
    private val clock: AppClock,
) {
    public suspend operator fun invoke(
        epochDay: Long = clock.epochDay(clock.nowMs()),
        language: ClueLanguage? = null,
    ): DailyPlayState {
        val played = daily.get(epochDay)
        if (played != null) {
            return DailyPlayState.AlreadyPlayed(epochDay = epochDay, result = played)
        }
        val version = contentVersion.contentVersion()
        val seed = DailySeed.seed(epochDay, version)
        val pool = cards.levelCards(language)
        val random = SeededRandom(seed).derive(WheelGenerator.SEED_PURPOSE)
        // Shipped GameConfig defaults on purpose (no Remote Config override): every player gets the same wheel.
        val wheel = WheelGenerator.daily(pool = pool, random = random)
        if (wheel.playableSlots.isEmpty()) return DailyPlayState.NoCards
        return DailyPlayState.Ready(epochDay = epochDay, seed = seed, wheel = wheel)
    }

    /** Backward-compatible overload ignoring level. */
    public suspend operator fun invoke(
        level: Level,
        epochDay: Long = clock.epochDay(clock.nowMs()),
        language: ClueLanguage? = null,
    ): DailyPlayState = invoke(epochDay, language)
}
