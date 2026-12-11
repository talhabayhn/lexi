package dev.talhabayhan.lexi.feature.onboarding

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import kotlinx.serialization.Serializable
import org.koin.compose.viewmodel.koinViewModel

/**
 * Type-safe navigation destination for the first-run onboarding.
 */
@Serializable
public data object OnboardingRoute

/**
 * Adds the onboarding screen to the navigation graph. [onFinish] is invoked when onboarding finishes (a level chip,
 * or skip); [onStartLevelTest] by "Başla" of the level test intro, returns whether it navigated (the onboarding
 * stays below the test); [onOpenUrl] opens the privacy policy.
 */
public fun NavGraphBuilder.onboardingScreen(
    onFinish: () -> Unit,
    onStartLevelTest: () -> Boolean,
    onOpenUrl: (String) -> Unit,
) {
    composable<OnboardingRoute> {
        OnboardingRoute(onFinish = onFinish, onStartLevelTest = onStartLevelTest, onOpenUrl = onOpenUrl)
    }
}

@Composable
internal fun OnboardingRoute(
    onFinish: () -> Unit,
    onStartLevelTest: () -> Boolean,
    onOpenUrl: (String) -> Unit,
    viewModel: OnboardingViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val currentOnFinish by rememberUpdatedState(onFinish)
    val currentOnStartLevelTest by rememberUpdatedState(onStartLevelTest)
    val currentOnOpenUrl by rememberUpdatedState(onOpenUrl)
    val lifecycleOwner = LocalLifecycleOwner.current
    var saveErrorVisible by remember { mutableStateOf(false) }
    var saveErrors by remember { mutableIntStateOf(0) }

    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.effects.collect { effect ->
                when (effect) {
                    OnboardingEffect.NavigateToHome -> currentOnFinish()

                    is OnboardingEffect.OpenUrl -> currentOnOpenUrl(effect.url)

                    OnboardingEffect.StartLevelTest -> if (currentOnStartLevelTest()) {
                        viewModel.onIntent(OnboardingIntent.LevelTestOpened)
                    }

                    OnboardingEffect.SaveFailed -> {
                        saveErrors++
                        saveErrorVisible = true
                    }
                }
            }
        }
    }
    // After the level test has fully covered the screen, so the step change is never seen on the way out.
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { viewModel.onIntent(OnboardingIntent.ScreenStopped) }

    OnboardingBackHandling(state = state, onIntent = viewModel::onIntent)

    OnboardingScreen(
        state = state,
        onIntent = viewModel::onIntent,
        saveErrorVisible = saveErrorVisible,
        saveErrorKey = saveErrors,
        onSaveErrorDismissed = { saveErrorVisible = false },
    )
}

/**
 * System back: on the level test intro it returns to the level choice, like its back button; with the clue language
 * sheet open it closes the sheet first (the root destination would otherwise close the app).
 */
@Composable
internal fun OnboardingBackHandling(state: OnboardingUiState, onIntent: (OnboardingIntent) -> Unit) {
    val sheetOpen = (state.clueStep as? ClueStepState.Picker)?.sheetVisible == true
    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = sheetOpen || state.currentStep == OnboardingStep.LevelTestIntro,
        onBackCompleted = { onIntent(if (sheetOpen) OnboardingIntent.CloseClueSheet else OnboardingIntent.Back) },
    )
}
