package dev.talhabayhan.lexi.core.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.talhabayhan.lexi.core.domain.game.DuelNames
import dev.talhabayhan.lexi.core.domain.game.GameConfig
import dev.talhabayhan.lexi.core.domain.game.GameMode
import dev.talhabayhan.lexi.core.domain.model.CategoryId
import dev.talhabayhan.lexi.core.domain.model.Level
import dev.talhabayhan.lexi.core.domain.reminder.ReminderTimes
import dev.talhabayhan.lexi.core.domain.repository.SettingsRepository
import dev.talhabayhan.lexi.core.domain.settings.Accent
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguage
import dev.talhabayhan.lexi.core.domain.settings.Settings
import dev.talhabayhan.lexi.core.domain.settings.UiLanguage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import okio.Path.Companion.toPath

/**
 * DataStore Preferences file at [path] (absolute; see `DatabaseFiles.settingsFilePath`). One per process. A corrupted
 * file is replaced by empty preferences (the defaults) instead of failing every read and write.
 */
public fun createSettingsDataStore(path: String, scope: CoroutineScope): DataStore<Preferences> =
    PreferenceDataStoreFactory.createWithPath(
        corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
        scope = scope,
        produceFile = { path.toPath() },
    )

/**
 * [DataStore.data] that reads as empty preferences (the defaults) and completes when the file can't be read, so a
 * storage failure never escapes into a collector (`LaunchedEffect`, `viewModelScope`) and crashes the app.
 */
internal fun DataStore<Preferences>.dataOrDefaults(): Flow<Preferences> = data.catch { e ->
    if (e !is Exception || e is CancellationException) throw e
    emit(emptyPreferences())
}

/**
 * [Settings] in DataStore Preferences. Keys are stable (renaming one loses the stored value); invalid stored values
 * (e.g. a removed time option or enum entry) read as the default.
 */
internal class SettingsRepositoryImpl(
    private val dataStore: DataStore<Preferences>,
    private val config: GameConfig,
    scope: CoroutineScope,
) : SettingsRepository {
    override val settings: Flow<Settings> = dataStore.dataOrDefaults().map { it.toSettings() }.distinctUntilChanged()

    // Collected eagerly in the app-scoped [scope] so the stored values are ready before the first screen needs them.
    override val loaded: StateFlow<Settings?> = settings.stateIn<Settings?>(scope, SharingStarted.Eagerly, null)

    override suspend fun update(transform: (Settings) -> Settings) {
        dataStore.edit { prefs -> prefs.write(transform(prefs.toSettings())) }
    }

    private fun Preferences.toSettings(): Settings {
        val defaults = Settings()
        return Settings(
            soundEffects = this[SOUND_EFFECTS] ?: defaults.soundEffects,
            haptics = this[HAPTICS] ?: defaults.haptics,
            speakOnCorrect = this[SPEAK_ON_CORRECT] ?: defaults.speakOnCorrect,
            classicTimeLimitSeconds = this[CLASSIC_TIME_LIMIT]
                ?.takeIf { it in config.classicTimeLimitOptionsSeconds }
                ?: defaults.classicTimeLimitSeconds,
            dailyReminder = this[DAILY_REMINDER] ?: defaults.dailyReminder,
            reminderMinuteOfDay = this[REMINDER_MINUTE]
                ?.takeIf { it in ReminderTimes.optionsMinuteOfDay }
                ?: defaults.reminderMinuteOfDay,
            // v1.0 stored a boolean: shown once, at an unknown time (0 = long ago, so the second ask may follow).
            reminderPrePromptAsks = this[REMINDER_PREPROMPT_ASKS]
                ?: if (this[REMINDER_PREPROMPT_SHOWN] == true) 1 else defaults.reminderPrePromptAsks,
            reminderPrePromptLastAskMs = this[REMINDER_PREPROMPT_LAST_ASK] ?: defaults.reminderPrePromptLastAskMs,
            dailyGoalWheels = this[DAILY_GOAL]?.takeIf { it >= 1 } ?: defaults.dailyGoalWheels,
            reviewReminders = this[REVIEW_REMINDERS] ?: defaults.reviewReminders,
            reminderShowWord = this[REMINDER_SHOW_WORD] ?: defaults.reminderShowWord,
            appLanguage = enumOrNull<UiLanguage>(this[UI_LANGUAGE]) ?: defaults.appLanguage,
            clueLanguage = clueLanguageOf(this[CLUE_LANGUAGE], this[ONBOARDING_COMPLETED] == true),
            accent = enumOrNull<Accent>(this[ACCENT]) ?: defaults.accent,
            analyticsConsent = this[ANALYTICS_CONSENT] ?: defaults.analyticsConsent,
            duelPlayerNames = DUEL_NAMES.map { key ->
                DuelNames.sanitize(this[key].orEmpty(), config.duelNameMaxLength)
            },
            duelLevel = enumOrNull<Level>(this[DUEL_LEVEL]) ?: defaults.duelLevel,
            duelClockSeconds = this[DUEL_CLOCK]
                ?.takeIf { it in config.duelClockOptionsSeconds }
                ?: defaults.duelClockSeconds,
            firstLaunchMs = this[FIRST_LAUNCH] ?: defaults.firstLaunchMs,
            ratingLastRequestMs = this[RATING_LAST_REQUEST] ?: defaults.ratingLastRequestMs,
            warmedUpVersionCode = this[WARMED_UP_VERSION] ?: defaults.warmedUpVersionCode,
            selectedLevel = enumOrNull<Level>(this[SELECTED_LEVEL]) ?: defaults.selectedLevel,
            playMode = enumOrNull<GameMode>(this[PLAY_MODE])?.takeIf { it in Settings.PLAY_MODES } ?: defaults.playMode,
            playCategory = this[PLAY_CATEGORY]?.takeIf { it.isNotEmpty() }?.let(::CategoryId),
        )
    }

    private fun MutablePreferences.write(settings: Settings) {
        this[SOUND_EFFECTS] = settings.soundEffects
        this[HAPTICS] = settings.haptics
        this[SPEAK_ON_CORRECT] = settings.speakOnCorrect
        this[CLASSIC_TIME_LIMIT] = settings.classicTimeLimitSeconds
        this[DAILY_REMINDER] = settings.dailyReminder
        this[REMINDER_MINUTE] = settings.reminderMinuteOfDay
        this[REMINDER_PREPROMPT_SHOWN] = settings.reminderPrePromptShown
        this[REMINDER_PREPROMPT_ASKS] = settings.reminderPrePromptAsks
        this[REMINDER_PREPROMPT_LAST_ASK] = settings.reminderPrePromptLastAskMs
        this[DAILY_GOAL] = settings.dailyGoalWheels
        this[REVIEW_REMINDERS] = settings.reviewReminders
        this[REMINDER_SHOW_WORD] = settings.reminderShowWord
        this[UI_LANGUAGE] = settings.uiLanguage.name
        settings.clueLanguage?.let { this[CLUE_LANGUAGE] = it.code } ?: remove(CLUE_LANGUAGE)
        this[ACCENT] = settings.accent.name
        this[ANALYTICS_CONSENT] = settings.analyticsConsent
        DUEL_NAMES.forEachIndexed { index, key -> this[key] = settings.duelPlayerNames[index] }
        this[DUEL_LEVEL] = settings.duelLevel.name
        this[DUEL_CLOCK] = settings.duelClockSeconds
        this[FIRST_LAUNCH] = settings.firstLaunchMs
        this[RATING_LAST_REQUEST] = settings.ratingLastRequestMs
        this[WARMED_UP_VERSION] = settings.warmedUpVersionCode
        this[SELECTED_LEVEL] = settings.selectedLevel.name
        this[PLAY_MODE] = settings.playMode.name
        this[PLAY_CATEGORY] = settings.playCategory?.value.orEmpty()
    }

    /**
     * The stored clue language code; up to 1.1 the key held the enum name `TR` (written with every settings update).
     * Absent or invalid: an install from before 1.2 (onboarding finished, ADR 0029 "Existing users") reads as Turkish,
     * the only clue language it ever had, and is never sent through the onboarding again; a new install has none until
     * the onboarding stores one (Phase 2C stores it before marking the onboarding completed).
     */
    private fun clueLanguageOf(stored: String?, onboardingCompleted: Boolean): ClueLanguage? = when {
        stored == LEGACY_CLUE_LANGUAGE_TR -> ClueLanguage.TR
        else -> ClueLanguage.ofCodeOrNull(stored) ?: ClueLanguage.TR.takeIf { onboardingCompleted }
    }

    private inline fun <reified E : Enum<E>> enumOrNull(name: String?): E? =
        enumValues<E>().firstOrNull { it.name == name }

    private companion object {
        val SOUND_EFFECTS = booleanPreferencesKey("sound_effects")
        val HAPTICS = booleanPreferencesKey("haptics")
        val SPEAK_ON_CORRECT = booleanPreferencesKey("speak_on_correct")
        val CLASSIC_TIME_LIMIT = intPreferencesKey("classic_time_limit_seconds")
        val DAILY_REMINDER = booleanPreferencesKey("daily_reminder")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute_of_day")
        val REMINDER_PREPROMPT_SHOWN = booleanPreferencesKey("reminder_preprompt_shown")
        val REMINDER_PREPROMPT_ASKS = intPreferencesKey("reminder_preprompt_asks")
        val REMINDER_PREPROMPT_LAST_ASK = longPreferencesKey("reminder_preprompt_last_ask_ms")
        val DAILY_GOAL = intPreferencesKey("daily_goal_wheels")
        val REVIEW_REMINDERS = booleanPreferencesKey("review_reminders")
        val REMINDER_SHOW_WORD = booleanPreferencesKey("reminder_show_word")
        val UI_LANGUAGE = stringPreferencesKey("ui_language")
        val CLUE_LANGUAGE = stringPreferencesKey("clue_language")

        /** The value of [CLUE_LANGUAGE] before 1.2 (the old enum's name). */
        const val LEGACY_CLUE_LANGUAGE_TR = "TR"
        val ACCENT = stringPreferencesKey("accent")
        val ANALYTICS_CONSENT = booleanPreferencesKey("analytics_consent")
        val DUEL_NAMES = listOf(stringPreferencesKey("duel_player_1_name"), stringPreferencesKey("duel_player_2_name"))
        val DUEL_LEVEL = stringPreferencesKey("duel_level")
        val DUEL_CLOCK = intPreferencesKey("duel_clock_seconds")
        val FIRST_LAUNCH = longPreferencesKey("first_launch_ms")
        val RATING_LAST_REQUEST = longPreferencesKey("rating_last_request_ms")

        /** Version code whose first launch ran the hidden GPU warm-up (absent = none: no migration needed). */
        val WARMED_UP_VERSION = intPreferencesKey("warmed_up_version_code")

        /** Owned by `OnboardingRepositoryImpl`; read here for the clue language of installs from before 1.2. */
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")

        /** Shared with `OnboardingRepositoryImpl`: the onboarding's level choice seeds "Çarkını seç". */
        val SELECTED_LEVEL = stringPreferencesKey("selected_level")
        val PLAY_MODE = stringPreferencesKey("play_mode")

        /** The category id; "" = Karışık. A category the level no longer has falls back to Karışık on the screen. */
        val PLAY_CATEGORY = stringPreferencesKey("play_category")
    }
}
