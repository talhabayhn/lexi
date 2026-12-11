# EN NAT-05: referee pass (step 5)

Date: 2026-12-11. Rules: `docs/CONTENT.md` §2 "Clue standard (EN)", `docs/plans/PHASE3-PILOT-KIT.md` §2–§3, §7,
`docs/plans/PHASE3-BATCH.md`. Inputs in `docs/content-review/en/NAT-05/`: `gates.md` (round 1), `referee-queue.csv`,
`solver-output.csv`, `solver-key.csv`, `auto-checks.csv`, `editor.csv`, `drafter-notes.csv`, `drafter-input.csv`; clue
file `content/clues/en/NAT/NAT-05.csv` (editor fixes applied at `84a39237`). Drafts quoted from commit `85cf219c`.
NAT: defining words up to B2 (enforced by `check`).

## Summary

| Number | Value |
|---|---|
| G1 blind solver top-1 correct (round 1) | **97/100** (missed: austere, lionize, prodigious) |
| G2 editor rejects | **0/100** |
| Referee queue | 12 cards (8 editor fix, 3 solver wrong, 1 solver also_fits) |
| Verdicts (queue) | 6 editor fix taken (caveat, delineate, insolent, macabre, shirk, verbose), 1 keep (epitome), 5 referee rewrite (austere, capricious, lionize, mesmerize, prodigious) |
| Outside the queue | ANACHRONISM, BALK, DEVIOUS solved medium, keep; named rivals checked below, all keep |
| Clues changed by the referee | **5**: nat-austere, nat-capricious, nat-lionize, nat-mesmerize, nat-prodigious (`NAT-05/referee-changed.csv`; round 2 for these rows) |
| G6 exceptions (solver missed a fair clue) | **0**: AUSTERE (wrong letter) was fair but got a sharper clue; LIONIZE and PRODIGIOUS had true same-pattern rivals and were rewritten |
| Open vocabulary flags | 0 (first rewrites used "plain", "bare", "appetite", "cannot" and ran over 60 chars twice: all replaced) |
| `check --lang en --batch NAT-05` after the referee pass | exit 0, no findings |

## Queued cards

| id | draft | editor | solver | final | decision | why |
|---|---|---|---|---|---|---|
| nat-austere (A, 7) | simple and strict, with no comfort or decoration | approve | SPARTAN (high) | very simple, with no decoration or comfort, as a room | referee | SPARTAN starts with S: the clue was fair (G6-eligible). But "strict … no comfort" is also ASCETIC's (A, 7) core, a way of life. "as a room" matches the example ("The room was austere") and rules ASCETIC out; "strict" dropped. Round 2. |
| nat-capricious (C, 10) | acting on sudden wishes, so impossible to predict | changing suddenly and without reason; hard to predict (SENSE) | CAPRICIOUS (high) | changing suddenly for no reason, as if ruled by moods | referee | Editor right that "wishes" is about a person while the example is weather. But the editor text is the textbook gloss of CHANGEABLE (C, 10, "changeable weather"): same-pattern rival. "for no reason, as if ruled by moods" keeps the whim sense for weather; CHANGEABLE just means it varies. Round 2. |
| nat-caveat (C, 6) | a warning that something is true only under conditions | a warning that something is true only in some cases (UNNATURAL) | CAVEAT (high) | a warning that something is true only in some cases | editor | More natural. No C-6 noun rival (CAUTION 7, CLAUSE is not a warning). |
| nat-delineate (D, 9) | to describe or mark the exact limits of something | to describe something exactly and in clear detail (AMBIG) | DELINEATE (high) | to describe something exactly and in clear detail | editor | Draft also fit DEMARCATE (D, 9). The editor text matches the example ("delineate each person's role"); DESCRIBE has 8 letters. |
| nat-epitome (E, 7) | the most perfect model of a quality or type | approve | EPITOME (medium), also_fits EXEMPLAR | unchanged | keep | EXEMPLAR has 8 letters: not ambiguity. EXAMPLE (E, 7, drafter's rival) is too plain for "the most perfect model". |
| nat-insolent (I, 8) | rude and showing no respect to people in charge | rude and proud, treating people in charge with no respect (AMBIG) | INSOLENT (high) | rude and proud, treating people in charge with no respect | editor | "proud" points to INSOLENT's arrogant defiance; IMPUDENT (I, 8) is cheeky boldness. IMPUDENT stays a near-synonym that no clue can fully rule out; it is not a card. Example "pupil": see follow-ups. |
| nat-lionize (Z contains @6, 7) | to treat someone as a famous and important person | approve | IDOLIZE (high) | to treat someone as a celebrity and praise them in public | referee | IDOLIZE has Z at 6 of 7 too and fits the draft: true ambiguity. LIONIZE is public, celebrity treatment ("the press tends to lionize young stars"); IDOLIZE is personal worship of a hero. "celebrity" + "praise them in public" names that. Round 2. |
| nat-macabre (M, 7) | showing dead people and killing in a dark, scary way | about dead bodies and killing in a dark, scary way (UNNATURAL) | MACABRE (high) | about dead bodies and killing in a dark, scary way | editor | Smoother; matches "a macabre tale of murder". MORBID has 6 letters. |
| nat-mesmerize (Z contains @8, 9) | to hold someone's full attention, as if by magic | to amaze someone so much that they keep looking (AMBIG) | MESMERIZE (high) | to amaze people so they can't stop watching or listening | referee | Editor right: "as if by magic" fits HYPNOTIZE (Z at 8 of 9). But "keep looking" misses the example, which is a voice. "watching or listening" covers it; HYPNOTIZE is putting someone in a trance, not amazing them; TANTALIZE (Z @8, 9) is teasing. |
| nat-prodigious (P, 10) | remarkably great in size, amount or skill | approve | PHENOMENAL (high) | amazingly large in size or amount, more than seems possible | referee | PHENOMENAL has 10 letters and starts with P: true ambiguity ("great … in skill" is PHENOMENAL's core). PRODIGIOUS is mainly about size and amount ("prodigious amounts"); "skill" dropped. PHENOMENAL ("extremely good") cannot be ruled out completely; it is not a card. Round 2. |
| nat-shirk (K contains @5, 5) | to avoid a duty you are responsible for | to avoid work or a duty, often out of laziness (AMBIG) | SHIRK (high) | to avoid work or a duty, often out of laziness | editor | Better clue (the lazy sense). Note: the editor's rival SKIRT (and the drafter's SKIVE) has K at 2, not 5, so it was never a same-pattern rival; BAULK and SKULK (K @5, 5) do not fit either text. |
| nat-verbose (V, 7) | having more words than needed | with more words than are needed (UNNATURAL) | VERBOSE (high) | with more words than are needed | editor | Reads fine for "the report is too verbose". WORDY starts with W. |

## Named rivals outside the queue (all keep)

| card | rival (same letter, length) | why the clue holds |
|---|---|---|
| nat-insolent (I, 8) | IMPUDENT | Handled in the queue (editor text taken). |
| nat-mesmerize (Z @8, 9) | HYPNOTIZE | Handled in the queue (rewritten). |
| nat-trite (T, 5) | TIRED | "said so often that it no longer seems fresh or deep": TIRED ("a tired phrase") is worn out but not shallow; "deep" leans to TRITE. Solved high. |
| nat-elucidate (E, 9) | EXPLICATE | "to explain something difficult so it becomes clear": EXPLICATE is a rare, academic near-synonym, not a card. Solved high. |
| nat-anachronism (A, 11) | none | Solved medium (guess 2 ANTIQUARIAN, another meaning). Clue matches the example. Keep. |
| nat-balk (K @4, 4) | none | Solved medium, no other guess; "such as a price" matches the example. Keep. |
| nat-devious (D, 7) | DISHONEST is 9 | Solved medium, no other guess. Keep. |
| nat-candour | CANDOUR in also_fits | UK spelling of the answer, not a rival. |

## Owner follow-ups (card files not changed)

| card | issue | suggestion |
|---|---|---|
| nat-candour | Id uses UK spelling; answer is US CANDOR. Ids are never renamed (§2). | No action; noted so no one "fixes" the id. |
| nat-demeanour | Id uses UK spelling; answer is US DEMEANOR. | No action; same as above. |
| nat-insolent | Example "The insolent pupil laughed at the teacher." ("pupil" reads UK). | "The insolent student laughed at the teacher." |
| nat-gaffe | Example "The minister made a terrible gaffe on live TV." touches politics. | "The host made a terrible gaffe on live TV." |

Status 2026-12-11: done — nat-insolent, nat-gaffe (see CLEANUP-2026-12.md).

## Rule changes (proposals for CONTENT.md; not edited)

1. **Check the position for CONTAINS rivals.** The editor flagged SKIRT for SHIRK, but SKIRT has K at 2, SHIRK at 5.
   A rival must share the letter at the same position and the length (IDOLIZE/LIONIZE, HYPNOTIZE/MESMERIZE do;
   SKIRT/SHIRK do not). `check` could print the pattern (e.g. `????K`) next to each CONTAINS row.
2. **A sense fix must not land on a rival's textbook gloss.** CAPRICIOUS moved from "wishes" to "changing suddenly …
   hard to predict", which is how dictionaries gloss CHANGEABLE (same letter and length). Same lesson as NAT-04 (BOTCH).
3. **Drop the part of a multi-sense clue that a rival owns.** "great in size, amount or skill" let PHENOMENAL in through
   "skill"; a clue should name only the senses the example uses when a near-synonym owns the others.
4. **When the example is a sound or voice, do not define by sight.** "keep looking" for MESMERIZE did not fit "Her voice
   will mesmerize the audience"; clue and example must describe the same use.

## Round 2 (2026-12-11)

Solver round 2 on the 5 rewritten rows (`NAT-05/solver-output-r2.csv`): all 5 solved top-1 (LIONIZE, AUSTERE,
CAPRICIOUS high; MESMERIZE, PRODIGIOUS medium). **G6 exceptions: 0.** No clue changed in round 3
(`NAT-05/referee-changed-r3.csv` is header only).

| card | also_fits | decision | why |
|---|---|---|---|
| nat-mesmerize | HYPNOTIZE (Z @8, 9) | keep (near-synonym) | Same pattern, and in its figurative use ("hypnotized by her voice") HYPNOTIZE means the same thing. Round 1 showed that "as if by magic" pulls to HYPNOTIZE; the only way to rule it out is the trance sense, which would need non-B2 words ("trance") or a "not …" clue. MESMERIZE stays the solver's top-1, and HYPNOTIZE is not a card. Same handling as LAUGHABLE (NAT-04) and IMPUDENT (above). |
| nat-prodigious | PHENOMENAL (P, 10) | keep (near-synonym) | "skill" is already gone; "large in size or amount, more than seems possible" is PRODIGIOUS's core. PHENOMENAL can still mean "very large", and no B2 wording separates the two without a register or etymology hint ("prodigy" would be a stem leak). Top-1 PRODIGIOUS, and PHENOMENAL is not a card. |
| nat-capricious | none | keep | Listed in `referee-queue-r2.csv` only because of its round 1 `editor:fix` tag; the round 2 clue was solved high with no rival. |
