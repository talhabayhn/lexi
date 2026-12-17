# Reddit (plan K6 now, K7 after the day-14 gate)

Plan: `docs/plans/ORGANIC-GROWTH-tr.md` K6/K7. Reddit punishes brand accounts and drive-by links: post as the solo
developer, one post per community, read each sidebar's rules first, and answer every comment for the first hours.

## Account

- Username: `LexiWordGameDev` (or similar; no real name needed). Email: `lexiwordgameapp@gmail.com`.
- Week 1: no links. Join the communities below and leave 2–3 genuinely helpful comments a day (answer learner
  questions, give feedback on other devs' games). New accounts with no karma are often filtered automatically.
- Profile: short bio "Solo dev of Lexi, an A–Z word wheel for learning English." Link the site in the profile only.

## Order

| When | Community | Post |
|---|---|---|
| Week 2 | r/Kotlin (and r/KotlinMultiplatform if active) | Post A: tech story |
| Week 1 (day 3–4) | r/WordGames | Post D: word-game players; the feed is mostly devs sharing their games |
| Week 2 | r/playmygame | Post B: feedback request |
| Week 3 | r/IndieDev | Post B, reworded |
| After the gate | r/EnglishLearning, r/ENGLISH, r/languagelearning (only where the rules allow, or in their promo threads) | Post C |

Attach the screenshot or `docs/social/videos/en-promo.mp4`; put store links in a comment if the community prefers.

## Post A: tech story (r/Kotlin)

Title: `I shipped a word game on iOS and Android from one Compose Multiplatform codebase: what worked and what didn't`

```
Solo dev here. Lexi is an A–Z word wheel for learning English vocabulary: each letter is a clue, you type the
word before the clock runs out. It's live on both stores, built with Kotlin Multiplatform + Compose Multiplatform
(one UI for both platforms).

Some notes from shipping it:
- Pure Kotlin game engine, deterministic (seeded RNG, no clock inside), so the same daily puzzle plays the same
  on every device and tests are cheap.
- SQLDelight with a read-only content database built at compile time from CSV (~5,000 words), plus a separate
  user database.
- Compose Multiplatform on iOS: [what surprised you: performance, fonts, text input, gestures].
- Screenshot tests with Roborazzi caught most UI regressions before they reached a phone.

Happy to answer questions about the setup. Feedback on the game itself is welcome too: [site link]
```

## Post B: feedback request (r/playmygame, r/IndieDev)

Title: `I made a free A–Z word wheel game for learning English vocabulary, looking for honest feedback`

```
Hi! Lexi is my first game: 26 letters on a wheel, a short clue for each, and one clock. Find the English word for
every letter before time runs out. Pass a hard one and come back on the next lap.

Nearly 5,000 words from A1 (beginner) to native-level idioms. No ads, no account, works offline. iOS and Android.

What I'd love feedback on:
1. Is the first game clear without reading anything?
2. Are the clues fair at your level?
3. Would you come back for the Daily Wheel?

[site link]
```

## Post D: word-game players (r/WordGames)

Title: `I made an A–Z word wheel: 26 letters, one clock. The Native level is hard even for native speakers`

Attach `docs/social/videos/en-guess-1.mp4` (or the promo). Body:

```
Hi r/WordGames! Lexi is my word game: 26 letters around a wheel, a short clue for each, and one clock. Find the
word for every letter (it starts with that letter, or contains it for the tricky ones). Stuck? Pass and come back
on the next lap.

- Daily Wheel: the same puzzle for everyone each day, so you can compare scores
- Six levels from beginner to Native (idioms, phrasal verbs, rare words)
- No ads, no account, works offline. iOS and Android, free

I'm a solo dev and would love to hear what you think, especially of the clues. Post your Daily Wheel score if you
try it! Link in the comments.
```

First comment (yours): the site link and one line on what's next.

## Post C: learners (after the gate)

Lead with value, not the app: e.g. a 26-word A–Z quiz as text in the post ("Can you get all 26? Answers in the
comments"), and mention at the end that it comes from the free game you made. Check each community's
self-promotion rule first; if it only allows promo threads, post there.
