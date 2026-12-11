# EN NAT-01: referee pass (step 5)

Date: 2026-12-10. Rules: `docs/CONTENT.md` §2 "Clue standard (EN)", `docs/plans/PHASE3-PILOT-KIT.md` §2–§3, §7,
`docs/plans/PHASE3-BATCH.md`. Inputs in `docs/content-review/en/NAT-01/`: `gates.md` (round 1), `referee-queue.csv`,
`solver-output.csv`, `solver-key.csv`, `auto-checks.csv`, `editor.csv`, `drafter-notes.csv`, `drafter-input.csv`; clue
file `content/clues/en/NAT/NAT-01.csv` (editor fixes applied at `ff7bb39d`). Drafts quoted from commit `05a3ad4e`.
NAT: defining words up to B2 (enforced by `check`). First NAT batch (100 cards).

## Summary

| Number | Value |
|---|---|
| G1 blind solver top-1 correct (round 1) | **100/100** |
| G2 editor rejects | **0/100** |
| Referee queue | 8 cards (7 editor fix, 1 solver also_fits) |
| Verdicts (queue) | 6 editor fix taken (cantankerous, dissipate, forlorn, pander, quixotic, sanctimonious), 2 referee rewrites (bemused, scathing) |
| Outside the queue | GRUELING, RUSE, LUMINARY solved (medium), keep; WOEFUL solved (medium), guess2 WRETCH is a noun and fails, keep; named rivals checked below, all keep |
| Clues changed by the referee | **2** (`NAT-01/referee-changed.csv`; round 2: both solved) + **1** round 3 rewrite (scathing, `NAT-01/referee-changed-r3.csv`) |
| G6 exceptions (solver missed a fair clue) | **0** |
| Open vocabulary flags | 0 |
| `check --lang en --batch NAT-01` after the referee pass | exit 0, no findings |

## Queued cards

| id | draft | editor | solver | final | decision | why |
|---|---|---|---|---|---|---|
| nat-bemused (B, 7) | slightly confused, as if something is both odd and funny | approve | BEMUSED (medium), guess2 BAFFLED, also_fits BAFFLED | a little confused and also amused, as by something odd | referee | BAFFLED (B-7) fits "confused … something odd"; only "slightly" and "funny" held it off, and the solver listed it: real ambiguity. "amused" is the half BAFFLED never has (clue_tr "hafif şaşkın ve eğlenmiş"). |
| nat-cantankerous (C, 12) | bad-tempered and quick to argue, often of an old person | bad-tempered, hard to deal with and always ready to argue (AMBIG) | CANTANKEROUS (high) | bad-tempered, hard to deal with and always ready to argue | editor | CURMUDGEONLY (C-12) fits "bad-tempered … old person"; the age cue also adds a stereotype. Leaning on arguing and being hard to deal with is CANTANKEROUS (example: complains about everything). |
| nat-dissipate (D, 9) | to slowly spread out and disappear, like fog or a feeling | to slowly spread out and go away, like fog or a feeling (AMBIG) | DISSIPATE (high) | to slowly spread out and go away, like fog or a feeling | editor | DISAPPEAR is itself D-9 and fits the draft's own words; "go away" removes it. "spread out" carries DISSIPATE. |
| nat-forlorn (F, 7) | sad and lonely, as if no one cares any more | sad and lonely, as if no one cares anymore (UNNATURAL) | FORLORN (high) | sad and lonely, as if no one cares anymore | editor | US usage: "anymore". No F-7 rival. |
| nat-pander (P, 6) | to try to please people by feeding their fears or wishes | to tell people what they want to hear, just to win support (AMBIG) | PANDER (medium) | to tell people what they want to hear, just to win support | editor | PLEASE is P-6 and the draft's key verb. The editor's version keeps the sense of the example and was solved in round 1. Example is political (owner follow-up). |
| nat-quixotic (Q, 8) | full of high ideals but unrealistic dreams | having high ideals and dreams that can never come true (UNNATURAL) | QUIXOTIC (high) | having high ideals and dreams that can never come true | editor | Draft was not grammatical. Only Q-8 word for the sense. |
| nat-sanctimonious (S, 13) | lecturing others as if you are a better, more honest person | lecturing others as if you are a far better person (SENSE) | SANCTIMONIOUS (high) | lecturing others as if you are a far better person | editor | "more honest" named the wrong quality; the trait is moral superiority. SELF-RIGHTEOUS has a hyphen, so it cannot be an answer (A–Z and spaces only): not real ambiguity. |
| nat-scathing (S, 8) | attacking with harsh words that really hurt | very critical in a harsh way, showing no respect at all (AMBIG) | SCATHING (high); r2 SCATHING (high), also_fits STINGING | harshly critical, as if the work has no value at all | referee (r3) | Draft fits STINGING (S-8); the editor's "showing no respect at all" moves it toward SCORNFUL (S-8, the drafter's named rival). The review image fits the example ("a scathing review") and is criticism, not contempt. "tears a work apart" and "cruel" failed the vocabulary check. Round 2 (clue "harshly critical, like an angry review with no praise at all") listed STINGING again ("a stinging review" is idiomatic), so round 3 adds the scorn half: the work treated as worthless, which STINGING lacks, while "harshly critical" keeps SCORNFUL (contempt without criticism) out. "contempt" and "worthless" failed the vocabulary check. |

## Named rivals outside the queue (all keep)

| card | rival (same letter, length) | why the clue holds |
|---|---|---|
| nat-cavalier (C, 8) | CARELESS | "in a proud way" is CAVALIER only; careless has no pride. Solved high. |
| nat-onslaught (O, 9) | OFFENSIVE | "comes again and again without a break" is the flood of attacks; an offensive is a planned campaign. Solved high. |
| nat-snub (S, 4) | SHUN | "to make them feel small" is the single insulting act; shun is lasting avoidance. Solved high. |
| nat-suave (S, 5) | SLICK | "attractive, polite" is positive; slick suggests insincerity. Solved high. |
| nat-veracity (V, 8) | VALIDITY | "as of a story or a witness" is truthfulness, not logical or legal force. Solved high. |
| nat-sanctimonious (S, 13) | SELF-RIGHTEOUS | hyphenated, not a possible answer (see queue). |
| nat-gruelling (G, 8) | GRINDING | "pushing the body to its limit" is GRUELING. Solved medium, no other guess. |

## Rule changes (proposals for CONTENT.md; not edited)

1. **Mixed-feeling adjectives need both halves named.** When a word means "X and also Y" (BEMUSED = confused + amused),
   the clue must state Y outright; softening X ("slightly") does not block a pure-X rival (BAFFLED).
2. **Fixing one rival can invite another.** An AMBIG fix must re-list the same-letter, same-length rivals for the new
   wording (SCATHING: removing STINGING brought in SCORNFUL). SCATHING/STINGING is a near-synonym pair for criticism; the clue must name the scorn ("as if the work has no value"), not just the harshness.
3. **Hyphenated rivals are not ambiguity.** Answers are A–Z and spaces only, so a hyphenated word (SELF-RIGHTEOUS) can
   never be an answer; `score` could ignore such `also_fits` entries like spelling variants.

## Owner follow-ups (card files not changed; none blocks a final clue)

| card | issue | suggestion |
|---|---|---|
| nat-hedonism | Example "Their holiday was pure hedonism." is UK usage. | "Their vacation was pure hedonism." (TR sense unchanged). |
| nat-morose | Example "since his wife left" adds a family role. | "He has been morose since he lost his job." |
| nat-tryst | Example names a real place (Paris). | "They arranged a secret tryst by the lake." |
| nat-venerate | Example "the old saint" is religious. | "Villagers still venerate the old healer." |
| nat-vitriolic | Example "attack on the government" is political. | "He wrote a vitriolic review of the novel." (check the example leak rule against NAT answers). |
| nat-muzzle | Example "The regime tried to muzzle the press." is political. | "The company tried to muzzle its critics." |
| nat-pander | Example "Politicians often pander to voters' fears." is political (not flagged by the drafter). | e.g. "Some shows pander to the lowest tastes." |
| nat-gruelling, nat-lacklustre | Ids use UK spelling; answers are US GRUELING, LACKLUSTER. Ids are never renamed (§2). | No action for the game; note it so no one "fixes" the ids. |
| tooling (`en_pilot.py check`) | The vocabulary check splits "don't" into "don" and flags inflected forms such as "using"/"used". | Strip contractions (n't, 's, 're, 'll) before lookup and map regular -ing/-ed forms to their base. |

Status 2026-12-11: done — nat-hedonism, nat-morose, nat-tryst, nat-venerate, nat-vitriolic, nat-muzzle, nat-pander (see CLEANUP-2026-12.md).
