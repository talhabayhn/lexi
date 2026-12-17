# Roadmap & milestones

Mark tasks `[x]` when done (acceptance criteria met + `./gradlew build` green). One milestone at a time;
each milestone ends with a demo build on both platforms and a short Turkish summary for the product owner.

## M0 — Project bootstrap
Module mapping (replaces the earlier `composeApp`): `androidApp` = thin Android shell, `shared` = KMP umbrella
(App(), navigation, Koin start, iOS framework export), `iosApp` = Swift entry + SDK bridges.
- [x] Generate CMP project (Android Studio wizard: `androidApp`, `shared`, `iosApp`) with package `dev.talhabayhan.lexi`
- [x] Line endings: repo-wide `.gitattributes` (LF), renormalized; `gradlew` executable
- [x] GitHub Actions: `build.yml` (build + tests + lint on ubuntu, on push to `main`), `ios.yml` (macOS framework link + simulator tests, path-filtered; `xcodebuild` nightly / on `iosApp` changes)
- [x] Toolchain spike: AGP 9 KMP library plugin + SQLDelight schema in `core:data`, Roborazzi screenshot in `core:designsystem`; material3 stable or dropped; outcome in toolchain ADR
- [x] `build-logic` convention plugins: `lexi.kmp.library`, `lexi.kmp.compose`, `lexi.android.application`, `lexi.feature` (+ `lexi.kmp.pure`, `lexi.jvm.application`, `lexi.module-rules`); `shared` and `androidApp` migrated
- [x] Create modules from `ARCHITECTURE.md` §2 (empty, compiling): core:domain/data/designsystem/platform/testing, feature:* (v1.0 ones), tools:content-compiler; dependency rules enforced by a build check
- [x] Version catalog with: coroutines, datetime, serialization, Koin (+compose-viewmodel), lifecycle-viewmodel-compose (KMP), navigation-compose (KMP), SQLDelight, DataStore, Kermit, Turbine, Roborazzi, BuildKonfig, ktlint (detekt later)
- [x] ktlint configured (detekt later, ADR 0012); `./gradlew build` runs it
- [x] `.gitignore`, `local.properties.example` (keys placeholders), README run instructions
- [x] Koin started in `App()` (`shared`); empty `HomeRoute` (`feature:home`) renders "Lexi" on both platforms
  (Android ✅ verified on emulator; iOS ✅ simulator launch screenshot from the `ios.yml` `screenshot` job)
**Done when:** both apps launch; CI green; module graph matches the dependency rules.

## M1 — Design system
- [x] Jost fonts in `composeResources/font`; `LexiTheme` (colors, typography, dimens, shapes, motion, shadows); Material3 light scheme mapped; dark mode ignored
- [x] `hardShadow` modifier + `PressableSurface` (press animation 80 ms + haptic + sound hooks)
- [x] All components from `docs/design/components.md` with previews
- [x] Icons as ImageVectors
- [x] `LexiLogo` + launcher icons (option 1) for Android (adaptive) and iOS (AppIcon set)
- [x] Roborazzi screenshot of a "component gallery" composable ≈ `16-components.png`
**Done when:** gallery screenshot matches the design PNG side-by-side (reviewed by product owner).

## M2 — Game engine (TDD, core:domain)
- [x] `SeededRandom` (SplitMix64) + tests for cross-platform stability (fixed golden sequence)
- [x] Domain models: Level, Category, Card, LetterRule, Wheel, Slot, SlotState, GameMode, GameConfig, Joker…
- [x] `WheelGenerator` (incl. review wheel, skipped letters)
- [x] `KeyboardGenerator` (key count, distractors, determinism)
- [x] `GameEngine.reduce` for all events in `GAME_RULES.md` §12; scoring §6; jokers §7; modes §5
- [x] `MatchState` + duel turn rules §8 (hot-seat)
- [x] `Srs` (Leitner) §10; `LevelTest` staircase §9; stats calculators §11
- [x] Golden test: seed X + event log Y ⇒ exact final state snapshot (serialized)
**Done when:** ≥ 90% line coverage on engine package; every rule has a named test.
- [x] Met: engine package (`core.domain.game`) 99.5% line coverage (one-off JaCoCo run; no coverage tool in the
  build yet).

## M3 — Content & data
- [x] `tools:content-compiler`: parse CSVs, validate (`CONTENT.md` §3), write `content.db`, print report
- [x] A1 content set: 787 cards (target 850; gap documented in `docs/content-review/A1-batch-9.md` and `M3-owner-decisions.md`); other levels 26-card smoke sets (dev data; full sets in "Content completion")
- [x] SQLDelight `content.db` (read-only, copied from resources on first run/version bump) + `user.db` with migrations
- [x] Repositories (`ARCHITECTURE.md` §6) + DataStore settings
- [x] Repository tests with in-memory driver
**Done when:** app reads a wheel from the bundled DB on both platforms.

## M4 — Core loop UI
- [x] Splash (`14-splash`) with motion spec
- [x] Home (`02-home`), Level select (`03-level-select`)
- [x] Game screen (`04-game`) wired to engine: wheel, timer, clue, slots, keys, backspace, pass, score
- [x] Joker sheet (`05-joker-sheet`) + jokers inventory
- [x] Daily joker gift + 7-day streak bonus, cap 5 per type (owner decision, `GAME_RULES.md` §7; notice = design debt)
- [x] Pause dialog (design debt; built from `16-components`, needs design)
- [x] Result (`06-result`) incl. "Tekrar edilecekler" → SRS
- [x] Motion catalogue #1–#8, haptics & sounds (`motion.md`)
- [x] Platform: Speaker (TTS), Haptics, SoundPlayer
**Done when:** a full A1 classic game is playable start→result on both platforms, screenshots match designs.

## M5 — Learning & progress
- [x] Categories (`07-categories`) + category wheels
- [x] Notebook (`08-notebook`): tabs, search, rows, review wheel, word detail sheet (design debt)
- [x] Stats (`09-stats`): numbers, weekly chart, level bars, hardest letters, empty/error states
- [x] Practice & Hardcore modes; empty/error states (retry / back via `EmptyState` with action, design debt)
- [x] Settings (`11-settings`) shell: sound, haptics and speak-on-correct switches work (DataStore, read by the feedback
  services); every other row and the Pro card show a "YAKINDA" chip until M7
**Done when:** SRS loop works across days (test with fake clock).

## M6 — Daily, sharing, onboarding
- [x] Daily wheel (seed per date+level, one scored attempt, already-played state)
- [x] Streak logic + home badge
- [x] Share card (`12-share-card`) rendered to image + system share sheet (Android FileProvider; iOS sheet unverified until Mac/TestFlight). The footer link and share text use `AppLinks.landing(turkish)` (site root for an English UI, `/tr/` for Turkish).
- [x] Onboarding 3 steps (`01-onboarding` + design debt), level test, level-test result (intro, test HUD and result are DESIGN-DEBT, see screen-map)
**Done when:** two devices get the identical daily wheel for the same date and level.

## M7 — Monetisation, settings, exam packs, telemetry
- [x] Settings (`11-settings`) remaining options functional (classic time, goal, languages, accent, clue language display, review reminders); daily reminder (local one-shot notifications, ADR 0021) with notification permission pre-prompt (sheet + pre-prompt are design debt)
- [x] v1.0 is free, no ads, no Pro: `FeatureFlags.proEnabled` (on in debug, off in release; bound per platform in
  `PlatformModule`) hides the Settings Pro card and the Pro exam packs, so no "YAKINDA"/"Soon" shows in release
  (App Store 2.1). Store listings carry no ads/Pro/subscription text. Enabling Pro later: bind `proEnabled = true`
  together with RevenueCat/AdMob and restore the listing text from git history
- [ ] RevenueCat: Pro entitlement, paywall (design debt), restore purchases, Pro card + footer restore link → do the Play Console re-check below before releasing
- [x] Word in the reminder: daily/review reminders of the next 7 days teach one distinct word ("kitchen — mutfak"; due notebook words first, else answered words; seeded, re-planned on open/boot); switch "Hatırlatmada kelime göster" (default on) in the reminder sheet; local only, no store declaration change
- [ ] Play Console re-check (owner reminder): when AdMob, Firebase, RevenueCat/Pro or login/online rooms are added to a build,
  update before that release goes to production: **Ads** (Yes), **Advertising ID** (Yes + `AD_ID` in merged manifest),
  **Data safety** (draft: `docs/store/data-safety-google.md`), **Login credentials** (test account / Pro access path),
  **Target audience / content rating** (user interaction), privacy policy (SDKs, account data, deletion link),
  Apple App Privacy + ATT (`docs/store/app-privacy-apple.md`). Notifications: POST_NOTIFICATIONS (runtime, Android 13+) +
  RECEIVE_BOOT_COMPLETED for local reminders; no exact alarms; data safety unchanged (local only).
  **Firebase is in the build since M7 (ADR 0023)**: before the next public release update Play Data safety per
  `data-safety-google.md` §0 (app interactions, crash logs, diagnostics, device or other IDs, approximate location;
  collected, not shared, analytics) with Advertising ID still **No** (AD_ID removed from the manifest until AdMob), and
  Apple App Privacy per `app-privacy-apple.md` §0 (not linked, no tracking, no ATT). The consoles still show the
  SDK-free answers.
  Store listing: the test-track text omits Pro/ads/analytics paragraphs (`docs/store/listing-*.md`); restore them when those ship.
- [ ] AdMob rewarded (+1 joker) with UMP consent (13+, G/PG); no interstitials in v1; iOS: no ATT prompt, SKAdNetwork IDs
  in `Info.plist` (`PRODUCT.md` Monetisation rules)
- [ ] Pro limits: free = 1 review wheel per day, Pro unlimited; Pro +3 jokers daily; yearly 7-day trial with a
  reminder 2 days before it ends
- [x] Exam packs (`10-exam-packs`): compiler pipeline on in-repo `content/exam-packs/` (metadata, per-pack coverage,
  level window), pack wheel (Classic rules), screen, Pro gate behind `EntitlementRepository` (never Pro in release,
  unlocked in debug). The screen lists free packs only (LGS); Pro packs (YDS) are no longer listed and the upcoming
  exams (YDS / YÖKDİL, YKS-DİL, TOEFL, IELTS) are static locked "Yakında" rows (`ComingSoonExams`, needs design);
  purchase/paywall and the YDS free preview letters come with the RevenueCat item above
- [x] Firebase Analytics + Crashlytics behind interfaces; event list in `docs/ANALYTICS.md` (ADR 0023; iOS verified by
  macOS CI only; console declarations pending, see the re-check item)
**Done when:** sandbox purchase unlocks Pro on both platforms; ads only where allowed.

Postponed by owner until the payment/tax situation is clear (Nov 2026): RevenueCat, Play Console re-check, AdMob, Pro limits, Global languages.

## M8 — Same-device duel, polish, release
- [x] Hot-seat duel: setup, handover card, per-player clocks, duel result (name dialog: needs design)
- [x] Duel result: per-player answer review from each player card; headline kept clear of the circle (1.0.12;
  needs design: card chevron + review screen)
- [x] Accessibility pass (TalkBack/VoiceOver labels, font scale caps, contrast, reduced motion)
- [x] Small-screen & tablet layout rules (`screen-map.md`)
- [x] Rating prompt (Play In-App Review, StoreKit), About/licenses
- [ ] Word-list attributions: pending owner confirmation, see docs/store/ATTRIBUTION-TODO.md
- [ ] Performance: cold start < 1.5 s mid-range Android; 60 fps game screen (open: CI emulator only, splash first frame 0.94 s / 1.52 s median, time to Home 3.9 s incl. ≈ 1.2 s splash; needs a phone and a Mac measurement)
  - Landed so far: perf tour, T1–T4 (see `docs/PERF.md`); iOS numbers pending a Mac measurement.
  - CI emulator measurement (ADR 0025): `:benchmark` startup benchmark + generated baseline profile, `perf.yml`;
    the phone target still needs a mid-range device.
- [x] Store listing TR/EN, screenshots, privacy policy, data safety / privacy nutrition labels
- [x] Release: Play internal testing + TestFlight
**Done when:** v1.0 submitted.

## Shipped since 1.0.0
- 1.0.5–1.0.12: Firebase analytics behind consent, same-device duel with 3/5/7 min clocks, word reminders, smart word
  selection, rating prompt, iOS links hotfix, clue standard + A1 clue rewrite, duel answer review, category letter
  fill (A1/A2), perf benchmark.
- 1.0.13: live in Google Play and the App Store (approved): pinned primary actions (onboarding, result, level test),
  Turkish legal links and share link, locked "coming soon" exam rows, A2/B1 content moves.

## Redesign candidate: video flow (branch `redesign/video-flow`, ADR 0027; not on `main`)
- [x] Phase 1: motion infrastructure (tokens, tiers, frame monitor, morph overlay)
- [x] Phase 2: Home, "Çarkını seç", mode / time dialog, invite (no new transitions)
- [x] Phase 3: card flip, letter morph, board entrance, #17, warm-up, benchmarks (`docs/PERF.md` § Video flow)
- [x] Phase 4 (no device needed): redrawn art + invite icon with a contact sheet, restart / double-tap / recreation
  tests, a fix for the morph's first letter, engine investigation of thin categories (report only), 1.1.0 checklist
  and DRAFT store texts (`docs/release-1.1.0-checklist.md`, `docs/store/listing-*.md`)
- [ ] Owner: real-device check (iPhone + older Android), design sign-off (art sheet, invite icon), thin-category rule
  (`video-flow-notes.md` §10), merge decision vs Home v2
**Done when:** the owner picks this flow and it passes the device matrix; then it is merged to `main` and shipped as
1.1.0 along `docs/release-1.1.0-checklist.md`.

## Content completion (after M8, before/within v1.0.x)
- [x] Full A2 set (878 cards, `docs/content-review/A2-*.md`; Q thin at 16)
- [x] Full B1 set (849 cards, `docs/content-review/B1-*.md`; Q, Y thin at true B1)
- [x] Full B2 set (729 cards, `docs/content-review/B2-*.md`; Q, X, Y, J thin at true B2)
- [x] Full C1 set (664 cards, `docs/content-review/C1-*.md`; W, U, V, Z, X thin at true C1)
- [x] Full NAT set (622 cards, `docs/content-review/NAT-*.md`; native-level words, Q/X/Y/Z/K mostly CONTAINS)
- [x] A1 gap: 787 of the 850 target — owner decision: accepted, A1 stays at the current count
- [x] **Release checklist:** no level ships with only a smoke set — satisfied, all levels have full sets

## Store metadata before 1.2 (no new build)
Owner decision 2026-12-09: no store build until 1.2 is complete; 1.1.5 stays live, the next build is checked on
TestFlight and goes live as 1.2. Changes that need no build are done in the consoles now:
- [ ] Google Play: TR + EN title, short and full description from `docs/store/aso-1.1.6.md` (Play listings change
  without a release)
- [ ] App Store: promotional text TR + EN from `docs/store/aso-1.1.6.md` (editable without a version)
- [ ] Apple age-rating questionnaire in App Store Connect (due 2027-01-15; blocks every later submission if missed)
- App Store name, subtitle and keywords change only with a version: they go with 1.2, using the 1.2 texts

## 1.2 Global: English clues (ADR 0029)
Plan: `docs/plans/GLOBAL-PLAN-tr.md` (rev 3). Notation "A→B" = clue language → answer language. Target: EN→EN in
the stores by end of March 2027.

### Phase 1 — decision and docs (Tiny)
- [x] ADR 0029, this milestone, `CONTENT.md` clue standard (EN), `ANALYTICS.md` `clue_lang` (planned), design
  (`docs/design/clue-language-notes.md`, screens 25, 25b, 26, 26b)

### Phase 2 — remove Turkish hardcodes from code (Risky: plan + `code-reviewer`; engine unchanged)
Rule: no "is Turkish" checks; `en` is on in debug builds, hidden in release behind a build-time flag until content
passes coverage. Plan and batches (2A content pipeline, 2B data/domain, 2C UI): `docs/plans/PHASE2-PLAN.md`.
- [x] 2.1 Compiler reads `content/clues/<lang>/<level>/*.csv`; per-language coverage, length, leak, blocklist —
  build fails if a shipping language misses a card; TR output stays bit-identical
- [x] 2.2 English family/stem leak check (-s, -es, -ed, -ing, -er, -ly, -ness, -tion, compounds, phrasal parts) —
  fixtures: "teach" in the clue of "teacher" fails
- [x] 2.3 `ClueLanguage.EN`, language read from settings; no silent TR fallback in release — repository tests: EN
  card comes with EN clue; missing language errors in release
- [x] 2.4 `exampleTranslation` nullable/empty; translation line conditional in game and notebook — Roborazzi: no
  translation line in EN mode (model done in 2B; UI in 2C)
- [x] 2.5 Category names and notebook pick by language instead of `Locale == "tr"`; per-language search folding —
  TR search (i/ı) unchanged, EN search correct
- [x] 2.6 Reminder notification text in the clue language — unit test
- [x] 2.7 Exam packs and "coming soon" rows filtered by clue language — LGS visible in TR, hidden in EN
- [x] 2.8 Level test runs in the clue language — tests
- [x] 2.9 Settings picker + onboarding default (relevant languages) — 1:1 with screens 25–26b
- [x] 2.10 Analytics `clue_lang` (`ANALYTICS.md`) — event tests
- [x] 2.12 `LanguageNames` table (codes + endonyms; names in the UI language are string resources, 2C); available clue
  languages read from content — a new language's content files list it with no code change (test)
- [ ] 2.13 `clue_languages` metadata on exam packs drives filtering; no "is Turkish" check left — grep test + pack
  visibility tests (compiler + `content.db` done in 2A, app filtering in 2C)
- [x] 2.14 Sample card `a1-kitchen` part of every clue language's coverage check (preview reads it) — build fails if
  missing
- [x] 2.15 Determinism proof — engine golden snapshots unchanged, `jvmTest` green
- [ ] 2.16 Category and exam-pack names/descriptions move to a per-language table (`category_name(category_id, lang,
  name)`), `name_tr`/`name_en` columns removed — no code change for a new language; TR/EN screenshots unchanged
  (schema, compiler and `core:data` bridge done in 2A; domain and screens in 2C)
- [x] 2.17 Existing users: no stored `clueLanguage` after the update ⇒ TR, onboarding not shown again — migration
  test: old settings file → TR, new install → device-language rule
- [x] 2.18 `tools/content-qa` scripts (clue_scan, level_audit) take a language parameter; Turkish-only checks run only
  for `tr` — current TR reports identical

### Phase 3 — English content (~4,990 cards, parallel to Phase 2; `CONTENT.md` §2 "Clue standard (EN)")
- [x] Pilot: first 100 B1 cards pass the gates (blind solver ≥ 90 %, editor rejects ≤ 10 %, leaks 0, ≤ 2 odd in the
  owner's 20-card sample); 50-card golden set fixed. Steps, prompts, models: `docs/plans/PHASE3-PILOT-KIT.md`.
  All gates PASS (G1 100/100, G2 0/100, G4 1/20); report `docs/content-review/EN-B1-pilot.md`
- [x] Core defining-word list `content/defining-core-en.txt` (own list, curator-reviewed; read by `en_pilot.py check`)
  before the B1 batches. Smaller than the ~500 planned: the A1/A2 answer lists already hold most core words
- [ ] One cross-family check (agy/Gemini) of the 50-card golden set before mass production
- [x] Follow-up: US usage in `example_en` (list in `docs/content-review/EN-B1-pilot.md` "Follow-ups")
- [x] B1 (1,050 cards, `docs/content-review/en/PROGRESS.md`) · [x] A2 (940 cards) · [x] B2 (875 cards) · [x] A1 (865 cards) · [x] C1 (692 cards) · [x] NAT (611 cards) (this order; batches of ~100, full QA pipeline)
- [ ] Playtest every level in EN mode on a debug build: long-clue wrapping, 320×568 and 200 % font (Roborazzi)

### Phase 4 — global UX and store (Normal)
- [x] Separate review pass over the English UI strings (naturalness, tone); invite and notebook search name the clue
  language (`CourseClueLanguage`)
- [x] Onboarding: level test with EN clues for EN users (end-to-end Roborazzi check `EnglishCourse*`, {tr, en})
- [x] EN store listing without "Turkish clues", with "English definitions" and "American spelling"
  (`docs/store/listing-1.2-en.md`); new screenshots in EN mode (`docs/store/graphics-1.2/`)
- [ ] ASO keywords (vocabulary, word game, spelling, ESL, English practice, alphabet quiz, word wheel):
  `docs/research/ASO.md` extended
- [x] ~~Optional: neutralise the 162 examples with Turkish names/places~~ won't do (owner decision 2026-12-11: names and places are allowed; brands, politics and real famous people are not)

### Phase 5 — beta
- [x] 1.2.0 release candidate: `e6bbd0ae` (EN clues shipping, contentVersion 46; CI green; code-reviewer APPROVE).
  Notes `docs/store/release-notes-1.2.0.md`, owner checklist `docs/release/1.2-test-checklist.md`; waiting for "GO RELEASE"
- [x] 1.2.1 released (tag `v1.2.1`, versionCode 10201): 1.2.0 + the 1.2.1 streak/clue review; notes
  `docs/store/release-notes-1.2.1.md`
- [ ] Store listing 1.2 (`docs/store/conversion-1.2.md`): default store language English on both stores; new names
  ("Lexi: English Vocabulary Game" / "Lexi: İngilizce Kelime Oyunu"), texts, screenshots and videos (store-graphics run
  with commit); then the Play icon experiment and the day-14/day-30 conversion check
- [ ] TestFlight external + Play closed test (non-Turkish volunteers, ESL communities)
- [ ] Firebase (`clue_lang = en`): wheel completion, accuracy vs TR, D1/D7 retention, level-test placement vs TR
  (ADR 0029, level-test calibration)
- [ ] Evaluate an in-app "report this clue" (needs design + ADR)
- [ ] Release readiness (one big update from 1.1.5): upgrade test from the store 1.1.5 build on a real iPhone and
  Android (progress, notebook, saved game, clue language = tr, no onboarding); TestFlight internal + Play internal
  build every 2–3 weeks during Phases 3–5; Play staged rollout and App Store phased release; a critical 1.1.5 bug is
  hot-fixed from tag `v1.1.5` (never from main)
- [ ] Ship before April 2027 or move to Xcode 27 first (App Store SDK requirement)
**Done when:** EN→EN passes coverage in all six levels, the beta gates hold and 1.2 ships with the flag on.

### 1.2.1 — streak and clue review (2026-12)
- [x] Streak reminder copy matches the rule: "complete a wheel" (a time-up doesn't count); `notif_streak_3` says "today"
  (it fires on the bonus day, it said "tomorrow"); EN combo badge "×N COMBO" / "best combo" (COPY.md, 2026-10 decision)
- [x] `game_finish` sends `end` (all_answered, time_up, …): the completed-wheel share behind the day streak, daily goal
  and streak jokers
- [x] Home's exam tile follows a clue language changed in Settings; reminder meanings cut after a whole word at 60
- [x] Home "N tekrar" and the review reminder count also count due exam-pack-only cards (LGS, 851 cards, no English
  clue) that the notebook and review wheel hide in English mode: count only cards with a clue in the clue language
- [ ] Owner decision with day-14 `end` data: does a day need a completed wheel (all 26 letters answered), or does a
  finished timed wheel count too? A 180 s Daily of mixed levels is rarely completed
- [ ] Owner decision: show the current day streak somewhere (Home has none by design, Stats shows only the longest;
  reminders, share card and the joker bonus already use it); needs design
- [ ] Release AAB with native debug symbols (`ndk.debugSymbolLevel = "SYMBOL_TABLE"`, NDK in the release job): Play warns
  that 10201 has native code (SQLite, Firebase) without symbols, so native crashes/ANRs are unsymbolicated
- [ ] Day-14 store check (around 2026-12-31): Play growth overview + store listing (90 days: impressions, visitors,
  conversion, Explore vs search, countries), App Store Connect analytics (impressions, page views, downloads by source
  and territory); baseline before 1.2.1: Play 1,760 impressions, 53 visitors, 19 installs (36 %), 10 of 20
  acquisitions from Explore, 7-day retention 1 device

## New clue languages (X→EN, after 1.2, ADR 0029)
- [ ] UI + store localisation first for the top 2–3 markets by launch data, clue language after (same QA pipeline)
- [ ] Each language: `content/clues/<lang>/`, coverage in every shipped level; RTL (AR, FA, HE) needs a layout pass

## New target languages (EN→FR, FR→FR, …; own ADR, after EN→EN is proven)
- [ ] Same app, course model; alphabet, keyboard, letter rules, normalisation, TTS, word lists; prefixed card ids

## Later — Online rooms (`MULTIPLAYER.md`)
Design online screens → Supabase project & RLS → anonymous auth + nickname → `SupabaseRealtimeTransport` →
rooms (create/join/lobby) → online Duel → Race (+ level handicap) → reconnect → load test with 8 clients.

## Later — Social (teams, async challenges, achievements, cloud backup)
Teams, async challenge links, achievements, cloud backup.
