package dev.talhabayhan.lexi.feature.onboarding

import androidx.compose.runtime.Immutable
import dev.talhabayhan.lexi.core.domain.model.Level
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguage
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguageChoices

@Immutable
internal enum class OnboardingStep {
    Step1,
    Step2,
    Step3,

    /** `01-onboarding`: level test button, "YA DA SEVİYENİ SEÇ" and the A1…NAT chips. */
    LevelChoice,

    /** What the level test is, before it starts (DESIGN-DEBT, built from `16-components`). */
    LevelTestIntro,
}

/**
 * What step 1 shows. [Legacy] is today's page (one clue language: nothing to choose); [Picker] the clue language step
 * (`25-onboarding-clue-language`, `25b-…`) once two or more languages are offered; [Loading] only until the content
 * has been read, so neither page flashes in place of the other.
 */
@Immutable
internal sealed interface ClueStepState {
    data object Loading : ClueStepState

    data object Legacy : ClueStepState

    /** [selected] is stored when the step is left; [sheetVisible] is the sheet of "Choose another clue language". */
    data class Picker(
        val choices: ClueLanguageChoices,
        val selected: ClueLanguage,
        val sheetVisible: Boolean = false,
    ) : ClueStepState
}

@Immutable
internal data class OnboardingUiState(
    val currentStep: OnboardingStep = OnboardingStep.Step1,
    val clueStep: ClueStepState = ClueStepState.Legacy,
    val selectedLevel: Level = Level.A1,
    /** The unchecked-by-default analytics opt-in of the last step (`Settings.analyticsConsent`, KVKK). */
    val analyticsConsent: Boolean = false,
)

internal sealed interface OnboardingIntent {
    data object Next : OnboardingIntent
    data object Skip : OnboardingIntent
    data object Back : OnboardingIntent

    /** The last step's checkbox: stored right away, so every way out of the onboarding keeps the choice. */
    data class SetAnalyticsConsent(val enabled: Boolean) : OnboardingIntent

    data object OpenPrivacy : OnboardingIntent

    /** A card of step 1 or a row of its sheet: the language that is stored when the step is left. */
    data class SelectClueLanguage(val language: ClueLanguage) : OnboardingIntent

    /** "Choose another clue language ›". */
    data object OpenClueSheet : OnboardingIntent

    data object CloseClueSheet : OnboardingIntent

    /** A level chip of the level choice: saves the level and finishes the onboarding. */
    data class PickLevel(val level: Level) : OnboardingIntent

    /** "SEVİYE TESTİNE BAŞLA": opens the intro. */
    data object StartLevelTest : OnboardingIntent

    /** "Başla" of the intro: starts the level test run. */
    data object BeginLevelTest : OnboardingIntent

    /** The navigator opened the level test (a refused navigation never sends this). */
    data object LevelTestOpened : OnboardingIntent

    /** The screen is no longer visible (the level test covers it, or the app went to the background). */
    data object ScreenStopped : OnboardingIntent
}

internal sealed interface OnboardingEffect {
    data object NavigateToHome : OnboardingEffect

    data class OpenUrl(val url: String) : OnboardingEffect

    /** Open the level test run (`GAME_RULES.md` §9); nothing is saved before its result. */
    data object StartLevelTest : OnboardingEffect

    /** Skip or a level chip could not store the choice (clue language, level, completion): the screen shows an error. */
    data object SaveFailed : OnboardingEffect
}
