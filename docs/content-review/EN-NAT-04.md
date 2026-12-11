# EN NAT-04: referee pass (step 5)

Date: 2026-12-11. Rules: `docs/CONTENT.md` §2 "Clue standard (EN)", `docs/plans/PHASE3-PILOT-KIT.md` §2–§3, §7,
`docs/plans/PHASE3-BATCH.md`. Inputs in `docs/content-review/en/NAT-04/`: `gates.md` (round 1), `referee-queue.csv`,
`solver-output.csv`, `solver-key.csv`, `auto-checks.csv`, `editor.csv`, `drafter-notes.csv`, `drafter-input.csv`; clue
file `content/clues/en/NAT/NAT-04.csv` (editor fixes and the editor's nat-ludicrous redraft applied at `923c2f94`).
Drafts quoted from commit `6e4b1f40`. NAT: defining words up to B2 (enforced by `check`).

## Summary

| Number | Value |
|---|---|
| G1 blind solver top-1 correct (round 1) | **98/100** (missed: bungle, duplicity) |
| G2 editor rejects | **1/100** (ludicrous) |
| Referee queue | 14 cards (10 editor fix, 1 editor reject, 3 solver also_fits, 2 solver wrong; astute and muse are both fix and also_fits) |
| Verdicts (queue) | 7 editor fix taken (devoid, dogged, muse, soliloquy, staunch, tenuous, ungainly), 1 keep (leery), 6 referee rewrite (astute, bungle, duplicity, guile, ludicrous, tortuous) |
| Outside the queue | VERITABLE (medium) solved, keep; named rivals checked below, all keep |
| Clues changed by the referee | **6**: nat-astute, nat-bungle, nat-duplicity, nat-guile, nat-ludicrous, nat-tortuous (`NAT-04/referee-changed.csv`; round 2 for these rows) |
| G6 exceptions (solver missed a fair clue) | **0** so far: both misses were fair (BOTCH has 5 letters; DECEITFUL/DISHONEST are adjectives for a noun card), but each got a sharper clue for round 2 instead of an exception |
| Open vocabulary flags | 0 (first rewrites used "clumsily", "sly", "foolish", "unreasonable", "direct", "clumsy", "fool": all flagged, all replaced) |
| `check --lang en --batch NAT-04` after the referee pass | exit 0, no findings |

## Queued cards

| id | draft | editor | solver | final | decision | why |
|---|---|---|---|---|---|---|
| nat-astute (A, 6) | clever at judging what is best, as in business | clever at seeing how to get an advantage (UNNATURAL) | ASTUTE (high), also_fits SHREWD | showing quick, sound judgment, as in business | referee | SHREWD is another letter, not a rival. But the editor's "clever at seeing how to get an advantage" fits ARTFUL (A-6, cunning) as well, and ADROIT (A-6) is a NAT card ("skillful and quick at handling…"). "judgment" is ASTUTE's core and neither ARTFUL nor ADROIT; "as in business" matches the example. |
| nat-bungle (B, 6) | to spoil a task or plan by doing it badly | approve | BOTCH (high), also_fits BUNGLE | to make a mess of a job through careless mistakes | referee | BOTCH has 5 letters, so the clue was fair (G6-eligible), but "spoil … by doing it badly" is BOTCH's textbook gloss. "make a mess of … through careless mistakes" is the blundering sense; no other B-6 verb fits (BLUNDER is 7). Round 2. |
| nat-devoid (D, 6) | having none at all of something | completely without a thing or quality (UNNATURAL) | DEVOID (high) | completely without a thing or quality | editor | Reads as a learner's-dictionary gloss and matches "devoid of emotion". No D-6 rival (DEPLETED 8, DRAINED 7). |
| nat-dogged (D, 6) | slowly and stubbornly continuing, never giving up | refusing to give up, even when things are hard (SENSE) | DOGGED (high) | refusing to give up, even when things are hard | editor | "slowly" is not part of the meaning. No D-6 adjective rival (DOUGHTY 7, DIEHARD 7). |
| nat-duplicity (D, 9) | saying one thing and doing another to trick people | approve | DECEITFUL (medium), DISHONEST | the two-faced habit of saying one thing and doing another | referee | Both guesses are adjectives; the card is a noun, so the draft was fair (G6-eligible), but it had no noun head. "the … habit" makes the noun explicit; "two-faced" rules out DECEPTION (D-9), which is any trick, not double-dealing. Round 2. |
| nat-guile (G, 5) | clever tricks and lies to get what you want | clever tricks that cheat people to get what you want (SENSE) | GUILE (low), WILES | the use of clever, secret tricks to cheat people | referee | Solved only with low confidence; "clever tricks" (plural count noun) pulled to WILES. GUILE is uncountable cunning, so "the use of …" fits it better; "secret" adds the sly sense. No G-5 rival. |
| nat-leery (L, 5) | careful because you do not trust something | approve | LEERY (high), also_fits WARY | unchanged | keep | WARY has 4 letters and another letter: not ambiguity. |
| nat-ludicrous (L, 9) | so stupid that it is silly and hard to believe | so silly and wrong that no one can take it seriously (reject, AMBIG) | LUDICROUS (high) | so silly and extreme that it is hard to believe, as an idea | referee | Editor reject upheld: "no one can take it seriously" is LAUGHABLE's (L-9) core meaning. "silly that it makes no sense" is taken (nat-preposterous; c1-absurd is close too), so the final clue names the over-the-top, beyond-belief sense ("ludicrous" amounts, ideas). LAUGHABLE stays a near-synonym that no clue can fully rule out; it is not a card. Round 2. |
| nat-muse (M, 4) | to think quietly and deeply for a long time, as in a dream | to think quietly and deeply, as if in a dream (AMBIG) | MUSE (high), also_fits PONDER | to think quietly and deeply, as if in a dream | editor | PONDER has 6 letters: not ambiguity. "as if in a dream" rules out MULL (M-4), which is careful, focused thinking about a decision. |
| nat-soliloquy (Q contains @7, 9) | a speech in a play where a character speaks thoughts alone | a speech by one actor alone on stage, sharing their thoughts (UNNATURAL) | SOLILOQUY (high) | a speech by one actor alone on stage, sharing their thoughts | editor | Smoother; MONOLOGUE has no Q. Example names Hamlet: see follow-ups. |
| nat-staunch (S, 7) | firm and loyal, never stopping your support | loyal and firm in your support, as a fan of a team (UNNATURAL) | STAUNCH (high) | loyal and firm in your support, as a fan of a team | editor | "a fan of a team" gives a neutral context instead of the example's party. No S-7 rival (STALWART 8, STEADFAST 9). |
| nat-tenuous (T, 7) | very weak and hard to show as true, as a link | very weak and thin, as a link between two things (UNNATURAL) | TENUOUS (high) | very weak and thin, as a link between two things | editor | Matches "the link between the two cases is tenuous". No T-7 rival. |
| nat-tortuous (T, 8) | long and full of difficult turns, as a process | long, slow and full of problems, as a peace process (AMBIG) | TORTUOUS (high) | long and complex, never taking the short route, as a process | referee | The editor removed TWISTING but "full of problems, as a peace process" fits TROUBLED (T-8) exactly ("a troubled peace process"). "never taking the short route" is the winding sense (clue_tr "dolambaçlı"); TWISTING is physical and odd for a process, TROUBLED and TIRESOME do not mean indirect. Round 2. |
| nat-ungainly (U, 8) | moving in an awkward way, not smoothly | awkward and not graceful in the way you move (AMBIG) | UNGAINLY (high) | awkward and not graceful in the way you move | editor | Draft also fit UNSTEADY (U-8). "not graceful" rules it out; UNWIELDY (NAT card) is for objects. |

## Named rivals outside the queue (all keep)

| card | rival (same letter, length) | why the clue holds |
|---|---|---|
| nat-burly (B, 5) | BEEFY, BULKY | "having a big, strong and heavy body": BULKY is for objects; BEEFY is an informal near-synonym and not a card. Solved high. Note for later: if BEEFY ever becomes a card, BURLY needs "as a guard or worker". |
| nat-despondent (D, 10) | DISPIRITED | "without hope, as after a long time of failure" is DESPONDENT's hopeless sense; DISPIRITED is lowered spirits. Not a card. Solved high. |
| nat-feisty (Y contains @6, 6) | PLUCKY (NAT card), SPUNKY | "small but full of energy and ready to fight or argue": PLUCKY is brave against a stronger side (its own clue), not argumentative. SPUNKY is not a card. Solved high. |
| nat-tortuous (T, 8) | TWISTING | Handled in the queue (rewritten). |
| nat-serene (S, 6) | SEDATE | "with no worry at all" is inner calm. Solved high. |
| nat-surly (S, 5) | SULKY | "rude in an unfriendly way", not silent moodiness. Solved high. |
| nat-wane (W, 4) | WILT | "as interest or power". Solved high. |
| nat-castigate (C, 9) | CRITICIZE (B1 card) | "punish … with very angry words, often in public" goes beyond criticism; other level anyway. Solved high. |
| nat-gravitas (G, 8) | GRANDEUR | "serious, calm manner" is not splendor. Solved high. |
| nat-veritable (V, 9) | none | Solved medium with no other guess; clue is a usage note ("said to stress …"), which fits an intensifier. Keep. |
| nat-rancour | RANCOUR in also_fits | UK spelling of the answer, not a rival. |

## Owner follow-ups (card files not changed)

| card | issue | suggestion |
|---|---|---|
| nat-rancour | Id uses UK spelling; answer is US RANCOR. Ids are never renamed (§2). | No action; noted so no one "fixes" the id. |
| nat-loathe | Example "wait in queues" is UK usage. | "I loathe waiting in line." |
| nat-guzzle | Example "Big cars guzzle petrol" is UK usage. | "Big cars guzzle gas." |
| nat-soliloquy | Example "Hamlet's soliloquy is famous." names a literary character (no people/places rule). | "The actor's soliloquy lasted ten minutes." |
| nat-maverick | Example "The new senator is a political maverick" touches politics. | "She is a maverick in the fashion world." |
| nat-staunch | Example "a staunch supporter of the party" is mildly political (the clue avoids it with "a fan of a team"). | Optional: "He is a staunch supporter of the local team." |

Status 2026-12-11: done — nat-loathe, nat-guzzle, nat-soliloquy, nat-maverick, nat-staunch (see CLEANUP-2026-12.md).

## Rule changes (proposals for CONTENT.md; not edited)

1. **Check a fix against every same-pattern word, not only the one it removes.** The editor removed TWISTING from
   TORTUOUS but "full of problems" let TROUBLED in; "get an advantage" let ARTFUL into ASTUTE. Editor and referee
   should list the rivals of the new text, not the old.
2. **Check new clues against existing clues of the level before writing.** The first LUDICROUS rewrite was word for
   word the PREPOSTEROUS clue; near-synonym sets (ABSURD, PREPOSTEROUS, LUDICROUS, FRIVOLOUS, INANE) need one
   distinct angle each. `check` caught the duplicate; a "similar clue" warning (high word overlap within a level)
   would catch the near misses.
3. **Uncountable abstract nouns (GUILE, DUPLICITY) start with "the use of …" / "the … habit of …"** so the solver
   reads a noun, not a plural count noun (WILES) or an adjective (DECEITFUL).
4. **Do not reuse a rival's textbook gloss.** "spoil by doing it badly" is how learners' dictionaries gloss BOTCH;
   when two words share a gloss, define the answer through its distinctive feature (careless mistakes, judgment).

## Round 2 (2026-12-11)

Solver round 2 on the 6 rewritten rows (`NAT-04/solver-output-r2.csv`): all 6 solved (DUPLICITY, TORTUOUS, ASTUTE,
LUDICROUS, BUNGLE high; GUILE medium). **G6 exceptions: 0.**

| card | also_fits | decision | why |
|---|---|---|---|
| nat-duplicity | HYPOCRISY | keep | Starts with H, not D: not a same-pattern rival. |
| nat-astute | ACUMEN | keep | Same letter and length (A, 6), but a noun; the clue is an adjective phrase ("showing …"), so the part of speech rules it out. |
| nat-guile | GRIFT (G, 5) | referee rewrite (round 3) | GRIFT really fits "the use of clever, secret tricks to cheat people": it is swindling people out of money. The card's sense is cunning used to win ("won not by force but by guile"). New clue: "the use of clever thinking, not force, to get your way" (mirrors the example; GRIFT is never "instead of force" and not about getting your way). `check` exit 0. Listed in `NAT-04/referee-changed-r3.csv`. |
