# Short videos: Reels, TikTok, Shorts (EN and TR accounts)

Videos: `docs/social/videos/`, built by `python3 tools/store-graphics/social_video.py` (plan K2 in
`docs/plans/ORGANIC-GROWTH-tr.md`). All 1080 × 1920, 9:16, with the app's own sounds.

| File | What | Length |
|---|---|---|
| `<lang>-promo.mp4` | The 1.2 App Store preview (real game footage) as a Reel | 22 s |
| `<lang>-guess-<n>.mp4` | "Guess the word": 5 words, A2 to Native, letter + clue, timer, then the answer | 24 s |
| `<lang>-guess-<n>.txt` | The 5 answers and clues of that video (check before posting) | |

The EN and TR video with the same number use the same five words; EN shows the English clue, TR the Turkish clue.
More videos: `python3 tools/store-graphics/social_video.py --from 4 --count 30` (word picks are fixed per number,
so a video never changes once posted).

## Posting rules

- One video a day per account, same file to Instagram Reels, TikTok and YouTube Shorts (upload the original file;
  never a file with another app's watermark).
- Order: `promo` first, then `guess-1`, `guess-2`, `guess-3`, ...
- Cover: pick a frame where the clue shows (about 1 s in).
- Caption: the first line is the hook; at most 5 hashtags; no links (the bio link does that).
- Sound: the video has the app's sounds. On Instagram you can add a popular track at low volume (10–20 %) if the
  account type allows it.
- Answer every comment in the first hour; ask "which one got you?".
- Reels can't carry a clickable link. Right after posting: pin a comment ("Free on iPhone & Android: link in
  bio" / "iPhone ve Android'de ücretsiz: link profilde"), and share the Reel to the Story with a Link sticker
  (`tinyurl.com/...` from the bio) and keep it in a "Download" / "İndir" highlight.

## Captions

### EN account

**promo**
```
Read the clue. Guess the word. Beat the clock. ⏱️

Lexi: an A–Z word wheel for learning English. Nearly 5,000 words from A1 to native. No ads, works offline.
Free on iPhone & Android: link in bio

#learnenglish #englishvocabulary #wordgame #esl #englishwords
```

**guess-1, 2, 3, ...**
```
5 words, A2 to Native. How far can you get? 🔤

Each clue starts with the letter shown. Write your score in the comments 👇
Free on iPhone & Android: link in bio

#englishvocabulary #learnenglish #vocabularyquiz #esl #wordgame
```

### TR account

**promo**
```
İpucunu oku, kelimeyi bul, süreyi yen. ⏱️

Lexi: A'dan Z'ye harf çarkıyla İngilizce kelime oyunu. A1'den ana dile 5.000'e yakın kelime. Reklamsız, internetsiz.
iPhone ve Android'de ücretsiz: link profilde

#ingilizce #ingilizcekelime #ingilizceöğren #kelimeoyunu #lgsingilizce
```

**guess-1, 2, 3, ...**
```
5 kelime, A2'den ana dile. Nereye kadar gidebilirsin? 🔤

Harf ve Türkçe ipucu ekranda, İngilizce kelimeyi bul. Skorunu yorumlara yaz 👇
iPhone ve Android'de ücretsiz: link profilde

#ingilizce #ingilizcekelime #ingilizceöğren #kelimeoyunu #lgsingilizce
```
