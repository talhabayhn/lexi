package dev.talhabayhan.lexi.core.designsystem.text

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.text.intl.Locale

/**
 * The language code of the UI now (`tr`, `en`, ...): the app's language setting, with the system language following
 * the device. Screens pick content names and localized links with it (`Category.name`, `ExamPack.title`,
 * `AppLinks`); no screen compares it to a language ("is Turkish" checks are forbidden, ADR 0029). This is the one
 * place of the UI layer that reads the compose locale.
 */
@Composable
@ReadOnlyComposable
public fun currentUiLanguage(): String = Locale.current.language
