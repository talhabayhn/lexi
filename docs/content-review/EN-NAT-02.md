# EN NAT-02: referee pass (step 5)

Date: 2026-12-11. Rules: `docs/CONTENT.md` §2 "Clue standard (EN)", `docs/plans/PHASE3-PILOT-KIT.md` §2–§3, §7,
`docs/plans/PHASE3-BATCH.md`. Inputs in `docs/content-review/en/NAT-02/`: `gates.md` (round 1), `referee-queue.csv`,
`solver-output.csv`, `solver-key.csv`, `auto-checks.csv`, `editor.csv`, `drafter-notes.csv`, `drafter-input.csv`; clue
file `content/clues/en/NAT/NAT-02.csv` (editor fixes applied at `d2a88e6d`). Drafts quoted from commit `474792db`.
NAT: defining words up to B2 (enforced by `check`).

## Summary

| Number | Value |
|---|---|
| G1 blind solver top-1 correct (round 1) | **100/100** |
| G2 editor rejects | **0/100** |
| Referee queue | 10 cards (8 editor fix, 2 solver also_fits) |
| Verdicts (queue) | 8 editor fix taken (adroit, badger, byword, clandestine, desolate, impeccable, minutiae, rowdy), 2 keep (linchpin, sombre: also_fits is a spelling variant) |
| Outside the queue | COPIOUS (low), SNARKY, VEXED, BAMBOOZLE (medium) solved, keep; named rivals checked below, all keep |
| Clues changed by the referee | **0** (`NAT-02/referee-changed.csv` is header only; no round 2 needed) |
| G6 exceptions (solver missed a fair clue) | **0** |
| Open vocabulary flags | 0 |
| `check --lang en --batch NAT-02` after the referee pass | exit 0, no findings |

## Queued cards

| id | draft | editor | solver | final | decision | why |
|---|---|---|---|---|---|---|
| nat-adroit (A, 6) | clever and quick at handling difficult people or moments | skillful and quick at handling difficult people or moments (AMBIG) | ADROIT (high) | skillful and quick at handling difficult people or moments | editor | "clever" invites ASTUTE (A-6, sharp judgement); "skillful … handling" is ADROIT's deftness, which ASTUTE lacks. |
| nat-badger (B, 6) | to push someone with the same request again and again | to keep asking someone for something again and again (UNNATURAL) | BADGER (high) | to keep asking someone for something again and again | editor | "push" read as physical. BOTHER (B-6) means to disturb, not to ask repeatedly; "keep asking … again and again" is BADGER only. |
| nat-byword (Y contains, 6) | a name that stands for a quality: "a ___ for luxury" | a name so closely linked to a quality that it stands for it (OTHER) | BYWORD (high) | a name so closely linked to a quality that it stands for it | editor | Gap-fill is not a definition (§7). "a name" keeps SYMBOL (y at 2, 6) out; EPONYM (6, has Y) is a person's name given to a thing, not a name that stands for a quality. |
| nat-clandestine (C, 11) | kept secret and done in hiding, often as it is not allowed | secret and hidden, often because it is not allowed (UNNATURAL) | CLANDESTINE (high) | secret and hidden, often because it is not allowed | editor | "often as it is" read oddly. No C-11 rival (COVERT is 6, CONSPIRATORIAL 14). |
| nat-desolate (D, 8) | empty and lonely in a way that makes you feel sad | empty, with no life or comfort, in a way that makes you sad (AMBIG) | DESOLATE (high) | empty, with no life or comfort, in a way that makes you sad | editor | DESERTED (D-8) fits "empty"; "no comfort … makes you sad" is the bleakness DESERTED lacks (clue_tr "iç karartıcı"). |
| nat-impeccable (I, 10) | perfect, without a single fault, as with manners or taste | without any fault at all, as someone's manners or behavior (AMBIG) | IMPECCABLE (high) | without any fault at all, as someone's manners or behavior | editor | "perfect … taste" also fits IMMACULATE (I-10, mostly clean/tidy, "immaculate taste"). "manners or behavior" is IMPECCABLE's collocation (example: impeccable manners). INFALLIBLE (I-10) is about never being wrong, not manners. |
| nat-linchpin (L, 8) | the key person holding a whole group or plan together | approve | LINCHPIN (high), also_fits LYNCHPIN | unchanged | keep | LYNCHPIN is a spelling variant of the answer, not a rival (§2 "Spelling variants are not ambiguity"). |
| nat-minutiae (M, 8) | the tiny small details of something | the very small, exact details of something (UNNATURAL) | MINUTIAE (high) | the very small, exact details of something | editor | "tiny small" is redundant. No M-8 rival in the plural "details" sense. |
| nat-rowdy (R, 5) | loud, wild and ready to fight, as some crowds or fans | loud, wild and ready to fight, like some crowds of fans (UNNATURAL) | ROWDY (high) | loud, wild and ready to fight, like some crowds of fans | editor | Draft's "as some crowds" was ungrammatical. ROUGH (R-5) is not "loud"; RAUCOUS is 7. |
| nat-sombre (S, 6) | dark and gloomy in color or mood, and quite sad | approve | SOMBER (high), also_fits SOMBRE | unchanged | keep | SOMBRE is the UK spelling of the answer. SOLEMN (S-6, drafter's rival) is ruled out by "dark … in color". |

## Named rivals outside the queue (all keep)

| card | rival (same letter, length) | why the clue holds |
|---|---|---|
| nat-affable (A, 7) | AMIABLE | "very easy to start a conversation with" is AFFABLE's approachability. Solved high. |
| nat-heinous (H, 7) | HIDEOUS | "shocks everyone's sense of right" is moral, not ugliness. Solved high. |
| nat-nascent (N, 7) | NEWBORN | "just beginning to develop, like a young industry": NEWBORN is literal birth. Solved high. |
| nat-illicit (I, 7) | ILLEGAL | "not accepted" (socially), relationship sense. Solved high (see follow-ups). |
| nat-daze (Z contains, 4) | HAZE | Solver's guess2. "shocked … unable to think" is DAZE; HAZE is mist or vague memory. Solved high. |
| nat-snarky (K contains, 6) | CHEEKY / SNIPPY | "unkind … to annoy" rules out playful CHEEKY; SNIPPY (solver guess2) has no K. Solved medium. |
| nat-nettle (N, 6) | NEEDLE | "the way some plants hurt your skin" is NETTLE. Solved high. |
| nat-copious (C, 7) | CRAMMED | Solver guess2; CRAMMED means overfull, not "in very large amounts" (notes, food). Solved low, no fit: keep. |
| nat-vexed, nat-bamboozle | none | Solved medium, no other guess. |

## Rule changes (proposals for CONTENT.md; not edited)

1. **Variant spellings in `also_fits` should not queue a card.** LYNCHPIN and SOMBRE queued two cards with no other
   issue; `score` already ignores UK/US pairs for scoring, it could also skip them when building the referee queue
   (extend its variant list with LINCHPIN/LYNCHPIN-type pairs).
2. **Collocation cue beats a near-synonym rival.** For "flawless" adjectives (IMPECCABLE/IMMACULATE) name the noun
   the answer typically goes with ("manners", "behavior") rather than a generic quality ("taste").

## Owner follow-ups (card files not changed; none blocks a final clue)

| card | issue | suggestion |
|---|---|---|
| nat-vexed | Example "Immigration is a vexed issue." is political. | e.g. "Parking is a vexed issue in our town." (check the example leak rule against NAT answers). |
| nat-harrowing | Example "a harrowing story of the war" touches war. | Optional: "She told a harrowing story of the storm." |
| nat-badger | Example "your father" adds a family role. | "Don't badger them about the trip." |
| nat-illicit | Clue "as a relationship outside marriage" names a family role (clue rule: no family roles where not needed); example "an illicit affair". | Possible later clue: "secret and not accepted, as a hidden love affair" (would need round 2 and a vocabulary check). Left as is: solved high, sense is the card's own. |
| nat-sombre | Id uses UK spelling; answer is US SOMBER. Ids are never renamed (§2). | No action; note it so no one "fixes" the id. |

Status 2026-12-11: done — nat-vexed, nat-harrowing, nat-badger; open — nat-illicit (see CLEANUP-2026-12.md).
