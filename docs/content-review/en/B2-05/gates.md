
## Score round 1 (2026-12-10)

- G1 blind solver top-1 correct (B2, round 1): 98/100
- G2 editor rejects (B2): 2/100
- G6 not solved in any round so far (referee exceptions needed): 2: b2-head-off b2-resign
- referee queue: 8 card(s) -> referee-queue.csv

## Score round 2 (2026-12-10)

- G1 blind solver top-1 correct (B2, round 2): 1/2 (G1 is measured on round 1)
- G2 editor rejects (B2): 2/100
- G6 not solved in any round so far (referee exceptions needed): 1: b2-head-off
- referee queue: 2 card(s) -> referee-queue-r2.csv

## Gates (2026-12-10, drafter Sonnet 5.5 high)

| gate | value | result |
|---|---|---|
| G1 blind solver top-1, round 1 (Haiku) | 98/100 (98 %) | PASS |
| G2 editor rejects (info; redraft trigger > 10) | 2/100 (head-off, hold-on: exact synonyms) | PASS |
| G3 leaks | 0 | PASS |
| G5 compiler + qa.py | compiler green, qa.py green | PASS |
| G6 referee exceptions (not solved in any round) | 1 (b2-head-off: HEAD OUT is an exact synonym in the example's sense) | PASS |
| G7 duplicates / open flags | 0 / 0 | PASS |

Batch result: **PASS** (owner decisions open: b2-head-off sense change or HEAD OUT as alternative answer; HANG ON for b2-hold-on; see EN-B2-05.md)
