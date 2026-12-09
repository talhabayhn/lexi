package dev.talhabayhan.lexi.feature.levels.picker

import dev.talhabayhan.lexi.core.domain.game.GameMode
import dev.talhabayhan.lexi.core.domain.model.CategoryId
import dev.talhabayhan.lexi.core.domain.model.ExamPackId
import dev.talhabayhan.lexi.core.domain.model.Level
import kotlinx.collections.immutable.persistentListOf

/** "Çarkını seç" at B2 as in `drafts/video-flow/cats_v3.png`. */
internal val PickerSampleState = CategoryPickerUiState(
    level = Level.B2,
    categories = persistentListOf(
        PickerCategoryUi(CategoryId.MIXED, mapOf("tr" to "Karışık", "en" to "Mixed"), 412, 850),
        PickerCategoryUi(CategoryId("daily-life"), mapOf("tr" to "Günlük hayat", "en" to "Daily life"), 120, 240),
        PickerCategoryUi(CategoryId("business"), mapOf("tr" to "İş İngilizcesi", "en" to "Business English"), 40, 125),
        PickerCategoryUi(CategoryId("phrasal-verbs"), mapOf("tr" to "Phrasal verbs", "en" to "Phrasal verbs"), 30, 121),
        PickerCategoryUi(CategoryId("school-work"), mapOf("tr" to "Okul ve iş", "en" to "School and work"), 52, 117),
        PickerCategoryUi(CategoryId("travel"), mapOf("tr" to "Seyahat", "en" to "Travel"), 20, 53),
        PickerCategoryUi(
            CategoryId("body-health"),
            mapOf("tr" to "Vücut ve sağlık", "en" to "Body and health"),
            18,
            47,
        ),
        PickerCategoryUi(CategoryId("idioms"), mapOf("tr" to "Deyimler", "en" to "Idioms"), 12, 45),
        PickerCategoryUi(CategoryId("film-tv"), mapOf("tr" to "Film ve dizi", "en" to "Film and TV"), 4, 22),
        PickerCategoryUi(CategoryId("food-drink"), mapOf("tr" to "Yiyecek ve içecek", "en" to "Food and drink"), 6, 20),
    ),
    lockedExams = LockedExamIds,
    packs = persistentListOf(
        PickerPackUi(ExamPackId("lgs"), mapOf("tr" to "LGS İngilizce", "en" to "LGS English"), 120, 600),
    ),
    isLoaded = true,
)

/** The dialog open on "Yiyecek ve içecek". */
internal fun CategoryPickerUiState.withDialog(mode: GameMode = GameMode.CLASSIC): CategoryPickerUiState =
    copy(dialog = categories.last(), selectedCategory = categories.last().id, mode = mode)
