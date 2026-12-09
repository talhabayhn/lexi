# Phase 2 plan: remove Turkish hardcodes (1.2 Global, ADR 0029)

Scope: `docs/ROADMAP.md` "1.2 Global" Phase 2 (tasks 2.1–2.18; there is no 2.11). Tier: Risky (plan, `code-reviewer`
until APPROVE). Engine unchanged throughout. Three batches; each ships on its own with `main` green and **no change
for users** (English stays hidden in release builds).

## Decisions

**Shipping vs dev-only clue language.** `content/meta.json` gets `"clueLanguages": { "<code>": "shipping" | "dev" }`.
- `shipping`: hard coverage. Every base card of every shipped level, and every pack-only card of a pack whose
  `clue_languages` includes the language (empty = every language), needs a clue in it, `a1-kitchen` included; a gap
  fails the build.
- `dev`, or not listed: the same per-clue checks (length, leak, blocklist), but coverage gaps are one summary warning
  per language and level.
- A content set with shipped levels must list at least one shipping language. Today: `{ "tr": "shipping" }`. `en` is
  added as `dev` when the first EN content lands (Phase 3 pilot) and flipped to `shipping` once all six levels pass.
- `content.db` gets `clue_language(lang PK, shipping 0/1)` with every language that has clues. The app reads the list
  from there (2.12), so a new language needs content only, no code change.

**Build-time flag.** `FeatureFlags.devClueLanguages: Boolean`, bound like `proEnabled`: `debuggable` on Android,
`Platform.isDebugBinary` on iOS. Debug builds list shipping + dev languages (only languages that have an `a1-kitchen`
clue, so the preview works); release builds list shipping languages only. No Remote Config. A release build never falls
back silently to TR: if the stored language is not available, the repository reports an error and the app shows the
clue-language picker again (2B/2C).

**"TR output unchanged"** now that 2.16 changes the schema:
- Every card row (all columns), every `tr` clue and example translation, and every category name: identical.
- The same for every exam-pack title and description (old `name`/`description`/`title_*`/`description_tr` columns vs
  the new per-language rows), every pack membership row and every unit.
- The schema may change; `contentVersion` goes up, and so does `OLDEST_SCHEMA_COMPATIBLE_CONTENT_VERSION`.
- App screenshots (`verifyRoborazziAndroidHostTest`) and engine golden snapshots are unchanged.
- Proof: `tools/content-qa/content_db_dump.py` writes a canonical text dump of either schema; old and new dumps must
  be identical.

**Source formats (no TR content migration).** TR clues stay in the card CSVs (`clue_tr`, `example_tr`); the language
comes from the column suffix. Other languages: `content/clues/<lang>/<level>/*.csv` with `id,clue,example_translation`,
keyed by card id; a `clues/tr/` folder would be a second TR source and is an error. Category names: the `name_<lang>`
columns of `categories.csv`. Pack texts: the `title_<lang>`/`description_<lang>` columns of `packs-meta.csv`, plus a new
`clue_languages` column (`|`-separated, empty = all). `packs.csv` drops `name`/`description`, which are exact copies of
`title_tr`/`description_tr`.

**2B owner decisions (2026-12-09).**
1. Stored clue language not available (release): the repository throws the typed `ClueLanguageUnavailableException`,
   never a TR fallback. 2C shows the existing clue-language sheet (screen 26) over Home with one extra note line, not
   the whole onboarding; closed without a choice, the relevant-language rule picks and stores the language (device
   language if available, else the target language, else the first available). 2B ships the error and the pure
   `resolveClueLanguage(stored, available, deviceLanguageTag, target)` in `core:domain`, no UI.
2. `LanguageNames` (`core:domain`) holds only codes and endonyms (proper names, not translations). Names in the UI
   language ("İngilizce", "Turkish") are Compose string resources `language_name_<code>` (TR + EN) in the UI layer,
   wired in 2C; a code without one shows the endonym only (CLAUDE.md rule 5).
3. No "coming soon" languages anywhere: every list shows available languages only.
4. Analytics `clue_lang` is the enum code only (`tr`, `en`), as `ANALYTICS.md` says.

## Batch 2A: content pipeline (2.1, 2.2, 2.13, 2.14, 2.16 compiler + schema, 2.18)

| Task | Files / modules | Approach | Tests | Risks |
|---|---|---|---|---|
| 2.1 | `tools:content-compiler` (`ContentCompiler`, `CardRules`, `Model`, new `ClueRules`, `ContentDbWriter`), `content/meta.json` | `ClueEntry(cardId, lang, clue, exampleTranslation, source)`; TR from card rows, others from `clues/<lang>/<LEVEL>/`. Per clue: not empty, ≤ 60, leak, blocklist `[<lang>]`. Unknown card id, wrong level folder or duplicate id is an error. Coverage per `clueLanguages`. | unit tests per rule; EN dev fixture under `src/test/resources/fixtures/clues-en/` | TR diagnostics or output drift; mitigated by the dump diff |
| 2.2 | `ClueLeak` (new), `TextMatch` | Language strategy: default = today's word-start/whole-word check; `en` adds family/stem matching (`-s -es -ed -ing -er -est -ly -ness -tion -ment`, e-drop, double consonant, y→i), checks each content word of a multi-word answer (particles skipped), and catches the answer inside a clue compound. A clue word that is part of a compound answer is a warning. | `teach` in TEACHER fails; `give` in GIVE UP fails; `up` alone passes; `bookshelf` in BOOK fails | false positives (CARE/career); irregular forms (taught) not caught, so the QA pipeline's solver covers them |
| 2.13 | compiler, `packs-meta.csv` | `clue_languages` column → `exam_pack.clue_languages`; LGS and YDS/YÖKDİL = `tr` (K5); unknown codes are errors. The app filters in 2C. | parse/validation tests | none for users (the app ignores it until 2C) |
| 2.14 | compiler | `a1-kitchen` must exist and have a clue in every shipping language (error), a warning for dev languages | missing sample in a shipping language fails | fixtures need the card |
| 2.16 | `ContentSchema.sq`, `ContentReads.sq`, `ContentWrites.sq`, `core:data` mappers, `ContentDatabaseInstaller` | `category_name(category_id, lang, name)`, `exam_pack_text(pack_id, lang, title, description)`, `clue_language(lang, shipping)`; drop `name_tr`/`name_en`, `name`, `description`, `title_*`, `description_tr`. The mappers fill the unchanged domain fields from the `tr`/`en` rows (a temporary bridge, replaced in 2C). Bump `contentVersion`. | `ContentDbWriterTest`, `ContentRepositoriesTest`; dump diff; Roborazzi unchanged | an old installed DB with the new code: the version bump replaces it, and the fallback version is raised |
| 2.18 | `tools/content-qa/clue_scan.py`, `level_audit.py`, `fill_blank_scan.py` | `--lang` (default `tr`). Clue source per language as in the compiler. TR-only rules (C3/C4 morphology, R6, the 1:1 translation list) run only for `tr`; EN reports go to `*-en.*` files. `qa.py` (pack QA, TR packs) and `scan_existing.py` (one-off) stay TR. | TR reports byte-identical before/after; `--lang en` on the fixture | Python is not in CI; run by hand |

## Batch 2B: data/domain (2.3, 2.4 model, 2.10, 2.12, 2.15, 2.17)

| Task | Files / modules | Approach | Tests | Risks |
|---|---|---|---|---|
| 2.3 | `core:domain` `ClueLanguage` → value class `(code)`, `core:data` repositories, DI | Repositories read the language from `SettingsRepository` per query (a change applies from the next wheel; a saved game keeps its language via the session). Release + unavailable language ⇒ typed error, no TR fallback. | repository tests: EN card has an EN clue; missing language errors | settings flow vs cached level cards (cache key gets the language) |
| 2.4 model | `Card.exampleTranslation: String?` | Empty or NULL ⇒ null | mapper tests | callers that assume non-null |
| 2.10 | `core:domain` telemetry, `core:platform` consent gate, call sites | `clue_lang` param (code only) + user property (`ANALYTICS.md`) | event tests | none (no new data type) |
| 2.12 | `core:domain` `LanguageNames`, `ClueLanguageRepository` | Codes + endonyms only in a code table (decision 2; UI-language names are string resources in 2C); the available list comes from `clue_language` + `FeatureFlags.devClueLanguages` + an `a1-kitchen` clue present (dev languages) | a language present in content appears with no code change; unknown code falls back to the code | missing endonym for a new code (falls back, flagged in review) |
| 2.15 | `core:domain` tests | No engine change; golden snapshots and `jvmTest` | existing goldens | none |
| 2.17 | `SettingsRepositoryImpl` | No stored `clueLanguage` + onboarding done ⇒ `tr`, onboarding not shown; new install ⇒ no stored value until 2C's onboarding stores it (reads apply the relevant-language rule meanwhile) | old settings file → TR; new install → nothing stored, device rule on read | must not re-run onboarding |

## Batch 2C: UI (2.4 UI, 2.5, 2.6, 2.7, 2.8, 2.9, 2.16 screens)

| Task | Files / modules | Approach | Tests | Risks |
|---|---|---|---|---|
| 2.4 UI | `feature:game`, `feature:notebook` | Translation line only when non-null | Roborazzi EN mode: no line | layout shift; screenshot review |
| 2.5 | `feature:levels`, `feature:notebook` | Names by UI language from `Category.names`; search folding per clue language (TR i/ı unchanged) | folding unit tests | TR search regressions |
| 2.6 | reminder worker / iOS | Notification text in the clue language | unit test | platform strings |
| 2.7 | `feature:exams`, `feature:levels`, `feature:home` | Filter packs and "coming soon" rows by `clue_languages`; no "is Turkish" check (grep test) | LGS visible in TR, hidden in EN | coming-soon rows need metadata too (`ComingSoonExams.kt`) |
| 2.8 | `feature:onboarding` level test | Runs in the clue language | tests | calibration (B5, beta) |
| 2.9 | `feature:settings`, `feature:onboarding` | Picker sheet + onboarding step 1, 1:1 with 25/25b/26/26b; relevant-language default | Roborazzi vs design PNGs | design fidelity; small screens |
| 2.16 screens | `Category`/`ExamPack` domain → per-language maps; screens pick by UI language | Drop the 2A bridge | TR/EN screenshots unchanged | wide refactor across features |

**2C follow-ups from the 2B review.**
- Result and duel-review screens read their cards with `cards.cards(ids)` in the *current* language; once the setting can
  change, pass the session's `clueLanguage` through `ResultRoute` / `DuelReviewRoute` so one wheel never mixes languages.
- The onboarding must store the clue language **before** `setOnboardingCompleted(true)`: an absent key with the
  onboarding done reads as `tr` (2.17). Add a test for that order.

## Order and gates
2A → 2B → 2C, each: tests first, `./gradlew build` + `:androidApp:assembleDebug`, `verifyRoborazziAndroidHostTest`,
`code-reviewer` APPROVE, push, CI green. Phase 3 content can start after 2A (the compiler accepts `clues/en/`).

## Progress (2B)
- 2.3 · c8185143 · clue language read per query, typed unavailable error, saved game keeps its language. Left: 2.4, 2.10, 2.12, 2.15, 2.17, docs.
- 2.4 · 5c01102d · Card.exampleTranslation nullable (empty/NULL ⇒ null); notebook unchanged until 2C. Left: 2.10, 2.12, 2.15, 2.17, docs.
- 2.10 · a999998d · clue_lang on game_start/game_finish/onboarding_complete + consent-gated user property. Left: 2.12, 2.15, 2.17, docs.
- 2.12 · 5dda8e14 · LanguageNames (codes + endonyms); a language with content files is listed with no code change. Left: 2.15, 2.17, docs.
- 2.17 · 2d5102e3 · old settings file + onboarding done ⇒ tr; legacy "TR" ⇒ tr; new install stores nothing. Left: 2.15, docs, review.
- 2.15 · (no code) · engine golden snapshots and `GameEngine` untouched since before 2B; `jvmTest` green. Left: docs, review, push.
- review · code-reviewer APPROVE; minor findings fixed in the next commit, 2 logged as 2C follow-ups above. Left: push, CI.

## Progress (2C-1)
- 2.16 screens · category and pack names are per-language maps (`Category.names`, `ExamPack.titles/descriptions`); the 2A tr/en bridge, `nameTr/nameEn/titleTr/titleEn/descriptionTr/name` fields and `AppLanguage.isTurkish` are gone; screens pick by `currentUiLanguage()` (fallback EN, then the first row). TR screenshots unchanged.
- 2.5 · notebook names by UI language; search folding per clue language (`SearchFolding`: tr/az fold İ I ı to i, others only lowercase); the notebook reads its cards in the clue language.
- 2.4 UI · the word-detail sheet shows the translation line only when `exampleTranslation != null`. Game and result review never showed a translation (only the English example), so nothing changes there.
- 2.7 · packs and the coming-soon rows are filtered by `clue_languages` in the picker, exam packs and Home tile; the coming-soon table moved to `ComingSoonExam` (domain data: YDS/YÖKDİL and YKS-DİL = tr, TOEFL/IELTS = all).
- 2.8 · the level test reads its cards once in the clue language and keeps it in its saved run (a restored test never switches language when the settings were opened over the pause dialog).
- 2.6 · reminder copy is in the clue language: per-language files `files/reminders/<code>.txt` (Compose string resources only read the device language); missing language/key falls back to `en.txt`; the stored clue language is part of the reschedule inputs. Behaviour note: an English-UI player with Turkish clues now gets Turkish reminders (was: English).
- 2B follow-ups · `ResultRoute`, `DuelResultRoute` and `DuelReviewRoute` carry the session's clue language; result and duel review read their cards in it.
- Links · `AppLinks` takes a language code (localized site for the codes in its table, EN default); no `== "tr"` left in production Kotlin (grep test `NoTurkishChecksTest`, task 2.13).
- Language names · `language_name_<code>` (TR + EN) and `languageName()` in `:core:designsystem`; unknown code shows the endonym. No UI uses them yet (2.9).
- Left for 2C-2 · 2.9 picker sheet + onboarding step 1 (the onboarding must store the clue language before `setOnboardingCompleted(true)`, with a test), the `ClueLanguageUnavailableException` sheet over Home (screens treat it as a failed read until then).

## Progress (2C-2)
- 2.9 shared · `LoadClueLanguageChoices` (domain) reads the offered languages, the `a1-kitchen` previews and the single-language packs; `ClueLanguageSheet`/`ClueLanguageOption`/`CluePreview` live in `:core:designsystem` (features can't depend on each other). Release gating: the new UI only when `offersChoice` (≥ 2 offered languages); with one, settings row and onboarding step 1 stay as they were (TR goldens unchanged, no flag, no "is Turkish" check).
- 2.9 settings · DİL section: "Öğrendiğin dil" muted row, "İpucu dili" row + sheet (select stores at once, sheet stays open), accent row renamed "Aksan"/"Accent" (only golden change).
- 2.9 onboarding · step 1 = screens 25/25b (one card: no radio + compact illustration, two: radio, no illustration; 320×568 hides the illustration, content scrolls above the pinned button). The shown language is stored when the step is left (Continue, Skip, back, app stop) and always before `setOnboardingCompleted(true)` (`finish()`, test with a delegating repository that fails on reversed order). A Loading state shows only the header until the content is read, so neither page flashes.
- Home · `ClueLanguageUnavailableException` opens the shared sheet with the unavailable note; a choice stores it, closing stores `resolveClueLanguage` (fallback); one offered language ⇒ stored at once, no picker.
- Decisions · the legacy settings row keeps its "Yakında başka diller" caption until a second language ships; only the first single-language pack is named in the sheet's pack note.
- 2C-2 review: APPROVE ff5ccbe5 (findings M1, M2, L1-L3, N1-N4 fixed, see 2C2-REVIEW.md; known: a finish that can't resolve or store the clue language stops without an on-screen error)
