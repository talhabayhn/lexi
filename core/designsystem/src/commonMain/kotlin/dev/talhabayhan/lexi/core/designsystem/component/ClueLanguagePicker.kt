package dev.talhabayhan.lexi.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.talhabayhan.lexi.core.designsystem.feedback.LocalHaptics
import dev.talhabayhan.lexi.core.designsystem.feedback.LocalSoundPlayer
import dev.talhabayhan.lexi.core.designsystem.generated.resources.Res
import dev.talhabayhan.lexi.core.designsystem.generated.resources.clue_lang_desc_other
import dev.talhabayhan.lexi.core.designsystem.generated.resources.clue_lang_desc_same
import dev.talhabayhan.lexi.core.designsystem.generated.resources.clue_lang_unavailable_note
import dev.talhabayhan.lexi.core.designsystem.generated.resources.clue_preview_label
import dev.talhabayhan.lexi.core.designsystem.generated.resources.clue_sheet_available
import dev.talhabayhan.lexi.core.designsystem.generated.resources.clue_sheet_close
import dev.talhabayhan.lexi.core.designsystem.generated.resources.clue_sheet_note
import dev.talhabayhan.lexi.core.designsystem.generated.resources.clue_sheet_note_pack
import dev.talhabayhan.lexi.core.designsystem.generated.resources.clue_sheet_title
import dev.talhabayhan.lexi.core.designsystem.icon.LexiIcons
import dev.talhabayhan.lexi.core.designsystem.modifier.lexiHeading
import dev.talhabayhan.lexi.core.designsystem.modifier.lexiSurface
import dev.talhabayhan.lexi.core.designsystem.text.currentUiLanguage
import dev.talhabayhan.lexi.core.designsystem.text.languageName
import dev.talhabayhan.lexi.core.designsystem.theme.LexiTheme
import dev.talhabayhan.lexi.core.domain.feedback.HapticKind
import dev.talhabayhan.lexi.core.domain.feedback.SoundEffect
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguage
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguageChoice
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguageChoices
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguagePack
import dev.talhabayhan.lexi.core.domain.settings.LanguageNames
import org.jetbrains.compose.resources.stringResource

/** Geometry of the clue language picker (`docs/design/screens/25-…`, `26-…`; 1 CSS px = 1 dp). */
public object ClueLanguageDefaults {
    /** Option card `padding: 14px`. */
    public val OptionPadding: Dp = 14.dp

    /** Radio button 28dp (border 3), nudged 1dp down to sit on the first text line. */
    public val RadioSize: Dp = 28.dp
    public val RadioTopOffset: Dp = 1.dp

    /** The selected radio's yellow dot: 12dp with a 2dp ink border. */
    public val RadioDotSize: Dp = 12.dp

    /** Preview: padding 10 × 12, gap 12, 36dp letter chip. */
    public val PreviewPaddingVertical: Dp = 10.dp
    public val PreviewPaddingHorizontal: Dp = 12.dp
    public val PreviewChipSize: Dp = 36.dp

    /** Sheet list row: min 60, padding 8 × 14. */
    public val ListRowMinHeight: Dp = 60.dp
    public val ListRowPaddingVertical: Dp = 8.dp
    public val ListRowPaddingHorizontal: Dp = 14.dp

    /** Sheet content gap (the generic sheet uses 12). */
    public val SheetGap: Dp = 14.dp

    /** Check mark of the selected row (`stroke-width 3`, 18dp). */
    public val CheckSize: Dp = 18.dp

    /** The language list scrolls inside the sheet beyond 4.5 rows, so the last row peeks (as the reminder times). */
    public val ListMaxHeight: Dp = 270.dp
}

/**
 * The sample card in a clue language (`CluePreview`): the [letter] chip, the label and the [clue] read from the
 * content. [elevated] is the sheet's white variant (3dp border, 3dp shadow); the onboarding card holds the flat cream
 * one. Hidden from screen readers: the surrounding control already names the language.
 */
@Composable
public fun CluePreview(clue: String, letter: Char, modifier: Modifier = Modifier, elevated: Boolean = false) {
    val colors = LexiTheme.colors
    val dimens = LexiTheme.dimens
    Row(
        modifier = modifier
            .fillMaxWidth()
            .lexiSurface(
                color = if (elevated) colors.white else colors.cream,
                border = BorderStroke(if (elevated) LexiTheme.borders.regular else LexiTheme.borders.thin, colors.ink),
                shadow = if (elevated) LexiTheme.shadows.s3 else null,
            )
            .padding(
                horizontal = ClueLanguageDefaults.PreviewPaddingHorizontal,
                vertical = ClueLanguageDefaults.PreviewPaddingVertical,
            )
            .clearAndSetSemantics {},
        horizontalArrangement = Arrangement.spacedBy(dimens.gap12),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(ClueLanguageDefaults.PreviewChipSize).background(colors.ink),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = letter.toString(), style = LexiTheme.typography.heading18, color = colors.cream)
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(dimens.gap2)) {
            Text(text = stringResource(Res.string.clue_preview_label), style = LexiTheme.typography.label11)
            Text(text = clue, style = LexiTheme.typography.clueSample17)
        }
    }
}

/** "Find each word from a short English definition." or "…from a Turkish clue." (language name in the UI language). */
@Composable
private fun clueLanguageDescription(choice: ClueLanguageChoice): String = if (choice.isTarget) {
    stringResource(Res.string.clue_lang_desc_same)
} else {
    stringResource(Res.string.clue_lang_desc_other, languageName(choice.language))
}

/**
 * `ClueLanguageOption`: a card of onboarding step 1 for one clue language: radio, endonym, description and the
 * [CluePreview]. With [onClick] it is a radio button (selected = blue radio and a 4dp shadow); with null it is the
 * single-card layout: no radio, shown selected, not a control. One screen-reader node, "<endonym>. <description>".
 */
@Composable
public fun ClueLanguageOption(
    choice: ClueLanguageChoice,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val colors = LexiTheme.colors
    val endonym = LanguageNames.endonymOrCode(choice.language)
    val description = clueLanguageDescription(choice)
    val a11yLabel = "$endonym. $description"
    val content: @Composable () -> Unit = {
        Column(
            modifier = Modifier.padding(ClueLanguageDefaults.OptionPadding),
            verticalArrangement = Arrangement.spacedBy(LexiTheme.dimens.gap12),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(LexiTheme.dimens.gap12),
                verticalAlignment = Alignment.Top,
            ) {
                if (onClick != null) ClueLanguageRadio(selected = selected)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(LexiTheme.dimens.gap2),
                ) {
                    Text(text = endonym, style = LexiTheme.typography.optionName20)
                    Text(text = description, style = LexiTheme.typography.body14, color = colors.inkMuted)
                }
            }
            choice.sample?.let { CluePreview(clue = it, letter = choice.sampleLetter) }
        }
    }
    val border = BorderStroke(LexiTheme.borders.regular, colors.ink)
    if (onClick == null) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .lexiSurface(colors.white, border, LexiTheme.shadows.s4)
                .clearAndSetSemantics { contentDescription = a11yLabel },
        ) { content() }
    } else {
        PressableSurface(
            onClick = onClick,
            modifier = modifier
                .fillMaxWidth()
                .clearAndSetSemantics {
                    contentDescription = a11yLabel
                    this.selected = selected
                },
            color = colors.white,
            border = border,
            shadow = if (selected) LexiTheme.shadows.s4 else null,
            role = Role.RadioButton,
            contentAlignment = Alignment.TopStart,
            propagateMinConstraints = true,
        ) { content() }
    }
}

/** 28dp radio: white with a 3dp ink ring; selected = blue fill and a 12dp yellow dot with a 2dp ink ring. */
@Composable
private fun ClueLanguageRadio(selected: Boolean, modifier: Modifier = Modifier) {
    val colors = LexiTheme.colors
    Box(
        modifier = modifier
            .padding(top = ClueLanguageDefaults.RadioTopOffset)
            .size(ClueLanguageDefaults.RadioSize)
            .lexiSurface(
                color = if (selected) colors.blue else colors.white,
                border = BorderStroke(LexiTheme.borders.regular, colors.ink),
                shape = LexiTheme.shapes.circle,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            Box(
                Modifier
                    .size(ClueLanguageDefaults.RadioDotSize)
                    .lexiSurface(
                        color = colors.yellow,
                        border = BorderStroke(LexiTheme.borders.thin, colors.ink),
                        shape = LexiTheme.shapes.circle,
                    ),
            )
        }
    }
}

/** "Choose another clue language ›": the underlined text link of onboarding step 1, at least 44dp high. */
@Composable
public fun ClueLanguageMoreLink(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    PressableSurface(
        onClick = onClick,
        modifier = modifier.heightIn(min = LexiButtonDefaults.LinkHeight),
        color = Color.Transparent,
        border = null,
        shadow = null,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(LexiTheme.dimens.gap6),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = text, style = LexiTheme.typography.link15)
            Icon(
                imageVector = LexiIcons.ChevronRight,
                contentDescription = null,
                modifier = Modifier.size(ListDefaults.ChevronSize),
            )
        }
    }
}

/**
 * The clue language sheet (`26-settings-clue-language-sheet`): the [CluePreview] of the [selected] language, the list
 * of available languages (endonym, and the name in the UI language when it differs) and the note. A tap on a row
 * calls [onSelect] and leaves the sheet open; the caller stores the choice at once. [unavailableNote] adds the line of
 * the sheet over Home (the stored language is not in this build). Fills its parent; renders nothing while not [visible].
 */
@Composable
public fun ClueLanguageSheet(
    visible: Boolean,
    choices: ClueLanguageChoices,
    selected: ClueLanguage?,
    onSelect: (ClueLanguage) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    unavailableNote: Boolean = false,
) {
    BottomSheet(
        visible = visible,
        onDismissRequest = onDismiss,
        title = stringResource(Res.string.clue_sheet_title),
        closeContentDescription = stringResource(Res.string.clue_sheet_close),
        modifier = modifier,
        contentGap = ClueLanguageDefaults.SheetGap,
    ) {
        if (unavailableNote) UnavailableNote()
        selected?.let(choices::choice)?.let { choice ->
            choice.sample?.let { CluePreview(clue = it, letter = choice.sampleLetter, elevated = true) }
        }
        Column(verticalArrangement = Arrangement.spacedBy(LexiTheme.dimens.gap6)) {
            Text(
                text = stringResource(Res.string.clue_sheet_available),
                style = LexiTheme.typography.label12,
                modifier = Modifier.lexiHeading(),
            )
            LanguageList(choices = choices.all, selected = selected, onSelect = onSelect)
        }
        SheetNote(pack = choices.packNote(currentUiLanguage()))
    }
}

/** The extra line of the sheet over Home: white box, 2dp ink border, padding 10 × 12, 15/800. */
@Composable
private fun UnavailableNote(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(Res.string.clue_lang_unavailable_note),
        style = LexiTheme.typography.bodyStrong15,
        modifier = modifier
            .fillMaxWidth()
            .lexiSurface(LexiTheme.colors.white, BorderStroke(LexiTheme.borders.thin, LexiTheme.colors.ink))
            .padding(
                horizontal = ClueLanguageDefaults.PreviewPaddingHorizontal,
                vertical = ClueLanguageDefaults.PreviewPaddingVertical,
            ),
    )
}

/** "Applies from your next wheel." and, for a pack tied to the UI language alone, "The LGS pack is played with …". */
@Composable
private fun SheetNote(pack: ClueLanguagePack?) {
    val text = if (pack == null) {
        stringResource(Res.string.clue_sheet_note)
    } else {
        stringResource(Res.string.clue_sheet_note_pack, pack.title(currentUiLanguage()), languageName(pack.language))
    }
    Text(text = text, style = LexiTheme.typography.note13, color = LexiTheme.colors.inkMuted)
}

@Composable
private fun LanguageList(
    choices: List<ClueLanguageChoice>,
    selected: ClueLanguage?,
    onSelect: (ClueLanguage) -> Unit,
) {
    val colors = LexiTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = ClueLanguageDefaults.ListMaxHeight)
            .lexiSurface(colors.white, BorderStroke(LexiTheme.borders.regular, colors.ink))
            .verticalScroll(rememberScrollState())
            .selectableGroup(),
    ) {
        choices.forEachIndexed { index, choice ->
            LanguageRow(
                language = choice.language,
                selected = choice.language == selected,
                topDivider = index > 0,
                onClick = { onSelect(choice.language) },
            )
        }
    }
}

/**
 * A list row: ink fill with a yellow name, a cream subtitle and a yellow check when selected (the reminder times).
 * [topDivider] is the CSS `border-top` of every row after the first: part of the row, inside its 60dp minimum.
 */
@Composable
private fun LanguageRow(language: ClueLanguage, selected: Boolean, topDivider: Boolean, onClick: () -> Unit) {
    val colors = LexiTheme.colors
    val divider = if (topDivider) LexiTheme.borders.thin else 0.dp
    val haptics = LocalHaptics.current
    val sounds = LocalSoundPlayer.current
    val endonym = LanguageNames.endonymOrCode(language)
    val uiName = languageName(language).takeIf { it != endonym }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = ClueLanguageDefaults.ListRowMinHeight)
            .background(if (selected) colors.ink else Color.Transparent)
            .selectable(selected = selected, role = Role.RadioButton, interactionSource = null, indication = null) {
                haptics.perform(HapticKind.Light)
                sounds.play(SoundEffect.Tap)
                onClick()
            }
            .drawBehind { drawRect(colors.ink, size = Size(size.width, divider.toPx())) }
            .padding(top = divider)
            .padding(
                horizontal = ClueLanguageDefaults.ListRowPaddingHorizontal,
                vertical = ClueLanguageDefaults.ListRowPaddingVertical,
            ),
        horizontalArrangement = Arrangement.spacedBy(ListDefaults.RowGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = endonym,
                style = LexiTheme.typography.bodyStrong17,
                color = if (selected) colors.yellow else colors.ink,
            )
            if (uiName != null) {
                Text(
                    text = uiName,
                    style = LexiTheme.typography.caption13,
                    color = if (selected) colors.cream else colors.inkMuted,
                )
            }
        }
        // Not only color: the chosen language also carries a check mark (and the radio state for screen readers).
        if (selected) {
            Icon(
                imageVector = LexiIcons.Check,
                contentDescription = null,
                tint = colors.yellow,
                modifier = Modifier.size(ClueLanguageDefaults.CheckSize),
            )
        }
    }
}

// design sample, not user-facing
@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun ClueLanguageSheetPreview() {
    val choices = ClueLanguageChoices(
        all = listOf(
            ClueLanguageChoice(ClueLanguage.EN, "the room where you cook food", isTarget = true),
            ClueLanguageChoice(ClueLanguage.TR, "yemek pişirilen ev bölümü", isTarget = false),
        ),
        relevant = listOf(ClueLanguage.EN, ClueLanguage.TR),
    )
    LexiTheme(reducedMotion = false) {
        ClueLanguageSheet(visible = true, choices = choices, selected = ClueLanguage.EN, onSelect = {}, onDismiss = {})
    }
}
