package dev.talhabayhan.lexi.core.domain.telemetry

import dev.talhabayhan.lexi.core.domain.game.GameMode
import dev.talhabayhan.lexi.core.domain.game.GameOverReason
import dev.talhabayhan.lexi.core.domain.game.JokerType
import dev.talhabayhan.lexi.core.domain.model.Level
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguage

/** Product analytics (Firebase Analytics on both platforms, ADR 0023). Fire and forget: never throws. */
public interface AnalyticsTracker {
    public fun track(event: AnalyticsEvent)
}

/**
 * The closed event list of `docs/ANALYTICS.md`. Parameter values are enum codes ([String]) or counts ([Long]) only:
 * no personal data, no free text, no IDs.
 */
public sealed class AnalyticsEvent(public val name: String) {
    public open val params: Map<String, Any> get() = emptyMap()

    public data object AppOpen : AnalyticsEvent("app_open")

    /**
     * The onboarding ended; [clueLanguage] is the clue language the player starts with (null, and no parameter, when it
     * could not be read).
     */
    public data class OnboardingComplete(val clueLanguage: ClueLanguage?) : AnalyticsEvent("onboarding_complete") {
        override val params: Map<String, Any>
            get() = clueLanguage?.let { mapOf(PARAM_CLUE_LANG to it.code) }.orEmpty()
    }

    public data class LevelTestComplete(val level: Level) : AnalyticsEvent("level_test_complete") {
        override val params: Map<String, Any> get() = mapOf(PARAM_LEVEL to level.name)
    }

    /** A new wheel started; [clueLanguage] is the language of its clues. */
    public data class GameStart(val mode: GameMode, val level: Level, val clueLanguage: ClueLanguage) :
        AnalyticsEvent("game_start") {
        override val params: Map<String, Any>
            get() = mapOf(PARAM_MODE to mode.code, PARAM_LEVEL to level.name, PARAM_CLUE_LANG to clueLanguage.code)
    }

    /**
     * A wheel ended; [end] is how (`end` parameter, omitted when unknown). `end=all_answered` is the "completed" wheel
     * that counts for the day streak and the daily goal (`GAME_RULES.md` §11).
     */
    public data class GameFinish(
        val mode: GameMode,
        val level: Level,
        val correct: Int,
        val durationSeconds: Long,
        val clueLanguage: ClueLanguage,
        val end: GameOverReason?,
    ) : AnalyticsEvent("game_finish") {
        override val params: Map<String, Any>
            get() = buildMap {
                put(PARAM_MODE, mode.code)
                put(PARAM_LEVEL, level.name)
                put("correct", correct.toLong())
                put("duration_s", durationSeconds.coerceAtLeast(0))
                put(PARAM_CLUE_LANG, clueLanguage.code)
                end?.let { put("end", it.code) }
            }

        private val GameOverReason.code: String
            get() = when (this) {
                GameOverReason.ALL_ANSWERED -> "all_answered"
                GameOverReason.TIME_UP -> "time_up"
                GameOverReason.WRONG_IN_HARDCORE -> "hardcore_wrong"
                GameOverReason.FORFEIT -> "forfeit"
                GameOverReason.EMPTY_WHEEL -> "empty_wheel"
            }
    }

    /** A share sheet was shown: the result card ([ShareType.RESULT]) or Home's invite ([ShareType.INVITE]). */
    public data class Share(val type: ShareType) : AnalyticsEvent("share") {
        override val params: Map<String, Any> get() = mapOf("type" to type.code)
    }

    /** The `type` of [Share]. */
    public enum class ShareType(public val code: String) {
        RESULT("result"),
        INVITE("invite"),
    }

    /** The store's rating request was invoked (the OS decides whether the player sees it); `RequestInAppReview`. */
    public data object RatingPromptRequested : AnalyticsEvent("rating_prompt_requested")

    public data object ReminderEnabled : AnalyticsEvent("reminder_enabled")

    public data class JokerUsed(val type: JokerType) : AnalyticsEvent("joker_used") {
        override val params: Map<String, Any> get() = mapOf("type" to type.name.lowercase())
    }

    /** A hot-seat duel starts (the first handover card); [clockSeconds] is the clock per player. */
    public data class DuelStart(val clockSeconds: Int) : AnalyticsEvent("duel_start") {
        override val params: Map<String, Any> get() = mapOf("clock_s" to clockSeconds.toLong())
    }

    /** A hot-seat duel ends; never carries the players' names. */
    public data class DuelFinish(val result: DuelResultType) : AnalyticsEvent("duel_finish") {
        override val params: Map<String, Any> get() = mapOf("result_type" to result.code)
    }

    /** `duel_finish.result_type`: a winner on the rules, a draw, or a player gave up. */
    public enum class DuelResultType(public val code: String) {
        WIN("win"),
        DRAW("draw"),
        FORFEIT("forfeit"),
    }

    /**
     * A motion fail-safe fired: an animation that would otherwise have kept the screen covered or hidden was ended
     * early ([MotionFailSafeKind]). No personal data; tells whether the fail-safes are ever needed in the field.
     */
    public data class MotionFailSafe(val kind: MotionFailSafeKind) : AnalyticsEvent("motion_failsafe") {
        override val params: Map<String, Any> get() = mapOf("kind" to kind.code)
    }

    /** `motion_failsafe.kind`. */
    public enum class MotionFailSafeKind(public val code: String) {
        /** The letter morph waited too long for the game (`LetterMorphMachine.WAIT_LIMIT_MILLIS`) and was cancelled. */
        MORPH_TIMEOUT("morph_timeout"),

        /** The iOS native splash (ADR 0028) reached its 3 s limit before the first screen was ready and left. */
        SPLASH_TIMEOUT("splash_timeout"),
    }

    /**
     * Real-world frame times (`docs/PERF.md` § Field frame times): the worst frame of one named [transition], sent at
     * most once per transition per app process. Only the [transition] name, the [worstFrame] bucket, the [motionTier]
     * and whether this is the [firstLaunchOfVersion] (the launch that pays the one-time GPU warm-up): no personal data,
     * no device identifiers beyond what the analytics SDK already collects.
     */
    public data class TransitionFrames(
        val transition: PerfTransition,
        val worstFrame: FrameTimeBucket,
        val motionTier: MotionTierCode,
        val firstLaunchOfVersion: Boolean,
    ) : AnalyticsEvent("transition_frames") {
        override val params: Map<String, Any>
            get() = mapOf(
                "transition" to transition.code,
                "worst_frame" to worstFrame.code,
                "motion_tier" to motionTier.code,
                "first_launch_of_version" to if (firstLaunchOfVersion) 1L else 0L,
            )
    }

    /** `transition_frames.transition`: the measured transitions. */
    public enum class PerfTransition(public val code: String) {
        SPLASH("splash"),
        ONBOARDING_TO_HOME("onboarding_to_home"),
        PICKER_OPEN("picker_open"),
        DIALOG_OPEN("dialog_open"),
        DIALOG_CLOSE("dialog_close"),
        MORPH("morph"),
        GAME_START("game_start"),
    }

    /** `transition_frames.motion_tier`: the video flow's motion tier when the transition ended. */
    public enum class MotionTierCode(public val code: String) {
        FULL("full"),
        LITE("lite"),
        MINIMAL("minimal"),
    }

    /**
     * `transition_frames.worst_frame`: the longest frame of the transition, at most [maxNanos]. The 16 and 33 ms buckets
     * end at one / two 60 Hz vsyncs (16.7 / 33.4 ms), so a smooth 60 Hz frame is `le_16` and one dropped frame `le_33`.
     */
    public enum class FrameTimeBucket(public val code: String, internal val maxNanos: Long) {
        LE_16("le_16", 16_700_000L),
        LE_24("le_24", 24_000_000L),
        LE_33("le_33", 33_400_000L),
        LE_50("le_50", 50_000_000L),
        LE_100("le_100", 100_000_000L),
        GT_100("gt_100", Long.MAX_VALUE),
        ;

        public companion object {
            /** The bucket of a frame that took [frameNanos]. */
            public fun of(frameNanos: Long): FrameTimeBucket = entries.first { frameNanos <= it.maxNanos }
        }
    }

    private companion object {
        const val PARAM_MODE = "mode"
        const val PARAM_LEVEL = "level"
        const val PARAM_CLUE_LANG = "clue_lang"

        val GameMode.code: String get() = name.lowercase()
    }
}

/**
 * The closed user-property list of `docs/ANALYTICS.md`: enum codes only, like event parameters. Set by
 * `ConsentGatedAnalyticsTracker` from the stored settings, only with the player's consent.
 */
public sealed class AnalyticsUserProperty(public val name: String) {
    public abstract val value: String

    /** `clue_lang`: the stored clue language, so every event can be split by it (ADR 0029). */
    public data class ClueLang(val language: ClueLanguage) : AnalyticsUserProperty("clue_lang") {
        override val value: String get() = language.code
    }
}
