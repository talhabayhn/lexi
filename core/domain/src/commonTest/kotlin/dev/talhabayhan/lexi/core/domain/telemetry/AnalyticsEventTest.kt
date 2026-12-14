package dev.talhabayhan.lexi.core.domain.telemetry

import dev.talhabayhan.lexi.core.domain.game.GameMode
import dev.talhabayhan.lexi.core.domain.game.GameOverReason
import dev.talhabayhan.lexi.core.domain.game.JokerType
import dev.talhabayhan.lexi.core.domain.model.Level
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguage
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AnalyticsEventTest {
    @Test
    fun `names and parameters match docs ANALYTICS`() {
        assertEquals("app_open", AnalyticsEvent.AppOpen.name)
        assertEquals("onboarding_complete", AnalyticsEvent.OnboardingComplete(ClueLanguage.TR).name)
        assertEquals(
            mapOf<String, Any>("clue_lang" to "en"),
            AnalyticsEvent.OnboardingComplete(ClueLanguage.EN).params,
        )
        assertEquals(emptyMap<String, Any>(), AnalyticsEvent.OnboardingComplete(null).params)
        assertEquals("share", AnalyticsEvent.Share(AnalyticsEvent.ShareType.RESULT).name)
        assertEquals(
            mapOf<String, Any>("type" to "invite"),
            AnalyticsEvent.Share(AnalyticsEvent.ShareType.INVITE).params,
        )
        assertEquals(
            mapOf<String, Any>("type" to "result"),
            AnalyticsEvent.Share(AnalyticsEvent.ShareType.RESULT).params,
        )
        assertEquals("reminder_enabled", AnalyticsEvent.ReminderEnabled.name)
        assertEquals(
            mapOf<String, Any>("level" to "NAT"),
            AnalyticsEvent.LevelTestComplete(Level.NAT).params,
        )
        assertEquals(
            mapOf<String, Any>("mode" to "hardcore", "level" to "B1", "clue_lang" to "en"),
            AnalyticsEvent.GameStart(GameMode.HARDCORE, Level.B1, ClueLanguage.EN).params,
        )
        assertEquals(
            mapOf<String, Any>(
                "mode" to "daily",
                "level" to "A2",
                "correct" to 17L,
                "duration_s" to 95L,
                "clue_lang" to "tr",
                "end" to "time_up",
            ),
            AnalyticsEvent.GameFinish(
                GameMode.DAILY,
                Level.A2,
                17,
                durationSeconds = 95,
                ClueLanguage.TR,
                GameOverReason.TIME_UP,
            ).params,
        )
        assertEquals(
            mapOf<String, Any>("type" to "remove_distractors"),
            AnalyticsEvent.JokerUsed(JokerType.REMOVE_DISTRACTORS).params,
        )
        assertEquals("duel_start", AnalyticsEvent.DuelStart(150).name)
        assertEquals(mapOf<String, Any>("clock_s" to 90L), AnalyticsEvent.DuelStart(90).params)
        assertEquals("duel_finish", AnalyticsEvent.DuelFinish(AnalyticsEvent.DuelResultType.WIN).name)
        assertEquals(
            listOf("win", "draw", "forfeit"),
            AnalyticsEvent.DuelResultType.entries.map { AnalyticsEvent.DuelFinish(it).params["result_type"] },
        )
        val failSafe = AnalyticsEvent.MotionFailSafe(AnalyticsEvent.MotionFailSafeKind.MORPH_TIMEOUT)
        assertEquals("motion_failsafe", failSafe.name)
        assertEquals(mapOf<String, Any>("kind" to "morph_timeout"), failSafe.params)
    }

    @Test
    fun `a negative duration is sent as zero`() {
        val event =
            AnalyticsEvent.GameFinish(GameMode.CLASSIC, Level.A1, 0, durationSeconds = -3, ClueLanguage.TR, end = null)
        assertEquals(0L, event.params["duration_s"])
    }

    @Test
    fun `game_finish sends how the wheel ended and omits it when unknown`() {
        fun end(reason: GameOverReason?) =
            AnalyticsEvent.GameFinish(GameMode.CLASSIC, Level.A1, 0, durationSeconds = 1, ClueLanguage.TR, reason)
                .params["end"]

        assertEquals(
            listOf("all_answered", "time_up", "hardcore_wrong", "forfeit", "empty_wheel"),
            GameOverReason.entries.map(::end),
        )
        assertEquals(null, end(null))
    }

    @Test
    fun `names and parameter keys fit Firebase limits`() {
        val events = listOf(
            AnalyticsEvent.AppOpen,
            AnalyticsEvent.OnboardingComplete(ClueLanguage.TR),
            AnalyticsEvent.LevelTestComplete(Level.A1),
            AnalyticsEvent.GameStart(GameMode.REVIEW, Level.C1, ClueLanguage.EN),
            AnalyticsEvent.GameFinish(
                GameMode.PRACTICE,
                Level.B2,
                1,
                durationSeconds = 1,
                ClueLanguage.EN,
                GameOverReason.ALL_ANSWERED,
            ),
            AnalyticsEvent.Share(AnalyticsEvent.ShareType.RESULT),
            AnalyticsEvent.Share(AnalyticsEvent.ShareType.INVITE),
            AnalyticsEvent.ReminderEnabled,
        ) + AnalyticsEvent.MotionFailSafeKind.entries.map(AnalyticsEvent::MotionFailSafe) +
            JokerType.entries.map(AnalyticsEvent::JokerUsed)
        val snake = Regex("[a-z][a-z0-9_]{0,39}")
        events.forEach { event ->
            assertTrue(snake.matches(event.name), event.name)
            event.params.forEach { (key, value) ->
                assertTrue(snake.matches(key), key)
                assertTrue((value is String && value.length <= 100) || value is Long, "$key=$value")
            }
        }
    }

    @Test
    fun `the clue_lang user property is the language code`() {
        val property = AnalyticsUserProperty.ClueLang(ClueLanguage.EN)

        assertEquals("clue_lang", property.name)
        assertEquals("en", property.value)
    }
}
