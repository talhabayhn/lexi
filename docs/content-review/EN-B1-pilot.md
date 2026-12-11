# EN B1 pilot: referee pass (step 6)

Date: 2026-12-10. Rules: `docs/CONTENT.md` §2 "Clue standard (EN)", `docs/plans/PHASE3-PILOT-KIT.md`.
Inputs: draft `de84e6c9`, independent editor `editor.csv` (`a6b1f3f6`), blind solver round 1
(`B1-pilot/solver-output.csv`, Claude Code Sonnet 5.5 medium in `~/lexi-blind`, 116 rows).

## Summary

| Number | Value |
|---|---|
| G1 blind solver top-1 correct (B1, round 1) | **100/100** (UK/US spelling variants count as correct, kit §3) |
| G2 editor rejects (B1) | **0/100** |
| Editor verdicts (all 116) | 106 approve, 10 fix, 0 reject |
| Referee queue | 13 cards (10 editor fixes, 3 solver `also_fits`) |
| Clues changed by the referee | 1 (`c1-deceptive`) → round 2 (`B1-pilot/referee-changed.csv`, `solver-key-r2.csv`) |
| G6 exceptions (solver missed a fair clue) | 0 |
| `check` after the referee pass | exit 0, no findings |

The solver also missed nothing outside B1 (116/116). It saw the word pattern but no letter keys. Caveat: this solver is
another Claude model, not another family (owner decision 2026-12-09), so 100 % is less independent evidence than it
looks; the round-2 and golden-set runs should keep that in mind.

## Queued cards

| id | draft | editor | solver | final | decision | why |
|---|---|---|---|---|---|---|
| a1-grey (GRAY) | between black and white in color | approve | GREY (high); also_fits GRAY | between black and white in color | keep | Both the guess and `also_fits` are the same word in UK/US spelling; the game's keys force GRAY. No other G+4 word fits. |
| b1-brilliant | extremely clever and good at what you do | extremely smart and good at what you do (UNNATURAL) | BRILLIANT (high) | extremely smart and good at what you do | editor | "smart" is the everyday US word; same sense, no B+9 rival. |
| b1-burglar | someone who gets into homes and takes things | someone who breaks into a building to steal things (SENSE) | BURGLAR (high) | someone who breaks into a building to steal things | editor | Draft did not say it is a crime, and the example is a shop, not a home. |
| b1-criminal | a person who does very bad things, like stealing | someone who steals, hurts people or does other bad things (SENSE) | CRIMINAL (high) | someone who steals, hurts people or does other bad things | editor | Names typical crimes, so it no longer fits any bad person. "breaks the law" would be sharper but "law" is in no list (see Rule changes). |
| b1-depressed | very unhappy and without hope | feeling so sad for a long time that nothing is fun (AMBIG) | DEPRESSED (high) | feeling so sad for a long time that nothing is fun | editor | Draft fits DESPERATE (D, 9) too; "for a long time" and "nothing is fun" pin the mood sense. |
| b1-feeling | an idea inside you that is hard to explain | an idea about what will happen, with no clear reason (UNNATURAL) | FEELING (medium) | an idea about what will happen, with no clear reason | editor | Matches the hunch sense of the example; guess2 FORESEE is a verb and 7 letters by chance, no noun rival at F+7. |
| b1-kennel | a small house for a dog to sleep in | a small house or box where a dog can sleep (CULTURE) | KENNEL (high) | a small house or box where a dog can sleep | editor | Covers the US crate sense as well as the doghouse. Example sentence is UK usage (Follow-ups). |
| b1-lasagna | a baked dish of flat pasta, meat and cheese | approve | LASAGNA (high); also_fits LASAGNE | a baked dish of flat pasta, meat and cheese | keep | LASAGNE is the UK spelling of the same dish; the keys force LASAGNA. |
| b1-marriage | the life together of a husband and a wife | the life two people share after their wedding (CULTURE) | MARRIAGE (high) | the life two people share after their wedding | editor | Neutral wording, same sense; no M+8 rival. |
| b1-squeak | a short, high sound, like a mouse or an old door makes | a short, high sound that a mouse or an old door makes (UNNATURAL) | SQUEAK (high) | a short, high sound that a mouse or an old door makes | editor | Fixes the grammar. SQUEAL also matches ?Q????, but "short" and the mouse separate it. |
| b1-textbook | what students study from in class, with exercises | a printed guide that students study from in class (POS) | TEXTBOOK (high) | a printed guide that students study from in class | editor | Noun form without "what", and no "book" leak. |
| b1-veteran | someone who was a soldier many years ago | someone who was a soldier in the past (SENSE) | VETERAN (high) | someone who was a soldier in the past | editor | A veteran may have served recently; the example fixes the war sense. |
| c1-deceptive | looking different from how things really are | approve | DECEPTIVE (medium); also_fits DISTORTED | looking simple, safe or true when it really is not | **rewrite** | DISTORTED (D, 9) fits the old clue as well: a distorted image looks different from how it really is. The new clue keeps the "appearances deceive" sense (deceptively simple, a deceptive calm) and does not fit DISTORTED, DISGUISED or DECEITFUL. "seeming" was tried first but is in no list, so "looking". Round 2. |

## Exempt words (`en/defining-exempt.txt`)

None of the five words is an answer at any level, so only this file lets them into a clue.

| word | decision | reason |
|---|---|---|
| see | keep | Core A1 verb, in no list. Used by a1-sky and b1-sight; without it b1-sight would fall back to "look with your eyes", which is weaker. |
| area | keep | Core A2 noun. b1-suburb and b1-zone need it; "place" would make the zone clue vaguer. |
| part | keep | Core A1 noun (b1-northern); no simpler way to say "part of a country". |
| way | keep | Core A1 noun in "way of life" (b1-civilization); the drafter's HARD note shows "culture" and "society" are not in the lists either. |
| store | keep | US English for "shop" (b1-voucher); US usage is the standard, and SHOP being an A1 answer does not make it the better word here. |

## Follow-ups (later content task; card files not changed now)

`example_en` is the sense source for EN clues, but these examples use UK usage or a place name. Noted by the drafter
(`drafter-notes.csv`) and the editor (`editor.csv`):

| card | example_en | issue | US suggestion |
|---|---|---|---|
| b1-casual | I wear casual clothes at weekends. | UK "at weekends" | on weekends |
| b1-khaki | He wore khaki trousers to the picnic. | UK "trousers" | pants |
| b1-owe | I owe you ten pounds. | UK currency | ten dollars |
| b1-kennel | We built a wooden kennel for our new puppy. | UK sense: a wooden kennel built in the yard; US says doghouse | We bought a kennel for our new puppy. (or keep and accept both senses) |
| b1-suburb | (names London) | place name in the example; culture-neutral rule | a city without a name |
| b1-director | The director of the film is Spanish. | clue now says "movie"; "film" is fine in US English too | The director of the movie is Spanish. (optional) |

Status 2026-12-11: done — b1-casual, b1-khaki, b1-owe, b1-kennel, b1-suburb, b1-director (see CLEANUP-2026-12.md).

These cards are fine for the pilot. The examples were written before EN clues were planned, so expect more of this
in later batches; a scan for UK forms in `example_en` (trousers, pounds, at weekends, flat, holiday, queue, pavement, lorry) is
worth running before each EN batch.

## Owner sample (G4, 2026-12-10)

The owner marked 1 of 20 cards odd (`en/B1-pilot/gates.md`): G4 = 1/20, PASS. Fixed after the sample, not re-run
through the solver (neither card is in the golden set); `check` exit 0, no findings.

| id | old clue | new clue | why |
|---|---|---|---|
| b1-kingdom | a country with a queen or a royal family at its head | a country ruled by a royal family | Owner: odd. "king" is a family leak, and naming only the queen read forced; "ruled by" is the natural wording. |
| b1-director | the person who tells the actors what to do in a film | the person who tells the actors what to do in a movie | US usage ("movie"); owner request. |

## Rule changes (accepted 2026-12-10, a–f = 1–6; now in `CONTENT.md` §2 "Clue standard (EN)")

Rule 1 (a) changed on acceptance: the core-word list is `content/defining-core-en.txt`, written by us, no third-party
list (ROADMAP Phase 3), now in place; see, area, part, way and store moved there from the exempt file. Rule 4's
tooling part is done: `score` ignores an `also_fits` entry that is a UK/US spelling variant of the answer.

1. **Core-word base list for the defining vocabulary.** Today the vocabulary is "answers of lower levels" only, and
   basic words no card teaches are missing: see, area, part, way, store (exempted), and law, crime, culture,
   society, seem (all needed but unavailable in this pilot). The exempt file will grow with every batch. Proposal:
   a reviewed `tools/content-qa/data/core_words_en.txt` (A1–A2 core words that are not and will not be answers:
   irregular verbs, everyday nouns), read by `check` like the answer lists. Licensing first: build it ourselves or
   from a public-domain list (CONTENT.md §6), not from Oxford 3000/EVP. Then `defining-exempt.txt` goes back to
   one-off judgements. With "law" allowed, b1-criminal could be "someone who breaks the law, like a thief".
2. **Name the same-pattern rival.** The drafter's ambiguity question should end with a written answer: list the
   same-letter, same-length rivals (DEPRESSED/DESPERATE, SQUEAK/SQUEAL, DECEPTIVE/DISTORTED) and say which clue
   word rules each out. Both misses here were emotion or appearance adjectives defined only by degree ("very
   unhappy", "looking different").
3. **US usage applies to `example_en` too**, not only to the clue: an EN clue's sense comes from the example, and a
   UK example reads odd under a US clue (Follow-ups).
4. **Spelling variants are not ambiguity.** A UK/US variant of the answer (GREY, LASAGNE) in `also_fits` or as guess1
   does not make a clue ambiguous; `score` already counts it correct, and could also ignore such `also_fits`
   entries so these cards stop entering the referee queue (tooling, not CONTENT.md).
5. **Noun clue forms:** allow "someone who …" / "something that …" alongside "a/an/the …", and forbid "what …",
   "where …" openings (the b1-textbook POS fix). CONTENT.md lists only "a/an/the".
6. **Neutral relationships:** describe people and relationships without gender or family roles where the word does
   not need them ("two people", not "a husband and a wife"); this belongs under "Culturally neutral".
