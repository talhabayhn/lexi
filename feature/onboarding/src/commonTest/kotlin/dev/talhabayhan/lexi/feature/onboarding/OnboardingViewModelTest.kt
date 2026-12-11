package dev.talhabayhan.lexi.feature.onboarding

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import dev.talhabayhan.lexi.core.domain.model.CardId
import dev.talhabayhan.lexi.core.domain.model.Level
import dev.talhabayhan.lexi.core.domain.platform.AppLinks
import dev.talhabayhan.lexi.core.domain.platform.DeviceLanguage
import dev.talhabayhan.lexi.core.domain.repository.ClueLanguageRepository
import dev.talhabayhan.lexi.core.domain.repository.OnboardingRepository
import dev.talhabayhan.lexi.core.domain.settings.AppLanguage
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguage
import dev.talhabayhan.lexi.core.domain.settings.EnsureClueLanguageStored
import dev.talhabayhan.lexi.core.domain.settings.LoadClueLanguageChoices
import dev.talhabayhan.lexi.core.domain.telemetry.AnalyticsEvent
import dev.talhabayhan.lexi.core.testing.FakeAnalyticsTracker
import dev.talhabayhan.lexi.core.testing.FakeCardRepository
import dev.talhabayhan.lexi.core.testing.FakeClueLanguageRepository
import dev.talhabayhan.lexi.core.testing.FakeCrashReporter
import dev.talhabayhan.lexi.core.testing.FakeExamPackRepository
import dev.talhabayhan.lexi.core.testing.FakeOnboardingRepository
import dev.talhabayhan.lexi.core.testing.FakeSettingsRepository
import dev.talhabayhan.lexi.core.testing.testCard
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingViewModelTest {
    private val analytics = FakeAnalyticsTracker()
    private val onboarding = FakeOnboardingRepository()
    private val cards = FakeCardRepository()
    private val settings = FakeSettingsRepository()
    private val crashReporter = FakeCrashReporter()
    private val clueLanguages = FakeClueLanguageRepository()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private var deviceTag = "tr-TR"

    private fun choices() = LoadClueLanguageChoices(
        clueLanguages,
        cards,
        FakeExamPackRepository(),
        DeviceLanguage { deviceTag },
    )

    private fun viewModel(
        handle: SavedStateHandle = SavedStateHandle(),
        repository: OnboardingRepository = onboarding,
        loadChoices: LoadClueLanguageChoices = choices(),
    ) = OnboardingViewModel(
        repository,
        cards,
        settings,
        analytics,
        crashReporter,
        clueLanguages,
        loadChoices,
        EnsureClueLanguageStored(settings, clueLanguages),
        handle,
    )

    /** Turkish and English clues are offered (the debug build with a second language). */
    private fun twoLanguages() {
        cards.cards = listOf(testCard("KITCHEN", id = "a1-kitchen"))
        cards.cluesByLanguage[ClueLanguage.TR to CardId("a1-kitchen")] = "yemek pişirilen ev bölümü"
        cards.cluesByLanguage[ClueLanguage.EN to CardId("a1-kitchen")] = "the room where you cook food"
        clueLanguages.available = listOf(ClueLanguage.TR, ClueLanguage.EN)
    }

    private fun OnboardingViewModel.picker() = state.value.clueStep as ClueStepState.Picker

    private fun levelChoice(handle: SavedStateHandle = SavedStateHandle()) = viewModel(handle).apply {
        repeat(3) { onIntent(OnboardingIntent.Next) }
        assertEquals(OnboardingStep.LevelChoice, state.value.currentStep)
    }

    @Test
    fun `step navigation progresses forward and backward through steps`() = runTest {
        val vm = viewModel()
        assertEquals(OnboardingStep.Step1, vm.state.value.currentStep)

        vm.onIntent(OnboardingIntent.Next)
        assertEquals(OnboardingStep.Step2, vm.state.value.currentStep)

        vm.onIntent(OnboardingIntent.Next)
        assertEquals(OnboardingStep.Step3, vm.state.value.currentStep)

        vm.onIntent(OnboardingIntent.Next)
        assertEquals(OnboardingStep.LevelChoice, vm.state.value.currentStep)

        vm.onIntent(OnboardingIntent.Next)
        assertEquals(OnboardingStep.LevelChoice, vm.state.value.currentStep)

        vm.onIntent(OnboardingIntent.StartLevelTest)
        assertEquals(OnboardingStep.LevelTestIntro, vm.state.value.currentStep)

        vm.onIntent(OnboardingIntent.Back)
        assertEquals(OnboardingStep.LevelChoice, vm.state.value.currentStep)

        vm.onIntent(OnboardingIntent.Back)
        assertEquals(OnboardingStep.Step3, vm.state.value.currentStep)

        vm.onIntent(OnboardingIntent.Back)
        assertEquals(OnboardingStep.Step2, vm.state.value.currentStep)

        vm.onIntent(OnboardingIntent.Back)
        assertEquals(OnboardingStep.Step1, vm.state.value.currentStep)
    }

    @Test
    fun `the step survives process death through the saved state`() = runTest {
        val handle = SavedStateHandle()
        viewModel(handle).onIntent(OnboardingIntent.Next)

        assertEquals(OnboardingStep.Step2, viewModel(handle).state.value.currentStep)
    }

    @Test
    fun `a restored intro warms up the level cards again`() = runTest {
        val handle = SavedStateHandle()
        levelChoice(handle).onIntent(OnboardingIntent.StartLevelTest)
        val readsBefore = cards.reads

        val restored = viewModel(handle)

        assertEquals(OnboardingStep.LevelTestIntro, restored.state.value.currentStep)
        assertEquals(readsBefore + 1, cards.reads)
    }

    @Test
    fun `after process death during the level test the restored screen shows the level choice`() = runTest {
        val handle = SavedStateHandle()
        levelChoice(handle).apply {
            onIntent(OnboardingIntent.StartLevelTest)
            onIntent(OnboardingIntent.BeginLevelTest)
            onIntent(OnboardingIntent.LevelTestOpened)
            onIntent(OnboardingIntent.ScreenStopped)
        }

        assertEquals(OnboardingStep.LevelChoice, viewModel(handle).state.value.currentStep)
    }

    @Test
    fun `process death before the level test covered the screen still restores the level choice`() = runTest {
        val handle = SavedStateHandle()
        levelChoice(handle).apply {
            onIntent(OnboardingIntent.StartLevelTest)
            onIntent(OnboardingIntent.BeginLevelTest)
            onIntent(OnboardingIntent.LevelTestOpened)
        }

        val restored = viewModel(handle)
        assertEquals(OnboardingStep.LevelChoice, restored.state.value.currentStep)

        // The level test is gone from this screen's point of view: a later stop changes nothing.
        restored.onIntent(OnboardingIntent.StartLevelTest)
        restored.onIntent(OnboardingIntent.ScreenStopped)
        assertEquals(OnboardingStep.LevelTestIntro, restored.state.value.currentStep)
    }

    @Test
    fun `skip from step 1 finishes with A1 and sets completed flag`() = runTest {
        val vm = viewModel()
        vm.effects.test {
            vm.onIntent(OnboardingIntent.Skip)

            assertEquals(OnboardingEffect.NavigateToHome, awaitItem())
            assertTrue(onboarding.onboardingCompleted.first())
            assertEquals(Level.A1, onboarding.selectedLevel.first())
            assertEquals(listOf<AnalyticsEvent>(AnalyticsEvent.OnboardingComplete(ClueLanguage.TR)), analytics.events)
        }
    }

    @Test
    fun `skip from step 2 finishes with A1 and sets completed flag`() = runTest {
        val vm = viewModel()
        vm.onIntent(OnboardingIntent.Next)
        assertEquals(OnboardingStep.Step2, vm.state.value.currentStep)

        vm.effects.test {
            vm.onIntent(OnboardingIntent.Skip)

            assertEquals(OnboardingEffect.NavigateToHome, awaitItem())
            assertTrue(onboarding.onboardingCompleted.first())
            assertEquals(Level.A1, onboarding.selectedLevel.first())
        }
    }

    @Test
    fun `skip from step 3 finishes with A1 and sets completed flag`() = runTest {
        val vm = viewModel()
        vm.onIntent(OnboardingIntent.Next)
        vm.onIntent(OnboardingIntent.Next)
        assertEquals(OnboardingStep.Step3, vm.state.value.currentStep)

        vm.effects.test {
            vm.onIntent(OnboardingIntent.Skip)

            assertEquals(OnboardingEffect.NavigateToHome, awaitItem())
            assertTrue(onboarding.onboardingCompleted.first())
            assertEquals(Level.A1, onboarding.selectedLevel.first())
        }
    }

    @Test
    fun `skip from level choice finishes with A1 and sets completed flag`() = runTest {
        val vm = viewModel()
        vm.onIntent(OnboardingIntent.Next)
        vm.onIntent(OnboardingIntent.Next)
        vm.onIntent(OnboardingIntent.Next)
        assertEquals(OnboardingStep.LevelChoice, vm.state.value.currentStep)

        vm.effects.test {
            vm.onIntent(OnboardingIntent.Skip)

            assertEquals(OnboardingEffect.NavigateToHome, awaitItem())
            assertTrue(onboarding.onboardingCompleted.first())
            assertEquals(Level.A1, onboarding.selectedLevel.first())
        }
    }

    @Test
    fun `skip from the level test intro finishes with A1 and sets completed flag`() = runTest {
        val vm = levelChoice()
        vm.onIntent(OnboardingIntent.StartLevelTest)

        vm.effects.test {
            vm.onIntent(OnboardingIntent.Skip)

            assertEquals(OnboardingEffect.NavigateToHome, awaitItem())
            assertTrue(onboarding.onboardingCompleted.first())
            assertEquals(Level.A1, onboarding.selectedLevel.first())
        }
    }

    @Test
    fun `a level chip saves the level and sets completed flag and navigates home`() = runTest {
        val vm = levelChoice()

        vm.effects.test {
            vm.onIntent(OnboardingIntent.PickLevel(Level.B2))

            assertEquals(OnboardingEffect.NavigateToHome, awaitItem())
            assertTrue(onboarding.onboardingCompleted.first())
            assertEquals(Level.B2, onboarding.selectedLevel.first())
            assertEquals(Level.B2, vm.state.value.selectedLevel)
            assertEquals(listOf<AnalyticsEvent>(AnalyticsEvent.OnboardingComplete(ClueLanguage.TR)), analytics.events)
        }
    }

    @Test
    fun `a second tap while finishing saves and navigates once`() = runTest {
        val vm = levelChoice()

        vm.effects.test {
            vm.onIntent(OnboardingIntent.PickLevel(Level.B2))
            vm.onIntent(OnboardingIntent.PickLevel(Level.C1))

            assertEquals(OnboardingEffect.NavigateToHome, awaitItem())
            expectNoEvents()
            assertEquals(Level.B2, onboarding.selectedLevel.first())
            assertEquals(1, analytics.events.size)
        }
    }

    @Test
    fun `the level test button opens the intro and warms up the level cards`() = runTest {
        val vm = levelChoice()

        vm.effects.test {
            vm.onIntent(OnboardingIntent.StartLevelTest)

            assertEquals(OnboardingStep.LevelTestIntro, vm.state.value.currentStep)
            assertEquals(1, cards.reads)
            expectNoEvents()
        }
        // Once per screen: back and in again reads nothing more.
        vm.onIntent(OnboardingIntent.Back)
        assertEquals(OnboardingStep.LevelChoice, vm.state.value.currentStep)
        vm.onIntent(OnboardingIntent.StartLevelTest)
        assertEquals(1, cards.reads)
        assertFalse(onboarding.onboardingCompleted.first())
    }

    @Test
    fun `a failed warm-up is ignored`() = runTest {
        cards.failing = true
        val vm = levelChoice()

        vm.onIntent(OnboardingIntent.StartLevelTest)

        assertEquals(OnboardingStep.LevelTestIntro, vm.state.value.currentStep)
        assertEquals(1, cards.reads)
    }

    @Test
    fun `begin starts the level test without saving anything`() = runTest {
        val vm = levelChoice()
        vm.onIntent(OnboardingIntent.StartLevelTest)

        vm.effects.test {
            vm.onIntent(OnboardingIntent.BeginLevelTest)

            assertEquals(OnboardingEffect.StartLevelTest, awaitItem())
            assertEquals(OnboardingStep.LevelTestIntro, vm.state.value.currentStep)
            assertFalse(onboarding.onboardingCompleted.first())
        }
    }

    @Test
    fun `begin outside the intro does nothing`() = runTest {
        val vm = levelChoice()

        vm.effects.test {
            vm.onIntent(OnboardingIntent.BeginLevelTest)

            expectNoEvents()
        }
    }

    @Test
    fun `once the level test covers the screen it returns to the level choice`() = runTest {
        val vm = levelChoice()
        vm.onIntent(OnboardingIntent.StartLevelTest)
        vm.onIntent(OnboardingIntent.BeginLevelTest)
        vm.onIntent(OnboardingIntent.LevelTestOpened)

        vm.onIntent(OnboardingIntent.ScreenStopped)

        assertEquals(OnboardingStep.LevelChoice, vm.state.value.currentStep)
    }

    @Test
    fun `a refused level test navigation keeps the intro when the screen stops later`() = runTest {
        val vm = levelChoice()
        vm.onIntent(OnboardingIntent.StartLevelTest)
        vm.onIntent(OnboardingIntent.BeginLevelTest)

        vm.onIntent(OnboardingIntent.ScreenStopped)

        assertEquals(OnboardingStep.LevelTestIntro, vm.state.value.currentStep)
    }

    @Test
    fun `going to the background on the intro keeps the intro`() = runTest {
        val vm = levelChoice()
        vm.onIntent(OnboardingIntent.StartLevelTest)

        vm.onIntent(OnboardingIntent.ScreenStopped)

        assertEquals(OnboardingStep.LevelTestIntro, vm.state.value.currentStep)
    }

    @Test
    fun `the level test button only works on the level choice`() = runTest {
        val vm = viewModel()

        vm.onIntent(OnboardingIntent.StartLevelTest)

        assertEquals(OnboardingStep.Step1, vm.state.value.currentStep)
        assertEquals(0, cards.reads)
    }

    @Test
    fun `the analytics checkbox starts unchecked and nothing is stored`() = runTest {
        val vm = viewModel()

        assertFalse(vm.state.value.analyticsConsent)
        assertFalse(settings.settings.value.analyticsConsent)
    }

    @Test
    fun `finishing without ticking the checkbox keeps analytics off`() = runTest {
        val vm = levelChoice()

        vm.onIntent(OnboardingIntent.PickLevel(Level.B1))

        assertFalse(settings.settings.value.analyticsConsent)
    }

    @Test
    fun `a failed save is reported and stays on the level choice and a later pick still finishes`() = runTest {
        val vm = levelChoice()

        vm.effects.test {
            onboarding.failingWrites = true
            vm.onIntent(OnboardingIntent.PickLevel(Level.B1))

            // Not silent: the screen shows its save error.
            assertEquals(OnboardingEffect.SaveFailed, awaitItem())
            expectNoEvents()
            assertEquals(OnboardingStep.LevelChoice, vm.state.value.currentStep)
            assertFalse(onboarding.onboardingCompleted.first())
            assertEquals(listOf("onboarding not saved"), crashReporter.recorded.map { it.second })
            assertTrue(analytics.events.isEmpty())

            onboarding.failingWrites = false
            vm.onIntent(OnboardingIntent.PickLevel(Level.B1))

            assertEquals(OnboardingEffect.NavigateToHome, awaitItem())
            assertTrue(onboarding.onboardingCompleted.first())
            assertEquals(Level.B1, onboarding.selectedLevel.first())
        }
    }

    @Test
    fun `ticking the checkbox stores the consent and unticking withdraws it`() = runTest {
        val vm = viewModel()

        vm.onIntent(OnboardingIntent.SetAnalyticsConsent(true))
        assertTrue(vm.state.value.analyticsConsent)
        assertTrue(settings.settings.value.analyticsConsent)

        vm.onIntent(OnboardingIntent.SetAnalyticsConsent(false))
        assertFalse(vm.state.value.analyticsConsent)
        assertFalse(settings.settings.value.analyticsConsent)
    }

    @Test
    fun `the privacy link opens the Turkish policy for a Turkish UI`() = runTest {
        settings.update { it.copy(appLanguage = AppLanguage.TR) }
        val vm = viewModel()

        vm.effects.test {
            vm.onIntent(OnboardingIntent.OpenPrivacy)
            assertEquals(OnboardingEffect.OpenUrl("https://talhabayhn.github.io/lexi/tr/privacy/"), awaitItem())
        }
    }

    @Test
    fun `the privacy link opens the policy`() = runTest {
        settings.update { it.copy(appLanguage = AppLanguage.EN) }
        val vm = viewModel()

        vm.effects.test {
            vm.onIntent(OnboardingIntent.OpenPrivacy)
            assertEquals(OnboardingEffect.OpenUrl(AppLinks.PRIVACY_POLICY), awaitItem())
        }
    }

    @Test
    fun `first-run routing navigates to home when already completed`() = runTest {
        val completedRepo = FakeOnboardingRepository(initialCompleted = true)
        val vm = viewModel(repository = completedRepo)

        vm.effects.test {
            assertEquals(OnboardingEffect.NavigateToHome, awaitItem())
        }
    }

    @Test
    fun `first-run routing does not navigate away when not completed`() = runTest {
        val freshRepo = FakeOnboardingRepository(initialCompleted = false)
        val vm = viewModel(repository = freshRepo)

        assertFalse(freshRepo.onboardingCompleted.first())
        assertEquals(OnboardingStep.Step1, vm.state.value.currentStep)
    }

    // --- Step 1: the clue language picker (2.9) ---

    @Test
    fun `with one clue language step 1 stays today's page and nothing is stored`() = runTest {
        val vm = viewModel()

        assertEquals(ClueStepState.Legacy, vm.state.value.clueStep)
        vm.onIntent(OnboardingIntent.Next)
        vm.onIntent(OnboardingIntent.Skip)

        assertEquals(null, settings.settings.value.clueLanguage)
    }

    @Test
    fun `a failed content read keeps today's step 1`() = runTest {
        twoLanguages()
        cards.failing = true

        val vm = viewModel()

        assertEquals(ClueStepState.Legacy, vm.state.value.clueStep)
        assertEquals(1, crashReporter.recorded.size)
    }

    @Test
    fun `finishing after a failed content read stores the language the rule picks and not Turkish by default`() =
        runTest {
            twoLanguages()
            clueLanguages.current = ClueLanguage.EN
            cards.failing = true
            val vm = viewModel()
            assertEquals(ClueStepState.Legacy, vm.state.value.clueStep)

            vm.onIntent(OnboardingIntent.Skip)

            assertEquals(ClueLanguage.EN, settings.settings.value.clueLanguage)
            assertTrue(onboarding.onboardingCompleted.first())
        }

    @Test
    fun `skip while the content is still being read waits for it and stores the shown language first`() = runTest {
        twoLanguages()
        val gate = CompletableDeferred<Unit>()
        val slow = object : ClueLanguageRepository by clueLanguages {
            override suspend fun available(): List<ClueLanguage> {
                gate.await()
                return clueLanguages.available()
            }
        }
        val vm = viewModel(
            loadChoices = LoadClueLanguageChoices(slow, cards, FakeExamPackRepository(), DeviceLanguage { deviceTag }),
        )
        assertEquals(ClueStepState.Loading, vm.state.value.clueStep)

        vm.onIntent(OnboardingIntent.Skip)

        // Nothing is decided while the read is open: no language stored, onboarding not completed.
        assertEquals(null, settings.settings.value.clueLanguage)
        assertFalse(onboarding.onboardingCompleted.first())

        gate.complete(Unit)

        assertEquals(ClueLanguage.TR, settings.settings.value.clueLanguage)
        assertTrue(onboarding.onboardingCompleted.first())
    }

    @Test
    fun `finishing after a failed content read stops when the rule's language cannot be resolved`() = runTest {
        twoLanguages()
        cards.failing = true
        val vm = viewModel()
        clueLanguages.unavailable = true

        vm.onIntent(OnboardingIntent.Skip)

        assertFalse(onboarding.onboardingCompleted.first())
        assertEquals(null, settings.settings.value.clueLanguage)

        clueLanguages.unavailable = false
        vm.onIntent(OnboardingIntent.Skip)
        assertTrue(onboarding.onboardingCompleted.first())
    }

    @Test
    fun `a failed content read never overwrites an already stored language`() = runTest {
        twoLanguages()
        settings.update { it.copy(clueLanguage = ClueLanguage.TR) }
        clueLanguages.current = ClueLanguage.EN
        cards.failing = true
        val vm = viewModel()

        vm.onIntent(OnboardingIntent.Skip)

        assertEquals(ClueLanguage.TR, settings.settings.value.clueLanguage)
    }

    @Test
    fun `a Turkish device sees Turkish selected and English while an English device only English`() = runTest {
        twoLanguages()

        val turkish = viewModel().picker()
        assertEquals(ClueLanguage.TR, turkish.selected)
        assertEquals(
            listOf(ClueLanguage.TR, ClueLanguage.EN),
            turkish.choices.cards(turkish.selected).map {
                it.language
            },
        )
        assertEquals("yemek pişirilen ev bölümü", turkish.choices.choice(ClueLanguage.TR)?.sample)

        deviceTag = "en-US"
        val english = viewModel().picker()
        assertEquals(ClueLanguage.EN, english.selected)
        assertEquals(listOf(ClueLanguage.EN), english.choices.cards(english.selected).map { it.language })
        assertTrue(english.choices.hasMoreThan(english.choices.cards(english.selected)))
    }

    @Test
    fun `an already stored language is the selected one`() = runTest {
        twoLanguages()
        settings.update { it.copy(clueLanguage = ClueLanguage.EN) }

        assertEquals(ClueLanguage.EN, viewModel().picker().selected)
    }

    @Test
    fun `selecting a card or a sheet row changes the selection but stores nothing yet`() = runTest {
        twoLanguages()
        val vm = viewModel()

        vm.onIntent(OnboardingIntent.SelectClueLanguage(ClueLanguage.EN))

        assertEquals(ClueLanguage.EN, vm.picker().selected)
        assertEquals(null, settings.settings.value.clueLanguage)
        // A language the content does not offer is ignored.
        vm.onIntent(OnboardingIntent.SelectClueLanguage(ClueLanguage("de")))
        assertEquals(ClueLanguage.EN, vm.picker().selected)
    }

    @Test
    fun `the sheet opens and closes and a pick keeps it open`() = runTest {
        twoLanguages()
        val vm = viewModel()

        vm.onIntent(OnboardingIntent.OpenClueSheet)
        vm.onIntent(OnboardingIntent.SelectClueLanguage(ClueLanguage.EN))
        assertTrue(vm.picker().sheetVisible)

        vm.onIntent(OnboardingIntent.CloseClueSheet)
        assertFalse(vm.picker().sheetVisible)
    }

    @Test
    fun `continue stores the language when step 1 is left`() = runTest {
        twoLanguages()
        val vm = viewModel()
        vm.onIntent(OnboardingIntent.SelectClueLanguage(ClueLanguage.EN))

        vm.onIntent(OnboardingIntent.Next)

        assertEquals(OnboardingStep.Step2, vm.state.value.currentStep)
        assertEquals(ClueLanguage.EN, settings.settings.value.clueLanguage)
    }

    @Test
    fun `the selection as shown is stored on continue even if nothing was tapped`() = runTest {
        twoLanguages()
        val vm = viewModel()

        vm.onIntent(OnboardingIntent.Next)

        assertEquals(ClueLanguage.TR, settings.settings.value.clueLanguage)
    }

    @Test
    fun `back on step 1 and leaving the app on step 1 keep the shown selection`() = runTest {
        twoLanguages()
        val back = viewModel()
        back.onIntent(OnboardingIntent.SelectClueLanguage(ClueLanguage.EN))
        back.onIntent(OnboardingIntent.Back)
        assertEquals(ClueLanguage.EN, settings.settings.value.clueLanguage)

        settings.update { it.copy(clueLanguage = null) }
        val stopped = viewModel()
        stopped.onIntent(OnboardingIntent.SelectClueLanguage(ClueLanguage.EN))
        stopped.onIntent(OnboardingIntent.ScreenStopped)
        assertEquals(ClueLanguage.EN, settings.settings.value.clueLanguage)
    }

    @Test
    fun `skip stores the shown language before the onboarding completes`() = runTest {
        twoLanguages()
        val vm = viewModel()
        vm.onIntent(OnboardingIntent.SelectClueLanguage(ClueLanguage.EN))

        vm.effects.test {
            vm.onIntent(OnboardingIntent.Skip)
            assertEquals(OnboardingEffect.NavigateToHome, awaitItem())
        }

        assertEquals(ClueLanguage.EN, settings.settings.value.clueLanguage)
        assertTrue(onboarding.onboardingCompleted.first())
    }

    /**
     * Onboarding done with no stored language reads as Turkish (2.17), so the language must already be stored when
     * the completed flag is set, whichever way the onboarding ends.
     */
    @Test
    fun `the clue language is stored before the onboarding is marked completed`() = runTest {
        twoLanguages()
        val storedWhenCompleted = mutableListOf<ClueLanguage?>()
        val repository = object : OnboardingRepository by onboarding {
            override suspend fun setOnboardingCompleted(completed: Boolean) {
                storedWhenCompleted += settings.settings.value.clueLanguage
                onboarding.setOnboardingCompleted(completed)
            }
        }

        // Skip from step 1, and a level chip after walking through every step.
        val skipped = viewModel(repository = repository)
        skipped.onIntent(OnboardingIntent.SelectClueLanguage(ClueLanguage.EN))
        skipped.onIntent(OnboardingIntent.Skip)
        settings.update { it.copy(clueLanguage = null) }
        val picked = viewModel(repository = repository)
        picked.onIntent(OnboardingIntent.SelectClueLanguage(ClueLanguage.EN))
        repeat(3) { picked.onIntent(OnboardingIntent.Next) }
        settings.update { it.copy(clueLanguage = null) }
        // Back to nothing stored: a level chip on the level choice still stores the shown language first.
        picked.onIntent(OnboardingIntent.PickLevel(Level.B1))

        assertEquals(listOf<ClueLanguage?>(ClueLanguage.EN, ClueLanguage.EN), storedWhenCompleted)
    }

    @Test
    fun `a language that cannot be stored keeps the player on the step and reports it and shows the error`() = runTest {
        twoLanguages()
        val vm = viewModel()
        settings.failingWrites = true

        vm.effects.test {
            vm.onIntent(OnboardingIntent.Skip)

            assertEquals(OnboardingEffect.SaveFailed, awaitItem())
            assertFalse(onboarding.onboardingCompleted.first())
            assertEquals(1, crashReporter.recorded.size)
        }
    }

    @Test
    fun `a level chip whose clue language cannot be stored shows the error and a retry finishes`() = runTest {
        twoLanguages()
        val vm = levelChoice()

        vm.effects.test {
            settings.failingWrites = true
            vm.onIntent(OnboardingIntent.PickLevel(Level.A2))

            assertEquals(OnboardingEffect.SaveFailed, awaitItem())
            assertEquals(OnboardingStep.LevelChoice, vm.state.value.currentStep)
            assertFalse(onboarding.onboardingCompleted.first())

            settings.failingWrites = false
            vm.onIntent(OnboardingIntent.PickLevel(Level.A2))

            assertEquals(OnboardingEffect.NavigateToHome, awaitItem())
            assertEquals(ClueLanguage.TR, settings.settings.value.clueLanguage)
        }
    }

    @Test
    fun `the selection survives process death`() = runTest {
        twoLanguages()
        val handle = SavedStateHandle()
        viewModel(handle).onIntent(OnboardingIntent.SelectClueLanguage(ClueLanguage.EN))

        assertEquals(ClueLanguage.EN, viewModel(handle).picker().selected)
    }
}
