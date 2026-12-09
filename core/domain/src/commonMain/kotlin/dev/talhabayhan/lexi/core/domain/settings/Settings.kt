package dev.talhabayhan.lexi.core.domain.settings

import dev.talhabayhan.lexi.core.domain.game.GameMode
import dev.talhabayhan.lexi.core.domain.model.CategoryId
import dev.talhabayhan.lexi.core.domain.model.Level
import dev.talhabayhan.lexi.core.domain.reminder.ReminderTimes

/**
 * Player settings (`11-settings` design, `PRODUCT.md`). Defaults are the design's values; stored in DataStore by
 * `SettingsRepository`.
 */
public data class Settings(
    val soundEffects: Boolean = true,
    val haptics: Boolean = true,
    /** "Doğru cevapta telaffuzu çal": speak the answer after a correct answer. */
    val speakOnCorrect: Boolean = true,
    /**
     * The game time last chosen in the mode dialog (`video-flow-notes.md` §3), for Classic **and** Hardcore; one of
     * `GameConfig.classicTimeLimitOptionsSeconds` (180/300/420). The stored key keeps its old Classic-only name.
     */
    val classicTimeLimitSeconds: Int = DEFAULT_CLASSIC_TIME_LIMIT_SECONDS,
    /** Daily reminder notification; off until the player turns it on or accepts the pre-prompt (`ReminderPlanner`). */
    val dailyReminder: Boolean = false,
    /** Reminder time as minutes after local midnight (design: 20:00); one of `ReminderTimes.optionsMinuteOfDay`. */
    val reminderMinuteOfDay: Int = DEFAULT_REMINDER_MINUTE_OF_DAY,
    /** How often the proactive reminder pre-prompt was shown (max two, `ReminderPrePromptPolicy`). */
    val reminderPrePromptAsks: Int = 0,
    /** Epoch ms of the latest pre-prompt (0 = never); the second one waits 7 days after it. */
    val reminderPrePromptLastAskMs: Long = 0L,
    /** "Günlük hedef": wheels per day, at least 1. */
    val dailyGoalWheels: Int = 1,
    /** "Kelime defteri tekrarları": remind about due notebook cards. */
    val reviewReminders: Boolean = true,
    /** "Hatırlatmada kelime göster": daily/review reminders teach a notebook or answered word ("kitchen — mutfak"). */
    val reminderShowWord: Boolean = true,
    val appLanguage: AppLanguage = AppLanguage.SYSTEM,
    /**
     * The chosen clue language; null = none stored yet (a new install before the onboarding stores one). An install
     * from before 1.2 that finished the onboarding reads as [ClueLanguage.TR] (`SettingsRepository`). Reads use
     * `ClueLanguageRepository.current`, which applies the relevant-language rule while this is null.
     */
    val clueLanguage: ClueLanguage? = null,
    val accent: Accent = Accent.US,
    /** Opt-in to anonymous usage statistics (Firebase Analytics, KVKK); off until the player agrees. */
    val analyticsConsent: Boolean = false,
    /**
     * The duel players' names from the last match (`GAME_RULES.md` §8), two entries; "" = the default name
     * ("1. Oyuncu"). Never sent anywhere (no analytics, no crash keys).
     */
    val duelPlayerNames: List<String> = listOf("", ""),
    /** The level of the last duel setup. */
    val duelLevel: Level = Level.A1,
    /** The clock per player of the last duel setup; one of `GameConfig.duelClockOptionsSeconds`. */
    val duelClockSeconds: Int = DEFAULT_DUEL_CLOCK_SECONDS,
    /** Epoch ms of the first launch (0 = not recorded yet); the rating request waits 3 days after it. */
    val firstLaunchMs: Long = 0L,
    /** Epoch ms of our last rating request (0 = never); the next one waits 120 days. */
    val ratingLastRequestMs: Long = 0L,
    /**
     * The app version code whose first launch already ran the hidden GPU warm-up (0 = none yet); the splash warms up
     * again only when it differs from the running version (`docs/PERF.md`).
     */
    val warmedUpVersionCode: Int = 0,
    /**
     * The level of "Çarkını seç" (`video-flow-notes.md` §2): seeded by the onboarding's level choice or the level test
     * (the same stored key as `OnboardingRepository.selectedLevel`), then changed by the level chips.
     */
    val selectedLevel: Level = Level.A1,
    /** The mode last chosen in the mode dialog; one of [PLAY_MODES]. */
    val playMode: GameMode = GameMode.CLASSIC,
    /** The category last opened on "Çarkını seç" for [selectedLevel]; null = "Karışık" (the level's mixed wheel). */
    val playCategory: CategoryId? = null,
) {
    public val uiLanguage: AppLanguage get() = appLanguage

    /** The pre-prompt was shown at least once. */
    public val reminderPrePromptShown: Boolean get() = reminderPrePromptAsks > 0

    init {
        require(reminderMinuteOfDay in 0 until MINUTES_PER_DAY) { "reminderMinuteOfDay $reminderMinuteOfDay" }
        require(dailyGoalWheels >= 1) { "dailyGoalWheels $dailyGoalWheels must be at least 1" }
        require(duelPlayerNames.size == 2) { "duelPlayerNames needs 2 entries, was ${duelPlayerNames.size}" }
        require(playMode in PLAY_MODES) { "playMode $playMode is not offered by the mode dialog" }
    }

    public companion object {
        public const val DEFAULT_CLASSIC_TIME_LIMIT_SECONDS: Int = 180
        public const val DEFAULT_DUEL_CLOCK_SECONDS: Int = 300
        public const val DEFAULT_REMINDER_MINUTE_OF_DAY: Int = ReminderTimes.DEFAULT_MINUTE
        public const val MINUTES_PER_DAY: Int = 24 * 60

        /** The modes the mode dialog offers, in display order (`video-flow-notes.md` §3). */
        public val PLAY_MODES: List<GameMode> = listOf(GameMode.CLASSIC, GameMode.PRACTICE, GameMode.HARDCORE)
    }
}

/** App UI language; [SYSTEM] follows the device (Turkish or English, `CLAUDE.md`). */
public enum class AppLanguage(public val localeTag: String?) {
    SYSTEM(null),
    TR("tr"),
    EN("en"),
    ;

    /**
     * The ISO 639 code of the UI language: the chosen language, or for [SYSTEM] the language part of
     * [deviceLanguageTag] (`en` when the device reports none). Used to pick content names and localized links; the UI
     * itself only ships Turkish and English resources, so other codes fall back to English there.
     */
    public fun languageCode(deviceLanguageTag: String): String =
        localeTag ?: ClueLanguage.ofLocaleTagOrNull(deviceLanguageTag)?.code ?: DEFAULT_UI_LANGUAGE_CODE
}

/** The UI language code when the device reports none: English, the default of the resources. */
private const val DEFAULT_UI_LANGUAGE_CODE = "en"

public typealias UiLanguage = AppLanguage

/** English pronunciation used by the Listen joker and TTS. */
public enum class Accent { US, UK }
