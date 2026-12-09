package dev.talhabayhan.lexi.core.domain.model

import kotlinx.serialization.Serializable
import kotlin.jvm.JvmInline

/** Exam pack id from `content/exam-packs/packs.csv` (`CONTENT.md` §1), e.g. `lgs`. */
@Serializable
@JvmInline
public value class ExamPackId(public val value: String)

/**
 * Exam pack (`CONTENT.md` §1, `docs/content/EXAM_PACKS.md`); free or Pro. [titles] and [descriptions] map a language
 * code to the text in it (content, not UI strings); read them with [title] and [description]. [clueLanguages] are the
 * clue languages the pack is offered in; empty means every language (see [isOfferedIn]).
 */
@Serializable
public data class ExamPack(
    val id: ExamPackId,
    val isPro: Boolean,
    val sort: Int,
    val titles: Map<String, String> = emptyMap(),
    val descriptions: Map<String, String> = emptyMap(),
    val levelRange: String = "",
    val cardTarget: Int = 0,
    val freePreviewLetters: String = "",
    val clueLanguages: Set<String> = emptySet(),
) {
    /** The title in [language] (the UI language): that row, else English, else the first row. */
    public fun title(language: String): String = titles.forLanguage(language)

    /** The description in [language]; empty when the pack has none in it (descriptions do not fall back). */
    public fun description(language: String): String = descriptions[language].orEmpty()

    /** Whether the pack has cards in [clueLanguage]: no restriction means every language (`ADR 0029`, K5). */
    public fun isOfferedIn(clueLanguage: String): Boolean = clueLanguages.isEmpty() || clueLanguage in clueLanguages

    /** A Pro pack is locked for a player without Pro ([hasPro] from `EntitlementRepository`); free packs never are. */
    public fun isLocked(hasPro: Boolean): Boolean = isPro && !hasPro
}

/** A card of an exam pack with its optional unit slug (e.g. `friendship`; the app maps it to a string). */
@Serializable
public data class ExamPackCard(val card: Card, val unit: String?)
