package dev.talhabayhan.lexi.core.domain.model

import kotlinx.serialization.Serializable
import kotlin.jvm.JvmInline

/** Category id from `content/categories.csv`, e.g. `food-drink`. */
@Serializable
@JvmInline
public value class CategoryId(public val value: String) {
    public companion object {
        /** Virtual category: all categories of the level (`CONTENT.md` §4). */
        public val MIXED: CategoryId = CategoryId("mixed")

        /** Neutral bucket of every NAT card: NAT has no category selection (`CONTENT.md` §4, §5). */
        public val GENERAL: CategoryId = CategoryId("general")
    }
}

/**
 * Secondary content axis (`CONTENT.md` §4). [names] maps a language code to the category's name in it (content, not UI
 * strings); read it with [name].
 */
@Serializable
public data class Category(
    val id: CategoryId,
    val names: Map<String, String>,
    val levels: Set<Level>,
    val sort: Int,
    val isPro: Boolean,
) {
    /** The name in [language] (the UI language): that row, else English, else the first row. */
    public fun name(language: String): String = names.forLanguage(language)
}
