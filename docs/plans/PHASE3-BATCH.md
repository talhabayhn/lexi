# Phase 3 batch runbook — English clues after the pilot

One batch = ~100 cards of one level, run by **one** Claude Code session (the orchestrator) that hands each role to a
subagent with a fresh context. The owner sends one short prompt per batch (§5). Rules: `CONTENT.md` §2 "Clue standard
(EN)"; pilot results and why the roles exist: `PHASE3-PILOT-KIT.md`, `docs/content-review/EN-B1-pilot.md`.

Level order: B1 → A2 → B2 → A1 → C1 → NAT. Batch names: `<LEVEL>-<nn>` (`B1-01`, `B1-02`, …). Cards: every base card
of the level without an EN clue; pack-only cards are not needed (their packs are Turkish-only today).

## 1. Roles and models

| Role | Runs as | Model | Sees |
|---|---|---|---|
| Orchestrator | the main session | Sonnet 5.5 high | everything; writes no clue text itself |
| Drafter | `content-curator` subagent | Sonnet 5.5 high (first batch: compare with the pilot; switch to Opus 5.5 high if G1 < 90 or rejects > 10) | drafter input, rules |
| Editor | `content-curator` subagent, new instance | Opus 5.5 medium | rules, answer, sense, clue; never drafter notes |
| Blind solver | `blind-solver` subagent (no file tools) | Haiku 5.5 | only the solver rows pasted into its prompt |
| Referee | `content-curator` subagent, new instance | Opus 5.5 medium | everything |

Why Haiku solves: it is a different model than the drafter and weaker than both writers, so a clue it solves is not
solved only because the solver "thinks like the writer"; it is also the cheapest. Subagents start with an empty
context, so the editor and solver are independent of the drafter without new terminal sessions.

## 2. Files per batch

`docs/content-review/en/<batch>/` (same files as the pilot: `selection.csv`, `drafter-input.csv`, `drafter-notes.csv`,
`auto-checks.csv`, `editor.csv`, `solver-key.csv`, `solver-output.csv`, `referee-queue.csv`, `gates.md`) and the clue
file `content/clues/en/<LEVEL>/<batch>.csv`. Referee log: `docs/content-review/EN-<batch>.md`. The solver input never
touches the disk inside the repo: the orchestrator writes it to the system temp folder and pastes its rows.

## 3. Steps (the orchestrator follows them in order; every step is resumable from the files)

0. If `docs/content-review/en/<batch>/gates.md` says PASS, stop: the batch is done. Otherwise continue at the first
   step whose output file is missing.
1. `en_pilot.py select-batch --level <L> --n 100 --batch <batch>` → selection + drafter input (next cards without an
   EN clue, letters and categories balanced, deterministic).
2. Drafter subagent: the P3-2 drafting text of `PHASE3-PILOT-KIT.md` §6 with this batch's paths; it runs `check`
   until exit 0. Orchestrator commits "content: draft English clues for <batch>".
3. Editor subagent: the P3-4 editor text (independent, strict, must not read drafter notes); `apply-editor`, `check`
   exit 0. Commit "content: editor pass on <batch>".
4. `solver-pack --batch <batch> --out <system temp>/lexi-blind-<batch>` (it refuses a folder inside the repo); paste
   the rows into the `blind-solver` prompt (the agent holds the P3-5 text); save the CSV of its answer as
   `solver-output.csv`; `score --batch <batch> --solver …/solver-output.csv`. Delete the temp folder.
   `blind-solver` has no tools (Haiku; `tools: ""` plus `disallowedTools`). Proof, 2026-12-10: run headless, its init
   message listed `tools: []`; as a subagent it made 0 tool calls and, asked to open CLAUDE.md, said it has no file
   tool (it sees CLAUDE.md only as session context, which holds no answers). Agents load when a session starts: a session that is
   older than the agent file runs it as `claude -p --agent blind-solver < <system temp>/prompt.txt` instead.
5. Referee subagent: the P3-6 referee text for `referee-queue.csv`; changed cards go through step 4 again (round 2,
   only those rows). Commit "content: referee pass on <batch>".
6. Gates (below) into `gates.md`; compiler green; commit "docs(content): <batch> gate report"; push. Do not wait
   for CI.

Tooling (`tools/content-qa/en_pilot.py`): `select-batch --level <L> --n 100 --batch <batch>` picks the next cards
without an EN clue and not in another batch's `selection.csv`, letters/categories/CONTAINS/POS in proportion to what
is left (a remainder under 25 joins the batch); `check`, `apply-editor`, `solver-pack`, `score`, `sample` take
`--batch <batch>`. The vocabulary and leak checks know ~100 irregular forms (`data/irregular_forms_en.txt`).

Batch gates: G1 round-1 solver ≥ 90 %, G3 0 leaks, G5 compiler + `qa.py` green, G6 ≤ 3 referee exceptions, G7 0
duplicates and 0 open flags. G1 < 90 % ⇒ the batch is redrafted from step 2 (not patched), and the report says so.

## 4. After each batch (outside the batch session)

The advisor session reads the pushed clue file and the referee log and reports odd clues to the owner (a second,
unrelated reader). Every 3rd batch the owner may play one wheel of that level in a debug build.

## 5. Run everything with one prompt (owner decision 2026-12-10)

The owner sends one prompt (§6); the session runs batch after batch until every level is done, and the same prompt
resumes after a usage-limit stop. The orchestrator:
- picks the next batch itself: the first level in the order that still has base cards without an EN clue; batch
  number = the next free `<LEVEL>-<nn>` folder (an unfinished folder is resumed first).
- **Drafter model rule:** starts with Sonnet 5.5 high. If a batch fails G1 or has editor rejects > 10, it is
  redrafted once with Opus 5.5 high, and Opus stays the drafter for the rest of that level.
- **Stop and report** (do not continue) when: the same batch fails its gates twice, the compiler or tests are red and
  one fix attempt did not help, or a card needs a product decision (answer spelling, wrong level, offensive content).
- **Level done** (no card of the level left): `./gradlew :tools:content-compiler:run` shows full EN coverage for that
  level; run the long-clue fit test (`LongClueFitTest`) with the level's 10 longest EN clues added; tick the level in
  `docs/ROADMAP.md` Phase 3; commit "docs(content): English clues for <LEVEL> complete".
- after every batch appends one line to `docs/content-review/en/PROGRESS.md`:
  `date · batch · cards · G1 · rejects · changed · drafter model` (the advisor reviews from it).
- pushes after every batch; never waits for CI; one Gradle job at a time.
- when all six levels are done: stop, report, and do not flip `en` to `shipping` (a separate decision: Phase 5 beta).

## 6. The prompt the owner sends

`/clear`, model **Sonnet 5.5 high**, then:

```
Run the English clue batches per docs/plans/PHASE3-BATCH.md §5 until every level is done or a stop rule hits
(resume from the files if interrupted). Report in Turkish, max 8 lines: batches done, gate values, drafter model,
why you stopped, anything for the owner.
```

The same text is sent again after a usage-limit stop.
