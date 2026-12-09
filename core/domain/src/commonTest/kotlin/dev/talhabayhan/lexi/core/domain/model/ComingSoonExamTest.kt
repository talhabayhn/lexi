package dev.talhabayhan.lexi.core.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals

class ComingSoonExamTest {
    @Test
    fun `Turkish clues list every upcoming exam in display order`() {
        assertEquals(
            listOf("yds-yokdil", "yks-dil", "toefl", "ielts"),
            ComingSoonExam.offeredIn("tr").map { it.id },
        )
    }

    @Test
    fun `English clues list only the exams that are not tied to Turkish`() {
        assertEquals(listOf("toefl", "ielts"), ComingSoonExam.offeredIn("en").map { it.id })
    }

    @Test
    fun `any other clue language lists the exams offered in every language`() {
        assertEquals(listOf("toefl", "ielts"), ComingSoonExam.offeredIn("de").map { it.id })
    }
}
