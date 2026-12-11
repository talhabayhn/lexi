# EN NAT-06: referee pass (step 5)

Date: 2026-12-11. Rules: `docs/CONTENT.md` §2 "Clue standard (EN)", `docs/plans/PHASE3-PILOT-KIT.md` §2–§3, §7,
`docs/plans/PHASE3-BATCH.md`. Inputs in `docs/content-review/en/NAT-06/`: `gates.md` (round 1), `referee-queue.csv`,
`solver-output.csv`, `solver-key.csv`, `auto-checks.csv`, `editor.csv`, `drafter-notes.csv`, `drafter-input.csv`; clue
file `content/clues/en/NAT/NAT-06.csv` (editor fixes and the editor's nat-propensity redraft applied at `c46b793a`).
Drafts quoted from commit `33e368d0`. NAT: defining words up to B2 (enforced by `check`). Last NAT batch (106 cards).

## Summary

| Number | Value |
|---|---|
| G1 blind solver top-1 correct (round 1) | **104/106** (missed: meagre (wrote UK MEAGRE), tumultuous (THUNDEROUS)) |
| G2 editor rejects | **2/106** (propensity: AMBIG, redraft applied; unsavoury: CULTURE, answer spelling, owner decision) |
| Referee queue | 17 cards (12 editor fix/reject, 2 solver wrong, 3 solver also_fits; unsavoury counted once) |
| Verdicts (queue) | 11 editor text kept (adulation, askance, decorum, doldrums, elude, espouse, onerous, propensity, unabashed, unequivocal, wayward), 4 keep (chequered, meagre, reminisce, unsavoury), 2 referee rewrite (bravado, tumultuous) |
| Outside the queue | CONSTERNATION, BUOYANT, NEWFANGLED solved medium, keep; named rivals checked below, all keep |
| Clues changed by the referee | **2**: nat-bravado, nat-tumultuous (`NAT-06/referee-changed.csv`; round 2 for these rows) |
| G6 exceptions (solver missed a fair clue) | **1**: nat-meagre (solver's MEAGRE is the UK spelling of the answer; PILOT-KIT §3 counts that as correct, so it is an exception only in the tool's count) |
| Open vocabulary flags | 0 |
| `check --lang en --batch NAT-06` after the referee pass | exit 0, no findings |

## Queued cards

| id | draft | editor | solver | final | decision | why |
|---|---|---|---|---|---|---|
| nat-adulation (A, 9) | very great praise, far more than a person really deserves | very great praise, like the kind fans give a famous star (AMBIG) | ADULATION (high) | very great praise, like the kind fans give a famous star | editor | Matches the example (singer, fans). ADORATION (A, 9) is love, not praise; "praise" keeps it out. |
| nat-askance (A, 7) | with a look of doubt and no trust | with a look that shows you have doubts about something (UNNATURAL) | ASKANCE (high) | with a look that shows you have doubts about something | editor | Reads naturally for "looked askance at". No A-7 adverb rival (ASKEW is 5 and about position). |
| nat-bravado (B, 7) | a loud show of courage meant to hide fear | a show of being brave, often to hide fear or impress (AMBIG) | BRAVADO (high) | a show of courage, often to hide fear or to impress others | referee | Editor right that "loud show" leans to BLUSTER (B, 7). But "brave" shares BRAVADO's stem (brav-): an obvious giveaway even if `check` does not flag it. "courage" keeps the sense; "show … to hide fear or to impress" rules out BRAVERY (real courage) and BLUSTER (loud, empty talk, not courage). Round 2. |
| nat-chequered (K @5, 9) | of a past or career, having good and bad times and trouble | approve | CHECKERED (medium), also_fits CHEQUERED | unchanged | keep | CHEQUERED is the UK spelling of the answer: not ambiguity (§2). Clue matches the figurative example ("a checkered past"). |
| nat-decorum (D, 7) | calm, correct behavior expected at a formal event | correct and polite behavior expected in a formal place (AMBIG) | DECORUM (high) | correct and polite behavior expected in a formal place | editor | Courtroom is a place. DIGNITY (D, 7) is a calm, serious manner, not rules of behavior; DECENCY (D, 7) is moral. |
| nat-doldrums (D, 8) | a boring, slow time with no activity or growth | a boring period of low spirits with no activity or growth (AMBIG) | DOLDRUMS (high) | a boring period of low spirits with no activity or growth | editor | Draft also fit DOWNTURN (D, 8, a card). "low spirits" + "boring" points to DOLDRUMS; a downturn is a fall, not a dull standstill. |
| nat-elude (E, 5) | to keep failing to come to someone, as a win or sleep can | to stay out of someone's reach, as a win or sleep can (UNNATURAL) | ELUDE (high) | to stay out of someone's reach, as a win or sleep can | editor | Smoother. "as a win or sleep can" keeps EVADE (E, 5, a card) out: EVADE needs an active avoider. |
| nat-espouse (E, 7) | to take up and speak out for an idea or cause | to take a belief as your own and argue for it in public (AMBIG) | ESPOUSE (high) | to take a belief as your own and argue for it in public | editor | Draft fit ENDORSE and EMBRACE (E, 7, both cards). "as your own" rules out ENDORSE (backing someone else's thing); "argue for it in public" rules out EMBRACE (only accepting). |
| nat-meagre (M, 6) | small and not enough, as an income or meal | approve | MEAGRE (high), also_fits MEAGER | unchanged | keep (G6 exception) | The solver found the word and wrote its UK spelling; PILOT-KIT §3 and CONTENT.md §2 count a spelling variant as correct, and the keys force MEAGER in play. The clue is fair; a rewrite would not stop a round-2 solver writing MEAGRE again. Drafter's MEASLY (M, 6): see rivals below. |
| nat-onerous (O, 7) | difficult and heavy to carry out, as a task or rule | too heavy and hard to deal with, as a duty or rule (UNNATURAL) | ONEROUS (high) | too heavy and hard to deal with, as a duty or rule | editor | More natural; matches "onerous for small firms". No O-7 rival. |
| nat-propensity (P, 10) | a natural tendency to do something, often bad | a natural tendency, as to spend money or to be violent (AMBIG, reject + redraft) | PROPENSITY (high) | a natural tendency, as to spend money or to be violent | editor | Draft fit PROCLIVITY (P, 10) word for word. "to spend money" is a typical PROPENSITY collocation and rare with PROCLIVITY; "to be violent" matches the example. PROCLIVITY stays a near-synonym that no B2 clue can fully rule out; it is not a card. |
| nat-reminisce (R, 9) | to talk happily together about the old days | approve | REMINISCE (high); also_fits is noise | unchanged | keep | `also_fits` text ("RECKON? no: none") is solver noise, not a rival. RECOLLECT (R, 9) is ruled out by "talk happily together". |
| nat-tumultuous (T, 10) | very loud and excited, as clapping or a welcome | approve | THUNDEROUS (high) | noisy and wild with excitement, almost out of control | referee | THUNDEROUS is T, 10 and "thunderous applause" is exactly "very loud … as clapping": true ambiguity, not a G6 case. TUMULTUOUS adds wild, near-chaotic excitement; THUNDEROUS is only loudness. "wild … almost out of control" names that and still fits "tumultuous applause". TEMPESTUOUS is 11, TURBULENT 9. Round 2. |
| nat-unabashed (U, 9) | openly showing a feeling, not shy or embarrassed at all | openly showing a liking, with no shyness or embarrassment (AMBIG) | UNABASHED (high) | openly showing a liking, with no shyness or embarrassment | editor | "a liking" matches "an unabashed fan"; "shyness or embarrassment" is ABASHED's sense. UNASHAMED (U, 9) is about guilt/shame; it stays a near-synonym, not a card. |
| nat-unequivocal (U, 11) | completely clear, leaving no doubt at all | firm and total, leaving no doubt, as a clear yes or no (AMBIG) | UNEQUIVOCAL (high) | firm and total, leaving no doubt, as a clear yes or no | editor | UNAMBIGUOUS (U, 11) is "clear in meaning"; "firm and total … a clear yes or no" is UNEQUIVOCAL's stance sense (an unequivocal no/support). Near-synonym residue, not a card; solved high. |
| nat-unsavoury (U, 9) | unpleasant and probably not honest, as a person or place | reject (CULTURE): clue kept, answer spelling is UK | UNSAVOURY (medium), also_fits UNSAVORY | unchanged | keep (owner decision) | The clue works for either spelling. UNSAVORY is the US form of the answer itself, not a rival. The card answer + example use UK UNSAVOURY: answer-spelling product decision, see below. Not a clue failure. |
| nat-wayward (W, 7) | hard to control and behaving badly | going off the right path in life and hard to control (AMBIG) | WAYWARD (high) | going off the right path in life and hard to control | editor | Draft fit WILLFUL (W, 7). "going off the right path in life" is WAYWARD's sense ("wayward son"); WILLFUL is stubbornness. |

## Named rivals outside the queue (all keep)

| card | rival (same pattern) | why the clue holds |
|---|---|---|
| nat-meagre (M, 6) | MEASLY | "small and not enough, as an income or meal": MEASLY is an informal near-synonym ("a measly pension" is said). Drafter flagged it; the solver did not offer it. No B2 wording separates them except register, and an "(informal)" tag is banned (§7). Near-synonym residue, not a card. |
| nat-propensity / nat-unabashed / nat-unequivocal | PROCLIVITY / UNASHAMED / UNAMBIGUOUS | Handled in the queue (editor texts taken). |
| nat-stymie (S, 6) | STIFLE | "to block a plan or person so they are unable to progress": STIFLE is smothering/holding back (a yawn, debate). Solved high. |
| nat-outlandish (O, 10) | OUTRAGEOUS | "very odd and unfamiliar, as if from another world": strangeness, not shock. Solved high. |
| nat-acumen (A, 6) | ACUITY | "decisions in business" rules out sharpness of sight or mind. Solved high. |
| nat-haggard (H, 7) | HARRIED | "tired and thin in the face" is looks; HARRIED is rushed. Solved high. |
| nat-incessant (I, 9) | INSISTENT | "without ever stopping, in an annoying way" is duration; INSISTENT is demanding. Solved high. |
| nat-implacable (I, 10) | INEXORABLE | "impossible to calm down or satisfy, as an enemy" fits only a person/feeling; INEXORABLE is a process. Solved high. |
| nat-dejected (J @3, 8) | REJECTED | Same pattern, but "looking sad and low after a loss" is mood; REJECTED is not wanted. Solved high. |
| nat-consternation (C, 13) | none | Solved medium, no other guess. Keep. |
| nat-buoyant (Y @4, 7) | none | Solved medium, no other guess; "as a market or economy" matches the example. Keep. |
| nat-newfangled (W @3, 10) | none | Solved medium, no other guess. Keep. |

## Owner follow-ups and decisions (card files not changed)

| card | issue | suggestion |
|---|---|---|
| nat-unsavoury | **Owner decision.** Answer is UK UNSAVOURY (9) and `example_en` says "unsavoury characters"; US rule wants UNSAVORY (8). Same family as ENAMOURED. | Answer UNSAVORY + example "He mixes with some unsavory characters." (id stays). Clue already spelling-neutral. Changes the U-letter length in the wheel. |
| nat-meagre | Id uses UK spelling; answer is US MEAGER. Ids are never renamed (§2). | No action; noted so no one "fixes" the id. |
| nat-chequered | Id uses UK spelling; answer is US CHECKERED. | No action; same as above. |
| nat-eyesore | Example "That old car park is an eyesore" reads UK. | "That old parking lot is an eyesore." |
| nat-dejected | Example "left the pitch" reads UK. | "… left the field." |
| nat-sacrosanct | Example "My Sunday lie-in is sacrosanct" reads UK. | "My Sunday morning sleep-in is sacrosanct." |

Status 2026-12-11: done — nat-unsavoury, nat-eyesore, nat-dejected, nat-sacrosanct (see CLEANUP-2026-12.md).

## Rule changes (proposals for CONTENT.md; not edited)

1. **Stem giveaways the tool does not catch.** "brave" for BRAVADO passed `check` because BRAVADO is not a regular
   -s/-ed/-ness form of BRAVE, yet it hands the solver the first five letters. Proposal: `check` warns when a clue word
   of 4+ letters is a prefix of the answer (or the answer of the clue word), not only listed suffix forms.
2. **Degree-only adjectives with an example noun are rival traps.** "very loud and excited, as clapping" invited
   THUNDEROUS: the collocation ("___ applause") is shared, so naming the noun does not separate the pair. Name the
   quality only the answer has (wild, out of control), as in the existing "adjectives defined only by degree" rule.
3. **Spelling-variant hits should not count as G6 misses.** The solver's MEAGRE for MEAGER counts as correct under
   PILOT-KIT §3, but `score` lists it under G6. Proposal: `score` treats a guess1 that is a UK/US variant of the answer
   as solved (it already ignores such `also_fits`).

## Round 2 (2026-12-11)

Solver round 2 on the 2 rewritten rows (`NAT-06/solver-output-r2.csv`): both solved top-1 (BRAVADO high, TUMULTUOUS
medium). **G6 exceptions: 1** (nat-meagre, spelling variant, unchanged). No clue changed in round 3
(`NAT-06/referee-changed-r3.csv` is header only).

| card | also_fits | decision | why |
|---|---|---|---|
| nat-tumultuous | THUNDEROUS (T, 10), also guess2 | keep | THUNDEROUS means very loud (like thunder) and nothing more; it does not mean wild or almost out of control, so it does not truly fit "noisy and wild with excitement, almost out of control". The solver offered it only from the shared collocation (applause). Round 1's clue named loudness alone, which is why THUNDEROUS won then; now TUMULTUOUS is top-1. Sharpening further would need non-B2 words ("chaos", "uproar"). Same handling as HYPNOTIZE/PHENOMENAL (NAT-05). |
