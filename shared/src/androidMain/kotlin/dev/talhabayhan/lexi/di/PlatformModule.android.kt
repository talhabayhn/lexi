package dev.talhabayhan.lexi.di

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import co.touchlab.kermit.Logger
import dev.talhabayhan.lexi.core.data.db.AndroidDatabaseFiles
import dev.talhabayhan.lexi.core.data.db.DatabaseFiles
import dev.talhabayhan.lexi.core.data.entitlement.StaticEntitlementRepository
import dev.talhabayhan.lexi.core.domain.config.FeatureFlags
import dev.talhabayhan.lexi.core.domain.feedback.Haptics
import dev.talhabayhan.lexi.core.domain.feedback.SoundPlayer
import dev.talhabayhan.lexi.core.domain.feedback.Speaker
import dev.talhabayhan.lexi.core.domain.platform.ShareService
import dev.talhabayhan.lexi.core.domain.platform.UrlOpener
import dev.talhabayhan.lexi.core.domain.rating.ReviewRequester
import dev.talhabayhan.lexi.core.domain.reminder.NotificationPermission
import dev.talhabayhan.lexi.core.domain.reminder.ReminderScheduler
import dev.talhabayhan.lexi.core.domain.repository.EntitlementRepository
import dev.talhabayhan.lexi.core.domain.telemetry.AnalyticsTracker
import dev.talhabayhan.lexi.core.domain.telemetry.CrashReporter
import dev.talhabayhan.lexi.core.platform.feedback.AndroidHaptics
import dev.talhabayhan.lexi.core.platform.feedback.AndroidSoundPlayer
import dev.talhabayhan.lexi.core.platform.feedback.AndroidSpeaker
import dev.talhabayhan.lexi.core.platform.feedback.GatedHaptics
import dev.talhabayhan.lexi.core.platform.feedback.GatedSoundPlayer
import dev.talhabayhan.lexi.core.platform.feedback.LiveSettings
import dev.talhabayhan.lexi.core.platform.rating.PlayReviewRequester
import dev.talhabayhan.lexi.core.platform.reminder.AndroidReminderScheduler
import dev.talhabayhan.lexi.core.platform.share.AndroidShareService
import dev.talhabayhan.lexi.core.platform.telemetry.ConsentGatedAnalyticsTracker
import dev.talhabayhan.lexi.core.platform.telemetry.FirebaseAnalyticsTracker
import dev.talhabayhan.lexi.core.platform.telemetry.FirebaseCrashReporter
import dev.talhabayhan.lexi.core.platform.uri.AndroidUrlOpener
import dev.talhabayhan.lexi.reminder.AndroidNotificationPermission
import dev.talhabayhan.lexi.reminder.ComposeReminderTextProvider
import dev.talhabayhan.lexi.reminder.NotificationPermissionHost
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.core.module.Module
import org.koin.dsl.module
import org.koin.dsl.onClose

@Composable
internal actual fun rememberPlatformModule(): Module {
    val context = LocalContext.current.applicationContext
    return remember(context) { androidPlatformModule(context) }
}

internal fun androidPlatformModule(context: Context): Module = module {
    single<DatabaseFiles> { AndroidDatabaseFiles(context) }
    single<Haptics> {
        val settings = get<LiveSettings>()
        GatedHaptics(AndroidHaptics(context)) { settings.current.haptics }
    }
    single<SoundPlayer> {
        val settings = get<LiveSettings>()
        val raw = AndroidSoundPlayer(context, CoroutineScope(SupervisorJob() + Dispatchers.Default), ::readSoundAsset)
        GatedSoundPlayer(raw) { settings.current.soundEffects }
    } onClose { (it as? AutoCloseable)?.close() }
    single<Speaker> {
        val settings = get<LiveSettings>()
        val debuggable = context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
        val timingLog = if (debuggable) {
            Logger.withTag("Speech").let { log ->
                { message: String -> log.d(message) }
            }
        } else {
            null
        }
        AndroidSpeaker(context, accent = { settings.current.accent }, timingLog = timingLog)
    } onClose { (it as? AutoCloseable)?.close() }
    single<UrlOpener> { AndroidUrlOpener(context) }
    single<ShareService> { AndroidShareService(context) }
    single<ReviewRequester> { PlayReviewRequester(context, activity = NotificationPermissionHost::currentActivity) }
    single<ReminderScheduler> {
        val texts = get<ComposeReminderTextProvider>()
        AndroidReminderScheduler(context, clock = get(), channelName = texts::channelName)
    }
    single<NotificationPermission> { AndroidNotificationPermission(context) }
    single<AnalyticsTracker> {
        // The manifest's Crashlytics flag is the build type's telemetry switch (release on, debug opt-in).
        val buildEnabled = runCatching {
            context.packageManager
                .getApplicationInfo(context.packageName, PackageManager.GET_META_DATA)
                .metaData?.getBoolean("firebase_crashlytics_collection_enabled", false)
        }.getOrNull() == true
        ConsentGatedAnalyticsTracker(
            sink = FirebaseAnalyticsTracker(context, buildEnabled),
            settings = get(),
            scope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
        )
    }
    single<CrashReporter> { FirebaseCrashReporter() }
    // Pro UI (Settings card, Pro exam packs) and dev clue languages (ADR 0029) are on in debug builds only;
    // independent of debugUnlockPro.
    single {
        val debuggable = context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
        FeatureFlags(proEnabled = debuggable, devClueLanguages = debuggable)
    }
    // Never Pro until RevenueCat replaces this binding; debug builds unlock Pro content unless built with
    // -Plexi.debugUnlockPro=false (manifest flag, see androidApp/build.gradle.kts).
    single<EntitlementRepository> {
        val debuggable = context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
        val unlock = runCatching {
            context.packageManager
                .getApplicationInfo(context.packageName, PackageManager.GET_META_DATA)
                .metaData?.getBoolean("dev.talhabayhan.lexi.debug_unlock_pro", false)
        }.getOrNull() == true
        StaticEntitlementRepository(isPro = debuggable && unlock)
    }
}
