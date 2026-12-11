# EN NAT-03: referee pass (step 5)

Date: 2026-12-11. Rules: `docs/CONTENT.md` §2 "Clue standard (EN)", `docs/plans/PHASE3-PILOT-KIT.md` §2–§3, §7,
`docs/plans/PHASE3-BATCH.md`. Inputs in `docs/content-review/en/NAT-03/`: `gates.md` (round 1), `referee-queue.csv`,
`solver-output.csv`, `solver-key.csv`, `auto-checks.csv`, `editor.csv`, `drafter-notes.csv`, `drafter-input.csv`; clue
file `content/clues/en/NAT/NAT-03.csv` (editor fixes applied at `865e72c1`). Drafts quoted from commit `f5799b37`.
NAT: defining words up to B2 (enforced by `check`).

## Summary

| Number | Value |
|---|---|
| G1 blind solver top-1 correct (round 1) | **97/100** (missed: revel, tenet, vagaries) |
| G2 editor rejects | **0/100** |
| Referee queue | 15 cards (11 editor fix, 2 solver also_fits, 3 solver wrong; extol is both fix and also_fits) |
| Verdicts (queue) | 10 editor fix taken (acerbic, disconcerting, dour, enamoured, grovel, incumbent, reticent, skulk, snide, woo), 1 keep (maudlin), 4 referee rewrite (extol, revel, tenet, vagaries) |
| Outside the queue | GAUCHE, CLAMOR (medium) solved, keep; named rivals checked below, all keep |
| Clues changed by the referee | **4**: nat-extol, nat-revel, nat-tenet, nat-vagaries (`NAT-03/referee-changed.csv`; round 2 for these rows) |
| G6 exceptions (solver missed a fair clue) | **0** so far: the three misses were fair (wrong length / wrong part of speech), but each got a sharper clue for round 2 instead of an exception |
| Open vocabulary flags | 0 |
| `check --lang en --batch NAT-03` after the referee pass | exit 0, no findings |

## Queued cards

| id | draft | editor | solver | final | decision | why |
|---|---|---|---|---|---|---|
| nat-acerbic (A, 7) | harsh and sharp in a clever way, as with some humor | harsh and sharp, but clever, as a joke or comment (UNNATURAL) | ACERBIC (high) | harsh and sharp, but clever, as a joke or comment | editor | "as with some humor" read oddly. No A-7 rival (ABRASIVE is 8, ACIDIC 6). |
| nat-disconcerting (D, 13) | making you feel uneasy because it is unexpected | making you uneasy and confused because it is unexpected (AMBIG) | DISCONCERTING (high) | making you uneasy and confused because it is unexpected | editor | DISCOMFORTING (D-13) fits plain "uneasy"; "confused … unexpected" is the thrown-off sense of DISCONCERTING. |
| nat-dour (D, 4) | serious, cold and unfriendly in look and manner | serious, cold and unfriendly in looks and manner (UNNATURAL) | DOUR (high) | serious, cold and unfriendly in looks and manner | editor | Idiom fix. DULL (D-4) is boring, not cold/unfriendly. |
| nat-enamoured (E, 9) | in love with, or very keen on, a person or idea | in love with, or liking very much, a person or idea (UNNATURAL) | ENAMOURED (high), also_fits ENAMORED | in love with, or liking very much, a person or idea | editor | "keen on" is British. ENAMORED is the US spelling of the answer, not a rival. ENCHANTED (E-9) is charmed/delighted, not "in love with … an idea". Answer spelling: see follow-ups. |
| nat-extol (X contains @2, 5) | to praise very warmly, especially the good points of | to keep praising the good sides of something, as in a review (AMBIG) | EXTOL (medium), also_fits EXALT | to praise the benefits of something in speech or writing | referee | EXALT (x at 2, 5 letters) is a real rival to both versions: "praise warmly / keep praising" is EXALT's core too. "benefits" is EXTOL's collocation (extol the virtues/benefits of); EXALT praises a person or raises rank and does not take "benefits", and "in speech or writing" pins public praise. Round 2. |
| nat-grovel (G, 6) | to say sorry in a very humble way, as if on your knees | to ask for something in a very humble way, as if kneeling (SENSE) | GROVEL (high) | to ask for something in a very humble way, as if kneeling | editor | Example "grovel for my job" is begging, not apologizing. No G-6 rival. |
| nat-incumbent (I, 9) | the person who now holds an office, as in an election | the person who holds an office now, such as a mayor (UNNATURAL) | INCUMBENT (high) | the person who holds an office now, such as a mayor | editor | "as in an election" was tacked on; "a mayor" pins the political-office sense without naming a party or person. |
| nat-maudlin (M, 7) | too emotional and close to crying, often after drinking | approve | MAUDLIN (high), also_fits MAUDLINE | unchanged | keep | MAUDLINE is not an English word (misspelling), so no ambiguity. Drafter's rival MAWKISH (M-7) is sickly sentiment in art/writing; "close to crying … after drinking" is MAUDLIN. |
| nat-reticent (R, 8) | keeping quiet about something, unwilling to share facts | unwilling to talk about a certain subject, like your past (AMBIG) | RETICENT (medium) | unwilling to talk about a certain subject, like your past | editor | RESERVED (R-8) is a general quiet manner; "about a certain subject" is RETICENT's "reticent about". Medium but correct. |
| nat-revel (R, 5) | to take great delight in something, such as praise | approve | RELISH (high) | to greatly enjoy something, such as the attention you get | referee | RELISH is 6 letters, so the draft was fair (G6-eligible), but "take great delight in" reads as RELISH. "the attention you get" is the card's example ("revel in the attention"), and no other R-5 verb means "greatly enjoy". Round 2. |
| nat-skulk (K contains @2, 5) | to stay hidden and move about slowly, as if guilty | to wait or hide somewhere, as if planning something bad (AMBIG) | SKULK (high) | to wait or hide somewhere, as if planning something bad | editor | SNEAK (5, has K at 5, not 2) fit the draft's "move about"; "wait or hide" is SKULK. LURK is 4. |
| nat-snide (S, 5) | unkind in a hidden, clever way, as some comments are | making fun of someone in a hidden, unkind way (UNNATURAL) | SNIDE (high) | making fun of someone in a hidden, unkind way | editor | Tail "as some comments are" was awkward. No S-5 rival (SNARKY 6, SLY 3). |
| nat-tenet (T, 5) | one of the main beliefs a group or idea is built on | approve | TENETS (high) | a key belief or rule that a group or idea is built on | referee | Solver gave the plural of the answer (6 letters): the draft was fair (G6-eligible), but "one of the … beliefs" pulled it to the plural. "a key belief" is singular and adds "rule" (clue_tr "temel ilke"). No T-5 rival (TRUTH is not a belief a group is built on). Round 2. |
| nat-vagaries (V, 8) | sudden changes that are hard to predict, as in weather | approve | VOLATILE (high) | the odd, sudden changes no one can predict, as in weather | referee | VOLATILE is an adjective, so the draft was fair (G6-eligible). "the … changes" makes the plural noun explicit; "odd" adds the whim sense. No V-8 noun rival (VARIANCE is an amount of difference, not unpredictable changes). Round 2. |
| nat-woo (W, 3) | to try hard to gain the support of people who vote or buy | to try hard to win people's support, as in an election (UNNATURAL) | WOO (high) | to try hard to win people's support, as in an election | editor | "people who vote or buy" was clumsy. WIN (W-3) is the result, not "try hard to". Election context names no party or person. |

## Named rivals outside the queue (all keep)

| card | rival (same letter, length) | why the clue holds |
|---|---|---|
| nat-aloof (A, 5) | ALONE | "cool and distant … not joining in" is a manner. Solved high. |
| nat-appease (A, 7) | ASSUAGE | "calm angry people by giving them what they demand". Solved high. |
| nat-banal (B, 5) | BLAND | "said or done too many times" is unoriginal, not tasteless. Solved high. |
| nat-disdain (D, 7) | DISLIKE | "a proud feeling … not good enough for you". Solved high. |
| nat-fervent (F, 7) | FANATIC | "honest … for a cause" and adjective form. Solved high. |
| nat-immaculate (I, 10) | IMPECCABLE | "clean and tidy, without a single mark" (IMPECCABLE in NAT-02 is about manners). Solved high. |
| nat-jeer (J, 4) | JIBE | "laugh and shout … as a crowd". Solved high. |
| nat-feckless (K contains, 8) | RECKLESS | "weak and lazy, failing to take on duties", not risk-taking. Solved high. |
| nat-quibble (Q, 7) | QUARREL | "small details that do not matter". Solved high. |
| nat-spate (S, 5) | SPREE | "like accidents": SPREE is something people do. Solved high. |
| nat-uncouth (U, 7) | UNCIVIL | "never taught good manners". Solved high. |
| nat-underhand (U, 9) | UNETHICAL | "done in secret … behind people's backs". Solved high. |
| nat-writhe (W, 6) | WIGGLE | "wildly, as from great pain". Solved high. |
| nat-gauche (G, 6) | GAWKY (5) | Wrong length; "not sure how to behave around others" is social awkwardness. Solved medium, no other guess. |
| nat-clamour (C, 6) | OUTCRY (O) | Other letter. "loud public demand or protest by many people" is CLAMOR. Solved medium, no other guess. |
| nat-dishevelled | DISHEVELLED in guess2 | UK spelling of the answer, not a rival. |

## Owner follow-ups (card files not changed)

| card | issue | suggestion |
|---|---|---|
| nat-enamoured | Answer ENAMOURED and example "I'm not enamoured of the idea." are UK spelling; US form is ENAMORED (8 letters). US-spelling rule (§2) is broken by the card, not the clue. | **Product decision before EN ships:** change the answer to ENAMORED (length changes 9 → 8; id stays `nat-enamoured`, like `nat-sombre`) and the example to US spelling. The final clue is spelling-neutral and fits both. |
| nat-underhand | UNDERHAND is the UK form; US usage is UNDERHANDED. Example "underhand tactics". | Optional answer swap to UNDERHANDED (U, 11; clue still fits) or keep (UNDERHAND is understood in US English). Clue is fine as is. |
| nat-quibble | Example "Let's not quibble over a few pounds." uses UK money. | "Let's not quibble over a few dollars." |
| nat-pious | The word is about religion, which the clue standard keeps out; the clue cannot avoid "religion" ("devoted to religion and careful to follow its rules"). Example "Her grandmother …" also adds a family role. | Product decision: keep (clue is neutral, names no faith) or retire the card. If kept, example could be "He was a pious man who prayed every day." |
| nat-clamour, nat-dishevelled | Ids use UK spelling; answers are US CLAMOR, DISHEVELED. Ids are never renamed (§2). | No action; noted so no one "fixes" the ids. |

Status 2026-12-11: done — nat-enamoured, nat-quibble, nat-pious; closed by owner decision, unchanged — nat-underhand (see CLEANUP-2026-12.md).

## Rule changes (proposals for CONTENT.md; not edited)

1. **Singular clue for a noun that is mostly heard in the plural or in a list.** "one of the main beliefs" pulled the
   solver to TENETS; start such clues with "a …" and avoid "one of the …".
2. **Noun clues for plural-only nouns (VAGARIES, MINUTIAE) start with "the …"** so an adjective of the same length
   (VOLATILE) cannot fit a bare "sudden changes that …".
3. **Collocation over intensity for praise/criticism verbs.** EXTOL/EXALT both mean "praise highly"; name the object the
   answer typically takes ("the benefits of something") instead of a degree word ("very warmly", "keep praising").
4. **Non-words in `also_fits` (MAUDLINE) should not queue a card.** `score` could ignore also_fits entries that are one
   edit away from the answer and not in a word list, like it already ignores UK/US pairs.

## Round 2 (2026-12-11, orchestrator)

Solver round 2 on the 4 rewritten rows (`NAT-03/solver-output-r2.csv`): VAGARIES (medium), EXTOL, TENET solved;
REVEL missed again with RELISH, which has 6 letters and cannot be the R-5 answer. **G6 exception (1/3): nat-revel**,
on the referee's written reason above (the clue is fair; the solver ignored the length). Clue kept.
