# Store conversion plan for 1.2

> Written 2026-12-14 for the 1.2 submission. Texts: `listing-1.2-tr.md`, `listing-1.2-en.md`. Images:
> `tools/store-graphics/build.py` (store-graphics workflow → `docs/store/graphics-1.2`). Research base: `docs/research/ASO.md`.

## 1. What the data says

App Store Connect, all territories, launch to 2026-12-07 (owner's screenshot):

| Step | Count | Rate | Read |
|---|---|---|---|
| Impressions (search, browse) | 1,590 | | |
| Product page views | 95 | **6.0 %** of impressions | the leak |
| First downloads | 28 | 29 % of page views | normal for a new app |
| Conversion (impression → download) | | 2.45 % | |

Owner, both stores: about 1,600 views and about 50 downloads.

People who open the page mostly install. The loss is in the search result: 94 of 100 people who see Lexi in a
list never tap it. A search result shows only the icon, name, subtitle, rating stars and the first three screenshots
(or an app preview video), so every fix below targets those.

Second problem: 1,590 impressions in weeks is very little reach. Better keywords and the English course (1.2) widen
it; conversion work multiplies whatever reach we get.

## 2. Causes found on the current page

1. **Screenshots 1 and 2 were the same game board** (the second only adds the ×3 badge). Two of the three images in
   a search result said one thing.
2. **The game board was small**: phone frame at ~73 % of the width, clue text unreadable at search-result size.
3. **The strongest facts were missing from the images**: no ads, no account, offline. Most Turkish vocabulary apps
   are ad-heavy; "reklamsız" is a reason to choose Lexi.
4. **Home (mostly empty) was image 3**, and the English set showed "Exams · LGS English", a Turkish-only pack that
   English-clue users never see.
5. **Subtitles described, not sold**: "Harf çarkıyla öğren, ezberle" and "Vocabulary game, Turkish clues" (the
   second also tells the whole world the game is not for them, which was right before 1.2 and wrong after).
6. **EN name "English Alphabet Quiz"** probably attracts kids' ABC searches (alphabet apps for toddlers), who see a vocabulary
   game and scroll on. That is consistent with a low tap rate, though we have no search-term data to prove it.
7. **No ratings yet**: rows without stars get fewer taps. The in-app review prompt exists
   (`RequestInAppReview`), but its rules are strict, so ratings may come slowly (§6).
8. **Icon**: a plain "L" in a circle says nothing about words or a wheel. Worth testing, not worth changing blind.

## 3. What changes with 1.2 (done in the repo)

**Texts** (all limits checked by `check-limits.py`):

| Field | TR | EN |
|---|---|---|
| Name / title | Lexi: İngilizce Kelime Oyunu | **Lexi: English Vocabulary Game** (was "Lexi: English Alphabet Quiz"; owner decision 2026-12-14) |
| App Store subtitle | Reklamsız kelime ezberleme | Alphabet word quiz, no ads (keeps "alphabet" and "quiz" indexed) |
| Play short description | Türkçe ipucu, İngilizce kelime: A–Z çarkıyla ezberle. Reklamsız, internetsiz. | Guess English words from short clues on an A–Z wheel. No ads, works offline. |
| Promotional text | leads with the mechanic + no ads, then "Yeni: İngilizce ipuçları" | mechanic, 5,000 words, Daily Wheel, no ads |

Rules kept: no price words ("free", "ücretsiz") in names, subtitles, keywords or images (App Store guideline 2.3.7,
Play metadata policy; the descriptions may say it). No promises of future features. No exam names except LGS (TR).
Apple keyword fields never repeat a word of the name or subtitle.

**Images** (8 per language, both stores):

| # | TR | EN | Sells |
|---|---|---|---|
| 1 | Game board zoomed (+25 % size), badge **REKLAMSIZ · İNTERNETSİZ · ÜYELİKSİZ** | same, **NO ADS · WORKS OFFLINE · NO SIGN-UP** | the mechanic + trust |
| 2 | Level picker: "5.000'e yakın kelime, A1'den ana dile" | "Nearly 5,000 words, A1 to native" | size, every level |
| 3 | Result: "Bilemediğin kelime defterine eklenir" | "Every missed word goes to your notebook" | it teaches |
| 4–8 | streak, **the clue language choice** (onboarding step: Türkçe / English with sample clues, "İpucu dilini sen seç"), notebook, stats, jokers | streak, notebook, Home (daily + duel), stats, jokers | depth; TR shows the new option |

The English Home capture now shows no exam pack. Feature graphic subtitles mention no ads.

## 4. Owner steps at the 1.2 submission

1. EN name: **Lexi: English Vocabulary Game** (decided 2026-12-14; only 28 iOS installs rode on the old name).
2. Run **Actions → store-graphics** (commit = true) once this branch is on main; it rebuilds `graphics-1.2` from the
   4x captures (the English Home is re-captured without LGS).
3. Set the default/primary store language to English (§4b), then App Store Connect, version 1.2, tr and en-US (en-GB not needed: other English storefronts fall back to the primary language): name, subtitle, keywords, promotional text,
   description, screenshots from `iphone-6.3` (App Store Connect's single iPhone slot rejects the 6.9" files, `RELEASE.md` §9). If the app preview video is
   regenerated for 1.2 (`video.py --out docs/store/graphics-1.2` in the same workflow), upload it as the first preview: it
   autoplays in search results; set its poster frame to a game-board frame (the poster is what shows before it plays). Play: upload `play/promo-video-<lang>-1920x1080.mp4` to YouTube (unlisted, ads off)
   and paste the link per language.
4. Play Console → Main store listing, tr-TR and en-US: title, short and full description, 8 phone screenshots, feature
   graphic. Play applies listing changes after review, independently of the build.
5. Release notes: `release-notes-1.2.0.md` (its promotional text equals the listing's).

## 4b. People who have nothing to do with Turkish

A store shows the localization that matches the reader's language and falls back to the **default (primary)
language** for every other language. Lexi's Play listing default is tr-TR (Play Console release screen, 2026-11), so a
German, Spanish or Arabic reader gets the Turkish page today. Checklist for 1.2:

| Where | Before | 1.2 |
|---|---|---|
| Play default listing language | tr-TR | **en-US** (Store presence → Store listings → Main store listing → Manage translations → Change default language); tr-TR stays a translation |
| App Store primary language | check (App Information) | **English (U.S.)**; Turkish stays a localization |
| EN texts | "Turkish clues", LGS | course-neutral, no Turkish, no LGS (`listing-1.2-en.md`) |
| EN images | English clues; Home showed "LGS English" | English clues everywhere; Home without an exam pack |
| EN preview videos | Turkish clues ("mutfak") and "A Turkish clue. An English answer." | English clues (`StoreFootageCapture` WORDS_EN), English captions; written to `graphics-1.2` |
| Website (talhabayhn.github.io/lexi) EN | "Read a Turkish clue" | "Read a short clue …" (deploys on push to main: merge close to the 1.2 release) |
| App, non-TR device | English UI, onboarding offers English only (`clue-language-notes.md`) | unchanged |

Settings still lists Türkçe as one of the clue languages by its own name, as any language list does.

## 5. Tests after release (no build needed)

| When | Store | Test | Win condition |
|---|---|---|---|
| Day 0 | Play, tr-TR | Store listing experiment: icon A (current) vs B `play/icon-test-wheel-512.png` (design 13, option 2 "Mini çark") | ≥ 90 % confidence on first-time installers, ≥ 7 days |
| After the icon test | Play, tr-TR | Short description: current vs "Kelime ezberlemenin oyunlu yolu: A–Z çark, 6 seviye, reklamsız." | same |
| After that | Play, en-US | Screenshot 1 caption "Read the clue. Guess the word." vs "Learn 5,000 English words by playing" | same |
| 1.2.1 | App Store | Product Page Optimization: icon test needs the alternate icon in the binary; plan it for 1.2.1 | Apple's PPO result |

One experiment at a time per store; each change otherwise blurs the next reading.

## 6. Ratings and other levers (no build)

- **Ratings.** Rows without stars get fewer taps. `RatingPromptPolicy` asks only after 5 completed wheels (every letter
  answered), 3 days after install and after a completed wheel, at most every 120 days. That is safe but slow: with
  ~50 installs few players reach it. Day 14: compare Firebase `rating_prompt_requested` with active users; if it is near
  zero, lower it to 3 wheels / 2 days in 1.2.1 (`GAME_RULES.md` §14, engine tests first). Until then, ask friends,
  classmates and teachers who really play to rate (never incentivised: both stores forbid it).
- **Reply to every review** within 48 h, in the reviewer's language; replies show on the page.
- **App Store In-App Events** (no build): an event card ("Günün Çarkı" / "Daily Wheel", or an exam-season week) can
  show in search results and on the product page, an extra impression source. Needs a 1920×1080 card and 16:9 or 9:16
  media; plan after the listing test settles.
- **Play promo video** shows the feature graphic as its cover and plays on the listing; worth uploading for both languages.

## 7. Measure

Baseline (App Store, to 2026-12-07): page-view rate 6.0 %, page → download 29 %, conversion 2.45 %.

- Day 14 and day 30 after the listing goes live: App Store Connect → Analytics → Sources (App Store Search vs Browse)
  and Territory; Play Console → Store performance → Store listing acquisitions (search terms, countries).
- Target: page-view rate ≥ 10 % and conversion ≥ 4 % on the App Store; record results in `docs/research/ASO-LOG.md`.
- If English-speaking countries grow after 1.2, add store localizations for the top two by impressions (store text
  only; the app stays English UI + English clues) and check Apple's per-storefront extra indexed languages before
  using them as additional keyword space.
- Apple Search Ads (free account, no spend) shows keyword popularity: swap keywords with zero impressions at day 30.
