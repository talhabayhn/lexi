package dev.talhabayhan.lexi.feature.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.talhabayhan.lexi.core.designsystem.component.ClueLanguageMoreLink
import dev.talhabayhan.lexi.core.designsystem.component.ClueLanguageOption
import dev.talhabayhan.lexi.core.designsystem.component.LexiTextLink
import dev.talhabayhan.lexi.core.designsystem.theme.LexiTheme
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguage
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguageChoice
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguageChoices
import dev.talhabayhan.lexi.feature.onboarding.generated.resources.Res
import dev.talhabayhan.lexi.feature.onboarding.generated.resources.onboarding_clue_body_choice
import dev.talhabayhan.lexi.feature.onboarding.generated.resources.onboarding_clue_body_single
import dev.talhabayhan.lexi.feature.onboarding.generated.resources.onboarding_clue_continue
import dev.talhabayhan.lexi.feature.onboarding.generated.resources.onboarding_clue_other
import dev.talhabayhan.lexi.feature.onboarding.generated.resources.onboarding_clue_title_choice
import dev.talhabayhan.lexi.feature.onboarding.generated.resources.onboarding_clue_title_single
import dev.talhabayhan.lexi.feature.onboarding.generated.resources.onboarding_skip
import org.jetbrains.compose.resources.stringResource

/** Geometry of step 1's clue language page (`25-onboarding-clue-language`, `25b-…`; 1 CSS px = 1 dp). */
private object ClueStepDefaults {
    /** The compact illustration of the single-card layout: a 112dp box with a 100dp circle, 75dp square, 56dp leaf. */
    val IllustrationHeight: Dp = 112.dp
    val CircleSize: Dp = 100.dp
    val SquareSize: Dp = 75.dp
    val SquareOffsetX: Dp = 70.dp
    val SquareOffsetY: Dp = 25.dp
    val LeafSize: Dp = 56.dp
    val LeafOffsetX: Dp = 45.dp
    val LeafOffsetY: Dp = 50.dp

    /**
     * The illustration needs room: below this page height (320 × 568, 360 × 640 phones) it is hidden and the cards,
     * link and pinned button get the space; a larger system font hides it too. Both limits are implementation
     * choices, not design values: see "Implementation thresholds" in `docs/design/clue-language-notes.md`.
     */
    val IllustrationMinPageHeight: Dp = 680.dp
    const val ILLUSTRATION_MAX_FONT_SCALE: Float = 1.3f
}

/**
 * Onboarding step 1 with two or more clue languages: one [ClueLanguageOption] card per relevant language (radio, two
 * or more cards, no illustration) or one card without a radio under a compact illustration; "Choose another clue
 * language ›" when the full list has a language that is not on screen, opening the sheet of the settings (drawn by
 * [OnboardingScreen] over the whole screen). The selection is stored by the view model when the step is left. The
 * content scrolls between the header and the pinned "Devam" button.
 */
@Composable
internal fun ClueLanguageStepContent(
    step: ClueStepState.Picker,
    onIntent: (OnboardingIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cards = step.choices.cards(step.selected)
    val single = cards.size == 1
    // "Find each English word from a short definition" only fits the answer language's card.
    val targetOnly = single && cards.single().isTarget
    val moreLanguages = step.choices.hasMoreThan(cards)
    // The sheet is modal: screen readers can't reach the page behind it.
    BoxWithConstraints(
        modifier.fillMaxSize().then(if (step.sheetVisible) Modifier.clearAndSetSemantics {} else Modifier),
    ) {
        val showIllustration = single &&
            maxHeight >= ClueStepDefaults.IllustrationMinPageHeight &&
            LocalDensity.current.fontScale <= ClueStepDefaults.ILLUSTRATION_MAX_FONT_SCALE
        OnboardingPage(
            illustration = if (showIllustration) {
                { ClueLanguageIllustration() }
            } else {
                null
            },
            title = stringResource(
                if (single) Res.string.onboarding_clue_title_single else Res.string.onboarding_clue_title_choice,
            ),
            body = stringResource(
                if (targetOnly) Res.string.onboarding_clue_body_single else Res.string.onboarding_clue_body_choice,
            ),
            onSkip = { onIntent(OnboardingIntent.Skip) },
            topStart = { StepIndicators(step = 1) },
            blocks = {
                ClueLanguageCards(
                    cards = cards,
                    selected = step.selected,
                    onSelect = { onIntent(OnboardingIntent.SelectClueLanguage(it)) },
                )
                if (moreLanguages) {
                    ClueLanguageMoreLink(
                        text = stringResource(Res.string.onboarding_clue_other),
                        onClick = { onIntent(OnboardingIntent.OpenClueSheet) },
                    )
                }
            },
        ) {
            HeroButton(
                text = stringResource(Res.string.onboarding_clue_continue),
                onClick = { onIntent(OnboardingIntent.Next) },
                fitted = false,
            )
        }
    }
}

/** The radio group of cards, or the one card of the single-card layout (selected, not a control). */
@Composable
private fun ClueLanguageCards(
    cards: List<ClueLanguageChoice>,
    selected: ClueLanguage,
    onSelect: (ClueLanguage) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth().selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(LexiTheme.dimens.gap14),
    ) {
        val single = cards.size == 1
        cards.forEach { choice ->
            ClueLanguageOption(
                choice = choice,
                selected = choice.language == selected,
                onClick = if (single) null else ({ onSelect(choice.language) }),
            )
        }
    }
}

/** Until the content has been read: the header only, so neither page of step 1 flashes in place of the other. */
@Composable
internal fun ClueLanguageStepLoading(onIntent: (OnboardingIntent) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StepIndicators(step = 1)
        LexiTextLink(text = stringResource(Res.string.onboarding_skip), onClick = { onIntent(OnboardingIntent.Skip) })
    }
}

/** The compact illustration of the single-card layout: the blue circle, red square and yellow "A" leaf, 112dp high. */
@Composable
private fun ClueLanguageIllustration(modifier: Modifier = Modifier) {
    val colors = LexiTheme.colors
    val border = BorderStroke(LexiTheme.borders.regular, colors.ink)
    Box(modifier.fillMaxWidth().height(ClueStepDefaults.IllustrationHeight).clearAndSetSemantics {}) {
        Box(
            Modifier
                .size(ClueStepDefaults.CircleSize)
                .background(colors.blue, LexiTheme.shapes.circle)
                .border(border, LexiTheme.shapes.circle),
        )
        Box(
            Modifier
                .offset(x = ClueStepDefaults.SquareOffsetX, y = ClueStepDefaults.SquareOffsetY)
                .size(ClueStepDefaults.SquareSize)
                .background(colors.red, LexiTheme.shapes.square)
                .border(border, LexiTheme.shapes.square),
        )
        Box(
            Modifier
                .offset(x = ClueStepDefaults.LeafOffsetX, y = ClueStepDefaults.LeafOffsetY)
                .size(ClueStepDefaults.LeafSize)
                .background(colors.yellow, LexiTheme.shapes.leaf)
                .border(border, LexiTheme.shapes.leaf),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = "A", color = colors.ink, style = LexiTheme.typography.statValue28)
        }
    }
}

// design sample, not user-facing
@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun ClueLanguageStepPreview() {
    val choices = ClueLanguageChoices(
        all = listOf(
            ClueLanguageChoice(ClueLanguage.TR, "yemek pişirilen ev bölümü", isTarget = false),
            ClueLanguageChoice(ClueLanguage.EN, "the room where you cook food", isTarget = true),
        ),
        relevant = listOf(ClueLanguage.TR, ClueLanguage.EN),
    )
    LexiTheme(reducedMotion = false) {
        OnboardingScreen(
            state = OnboardingUiState(clueStep = ClueStepState.Picker(choices, ClueLanguage.TR)),
            onIntent = {},
        )
    }
}
