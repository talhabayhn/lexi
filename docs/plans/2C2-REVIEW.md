# 2C-2 review: clue language picker

Scope: `git diff e3b6500..origin/main` (tip `5806984f`, 10 commits). Source, tests, strings and docs reviewed; PNGs skipped.
Gradle was not run; `NoTurkishChecksTest` was checked statically against every added production line.
CI at review time: author-check, screenshots and release-android green; ios still running.

**Verdict: APPROVE WITH CHANGES.** Blocker 0 · High 0 · Medium 2 · Low 3 · Nit 4.
M1 should be fixed (with a regression test) before the 2C-2 batch is called a release candidate; M2 is a small follow-up.

## Findings

### M1 · Medium: the level-test completion path can finish onboarding with no clue language stored

**Fixed:** shared domain step `EnsureClueLanguageStored` runs before `setOnboardingCompleted(true)` on both finish paths and aborts the finish on failure (commit "2C-2 M1").
`feature/onboarding/src/commonMain/kotlin/dev/talhabayhan/lexi/feature/onboarding/result/LevelTestResultViewModel.kt:80-87`
(and the comment in `OnboardingViewModel.storeClueLanguageInBackground`: "The finish stores it again…")

- **Problem:** Onboarding has a second completion path: LevelChoice → level test → result page calls `setOnboardingCompleted(true)` without storing the clue language first. On that path the only write is the fire-and-forget store when Step 1's Continue is tapped. If that write fails (it is caught and reported), or `clueLanguages.current()` fails in the `choicesUnread` branch (`return`), onboarding completes with nothing stored, and `SettingsRepositoryImpl.clueLanguageOf` then reads TR for good. The comment claims the finish stores it again, which is false on this path. The PHASE2-PLAN rule "always before `setOnboardingCompleted(true)`" only holds for `OnboardingViewModel.finish()`.
- **Failure scenario:** A German-device user keeps DE (or picks EN) on Step 1. The DataStore write on Continue fails (disk full, IO error). They take the level test and pick a level on the result page. Onboarding completes with no stored key and they get Turkish clues silently from then on.
- **Fix:** Before `setOnboardingCompleted(true)` in `LevelTestResultViewModel.finish`, call a small shared domain step (e.g. `EnsureClueLanguageStored`): store `clueLanguages.current()` if `settings.clueLanguage == null`, and abort the finish on failure like `OnboardingViewModel` does. Alternative: make Step 1's Continue await the write and stay on the step if it fails. Add a regression test for the level-test path using the existing "fails on reversed order" delegating repository, and correct the comment.

### M2 · Medium: system back does not close the new clue sheets

**Fixed:** system back closes the clue sheet first on onboarding, Home and Settings (`*BackHandling` composables, behaviour tests press back; commit "2C-2 M2").
`feature/onboarding/src/commonMain/kotlin/dev/talhabayhan/lexi/feature/onboarding/OnboardingRoute.kt:73-77` (also `feature/home/.../HomeRoute`)

- **Problem:** Nothing handles system back for the new clue sheets. The onboarding `NavigationBackHandler` is enabled only on `LevelTestIntro`. The project pattern is that back closes an open sheet first (`NotebookRoute.kt:53-58`, `CategoryPickerRoute.kt:87-91`).
- **Failure scenario:** On Step 1 the user opens "Choose another clue language" and presses system back. Onboarding is the root destination, so the activity finishes and the app closes instead of the sheet. Data survives (ScreenStopped stores it) but the UX is wrong. On Home, back with the unavailable-language sheet open sends the app to the background without `CloseClueSheet`.
- **Fix:** Add `NavigationBackHandler(isBackEnabled = clueStep is Picker && clueStep.sheetVisible) { onIntent(CloseClueSheet) }` in `OnboardingRoute`, and the same on Home for `unavailableClueLanguage != null`. Settings is optional. Add a behaviour test.

### L1 · Low: Home clue sheet has no enter/exit motion

**Fixed:** the Home sheet stays composed with the last offer and is shown one frame later, so it slides in and out (commit "2C-2 L1"; motion test in `HomeScreenBehaviourTest`).
`feature/home/src/commonMain/kotlin/dev/talhabayhan/lexi/feature/home/HomeScreen.kt:222-231`

- **Problem:** The sheet is composed with a constant `visible = true` and removed from composition when the offer is cleared. `AnimatedVisibility` skips the enter slide (visible on first composition) and there is no exit slide or fade. This breaks the bottom-sheet motion in `docs/design/motion.md`.
- **Fix:** Always compose the sheet with `visible = clueOffer != null`, keeping the last offer for the exit (e.g. `remember` the last non-null value), or use a `MutableTransitionState(false)` target.

### L2 · Low: ordering race and silent failures in Home's clue offer

**Fixed:** the titles are written before the offer (no overwrite after a single-language repair) and both swallowed failures go to `crashReporter` (commit "2C-2 L2"). The title race can't be reproduced under the nested-unconfined test dispatcher, so its test guards the end state only.
`feature/home/src/commonMain/kotlin/dev/talhabayhan/lexi/feature/home/HomeViewModel.kt` (`loadExamPackTitles` / `offerClueLanguage` / `storeClueLanguage`)

- **Ordering:** In the single-language branch, `storeClueLanguage(fallback)` launches a reload from inside `loadExamPackTitles`. The outer call then writes `examPackTitles = emptyList()`. If the store and reload finish without suspending (`Main.immediate` plus a non-suspending repository), the outer empty list overwrites the correct titles. With DataStore it works only because the write suspends.
- **Silent failures:** A failed `loadClueChoices()` in `offerClueLanguage` and a failed single-language store are swallowed with no `crashReporter` record and no retry. Every screen then keeps treating the unavailable language as a failed read until the next app start.
- **Fix:** Update titles before offering, or have the catch return early and let the reload own the titles, so `offerClueLanguage` does not race the outer update. Record both failures.

### L3 · Low: test coverage gaps

**Fixed:** the level test path test came with M1; `skip while the content is still being read…` covers `clueRead.join()` (commit "2C-2 L3").
`feature/onboarding/src/commonTest/.../OnboardingViewModelTest.kt`

- No test for the level-test completion path (see M1).
- No test for Skip while `clueStep == Loading`, which relies on `clueRead.join()`. It should assert that the language read afterwards is still stored before completion.

### N1 · Nit: invented layout thresholds in feature module

**Fixed:** thresholds recorded in `docs/design/clue-language-notes.md` and referenced from `ClueStepDefaults` (commit "2C-2 N1/N4").
`feature/onboarding/src/commonMain/kotlin/dev/talhabayhan/lexi/feature/onboarding/ClueLanguageStep.kt:44-59`

- `ClueStepDefaults` holds named raw `Dp` literals in a feature module. `IllustrationMinPageHeight = 680.dp` and `ILLUSTRATION_MAX_FONT_SCALE = 1.3f` are invented thresholds: the plan only says 320×568 hides the illustration, while 680dp also hides it on 360×640.
- **Fix:** Record the thresholds in `docs/design/clue-language-notes.md`, or move the geometry into designsystem tokens.

### N2 · Nit: two translated sentences concatenated in code

**Fixed:** one resource `clue_sheet_note_pack` (TR + EN) replaces the concatenation; behaviour test in `SettingsScreenBehaviourTest` (commit "2C-2 N2").
`core/designsystem/src/commonMain/kotlin/dev/talhabayhan/lexi/core/designsystem/component/ClueLanguagePicker.kt:316`

- The sheet note is built as `"$note ${packNote}"`. **Fix:** one resource with placeholders.

### N3 · Nit: literal "K" chip tied to the sample card

**Fixed:** the chip letter comes from the sample card (`ClueLanguageChoice.sampleLetter`, read by the loader); `SAMPLE_LETTER` documents the default (commit "2C-2 N3").
`ClueLanguagePicker.kt:120`

- **Fix:** Derive the letter from the sample card's answer, or document it next to `SAMPLE_CARD`.

### N4 · Nit: undocumented reliance on Home's repair

**Fixed:** the KDoc of `OnboardingViewModel` states the reliance on Home's repair (commit "2C-2 N1/N4").
`OnboardingViewModel` KDoc

- A single-language build whose only language is not TR leaves nothing stored during onboarding. The data layer then defaults to TR and Home's single-language path repairs it immediately. Acceptable, but the KDoc should say it relies on that repair.

## Focus items

| # | Item | Verdict |
|---|---|---|
| 1 | Clue language stored before `setOnboardingCompleted(true)` on every path | **Issue (M1).** `OnboardingViewModel.finish()` (Skip, PickLevel): `clueRead.join()` → `storeClueLanguage()` → level → completion, stops on failure: OK. Continue, Back and ScreenStopped store in the background: OK. Process death: selection is in `SavedStateHandle` and reapplied by `effective(stored)`: OK. Content read failure stores the rule's language via `?:` and keeps an existing value (5806984f, tested): OK. The level-test result path (`LevelTestResultViewModel.kt:86`) does not guarantee it. |
| 2 | Home sheet: no double write; close without a choice stores `resolveClueLanguage` once | **OK.** `storeClueLanguage` clears the offer synchronously before launching, so Choose then Close or a double Close writes once (test "a quick close after a pick…"). Close stores `offer.fallback` (= `resolveClueLanguage(null, …)`); a failed write restores the sheet. Side issues: L1, M2. |
| 3 | One clue language keeps legacy settings row and onboarding step 1 | **OK.** `offersChoice` (≥ 2) gates `SettingsScreen` (`if (clueChoices == null) ClueLanguageRow()`) and `ClueStepState.Legacy`; a failed read also falls back to legacy. Both tested; the only TR golden change is the accent label. |
| 4 | Existing user never sees onboarding again, reads tr | **OK.** Data layer unchanged: `clueLanguageOf` maps legacy `TR` or an absent key to TR when onboarding is completed (`SettingsRepositoryImpl.kt:148-151`). `OnboardingViewModel` init still routes Home when completed. The Home sheet appears only when the stored language is unavailable. |
| 5 | NoTurkishChecksTest green | **OK (static, not executed).** No added production line matches `==/!= "tr"`, `isTurkish` or `Locale.current.language`; `ClueLanguage.TR` / `"tr"` appear only in tests and `@Preview` samples. |
| 6 | No hardcoded strings; tokens only; values/values-tr match; no `\'` | **OK with nits (N1-N3).** All new keys exist in both locales (designsystem 9, onboarding 6, settings 1 new + 1 renamed). TR `onboarding_clue_body_single`/`_choice` are identical as specified in `docs/design/clue-language-notes.md:96`. No `\'` escapes. Colours/typography from `LexiTheme` (four new typography tokens); feature dp values in named defaults. |
| — | Races, scoping, restoration, MVI, module boundaries | Scoping is `viewModelScope` throughout, `CancellationException` rethrown. MVI respected (intents guard on state, invalid languages ignored). Module boundaries hold (shared UI in `:core:designsystem`, pure-Kotlin domain use case wired in `:shared`, no feature imports `:core:data`). Open: M2, L2, L3. |
