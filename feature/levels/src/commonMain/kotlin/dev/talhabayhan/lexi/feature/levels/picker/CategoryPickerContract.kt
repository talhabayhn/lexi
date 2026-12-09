package dev.talhabayhan.lexi.feature.levels.picker

import androidx.compose.runtime.Immutable
import dev.talhabayhan.lexi.core.domain.game.GameConfig
import dev.talhabayhan.lexi.core.domain.game.GameMode
import dev.talhabayhan.lexi.core.domain.model.CategoryId
import dev.talhabayhan.lexi.core.domain.model.ComingSoonExam
import dev.talhabayhan.lexi.core.domain.model.ExamPackId
import dev.talhabayhan.lexi.core.domain.model.Level
import dev.talhabayhan.lexi.core.domain.model.forLanguage
import dev.talhabayhan.lexi.core.domain.settings.Settings
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList

/**
 * One card of "Çarkını seç": Karışık ([id] = [CategoryId.MIXED], the level's mixed wheel) or a category of the level.
 * [names] are content per language (read with [name] for the UI language); [learned] of its [total] cards.
 */
@Immutable
internal data class PickerCategoryUi(
    val id: CategoryId,
    val names: Map<String, String>,
    val learned: Int,
    val total: Int,
    /**
     * The letter the wheel opens on: the first letter that has a card of this level and category (a category thin on
     * "A" opens on "B"). The letter morph shows it from the first frame, before the wheel is built.
     */
    val firstLetter: Char = DEFAULT_FIRST_LETTER,
) {
    val fraction: Float get() = if (total <= 0) 0f else (learned.toFloat() / total).coerceIn(0f, 1f)

    /** The name in [language] (the UI language): that row, else English, else the first row; empty when none. */
    fun name(language: String): String = names.forLanguage(language)

    val isMixed: Boolean get() = id == CategoryId.MIXED
}

/** An open exam pack under "Sınav paketleri" (LGS today): tapping it starts its wheel as before. */
@Immutable
internal data class PickerPackUi(
    val id: ExamPackId,
    val titles: Map<String, String>,
    val learned: Int,
    val total: Int,
) {
    /** The title in [language] (the UI language): that row, else English, else the first row. */
    fun title(language: String): String = titles.forLanguage(language)

    val fraction: Float get() = if (total <= 0) 0f else (learned.toFloat() / total).coerceIn(0f, 1f)
}

/**
 * The upcoming exams, locked: dimmed art, a lock badge and "YAKINDA"; never tappable. Ids match `ExamArtKind`. This is
 * every upcoming exam; the picker lists those offered in the clue language ([ComingSoonExam.offeredIn]).
 */
internal val LockedExamIds: ImmutableList<String> = ComingSoonExam.ALL.map { it.id }.toImmutableList()

/**
 * What "Çarkını seç" shows (`video-flow-notes.md` §2–§3): the [level] and its cards (Karışık first, then **every**
 * category of the level in `sort` order, even one without cards; NAT only Karışık), the open packs and the locked
 * exams, and the mode / time dialog for [dialog]. [mode] and [timeSeconds] are the remembered choice (Settings).
 */
@Immutable
internal data class CategoryPickerUiState(
    val level: Level = Level.A1,
    val categories: ImmutableList<PickerCategoryUi> = persistentListOf(),
    val packs: ImmutableList<PickerPackUi> = persistentListOf(),
    /** Upcoming exams offered in the clue language; empty until it is read, so no exam of another language flashes. */
    val lockedExams: ImmutableList<String> = persistentListOf(),
    /** The last chosen category of [level]; [CategoryId.MIXED] = Karışık. */
    val selectedCategory: CategoryId = CategoryId.MIXED,
    val mode: GameMode = GameMode.CLASSIC,
    val timeSeconds: Int = Settings.DEFAULT_CLASSIC_TIME_LIMIT_SECONDS,
    val timeOptions: ImmutableList<Int> = GameConfig().classicTimeLimitOptionsSeconds.toImmutableList(),
    /** The card whose mode / time dialog is open; null = no dialog. */
    val dialog: PickerCategoryUi? = null,
    /** False until the level's content is read. */
    val isLoaded: Boolean = false,
    /** The level's content could not be read: the grid shows an empty state with "Tekrar dene". */
    val hasError: Boolean = false,
) {
    /** Practice has no clock: the time row is disabled ("Pratik modda süre yok."). */
    val timeEnabled: Boolean get() = mode != GameMode.PRACTICE
}

/** The modes the dialog offers, in display order. */
internal val PickerModes: List<GameMode> = Settings.PLAY_MODES

internal sealed interface CategoryPickerIntent {
    /** A level chip: the level's cards; the category goes back to Karışık. */
    data class SelectLevel(val level: Level) : CategoryPickerIntent

    /** A category card (or Karışık with [CategoryId.MIXED]): remembers it and opens the mode / time dialog. */
    data class OpenCategory(val id: CategoryId) : CategoryPickerIntent

    /** An open exam pack: starts its wheel. */
    data class OpenPack(val id: ExamPackId) : CategoryPickerIntent

    data class SelectMode(val mode: GameMode) : CategoryPickerIntent

    data class SelectTime(val seconds: Int) : CategoryPickerIntent

    /** OYNA in the dialog. */
    data object Play : CategoryPickerIntent

    /** The dialog's back arrow, the scrim or system back while it is open. */
    data object CloseDialog : CategoryPickerIntent

    data object Back : CategoryPickerIntent

    /** "Tekrar dene" after the content could not be read. */
    data object Retry : CategoryPickerIntent
}

/** The wheel's first letter when a category has no card at all (that game never starts: "no words"). */
internal const val DEFAULT_FIRST_LETTER: Char = 'A'

internal sealed interface CategoryPickerEffect {
    /**
     * [category] null = the level's mixed wheel; [timeSeconds] null = untimed (Practice); [firstLetter] = the letter
     * the wheel opens on ([PickerCategoryUi.firstLetter]).
     */
    data class StartGame(
        val level: Level,
        val mode: GameMode,
        val category: CategoryId?,
        val timeSeconds: Int?,
        val firstLetter: Char = DEFAULT_FIRST_LETTER,
    ) : CategoryPickerEffect

    data class StartPack(val pack: ExamPackId) : CategoryPickerEffect

    data object NavigateBack : CategoryPickerEffect
}
