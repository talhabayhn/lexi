package dev.talhabayhan.lexi.feature.exams

import androidx.compose.runtime.Immutable
import dev.talhabayhan.lexi.core.domain.model.ExamPackId
import dev.talhabayhan.lexi.core.domain.model.forLanguage
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/**
 * One pack row of `10-exam-packs`. Titles are content per language (picked by the UI language); [cardCount] is
 * the real number of cards (the design's "600 kelime" is a placeholder, owner decision) and [learnedPercent] the share
 * of them the player has answered correctly at least once.
 */
@Immutable
internal data class ExamPackUi(
    val id: ExamPackId,
    val badge: String,
    /** Position in the design's badge cycle (`ExamPackBadgeStyle`). */
    val badgeIndex: Int,
    val titles: Map<String, String>,
    val descriptions: Map<String, String>,
    val cardCount: Int,
    val learnedPercent: Int,
) {
    /** The title in [language] (the UI language): that row, else English, else the first row. */
    fun title(language: String): String = titles.forLanguage(language)

    /** The description in [language]; empty when the pack has none in it. */
    fun description(language: String): String = descriptions[language].orEmpty()
}

/**
 * What `10-exam-packs` shows. [isLoaded] is false until the packs are read; [hasError] after a failed read (empty state
 * with "Tekrar dene"); [comingSoon] the static, non-clickable "Yakında" exams offered in the clue language, listed
 * under the packs (empty until the clue language is read, so no exam of another language flashes).
 */
@Immutable
internal data class ExamPacksUiState(
    val packs: ImmutableList<ExamPackUi> = persistentListOf(),
    val isLoaded: Boolean = false,
    val hasError: Boolean = false,
    val comingSoon: ImmutableList<ComingSoonExamUi> = persistentListOf(),
)

internal sealed interface ExamPacksIntent {
    data class OpenPack(val id: ExamPackId) : ExamPacksIntent

    data object Back : ExamPacksIntent

    /** "Tekrar dene" after the packs could not be read. */
    data object Retry : ExamPacksIntent
}

internal sealed interface ExamPacksEffect {
    /** Start a wheel of the [pack]; the graph in `shared` owns the game route. */
    data class StartPack(val pack: ExamPackId) : ExamPacksEffect

    data object NavigateBack : ExamPacksEffect
}
