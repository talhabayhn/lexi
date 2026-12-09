
## Score round 1 (2026-12-10)

- G1 blind solver top-1 correct (B1, round 1): 100/100
- G2 editor rejects (B1): 0/100
- G6 not solved in any round so far (referee exceptions needed): 0
- referee queue: 13 card(s) -> referee-queue.csv

## Score round 2 (2026-12-10)

- G1 blind solver top-1 correct (B1, round 2): 0/0 (G1 is measured on round 1)
- G2 editor rejects (B1): 0/100
- G6 not solved in any round so far (referee exceptions needed): 0
- referee queue: 0 card(s) -> referee-queue-r2.csv

## Owner sample (20 random final B1 cards, seed 20261210)

| # | clue | letter | answer | odd? |
|---|---|---|---|---|
| 1 | not often; almost never | R | RARELY | no |
| 2 | always saying what is true, even when it is hard | H | HONEST | no |
| 3 | to need to pay back money to someone | O | OWE | no |
| 4 | in or to another country, far from home | contains V | OVERSEAS | no |
| 5 | feeling afraid | F | FRIGHTENED | no |
| 6 | a group of workers that fights for more pay | U | UNION | no |
| 7 | someone who steals, hurts people or does other bad things | C | CRIMINAL | no |
| 8 | to learn something by heart | contains Z | MEMORIZE | no |
| 9 | an illness you get when tiny living things enter your body | I | INFECTION | no |
| 10 | a safe place on the coast where boats stay | H | HARBOR | no |
| 11 | someone who breaks into a building to steal things | B | BURGLAR | no |
| 12 | a country with a queen or a royal family at its head | K | KINGDOM | yes |
| 13 | not common; hard to find | R | RARE | no |
| 14 | a paper you can use instead of money in a store | V | VOUCHER | no |
| 15 | a paper that shows you finished a course or passed an exam | C | CERTIFICATE | no |
| 16 | to say that you will hurt someone | T | THREATEN | no |
| 17 | a black suit a man wears to weddings and big parties | contains X | TUXEDO | no |
| 18 | someone who was a soldier in the past | V | VETERAN | no |
| 19 | the person who tells the actors what to do in a film | D | DIRECTOR | no |
| 20 | eating the right food to grow and stay healthy | N | NUTRITION | no |

## Gate report (step 8, 2026-12-10)

Round 2 (`solver-output-r2.csv`, 1 card): `c1-deceptive` solved (DECEPTIVE, high, no `also_fits`), so no card is
still wrong and no G6 exception is needed.

| # | Gate | Value | Threshold | Result |
|---|---|---|---|---|
| G1 | Blind solver top-1 correct, round 1, 100 B1 | 100/100 | ≥ 90 | PASS |
| G2 | Editor rejects, first pass, 100 B1 | 0/100 | ≤ 10 | PASS |
| G3 | Leaks, final clues (116) | 0 (`en_pilot.py check`: exit 0, no findings) | 0 | PASS |
| G4 | Owner sample: cards marked "odd" (table above) | 1/20 (card 12, KINGDOM) | ≤ 2 | PASS |
| G5 | Compiler + `qa.py` | `:tools:content-compiler:run` green (only the expected partial-EN warnings: A1 6/865, B1 100/1050, C1 5/692, NAT 5/611); `qa.py` 0 errors | green, 0 errors | PASS |
| G6 | Final solvability: referee exceptions | 0 (115 right in round 1, `c1-deceptive` right in round 2) | ≤ 3 | PASS |
| G7 | Duplicate clue in a level / unresolved vocabulary flags | 0 / 0 | 0 / 0 | PASS |

All gates pass (G4 marked by the owner 2026-12-10: only KINGDOM odd; its clue is fixed, see
`EN-B1-pilot.md` "Owner sample"). The pilot is closed.

### Golden set

`docs/content-review/en/golden-set.csv`, 50 cards, written by
`en_pilot.py golden --seed 20261210 --polysemous b1-tough,b1-link,b1-sight,b1-produce,b1-steady,b1-joint,b1-grain,b1-measure,b1-wire,b1-wrap`:
changed 11 (10 editor fixes + the referee rewrite `c1-deceptive`), contains 5, synonym 5, hard-letter 5, polysemous 5
(hand-picked list, first five not already taken), random 5, stress-A1 5, stress-C1 4, stress-NAT 5. `c1-deceptive`
counts as "changed", so stress-C1 has 4 and the B1 part has 35. Baseline for re-runs: G1 = 100 % (round 1), 0 leaks.

### Playtest

No emulator or device was attached (`adb devices` empty), so the playtest is a Roborazzi test of the game board
(`feature/game/.../EnglishClueScreenshotTest.kt`) with the five longest pilot clues (55–60 characters). Images:
`shots/` (320 × 568 at 100 % and 200 % font, 360 × 640 at 100 %). The level badge says A1 because the board fixture
is reused; only the clue matters here.

| answer | chars | 320 × 568 | 320 × 568, 200 % | 360 × 640 |
|---|---|---|---|---|
| SURGERY | 60 | cut ("…the body…") | cut | fits, 2 lines |
| OSTRICH | 58 | fits, 2 lines | fits | fits |
| INFECTION | 58 | fits, 2 lines | fits | fits |
| CERTIFICATE | 58 | cut ("…or pass…") | cut | fits |
| CRIMINAL | 57 | cut ("…bad thi…") | cut | fits |

200 % looks like 100 % because the board caps the font at 1.15×; the board never scrolls or pushes the keys. The
problem is the smallest phone only: at 320 × 568 the clue area holds two lines even at the 12sp minimum, so an English
clue of ~57+ characters with long words is cut with an ellipsis (the Turkish 58-character fixture fits because its
words are shorter). 9 of the 116 pilot clues are ≥ 55 characters, 35 are ≥ 50. Not a gate, but it needs a decision
before EN ships: either a 3rd line / smaller minimum at 320 × 568 (UI, needs design), or an EN clue cap of ~52
characters in `check` (content).

### Tooling review

`code-reviewer` on `git diff 6af014fc..HEAD -- tools/` (plus the new `golden` subcommand): APPROVE, 5 minor findings.
Fixed with tests: false UK-spelling flags (downpour, reprise, chemise, circumcise, valise), missing -ll- pairs in
UK/US scoring (labelled, modelling, fuelled …), a warning for skipped `--polysemous` ids, and the documented choices
("changed" = editor fixes + referee rewrites; G6 counts stress cards too, as the kit measures it on all final clues).
