package dev.talhabayhan.lexi.feature.exams

import androidx.compose.runtime.Immutable
import dev.talhabayhan.lexi.core.domain.model.ComingSoonExam
import dev.talhabayhan.lexi.feature.exams.generated.resources.Res
import dev.talhabayhan.lexi.feature.exams.generated.resources.exams_soon_ielts_description
import dev.talhabayhan.lexi.feature.exams.generated.resources.exams_soon_ielts_title
import dev.talhabayhan.lexi.feature.exams.generated.resources.exams_soon_toefl_description
import dev.talhabayhan.lexi.feature.exams.generated.resources.exams_soon_toefl_title
import dev.talhabayhan.lexi.feature.exams.generated.resources.exams_soon_yds_description
import dev.talhabayhan.lexi.feature.exams.generated.resources.exams_soon_yds_title
import dev.talhabayhan.lexi.feature.exams.generated.resources.exams_soon_yks_description
import dev.talhabayhan.lexi.feature.exams.generated.resources.exams_soon_yks_title
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import org.jetbrains.compose.resources.StringResource

/** An upcoming exam under "Yakında" (`10-exam-packs`, DESIGN-DEBT): static, not a pack, never clickable. */
@Immutable
internal data class ComingSoonExamUi(val id: String, val title: StringResource, val description: StringResource)

/** The texts of each upcoming exam by id (`ComingSoonExam.id`); which ones are listed comes from the domain table. */
private val comingSoonTexts: Map<String, Pair<StringResource, StringResource>> = mapOf(
    "yds-yokdil" to (Res.string.exams_soon_yds_title to Res.string.exams_soon_yds_description),
    "yks-dil" to (Res.string.exams_soon_yks_title to Res.string.exams_soon_yks_description),
    "toefl" to (Res.string.exams_soon_toefl_title to Res.string.exams_soon_toefl_description),
    "ielts" to (Res.string.exams_soon_ielts_title to Res.string.exams_soon_ielts_description),
)

/** The rows for [this] exams, in order; an exam without texts is skipped. */
internal fun List<ComingSoonExam>.toUi(): ImmutableList<ComingSoonExamUi> = mapNotNull { exam ->
    comingSoonTexts[exam.id]?.let { (title, description) -> ComingSoonExamUi(exam.id, title, description) }
}.toImmutableList()

/** Every upcoming exam in display order (the state's default until the clue language is known). */
internal val ComingSoonExams: ImmutableList<ComingSoonExamUi> = ComingSoonExam.ALL.toUi()
