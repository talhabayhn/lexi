package dev.talhabayhan.lexi.core.domain

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * ADR 0029 (task 2.13): no language is special. Production Kotlin never branches on "is Turkish": no comparison with
 * the code `"tr"`, no `isTurkish`, and no `Locale.current.language` outside the one place that reads the UI locale.
 * Content and UI follow the clue language and the UI language code, which come from tables and resources.
 */
class NoTurkishChecksTest {
    @Test
    fun `no production Kotlin file branches on Turkish`() {
        val root = repositoryRoot()
        val offenders = productionKotlin(root)
            .filterNot { allowed(root, it) }
            .flatMap { file ->
                violations(file.readText()).map { "${file.relativeTo(root).invariantSeparatorsPath}: $it" }
            }
            .toList()

        assertEquals(
            emptyList(),
            offenders,
            "Turkish-specific checks found (ADR 0029):\n" + offenders.joinToString("\n"),
        )
    }

    @Test
    fun `the scan sees the production sources`() {
        val root = repositoryRoot()
        val files = productionKotlin(root).map { it.name }.toSet()

        assertTrue("GameEngine.kt" in files && "CategoryPickerViewModel.kt" in files, "the scan finds no sources")
        assertTrue("NoTurkishChecksTest.kt" !in files, "test sources must not be scanned")
    }

    @Test
    fun `the patterns catch the checks they are meant to`() {
        assertEquals(1, violations("""if (locale.language == "tr") x""").size)
        assertEquals(1, violations("""val t = "tr" == code""").size)
        assertEquals(1, violations("""if (code != "tr") x""").size)
        assertEquals(1, violations("""if (settings.isTurkish(tag)) x""").size)
        assertEquals(1, violations("""val l = Locale.current.language""").size)
        assertEquals(0, violations("""val tr = ClueLanguage("tr")""").size)
        assertEquals(0, violations("""setOf("tr")""").size)
        assertEquals(0, violations("""mapOf("tr" to "Türkçe")""").size)
    }

    private fun violations(source: String): List<String> = source.lineSequence().mapIndexedNotNull { index, line ->
        PATTERNS.firstOrNull { it.containsMatchIn(line) }?.let { "line ${index + 1}: ${line.trim()}" }
    }.toList()

    /** The only files that may name a language: the endonym table and the UI-locale reader (platform plumbing). */
    private fun allowed(root: File, file: File): Boolean {
        val path = file.relativeTo(root).invariantSeparatorsPath
        return file.name == "LanguageNames.kt" || file.name == "UiLanguage.kt" ||
            (path.startsWith("core/platform/") && "/language/" in path)
    }

    private fun productionKotlin(root: File): Sequence<File> = SOURCE_ROOTS
        .map { File(root, it) }
        .filter { it.isDirectory }
        .asSequence()
        .flatMap { it.walkTopDown() }
        .filter { it.isFile && it.extension == "kt" }
        .filter { file ->
            val parts = file.relativeTo(root).invariantSeparatorsPath.split('/')
            "build" !in parts && parts.none { it.endsWith("Test") || it == "test" || it == "androidTest" }
        }

    /** The checkout root: the first parent folder with `settings.gradle.kts` (tests run in the module folder). */
    private fun repositoryRoot(): File = generateSequence(File("").absoluteFile) { it.parentFile }
        .first { File(it, "settings.gradle.kts").isFile }

    private companion object {
        val SOURCE_ROOTS = listOf("core", "feature", "shared", "androidApp/src", "tools")

        val PATTERNS = listOf(
            Regex("""[=!]=\s*"tr"\s*"""),
            Regex(""""tr"\s*[=!]="""),
            Regex("""\bisTurkish"""),
            Regex("""Locale\.current\.language"""),
        )
    }
}
