package dev.talhabayhan.lexi.feature.onboarding

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.talhabayhan.lexi.core.domain.model.Level
import dev.talhabayhan.lexi.core.domain.platform.AppLinks
import dev.talhabayhan.lexi.core.domain.repository.CardRepository
import dev.talhabayhan.lexi.core.domain.repository.ClueLanguageRepository
import dev.talhabayhan.lexi.core.domain.repository.OnboardingRepository
import dev.talhabayhan.lexi.core.domain.repository.SettingsRepository
import dev.talhabayhan.lexi.core.domain.repository.currentOrNull
import dev.talhabayhan.lexi.core.domain.settings.AppLanguage
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguage
import dev.talhabayhan.lexi.core.domain.settings.EnsureClueLanguageStored
import dev.talhabayhan.lexi.core.domain.settings.LoadClueLanguageChoices
import dev.talhabayhan.lexi.core.domain.telemetry.AnalyticsEvent
import dev.talhabayhan.lexi.core.domain.telemetry.AnalyticsTracker
import dev.talhabayhan.lexi.core.domain.telemetry.CrashReporter
import dev.talhabayhan.lexi.core.platform.language.uiLanguageCode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * First-run onboarding: three steps, then the level choice (`01-onboarding`). A level chip saves the level and
 * finishes; "SEVİYE TESTİNE BAŞLA" opens the intro, which starts reading the level test's cards right away
 * ([CardRepository.levelCards], kept in memory by the repository) so the test opens without a wait. Once the test
 * covers this screen ([OnboardingIntent.ScreenStopped]) the step goes back to the level choice, where "Pes et" and a
 * test that can't start return to (`GAME_RULES.md` §9, owner decision 2). The step and whether the level test was
 * opened live in [savedState], so a process death under the level test still returns to the level choice.
 *
 * Step 1 is the clue language picker once [loadClueChoices] finds two or more languages (`25-onboarding-clue-language`);
 * the chosen one is stored when the step is left and, whatever way the onboarding ends, **before**
 * `setOnboardingCompleted(true)`: with onboarding done and no language stored, the app reads Turkish (2.17).
 * A build whose only language is not Turkish (single-language, no picker) stores nothing here: the data layer reads
 * Turkish for a completed onboarding with no stored language, and Home's single-language repair (`HomeViewModel`)
 * stores the one offered language on the first start. Onboarding relies on that repair; it does not duplicate it.
 */
internal class OnboardingViewModel(
    private val onboarding: OnboardingRepository,
    private val cards: CardRepository,
    private val settings: SettingsRepository,
    private val analytics: AnalyticsTracker,
    private val crashReporter: CrashReporter,
    private val clueLanguages: ClueLanguageRepository,
    private val loadClueChoices: LoadClueLanguageChoices,
    private val ensureClueLanguage: EnsureClueLanguageStored,
    private val savedState: SavedStateHandle = SavedStateHandle(),
) : ViewModel() {
    /** The content read for the picker failed: step 1 is today's page and finishing stores the rule's language. */
    private var choicesUnread = false

    private val mutableState = MutableStateFlow(
        OnboardingUiState(
            currentStep = restoredStep(),
            clueStep = ClueStepState.Loading,
            analyticsConsent = settings.loaded.value?.analyticsConsent == true,
        ),
    )
    val state: StateFlow<OnboardingUiState> = mutableState.asStateFlow()

    private val effectChannel = Channel<OnboardingEffect>(Channel.BUFFERED)
    val effects: Flow<OnboardingEffect> = effectChannel.receiveAsFlow()

    private var warmUp: Job? = null
    private var finishing = false
    private val clueRead: Job

    private var levelTestStarted: Boolean
        get() = savedState.get<Boolean>(LEVEL_TEST_STARTED_KEY) == true
        set(value) {
            savedState[LEVEL_TEST_STARTED_KEY] = value
        }

    init {
        // Restored under or after the level test: back to the level choice, as on a stop with the test opened.
        if (levelTestStarted) {
            levelTestStarted = false
            setStep(OnboardingStep.LevelChoice)
        }
        if (state.value.currentStep == OnboardingStep.LevelTestIntro) warmUpLevelCards()
        clueRead = viewModelScope.launch { readClueChoices() }
        viewModelScope.launch {
            if (onboarding.onboardingCompleted.first()) {
                effectChannel.trySend(OnboardingEffect.NavigateToHome)
            }
        }
    }

    fun onIntent(intent: OnboardingIntent) {
        when (intent) {
            OnboardingIntent.Next -> when (state.value.currentStep) {
                OnboardingStep.Step1 -> {
                    setStep(OnboardingStep.Step2)
                    storeClueLanguageInBackground()
                }

                OnboardingStep.Step2 -> setStep(OnboardingStep.Step3)

                OnboardingStep.Step3 -> setStep(OnboardingStep.LevelChoice)

                OnboardingStep.LevelChoice, OnboardingStep.LevelTestIntro -> Unit
            }

            OnboardingIntent.Skip -> finish(Level.A1)

            is OnboardingIntent.SetAnalyticsConsent -> setAnalyticsConsent(intent.enabled)

            OnboardingIntent.OpenPrivacy -> effectChannel.trySend(
                OnboardingEffect.OpenUrl(AppLinks.privacyPolicy(uiLanguage())),
            )

            is OnboardingIntent.SelectClueLanguage -> selectClueLanguage(intent.language)

            OnboardingIntent.OpenClueSheet -> updatePicker { it.copy(sheetVisible = true) }

            OnboardingIntent.CloseClueSheet -> updatePicker { it.copy(sheetVisible = false) }

            OnboardingIntent.Back -> when (state.value.currentStep) {
                OnboardingStep.LevelTestIntro -> setStep(OnboardingStep.LevelChoice)

                OnboardingStep.LevelChoice -> setStep(OnboardingStep.Step3)

                OnboardingStep.Step3 -> setStep(OnboardingStep.Step2)

                OnboardingStep.Step2 -> setStep(OnboardingStep.Step1)

                // Nothing to go back to: the choice made so far is kept before the screen is left.
                OnboardingStep.Step1 -> storeClueLanguageInBackground()
            }

            is OnboardingIntent.PickLevel -> {
                mutableState.update { it.copy(selectedLevel = intent.level) }
                finish(intent.level)
            }

            OnboardingIntent.StartLevelTest -> {
                if (state.value.currentStep != OnboardingStep.LevelChoice) return
                setStep(OnboardingStep.LevelTestIntro)
                warmUpLevelCards()
            }

            OnboardingIntent.BeginLevelTest -> {
                if (state.value.currentStep != OnboardingStep.LevelTestIntro || finishing) return
                effectChannel.trySend(OnboardingEffect.StartLevelTest)
            }

            OnboardingIntent.LevelTestOpened -> levelTestStarted = true

            OnboardingIntent.ScreenStopped -> if (levelTestStarted) {
                levelTestStarted = false
                setStep(OnboardingStep.LevelChoice)
            } else if (state.value.currentStep == OnboardingStep.Step1) {
                // The app was left (system back, home) on the first step.
                storeClueLanguageInBackground()
            }
        }
    }

    private fun restoredStep(): OnboardingStep = savedState.get<String>(STEP_KEY)?.let { name ->
        OnboardingStep.entries.firstOrNull { it.name == name }
    } ?: OnboardingStep.Step1

    private fun setStep(step: OnboardingStep) {
        savedState[STEP_KEY] = step.name
        mutableState.update { it.copy(currentStep = step) }
    }

    /** The picker needs a real choice; otherwise (or when the content can't be read) today's step 1 stays. */
    private suspend fun readClueChoices() {
        val step = try {
            val choices = loadClueChoices()
            val stored = settings.settings.first().clueLanguage
            val selected = savedState.get<String>(CLUE_LANGUAGE_KEY)?.let(ClueLanguage::ofCodeOrNull)
                ?.takeIf { choices.choice(it) != null }
                ?: choices.effective(stored)
            if (choices.offersChoice &&
                selected != null
            ) {
                ClueStepState.Picker(choices, selected)
            } else {
                ClueStepState.Legacy
            }
        } catch (e: CancellationException) {
            throw e
        } catch (@Suppress("TooGenericExceptionCaught") e: Exception) {
            crashReporter.recordException(e, "clue languages not read")
            choicesUnread = true
            ClueStepState.Legacy
        }
        mutableState.update { it.copy(clueStep = step) }
    }

    private fun updatePicker(transform: (ClueStepState.Picker) -> ClueStepState.Picker) {
        mutableState.update { current ->
            val step = current.clueStep as? ClueStepState.Picker ?: return@update current
            current.copy(clueStep = transform(step))
        }
    }

    private fun selectClueLanguage(language: ClueLanguage) {
        val picker = state.value.clueStep as? ClueStepState.Picker ?: return
        if (picker.choices.choice(language) == null) return
        savedState[CLUE_LANGUAGE_KEY] = language.code
        updatePicker { it.copy(selected = language) }
    }

    /**
     * Stores the picker's choice (nothing for today's step 1 or before the content was read). When the picker could not
     * be built because the content read failed, the language the relevant-language rule picks is stored instead:
     * onboarding done with nothing stored would read as Turkish for good.
     */
    private suspend fun storeClueLanguage() {
        val picker = state.value.clueStep as? ClueStepState.Picker
        if (picker != null) {
            settings.update { it.copy(clueLanguage = picker.selected) }
        } else if (choicesUnread) {
            ensureClueLanguage()
        }
    }

    private fun storeClueLanguageInBackground() {
        viewModelScope.launch {
            try {
                storeClueLanguage()
            } catch (e: CancellationException) {
                throw e
            } catch (@Suppress("TooGenericExceptionCaught") e: Exception) {
                // The finish stores it again before the onboarding completes (and stops there on a failure); the level test
                // result's finish makes sure one is stored too.
                crashReporter.recordException(e, "clue language not saved")
            }
        }
    }

    private fun uiLanguage(): String = (settings.loaded.value?.appLanguage ?: AppLanguage.SYSTEM).uiLanguageCode()

    private fun setAnalyticsConsent(enabled: Boolean) {
        mutableState.update { it.copy(analyticsConsent = enabled) }
        viewModelScope.launch {
            try {
                settings.update { it.copy(analyticsConsent = enabled) }
            } catch (e: CancellationException) {
                throw e
            } catch (@Suppress("TooGenericExceptionCaught") e: Exception) {
                // Not stored: the checkbox shows what is stored.
                mutableState.update { it.copy(analyticsConsent = settings.loaded.value?.analyticsConsent == true) }
            }
        }
    }

    private fun finish(level: Level) {
        if (finishing) return
        finishing = true
        viewModelScope.launch {
            try {
                // The language first: onboarding done with no stored language reads as Turkish (2.17).
                clueRead.join()
                storeClueLanguage()
                onboarding.saveSelectedLevel(level)
                onboarding.setOnboardingCompleted(true)
            } catch (e: CancellationException) {
                throw e
            } catch (@Suppress("TooGenericExceptionCaught") e: Exception) {
                // Not stored (e.g. a full disk): stay on this step, say so, and let the player try again.
                crashReporter.recordException(e, "onboarding not saved")
                finishing = false
                effectChannel.trySend(OnboardingEffect.SaveFailed)
                return@launch
            }
            analytics.track(AnalyticsEvent.OnboardingComplete(clueLanguages.currentOrNull()))
            effectChannel.trySend(OnboardingEffect.NavigateToHome)
        }
    }

    /** Once per screen: a failed read is left to the level test, which reports it. */
    private fun warmUpLevelCards() {
        if (warmUp != null) return
        warmUp = viewModelScope.launch {
            try {
                cards.levelCards()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Nothing to do: the level test reads the cards again and shows its load error.
            }
        }
    }
}

private const val STEP_KEY = "step"
private const val LEVEL_TEST_STARTED_KEY = "levelTestStarted"
private const val CLUE_LANGUAGE_KEY = "clueLanguage"
