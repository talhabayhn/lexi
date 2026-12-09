package dev.talhabayhan.lexi.reminder

import dev.talhabayhan.lexi.core.domain.reminder.ReminderVariant
import dev.talhabayhan.lexi.core.domain.settings.ClueLanguage
import dev.talhabayhan.lexi.shared.generated.resources.Res
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.util.Locale
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
class ComposeReminderTextProviderTest {
    private val original = Locale.getDefault()
    private val provider = ComposeReminderTextProvider()

    @After
    fun tearDown() {
        Locale.setDefault(original)
    }

    private fun assertEveryVariantResolves(language: ClueLanguage?) = runBlocking {
        for (variant in ReminderVariant.entries) {
            val text = provider.text(variant, 12, language)
            for (part in listOf(text.title, text.body)) {
                assertTrue(part.isNotBlank(), "$language $variant is blank")
                assertFalse(part.contains("\\"), "$language $variant has a literal backslash: $part")
                assertFalse(part.contains("{n}"), "$language $variant leaves the count token: $part")
            }
        }
    }

    @Test
    fun everyVariantResolvesInTurkish() = assertEveryVariantResolves(ClueLanguage.TR)

    @Test
    fun everyVariantResolvesInEnglish() = assertEveryVariantResolves(ClueLanguage.EN)

    @Test
    fun aLanguageWithoutCopyAndNoLanguageUseTheEnglishCopy() = runBlocking {
        val english = provider.text(ReminderVariant.DAILY_1, null, ClueLanguage.EN)
        assertEquals(english, provider.text(ReminderVariant.DAILY_1, null, ClueLanguage("de")))
        assertEquals(english, provider.text(ReminderVariant.DAILY_1, null, null))
    }

    @Test
    fun theCopyFollowsTheClueLanguageNotTheDeviceLanguage() = runBlocking {
        Locale.setDefault(Locale.forLanguageTag("en"))
        val tr = provider.text(ReminderVariant.DAILY_1, null, ClueLanguage.TR)
        Locale.setDefault(Locale.forLanguageTag("tr"))
        val en = provider.text(ReminderVariant.DAILY_1, null, ClueLanguage.EN)

        assertNotEquals(tr, en)
        assertEquals("Günün Çarkı hazır", tr.title)
        assertEquals("Today's wheel is ready", en.title)
    }

    @Test
    fun countVariantsInsertTheNumber() = runBlocking {
        val en = ClueLanguage.EN
        assertTrue(provider.text(ReminderVariant.STREAK_1, 12, en).title.contains("12"))
        assertTrue(provider.text(ReminderVariant.STREAK_3, 12, en).title.contains("12"))
        assertTrue(provider.text(ReminderVariant.REVIEW_1, 12, en).title.contains("12"))
        assertTrue(provider.text(ReminderVariant.REVIEW_2, 12, en).body.contains("12"))
    }

    @Test
    fun wordVariantsFillWordAndMeaningInBothLanguages() = runBlocking {
        for (language in listOf(ClueLanguage.TR, ClueLanguage.EN)) {
            for (index in 0..3) {
                val text = provider.wordText("kitchen", "mutfak", index, language)
                assertTrue(text.title.isNotBlank(), "$language $index title blank")
                assertEquals("kitchen — mutfak", text.body)
            }
            assertNotEquals(
                provider.wordText("a", "b", 0, language).title,
                provider.wordText("a", "b", 1, language).title,
            )
        }
    }

    @Test
    fun theCopyFilesHaveTheSameKeys() = runBlocking {
        suspend fun keys(code: String) = ComposeReminderTextProvider
            .parseCopy(Res.readBytes("files/reminders/$code.txt").decodeToString()).keys
        assertTrue(keys("en").isNotEmpty())
        assertEquals(keys("en"), keys("tr"))
    }

    @Test
    fun theParserSkipsCommentsAndKeepsEqualsSignsInTheValue() {
        val parsed = ComposeReminderTextProvider.parseCopy("# c\r\n\r\na=b=c\r\nbad line\r\nd=\n")

        assertEquals(mapOf("a" to "b=c", "d" to ""), parsed)
    }

    @Test
    fun aMissingKeyInALanguageFallsBackToEnglish() = runBlocking {
        val partial = ComposeReminderTextProvider { code ->
            when (code) {
                "en" -> "notif_daily_1_title=Hello\nnotif_daily_1_body=World\n"
                "xx" -> "notif_daily_1_title=Salut\n"
                else -> null
            }
        }

        val text = partial.text(ReminderVariant.DAILY_1, null, ClueLanguage("xx"))

        assertEquals("Salut", text.title)
        assertEquals("World", text.body)
    }
}
