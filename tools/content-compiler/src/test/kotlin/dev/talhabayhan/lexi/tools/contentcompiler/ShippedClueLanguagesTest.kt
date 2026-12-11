package dev.talhabayhan.lexi.tools.contentcompiler

import kotlin.io.path.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The clue languages of the shipped `content/` (ADR 0029, 1.2): Turkish and English both ship, so a release build
 * (`FeatureFlags.devClueLanguages` off) offers both and shows the clue language picker. Pins the release behaviour to
 * the content: turning English back to `dev` (or losing its coverage) fails here, not only in a store build.
 */
class ShippedClueLanguagesTest {
    private val contentDir = Path(
        requireNotNull(System.getProperty("lexi.contentDir")) {
            "lexi.contentDir is set by Gradle: run :tools:content-compiler:test"
        },
    )

    // The shipped packs too: the app build compiles content/exam-packs (CONTENT.md §1).
    private val content = ContentCompiler.validate(contentDir, packsDir = contentDir.resolve("exam-packs"))
        .also { it.assertNoErrors() }
        .content

    @Test
    fun `Turkish and English clues both ship`() {
        assertEquals(mapOf("en" to true, "tr" to true), content.clueLanguages)
    }

    @Test
    fun `every card of every shipped level has an English clue, the picker sample included`() {
        val english = content.clues.filter { it.lang == "en" }.mapTo(mutableSetOf()) { it.cardId }
        val missing = content.cards
            .filter { !it.fromPack && it.level in content.shippedLevels && it.id !in english }
            .map { it.id }
        assertTrue(missing.isEmpty(), "no English clue: ${missing.take(10)}")
        assertTrue("a1-kitchen" in english, "the picker's sample card has no English clue")
    }
}
