package dev.talhabayhan.lexi.core.designsystem.text

import androidx.compose.runtime.Composable
import dev.talhabayhan.lexi.core.designsystem.generated.resources.Res
import dev.talhabayhan.lexi.core.designsystem.generated.resources.language_name_ar
import dev.talhabayhan.lexi.core.designsystem.generated.resources.language_name_de
import dev.talhabayhan.lexi.core.designsystem.generated.resources.language_name_en
import dev.talhabayhan.lexi.core.designsystem.generated.resources.language_name_es
import dev.talhabayhan.lexi.core.designsystem.generated.resources.language_name_fa
import dev.talhabayhan.lexi.core.designsystem.generated.resources.language_name_fr
import dev.talhabayhan.lexi.core.designsystem.generated.resources.language_name_hi
import dev.talhabayhan.lexi.core.designsystem.generated.resources.language_name_id
import dev.talhabayhan.lexi.core.designsystem.generated.resources.language_name_it
import dev.talhabayhan.lexi.core.designsystem.generated.resources.language_name_ja
import dev.talhabayhan.lexi.core.designsystem.generated.resources.language_name_ko
import dev.talhabayhan.lexi.core.designsystem.generated.resources.language_name_nl
import dev.talhabayhan.lexi.core.designsystem.generated.resources.language_name_pl
import dev.talhabayhan.lexi.core.designsystem.generated.resources.language_name_pt
import dev.talhabayhan.lexi.core.designsystem.generated.resources.language_name_ru
import dev.talhabayhan.lexi.core.designsystem.generated.resources.language_name_tr
import dev.talhabayhan.lexi.core.designsystem.generated.resources.language_name_uk
import dev.talhabayhan.lexi.core.designsystem.generated.resources.language_name_vi
import dev.talhabayhan.lexi.core.designsystem.generated.resources.language_name_zh
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguage
import dev.talhabayhan.lexi.core.domain.settings.LanguageNames
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** The name of each language in the UI language (`language_name_<code>`, Turkish and English), by language code. */
internal val languageNameResources: Map<String, StringResource> = mapOf(
    "ar" to Res.string.language_name_ar,
    "de" to Res.string.language_name_de,
    "en" to Res.string.language_name_en,
    "es" to Res.string.language_name_es,
    "fa" to Res.string.language_name_fa,
    "fr" to Res.string.language_name_fr,
    "hi" to Res.string.language_name_hi,
    "id" to Res.string.language_name_id,
    "it" to Res.string.language_name_it,
    "ja" to Res.string.language_name_ja,
    "ko" to Res.string.language_name_ko,
    "nl" to Res.string.language_name_nl,
    "pl" to Res.string.language_name_pl,
    "pt" to Res.string.language_name_pt,
    "ru" to Res.string.language_name_ru,
    "tr" to Res.string.language_name_tr,
    "uk" to Res.string.language_name_uk,
    "vi" to Res.string.language_name_vi,
    "zh" to Res.string.language_name_zh,
)

/**
 * The name of [language] in the UI language ("İngilizce" / "English" for `en`); a code without a string resource shows
 * its endonym only (`LanguageNames`, ADR 0029), or its capitalised code when even that is unknown. Which languages are
 * offered comes from the content, never from this table.
 */
@Composable
public fun languageName(language: ClueLanguage): String =
    languageNameResources[language.code]?.let { stringResource(it) } ?: LanguageNames.endonymOrCode(language)
