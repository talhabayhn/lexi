package dev.talhabayhan.lexi.feature.onboarding

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.AndroidComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import dev.talhabayhan.lexi.core.designsystem.theme.LexiTheme
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguage
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguageChoice
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguageChoices
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Step 1's clue language cards: radio semantics, the labels screen readers get, and the intents. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "tr-w390dp-h844dp-xhdpi")
class ClueLanguageStepBehaviourTest {
    private val tr = ClueLanguage.TR
    private val en = ClueLanguage.EN

    private val choices = ClueLanguageChoices(
        all = listOf(
            ClueLanguageChoice(tr, "yemek pişirilen ev bölümü", isTarget = false),
            ClueLanguageChoice(en, "the room where you cook food", isTarget = true),
            ClueLanguageChoice(ClueLanguage("fr"), "la pièce où l'on prépare les repas", isTarget = false),
        ),
        relevant = listOf(tr, en),
    )

    private fun state(selected: ClueLanguage = tr, choices: ClueLanguageChoices = this.choices) =
        OnboardingUiState(clueStep = ClueStepState.Picker(choices, selected))

    @Test
    fun `a failed save shows the error toast`() = runComposeUiTest {
        setContent {
            LexiTheme(reducedMotion = true) {
                OnboardingScreen(OnboardingUiState(currentStep = OnboardingStep.LevelChoice), {
                }, saveErrorVisible = true)
            }
        }

        onNodeWithText("Seçimin kaydedilemedi. Lütfen tekrar dene.").assertIsDisplayed()
    }

    @Test
    fun `two cards are radio buttons that say their language and description, the chosen one selected`() =
        runComposeUiTest {
            setContent { LexiTheme(reducedMotion = true) { OnboardingScreen(state(), onIntent = {}) } }

            onAllNodes(isSelectable()).assertCountEquals(2)
            onNodeWithContentDescription("Türkçe. Kelimeyi Türkçe ipucundan bul.").assertIsSelected()
            onNodeWithContentDescription("English. Kelimeyi İngilizce tanımından bul.").assertIsNotSelected()
        }

    @Test
    fun `tapping the other card selects it`() = runComposeUiTest {
        val intents = mutableListOf<OnboardingIntent>()
        setContent { LexiTheme(reducedMotion = true) { OnboardingScreen(state(), onIntent = { intents += it }) } }

        onNodeWithContentDescription("English. Kelimeyi İngilizce tanımından bul.").performClick()

        assertEquals(listOf<OnboardingIntent>(OnboardingIntent.SelectClueLanguage(en)), intents)
    }

    @Test
    fun `the single card is no control and has no radio`() = runComposeUiTest {
        val intents = mutableListOf<OnboardingIntent>()
        val single = ClueLanguageChoices(choices.all, relevant = listOf(en))
        setContent {
            LexiTheme(reducedMotion = true) { OnboardingScreen(state(en, single), onIntent = { intents += it }) }
        }

        onAllNodes(isSelectable()).assertCountEquals(0)
        onNodeWithContentDescription("English. Kelimeyi İngilizce tanımından bul.").assertHasNoClickAction()
        assertEquals(emptyList<OnboardingIntent>(), intents)
    }

    @Test
    @Config(qualifiers = "en-w390dp-h844dp-xhdpi")
    fun `a single card that is not the answer language keeps the generic body`() = runComposeUiTest {
        val fr = ClueLanguage("fr")
        setContent { LexiTheme(reducedMotion = true) { OnboardingScreen(state(fr), onIntent = {}) } }

        // "From a short definition" would sit above a French clue; the generic "from this clue" fits any card.
        onNodeWithText("You'll find each English word from this clue. You can change it any time.").assertExists()
    }

    @Test
    @Config(qualifiers = "en-w390dp-h844dp-xhdpi")
    fun `the single answer-language card says it is a short definition`() = runComposeUiTest {
        val single = ClueLanguageChoices(choices.all, relevant = listOf(en))
        setContent { LexiTheme(reducedMotion = true) { OnboardingScreen(state(en, single), onIntent = {}) } }

        onNodeWithText("You'll find each English word from a short definition. You can change this any time.")
            .assertExists()
    }

    @Test
    fun `the preview is hidden from screen readers`() = runComposeUiTest {
        setContent { LexiTheme(reducedMotion = true) { OnboardingScreen(state(), onIntent = {}) } }

        onNodeWithText("yemek pişirilen ev bölümü").assertDoesNotExist()
        onNodeWithText("yemek pişirilen ev bölümü", useUnmergedTree = true).assertExists()
    }

    @Test
    fun `the link only shows when the list has a language that is not on screen`() = runComposeUiTest {
        val intents = mutableListOf<OnboardingIntent>()
        setContent { LexiTheme(reducedMotion = true) { OnboardingScreen(state(), onIntent = { intents += it }) } }

        onNodeWithText("Başka bir dil seç").assertHasClickAction().performClick()
        assertEquals(listOf<OnboardingIntent>(OnboardingIntent.OpenClueSheet), intents)
    }

    @Test
    fun `without a further language there is no link`() = runComposeUiTest {
        val two = ClueLanguageChoices(choices.all.take(2), relevant = listOf(tr, en))
        setContent { LexiTheme(reducedMotion = true) { OnboardingScreen(state(choices = two), onIntent = {}) } }

        onNodeWithText("Başka bir dil seç").assertDoesNotExist()
    }

    @Test
    fun `continue and skip send their intents`() = runComposeUiTest {
        val intents = mutableListOf<OnboardingIntent>()
        setContent { LexiTheme(reducedMotion = true) { OnboardingScreen(state(), onIntent = { intents += it }) } }

        onNodeWithText("Devam").performClick()
        onNodeWithText("Atla").performClick()

        assertEquals(listOf(OnboardingIntent.Next, OnboardingIntent.Skip), intents)
    }

    @Test
    fun `the open sheet marks the chosen language and a row sends the selection`() = runComposeUiTest {
        val intents = mutableListOf<OnboardingIntent>()
        val open = OnboardingUiState(clueStep = ClueStepState.Picker(choices, tr, sheetVisible = true))
        setContent { LexiTheme(reducedMotion = true) { OnboardingScreen(open, onIntent = { intents += it }) } }

        onNode(hasText("Français") and isSelectable()).performClick()
        onNodeWithContentDescription("Kapat").performClick()

        assertEquals(
            listOf(OnboardingIntent.SelectClueLanguage(ClueLanguage("fr")), OnboardingIntent.CloseClueSheet),
            intents,
        )
    }

    @Test
    fun `system back closes the open sheet first and then is left to the system`() = runComposeUiTest {
        var state by mutableStateOf(
            OnboardingUiState(clueStep = ClueStepState.Picker(choices, tr, sheetVisible = true)),
        )
        val intents = mutableListOf<OnboardingIntent>()
        setContent {
            LexiTheme(reducedMotion = true) {
                val onIntent: (OnboardingIntent) -> Unit = {
                    intents += it
                    if (it == OnboardingIntent.CloseClueSheet) {
                        state =
                            state.copy(clueStep = (state.clueStep as ClueStepState.Picker).copy(sheetVisible = false))
                    }
                }
                OnboardingBackHandling(state, onIntent)
                OnboardingScreen(state, onIntent)
            }
        }
        val dispatcher = (this as AndroidComposeUiTest<*>).activity!!.onBackPressedDispatcher

        assertTrue(dispatcher.hasEnabledCallbacks())
        runOnUiThread { dispatcher.onBackPressed() }
        waitForIdle()

        assertEquals(listOf<OnboardingIntent>(OnboardingIntent.CloseClueSheet), intents)
        assertFalse(dispatcher.hasEnabledCallbacks())
    }

    @Test
    fun `system back on the level test intro sends back and with nothing open it is left to the system`() =
        runComposeUiTest {
            val intents = mutableListOf<OnboardingIntent>()
            val dispatcherOf = { (this as AndroidComposeUiTest<*>).activity!!.onBackPressedDispatcher }
            var state by mutableStateOf(OnboardingUiState(currentStep = OnboardingStep.LevelTestIntro))
            setContent {
                LexiTheme(reducedMotion = true) {
                    OnboardingBackHandling(state) { intents += it }
                }
            }
            val dispatcher = dispatcherOf()

            assertTrue(dispatcher.hasEnabledCallbacks())
            runOnUiThread { dispatcher.onBackPressed() }
            waitForIdle()
            assertEquals(listOf<OnboardingIntent>(OnboardingIntent.Back), intents)

            state = OnboardingUiState(currentStep = OnboardingStep.Step2)
            waitForIdle()
            assertFalse(dispatcher.hasEnabledCallbacks())
        }
}
