package dev.talhabayhan.lexi.tools.contentcompiler

import dev.talhabayhan.lexi.core.domain.model.CategoryId
import dev.talhabayhan.lexi.core.domain.model.Level
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import java.nio.file.Path
import kotlin.io.path.Path
import kotlin.io.path.extension
import kotlin.io.path.isDirectory
import kotlin.io.path.isRegularFile
import kotlin.io.path.listDirectoryEntries
import kotlin.io.path.name
import kotlin.io.path.readLines

/**
 * `content/` (+ optional external exam-pack directory) → validated [CompiledContent] → `content.db`.
 * Layout and rules: `docs/CONTENT.md` §1–§3 and §7.
 */
object ContentCompiler {
    /** ⚙ A shipped level needs at least this many cards for every letter (`CONTENT.md` §3). */
    const val MIN_CARDS_PER_LETTER = 3

    /** ⚙ Below this a shipped level gets a coverage warning. */
    const val RECOMMENDED_CARDS_PER_LETTER = 5

    /** ⚙ A category listed for a shipped level needs at least this many cards, or the level is dropped from `levels`. */
    const val MIN_CATEGORY_CARDS_LISTED = 30

    /** ⚙ Below this many cards a listed category x level pair fails the build. */
    const val MIN_CATEGORY_CARDS_ERROR = 25

    /** ⚙ Below this many distinct letters a listed pair fails the build (matches `GameConfig.minCategoryLetters`). */
    const val MIN_CATEGORY_LETTERS = 13

    /** ⚙ Above this many cards a listed pair gets a "too broad" warning. */
    const val MAX_CATEGORY_CARDS = 140

    // The hidden NAT bucket is not a picker tile, so the "too broad" warning does not apply to it.
    private const val GENERAL_CATEGORY = "general"

    private val CATEGORY_COLUMNS = listOf("id", "levels", "sort", "is_pro")
    private val NAME_COLUMN = Regex("name_(${ClueRules.LANGUAGE_CODE.pattern})")
    private val PACK_COLUMNS = listOf("id", "is_pro", "sort")
    private val PACK_META_COLUMNS = listOf(
        "id",
        "target_level_range",
        "card_target",
        "free_preview_letters",
        "clue_languages",
    )
    private val PACK_TEXT_COLUMN = Regex("(title|description)_(${ClueRules.LANGUAGE_CODE.pattern})")
    private const val SHIPPING = "shipping"

    /**
     * UI languages of the app (`AppLanguage`): category names and pack titles must exist in each, because the app
     * shows them by UI language (until Phase 2C the `core:data` bridge reads exactly these two).
     */
    private val UI_LANGUAGES = listOf("tr", "en")
    private const val DEV = "dev"
    private val UNIT_COLUMNS = listOf("card_id", "unit")

    fun parseLevelRange(range: String): Pair<Level, Level>? {
        val parts = range.split('-')
        if (parts.size != 2) return null
        val start = Level.entries.firstOrNull { it.name == parts[0] } ?: return null
        val end = Level.entries.firstOrNull { it.name == parts[1] } ?: return null
        if (start.ordinal > end.ordinal) return null
        return start to end
    }

    /** Default location for the temporary DB file, relative to the working directory (repo root via Gradle). */
    val DEFAULT_TEMP_DIR: Path = Path("build/content-compiler")

    fun compile(
        contentDir: Path,
        packsDir: Path?,
        output: Path,
        builtAt: String?,
        tempDir: Path = DEFAULT_TEMP_DIR,
    ): CompileResult {
        val validation = validate(contentDir, packsDir)
        if (validation.errors.isNotEmpty()) return CompileResult(validation, written = false)
        ContentDbWriter.write(validation.content, output, builtAt, tempDir)
        return CompileResult(validation, written = true)
    }

    fun validate(contentDir: Path, packsDir: Path?): ValidationResult {
        val diagnostics = Diagnostics()
        val metaFile = contentDir.resolve("meta.json")
        val meta = readMeta(metaFile, diagnostics)
        val categories = readCategories(contentDir.resolve("categories.csv"), diagnostics)
        val categoryById = categories.associateBy { it.id }
        val blocklistFile = contentDir.resolve("blocklist.txt")
        val blocklist = if (blocklistFile.isRegularFile()) {
            Blocklist.load(blocklistFile, diagnostics)
        } else {
            diagnostics.warning(blocklistFile, null, "no blocklist; profanity check skipped")
            Blocklist.EMPTY
        }

        val legacyIdFile = contentDir.resolve("legacy-ids.txt")
        val legacyIds = readLegacyIds(legacyIdFile)
        // Every card id seen in a row (valid or not) → its level folder; clue files and units resolve ids with it.
        val cardLevels = linkedMapOf<String, Level>()
        val embeddedClues = mutableListOf<ClueEntry>()
        fun readCards(cardsDir: Path, fromPack: Boolean): List<CardEntry> =
            levelFiles(cardsDir, "card files belong in a level folder, e.g. cards/A1/", diagnostics)
                .flatMap { (level, file) ->
                    val rows = CsvFiles.readTable(file, CardRules.COLUMNS, diagnostics).orEmpty()
                    rows.mapNotNull { row ->
                        cardLevels.putIfAbsent(row["id"], level)
                        CardRules.parse(row, level, fromPack, categoryById, blocklist, diagnostics, legacyIds.keys)
                            ?.also { embeddedClues += it.clue }
                            ?.card
                    }
                }

        val cardsDir = contentDir.resolve("cards")
        if (!cardsDir.isDirectory()) diagnostics.error(cardsDir, null, "cards directory is missing")
        val baseCards = if (cardsDir.isDirectory()) readCards(cardsDir, fromPack = false) else emptyList()

        var packs = emptyList<PackEntry>()
        var packCardRows = emptyList<CsvRow>()
        var packCards = emptyList<CardEntry>()
        if (packsDir != null) {
            if (!packsDir.isDirectory()) {
                diagnostics.error(packsDir, null, "exam pack directory does not exist")
            } else {
                packs = readPacks(
                    packsDir.resolve("packs.csv"),
                    packsDir.resolve("packs-meta.csv"),
                    meta.clueLanguages.keys,
                    diagnostics,
                )
                val extraCards = packsDir.resolve("cards")
                if (extraCards.isDirectory()) packCards = readCards(extraCards, fromPack = true)
                packCardRows = readUnitRows(packsDir, packs, diagnostics)
            }
        }

        val cards = baseCards + packCards
        val cardsById = cards.associateBy { it.id }
        checkDuplicates(cards, diagnostics)
        legacyIds.filterKeys { it !in cardLevels }.forEach { (id, line) ->
            diagnostics.error(legacyIdFile, line, "legacy id '$id' matches no card")
        }
        checkExampleLeaks(cards, readLeakExempt(contentDir.resolve("leak-exempt.txt")), diagnostics)
        val packMembership = checkPackMembership(packs, packCardRows, packCards, cardLevels.keys, diagnostics)
        val clueRoots = listOfNotNull(contentDir.resolve("clues"), packsDir?.resolve("clues"))
        val clues = embeddedClues + readClueFiles(clueRoots, cardLevels, cardsById, blocklist, diagnostics)
        checkClueCoverage(meta, metaFile, cards, packs, packMembership, clues, diagnostics)
        checkCoverage(baseCards, meta.shippedLevels, meta.smokeLevels, metaFile, diagnostics)
        checkCategorySizes(categories, baseCards, meta.shippedLevels, contentDir.resolve("categories.csv"), diagnostics)
        val effectiveShippedPacks = meta.shippedPacks
            ?: (if (meta.shippedLevels.isEmpty()) emptySet() else packs.map { it.id }.toSet())
        checkPackCoverage(packs, packMembership, cardsById, effectiveShippedPacks, packsDir, diagnostics)
        checkPackDuplicateAnswers(packs, packMembership, cardsById, diagnostics)
        checkPackLevelWindow(packs, packMembership, cardsById, diagnostics)

        val sorted = cards.sortedWith(compareBy({ it.level }, { it.id }))
        val cardOrder = sorted.withIndex().associate { (index, card) -> card.id to index }
        val shippingLanguages = meta.clueLanguages.filterValues { it }.keys
        val content = CompiledContent(
            contentVersion = meta.contentVersion,
            shippedLevels = meta.shippedLevels,
            smokeLevels = meta.smokeLevels,
            categories = categories.sortedWith(compareBy({ it.sort }, { it.id })),
            cards = sorted,
            packs = packs.sortedWith(compareBy({ it.sort }, { it.id })),
            packCards = packMembership,
            clues = clues.filter { it.cardId in cardOrder }
                .sortedWith(compareBy({ cardOrder.getValue(it.cardId) }, { it.lang })),
            clueLanguages = clues.map { it.lang }.toSortedSet().associateWith { it in shippingLanguages },
        )
        return ValidationResult(content, diagnostics.all)
    }

    private data class Meta(
        val contentVersion: Int,
        val shippedLevels: Set<Level>,
        val smokeLevels: Set<Level>,
        val shippedPacks: Set<String>?,
        /** `clueLanguages`: language code → shipping (true) or dev (false). */
        val clueLanguages: Map<String, Boolean> = emptyMap(),
    )

    private fun readMeta(file: Path, diagnostics: Diagnostics): Meta {
        if (!file.isRegularFile()) {
            diagnostics.error(file, null, "meta.json is missing")
            return Meta(0, emptySet(), emptySet(), null)
        }
        val text = CsvFiles.readUtf8(file, diagnostics) ?: return Meta(0, emptySet(), emptySet(), null)
        val root = runCatching { Json.parseToJsonElement(text).jsonObject }.getOrElse {
            diagnostics.error(file, null, "not a JSON object: ${it.message?.lineSequence()?.first()}")
            return Meta(0, emptySet(), emptySet(), null)
        }
        val version = (root["contentVersion"] as? JsonPrimitive)?.takeIf { !it.isString }?.intOrNull
        if (version == null || version < 1) diagnostics.error(file, null, "contentVersion must be a positive integer")

        val shipped = readLevelList(root, "shippedLevels", file, diagnostics)
        val smoke = readLevelList(root, "smokeLevels", file, diagnostics)
        val shippedPacks = readPackList(root, "shippedPacks", file, diagnostics)
        (shipped intersect smoke).forEach {
            diagnostics.error(file, null, "${it.name} cannot be both in shippedLevels and smokeLevels")
        }
        return Meta(version ?: 0, shipped, smoke, shippedPacks, readClueLanguages(root, file, diagnostics))
    }

    /** `"clueLanguages": { "tr": "shipping", "en": "shipping" }`, or `"dev"` (`CONTENT.md` §1, `docs/plans/PHASE2-PLAN.md`). */
    private fun readClueLanguages(root: JsonObject, file: Path, diagnostics: Diagnostics): Map<String, Boolean> =
        when (val languages = root["clueLanguages"]) {
            null -> emptyMap()

            is JsonObject -> languages.entries.mapNotNull { (code, value) ->
                val status = (value as? JsonPrimitive)?.takeIf { it.isString }?.content
                when {
                    !ClueRules.LANGUAGE_CODE.matches(code) -> diagnostics.error(
                        file,
                        null,
                        "clueLanguages: '$code' is not a lowercase language code (en, de, pt-br)",
                    )

                    status != SHIPPING && status != DEV -> diagnostics.error(
                        file,
                        null,
                        "clueLanguages: '$code' must be \"$SHIPPING\" or \"$DEV\", got $value",
                    )

                    else -> return@mapNotNull code to (status == SHIPPING)
                }
                null
            }.toMap()

            else -> {
                diagnostics.error(
                    file,
                    null,
                    "clueLanguages must be an object: language code → \"$SHIPPING\" or \"$DEV\"",
                )
                emptyMap()
            }
        }

    private fun readPackList(root: JsonObject, key: String, file: Path, diagnostics: Diagnostics): Set<String>? =
        when (val list = root[key]) {
            null -> null

            is JsonArray -> {
                val packs = mutableSetOf<String>()
                list.forEach { element ->
                    val name = (element as? JsonPrimitive)?.takeIf { it.isString }?.content
                    if (name == null) {
                        diagnostics.error(file, null, "$key: expected pack id string, got $element")
                    } else {
                        packs += name
                    }
                }
                packs
            }

            else -> {
                diagnostics.error(file, null, "$key must be an array of pack id strings")
                emptySet()
            }
        }

    private fun readLevelList(root: JsonObject, key: String, file: Path, diagnostics: Diagnostics): Set<Level> {
        val levels = mutableSetOf<Level>()
        when (val list = root[key]) {
            null -> Unit

            is JsonArray -> list.forEach { element ->
                val name = (element as? JsonPrimitive)?.takeIf { it.isString }?.content
                val level = Level.entries.firstOrNull { it.name == name }
                if (level == null) {
                    diagnostics.error(file, null, "$key: unknown level $element (use ${Level.entries.joinToString()})")
                } else {
                    levels += level
                }
            }

            else -> diagnostics.error(file, null, "$key must be an array of level names")
        }
        return levels
    }

    private fun readCategories(file: Path, diagnostics: Diagnostics): List<CategoryEntry> {
        if (!file.isRegularFile()) {
            diagnostics.error(file, null, "categories.csv is missing")
            return emptyList()
        }
        val rows = CsvFiles.readTable(file, CATEGORY_COLUMNS, diagnostics, NAME_COLUMN) ?: return emptyList()
        rows.firstOrNull()?.columns?.let { columns ->
            UI_LANGUAGES.filter { "name_$it" !in columns }.forEach {
                diagnostics.error(file, 1, "categories.csv needs a name_$it column (app UI language)")
            }
        }
        val seen = mutableSetOf<String>()
        val categories = rows.mapNotNull { row ->
            var ok = true
            fun error(message: String) {
                ok = false
                diagnostics.error(file, row.line, message)
            }
            val id = row["id"]
            if (!CardRules.SLUG.matches(id)) error("category id '$id' must be a lowercase slug")
            if (!seen.add(id)) error("duplicate category id '$id'")
            val names = row.columns.mapNotNull { column ->
                NAME_COLUMN.matchEntire(column)?.groupValues?.get(1)?.let { lang -> lang to row[column] }
            }.toMap()
            names.filterValues { it.isEmpty() }.keys.forEach { error("name_$it must not be empty") }
            val levels = row["levels"].split('|').mapNotNull { name ->
                Level.entries.firstOrNull { it.name == name }.also {
                    if (it ==
                        null
                    ) {
                        error("level '$name' is not a known level")
                    }
                }
            }
            val sort = row["sort"].toIntOrNull()
            if (sort == null) error("sort '${row["sort"]}' must be an integer")
            val isPro = parseFlag(row["is_pro"])
            if (isPro == null) error("is_pro '${row["is_pro"]}' must be 0 or 1")
            if (!ok || sort == null || isPro == null) return@mapNotNull null
            CategoryEntry(id, names, levels, sort, isPro)
        }
        if (seen.none { it == CategoryId.MIXED.value }) {
            diagnostics.error(file, null, "the virtual 'mixed' category is missing")
        }
        return categories
    }

    /** (level, CSV file) pairs from `<dir>/<LEVEL>/`; a CSV directly in [dir] is reported with [misplaced]. */
    private fun levelFiles(dir: Path, misplaced: String, diagnostics: Diagnostics): List<Pair<Level, Path>> =
        dir.listDirectoryEntries().sorted().flatMap { entry ->
            when {
                entry.isDirectory() -> {
                    val level = Level.entries.firstOrNull { it.name == entry.name }
                    val files = entry.listDirectoryEntries("*.csv").sorted()
                    if (level == null) {
                        files.forEach {
                            diagnostics.error(
                                it,
                                null,
                                "unknown level folder '${entry.name}' (use ${Level.entries.joinToString()})",
                            )
                        }
                        emptyList()
                    } else {
                        files.map { level to it }
                    }
                }

                entry.extension == "csv" -> {
                    diagnostics.error(entry, null, misplaced)
                    emptyList()
                }

                else -> emptyList()
            }
        }

    private fun readPacks(
        packsFile: Path,
        metaFile: Path,
        clueLanguages: Set<String>,
        diagnostics: Diagnostics,
    ): List<PackEntry> {
        val packsExist = packsFile.isRegularFile()
        val metaExists = metaFile.isRegularFile()
        if (!packsExist) diagnostics.error(packsFile, null, "packs.csv is missing in the exam pack directory")
        if (!metaExists) diagnostics.error(metaFile, null, "packs-meta.csv is missing in the exam pack directory")
        if (!packsExist || !metaExists) return emptyList()

        val packRows = CsvFiles.readTable(packsFile, PACK_COLUMNS, diagnostics) ?: return emptyList()
        val metaRows = CsvFiles.readTable(metaFile, PACK_META_COLUMNS, diagnostics, PACK_TEXT_COLUMN)
            ?: return emptyList()
        metaRows.firstOrNull()?.columns?.let { columns ->
            val titles = columns.filter { it.startsWith("title_") }.map { it.removePrefix("title_") }
            UI_LANGUAGES.filter { it !in titles }.forEach {
                diagnostics.error(metaFile, 1, "packs-meta.csv needs a title_$it column (app UI language)")
            }
            columns.filter { it.startsWith("description_") && it.removePrefix("description_") !in titles }.forEach {
                diagnostics.error(metaFile, 1, "$it has no matching title_${it.removePrefix("description_")} column")
            }
        }

        val seenPackIds = mutableSetOf<String>()
        val packsById = packRows.mapNotNull { row ->
            var ok = true
            fun error(message: String) {
                ok = false
                diagnostics.error(packsFile, row.line, message)
            }
            val id = row["id"]
            if (!CardRules.SLUG.matches(id)) error("pack id '$id' must be a lowercase slug")
            if (!seenPackIds.add(id)) error("duplicate pack id '$id'")
            val isPro = parseFlag(row["is_pro"])
            if (isPro == null) error("is_pro '${row["is_pro"]}' must be 0 or 1")
            val sort = row["sort"].toIntOrNull()
            if (sort == null) error("sort '${row["sort"]}' must be an integer")
            if (!ok || isPro == null || sort == null) return@mapNotNull null
            id to (row to Source(packsFile, row.line))
        }.toMap()

        val seenMetaIds = mutableSetOf<String>()
        val metaById = metaRows.mapNotNull { row ->
            var ok = true
            fun error(message: String) {
                ok = false
                diagnostics.error(metaFile, row.line, message)
            }
            val id = row["id"]
            if (!CardRules.SLUG.matches(id)) error("pack id '$id' must be a lowercase slug")
            if (!seenMetaIds.add(id)) error("duplicate pack id '$id'")
            row.columns.filter {
                it.startsWith("title_") && row[it].isEmpty()
            }.forEach { error("$it must not be empty") }
            row["clue_languages"].split('|').filter { it.isNotEmpty() && it !in clueLanguages }.forEach {
                error("clue_languages: '$it' is not listed in meta.json clueLanguages")
            }
            val range = parseLevelRange(row["target_level_range"])
            if (range == null) {
                error("target_level_range '${row["target_level_range"]}' must be <LEVEL>-<LEVEL> (e.g. A2-B1)")
            }
            val cardTarget = row["card_target"].toIntOrNull()
            if (cardTarget == null || cardTarget <= 0) {
                error("card_target '${row["card_target"]}' must be a positive integer")
            }
            val preview = row["free_preview_letters"]
            if (preview.isNotEmpty()) {
                if (preview.any { it !in 'A'..'Z' }) {
                    error("free_preview_letters '$preview' must be uppercase A-Z letters")
                }
                if (preview.toSet().size != preview.length) {
                    error("free_preview_letters '$preview' must not contain duplicate letters")
                }
            }
            if (!ok || range == null || cardTarget == null) return@mapNotNull null
            id to row
        }.toMap()

        val allPackIds = packsById.keys
        val allMetaIds = metaById.keys
        (allPackIds - allMetaIds).forEach { id ->
            diagnostics.error(metaFile, null, "pack '$id' is missing from packs-meta.csv")
        }
        (allMetaIds - allPackIds).forEach { id ->
            val metaRow = metaById.getValue(id)
            diagnostics.error(metaFile, metaRow.line, "pack '$id' in packs-meta.csv is not declared in packs.csv")
        }

        return packsById.mapNotNull { (id, pair) ->
            val (packRow, source) = pair
            val metaRow = metaById[id] ?: return@mapNotNull null
            val texts = metaRow.columns.filter { it.startsWith("title_") }.associate { column ->
                val lang = column.removePrefix("title_")
                val description = "description_$lang".takeIf { it in metaRow.columns }?.let { metaRow[it] }.orEmpty()
                lang to PackText(metaRow[column], description)
            }
            PackEntry(
                id = id,
                isPro = parseFlag(packRow["is_pro"]) ?: false,
                sort = packRow["sort"].toIntOrNull() ?: 0,
                texts = texts,
                targetLevelRange = metaRow["target_level_range"],
                cardTarget = metaRow["card_target"].toInt(),
                freePreviewLetters = metaRow["free_preview_letters"],
                clueLanguages = metaRow["clue_languages"].split('|').filter { it.isNotEmpty() },
                source = source,
            )
        }
    }

    /** `units/<pack-id>.csv` rows, tagged with the pack id taken from the file name. */
    private fun readUnitRows(packsDir: Path, packs: List<PackEntry>, diagnostics: Diagnostics): List<CsvRow> {
        val unitsDir = packsDir.resolve("units")
        val files = if (unitsDir.isDirectory()) unitsDir.listDirectoryEntries("*.csv").sorted() else emptyList()
        val packIds = packs.map { it.id }.toSet()
        val withUnits = files.map { it.name.removeSuffix(".csv") }.toSet()
        packs.filter { it.id !in withUnits }.forEach {
            diagnostics.warning(
                it.source.file,
                it.source.line,
                "pack '${it.id}' has no units file (units/${it.id}.csv)",
            )
        }
        return files.flatMap { file ->
            val packId = file.name.removeSuffix(".csv")
            if (packId !in packIds) {
                diagnostics.error(file, null, "pack '$packId' is not declared in packs.csv")
                emptyList()
            } else {
                CsvFiles.readTable(file, UNIT_COLUMNS, diagnostics).orEmpty()
            }
        }
    }

    private fun checkPackMembership(
        packs: List<PackEntry>,
        unitRows: List<CsvRow>,
        packCards: List<CardEntry>,
        knownIds: Set<String>,
        diagnostics: Diagnostics,
    ): List<PackCardEntry> {
        if (packs.isEmpty() && unitRows.isEmpty()) return emptyList()
        val seen = mutableSetOf<Pair<String, String>>()
        val entries = unitRows.mapNotNull { row ->
            val packId = row.file.name.removeSuffix(".csv")
            val cardId = row["card_id"]
            when {
                cardId !in knownIds -> diagnostics.error(row.file, row.line, "unknown card '$cardId'")

                !seen.add(packId to cardId) ->
                    diagnostics.error(row.file, row.line, "duplicate card '$cardId' in pack '$packId'")

                else -> return@mapNotNull PackCardEntry(packId, cardId, row["unit"].ifEmpty { null })
            }
            null
        }
        val used = entries.map { it.cardId }.toSet()
        packCards.filter { it.id !in used }.forEach {
            diagnostics.warning(it.source.file, it.source.line, "pack card '${it.id}' is not used by any pack")
        }
        return entries.sortedWith(compareBy({ it.packId }, { it.cardId }))
    }

    private fun checkDuplicates(cards: List<CardEntry>, diagnostics: Diagnostics) {
        fun report(groups: Map<*, List<CardEntry>>, message: (CardEntry) -> String) {
            groups.values.filter { it.size > 1 }.forEach { group ->
                group.forEach { card ->
                    val others = (group - card).joinToString { "${it.source.file.name}:${it.source.line}" }
                    diagnostics.error(card.source.file, card.source.line, "${message(card)} (also at $others)")
                }
            }
        }
        report(cards.groupBy { it.id }) { "duplicate id '${it.id}'" }
        report(cards.groupBy { it.level to it.answer }) { "duplicate answer '${it.answer}' in ${it.level.name}" }
    }

    /**
     * `CONTENT.md` §2/§3: `example_en` must not contain another answer of the same level (base and pack cards
     * alike) as whole word(s), or the Example joker leaks it. A card's own answer is ignored, and so are answers
     * listed in `content/leak-exempt.txt` (very basic glue words, see `docs/content/LEAK-EXEMPT-PROPOSAL.md`).
     */
    private fun checkExampleLeaks(cards: List<CardEntry>, exempt: Set<String>, diagnostics: Diagnostics) {
        cards.groupBy { it.level }.values.forEach { levelCards ->
            for (card in levelCards) {
                for (other in levelCards) {
                    if (other === card || other.answer == card.answer) continue
                    if (other.answer.lowercase() in exempt) continue
                    if (TextMatch.containsWords(card.exampleEn, other.answer)) {
                        diagnostics.error(
                            card.source.file,
                            card.source.line,
                            "example_en of '${card.id}' contains the answer '${other.answer}' of '${other.id}'",
                        )
                    }
                }
            }
        }
    }

    /** `content/legacy-ids.txt`: one card id per line (id -> line number), '#' starts a comment; missing file = none. */
    private fun readLegacyIds(file: Path): Map<String, Int> {
        if (!file.isRegularFile()) return emptyMap()
        val ids = linkedMapOf<String, Int>()
        file.readLines().forEachIndexed { index, text ->
            val id = text.substringBefore('#').trim()
            if (id.isNotEmpty()) ids.putIfAbsent(id, index + 1)
        }
        return ids
    }

    /** One lowercase word per line; `#` starts a comment; a missing file means no exemptions. */
    private fun readLeakExempt(file: Path): Set<String> {
        if (!file.isRegularFile()) return emptySet()
        return file.readLines().map { it.substringBefore('#').trim().lowercase() }.filter { it.isNotEmpty() }.toSet()
    }

    /**
     * Minimum size of a category listed for a shipped level (`CATEGORY-REBALANCE.md` §4.5): below
     * [MIN_CATEGORY_CARDS_ERROR] cards or [MIN_CATEGORY_LETTERS] letters is an error, below [MIN_CATEGORY_CARDS_LISTED]
     * cards a warning (drop the level from `levels` instead of shipping the pair thin), above
     * [MAX_CATEGORY_CARDS] cards a warning (too broad for one tile).
     */
    private fun checkCategorySizes(
        categories: List<CategoryEntry>,
        baseCards: List<CardEntry>,
        shipped: Set<Level>,
        file: Path,
        diagnostics: Diagnostics,
    ) {
        for (category in categories) {
            if (category.id == CategoryId.MIXED.value) continue
            for (level in category.levels.filter { it in shipped }) {
                val own = baseCards.filter { it.level == level && it.categoryId == category.id }
                val letters = own.mapTo(mutableSetOf()) { it.letter }.size
                val label = "category '${category.id}' at ${level.name}"
                when {
                    own.size < MIN_CATEGORY_CARDS_ERROR || letters < MIN_CATEGORY_LETTERS ->
                        diagnostics.error(
                            file,
                            null,
                            "$label has ${own.size} card(s) on $letters letter(s), " +
                                "minimum $MIN_CATEGORY_CARDS_ERROR / $MIN_CATEGORY_LETTERS: drop the level from levels",
                        )

                    own.size < MIN_CATEGORY_CARDS_LISTED ->
                        diagnostics.warning(
                            file,
                            null,
                            "$label has ${own.size} card(s), listing minimum is $MIN_CATEGORY_CARDS_LISTED: " +
                                "drop the level from levels",
                        )

                    own.size > MAX_CATEGORY_CARDS && category.id != GENERAL_CATEGORY ->
                        diagnostics.warning(
                            file,
                            null,
                            "$label has ${own.size} card(s), above $MAX_CATEGORY_CARDS (too broad)",
                        )
                }
            }
        }
    }

    /** `CONTENT.md` §3: every letter of a shipped level has ≥ [MIN_CARDS_PER_LETTER] cards; base content only. */
    private fun checkCoverage(
        cards: List<CardEntry>,
        shipped: Set<Level>,
        smoke: Set<Level>,
        metaFile: Path,
        diagnostics: Diagnostics,
    ) {
        val byLevel = cards.groupBy { it.level }
        for (level in Level.entries) {
            val levelCards = byLevel[level].orEmpty()
            if (levelCards.isEmpty() && level !in shipped) continue
            if (level in smoke) continue // dev-only smoke set: thin coverage is expected
            val counts = ('A'..'Z').associateWith { letter -> levelCards.count { it.letter == letter } }
            if (level in shipped) {
                counts.forEach { (letter, count) ->
                    if (count < MIN_CARDS_PER_LETTER) {
                        diagnostics.error(
                            metaFile,
                            null,
                            "${level.name} letter $letter has $count card(s), minimum $MIN_CARDS_PER_LETTER for a shipped level",
                        )
                    } else if (count < RECOMMENDED_CARDS_PER_LETTER) {
                        diagnostics.warning(
                            metaFile,
                            null,
                            "${level.name} letter $letter has $count card(s), recommended $RECOMMENDED_CARDS_PER_LETTER",
                        )
                    }
                }
            } else {
                val thin = counts.filterValues { it < MIN_CARDS_PER_LETTER }.keys
                if (thin.isNotEmpty()) {
                    diagnostics.warning(
                        metaFile,
                        null,
                        "${level.name} (not shipped yet): ${thin.size} letter(s) below $MIN_CARDS_PER_LETTER cards: " +
                            thin.joinToString(""),
                    )
                }
            }
        }
    }

    private fun checkPackCoverage(
        packs: List<PackEntry>,
        packCards: List<PackCardEntry>,
        cardsById: Map<String, CardEntry>,
        shippedPacks: Set<String>,
        packsDir: Path?,
        diagnostics: Diagnostics,
    ) {
        val byPack = packCards.groupBy { it.packId }
        for (pack in packs) {
            val members = byPack[pack.id].orEmpty().mapNotNull { cardsById[it.cardId] }
            val unitFile = packsDir?.resolve("units")?.resolve("${pack.id}.csv")?.takeIf { it.isRegularFile() }
                ?: pack.source.file
            val counts = ('A'..'Z').associateWith { letter -> members.count { it.letter == letter } }
            if (pack.id in shippedPacks) {
                counts.forEach { (letter, count) ->
                    if (count < MIN_CARDS_PER_LETTER) {
                        diagnostics.error(
                            unitFile,
                            null,
                            "pack '${pack.id}' letter $letter has $count card(s), minimum $MIN_CARDS_PER_LETTER",
                        )
                    } else if (count < RECOMMENDED_CARDS_PER_LETTER) {
                        diagnostics.warning(
                            unitFile,
                            null,
                            "pack '${pack.id}' letter $letter has $count card(s), recommended $RECOMMENDED_CARDS_PER_LETTER",
                        )
                    }
                }
            } else {
                val thin = counts.filterValues { it < MIN_CARDS_PER_LETTER }.keys
                if (thin.isNotEmpty()) {
                    diagnostics.warning(
                        unitFile,
                        null,
                        "pack '${pack.id}' (not shipped yet): ${thin.size} letter(s) below " +
                            "$MIN_CARDS_PER_LETTER cards: " + thin.joinToString(""),
                    )
                }
            }
        }
    }

    private fun checkPackDuplicateAnswers(
        packs: List<PackEntry>,
        packCards: List<PackCardEntry>,
        cardsById: Map<String, CardEntry>,
        diagnostics: Diagnostics,
    ) {
        val byPack = packCards.groupBy { it.packId }
        for (pack in packs) {
            val members = byPack[pack.id].orEmpty().mapNotNull { cardsById[it.cardId] }
            val groups = members.groupBy { it.answer }.filterValues { it.size > 1 }
            groups.values.forEach { duplicates ->
                duplicates.forEach { card ->
                    val others = (duplicates - card).joinToString { "${it.source.file.name}:${it.source.line}" }
                    diagnostics.error(
                        card.source.file,
                        card.source.line,
                        "duplicate answer '${card.answer}' in pack '${pack.id}' (also at $others)",
                    )
                }
            }
        }
    }

    /**
     * `EXAM_PACKS.md` compiler change 4 (warning): a pack-only card whose level is outside the `target_level_range`
     * of its owner pack (the pack its file `cards/<LEVEL>/<pack-id>.csv` is named after). A pack-only card in a file
     * not named after a pack is checked against every pack that uses it; base cards and another pack's cards are
     * references and never checked.
     */
    private fun checkPackLevelWindow(
        packs: List<PackEntry>,
        packCards: List<PackCardEntry>,
        cardsById: Map<String, CardEntry>,
        diagnostics: Diagnostics,
    ) {
        val packsById = packs.associateBy { it.id }
        for (entry in packCards) {
            val pack = packsById[entry.packId] ?: continue
            val card = cardsById[entry.cardId]?.takeIf { it.fromPack } ?: continue
            val owner = card.source.file.name.removeSuffix(".csv").takeIf { it in packsById }
            if (owner != null && owner != pack.id) continue
            val (start, end) = parseLevelRange(pack.targetLevelRange) ?: continue
            if (card.level.ordinal in start.ordinal..end.ordinal) continue
            diagnostics.warning(
                card.source.file,
                card.source.line,
                "pack card '${card.id}' is ${card.level.name}, outside the level range ${pack.targetLevelRange} " +
                    "of pack '${pack.id}'",
            )
        }
    }

    /**
     * Clue files `clues/<lang>/<LEVEL>/` CSV files (`id,clue,example_translation`) under every root ([ClueRules]). The
     * card must exist and sit in the same level folder; one clue per card and language.
     */
    private fun readClueFiles(
        roots: List<Path>,
        cardLevels: Map<String, Level>,
        cardsById: Map<String, CardEntry>,
        blocklist: Blocklist,
        diagnostics: Diagnostics,
    ): List<ClueEntry> {
        val seen = mutableMapOf<Pair<String, String>, Source>()
        val clues = mutableListOf<ClueEntry>()
        for (root in roots.filter { it.isDirectory() }) {
            for (langDir in root.listDirectoryEntries().sorted()) {
                if (!langDir.isDirectory()) {
                    if (langDir.extension == "csv") {
                        diagnostics.error(
                            langDir,
                            null,
                            "clue files belong in clues/<lang>/<LEVEL>/, e.g. clues/en/A1/",
                        )
                    }
                    continue
                }
                val lang = langDir.name
                val problem = when {
                    !ClueRules.LANGUAGE_CODE.matches(lang) ->
                        "clue language folder '$lang' must be a lowercase language code (en, de, pt-br)"

                    lang == ClueRules.EMBEDDED_LANGUAGE ->
                        "'$lang' clues live in the card CSVs " +
                            "(${CardRules.EMBEDDED_CLUE}, ${CardRules.EMBEDDED_EXAMPLE}), not in clues/$lang/"

                    else -> null
                }
                val misplaced = "clue files belong in a level folder, e.g. clues/$lang/A1/"
                for ((level, file) in levelFiles(langDir, misplaced, diagnostics)) {
                    if (problem != null) {
                        diagnostics.error(file, null, problem)
                        continue
                    }
                    for (row in CsvFiles.readTable(file, ClueRules.CLUE_COLUMNS, diagnostics).orEmpty()) {
                        clues += readClueRow(row, lang, level, cardLevels, cardsById, seen, blocklist, diagnostics)
                            ?: continue
                    }
                }
            }
        }
        return clues
    }

    @Suppress("LongParameterList")
    private fun readClueRow(
        row: CsvRow,
        lang: String,
        level: Level,
        cardLevels: Map<String, Level>,
        cardsById: Map<String, CardEntry>,
        seen: MutableMap<Pair<String, String>, Source>,
        blocklist: Blocklist,
        diagnostics: Diagnostics,
    ): ClueEntry? {
        val id = row["id"]
        val cardLevel = cardLevels[id]
        if (cardLevel == null) {
            diagnostics.error(row.file, row.line, "unknown card '$id'")
            return null
        }
        if (cardLevel != level) {
            diagnostics.error(
                row.file,
                row.line,
                "card '$id' is ${cardLevel.name}, not ${level.name} (move the clue to clues/$lang/${cardLevel.name}/)",
            )
            return null
        }
        val source = Source(row.file, row.line)
        val previous = seen.putIfAbsent(lang to id, source)
        if (previous != null) {
            diagnostics.error(
                row.file,
                row.line,
                "duplicate '$lang' clue for '$id' (also at ${previous.file.name}:${previous.line})",
            )
            return null
        }
        val clue = row["clue"]
        val example = row["example_translation"]
        ClueRules.check(
            lang = lang,
            clue = clue,
            exampleTranslation = example,
            answer = cardsById[id]?.answer,
            clueField = "clue",
            exampleField = "example_translation",
            file = row.file,
            line = row.line,
            blocklist = blocklist,
            diagnostics = diagnostics,
        )
        return ClueEntry(id, lang, clue, example.ifEmpty { null }, source)
    }

    /**
     * Coverage per clue language (ADR 0029). A shipping language needs a clue for every base card of a shipped level
     * and for every pack-only card of a pack offered in that language, plus [ClueRules.SAMPLE_CARD_ID]; a gap fails
     * the build. A dev (or unlisted) language gets one warning per level with gaps.
     */
    @Suppress("LongParameterList")
    private fun checkClueCoverage(
        meta: Meta,
        metaFile: Path,
        cards: List<CardEntry>,
        packs: List<PackEntry>,
        packCards: List<PackCardEntry>,
        clues: List<ClueEntry>,
        diagnostics: Diagnostics,
    ) {
        val shipping = meta.clueLanguages.filterValues { it }.keys
        if (meta.shippedLevels.isNotEmpty() && shipping.isEmpty()) {
            diagnostics.error(
                metaFile,
                null,
                "clueLanguages needs at least one \"$SHIPPING\" language when levels ship",
            )
        }
        val byLang = clues.groupBy { it.lang }.mapValues { (_, list) -> list.map { it.cardId }.toSet() }
        val packsById = packs.associateBy { it.id }
        val packsOfCard = packCards.groupBy({
            it.cardId
        }, { packsById[it.packId] }).mapValues { it.value.filterNotNull() }
        val baseCards = cards.filterNot { it.fromPack }
        val sample = cards.firstOrNull { it.id == ClueRules.SAMPLE_CARD_ID }
        for (lang in (meta.clueLanguages.keys + byLang.keys).sorted()) {
            val have = byLang[lang].orEmpty()
            if (lang in shipping) {
                val required = baseCards.filter { it.level in meta.shippedLevels } +
                    cards.filter { card ->
                        card.fromPack &&
                            packsOfCard[card.id].orEmpty().any {
                                it.clueLanguages.isEmpty() || lang in it.clueLanguages
                            }
                    }
                required.filter { it.id !in have && it.id != ClueRules.SAMPLE_CARD_ID }.forEach {
                    diagnostics.error(
                        it.source.file,
                        it.source.line,
                        "card '${it.id}' has no '$lang' clue ('$lang' is a shipping clue language)",
                    )
                }
            } else {
                baseCards.groupBy { it.level }.toSortedMap().forEach { (level, levelCards) ->
                    val covered = levelCards.count { it.id in have }
                    if (covered < levelCards.size) {
                        diagnostics.warning(
                            metaFile,
                            null,
                            "clue language '$lang' (dev): ${level.name} has a clue for $covered of " +
                                "${levelCards.size} card(s)",
                        )
                    }
                }
            }
            if (sample != null && sample.id in have) continue
            val message = if (sample == null) {
                "sample card '${ClueRules.SAMPLE_CARD_ID}' is missing; the '$lang' clue-language preview reads it"
            } else {
                "sample card '${ClueRules.SAMPLE_CARD_ID}' has no '$lang' clue; the clue-language preview reads it"
            }
            if (lang in shipping) {
                diagnostics.error(metaFile, null, message)
            } else {
                diagnostics.warning(metaFile, null, message)
            }
        }
    }

    private fun parseFlag(value: String): Boolean? = when (value) {
        "0" -> false
        "1" -> true
        else -> null
    }
}
