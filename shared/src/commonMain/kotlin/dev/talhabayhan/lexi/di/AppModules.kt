package dev.talhabayhan.lexi.di

import androidx.compose.runtime.Composable
import dev.talhabayhan.lexi.core.data.db.BundledContentDb
import dev.talhabayhan.lexi.core.data.di.dataModule
import dev.talhabayhan.lexi.core.designsystem.motion.TransitionTelemetry
import dev.talhabayhan.lexi.core.domain.daily.DailyAttempt
import dev.talhabayhan.lexi.core.domain.daily.GetDailyWheel
import dev.talhabayhan.lexi.core.domain.game.GameConfig
import dev.talhabayhan.lexi.core.domain.goal.GetDailyGoalProgress
import dev.talhabayhan.lexi.core.domain.joker.GrantDailyJokers
import dev.talhabayhan.lexi.core.domain.platform.DeviceLanguage
import dev.talhabayhan.lexi.core.domain.rating.RequestInAppReview
import dev.talhabayhan.lexi.core.domain.reminder.AnswerReminderPrePrompt
import dev.talhabayhan.lexi.core.domain.reminder.ReminderTextProvider
import dev.talhabayhan.lexi.core.domain.reminder.RescheduleReminders
import dev.talhabayhan.lexi.core.domain.reminder.ShouldShowReminderPrePrompt
import dev.talhabayhan.lexi.core.domain.session.FinishGame
import dev.talhabayhan.lexi.core.domain.settings.EnsureClueLanguageStored
import dev.talhabayhan.lexi.core.domain.settings.LoadClueLanguageChoices
import dev.talhabayhan.lexi.core.domain.streak.GetStreakStatus
import dev.talhabayhan.lexi.core.domain.time.AppClock
import dev.talhabayhan.lexi.core.platform.feedback.LiveSettings
import dev.talhabayhan.lexi.core.platform.language.deviceLanguageTag
import dev.talhabayhan.lexi.core.platform.time.SystemAppClock
import dev.talhabayhan.lexi.data.ResourcesBundledContentDb
import dev.talhabayhan.lexi.feature.exams.di.examsModule
import dev.talhabayhan.lexi.feature.game.di.gameModule
import dev.talhabayhan.lexi.feature.home.di.homeModule
import dev.talhabayhan.lexi.feature.levels.di.levelsModule
import dev.talhabayhan.lexi.feature.notebook.di.notebookModule
import dev.talhabayhan.lexi.feature.onboarding.di.onboardingModule
import dev.talhabayhan.lexi.feature.settings.di.settingsModule
import dev.talhabayhan.lexi.feature.stats.di.statsModule
import dev.talhabayhan.lexi.reminder.ComposeReminderTextProvider
import org.koin.core.module.Module
import org.koin.dsl.module
import org.koin.dsl.onClose

/**
 * App-level bindings: game tunables (Remote Config overrides later), the bundled content.db, the wall clock, the
 * live settings snapshot and domain use cases. `FinishGame` is a factory: one instance per game (its run-once guard is per instance).
 */
internal val appCoreModule: Module = module {
    single { GameConfig() }
    single<BundledContentDb> { ResourcesBundledContentDb() }
    single<AppClock> { SystemAppClock() }
    single<DeviceLanguage> { DeviceLanguage(::deviceLanguageTag) }
    factory { FinishGame(sessions = get(), progress = get(), clock = get(), config = get(), daily = get()) }
    factory { GrantDailyJokers(jokers = get(), streaks = get(), clock = get(), config = get()) }
    factory { GetDailyWheel(cards = get(), contentVersion = get(), daily = get(), clock = get()) }
    factory {
        LoadClueLanguageChoices(
            clueLanguages = get(),
            cards = get(),
            examPacks = get(),
            deviceLanguage = get(),
            flags = get(),
        )
    }
    factory { EnsureClueLanguageStored(settings = get(), clueLanguages = get()) }
    factory { DailyAttempt(daily = get(), clock = get()) }
    factory { GetStreakStatus(streaks = get(), clock = get()) }
    factory { GetDailyGoalProgress(sessions = get(), settings = get(), clock = get()) }
    // Haptics, SoundPlayer and Speaker are bound per platform (rememberPlatformModule) on top of this snapshot.
    single { LiveSettings(get()) }
    // Field frame times (`transition_frames`, docs/ANALYTICS.md); its once-per-transition state is process-wide.
    single { TransitionTelemetry(analytics = get()) }
    // Local reminders (ADR 0021): ReminderScheduler and NotificationPermission are bound per platform. A single: it
    // remembers the last plan it scheduled.
    single { ComposeReminderTextProvider() }
    single<ReminderTextProvider> { get<ComposeReminderTextProvider>() }
    factory { ShouldShowReminderPrePrompt(settings = get(), sessions = get(), permission = get(), clock = get()) }
    factory {
        RequestInAppReview(settings = get(), sessions = get(), requester = get(), analytics = get(), clock = get())
    }
    factory { AnswerReminderPrePrompt(settings = get(), permission = get(), reschedule = get(), clock = get()) }
    single {
        RescheduleReminders(
            settings = get(),
            streaks = get(),
            progress = get(),
            permission = get(),
            scheduler = get(),
            texts = get(),
            clock = get(),
            cards = get(),
            clueLanguages = get(),
        )
    }
}

/**
 * Every platform-independent Koin module of the app; `shared` is the only module that wires features and data
 * together. Platform objects (`DatabaseFiles`) come from [rememberPlatformModule].
 */
val appModules: List<Module> = listOf(
    appCoreModule,
    dataModule,
    onboardingModule,
    homeModule,
    examsModule,
    levelsModule,
    notebookModule,
    statsModule,
    settingsModule,
    gameModule,
)

/** Koin definitions that need platform objects (Android `Context`), created at the composition root. */
@Composable
internal expect fun rememberPlatformModule(): Module
