# Phase 3 pilot kit — English clues, B1 pilot (ADR 0029)

Status: ready to run after Phase 2C lands (the pilot needs the picker only for the playtest in step 8; steps 0–7 can
start as soon as `en:"dev"` is in `meta.json`). Rules: `CONTENT.md` §2 "Clue standard (EN)". Plan context:
`GLOBAL-PLAN-tr.md` Faz 3 and §11 B3/B4.

## 1. What the pilot proves

The pipeline (draft → checks → editor → blind solver → referee) produces clues a non-Turkish learner can solve,
before we spend quota on ~4,900 more cards. If a gate fails, the rules or prompts change and the pilot runs again;
no mass production before it passes.

**Scope:** 100 B1 cards + `a1-kitchen` (the picker preview; without it the EN option never appears) + 15 stress
cards outside B1 (5 A1, 5 C1, 5 NAT idioms/phrasal verbs) for an early read on the hardest levels = **116 clues**.

## 2. Gates (all must pass)

| # | Gate | Measured on | Threshold |
|---|---|---|---|
| G1 | Blind solver top-1 correct | round 1, the 100 B1 cards after editor fixes | ≥ 90 |
| G2 | Editor rejects (not "fix", only "reject") | first editor pass, 100 B1 cards | ≤ 10 |
| G3 | Leaks (answer, family, phrasal parts) | final clues, all 116 | 0 |
| G4 | Owner sample: cards marked "odd" | 20 random final B1 cards | ≤ 2 |
| G5 | Compiler + `qa.py` | final content | green, 0 errors |
| G6 | Final solvability | final clues: solver-correct in round 1 or 2, or a referee exception | exceptions ≤ 3 |
| G7 | Duplicate clue within a level / unresolved defining-vocabulary flags | final clues | 0 / 0 |

The solver gets **no letter keys**, only clue + letter + rule + length (+ the letter's position for CONTAINS). The game
also shows the shuffled answer letters, so the solver test is stricter than play: 90 % here means more in the game.

## 3. Roles, sessions, models

Every role runs in its **own fresh session** (new terminal, or `/clear`). A role never sees the output of a later
role, and the solver never sees the repo.

| Step | Role | Tool / model | Sees | Writes |
|---|---|---|---|---|
| 0 | Tooling + `en:"dev"` | Claude Code, **Sonnet 5.5 high** | repo | `tools/content-qa/en_pilot.py` + tests, `meta.json` |
| 1 | Select + drafter input | (script, inside step 0's session or Sonnet medium) | repo | `selection.csv`, `drafter-input.csv` |
| 2 | Drafter | Claude Code, **Opus 5.5 high** | drafter input, rules | `content/clues/en/<L>/pilot.csv`, `drafter-notes.csv` |
| 3 | Auto checks + fix loop | same drafter session | check report | updated clues |
| 4 | Editor | new session, **Opus 5.5 medium** | rules, answer, sense, clue | `editor.csv`; script applies fixes |
| 5 | Blind solver, round 1 | **agy (Gemini)** in an empty folder outside the repo | `solver-input.csv` only | `solver-output.csv` |
| 6 | Score + referee | new session, **Opus 5.5 high** | everything | final clues, `EN-B1-pilot.md` |
| 7 | Blind solver, round 2 (changed cards only) | **agy (Gemini)**, fresh session, empty folder | new `solver-input.csv` | `solver-output-r2.csv` |
| 8 | Gates, owner sample, golden set, playtest, commit | **Sonnet 5.5 high** | repo | `gates.md`, `golden-set.csv`, ROADMAP tick |

Owner decision 2026-12-09: the blind solver runs in **Claude Code with Sonnet 5.5 medium**, started inside the
blind folder (never the repo), instead of agy. A different model than the drafter (Opus) keeps errors less
correlated, though less than another model family would (§11 B3); agy can still spot-check a later batch.
A guess that differs from the answer only by UK/US spelling (GREY/GRAY) counts as correct: in the game the keys
force the answer's spelling.

Why these models: drafting and refereeing decide quality (Opus high). The editor is a checklist judgement (Opus
medium). The solver is a different model family on purpose (§11 B3: its mistakes are less correlated with Claude's).
Tooling and the gate report are routine (Sonnet). Escalate one level after two failures, as usual.

After the pilot passes, test cost reduction once: draft a 30-card mini batch of A2 with **Sonnet 5.5 high**; if it
meets G1/G2 at the same rate, Sonnet drafts the remaining levels and Opus keeps editor + referee.

## 4. Files

Working folder: `docs/content-review/en/B1-pilot/` (committed, so any step can resume after an interruption).

| File | Columns | Written by |
|---|---|---|
| `selection.csv` | `id,level,answer,letter,rule,pos,category,why` | step 1 |
| `drafter-input.csv` | `id,level,answer,pos,letter,rule,example_en,clue_tr` | step 1 |
| `content/clues/en/B1/pilot.csv` (+ `A1/pilot.csv`, `C1/pilot.csv`, `NAT/pilot.csv`) | `id,clue,example_translation` (last one always empty for `en`) | step 2 |
| `drafter-notes.csv` | `id,flag,note` — flags: `SPELLING` (answer is UK spelling, e.g. ORGANISE), `SENSE` (example and `clue_tr` disagree), `HARD` (no fair clue under the vocabulary rule) | step 2 |
| `auto-checks.csv` | `id,check,severity,detail` | step 3 (script) |
| `editor.csv` | `id,verdict,suggested_clue,reason,note` — verdict `approve/fix/reject`; reason `SENSE/AMBIG/LEVEL/LEAK/POS/UNNATURAL/CULTURE/OTHER` | step 4 |
| `solver-input.csv` | `n,clue,letter,rule,position,length,words` (shuffled; `n` opaque, no ids: ids contain the answer; `words` = letters per word, e.g. `3+2+2+3+3` for NIP IT IN THE BUD, `6` for one word: the game draws the gaps) | script |
| `solver-key.csv` | `n,id,answer` (never copied to the solver folder) | script |
| `solver-output.csv` | `n,guess1,guess2,guess3,confidence,also_fits` | step 5 |
| `referee-queue.csv` | `id,reasons` | script |
| `docs/content-review/EN-B1-pilot.md` | referee table: `id · draft · final · decision · why` | step 6 |
| `gates.md` | G1–G7 values, owner sample table | step 8 |
| `docs/content-review/en/golden-set.csv` | `id,level,clue,kind` | step 8 |

`content/defining-core-en.txt`: core A1–A2 words that are not answers (`word<TAB>A1|A2  # note`), part of the
defining vocabulary (CONTENT.md §2). `docs/content-review/en/defining-exempt.txt`: `word  # reason` lines for one-off
words the referee allows outside it (e.g. "liquid" in a B1 clue when no simpler word works). Kept short; every line
is reviewed.

## 5. Tooling spec — `tools/content-qa/en_pilot.py` (step 0)

Stdlib Python, same style as `qa.py` / `qa_clues.py` (reuse `qa_clues.load`). Subcommands:

- `select --level B1 --n 100 --seed 1 --extra a1-kitchen --stress A1:5,C1:5,NAT:5` — deterministic. Every letter at
  least 3 times (where the level has them), CONTAINS ≈ its share (B1: 16 %), POS ≈ its share, categories
  round-robin, and at least 10 "hard" cards: answers that have a near-synonym on another card of the same level
  (shared `clue_tr` head word) or appear at more than one level. NAT stress cards: phrasal verbs/idioms first.
  Never `pack_only` cards. Writes `selection.csv` (`why` says which quota picked it) and `drafter-input.csv`.
- `check --lang en --ids selection.csv` — per clue: missing clue, length > 60, leak (answer, family: -s/-es/-ed/-ing/
  -er/-ly/-ness/-tion/-ment, compound parts, every phrasal/idiom part except function words), duplicate within a
  level, defining vocabulary (content words must be answers of a *lower* level, A1–A2 cards: A1 only; C1/NAT: up to
  B2; plus core words of `content/defining-core-en.txt`: A1 for every card, A2 from B1 up; simple inflection
  stripping; function-word list in `tools/content-qa/data/function_words_en.txt`; minus `defining-exempt.txt`), POS form (verb clue starts with "to "; noun clue does not start with "to "), US spelling
  (small UK→US list: -our, -ise, -yse, -tre, -ogue). Severity `error` for length/leak/duplicate/missing, `flag` for
  vocabulary/POS/spelling. Writes `auto-checks.csv`; exit 1 on any error.
- `apply-editor` — copies `suggested_clue` of every `fix` row into the clue CSV; lists `reject` rows for redraft.
- `solver-pack [--only ids.csv] --out <dir>` — writes `solver-input.csv` (shuffled with the seed) into `<dir>` and
  `solver-key.csv` into the pilot folder. `position` is the 1-based index of the letter for CONTAINS, empty for STARTS; `length` and `position` count letters
  only; `words` gives the letters per word (`3+2+2+3+3`), because the game shows the word gaps.
- `score --solver <file> [--round 2]` — normalises like `AnswerRules` (case, spaces, hyphens), computes G1, G2, G6,
  writes `referee-queue.csv` (= editor not approve, or guess1 wrong, or `also_fits` names a word other than a UK/US
  variant of the answer, or a `flag`), and appends the numbers to `gates.md`.
- `sample --n 20 --seed <today>` — random final B1 cards → markdown table `# · clue · letter · answer · odd?` in
  `gates.md` for the owner.
- `golden --seed <yyyymmdd> --polysemous id,…` — the §8 golden set → `docs/content-review/en/golden-set.csv`. "Changed"
  = editor `fix` rows + `referee-changed.csv`; polysemous cards are hand-picked (the tool cannot tell senses apart).

Unit tests in `tools/content-qa/test_en_pilot.py` (like `test_fill_blank_scan.py`): leak fixture "teach" in the clue of
TEACHER fails, "young" in YOUNGSTER fails, "give"/"up" in GIVE UP fail; selection is identical for the same seed;
`solver-input.csv` never contains an id or answer.

Also in step 0: `content/meta.json` gets `"en": "dev"`; check that the compiler stays green with partial EN
coverage (one warning per level is expected) and that `content.db` for TR is unchanged (`content_db_dump.py` diff).
Check, don't change: in a debug build with EN selected, does a B1 wheel build from the pilot cards only, or does it
throw because 950 B1 cards have no EN clue? Report the behaviour; if it throws, the playtest in step 8 uses a
category whose cards are all in the pilot, or we decide in a separate task.

## 6. Prompts

Each prompt starts in a fresh session. Paths are relative to the repo root.

### P3-0 — tooling (Claude Code · Sonnet 5.5 high · Effort tier: Normal)

```
Effort tier: Normal. Read CLAUDE.md, docs/CONTENT.md §2 "Clue standard (EN)", docs/plans/PHASE3-PILOT-KIT.md §4–§5,
tools/content-qa/qa.py and tools/content-qa/qa_clues.py.
Task: implement tools/content-qa/en_pilot.py exactly as PHASE3-PILOT-KIT.md §5 specifies (stdlib only), its unit tests
tools/content-qa/test_en_pilot.py, and tools/content-qa/data/function_words_en.txt (articles, pronouns, prepositions,
conjunctions, auxiliaries, determiners, numbers one–ten; no content words). Add "en": "dev" to content/meta.json.
Then run: select (B1, 100, seed 1, extra a1-kitchen, stress A1:5,C1:5,NAT:5) into docs/content-review/en/B1-pilot/.
Verify: python3 -m unittest tools/content-qa/test_en_pilot.py green; ./gradlew :tools:content-compiler:run green with
only per-level EN coverage warnings; TR rows in content.db identical (content_db_dump.py before/after diff empty).
Answer in your report: in a debug build with EN chosen, does a B1 wheel build with partial coverage or throw? (read
the repository code; do not change it).
Commit (Conventional Commits, no AI attribution): "feat(content-qa): add EN pilot tooling" and
"chore(content): mark en as dev clue language". No Kotlin changes, so ktlint/allTests are not needed: the unit tests
and the compiler check above are enough. Push; do not wait for CI; report and stop.
Report in Turkish, max 8 lines: selection summary (letters, CONTAINS share, POS share, hard cards), the wheel answer.
```

### P3-2 — drafter (Claude Code · Opus 5.5 high · fresh session)

```
You are the drafter of English clues for Lexi (English word game; the player reads a clue and types the English
word that starts with / contains a given letter). Read docs/CONTENT.md §2 "Clue standard (EN)" and
docs/plans/PHASE3-PILOT-KIT.md §7 (drafter guide with examples). Input: docs/content-review/en/B1-pilot/drafter-input.csv.
For every row write one clue into content/clues/en/<level>/pilot.csv (columns id,clue,example_translation; leave
example_translation empty). The sense is fixed by example_en; clue_tr only disambiguates the sense. Never translate
clue_tr, never copy or paraphrase a published dictionary (Oxford, Cambridge, Merriam-Webster, Collins, Longman,
Wiktionary, WordNet); write your own words.
Before writing each clue, ask: (1) which other English words fit this clue with the same first letter (or containing
the letter) and the same length? If any, sharpen the clue. (2) Does any word of the clue share a stem with the answer?
(3) Are all content words easier than the card's level?
Write docs/content-review/en/B1-pilot/drafter-notes.csv for SPELLING / SENSE / HARD cases (do not change answers or
card files).
Then run: python3 tools/content-qa/en_pilot.py check --lang en --ids docs/content-review/en/B1-pilot/selection.csv
Fix every error and every flag you can; rerun until exit 0. Leave a flag only if the note says why.
Commit "content: draft English clues for the B1 pilot" (no AI attribution) and push. Do not wait for CI.
Report in Turkish, max 8 lines: counts, remaining flags, notes by type.
```

### P3-4 — editor (Claude Code · Opus 5.5 medium · fresh session; do not reuse the drafter session)

```
You are an independent editor. You did not write these clues; judge them strictly. Read docs/CONTENT.md §2 "Clue
standard (EN)" and docs/plans/PHASE3-PILOT-KIT.md §7. For every id in docs/content-review/en/B1-pilot/selection.csv
read: answer, pos, letter, rule, example_en (the sense), clue_tr (sense hint only), and the clue in
content/clues/en/<level>/pilot.csv.
Verdict per card in docs/content-review/en/B1-pilot/editor.csv (id,verdict,suggested_clue,reason,note):
- approve: right sense, natural US English, level-appropriate words, no leak, only this answer fits letter + length.
- fix: small problem; give a full replacement clue that obeys every rule (≤ 60 chars).
- reject: wrong sense, unfixable ambiguity or level problem; explain in note.
reason ∈ SENSE, AMBIG, LEVEL, LEAK, POS, UNNATURAL, CULTURE, OTHER. Expect to fix or reject some; approving everything
is a failed review. Do not look at git history or drafter notes before you finish your verdicts.
Then: python3 tools/content-qa/en_pilot.py apply-editor, then check (must exit 0; fix your own suggestions if not).
Rejected cards: write a new clue yourself, marked in note "editor-redraft".
Commit "content: editor pass on the English B1 pilot" and push (no AI attribution). Do not wait for CI.
Then run: python3 tools/content-qa/en_pilot.py solver-pack --out ~/lexi-blind
Report in Turkish, max 8 lines: approve/fix/reject counts, top reasons.
```

### P3-5 — blind solver (agy · Gemini · round 1)

Owner: `mkdir -p ~/lexi-blind && cd ~/lexi-blind` (it only holds `solver-input.csv`), open agy **in that folder**,
not in the repo.

```
Work only in this folder. Do not open, search or list any other folder on this computer, and do not use the web.
Do not run git. solver-input.csv has rows n,clue,letter,rule,position,length,words.
It is a word game: find the English word that the clue defines. rule STARTS: the word starts with letter.
rule CONTAINS: the word contains letter at the 1-based position given. length = number of letters (spaces and
hyphens not counted); words = letters per word, e.g. 3+2+2+3+3 is a five-word phrase, 6 is one word.
position counts letters only, ignoring spaces.
For every row write solver-output.csv with columns n,guess1,guess2,guess3,confidence,also_fits:
guess1 = your best answer; guess2/guess3 = other candidates or empty; confidence = high/medium/low;
also_fits = any other real English word or phrase that fits the clue, the letter rule and the length equally well
(semicolon-separated), else empty. Answer every row; never skip. Use uppercase for guesses.
When done, print only the number of rows and how many are low confidence.
```

### P3-6 — score + referee (Claude Code · Opus 5.5 high · fresh session)

```
Effort tier: Normal. You are the referee for the English clue pilot. Read docs/CONTENT.md §2 "Clue standard (EN)" and
docs/plans/PHASE3-PILOT-KIT.md (all). Run:
python3 tools/content-qa/en_pilot.py score --solver ~/lexi-blind/solver-output.csv
Copy ~/lexi-blind/solver-output.csv to docs/content-review/en/B1-pilot/solver-output.csv.
For every card in referee-queue.csv decide the final clue: keep, take the editor's version, or write a better one.
A wrong solver guess is not always a bad clue: if guess1 is a valid word that fits clue + letter + length, the clue is
ambiguous and must change; if the solver missed a fair clue, keep it only with a written reason (this is a G6
exception; at most 3). Every changed clue must pass check (exit 0).
Write docs/content-review/EN-B1-pilot.md: summary numbers (G1, G2 from score), then one table row per queued card:
id · draft · editor · solver · final · decision · why. Add to "Rule changes" any pattern that should become a rule in
CONTENT.md (do not edit CONTENT.md yourself; propose).
Then: python3 tools/content-qa/en_pilot.py solver-pack --only <ids you changed> --out ~/lexi-blind-r2
Commit "content: referee pass on the English B1 pilot" and push (no AI attribution). Do not wait for CI.
Report in Turkish, max 8 lines: G1, G2, changed count, proposed rule changes.
```

### P3-7 — blind solver round 2 (agy · Gemini · fresh session in `~/lexi-blind-r2`)

Same prompt as P3-5, folder `~/lexi-blind-r2`, output `solver-output-r2.csv`.

### P3-8 — gates, golden set, playtest (Claude Code · Sonnet 5.5 high · fresh session)

```
Effort tier: Normal. Read docs/plans/PHASE3-PILOT-KIT.md §2, §4, §8.
1. python3 tools/content-qa/en_pilot.py score --solver ~/lexi-blind-r2/solver-output-r2.csv --round 2; copy the file
   into docs/content-review/en/B1-pilot/. Cards still wrong after round 2 go back to the referee table as G6
   exceptions only if the referee already wrote a reason; otherwise stop and report them.
2. check must exit 0; ./gradlew :tools:content-compiler:run green; python3 tools/content-qa/qa.py green.
3. python3 tools/content-qa/en_pilot.py sample --n 20 --seed <yyyymmdd> → owner table in gates.md.
4. Golden set per §8 → docs/content-review/en/golden-set.csv.
5. Playtest on a debug build with English clues: one B1 wheel (or the category from the P3-0 answer), screenshots of 5
   clues incl. the longest; check wrapping at 320×568 and 200 % font. Save to docs/content-review/en/B1-pilot/shots/.
6. gates.md: table G1–G7 with values and PASS/FAIL. Do not tick the ROADMAP pilot box: the owner's G4 answer is missing.
Commit "docs(content): B1 pilot gate report" and push (no AI attribution). Do not wait for CI.
Report in Turkish, max 8 lines: every gate value, anything FAIL.
```

The owner then marks the 20-card table (G4). If all gates pass, a Sonnet medium session ticks the ROADMAP pilot box,
moves accepted "Rule changes" into `CONTENT.md`, and the B1 batches start.

## 7. Drafter guide (read by drafter, editor and referee)

Form, per `pos`:
- noun: "a/an … that/which/who …" or an uncountable without article ("money paid for work").
- verb: "to …" ("to plan and get ready for an event").
- adjective: a quality ("having …", "feeling …", "very …", "not …").
- adverb: manner/frequency/time ("not often; almost never").
- phrase/idiom (NAT): the meaning in plain words, none of its parts.

Make the letter + length do the last bit of work: a clue may fit two words of different letters (JOB vs OCCUPATION),
never two words with the same letter rule and length.

Worked examples (B1). Levels of the clue words were checked against our own lists on 2026-12-09 ("surface", "legal",
"agreement", "organize" are B1 answers, so they cannot define a B1 card); the tool is the judge, not memory:

| Answer (pos, rule) | Bad | Why bad | Good |
|---|---|---|---|
| YOUNGSTER (noun, Y…) | a young person | "young" is the answer's stem (leak) | a child or teenager |
| SMOOTH (adj, S…) | having an even surface | "surface" is B1 (not below the card's level) | flat and even, nice to touch |
| ARRANGE (verb, A…) | to organize something | "organize" is B1, and the clue fits ORGANIZE better than ARRANGE | to plan and prepare something, like a meeting |
| RARELY (adv, R…) | seldomly | not a word; also a synonym chain | not often; almost never |
| OCCUPATION (noun, O…) | job | single-word synonym, too thin, defines JOB | the kind of work a person does |
| FRIGHTENED (adj, F…) | frightened and scared | contains the answer | feeling afraid |
| UNDERSTANDING (adj, U…) | able to understand others | family leak (understand) | kind and ready to listen when others have a problem |
| CONTRACT (noun, C…) | a legal agreement | "legal" and "agreement" are B1 | a paper people sign that says what each must do |

Don'ts: no "this word means", no "opposite of X" unless X is A1 and nothing else works, no brand/people/places,
no UK spelling (colour, organise), no humour that needs a culture, no "(informal)" tags; if the register matters
write "an informal word for …".

## 8. Golden set (50 cards, fixed after the pilot)

- 35 from the pilot: every card the referee changed (up to 15), then the rest by kind: 5 CONTAINS, 5 near-synonym,
  5 hard letters (Q, X, Z, Y, J, K), 5 polysemous, rest random (seeded).
- 15 stress cards (5 A1, 5 C1, 5 NAT) from the pilot.
- `kind` column: `changed, contains, synonym, hard-letter, polysemous, stress-A1, stress-C1, stress-NAT, random`.

**Re-run** whenever `CONTENT.md` §2 EN rules or a prompt in §6 changes: a drafter session re-drafts the 50 into a
scratch copy (not into `content/`), then blind solver round 1 on it. Pass = G1 count not lower than the baseline
minus 2, 0 leaks. Record the result as one line in `docs/content-review/en/golden-log.md` (`date · change · G1 · leaks`).

## 9. After the pilot

Batches of 100 per level (B1 → A2 → B2 → A1 → C1 → NAT) run the same steps with `--ids` of the batch; folder
`docs/content-review/en/<LEVEL>-<nn>/`, review log `docs/content-review/EN-<LEVEL>-<nn>.md`. Batch gate: G1, G3, G5,
G7 (G2 and G4 only for the pilot). More than 10 % blind-solver misses in round 1 ⇒ the batch is redrafted, not patched.
