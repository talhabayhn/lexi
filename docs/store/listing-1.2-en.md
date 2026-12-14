# Store listing 1.2 — English (global page)

> DRAFT for Phase 4 (`docs/plans/GLOBAL-PLAN-tr.md`). Submit with 1.2, when EN→EN ships. Counts are verified by
> `check-limits.py` (it reads `listing-*.md`). Replaces the "1.2 preview" table of `aso-1.1.6.md`.
> Facts on main 2026-12-11: 5,033 cards with English clues in all six levels, nearly 5,000 unique words; modes, Daily
> Wheel, review, duel, notebook, placement test unchanged; no ads, no Pro. The TR page keeps `aso-1.1.6.md`.
> The EN page never mentions Turkish: a global reader gets the course in their own terms. The picker offers Turkish to
> Turkish devices by itself.

## Decisions

- **Name (owner decision pending, `conversion-1.2.md` §3):** recommended "Lexi: English Vocabulary Game". "Alphabet"
  in the name draws kids' ABC searches that never tap (impression → page view 6%); "alphabet" and "quiz" stay indexed
  through the subtitle, so the little ranking we have is kept. If the owner keeps "Lexi: English Alphabet Quiz", use
  the "keep the name" subtitle and keywords below.
- No price words ("free") in name, subtitle, keywords or images (App Store guideline 2.3.7, Play metadata policy).
- Clue wording: "short English definitions", "American spelling". No "coming soon" language promises.
- Exam packs: none in the EN text (LGS is Turkish-only and hidden for English clues).

## App Store — English (en-US; copy to en-GB)

**Name (≤30)**
```
Lexi: English Vocabulary Game
```

**Subtitle (≤30)**
```
Alphabet word quiz, no ads
```

**Keywords (≤100 incl. commas)**
```
learn,esl,spelling,definition,cefr,a2,b1,b2,c1,flashcards,offline,puzzle,wheel,idioms,practice,test
```

If the name stays "Lexi: English Alphabet Quiz":

**Subtitle, keep the name (≤30)**
```
Vocabulary word game, no ads
```

**Keywords, keep the name (≤100 incl. commas)**
```
learn,esl,spelling,definition,cefr,a2,b1,b2,c1,flashcards,offline,puzzle,wheel,idioms,practice,test
```

**Promotional text (≤170)**
```
Read a short clue, guess the English word, clear the A–Z wheel. Nearly 5,000 words from A1 to native, a new Daily Wheel every day and no ads.
```

## Google Play — English (en-US)

**Title (≤30)**
```
Lexi: English Vocabulary Game
```
(Same name as the App Store; "Lexi: English Alphabet Quiz" if the owner keeps it.)

**Short description (≤80)**
```
Guess English words from short clues on an A–Z wheel. No ads, works offline.
```

**Full description (≤4000)**
```
Lexi turns English vocabulary into a word game you will want to open every day. No ads, no sign-up, no internet needed.

HOW IT WORKS
Every letter of the alphabet is a question. Read a short English definition, think of the word that starts with (or contains) the current letter, and type it with the letter keys. Not sure? Pass and come back on the next lap. Clear the whole A–Z wheel before time runs out!

CHOOSE YOUR LEVEL: A1 TO NATIVE
• A1, A2, B1, B2, C1 and Native (idioms, phrasal verbs): nearly 5,000 English words
• Definitions written for learners: simple words at the low levels, richer ones as you climb
• Illustrated category cards inside each level plus a mixed wheel, with your progress on every card
• A short level test finds your starting level

GAME MODES
• Classic – race the clock (3, 5 or 7 minutes)
• Practice – no timer, no pressure
• Hardcore – one mistake ends the game
• Daily Wheel – a new wheel every day, the same for everyone
• Review Wheel – replay the words you found hard
• Same-device duel – take turns with a friend on one phone

LEARN, NOT JUST PLAY
• Every word you miss goes to your personal word notebook
• Spaced repetition brings each word back at the right time until it sticks
• Hear each word with your device's speech voice
• Example sentences when you need a hint
• Stats: learned words, accuracy, streaks, weekly progress, hardest letters
• Daily goal, optional reminders that show a word and its meaning, and a share card for your results

JOKERS
Stuck? Use a joker: reveal a letter, remove distractor keys, see an example sentence or listen to the word. Earn jokers daily and with streaks.

WORKS OFFLINE
All word content is on your device. No account or internet connection needed to play.

FREE, NO ADS
Lexi is completely free, with no ads and no in-app purchases.

PRIVACY
Your progress stays on your device. No account needed. Anonymous usage statistics are sent only if you agree (change it in Settings); crash reports help us fix bugs. Details in our privacy policy.

American spelling.

Questions or feedback: talhabayhan.aps@gmail.com
https://talhabayhn.github.io/lexi
```
App Store description = the same text, with the last two lines replaced by the privacy/terms URL lines of
`listing-en.md` (App Store section).

**What's new 1.2 (≤500)**
```
Play in English only: every word now has a short English definition, so you need no other language. Choose your clue language in Settings. Long clues fit better on small phones, and many example sentences were improved.
```

## Screenshots (EN set, English clues on screen)

Store images show real app states (owner decision 2026-10-17); the EN set is captured with the clue language English.
`tools/store-graphics/build.py` SCREENS["en"]; the first three show in search results, so each sells one thing.

| # | Screen | Caption |
|---|---|---|
| 1 | Game board, zoomed, + badge "NO ADS · WORKS OFFLINE · NO SIGN-UP" | Read the clue.\nGuess the word. |
| 2 | Category picker | Nearly 5,000 words,\nA1 to native |
| 3 | Result (missed words added to the notebook) | Every missed word\ngoes to your notebook |
| 4 | Combo burst | Build streaks,\nscore more |
| 5 | Notebook (English definitions) | Spaced repetition\nmakes words stick |
| 6 | Home (Daily Wheel, two players; no exam pack) | A daily wheel and\nduels with friends |
| 7 | Stats | Watch your\nprogress grow |
| 8 | Joker sheet | Stuck?\nUse a joker |

Feature graphic (Play): "FROM A TO Z IN ENGLISH" / "Short clues, nearly 5,000 words. No ads."
