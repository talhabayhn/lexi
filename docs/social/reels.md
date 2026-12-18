# Short videos: Reels, TikTok, Shorts (EN and TR accounts)

Two sets, all 1080 × 1920, 9:16, 30 fps, with the app's own sounds and a music bed (CC0 samples).
Real-screen reels are mastered to -14 LUFS (the level Instagram, TikTok and YouTube play at), the music is EQ'd for
phone speakers, scenes cut on the beat, and answers and callouts stay above the bottom ~420 px that the app's
caption overlay covers.

**Real-screen reels (use these).** Built from the real app: the `SocialFootageCapture` host tests record the game
and feature screens frame by frame (EN and TR), `tools/store-graphics/reel_engine.py` puts them on a branded
device card with camera moves, captions, callouts, taps and an end card, and `tools/store-graphics/social_reels.py`
holds the scripts. Output: `docs/social/reels/<lang>-<name>.mp4` (not in git: 3–12 MB each).

Rebuild: push a change to a `SocialFootageCapture.kt` (or run the `social-footage` workflow by hand) → it uploads
`footage.zip` to the draft release `social-footage-raw` (keep it: it is the source) → download and unzip it
(`gh api repos/talhabayhn/lexi/releases` for the asset id, then `gh api -H "Accept: application/octet-stream"
repos/talhabayhn/lexi/releases/assets/<id> > footage.zip`) → `python3 social_reels.py --footage <dir>
[--lang tr] [--only duel guess-1]`.

| Reel | What it shows | Length |
|---|---|---|
| `guess-1..3` | 5 words on the real board, A2 → B1 → B2 → C1 → NAT, 3-2-1 countdown, then the typed answer | 42 s |
| `duel` | Play together: Home card → names, level, time → player 1's turn → hand the phone over → player 2 → result and tie rule | 27 s |
| `notebook` | A missed word → shown answer → "saved" on the result screen → notebook list and word card (memory box) → review wheel | 21 s |
| `review` | Last letter → result header (score, streak, time) → correct / wrong / pass words with meaning and example → audio → play again or share | 18 s |
| `daily` | Daily Wheel card → one try → daily result → share card → "come back tomorrow" → streak and stats | 21 s |
| `settings` | Sound, vibration, pronunciation → clue language with live preview → daily reminder → daily goal and accent | 20 s |
| `levels` | 6 levels and topic wheels → Classic and Hardcore → NAT → level test → "start at your level" | 23 s |
| `jokers` | The joker sheet: reveal a letter, clear the decoys, example sentence → example sentence in the clue card | 12 s |
| `exams` (TR only) | LGS: Home "Sınavlar" → LGS İngilizce pack | 10 s |

Old set (plain template, replaced): `docs/social/videos/<lang>-promo.mp4` (the 1.2 App Store preview, still fine
as a Reel) and `<lang>-guess-<n>.mp4` from `tools/store-graphics/social_video.py`.

Suggested order (one a day per account): `duel`, `guess-1`, `notebook`, `daily`, `guess-2`, `jokers`, `levels`
(TR: `exams` here), `guess-3`, `review`, `settings`. Feature reels sell the app; guess reels pull reach.

## Posting rules

- One video a day per account, same file to Instagram Reels, TikTok and YouTube Shorts (upload the original file;
  never a file with another app's watermark).
- Cover: the first frame (the caption is the hook); for guess reels a frame where the clue shows.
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

**duel**
```
One phone, two players, one word duel. ⚔️

Each player gets their own wheel and their own clock. Right answer? Keep going. Wrong or pass? Hand the phone over. Most correct wins, and a tie goes to fewer mistakes. Who are you challenging?
Free on iPhone & Android: link in bio

#wordgame #gamenight #learnenglish #englishvocabulary #esl
```

**notebook**
```
Every word you miss gets saved. 📒

Lexi writes it into your notebook with its meaning and an example sentence, then brings it back right before you forget it. Your own review wheel, made of your own mistakes.
Free on iPhone & Android: link in bio

#vocabulary #learnenglish #spacedrepetition #esl #studytips
```

**review**
```
The game ends. The learning doesn't. ✅

After every wheel: your score, every word with its meaning and an example sentence, and the pronunciation one tap away.
Free on iPhone & Android: link in bio

#learnenglish #englishvocabulary #esl #englishwords #wordgame
```

**daily**
```
Same 26 words for everyone, every day. 🗓️

The Daily Wheel: one try a day, mixed levels from A1 to Native. Share your card (no spoilers) and see who scored more. What was your score today?
Free on iPhone & Android: link in bio

#dailychallenge #wordgame #learnenglish #englishvocabulary #esl
```

**settings**
```
Make it yours. ⚙️

English or Turkish clues with a live preview, a daily reminder at the time you pick (with a word to learn), a daily goal, US or UK pronunciation, sound and vibration.
Free on iPhone & Android: link in bio

#learnenglish #englishvocabulary #esl #studywithme #wordgame
```

**levels**
```
A1 to Native: where do you land? 🎯

6 levels and topic wheels. Classic, or Hardcore where one mistake ends the game. NAT is hard even for native speakers. Not sure where to start? Take the level test.
Free on iPhone & Android: link in bio

#englishlevel #learnenglish #englishvocabulary #esl #wordgame
```

**jokers**
```
Stuck on a word? Use a joker. 🃏

Reveal a letter, clear the decoy keys, or see the word in an example sentence. Each one costs a few seconds or points, so use them wisely.
Free on iPhone & Android: link in bio

#wordgame #learnenglish #englishvocabulary #esl #puzzlegame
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

**duel**
```
Tek telefon, iki kişi, kelime düellosu. ⚔️

Herkesin kendi çarkı, kendi süresi var. Doğru bildikçe sıra sende; yanlış ya da pas yaparsan telefonu arkadaşına verirsin. En çok doğru yapan kazanır, eşitlikte yanlışı az olan. Kimi düelloya çağırıyorsun? Etiketle 👇
iPhone ve Android'de ücretsiz: link profilde

#ingilizce #kelimeoyunu #ingilizcekelime #arkadaşlarlaoyun #ingilizceöğren
```

**notebook**
```
Bilemediğin her kelime kaydedilir. 📒

Lexi kelimeyi anlamı ve örnek cümlesiyle defterine yazar, unutmak üzereyken tekrar karşına çıkarır. Kendi hatalarından oluşan tekrar çarkın hazır.
iPhone ve Android'de ücretsiz: link profilde

#ingilizcekelime #ingilizceöğren #kelimeezberleme #ingilizce #lgsingilizce
```

**review**
```
Oyun biter, öğrenme bitmez. ✅

Her çarkın sonunda puanın, her kelimenin Türkçe anlamı ve örnek cümlesi, bir dokunuşla telaffuzu.
iPhone ve Android'de ücretsiz: link profilde

#ingilizce #ingilizcekelime #ingilizceöğren #kelimeoyunu #lgsingilizce
```

**daily**
```
Herkese aynı 26 kelime, her gün. 🗓️

Günün Çarkı: günde tek hak, A1'den ana dile karışık seviye. Kartını paylaş (kelimeler gizli) ve kim daha çok yaptı gör. Bugün kaç puan yaptın?
iPhone ve Android'de ücretsiz: link profilde

#ingilizce #kelimeoyunu #günlükbulmaca #ingilizcekelime #ingilizceöğren
```

**settings**
```
Sana göre ayarla. ⚙️

Türkçe ya da İngilizce ipucu (canlı önizlemeli), seçtiğin saatte günlük hatırlatma (içinde bir kelimeyle), günlük hedef, US ya da UK telaffuz, ses ve titreşim.
iPhone ve Android'de ücretsiz: link profilde

#ingilizce #ingilizceöğren #ingilizcekelime #kelimeoyunu #lgsingilizce
```

**levels**
```
A1'den ana dile: sen hangi seviyedesin? 🎯

6 seviye, konu konu çarklar. Klasik mod ya da tek yanlışta biten Hardcore. NAT seviyesi ana dili İngilizce olanları bile zorlar. Emin değilsen seviye testini çöz.
iPhone ve Android'de ücretsiz: link profilde

#ingilizceseviye #ingilizce #ingilizcekelime #ingilizceöğren #kelimeoyunu
```

**jokers**
```
Takıldın mı? Joker kullan. 🃏

Harf aç, çeldirici tuşları temizle ya da kelimeyi örnek cümlede gör. Her jokerin bedeli birkaç saniye ya da puan; dikkatli kullan.
iPhone ve Android'de ücretsiz: link profilde

#ingilizce #kelimeoyunu #ingilizcekelime #ingilizceöğren #bulmaca
```

**exams**
```
LGS İngilizce kelimeleri, oyun gibi. 📚

LGS İngilizce paketi: 8. sınıf kelimeleri ünite ünite, harf çarkında. Her gün birkaç çark, sınava kadar kelime eksiği kalmasın. Öğretmenler ve veliler, kaydedin 🔖
iPhone ve Android'de ücretsiz: link profilde

#lgs #lgsingilizce #8sınıf #ingilizcekelime #lgs2027
```
