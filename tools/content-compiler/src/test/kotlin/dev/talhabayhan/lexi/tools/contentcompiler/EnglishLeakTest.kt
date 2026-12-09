package dev.talhabayhan.lexi.tools.contentcompiler

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class EnglishLeakTest {
    private fun errors(clue: String, answer: String) =
        ClueLeak.check("en", clue, answer, "clue").filter { it.isError }.map { it.message }

    private fun warnings(clue: String, answer: String) =
        ClueLeak.check("en", clue, answer, "clue").filterNot { it.isError }.map { it.message }

    @Test
    fun `a member of the answer's word family leaks`() {
        assertEquals(
            listOf("clue contains 'teach', a form of 'teacher' in the answer 'TEACHER'"),
            errors("a person whose job is to teach", "TEACHER"),
        )
        assertTrue(errors("someone who is teaching a class", "TEACHER").isNotEmpty())
        assertTrue(errors("the people who teach", "TEACH").isNotEmpty())
        assertTrue(errors("a man who teachers like", "TEACH").isNotEmpty())
    }

    @Test
    fun `inflections and derivations are one family`() {
        val pairs = listOf(
            "RUN" to "running", "STOP" to "stopped", "MAKE" to "making", "BAKE" to "baked", "CITY" to "cities",
            "BOX" to "boxes", "SHOE" to "shoes", "HAPPY" to "happily", "HAPPY" to "happiness", "STUDY" to "studied",
            "EASY" to "easier", "BIG" to "biggest", "KIND" to "kindness", "MOVE" to "movement",
            "EDUCATE" to "education", "QUICK" to "quickly", "BOOK" to "books",
        )
        pairs.forEach { (answer, word) ->
            assertTrue(errors("a clue with $word in it", answer).isNotEmpty(), "$word should leak $answer")
        }
    }

    @Test
    fun `different words with a shared start do not leak`() {
        val pairs = listOf("HAT" to "hate", "PLAN" to "plane", "CAR" to "cartoon", "SING" to "single", "NOTE" to "not")
        pairs.forEach { (answer, word) ->
            assertEquals(emptyList(), errors("a clue with $word in it", answer), "$word must not leak $answer")
        }
    }

    @Test
    fun `function words and words that only look derived do not leak`() {
        val clues = listOf(
            "THING" to "the object over there", "FOREST" to "a place for trees", "BUTTER" to "soft but yellow",
            "BITTER" to "a bit sour", "MANNER" to "the way a man acts", "ONION" to "a vegetable, one layer at a time",
            "EARLY" to "an ear for music", "NEW" to "the latest news", "STATE" to "a train station",
            "QUEST" to "a question", "MAT" to "it does not matter", "BET" to "a better plan",
            "CAR" to "she cares and cared", "SHOW" to "a hot shower", "FLOW" to "a red flower",
            "LAND" to "a city in England", "PART" to "a business partner", "HAND" to "a handsome man",
            "PLAN" to "big planets",
        )
        clues.forEach { (answer, clue) ->
            assertEquals(emptyList(), errors(clue, answer), "'$clue' must not leak $answer")
        }
    }

    @Test
    fun `plurals of own words and function-word answers still leak`() {
        val leaks = listOf(
            "ORDER" to "to give orders",
            "NUMBER" to "many numbers",
            "QUESTION" to "two questions",
            "USE" to "it was used",
            "USE" to "using a tool",
            "ONE" to "the small ones",
            "BUS" to "red buses",
        )
        leaks.forEach { (answer, clue) ->
            assertTrue(errors(clue, answer).isNotEmpty(), "'$clue' must leak $answer")
        }
    }

    @Test
    fun `short stems still match through a restored e or a doubled consonant`() {
        assertTrue(errors("they aged well", "AGE").isNotEmpty())
        assertTrue(errors("she hopped away", "HOP").isNotEmpty())
        assertTrue(errors("he hoped so", "HOPE").isNotEmpty())
        assertEquals(emptyList(), errors("he hoped so", "HOP"))
    }

    @Test
    fun `phrasal verbs check their verb, not the particle`() {
        assertEquals(
            listOf("clue contains 'give', a form of 'give' in the answer 'GIVE UP'"),
            errors("to give something to someone", "GIVE UP"),
        )
        assertTrue(errors("he gives in", "GIVE UP").isNotEmpty())
        assertEquals(emptyList(), errors("to stop trying, end up quitting", "GIVE UP"))
        assertTrue(errors("to care for someone", "TAKE CARE OF").isNotEmpty())
    }

    @Test
    fun `a clue compound containing the answer leaks, an answer compound part warns`() {
        assertEquals(
            listOf("clue contains 'bookshelf', a compound with 'book' from the answer 'BOOK'"),
            errors("you keep it on a bookshelf", "BOOK"),
        )
        assertTrue(errors("a small notebook", "BOOK").isNotEmpty())
        assertEquals(emptyList(), errors("a shelf for reading material", "BOOKSHELF"))
        assertEquals(
            listOf("clue contains 'shelf', a part of the compound answer 'BOOKSHELF'"),
            warnings("a shelf for reading material", "BOOKSHELF"),
        )
    }

    @Test
    fun `other clue languages keep the word-start check only`() {
        assertEquals(
            listOf("clue_tr contains the answer 'ZEBRA'"),
            ClueLeak.check("tr", "zebralar gibi çizgili", "ZEBRA", "clue_tr").map { it.message },
        )
        assertEquals(emptyList(), ClueLeak.check("tr", "öğretmenlik yapar", "TEACH", "clue_tr"))
    }
}
