package dev.talhabayhan.lexi.core.domain.model

/**
 * An upcoming exam shown as a locked "coming soon" row (exam packs page, "Çarkını seç"): not a pack, never playable.
 * Like a pack it is offered per clue language ([clueLanguages], empty = every language; ADR 0029): the YDS/YÖKDİL and
 * YKS-DİL exams are Turkish-only, TOEFL and IELTS show in every language. Texts and art are keyed by [id] in the UI.
 */
public data class ComingSoonExam(val id: String, val clueLanguages: Set<String> = emptySet()) {
    public fun isOfferedIn(clueLanguage: String): Boolean = clueLanguages.isEmpty() || clueLanguage in clueLanguages

    public companion object {
        /** All upcoming exams in display order. */
        public val ALL: List<ComingSoonExam> = listOf(
            ComingSoonExam("yds-yokdil", setOf("tr")),
            ComingSoonExam("yks-dil", setOf("tr")),
            ComingSoonExam("toefl"),
            ComingSoonExam("ielts"),
        )

        /** The upcoming exams offered in [clueLanguage], in display order. */
        public fun offeredIn(clueLanguage: String): List<ComingSoonExam> = ALL.filter { it.isOfferedIn(clueLanguage) }
    }
}
