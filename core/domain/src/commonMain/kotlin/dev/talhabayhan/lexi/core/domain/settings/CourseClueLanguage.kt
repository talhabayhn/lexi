package dev.talhabayhan.lexi.core.domain.settings

import dev.talhabayhan.lexi.core.domain.repository.ClueLanguageRepository

/**
 * The clue language a text names (the invite message, the notebook search hint): [language] is the one in use, and
 * [isTarget] says it is also the answer language ("short English definitions") instead of a translation clue.
 */
public data class CourseClueLanguage(val language: ClueLanguage, val isTarget: Boolean)

/**
 * The [CourseClueLanguage] in use, or null when this build offers a single clue language: those texts then keep their
 * single-language wording. Throws like [ClueLanguageRepository.current] when the stored language is not offered.
 */
public suspend fun ClueLanguageRepository.courseClueLanguage(
    target: ClueLanguage = ClueLanguage.EN,
): CourseClueLanguage? {
    if (available().size < 2) return null
    val language = current()
    return CourseClueLanguage(language, isTarget = language == target)
}
