package dev.talhabayhan.lexi.tools.contentcompiler

import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.createTempDirectory
import kotlin.io.path.writeText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Clue languages other than the embedded one: `content/clues/<lang>/<LEVEL>/` CSV files (ADR 0029, PHASE2-PLAN 2A). */
class ClueLanguageTest {
    private val content: Path = copyFixture("content")

    private fun validate(packs: Path? = null) = ContentCompiler.validate(content, packs)

    private fun meta(clueLanguages: String, shippedLevels: String = "") = content.resolve("meta.json").writeText(
        """{ "contentVersion": 7, "shippedLevels": [$shippedLevels], "clueLanguages": { $clueLanguages } }""",
    )

    /** The tiny EN dev fixture (a1-kitchen + four A1 cards) as `content/clues/en/`. */
    private fun withEnglish(): Path {
        val target = content.resolve("clues/en")
        val source = copyFixture("clues-en")
        Files.walk(source).use { paths ->
            paths.forEach { path ->
                val destination = target.resolve(source.relativize(path).toString())
                if (Files.isDirectory(path)) destination.createDirectories() else Files.copy(path, destination)
            }
        }
        return target
    }

    private fun writeClues(relative: String, vararg rows: String): Path {
        val file = content.resolve("clues").resolve(relative)
        file.parent.createDirectories()
        file.writeText((listOf("id,clue,example_translation") + rows).joinToString("\n", postfix = "\n"))
        return file
    }

    @Test
    fun `the English dev fixture compiles next to the Turkish clues`() {
        meta(""""tr": "shipping", "en": "dev"""")
        withEnglish()

        val result = validate()

        result.assertNoErrors()
        val kitchen = result.content.clues.filter { it.cardId == "a1-kitchen" }
        assertEquals(listOf("en", "tr"), kitchen.map { it.lang })
        assertEquals("the room in a home where you cook food", kitchen[0].clue)
        assertEquals(null, kitchen[0].exampleTranslation, "an English clue has no translation line")
        assertEquals("Mutfakta yemek pişiririz.", kitchen[1].exampleTranslation)
        assertEquals(mapOf("en" to false, "tr" to true), result.content.clueLanguages)
        result.assertWarning("meta.json", null, "clue language 'en' (dev): B1 has a clue for 0 of 2 card(s)")
    }

    @Test
    fun `content db holds every language's clues and the clue language list`() {
        meta(""""tr": "shipping", "en": "dev"""")
        withEnglish()
        val output = createTempDirectory("lexi-out-").resolve("content.db")

        ContentCompiler.compile(content, packsDir = null, output = output, builtAt = null).validation.assertNoErrors()

        JdbcSqliteDriver("jdbc:sqlite:$output").use { db ->
            fun rows(sql: String, columns: Int): List<List<String?>> = db.executeQuery(
                identifier = null,
                sql = sql,
                mapper = { cursor ->
                    val rows = mutableListOf<List<String?>>()
                    while (cursor.next().value) rows += (0 until columns).map { cursor.getString(it) }
                    QueryResult.Value(rows.toList())
                },
                parameters = 0,
            ).value
            assertEquals(
                listOf(listOf("en", "0"), listOf("tr", "1")),
                rows("SELECT lang, shipping FROM clue_language ORDER BY lang", 2),
            )
            assertEquals(
                listOf(listOf("en", "a hot drink made from dried leaves", null)),
                rows("SELECT lang, clue, example_translation FROM clue WHERE card_id = 'a1-tea' AND lang = 'en'", 3),
            )
            assertEquals(
                listOf(listOf("en", "Food"), listOf("tr", "Yiyecek ve içecek")),
                rows("SELECT lang, name FROM category_name WHERE category_id = 'food' ORDER BY lang", 2),
            )
        }
    }

    @Test
    fun `a shipping language needs a clue for every card of a shipped level`() {
        meta(""""tr": "shipping", "en": "shipping"""", shippedLevels = "\"A1\"")
        withEnglish().resolve("A1/sample.csv").writeText(
            "id,clue,example_translation\na1-kitchen,the room in a home where you cook food,\n",
        )

        val result = validate()

        result.assertError("food.csv", 3, "card 'a1-tea' has no 'en' clue ('en' is a shipping clue language)")
        result.assertError("things.csv", 3, "card 'a1-give-up' has no 'en' clue")
    }

    @Test
    fun `every shipping language needs the sample card a1-kitchen, a dev language only warns`() {
        meta(""""tr": "shipping", "en": "shipping"""")
        val sample = withEnglish().resolve("A1/sample.csv")
        sample.writeText("id,clue,example_translation\na1-apple,a round red or green fruit that grows on trees,\n")

        validate().assertError(
            "meta.json",
            null,
            "sample card 'a1-kitchen' has no 'en' clue; the clue-language preview reads it",
        )

        meta(""""tr": "shipping", "en": "dev"""")
        val dev = validate()
        dev.assertNoErrors()
        dev.assertWarning("meta.json", null, "sample card 'a1-kitchen' has no 'en' clue")
    }

    @Test
    fun `a missing sample card fails a shipping language`() {
        meta(""""tr": "shipping"""")
        content.writeCards(
            "cards/A1/food.csv",
            "a1-apple,APPLE,A,STARTS,noun,elma,I eat an apple every day.,Her gün bir elma yerim.,1,,food",
        )

        validate().assertError("meta.json", null, "sample card 'a1-kitchen' is missing")
    }

    @Test
    fun `shipped levels need a shipping clue language`() {
        content.resolve("meta.json").writeText("""{ "contentVersion": 7, "shippedLevels": ["A1"] }""")

        validate().assertError("meta.json", null, "clueLanguages needs at least one \"shipping\" language")
    }

    @Test
    fun `meta json clue languages are validated`() {
        meta(""""EN": "dev", "de": "maybe"""")

        val result = validate()

        result.assertError("meta.json", null, "clueLanguages: 'EN' is not a lowercase language code")
        result.assertError("meta.json", null, "clueLanguages: 'de' must be \"shipping\" or \"dev\"")
    }

    @Test
    fun `English clue rules - length, leak, blocklist, no translation needed`() {
        meta(""""tr": "shipping", "en": "dev"""")
        content.writeCards(
            "cards/A1/extra.csv",
            cardRow(
                id = "a1-teacher",
                answer = "TEACHER",
                letter = "T",
                clueTr = "ders veren kişi",
                exampleEn = "My teacher is kind.",
                exampleTr = "Öğretmenim nazik.",
                category = "things",
            ),
            cardRow(
                id = "a1-zoo",
                answer = "ZOO",
                exampleEn = "We go to the zoo.",
                exampleTr = "Hayvanat bahçesine gideriz.",
            ),
        )
        writeClues(
            "en/A1/x.csv",
            "a1-teacher,a person whose job is to teach,",
            "a1-zoo,a park where you can see a badword,",
            "a1-apple,${"a".repeat(61)},",
            "a1-tea,,",
            "a1-give-up,to give something to someone,",
            "a1-box,a container with flat sides and a lid,",
        )

        val result = validate()

        result.assertError("x.csv", 2, "clue contains 'teach', a form of 'teacher' in the answer 'TEACHER'")
        result.assertError("x.csv", 3, "blocklisted term 'badword' in clue")
        result.assertError("x.csv", 4, "clue is longer than 60 characters (61)")
        result.assertError("x.csv", 5, "clue must not be empty")
        result.assertError("x.csv", 6, "clue contains 'give', a form of 'give' in the answer 'GIVE UP'")
        assertTrue(result.errors.none { it.line == 7 }, result.errors.joinToString("\n"))
    }

    @Test
    fun `a clue language other than the answers' needs an example translation and uses its own blocklist`() {
        meta(""""tr": "shipping", "de": "dev"""")
        content.resolve("blocklist.txt").writeText("[en]\nbadword\n[de]\nschimpfwort\n")
        writeClues("de/A1/x.csv", "a1-apple,eine runde Frucht,", "a1-tea,ein Schimpfwort,Wir trinken Tee.")

        val result = validate()

        result.assertError("x.csv", 2, "example_translation must not be empty")
        result.assertError("x.csv", 3, "blocklisted term 'schimpfwort' in clue")
    }

    @Test
    fun `clue files must match a card, its level and appear once`() {
        meta(""""tr": "shipping", "en": "dev"""")
        writeClues(
            "en/B1/x.csv",
            "a1-nope,a clue,",
            "a1-apple,a round fruit,",
            "b1-yogurt,a food made from milk,",
            "b1-yogurt,a thick food made from milk,",
        )

        val result = validate()

        result.assertError("x.csv", 2, "unknown card 'a1-nope'")
        result.assertError("x.csv", 3, "card 'a1-apple' is A1, not B1 (move the clue to clues/en/A1/)")
        result.assertError("x.csv", 5, "duplicate 'en' clue for 'b1-yogurt' (also at x.csv:4)")
    }

    @Test
    fun `clue folders are language codes, never the embedded language`() {
        writeClues("tr/A1/x.csv", "a1-apple,elma,Elma.")
        writeClues("english/A1/y.csv", "a1-apple,a fruit,")
        writeClues("en/z.csv", "a1-apple,a fruit,")

        val result = validate()

        result.assertError("x.csv", null, "'tr' clues live in the card CSVs (clue_tr, example_tr), not in clues/tr/")
        result.assertError("y.csv", null, "clue language folder 'english' must be a lowercase language code")
        result.assertError("z.csv", null, "clue files belong in a level folder, e.g. clues/en/A1/")
    }

    @Test
    fun `pack clue languages are read and must be listed in meta json`() {
        meta(""""tr": "shipping"""")
        val packs = copyFixture("packs")
        packs.resolve("packs-meta.csv").writeText(
            "id,title_tr,title_en,description_tr,target_level_range,card_target,free_preview_letters,clue_languages\n" +
                "test-pack-one,Bir,One,Açıklama,A1-B1,10,ABC,tr\n" +
                "test-pack-two,İki,Two,,A1-B1,10,,tr|xx\n",
        )

        val result = validate(packs)

        result.assertError("packs-meta.csv", 3, "clue_languages: 'xx' is not listed in meta.json clueLanguages")
        assertEquals(listOf("tr"), result.content.packs.single { it.id == "test-pack-one" }.clueLanguages)
        assertEquals(
            mapOf("tr" to PackText("Bir", "Açıklama"), "en" to PackText("One", "")),
            result.content.packs.single { it.id == "test-pack-one" }.texts,
        )
    }

    @Test
    fun `a shipping language needs clues for pack-only cards of packs offered in it`() {
        meta(""""tr": "shipping", "en": "shipping"""")
        withEnglish()
        val packs = copyFixture("packs")

        validate(packs).assertError("extra.csv", 2, "card 'b1-zest' has no 'en' clue")

        packs.resolve("packs-meta.csv").writeText(
            "id,title_tr,title_en,description_tr,target_level_range,card_target,free_preview_letters,clue_languages\n" +
                "test-pack-one,Bir,One,Açıklama,A1-B1,10,ABC,tr\n" +
                "test-pack-two,İki,Two,,A1-B1,10,,tr\n",
        )
        validate(packs).assertNoErrors()
    }

    @Test
    fun `an English clue has no example translation`() {
        meta(""""tr": "shipping", "en": "dev"""")
        writeClues("en/A1/x.csv", "a1-apple,a round fruit,Bir elma.")

        validate().assertError("x.csv", 2, "example_translation must be empty")
    }

    @Test
    fun `a dev language listed without clue files still warns`() {
        meta(""""tr": "shipping", "en": "dev"""")

        val result = validate()

        result.assertNoErrors()
        result.assertWarning("meta.json", null, "clue language 'en' (dev): A1 has a clue for 0 of 5 card(s)")
        result.assertWarning("meta.json", null, "sample card 'a1-kitchen' has no 'en' clue")
    }

    @Test
    fun `category names and pack titles need every app UI language`() {
        content.resolve("categories.csv").writeText(
            "id,name_tr,levels,sort,is_pro\nmixed,Karışık,A1|B1,0,0\nfood,Yemek,A1|B1,1,0\nthings,Eşyalar,A1,2,0\n",
        )
        val packs = copyFixture("packs")
        packs.resolve("packs-meta.csv").writeText(
            "id,title_en,target_level_range,card_target,free_preview_letters,clue_languages\n" +
                "test-pack-one,One,A1-B1,10,ABC,\n" +
                "test-pack-two,Two,A1-B1,10,,\n",
        )

        val result = validate(packs)

        result.assertError("categories.csv", 1, "categories.csv needs a name_en column (app UI language)")
        result.assertError("packs-meta.csv", 1, "packs-meta.csv needs a title_tr column (app UI language)")
    }

    @Test
    fun `category names come from every name_lang column`() {
        content.resolve("categories.csv").writeText(
            "id,name_tr,name_en,name_de,levels,sort,is_pro\n" +
                "mixed,Karışık,Mixed,Gemischt,A1|B1,0,0\n" +
                "food,Yiyecek ve içecek,Food,,A1|B1,1,0\n" +
                "things,Eşyalar,Things,Dinge,A1,2,0\n",
        )

        val result = validate()

        result.assertError("categories.csv", 3, "name_de must not be empty")
        assertEquals(
            mapOf("tr" to "Eşyalar", "en" to "Things", "de" to "Dinge"),
            result.content.categories.single { it.id == "things" }.names,
        )
    }
}
