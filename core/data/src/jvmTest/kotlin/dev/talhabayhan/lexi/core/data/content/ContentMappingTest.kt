package dev.talhabayhan.lexi.core.data.content

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** Phase 2 task 2.4: an example translation is null when the content has none, never an empty string. */
class ContentMappingTest {
    private fun card(exampleTranslation: String?) = cardOf(
        id = "a1-apple",
        level = "A1",
        categoryId = "food",
        answer = "APPLE",
        letter = "A",
        rule = "STARTS",
        pos = "noun",
        exampleEn = "An apple a day.",
        difficulty = 1,
        tags = "",
        clue = "a round fruit",
        exampleTranslation = exampleTranslation,
    ).getOrThrow()

    @Test
    fun `a missing or empty example translation maps to null`() {
        assertNull(card(null).exampleTranslation)
        assertNull(card("").exampleTranslation)
        assertNull(card("  ").exampleTranslation)
    }

    @Test
    fun `an example translation is kept as written`() {
        assertEquals("Günde bir elma.", card("Günde bir elma.").exampleTranslation)
    }
}
