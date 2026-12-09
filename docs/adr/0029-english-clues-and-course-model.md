# ADR 0029: English clues and the course model

- Status: Accepted
- Date: 2026-12-09

## Context
ADR 0022 planned new clue languages (X→English) first and English→English for B1+ later. Since the TR launch, 18 % of
App Store downloads come from abroad without any promotion. The engine, data model and UI are not tied to Turkish;
the dependency sits in content (`clue_tr`, `example_tr`) and a few code spots (ADR 0022 list). One English clue set
opens every foreign market at once and also gives Turkish players an advanced mode. Plan and owner decisions:
`docs/plans/GLOBAL-PLAN-tr.md` (rev 3, K1–K8, §11). Notation: "A→B" = clue language → target (answer) language.

## Decision
**Course model.** A course is *(target language, clue language)*. Today the only target is English; TR→EN and EN→EN
are both ordinary courses. No language is special: "is Turkish" checks in code are forbidden. Country-specific
content (LGS, the YDS/YÖKDİL/YKS-DİL "coming soon" rows) is filtered by its own `clue_languages` metadata; TOEFL and
IELTS show in every clue language. UI language and clue language are independent.

**Clue language choice.** Onboarding shows only the *relevant* languages as cards: the device language (if it is an
available clue language for the target) and the target language itself; duplicates collapse. Every other language is
in the full list ("Choose another clue language", Settings sheet). Available clue languages come from content
coverage: a language is listed once it passes the coverage check for every shipped level. The preview text is the
clue of card `a1-kitchen` in that language, read from `content.db`. Design: `docs/design/clue-language-notes.md`,
screens 25, 25b, 26, 26b.

**Order** (amends ADR 0022):
1. EN→EN for all six levels (A1 included; marketing targets A2+).
2. New clue languages (X→EN), order from launch data (ADR 0022 candidates ES, PT-BR, DE, ID; RTL later). UI and
   store localisation is decoupled from clue languages and may ship first for a market (plan §11 B1).
3. New target languages (e.g. EN→FR, FR→FR) later, in the same app with the same course model; own ADR first, and
   not before EN→EN has proven itself.

**Content.** Original definitions only: no text from Oxford, Cambridge, Merriam-Webster, Collins or Longman, and no
Wiktionary (CC BY-SA) or WordNet. The drafter sees `clue_tr` only to pin the card's sense (e.g. which "bank"); this is
not translation and is a documented exception to the "not from the Turkish clue" rule in `CONTENT.md` §1.
Defining-vocabulary rule: A1–A2 clues use only A1 words, B1–B2 words below the card's level, C1–NAT words up to B2.
US spelling and usage, consistent with the answers (K8); the store and FAQ say "American spelling", alternative
spellings (COLOUR) are not accepted in this release.

**QA pipeline** (no budget for human reviewers): automated checks (length, family/stem leak, defining vocabulary,
duplicates, adversarial solver) → independent editor pass → blind solver that never saw the draft or answer,
preferably a different model family → referee for disagreements, rationale logged in `docs/content-review/EN-*.md`.
A batch is rewritten when the blind solver fails on more than 10 % of its cards. Pilot gate (first 100 B1 cards):
blind solver correct ≥ 90 %, editor rejects ≤ 10 %, leaks 0, ≤ 2 "odd" cards in the owner's 20-card sample; no
series production before the pilot passes. A fixed 50-card golden set is re-run whenever the rules change.

**Other rules.**
- Card ids: ids without a prefix target English; a future target language prefixes its ids (`fr:`), so user data
  keyed by card id never needs a migration (plan §11 B6).
- Existing users: when `clueLanguage` is not stored after the update, TR is set and onboarding is not shown again
  (§11 B8). New installs pick per the relevant-language rule.
- Changing the clue language applies from the next wheel; a saved game keeps the language it started with.
- Release gating: a build-time feature flag (no Remote Config); the picker is on in debug builds and stays hidden in
  release until the language passes coverage. Release builds never fall back silently to TR.
- Level test: in the beta, compare the EN-mode placement distribution with TR; if it differs a lot, tune EN thresholds
  in `GameConfig` (engine unchanged) (§11 B5).
- Monetisation comes later, by an update, and only adds value (new packs, extras); nothing free today gets locked (K6).

## Consequences
- Phase 2 removes the Turkish hardcodes (ADR 0022 list plus category/pack names moved to a per-language table) with
  no engine change; engine golden snapshots must stay identical.
- Most of the cost is content (~4,990 English clues through a 3–4 pass pipeline); `content.db` grows ~250 KB.
- No new SDK: Play Data safety and App Privacy stay unchanged; `clue_lang` analytics is an enum, no new data type.
- AI review does not fully replace native speakers; per-card wrong/pass rates after launch drive rewrites.
- Store listing (EN) must be rewritten and its screenshots retaken in EN mode when EN→EN ships.

## Addendum (2026-12-09, Phase 2B owner decisions)
- A stored clue language this build does not offer is a typed error (`ClueLanguageUnavailableException`), never a TR
  fallback. The app shows the clue-language sheet (screen 26) over Home with one extra note line, not the onboarding;
  closed without a choice, it stores the relevant-language pick (`resolveClueLanguage`: device language if available,
  else the target language, else the first available).
- `LanguageNames` holds codes and endonyms only; names in the UI language are string resources
  (`language_name_<code>`), and a code without one shows its endonym.
- No "coming soon" languages anywhere; lists show available languages only.
- `clue_lang` analytics values are language codes only.
- A saved game stores the clue language it started with; snapshots from before 1.2 restore with Turkish clues.
