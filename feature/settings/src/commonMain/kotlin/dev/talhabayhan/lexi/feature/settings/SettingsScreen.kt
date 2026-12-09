package dev.talhabayhan.lexi.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import dev.talhabayhan.lexi.core.designsystem.component.AdaptiveTrailingRow
import dev.talhabayhan.lexi.core.designsystem.component.ClueLanguageSheet
import dev.talhabayhan.lexi.core.designsystem.component.CountChip
import dev.talhabayhan.lexi.core.designsystem.component.ListCard
import dev.talhabayhan.lexi.core.designsystem.component.ListDefaults
import dev.talhabayhan.lexi.core.designsystem.component.ListRow
import dev.talhabayhan.lexi.core.designsystem.component.ListRowValue
import dev.talhabayhan.lexi.core.designsystem.component.NavSquareButton
import dev.talhabayhan.lexi.core.designsystem.component.ProBanner
import dev.talhabayhan.lexi.core.designsystem.format.formatTimeOfDay
import dev.talhabayhan.lexi.core.designsystem.icon.LexiIcons
import dev.talhabayhan.lexi.core.designsystem.modifier.lexiHeading
import dev.talhabayhan.lexi.core.designsystem.text.languageName
import dev.talhabayhan.lexi.core.designsystem.theme.LexiTheme
import dev.talhabayhan.lexi.core.designsystem.theme.lexiContentWidth
import dev.talhabayhan.lexi.core.domain.AppInfo
import dev.talhabayhan.lexi.core.domain.settings.AppLanguage
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguage
import dev.talhabayhan.lexi.core.domain.settings.LanguageNames
import dev.talhabayhan.lexi.core.platform.language.isIos
import dev.talhabayhan.lexi.feature.settings.components.ReminderSheet
import dev.talhabayhan.lexi.feature.settings.generated.resources.Res
import dev.talhabayhan.lexi.feature.settings.generated.resources.settings_accent
import dev.talhabayhan.lexi.feature.settings.generated.resources.settings_analytics
import dev.talhabayhan.lexi.feature.settings.generated.resources.settings_back
import dev.talhabayhan.lexi.feature.settings.generated.resources.settings_clue_language
import dev.talhabayhan.lexi.feature.settings.generated.resources.settings_clue_language_caption
import dev.talhabayhan.lexi.feature.settings.generated.resources.settings_clue_language_description
import dev.talhabayhan.lexi.feature.settings.generated.resources.settings_clue_language_value
import dev.talhabayhan.lexi.feature.settings.generated.resources.settings_daily_goal
import dev.talhabayhan.lexi.feature.settings.generated.resources.settings_daily_goal_wheels
import dev.talhabayhan.lexi.feature.settings.generated.resources.settings_daily_reminder
import dev.talhabayhan.lexi.feature.settings.generated.resources.settings_footer_about
import dev.talhabayhan.lexi.feature.settings.generated.resources.settings_footer_about_link
import dev.talhabayhan.lexi.feature.settings.generated.resources.settings_footer_privacy
import dev.talhabayhan.lexi.feature.settings.generated.resources.settings_footer_restore
import dev.talhabayhan.lexi.feature.settings.generated.resources.settings_footer_terms
import dev.talhabayhan.lexi.feature.settings.generated.resources.settings_haptics
import dev.talhabayhan.lexi.feature.settings.generated.resources.settings_language
import dev.talhabayhan.lexi.feature.settings.generated.resources.settings_language_en
import dev.talhabayhan.lexi.feature.settings.generated.resources.settings_language_ios_restart_hint
import dev.talhabayhan.lexi.feature.settings.generated.resources.settings_language_system
import dev.talhabayhan.lexi.feature.settings.generated.resources.settings_language_tr
import dev.talhabayhan.lexi.feature.settings.generated.resources.settings_pro_subtitle
import dev.talhabayhan.lexi.feature.settings.generated.resources.settings_pro_title
import dev.talhabayhan.lexi.feature.settings.generated.resources.settings_reminder_off
import dev.talhabayhan.lexi.feature.settings.generated.resources.settings_review_reminders
import dev.talhabayhan.lexi.feature.settings.generated.resources.settings_section_game
import dev.talhabayhan.lexi.feature.settings.generated.resources.settings_section_language
import dev.talhabayhan.lexi.feature.settings.generated.resources.settings_section_learning
import dev.talhabayhan.lexi.feature.settings.generated.resources.settings_section_privacy
import dev.talhabayhan.lexi.feature.settings.generated.resources.settings_soon
import dev.talhabayhan.lexi.feature.settings.generated.resources.settings_sound
import dev.talhabayhan.lexi.feature.settings.generated.resources.settings_speak_on_correct
import dev.talhabayhan.lexi.feature.settings.generated.resources.settings_target_language
import dev.talhabayhan.lexi.feature.settings.generated.resources.settings_title
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/**
 * `11-settings`: back button and title, the Lexi Pro card, then the OYUN, ÖĞRENME and DİL cards. Every row is live
 * except the Pro card (a "YAKINDA" chip until the store arrives). The DİL section has two shapes: with two or more clue
 * languages (`26-settings-clue-language-sheet`) the muted "Öğrendiğin dil" row, "İpucu dili" (endonym and chevron,
 * opens the [ClueLanguageSheet]), the app language and the accent; with one language today's single-language row
 * stays (no chevron, one screen-reader node, not clickable; no fake picker). The reminder row shows its time
 * ("20:00", "Kapalı" when off) and opens the [ReminderSheet]. The page scrolls on small screens; the footer links
 * open About, privacy and terms.
 */
@Composable
internal fun SettingsScreen(state: SettingsUiState, onIntent: (SettingsIntent) -> Unit, modifier: Modifier = Modifier) {
    val clueChoices = state.clueChoices?.takeIf { it.offersChoice }
    Box(modifier.fillMaxSize()) {
        // The sheets are modal: screen readers can't reach the page behind them.
        Box(
            Modifier.fillMaxSize().then(
                if (state.reminderSheetVisible || state.clueSheetVisible) {
                    Modifier.clearAndSetSemantics {}
                } else {
                    Modifier
                },
            ),
        ) {
            SettingsPage(state, onIntent)
        }
        ReminderSheet(
            visible = state.reminderSheetVisible,
            enabled = state.dailyReminder,
            minuteOfDay = state.reminderMinuteOfDay,
            showWord = state.reminderShowWord,
            blocked = state.notificationsBlocked,
            onIntent = onIntent,
        )
        if (clueChoices != null) {
            ClueLanguageSheet(
                visible = state.clueSheetVisible,
                choices = clueChoices,
                selected = clueChoices.effective(state.storedClueLanguage),
                onSelect = { onIntent(SettingsIntent.SetClueLanguage(it)) },
                onDismiss = { onIntent(SettingsIntent.CloseClueSheet) },
            )
        }
    }
}

@Composable
private fun SettingsPage(state: SettingsUiState, onIntent: (SettingsIntent) -> Unit) {
    val dimens = LexiTheme.dimens
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LexiTheme.colors.cream)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .lexiContentWidth()
            .verticalScroll(rememberScrollState())
            .padding(
                start = dimens.screenPaddingHorizontal,
                top = dimens.screenPaddingTop,
                end = dimens.screenPaddingHorizontal,
                bottom = dimens.screenPaddingBottomList,
            ),
        verticalArrangement = Arrangement.spacedBy(dimens.gap14),
    ) {
        Header(onBack = { onIntent(SettingsIntent.Back) })
        // DESIGN-DEBT: the price needs the store (M7); the card shows the "soon" chip in its place.
        if (state.showProCard) {
            ProBanner(
                title = stringResource(Res.string.settings_pro_title),
                subtitle = stringResource(Res.string.settings_pro_subtitle),
            ) {
                CountChip(stringResource(Res.string.settings_soon))
            }
        }
        Section(Res.string.settings_section_game) {
            ListRow(
                label = stringResource(Res.string.settings_sound),
                checked = state.soundEffects,
                onCheckedChange = { onIntent(SettingsIntent.SetSoundEffects(it)) },
            )
            ListRow(
                label = stringResource(Res.string.settings_haptics),
                checked = state.haptics,
                onCheckedChange = { onIntent(SettingsIntent.SetHaptics(it)) },
            )
            ListRow(
                label = stringResource(Res.string.settings_speak_on_correct),
                checked = state.speakOnCorrect,
                onCheckedChange = { onIntent(SettingsIntent.SetSpeakOnCorrect(it)) },
            )
        }
        Section(Res.string.settings_section_learning) {
            ListRow(
                label = stringResource(Res.string.settings_daily_reminder),
                onClick = { onIntent(SettingsIntent.OpenReminderSheet) },
            ) {
                ListRowValue(
                    if (state.dailyReminder) {
                        formatTimeOfDay(state.reminderMinuteOfDay)
                    } else {
                        stringResource(Res.string.settings_reminder_off)
                    },
                )
            }
            ListRow(
                label = stringResource(Res.string.settings_daily_goal),
                onClick = { onIntent(SettingsIntent.CycleDailyGoal) },
            ) {
                ListRowValue(
                    pluralStringResource(
                        Res.plurals.settings_daily_goal_wheels,
                        state.dailyGoalWheels,
                        state.dailyGoalWheels,
                    ),
                )
            }
            ListRow(
                label = stringResource(Res.string.settings_review_reminders),
                checked = state.reviewReminders,
                onCheckedChange = { onIntent(SettingsIntent.SetReviewReminders(it)) },
            )
        }
        // The clue language picker needs a real choice (two languages); otherwise today's single-language row stays.
        val clueChoices = state.clueChoices?.takeIf { it.offersChoice }
        Section(Res.string.settings_section_language) {
            if (clueChoices != null) {
                TargetLanguageRow(target = clueChoices.target)
                ClueLanguagePickerRow(
                    language = clueChoices.effective(state.storedClueLanguage),
                    onClick = { onIntent(SettingsIntent.OpenClueSheet) },
                )
            }
            ListRow(
                onClick = { onIntent(SettingsIntent.CycleAppLanguage) },
            ) {
                AdaptiveTrailingRow(
                    gap = ListDefaults.RowGap,
                    stackedGap = LexiTheme.dimens.gap4,
                    modifier = Modifier.weight(1f),
                    main = {
                        Column {
                            Text(
                                text = stringResource(Res.string.settings_language),
                                style = LexiTheme.typography.body16SemiBold,
                            )
                            if (isIos) {
                                Text(
                                    text = stringResource(Res.string.settings_language_ios_restart_hint),
                                    style = LexiTheme.typography.caption12,
                                    color = LexiTheme.colors.inkMuted,
                                )
                            }
                        }
                    },
                    trailing = {
                        ListRowValue(
                            when (state.appLanguage) {
                                AppLanguage.SYSTEM -> stringResource(Res.string.settings_language_system)
                                AppLanguage.TR -> stringResource(Res.string.settings_language_tr)
                                AppLanguage.EN -> stringResource(Res.string.settings_language_en)
                            },
                        )
                    },
                )
            }
            if (clueChoices == null) ClueLanguageRow()
            ListRow(
                label = stringResource(Res.string.settings_accent),
                onClick = { onIntent(SettingsIntent.CycleAccent) },
            ) {
                ListRowValue(state.accent.name)
            }
        }
        Section(Res.string.settings_section_privacy) {
            ListRow(
                label = stringResource(Res.string.settings_analytics),
                checked = state.analyticsConsent,
                onCheckedChange = { onIntent(SettingsIntent.SetAnalyticsConsent(it)) },
            )
        }
        SettingsFooter(
            showRestore = state.showProCard,
            onOpenAbout = { onIntent(SettingsIntent.OpenAbout) },
            onOpenPrivacy = { onIntent(SettingsIntent.OpenPrivacy) },
            onOpenTerms = { onIntent(SettingsIntent.OpenTerms) },
        )
    }
}

@Composable
private fun SettingsFooter(
    showRestore: Boolean,
    onOpenAbout: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenTerms: () -> Unit,
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalArrangement = Arrangement.Center,
    ) {
        FooterLink(
            text = stringResource(Res.string.settings_footer_about, AppInfo.NAME, AppInfo.VERSION_NAME),
            onClick = onOpenAbout,
        )
        FooterSeparator()
        FooterLink(
            text = stringResource(Res.string.settings_footer_about_link),
            onClick = onOpenAbout,
        )
        FooterSeparator()
        FooterLink(
            text = stringResource(Res.string.settings_footer_privacy),
            onClick = onOpenPrivacy,
        )
        FooterSeparator()
        FooterLink(
            text = stringResource(Res.string.settings_footer_terms),
            onClick = onOpenTerms,
        )
        // No purchases exist in a release build (v1.0 is free), so there is nothing to restore.
        if (showRestore) {
            FooterSeparator()
            FooterStatic(
                text = stringResource(Res.string.settings_footer_restore),
            )
        }
    }
}

@Composable
private fun FooterLink(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val dimens = LexiTheme.dimens
    Box(
        modifier = modifier
            .defaultMinSize(
                minWidth = dimens.minTouchTargetAccessible,
                minHeight = dimens.minTouchTargetAccessible,
            )
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = LexiTheme.typography.caption12,
            modifier = Modifier.padding(horizontal = dimens.gap4),
        )
    }
}

@Composable
private fun FooterSeparator(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .heightIn(min = LexiTheme.dimens.minTouchTargetAccessible)
            .clearAndSetSemantics { },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "·",
            style = LexiTheme.typography.caption12,
        )
    }
}

@Composable
private fun FooterStatic(text: String, modifier: Modifier = Modifier) {
    val dimens = LexiTheme.dimens
    Box(
        modifier = modifier
            .heightIn(min = dimens.minTouchTargetAccessible)
            // Inert until the store arrives (M7): announced as an unavailable button.
            .semantics(mergeDescendants = true) {
                role = Role.Button
                disabled()
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = LexiTheme.typography.caption12,
            modifier = Modifier.padding(horizontal = dimens.gap4),
        )
    }
}

@Composable
private fun Header(onBack: () -> Unit) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(LexiTheme.dimens.gap12),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NavSquareButton(
            icon = LexiIcons.Back,
            contentDescription = stringResource(Res.string.settings_back),
            onClick = onBack,
        )
        Text(
            stringResource(Res.string.settings_title),
            style = LexiTheme.typography.title,
            modifier = Modifier.lexiHeading(),
        )
    }
}

@Composable
private fun Section(title: StringResource, rows: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(LexiTheme.dimens.gap6)) {
        Text(stringResource(title), style = LexiTheme.typography.label12, modifier = Modifier.lexiHeading())
        ListCard(Modifier.fillMaxWidth(), content = rows)
    }
}

/** "Öğrendiğin dil": the answer language, muted and not tappable while English is the only one (no chevron). */
@Composable
private fun TargetLanguageRow(target: ClueLanguage) {
    val muted = LexiTheme.colors.inkMuted
    ListRow {
        AdaptiveTrailingRow(
            gap = ListDefaults.RowGap,
            stackedGap = LexiTheme.dimens.gap4,
            modifier = Modifier.weight(1f),
            main = {
                Text(
                    text = stringResource(Res.string.settings_target_language),
                    style = LexiTheme.typography.body16SemiBold,
                    color = muted,
                )
            },
            trailing = { Text(languageName(target), style = LexiTheme.typography.bodyStrong15, color = muted) },
        )
    }
}

/** "İpucu dili": the endonym of the clue language in use and a chevron; opens the clue language sheet. */
@Composable
private fun ClueLanguagePickerRow(language: ClueLanguage?, onClick: () -> Unit) {
    ListRow(label = stringResource(Res.string.settings_clue_language), onClick = onClick) {
        if (language != null) ListRowValue(LanguageNames.endonymOrCode(language))
    }
}

/** Turkish is the only clue language in v1: the value without a chevron, one non-clickable node. */
@Composable
private fun ClueLanguageRow() {
    val description = stringResource(Res.string.settings_clue_language_description)
    // Needs design: the caption under the label is built from `16-components` text styles (no PNG for it).
    ListRow(modifier = Modifier.clearAndSetSemantics { contentDescription = description }) {
        AdaptiveTrailingRow(
            gap = ListDefaults.RowGap,
            stackedGap = LexiTheme.dimens.gap4,
            modifier = Modifier.weight(1f),
            main = {
                Column(verticalArrangement = Arrangement.spacedBy(LexiTheme.dimens.gap2)) {
                    Text(stringResource(Res.string.settings_clue_language), style = LexiTheme.typography.body16SemiBold)
                    Text(
                        stringResource(Res.string.settings_clue_language_caption),
                        style = LexiTheme.typography.caption12,
                        color = LexiTheme.colors.inkMuted,
                    )
                }
            },
            trailing = {
                Text(stringResource(Res.string.settings_clue_language_value), style = LexiTheme.typography.bodyStrong15)
            },
        )
    }
}

// design sample, not user-facing
@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun SettingsScreenPreview() {
    LexiTheme(reducedMotion = false) { SettingsScreen(state = SettingsUiState(), onIntent = {}) }
}
