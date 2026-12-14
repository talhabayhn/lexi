package dev.talhabayhan.lexi.core.domain.reminder

import dev.talhabayhan.lexi.core.domain.model.CardId
import dev.talhabayhan.lexi.core.domain.repository.SettingsRepository
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguage
import dev.talhabayhan.lexi.core.domain.settings.Settings
import dev.talhabayhan.lexi.core.domain.srs.CardProgress
import dev.talhabayhan.lexi.core.testing.FakeAppClock
import dev.talhabayhan.lexi.core.testing.FakeCardRepository
import dev.talhabayhan.lexi.core.testing.FakeClueLanguageRepository
import dev.talhabayhan.lexi.core.testing.FakeNotificationPermission
import dev.talhabayhan.lexi.core.testing.FakeProgressRepository
import dev.talhabayhan.lexi.core.testing.FakeReminderScheduler
import dev.talhabayhan.lexi.core.testing.FakeReminderTextProvider
import dev.talhabayhan.lexi.core.testing.FakeSettingsRepository
import dev.talhabayhan.lexi.core.testing.FakeStreakRepository
import dev.talhabayhan.lexi.core.testing.testCard
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RescheduleRemindersTest {
    private val clock = FakeAppClock() // 2026-10-15 12:00 UTC
    private val today = clock.epochDay(clock.nowMs())
    private val settings = FakeSettingsRepository(Settings(dailyReminder = true))
    private val streaks = FakeStreakRepository(listOf(today - 1))
    private val progress = FakeProgressRepository()
    private val permission = FakeNotificationPermission(current = PermissionStatus.GRANTED)
    private val scheduler = FakeReminderScheduler()
    private val texts = FakeReminderTextProvider()
    private val clueLanguages = FakeClueLanguageRepository()
    private val cards = FakeCardRepository(
        (0 until 12).map { testCard("WORD${'A' + it}", id = "a$it", clue = "anlam$it") } +
            testCard("RUDE", id = "rude", tags = setOf("sensitive")),
    )
    private val reschedule = RescheduleReminders(
        settings = settings,
        streaks = streaks,
        progress = progress,
        permission = permission,
        scheduler = scheduler,
        texts = texts,
        clock = clock,
        cards = cards,
        clueLanguages = clueLanguages,
    )

    @Test
    fun `enabled with permission schedules the plan with resolved texts and plan-index ids`() = runTest {
        reschedule()

        val first = scheduler.scheduled.first()
        assertEquals(ScheduledReminder(7_100, today, 20 * 60, "notif_daily_3_title", "notif_daily_3_body"), first)
        assertEquals(
            List(scheduler.scheduled.size) { ScheduledReminder.FIRST_ID + it },
            scheduler.scheduled.map { it.id },
        )
        assertEquals(listOf(0L, 1L, 2L, 6L, 13L), scheduler.scheduled.map { it.epochDay - today })
    }

    @Test
    fun `disabled reminder cancels everything`() = runTest {
        reschedule()
        settings.update { it.copy(dailyReminder = false) }

        reschedule()

        assertEquals(emptyList(), scheduler.scheduled)
        assertEquals(1, scheduler.cancelCalls)
    }

    @Test
    fun `enabled without granted permission schedules nothing`() = runTest {
        for (status in listOf(PermissionStatus.CAN_ASK, PermissionStatus.BLOCKED)) {
            permission.current = status

            reschedule()

            assertEquals(emptyList(), scheduler.scheduled)
            assertEquals(0, scheduler.replaceCalls)
        }
        assertEquals(0, permission.requestCalls)
    }

    @Test
    fun `revoking the permission after scheduling cancels the scheduled reminders`() = runTest {
        reschedule()
        assertTrue(scheduler.scheduled.isNotEmpty())

        permission.current = PermissionStatus.BLOCKED
        reschedule()

        assertEquals(emptyList(), scheduler.scheduled)
        assertEquals(1, scheduler.cancelCalls)
    }

    @Test
    fun `the texts are asked for in the clue language`() = runTest {
        clueLanguages.current = ClueLanguage.EN

        reschedule()

        assertTrue(texts.languages.isNotEmpty())
        assertTrue(texts.languages.all { it == ClueLanguage.EN })
    }

    @Test
    fun `an unreadable clue language asks for no language so the English copy is used`() = runTest {
        clueLanguages.unavailable = true

        reschedule()

        assertTrue(scheduler.scheduled.isNotEmpty())
        assertTrue(texts.languages.all { it == null })
    }

    @Test
    fun `the words are read in the clue language`() = runTest {
        clueLanguages.current = ClueLanguage.EN
        progress.save(List(3) { CardProgress(CardId("a$it"), box = 1, dueEpochDay = today - 1, seen = 1) })
        settings.update { it.copy(reminderShowWord = true) }

        reschedule()

        assertTrue(cards.languagesRead.isNotEmpty())
        assertTrue(cards.languagesRead.all { it == ClueLanguage.EN })
    }

    @Test
    fun `run rebuilds the texts when the stored clue language changes`() = runTest {
        startRun()
        advanceTimeBy(RescheduleReminders.DEFAULT_DEBOUNCE_MS + 1)
        assertEquals(ClueLanguage.TR, texts.languages.last())

        // The fake texts do not depend on the language, so the plan is equal; what counts is that they are asked again.
        clueLanguages.current = ClueLanguage.EN
        settings.update { it.copy(clueLanguage = ClueLanguage.EN) }
        advanceTimeBy(RescheduleReminders.DEFAULT_DEBOUNCE_MS + 1)

        assertEquals(ClueLanguage.EN, texts.languages.last())
    }

    @Test
    fun `uses the local minute of now to skip a passed reminder`() = runTest {
        clock.currentMs = today * FakeAppClock.MS_PER_DAY + (20 * 60 + 5) * FakeAppClock.MS_PER_MINUTE

        reschedule()

        assertEquals(today + 1, scheduler.scheduled.first().epochDay)
    }

    @Test
    fun `due notebook cards drive the review variant`() = runTest {
        progress.save(
            List(5) { CardProgress(CardId("a$it"), box = 1, dueEpochDay = today - 1) } +
                CardProgress(CardId("mastered"), box = 4, dueEpochDay = today - 1, mastered = true) +
                CardProgress(CardId("removed"), box = null, dueEpochDay = null),
        )

        reschedule()

        assertEquals("notif_review_1_body:5", scheduler.scheduled.first().body)
    }

    @Test
    fun `the review count leaves out due cards without a clue in the clue language`() = runTest {
        clueLanguages.current = ClueLanguage.EN
        cards.missingClues += ClueLanguage.EN to CardId("a5")
        progress.save(List(6) { CardProgress(CardId("a$it"), box = 1, dueEpochDay = today - 1) })

        reschedule()

        assertEquals("notif_review_1_body:5", scheduler.scheduled.first().body)

        clueLanguages.current = ClueLanguage.TR
        reschedule()

        assertEquals("notif_review_1_body:6", scheduler.scheduled.first().body)
    }

    @Test
    fun `the review count keeps every due card when the clue ids can't be read`() = runTest {
        clueLanguages.unavailable = true
        cards.clueLanguages = clueLanguages
        cards.missingClues += ClueLanguage.TR to CardId("a5")
        progress.save(List(6) { CardProgress(CardId("a$it"), box = 1, dueEpochDay = today - 1) })

        reschedule()

        assertEquals("notif_review_1_body:6", scheduler.scheduled.first().body)
    }

    @Test
    fun `review variants are left out when the review setting is off`() = runTest {
        progress.save(List(12) { CardProgress(CardId("a$it"), box = 1, dueEpochDay = today) })
        settings.update { it.copy(reviewReminders = false) }

        reschedule()

        assertTrue(scheduler.scheduled.none { it.title.startsWith("notif_review") })
    }

    @Test
    fun `run reschedules once after changes settle`() = runTest {
        startRun()
        advanceTimeBy(RescheduleReminders.DEFAULT_DEBOUNCE_MS + 1)
        assertEquals(1, scheduler.replaceCalls)

        settings.update { it.copy(reminderMinuteOfDay = 21 * 60) }
        advanceTimeBy(100)
        settings.update { it.copy(reminderMinuteOfDay = 21 * 60 + 30) }
        advanceTimeBy(RescheduleReminders.DEFAULT_DEBOUNCE_MS + 1)

        assertEquals(2, scheduler.replaceCalls)
        assertTrue(scheduler.scheduled.all { it.minuteOfDay == 21 * 60 + 30 })
    }

    @Test
    fun `run follows a play day and ignores unrelated settings`() = runTest {
        startRun()
        advanceTimeBy(RescheduleReminders.DEFAULT_DEBOUNCE_MS + 1)

        settings.update { it.copy(soundEffects = false) }
        advanceTimeBy(RescheduleReminders.DEFAULT_DEBOUNCE_MS + 1)
        assertEquals(1, scheduler.replaceCalls)

        streaks.days = listOf(today - 1, today)
        advanceTimeBy(RescheduleReminders.DEFAULT_DEBOUNCE_MS + 1)
        assertEquals(2, scheduler.replaceCalls)
        assertEquals(today + 1, scheduler.scheduled.first().epochDay)
    }

    @Test
    fun `run cancels when the reminder is turned off`() = runTest {
        startRun()
        advanceTimeBy(RescheduleReminders.DEFAULT_DEBOUNCE_MS + 1)

        settings.update { it.copy(dailyReminder = false) }
        advanceTimeBy(RescheduleReminders.DEFAULT_DEBOUNCE_MS + 1)

        assertEquals(emptyList(), scheduler.scheduled)
        assertEquals(1, scheduler.cancelCalls)
    }

    @Test
    fun `a failing scheduler does not throw and the next call schedules again`() = runTest {
        scheduler.failure = IllegalStateException("exact alarms revoked")

        reschedule()

        assertEquals(emptyList(), scheduler.scheduled)
        scheduler.failure = null
        reschedule()
        assertTrue(scheduler.scheduled.isNotEmpty())
    }

    @Test
    fun `run survives a failing scheduler and retries the same plan on the next change`() = runTest {
        scheduler.failure = IllegalStateException("binder died")
        startRun()
        advanceTimeBy(RescheduleReminders.DEFAULT_DEBOUNCE_MS + 1)
        assertEquals(1, scheduler.replaceCalls)
        assertEquals(emptyList(), scheduler.scheduled)

        scheduler.failure = null
        // Same plan (an unrelated play day of the past): still scheduled, the failed attempt didn't count.
        streaks.days = listOf(today - 30, today - 1)
        advanceTimeBy(RescheduleReminders.DEFAULT_DEBOUNCE_MS + 1)

        assertEquals(2, scheduler.replaceCalls)
        assertTrue(scheduler.scheduled.isNotEmpty())
    }

    @Test
    fun `a failing settings flow does not throw from invoke`() = runTest {
        val failing = rescheduleWith(ThrowingSettingsRepository(settings, failures = Int.MAX_VALUE))

        failing()

        assertEquals(0, scheduler.replaceCalls)
    }

    @Test
    fun `run re-subscribes after the settings flow fails`() = runTest {
        val failing = rescheduleWith(ThrowingSettingsRepository(settings, failures = 2))
        backgroundScope.launch { failing.run(retryDelayMs = 1_000) }
        runCurrent()
        advanceTimeBy(RescheduleReminders.DEFAULT_DEBOUNCE_MS + 1)
        assertEquals(0, scheduler.replaceCalls)

        // Retries after 1 s and 2 s; the third subscription delivers.
        advanceTimeBy(3_000 + RescheduleReminders.DEFAULT_DEBOUNCE_MS + 1)
        assertEquals(1, scheduler.replaceCalls)

        settings.update { it.copy(reminderMinuteOfDay = 21 * 60) }
        advanceTimeBy(RescheduleReminders.DEFAULT_DEBOUNCE_MS + 1)
        assertEquals(2, scheduler.replaceCalls)
        assertTrue(scheduler.scheduled.all { it.minuteOfDay == 21 * 60 })
    }

    private fun rescheduleWith(settingsRepository: SettingsRepository) = RescheduleReminders(
        settings = settingsRepository,
        streaks = streaks,
        progress = progress,
        permission = permission,
        scheduler = scheduler,
        texts = texts,
        clock = clock,
        cards = cards,
        clueLanguages = clueLanguages,
    )

    private fun TestScope.startRun() {
        backgroundScope.launch { reschedule.run() }
        runCurrent()
    }

    /** The first [failures] subscriptions of [settings] fail like a DataStore read error, later ones delegate. */
    private class ThrowingSettingsRepository(private val delegate: FakeSettingsRepository, private var failures: Int) :
        SettingsRepository by delegate {
        override val settings: Flow<Settings> = flow {
            if (failures > 0) {
                failures--
                throw IllegalStateException("DataStore read failed")
            }
            emitAll(delegate.settings)
        }
    }

    private suspend fun answered(vararg ids: String, due: Boolean = false) = progress.save(
        ids.map {
            CardProgress(CardId(it), box = if (due) 1 else null, dueEpochDay = if (due) today else null, seen = 2)
        },
    )

    private fun wordReminders() = scheduler.scheduled.filter { it.title.startsWith("notif_word") }

    @Test
    fun `daily reminders in the next 7 days teach distinct words with due words first`() = runTest {
        streaks.days = emptyList()
        answered("a0", "a1", due = true)
        answered("a2", "a3", "a4", "a5", "a6", "a7", "a8", "a9")

        reschedule()

        val words = wordReminders()
        assertTrue(words.isNotEmpty())
        assertTrue(words.all { it.epochDay < today + ReminderWordPicker.WINDOW_DAYS })
        assertEquals(words.map { it.body }.distinct(), words.map { it.body })
        assertTrue(words.take(2).all { it.body.startsWith("worda — ") || it.body.startsWith("wordb — ") })
    }

    @Test
    fun `same day and data give the same schedule`() = runTest {
        answered("a0", "a1", "a2", "a3", "a4", "a5", "a6", "a7")
        reschedule()
        val first = scheduler.scheduled

        reschedule()

        assertEquals(first, scheduler.scheduled)
    }

    @Test
    fun `switch off keeps the regular texts`() = runTest {
        answered("a0", "a1", "a2", "a3")
        settings.update { it.copy(reminderShowWord = false) }

        reschedule()

        assertTrue(wordReminders().isEmpty())
        assertTrue(scheduler.scheduled.isNotEmpty())
    }

    @Test
    fun `no answered words falls back to the regular texts`() = runTest {
        reschedule()

        assertTrue(wordReminders().isEmpty())
        assertEquals("notif_daily_3_title", scheduler.scheduled.first().title)
    }

    @Test
    fun `sensitive and unknown cards are skipped`() = runTest {
        answered("rude", "gone")

        reschedule()

        assertTrue(wordReminders().isEmpty())
    }

    @Test
    fun `a failing content read keeps the regular texts`() = runTest {
        answered("a0", "a1")
        cards.failing = true

        reschedule()

        assertTrue(wordReminders().isEmpty())
        assertTrue(scheduler.scheduled.isNotEmpty())
    }

    @Test
    fun `streak and comeback reminders keep their own texts`() = runTest {
        streaks.days = listOf(today - 5, today - 4)
        answered("a0", "a1", "a2", "a3", "a4", "a5", "a6", "a7", "a8", "a9")

        reschedule()

        assertTrue(scheduler.scheduled.filter { it.title.startsWith("notif_comeback") }.isNotEmpty())
        assertTrue(scheduler.scheduled.filter { it.title.startsWith("notif_comeback") }.none { "—" in it.body })
    }
}
