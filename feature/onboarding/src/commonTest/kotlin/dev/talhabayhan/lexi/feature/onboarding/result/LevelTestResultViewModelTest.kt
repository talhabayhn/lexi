package dev.talhabayhan.lexi.feature.onboarding.result

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import dev.talhabayhan.lexi.core.domain.model.Level
import dev.talhabayhan.lexi.core.domain.repository.OnboardingRepository
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguage
import dev.talhabayhan.lexi.core.domain.settings.EnsureClueLanguageStored
import dev.talhabayhan.lexi.core.domain.telemetry.AnalyticsEvent
import dev.talhabayhan.lexi.core.testing.FakeAnalyticsTracker
import dev.talhabayhan.lexi.core.testing.FakeClueLanguageRepository
import dev.talhabayhan.lexi.core.testing.FakeCrashReporter
import dev.talhabayhan.lexi.core.testing.FakeOnboardingRepository
import dev.talhabayhan.lexi.core.testing.FakeSettingsRepository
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
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class LevelTestResultViewModelTest {
    private val analytics = FakeAnalyticsTracker()
    private val onboarding = FakeOnboardingRepository()
    private val crashReporter = FakeCrashReporter()
    private val clueLanguages = FakeClueLanguageRepository()
    private val settings = FakeSettingsRepository()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel(
        level: String = "B1",
        handle: SavedStateHandle = SavedStateHandle(),
        repository: OnboardingRepository = onboarding,
    ) = LevelTestResultViewModel(
        LevelTestResultRoute(level),
        repository,
        analytics,
        crashReporter,
        clueLanguages,
        EnsureClueLanguageStored(settings, clueLanguages),
        handle,
    )

    @Test
    fun `shows the placement of the route on the result page`() {
        val state = viewModel("C1").state.value

        assertEquals(Level.C1, state.level)
        assertEquals(LevelTestResultPage.Result, state.page)
    }

    @Test
    fun `the picker page survives process death through the saved state`() {
        val handle = SavedStateHandle()
        val first = viewModel("B1", handle)
        first.onIntent(LevelTestResultIntent.ChangeLevel)

        val restored =
            viewModel("B1", handle)

        assertEquals(LevelTestResultPage.Picker, restored.state.value.page)
    }

    @Test
    fun `going back from the picker is saved too`() {
        val handle = SavedStateHandle()
        val first = viewModel("B1", handle)
        first.onIntent(LevelTestResultIntent.ChangeLevel)
        first.onIntent(LevelTestResultIntent.Back)

        val restored =
            viewModel("B1", handle)

        assertEquals(LevelTestResultPage.Result, restored.state.value.page)
    }

    @Test
    fun `an unknown level name falls back to A1`() {
        assertEquals(Level.A1, viewModel("XX").state.value.level)
    }

    @Test
    fun `start saves the placement and completes the onboarding and goes home`() = runTest {
        val vm = viewModel("B1")

        vm.effects.test {
            vm.onIntent(LevelTestResultIntent.Start)

            assertEquals(LevelTestResultEffect.NavigateToHome, awaitItem())
            assertEquals(Level.B1, onboarding.selectedLevel.first())
            assertTrue(onboarding.onboardingCompleted.first())
            assertEquals(listOf<AnalyticsEvent>(AnalyticsEvent.OnboardingComplete(ClueLanguage.TR)), analytics.events)
        }
    }

    /**
     * Onboarding done with no stored language reads as Turkish (2.17): when Step 1's background store failed, this
     * path must still store the rule's language before the completed flag is set.
     */
    @Test
    fun `a clue language is stored before the onboarding is marked completed`() = runTest {
        clueLanguages.current = ClueLanguage.EN
        val storedWhenCompleted = mutableListOf<ClueLanguage?>()
        val repository = object : OnboardingRepository by onboarding {
            override suspend fun setOnboardingCompleted(completed: Boolean) {
                storedWhenCompleted += settings.settings.value.clueLanguage
                onboarding.setOnboardingCompleted(completed)
            }
        }
        val vm = viewModel("B1", repository = repository)

        vm.effects.test {
            vm.onIntent(LevelTestResultIntent.Start)

            assertEquals(LevelTestResultEffect.NavigateToHome, awaitItem())
        }

        assertEquals(listOf<ClueLanguage?>(ClueLanguage.EN), storedWhenCompleted)
    }

    @Test
    fun `a stored clue language is kept`() = runTest {
        settings.update { it.copy(clueLanguage = ClueLanguage.TR) }
        clueLanguages.current = ClueLanguage.EN
        val vm = viewModel("B1")

        vm.effects.test {
            vm.onIntent(LevelTestResultIntent.Start)

            assertEquals(LevelTestResultEffect.NavigateToHome, awaitItem())
        }

        assertEquals(ClueLanguage.TR, settings.settings.value.clueLanguage)
    }

    @Test
    fun `a clue language that cannot be resolved or stored keeps the player on the page`() = runTest {
        val vm = viewModel("B1")

        vm.effects.test {
            clueLanguages.unavailable = true
            vm.onIntent(LevelTestResultIntent.Start)
            expectNoEvents()
            assertFalse(onboarding.onboardingCompleted.first())

            clueLanguages.unavailable = false
            settings.failingWrites = true
            vm.onIntent(LevelTestResultIntent.Start)
            expectNoEvents()
            assertFalse(onboarding.onboardingCompleted.first())
            assertEquals(2, crashReporter.recorded.size)
            assertTrue(analytics.events.isEmpty())

            settings.failingWrites = false
            vm.onIntent(LevelTestResultIntent.Start)
            assertEquals(LevelTestResultEffect.NavigateToHome, awaitItem())
            assertTrue(onboarding.onboardingCompleted.first())
        }
    }

    @Test
    fun `a failed save is reported and stays on the result and a later start still finishes`() = runTest {
        val vm = viewModel("B1")

        vm.effects.test {
            onboarding.failingWrites = true
            vm.onIntent(LevelTestResultIntent.Start)

            expectNoEvents()
            assertEquals(LevelTestResultPage.Result, vm.state.value.page)
            assertFalse(onboarding.onboardingCompleted.first())
            assertEquals(listOf("level test result not saved"), crashReporter.recorded.map { it.second })
            assertTrue(analytics.events.isEmpty())

            onboarding.failingWrites = false
            vm.onIntent(LevelTestResultIntent.Start)

            assertEquals(LevelTestResultEffect.NavigateToHome, awaitItem())
            assertTrue(onboarding.onboardingCompleted.first())
            assertEquals(Level.B1, onboarding.selectedLevel.first())
        }
    }

    @Test
    fun `a second start is ignored`() = runTest {
        val vm = viewModel("B1")

        vm.effects.test {
            vm.onIntent(LevelTestResultIntent.Start)
            vm.onIntent(LevelTestResultIntent.Start)
            vm.onIntent(LevelTestResultIntent.Back)

            assertEquals(LevelTestResultEffect.NavigateToHome, awaitItem())
            expectNoEvents()
            assertEquals(1, analytics.events.size)
        }
    }

    @Test
    fun `change level opens the picker and back returns to the result without saving`() = runTest {
        val vm = viewModel("B1")

        vm.effects.test {
            vm.onIntent(LevelTestResultIntent.ChangeLevel)
            assertEquals(LevelTestResultPage.Picker, vm.state.value.page)

            vm.onIntent(LevelTestResultIntent.Back)
            assertEquals(LevelTestResultPage.Result, vm.state.value.page)
            expectNoEvents()
        }
        assertFalse(onboarding.onboardingCompleted.first())
    }

    @Test
    fun `a picked level is saved instead of the placement`() = runTest {
        val vm = viewModel("B1")
        vm.onIntent(LevelTestResultIntent.ChangeLevel)

        vm.effects.test {
            vm.onIntent(LevelTestResultIntent.PickLevel(Level.A2))

            assertEquals(LevelTestResultEffect.NavigateToHome, awaitItem())
            assertEquals(Level.A2, onboarding.selectedLevel.first())
            assertTrue(onboarding.onboardingCompleted.first())
        }
    }

    @Test
    fun `pick and start only work on their own page`() = runTest {
        val vm = viewModel("B1")

        vm.effects.test {
            vm.onIntent(LevelTestResultIntent.PickLevel(Level.A2))
            expectNoEvents()

            vm.onIntent(LevelTestResultIntent.ChangeLevel)
            vm.onIntent(LevelTestResultIntent.Start)
            expectNoEvents()
        }
        assertFalse(onboarding.onboardingCompleted.first())
    }

    @Test
    fun `back on the result returns to the level choice without saving`() = runTest {
        val vm = viewModel("B1")

        vm.effects.test {
            vm.onIntent(LevelTestResultIntent.Back)

            assertEquals(LevelTestResultEffect.NavigateBack, awaitItem())
        }
        assertFalse(onboarding.onboardingCompleted.first())
    }

    @Test
    fun `flavour line only for A1 and for C1 and NAT`() {
        val flavours = Level.entries.associateWith { LevelTestResultUiState(level = it).flavour }

        assertEquals(LevelTestFlavour.Basics, flavours[Level.A1])
        assertNull(flavours[Level.A2])
        assertNull(flavours[Level.B1])
        assertNull(flavours[Level.B2])
        assertEquals(LevelTestFlavour.High, flavours[Level.C1])
        assertEquals(LevelTestFlavour.High, flavours[Level.NAT])
    }
}
