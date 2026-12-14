# Lexi — game rules (engine specification)

Numbers marked ⚙ live in `GameConfig` (domain) and can be overridden by Remote Config later. Tests use these
exact defaults.

## 1. The wheel
- 26 slots, letters A–Z in order. Each slot = `(letter, rule, card)`.
- `rule`: `STARTS` ("K ile başlar") or `CONTAINS` ("içinde X geçer"). Content decides per card; Q, X, Z and
  rare letters at low levels are usually `CONTAINS`.
- Owner decision (CONTAINS only when needed): `CONTAINS` is harder, so a letter gets a `CONTAINS` card only when its
  eligible candidates (after the recently-seen filter below) hold fewer than ⚙ `minStartsCandidates = 1` `STARTS`
  cards; otherwise the pick is among its eligible `STARTS` cards only (`preferStarts`, still one `nextInt` on a list
  sorted by id). Applies to the regular, daily and review wheels and the level test (§9).
- Generation (`WheelGenerator`): for each letter pick one card from the pool (level [+ category]) using the
  seeded RNG, preferring never-seen cards, then the least recently seen (solo only — daily, duel, review and level
  test ignore history so all players get the same wheel; `GameMode.usesCardHistory`). If no card exists for a letter,
  the slot is `SKIPPED` (not shown as playable; counts as neither right nor wrong). Content validation must keep
  this at 0 for shipped levels.
- Pick: per letter A–Z, candidates = pool cards of that level (+ category unless `mixed`) and letter, sorted by
  card id (pool order never matters; card ids in a pool must be unique); drop a card whose answer is already on
  this wheel unless that leaves none (a safety net only: content validation already forbids a repeated answer
  within a level or a pack); drop recently
  seen cards unless that leaves none; keep only the `STARTS` cards when there are ≥ ⚙ `minStartsCandidates` of
  them; then keep the never-seen cards if there are any, else the ⚙ `leastRecentlySeenCandidates = 3` cards seen
  longest ago (stable by id on equal times), but never the most recently seen one while the list has others;
  `pick` = one `nextInt(size)` on the `wheel` sub-seed (§13). Recently seen = last seen within
  ⚙ `recentlySeenWindowDays = 7` (`WheelGenerator.recentlySeen(lastSeenMs, nowMs, config)`). Owner decision:
  the window stays at 7 days. History = `CardHistory(lastSeenMs, nowMs)` from `ProgressRepository.lastSeenMs()`
  (only answered cards — correct, wrong, passed — get a `lastSeenMs`, §10) and the clock, passed in (never read
  inside the generator), so the same seed + the same history give the same wheel; saved games store their cards,
  so resuming never regenerates.
- Clue language (planned, ADR 0029): a wheel uses the clue language set when it starts. Changing it in Settings
  applies from the next wheel; a saved game keeps the language it started with. The engine never sees the language.
- Rotation (owner decision: heavy players saw the same cards within days): a letter's cards are all shown
  before any of them repeats (within the `STARTS`/`CONTAINS` rule above: `CONTAINS` cards still come only when no
  eligible `STARTS` card is left); after that a card comes back only once at least `max(pool − 3, 1)` other cards
  of the letter were shown, so never twice in a row (a 2-card letter alternates, a 1-card letter repeats). With no history the steps reduce to
  the previous rule, so history-free wheels (daily, duel, level test, the goldens) are unchanged.
- Category fallback (owner decision 2026-11-12: thin categories repeated the same words every game): in a category
  wheel (not `mixed`) with history, a letter whose category cards were **all** seen recently picks from every card
  of the level for that letter instead (same steps as above, so never-seen and least recently seen cards of other
  categories win). A letter with at least one category card not seen recently keeps its own cards; history-free
  wheels are unchanged. Such a card still counts toward its own category's progress (Categories screen), while the
  session is recorded under the chosen category.
- Thin category fill (owner decision 2026-11-17: a one-card category was a one-letter game): a category wheel
  whose category cards cover at least 1 but fewer than ⚙ `minCategoryLetters = 13` letters takes, for every letter
  without a category card, the level's cards for that letter (same pick steps as above: seeded, recently seen
  dropped, `STARTS` preferred, history; a card whose answer is one of the category's own is never taken). Every
  level has all 26 letters, so such a wheel has 26 playable slots; a category card still wins its own letter. A
  category with 13 or more letters keeps a letter without category cards `SKIPPED` and is unchanged bit for bit;
  a category with no card stays empty ("no words", never started). Mixed, daily, review, pack and duel wheels are
  unchanged. Filled cards are normal answered cards (progress rows, notebook) and count toward their own
  category's progress, like the fallback above.
- Review wheel: built from SRS-due cards (any level/category); may have fewer than 26 slots (only letters that
  have due cards), in A–Z order; one card per letter, picked the same way (`STARTS` preferred). A due card whose
  answer is already on the wheel is dropped and a letter left without due cards is left out (answers are unique per
  level only, so e.g. JUNGLE can be due as A1 `U` and A2 `J`). Other due cards wait for the next review. The daily
  wheel has no such filter on purpose (it would change the shared wheel between app versions; shipped content can't
  trigger it, see `WheelGenerator.daily`).
- Exam pack wheel (M7, `WheelGenerator.pack`): pool = every card of the pack (`exam_pack_card`: its pack-only
  cards and the base/other-pack cards it references), any level and category, the whole pack (no unit choice yet).
  26 slots A–Z picked exactly like the regular wheel (recently seen avoided, `STARTS` preferred, so `CONTAINS` only
  when a letter has no eligible `STARTS` card; one `nextInt` on the `wheel` sub-seed per non-skipped letter); a letter
  without a pack card is `SKIPPED` (content keeps ≥ 5 per letter, `EXAM_PACKS.md`). Over a single-level pool it
  gives the same wheel as `generate` for the same seed.

## 2. Slot states
`TODO → CURRENT → (CORRECT | WRONG | PASSED)`; `PASSED → CURRENT` again on the next lap.
UI encoding (from design): todo = cream circle, current = black square (yellow letter, scale 1.3),
correct = blue circle, wrong = red square, passed = yellow leaf.

## 3. Turn flow
1. `Start` → first slot becomes CURRENT, timer starts (if mode has one).
2. Player fills answer slots with letter keys. When all slots are filled → automatic submit.
   - Match is case-insensitive; spaces in multi-word answers are fixed (pre-rendered gaps, no key needed).
   - Owner decision (given letter): on a `STARTS` slot the first answer cell already holds the slot letter,
     locked and drawn distinct (yellow box); on a `CONTAINS` slot the slot letter is given the same way in the cell
     of its FIRST occurrence in the answer (spaces don't count; e.g. BANANA / N ⇒ cell 2). Its key (the first key
     with that letter) is USED from the start, so the key set itself is unchanged. The player types into the other
     cells (a key fills the first empty cell, skipping the given one); Backspace never removes it; a pass keeps it;
     Reveal letter skips it; the guess is judged on the full word. Scoring, jokers,
     pass and notebook are unchanged. `GameState.prefillsFirstLetter` (STARTS) and
     `GameState.prefillsContainsLetter` (CONTAINS, added later), both set by `newGame`, mark the rules; games saved
     or recorded without a field (before that rule) replay without it, so old snapshots stay deterministic
     (`SavedGame.prefillsFirstLetter` / `prefillsContainsLetter`; golden `CLASSIC_EVENTS`, `GIVEN_LETTER_EVENTS`,
     `CONTAINS_LETTER_EVENTS`).
   - Correct → CORRECT, effects `Correct`, advance.
   - Wrong → WRONG, correct answer revealed for ⚙`revealMs = 1200`, advance.
3. `Pass` → PASSED, advance.
4. Advance = next slot clockwise that is TODO or PASSED. After Z it wraps (lap 2, 3, …) over passed slots.
5. End when: no TODO/PASSED slots left, or time is up, or (Hardcore) first WRONG, or `Forfeit`.
6. Engine decisions:
   - While a wrong answer is revealed, input is ignored and the game clock stands still (owner decision; so time
     can't run out during a reveal); the reveal ends after `revealMs` of ticks, then the engine advances
     (Hardcore: game over).
   - Owner decision: a pass clears the typed letters (they go back to their keys), so the slot comes back empty on
     the next lap. Joker effects survive the pass, because the joker was paid for and the slot can't get another
     one (§7): letters placed by Reveal letter stay locked in their cells, disabled distractor keys stay disabled,
     and the slot's joker stays used. If time runs out while it is CURRENT again, it stays PASSED (counted as
     passed and missed, §10).
   - Owner decision: `Forfeit` (give up) ends the game with reason `FORFEIT`; every remaining TODO, PASSED or
     CURRENT slot becomes WRONG (counted as wrong, listed in `missedCards`, sent to SRS as wrong, §10). SKIPPED
     slots stay skipped. Only `GameOver` is emitted (no per-letter `Wrong` effects). A forfeit before `Start`
     (duel: during the first handover) also ends the game, with the full time left.
   - Events that don't apply (input while paused/revealing, a used key, anything after game over) are ignored.

## 4. Letter keys
- Key count: `max(10, ceil(answerLetters / 5) * 5)`, capped at 15 → 2 or 3 rows of 5 (design: 5-column grid).
  Answers have 2–14 letters (`AnswerRules`).
- Keys = multiset of the answer's letters + distractors, shuffled with the slot's sub-seed.
- Distractors: letters not over-represented in the answer, weighted by English letter frequency, with ≥ 2
  "near" letters (visually/phonetically similar, e.g. C/K, I/E, V/W) when available. Deterministic.
  - Decision: distractors are distinct letters that do **not** occur in the answer, so every key is either part of
    the answer multiset or a distractor (Remove distractors disables exactly those). Always feasible: answers have
    ≤ 14 letters, so ≥ 12 letters remain.
  - Draw order (`KeyboardGenerator`, sub-seed `keys:<letter>`): first `min(2, needed, near candidates)` near
    letters, then the rest from all remaining candidates; both weighted by English letter frequency (hundredths of
    a percent, E = 1270 … Z = 7) without replacement; then answer keys + distractors are Fisher–Yates shuffled.
  - Near pairs (symmetric): CK CS CG KQ QG KX IE EY IY EA AO OU OQ UV VW UW WM MN NH BP BD DP DT TF FV FP GJ SZ
    XZ LI LR RP JY.
- Tapping a key places its letter in the first empty slot and marks the key USED; `Backspace` returns the last
  placed letter to its key (locked letters, §3 and §7, are skipped).
- Keys are never reordered during a slot.

## 5. Modes
| Mode | Timer | Scoring | Notes |
|---|---|---|---|
| Classic | ⚙ 180 s total (mode / time dialog of "Çarkını seç": 180 / 300 / 420 s, remembered; a stored 120 / 240 s falls back to 180 s; no Settings row) | yes | default |
| Practice | none | no leaderboard, still SRS | "süresiz, baskısız" |
| Hardcore | the same chosen 180 / 300 / 420 s as Classic (owner decision, video flow) | yes ×1.5 | first wrong ends the game |
| Daily | ⚙ 180 s | yes | ONE shared mixed-level wheel for all players, one scored attempt per local day, resets at local midnight, shareable |
| Review | none | no | SRS-due cards |
| Level test | ⚙ 120 s | no | adaptive, see §9 |
| Duel (hot-seat / online) | per-player clocks ⚙ 300 s each (setup: 180 / 300 / 420 s) | yes | §8 |

Practice and Hardcore in the app (M5): Practice has no clock and never times out; it scores 0 (§6), so the HUD
badge and the result header count correct answers instead, and joker point costs are shown as free (they take
nothing, §7). A Practice wheel is still stored like any other: SRS applies (§10) and it counts in the statistics
(completed wheels, streak, words per day, §11). There is no leaderboard or personal best yet; when one comes, only
`GameMode.isScored` modes submit to it. Hardcore takes the time chosen in the mode dialog like Classic
(`GameRoute.time`, else the remembered choice; a game saved before this rule keeps its 180 s), its time jokers cost seconds like Classic, and the first WRONG ends the game once its answer reveal
(⚙ `revealMs`, §3.6; the clock stands still meanwhile) is over (reason `WRONG_IN_HARDCORE`, ×1.5 on the final
total); a pass doesn't end it.
Daily in the app (M6): ONE shared mixed-level wheel for all players (26 slots, fixed distribution: A1 ×6, A2 ×5,
B1 ×5, B2 ×4, C1 ×3, NAT ×3, deterministically shuffled by seed). One scored attempt per local day, resetting at
local midnight. The attempt counts at `Start` (owner decision 2026-11-11, `DailyAttempt`): it is stored with 0 points
at `Start`, replaced with the progress so far whenever the game goes to the background and with the final result at
the end. A game killed in between (no restore) stays played for that day with the progress last stored, as if its
time had run out then (score so far, no time bonus; no session, streak or SRS update, since the game never ended).
The attempt belongs to the day its wheel was built for, so a wheel loaded at 23:59 and started at 00:01 counts for
the earlier day. Passes have no penalty in Daily mode. Rule changes to wheel generation (e.g. the `STARTS`
preference, §1) are not versioned in the daily seed: a started daily game is saved with its card ids and an
already played day is stored, so only not-yet-started days get the new wheel, the same for every player on that
app version (like a `contentVersion` change). Players on older app versions get a different wheel that day; daily
scores are only compared through share cards, so this is accepted (bump `contentVersion` with a release if
same-day parity is ever needed, e.g. for leaderboards).
Share card (M6, `ShareCardBuilder`): score = correct / playable slots (SKIPPED left out, so a review wheel scores
against fewer than 26); one cell per playable slot in wheel order (CORRECT, WRONG, PASSED; TODO/CURRENT = TIME_UP,
i.e. never answered, also after a Hardcore wrong or a forfeit). Remaining seconds round up like the result screen;
the time segment is dropped in untimed modes, the streak segment at 0 days. A Daily card shows no level. Caption:
Daily mode → Daily(correct); a completed (ALL_ANSWERED) timed wheel → Time(seconds); otherwise Streak(days) from 2
days; otherwise (decision) Score(correct, total).
Exam pack wheels (M7): Classic rules (timer = the remembered game time, scoring, jokers, SRS, history), no own
`GameMode`. Like review and daily, the game's level is its first card's and points use each card's level (§6); the
session has no category. TEKRAR OYNA plays the same pack. A Pro pack only starts with Pro (`EntitlementRepository`);
the loader refuses a locked pack even if a route reaches it.
A wheel without any playable slot (a level or category without cards) is not started in the app: the game screen
shows "no words" with a way back and records nothing (the engine's `EMPTY_WHEEL` stays as a guard).

Timer runs while the joker sheet is open (design states "Süre işlemeye devam ediyor"); stops on Pause and when
the app goes to background.

## 6. Scoring
- Correct: ⚙ `base = 10` × level multiplier (A1 1.0, A2 1.1, B1 1.2, B2 1.3, C1 1.5, NAT 1.7), rounded.
- In Daily mode, base points per correct answer are determined by the card's level: A1 5, A2 7, B1 10, B2 13, C1 16, NAT 20. Pass has no penalty.
- Streak bonus on each correct: ⚙ `+2 × (streak − 1)`, capped at +10. Combo celebrations at streak 3, 5, 10.
- Wrong / pass: 0. Passed-then-correct on a later lap: full points, but streak was broken by the pass.
- Time bonus at the end if the wheel is completed: ⚙ 1 point per remaining second.
- Hardcore ×1.5 on final total.
- Points use the card's level (review wheels mix levels); unscored modes (§5) score 0 everywhere. All rounding is
  half up. "Completed" = ended with no TODO/PASSED left (wrong answers allowed); the time bonus counts whole
  remaining seconds. Joker point costs never take the running score below 0. A wheel without playable slots ends
  at `Start` with reason `EMPTY_WHEEL` (not completed, no time bonus). With shipped content (every level covers
  A–Z) a category wheel always has at least ⚙ `minCategoryLetters` playable letters (§1 thin category fill), so the time bonus cannot be farmed by
  finishing a one-letter wheel in a second.
- Multipliers are stored as integer percentages in `GameConfig` (110 = ×1.1) so scoring is exact on every platform.

## 7. Jokers
| Joker | Effect | Cost | Limit |
|---|---|---|---|
| Harf aç (Reveal letter) | puts the correct letter into the next empty slot | ⚙ −10 s (untimed modes: −5 pts) | 1 joker per slot |
| Çeldiricileri temizle (Remove distractors) | disables all distractor keys | ⚙ −15 s (untimed modes: ⚙ −5 pts) | 1 joker per slot |
| Örnek cümle (Example) | shows example sentence with the word blanked | ⚙ −5 pts | 1 joker per slot |
| Telaffuzu dinle (Listen) | speaks the answer (TTS) | ⚙ −10 pts | 1 joker per slot; disabled at C1 and NAT |
- Inventory per joker type, persisted. Sources: start pack (2/1/3/1), daily gift +1 random, 7-day streak bonus
  +1 random, rewarded ad +1, Pro +3/day refill.
- Owner decision (free gifts, ⚙ `GameConfig.jokerGifts = JokerGiftConfig(dailyGift = 1, cap = 5,
  streakBonusEvery = 7, streakBonus = 1)`): 1 joker on the first app open of each local calendar day; inventory cap
  5 (applied per joker type, see below — to confirm with the owner); +1 bonus joker each time the streak (§11) completes 7 days.
- Engine decisions (`JokerGifts`, `GrantDailyJokers`): the cap is per joker type (the start pack already totals 7)
  and only limits gifts; each gifted joker goes to a type picked uniformly among the types below the cap (enum
  order, `SeededRandom` seeded per §13: daily gift from today's epoch day, bonus from the milestone day), re-checked
  after each pick; with every type at the cap there is no gift but the day/milestone is used up. "Local day" =
  `AppClock.epochDay` in the device time zone; the last gift day is stored and a gift is given only when today is
  after it (a clock or time zone moved back gives nothing and never lowers the stored day; moving it forward is not
  detectable offline). The streak bonus is checked at app open, not when the session is recorded: when the current
  streak (the run ending today or yesterday) has reached a multiple of 7 on a day after the last rewarded milestone
  day, one bonus is given (only the latest milestone of a run; a new run after a break counts again). So the bonus
  for day 7 arrives with the first open after that wheel (usually the next day); daily gift first, then bonus. The
  start pack is granted before the first gift. Gifts run once per cold start (splash) and are idempotent per day;
  a process kept alive across midnight gets the next gift at its next cold start. Gift inventory and bookkeeping are
  written in one `user.db` transaction (`JokerRepository.updateWallet`, table `joker_grant`).
- Jokers are not allowed in Daily (fair comparison), Duel and Level test (would distort the placement). ⚙
  `jokerFreeModes`. Owner decision: no jokers in the level test.
- Owner decision: Remove distractors costs points in untimed modes like Reveal letter (⚙
  `removeDistractorsUntimedCostPoints = 5`; 0 = free). Untimed modes are unscored today, so point costs only
  matter if one becomes scored.
- The joker sheet's "Jokerler nasıl çalışır?" help names the timed-mode costs from ⚙ `GameConfig`
  (`JokerHelpUi.from`), so a cost change needs no copy change.
- A slot answered with a joker still counts as correct but its streak bonus is 0 (the streak itself goes on).
- Owner decision: one joker per letter in total, of any type. After any joker on a slot, every further joker is
  refused for that slot, also on later laps.
- Engine decisions: Reveal letter fills the first
  cell that is empty or wrong (never the given first letter, §3, which is already right); typed letters from there on go back to their keys; the revealed letter is locked
  (Backspace skips it); filling the last cell submits. Remove distractors also returns distractor letters already
  typed, and is refused when the slot has no distractors (10-letter answers). Time jokers are refused when the
  cost is ≥ the remaining time. Inventory is part of the game state; the app persists it after `JokerApplied`.

## 8. Duel (same device; same rules online in v1.1)
- Each player has an own wheel (same level, different sub-seeds; online Race uses the same wheel) and an own
  clock that runs only on their turn.
- TV-show rule: your turn continues while you answer correctly. A **wrong** answer or a **pass** ends your turn.
- Same device: between turns show a full-screen "Sıra: <name>" handover card (prevents peeking).
- Game ends when both wheels are finished or both clocks are at 0. Winner: more correct; tie → fewer wrong;
  tie → more remaining time; else draw.
- Engine (`MatchEngine`, `MatchState`): a wrong answer ends the turn once its reveal is over; a `Tick` that runs
  past the reveal's end is cut there when the turn hands over (the rest is dropped, never charged to the outgoing
  player's clock), and spent in full when the turn stays because the other player is finished. A player whose wheel
  is finished (completed or clock at 0) hands over; when the other player is already finished, the turn stays
  without handover. The handover card is dismissed with `MatchEvent.BeginTurn`; until then nothing runs and the
  second player's game starts on their first turn. Owner decision: `Forfeit` (also during the handover, even
  before the forfeiting player's first turn) ends the whole match, the other player wins, and the forfeiting
  player's remaining letters count as wrong.
- Same-device app flow (M8.1, `feature:game` `duel`): setup with two names (owner decision: free text, trimmed, max
  ⚙ `duelNameMaxLength = 12`, empty ⇒ "1. Oyuncu"/"2. Oyuncu"; the last match's names, level and clock are kept in
  the settings), one shared level and a clock per player from ⚙ `duelClockOptionsSeconds` (owner decision,
  1.0.11: 180 / 300 default / 420 s, shown as "3 dk · 5 dk · 7 dk"). The choice reaches the match engine as the
  match config's `duelClockSeconds` (`GameConfig` rejects any other value), so same seed + clock + events ⇒ same
  match; a stored clock that is no longer offered (e.g. 150 s from before 1.0.11) falls back to 300 s. Both wheels:
  mixed category, no card history, `Seeds.derive(seed, "player:<n>")`. No jokers, no restart; nothing is recorded
  (no session, notebook, streak, last-seen). The app going to the background pauses the active clock (the pause
  dialog shows on return); system back pauses a running board and asks "Pes etmek istiyor musun?" on the handover
  card. Process death: the match is not restored — it is dropped and the app returns to Home (decision: a hot-seat
  match is short and both players are present; restoring would need a saved match log).
- Result: winner headline (or "Berabere"), the score line always, then one explanation line: fewer wrong / more time
  left when the winner was decided by a tie-break, "<name> pes etti" after a forfeit. Header reason: ÇARK TAMAM (both
  wheels completed), SÜRE BİTTİ (otherwise), PES ETTİ (forfeit; the same reason text in every mode).
  Tapping a player card opens that player's answer review (1.0.12): the cards they answered correctly, wrongly or
  passed, grouped like the solo result; letters never reached are left out. Nothing goes into the notebook.
- Race (online): same wheel, simultaneous, no turns; first to finish all slots wins, else most correct at time-up.
  Level handicap (optional room setting): each player plays own level; score = normalized points.

## 9. Level test (onboarding)
- **Staircase.** 10–14 questions (owner decision: at most 14, with early stop): start at A2; 2 correct in a row at
  a level → one level up; 1 wrong or pass → one level down; the level stays within A1…NAT. Each card is a seeded
  pick (sub-seed `level-test:<index>`) of an unasked card of the current level, preferring unused letters, then
  `STARTS` cards like the wheel (§1; `LevelTest.nextCard`). Each card is one slot of the regular engine, so it gets
  the given letter (§3). The test is never saved, so this needs no versioning.
- **End.** After 10 answers once the current level has ≥ 3 asked cards (so it can be judged), always after 14
  (`LevelTest.isFinished`). The early-stop threshold moved from 12 to 10 with the cap: it keeps the old 4-answer
  window between early stop and cap, so a test that has just changed level still has room to ask the 3 cards needed
  to judge the new level; with 12 the window would be 2 answers and most tests would just hit the cap. An
  all-correct run ends after 11 answers at NAT. If the pool has no unasked card of the current level, the test ends
  early and the result judges what was answered. The test also ends when the shared clock runs out (below).
- **Result** (`LevelTest.result`) = the highest level with ≥ 60 % correct among ≥ 3 asked cards; if none qualifies,
  the level below the start level (owner decision: A1). Answers so far count on time up; a card cut short by time
  up counts as not asked.
- **Question flow** (`LevelTestRunner`, state `LevelTestRun`). The test can't use a pre-built wheel, because each
  card depends on the previous answer: every card is one `GameEngine` game of mode `LEVEL_TEST` on a one-slot
  `Wheel` (seed = the test seed, so its keys come from `keys:<letter>` of that seed; no jokers). A correct answer
  goes straight to the next card; a wrong one waits for its answer reveal (⚙ `revealMs`, the clock stands still),
  then continues; a pass ends the card at once (no second lap, unlike a regular wheel). Each answer goes to
  `LevelTest.record` and its slot (CORRECT/WRONG/PASSED) to `LevelTestRun.asked`, which the runner keeps because
  `LevelTestAnswer` only stores `correct`. Jokers are refused (⚙ `jokerFreeModes`); `Start`, `Forfeit` and
  `UseJoker` events are ignored by the runner. Per-card `GameOver` effects are not passed on; the run is over when
  `LevelTestRun.result` is set (then `game` is null). Same seed + same pool + same events ⇒ same run.
- **Shared clock.** One ⚙ 120 s clock (`levelTestTimeLimitSeconds`) for the whole test: each card's game starts
  with the remaining time through `Start(timestampMs, remainingMs)` (§12); tick time left over after a reveal that
  ended a card is charged to the next card, so ticks stay additive. Time up mid-card ⇒ `LevelTest.result` on the
  answers so far.
- **No cards.** If the pool has no card of the start level, `LevelTestRunner.start` asks nothing:
  `LevelTestRun.isUnavailable` (no game, no result); the UI shows `leveltest_error` and falls back to the manual
  level pick.
- **Integration.** The level-test ViewModel (feature:game) owns the run: it feeds ticks and input to
  `LevelTestRunner.reduce` and renders the current card's `GameState`. Owner decisions:
  1. The test records nothing: no notebook/SRS (⚙ `srsExcludedModes` contains `LEVEL_TEST`, §10), no stats, streak,
     recently-seen history or `SessionRecord`.
  2. "Pes et" returns to LevelChoice; nothing is saved.
  3. The result card ("Seviyen: B1", COPY.md §4) shows a flavour line only for A1 (`leveltest_result_a1`) and for
     C1/NAT (`leveltest_result_high`).
  4. "{level} ile başla" saves the level and goes Home; it starts no game. "Seviyeyi değiştir" opens the picker.
  5. LevelChoice uses the design's button and label, with the COPY.md title and body (`leveltest_choice_*`).
  6. The wheel grows with each asked letter (from `asked` plus the current card); the HUD badge shows "TEST"
     instead of the card's level (DESIGN-DEBT).

## 10. SRS — Kelime Defterim (Leitner)
- Boxes 0–4 (the 4 bars in the notebook UI = box 1–4; box 0 = red/new). Intervals: box0 = today, 1 = 1 d,
  2 = 3 d, 3 = 7 d, 4 = 21 d; correct in box 4 ⇒ "mastered" (leaves due queue).
- In any game: WRONG or PASSED (never answered later) ⇒ card enters/returns to box 0 and appears in
  "Tekrar edilecekler" on the result screen. Correct in a game for a card already in the notebook ⇒ box +1.
- Review wheel: correct ⇒ box +1; wrong ⇒ box 0.
- "Zor" tab: notebook cards (box ≠ null) with `wrong` ≥ ⚙`Srs.HARD_WRONGS = 2`, most wrong first. Only WRONG answers
  count (incl. slots a `Forfeit` turned WRONG, §3); PASSED saves the word but never counts toward Hard. `wrong` is
  incremented by every recorded mode (CLASSIC, PRACTICE, HARDCORE, DAILY, REVIEW) through `FinishGame` → `Srs.update`,
  and the notebook reads the same `progress` rows; a removed card keeps its count but leaves the tab until it is
  missed again. In-app: the Hard tab shows the rule line "Words you answer wrong or pass are saved to your notebook. Words
  answered wrong 2 or more times count as Hard; passes don't count." and its empty state repeats it. "Tümü": every notebook card (box ≠ null; mastered ones last). "Tekrar": the
  due cards, most overdue first. Due count drives home & notebook badges and the review reminders; it counts only cards
  with a clue in the clue language (`CardRepository.idsWithClue`; exam-pack-only cards have no EN clue), like the tab.
  Rows show 1–4 bars = box + 1 (box 4 and mastered both 4; red at 1, yellow at 2, blue from 3). The word sheet's "Defterden çıkar" (`Srs.removeFromNotebook`)
  clears box and due day, keeps the counters; a later wrong or passed answer brings the card back into box 0.
- Review wheel (`GameMode.REVIEW`, started from the notebook as `GameRoute.review()`): the game reads the due cards at
  start, `WheelGenerator.review` builds the wheel, the game's level is the first card's level; nothing due ⇒ the game
  is abandoned (the notebook only offers it while something is due).
- Engine (`Srs`, `CardProgress`): every answered card has a progress row; only missed cards are in the notebook
  (box ≠ null). A first-time correct card stays outside the notebook. PASSED counts as missed but not as wrong.
  Wrong/passed mastered cards return to box 0. Correct for a notebook card moves it up even if it wasn't due yet.
  Results come from the final slot states (`Srs.results`); unanswered cards are left out. Owner decision: hot-seat
  duel answers don't change the notebook (⚙ `srsExcludedModes = {DUEL, LEVEL_TEST}`; level test: owner decision,
  §9): `Srs.update` returns no changes, so `seen`, `correct`, `wrong` and `lastSeenMs` stay untouched and those
  answers count neither in Stats (§11) nor in the recently-seen window (§1). Days are epoch days in the player's time zone.

## 11. Statistics
Learned words (= cards ever answered correctly), accuracy (correct / answered), longest streak (days with ≥1
completed wheel), completed wheels, words per day (last 7 days), per-level progress (learned / total), hardest
letters (lowest accuracy, min 5 attempts).
Engine (`Stats`): "words per day" = correct answers per day (all sessions); percentages are rounded half up;
hardest letters are sorted by exact accuracy, ties by letter; per-level progress needs the card totals per level.
Card-based stats read `CardProgress`, which duel and level-test answers don't touch (⚙ `srsExcludedModes`); the data layer
records no `SessionRecord` for those modes either, so streaks and words per day exclude them too.
Current streak (`Stats.currentStreak`, home and the joker streak bonus §7) = the run of consecutive streak days
ending today, or yesterday while today's wheel isn't done yet.
Daily goal (`DailyGoal`, home chip; owner decision 2026-11-11): today's count = the COMPLETED wheels of the current
local day (`completed`, the same notion as the streak; any mode except the level test, the Daily wheel counts as
one). Time-ups, forfeits, Hardcore failures and empty wheels don't count.

## 12. Engine events & effects (contract)
```
Events:  Start(timestampMs, remainingMs?) | KeyTapped(keyIndex) | Backspace | Pass | UseJoker(type) |
         Tick(elapsedMs) | Pause | Resume | Forfeit
Effects: LetterPlaced(cellIndex, letter) | Correct(letter, card, points) | Wrong(letter, card) | Passed(letter) |
         Advanced(toLetter, lap) | ComboReached(streak) | TimeWarning(secondsLeft ≤ 10, lowest per step) |
         JokerApplied(type) | TurnChanged(player) | GameOver(summary) | MatchOver(result)
Duel:    BeginTurn(timestampMs) | Play(gameEvent)   (events of the active player)
```
- `Tick.elapsedMs` is the time since the previous tick (a delta); the ViewModel produces it from its `TimeSource`.
  Ticks are additive: `Tick(a)` then `Tick(b)` gives the same state as `Tick(a + b)` (also across the reveal end,
  the warning and time up; only `TimeWarning` effects may differ, see below), so the tick interval never matters
  and saved event logs coalesce consecutive ticks (`GameEngineTickSplitTest`, ADR 0019). Ticks ≤ 0 are ignored.
- `TimeWarning(secondsLeft)`: seconds left = remaining ms rounded up. Emitted when that value drops to ≤ 10; at
  most one per transition (a big tick or a time joker that skips seconds emits only the lowest one); none at 0.
- `LetterPlaced`: cells are answer letters only (spaces are not cells). `Advanced.lap` starts at 1.
- `Start.timestampMs` is only recorded (`startedAtMs`); it never influences rules.
- `Start.remainingMs` (optional; omitted from JSON when null, so older event logs and goldens are unchanged): null =
  the mode's full limit; a value is clamped to `0..limit` and replaces it; 0 ends the game at Start with `TIME_UP`.
  Untimed modes ignore it. Used by the level test to carry its shared clock from card to card (§9).

Every rule above must have a unit test named after the rule, e.g. `pass_endsTurn_inDuel()`.

## 13. Randomness & seeds
- `SeededRandom` = SplitMix64 (reference `splitmix64.c`), own implementation; golden sequences are unit-tested.
- `nextInt(bound)` is unbiased (31-bit rejection sampling, as `java.util.Random`); shuffles are Fisher–Yates from
  the last index down (`j = nextInt(i + 1)`).
- String hashing for seeds = FNV-1a 64 over UTF-8 (`Seeds.stableHash`), never `String.hashCode()`.
- Sub-seed per purpose: `Seeds.derive(seed, purpose) = mix64(seed xor stableHash(purpose))`, always from the
  game seed (never from a stream's current position). Purposes:
  | purpose | used for |
  |---|---|
  | `wheel` | card pick per letter (`WheelGenerator`, also the review wheel) |
  | `keys:<letter>` | key set + shuffle of the slot with that letter (`KeyboardGenerator`) |
  | `level-test:<index>` | the level test's n-th card pick (`LevelTest.nextCard`) |
  | `player:<n>` | duel player n's (1-based) game seed; their `wheel` and `keys:<letter>` derive from it |
  | `joker-gift:daily` | daily joker gift type picks; base seed = today's epoch day, not a game seed (`JokerGifts`) |
  | `joker-gift:streak` | streak bonus type picks; base seed = the milestone's epoch day (`JokerGifts`) |

## 14. Rating request (ADR 0024)

The app asks the OS for its own rating prompt (Play In-App Review / `SKStoreReviewController`); there is no custom
"Enjoying Lexi?" question and no sentiment filter. `RatingPromptPolicy` + `RequestInAppReview` (pure, tested):

- >= 5 completed real games (`mode` not level test or duel; `completed` = the wheel was finished, so a forfeit, time-up
  or Hardcore failure never counts)
- >= 3 days since install (`Settings.firstLaunchMs`, set on the first splash; an upgrader's oldest game is used when
  it is older). This also means never in the first session.
- the latest real game was completed (never during or right after a failure/forfeit)
- >= 120 days since our last request (`Settings.ratingLastRequestMs`); the OS limits it as well
- asked from Home, only when the player returns from a real game, and only when the reminder pre-prompt did not open
  that time (never two prompts at once; the onboarding consent screens and the level test are not on this path)
- the request is remembered only when the OS API was invoked; analytics `rating_prompt_requested` (consent-gated)
