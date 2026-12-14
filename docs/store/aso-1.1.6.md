# Store metadata 1.1.6 — ASO draft (TR + EN)

> **Superseded at 1.2 by `listing-1.2-tr.md` and `listing-1.2-en.md` (why: `conversion-1.2.md`).**
> Owner decision 2026-12-09: no store build before 1.2. Use now: Google Play (all fields) and the App Store
> promotional text. App Store name, subtitle and keywords need a version: at 1.2 use the "1.2 preview" texts for EN
> and the TR texts below.
> DRAFT for ROADMAP "Store metadata before 1.2". Counts are verified by `check-limits.py` (it reads this file too). Facts checked against
> main on 2026-12-09: 4,975 unique answers in `content/cards` (6 levels), modes Classic/Practice/Hardcore (3, 5, 7 min),
> Daily Wheel, Review Wheel, same-device duel, placement test, LGS pack free; no ads, no Pro in release
> (`FeatureFlags`); clue language in release = Turkish only (`content/meta.json`).
> Search volumes are estimates (no keyword tool); see `docs/research/ASO.md`. Swap terms after 30 days of Apple Search
> Ads popularity + Play search-term data.

## Strategy (why these texts)

1. **Search is the main source; impression → page view is ~6%.** The name/title and the first screenshot carry the
   decision. So: the highest-intent generic term goes into the title, the clue mechanic into the first line.
2. **TR: "Kelime Oyunu" replaces "Kelime Çarkı" in the title.** "ingilizce kelime oyunu" is a phrase people type;
   "kelime çarkı" is our own name for the format (estimate). "çark" moves to the subtitle / keyword field.
3. **EN: the name stays "Lexi: English Alphabet Quiz" until 1.2.** It already ranks abroad; renaming twice (now and at
   1.2) would reset that ranking twice. Only the subtitle changes, and it says **Turkish clues** so people who don't
   read Turkish skip the install instead of uninstalling and rating 1★. The global EN name comes with 1.2 (draft at
   the end, not for 1.1.6).
4. **No promises of future features** in store text (no "English clues coming soon"): reviewers reject it and it ages
   badly. Say what the build does today.
5. **No exam names except LGS** (free pack, already public in the listing). YDS/YÖKDİL is Pro and off in release.
6. Apple keyword field never repeats a word from the name or subtitle (Apple combines the three fields itself).
   Play has no keyword field: the full description is indexed, so the main phrases appear naturally 2–4 times,
   never as a list (Play policy forbids keyword stuffing).

## App Store — Turkish (tr)

**Ad (≤30)**
```
Lexi: İngilizce Kelime Oyunu
```

**Alt başlık (≤30)**
```
Harf çarkıyla öğren, ezberle
```

**Anahtar kelimeler (≤100, virgüller dahil)**
```
çark,quiz,test,seviye,cefr,a1,a2,b1,b2,c1,lgs,sözcük,alfabe,bulmaca,deyim,tekrar,defter,yarışma
```

**Tanıtım metni (≤170)**
```
Türkçe ipucunu oku, İngilizce kelimeyi bul, A'dan Z'ye çarkı bitir. A1'den ana dil seviyesine 5.000'e yakın kelime, her gün yeni Günün Çarkı.
```

**Açıklama** (no limit issue; same body as Play full description below)

## Google Play — Turkish (tr-TR)

**Başlık (≤30)**
```
Lexi: İngilizce Kelime Oyunu
```

**Kısa açıklama (≤80)**
```
Türkçe ipucu, İngilizce cevap: A–Z çarkıyla kelime ezberle. İnternetsiz oyna.
```

**Tam açıklama (≤4000)**
```
Lexi, İngilizce kelime öğrenmeyi her gün açmak isteyeceğin bir kelime oyununa dönüştürür.

NASIL OYNANIR?
Alfabenin her harfi bir soru. Türkçe ipucunu okursun, o harfle başlayan (ya da o harfi içeren) İngilizce kelimeyi bulursun ve harf tuşlarıyla yazarsın. Emin değil misin? Pas geç, bir sonraki turda geri dön. Süre dolmadan A'dan Z'ye çarkı bitir!

SEVİYENİ SEÇ: A1'DEN ANA DİLE
• A1, A2, B1, B2, C1 ve Native (deyimler, phrasal verb'ler): 5.000'e yakın İngilizce kelime
• Her seviyede resimli kategori kartları ve karışık çark; her kartta ilerlemen
• Kısa İngilizce seviye testi başlangıç seviyeni bulur

OYUN MODLARI
• Klasik – zamana karşı yarış (3, 5 ya da 7 dakika)
• Pratik – süresiz, baskısız
• Hardcore – tek hatada oyun biter
• Günün Çarkı – her gün yeni çark, herkes için aynı
• Tekrar Çarkı – zorlandığın kelimeleri yeniden oyna
• Aynı cihazda düello – arkadaşınla tek telefonda sırayla oyna

KELİME EZBERLEMENİN OYUNLU YOLU
• Her oyunun sonunda tekrar listesi
• Aralıklı tekrarlı kişisel kelime defteri
• LGS İngilizce kelime paketi (8. sınıf), ünite ünite
• Kelimenin telaffuzunu cihazının sesiyle dinle
• İstatistikler: öğrenilen kelimeler, doğruluk, seri, haftalık ilerleme, en zor harfler
• Günlük hedef, isteğe bağlı hatırlatıcılar (kelime ve anlamıyla) ve sonuçların için paylaşım kartı

JOKERLER
Takıldın mı? Joker kullan: harf aç, çeldirici tuşları temizle, örnek cümleyi gör ya da kelimeyi dinle. Jokerleri her gün ve seri yaparak kazan.

İNTERNETSİZ ÇALIŞIR
Tüm kelime içeriği cihazında. Oynamak için hesap ya da internet gerekmez.

ÜCRETSİZ, REKLAMSIZ
Lexi tamamen ücretsizdir; reklam ve uygulama içi satın alma yoktur.

GİZLİLİK
İlerlemen cihazında kalır. Hesap gerekmez. Anonim kullanım istatistikleri yalnızca onay verirsen gönderilir (Ayarlar'dan değiştirebilirsin); çökme raporları hataları düzeltmemize yardım eder. Ayrıntılar gizlilik politikamızda.

Arayüz Türkçe ve İngilizce olarak kullanılabilir.

Soru ve geri bildirim: talhabayhan.aps@gmail.com
https://talhabayhn.github.io/lexi
```
App Store description = the same text, with the last two lines replaced by the privacy/terms URL lines of
`listing-tr.md` (App Store section).

## App Store — English (en-US; copy to en-GB)

**Name (≤30)**
```
Lexi: English Alphabet Quiz
```

**Subtitle (≤30)**
```
Vocabulary game, Turkish clues
```

**Keywords (≤100 incl. commas)**
```
word,learn,flashcards,cefr,a1,a2,b1,b2,c1,level test,offline,puzzle,wheel,idioms,phrasal verbs,lgs
```

**Promotional text (≤170)**
```
Read a Turkish clue, find the English word, clear the A–Z wheel. Nearly 5,000 words from A1 to native level and a new Daily Wheel every day.
```

## Google Play — English (en-US)

**Title (≤30)**
```
Lexi: English Alphabet Quiz
```

**Short description (≤80)**
```
Turkish clue, English answer: build vocabulary with an A–Z word wheel. Offline.
```

**Full description (≤4000)**
```
Lexi turns English vocabulary into a word game you will want to open every day. It is made for Turkish speakers: every clue is in Turkish, every answer is an English word.

HOW IT WORKS
Every letter of the alphabet is a question. Read the Turkish clue, think of the English word that starts with (or contains) the current letter, and type it with the letter keys. Not sure? Pass and come back on the next lap. Clear the whole A–Z wheel before time runs out!

CHOOSE YOUR LEVEL: A1 TO NATIVE
• A1, A2, B1, B2, C1 and Native (idioms, phrasal verbs): nearly 5,000 English words
• Illustrated category cards inside each level plus a mixed wheel, with your progress on every card
• A short English level test finds your starting level

GAME MODES
• Classic – race the clock (3, 5 or 7 minutes)
• Practice – no timer, no pressure
• Hardcore – one mistake ends the game
• Daily Wheel – a new wheel every day, the same for everyone
• Review Wheel – replay the words you found hard
• Same-device duel – take turns with a friend on one phone

LEARN, NOT JUST PLAY
• Review list at the end of every game
• Personal word notebook with spaced repetition
• LGS exam word pack (8th grade English), unit by unit
• Hear each word with your device's speech voice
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

The interface is available in English and Turkish.

Questions or feedback: talhabayhan.aps@gmail.com
https://talhabayhn.github.io/lexi
```
App Store description = the same text, with the last two lines replaced by the privacy/terms URL lines of
`listing-en.md` (App Store section).

## Screenshots (1.1.6)

First three decide the page view (they show in search results). Captions, both stores:

| # | Screen | TR caption | EN caption |
|---|---|---|---|
| 1 | Game board, clue visible, wheel half solved | Türkçe ipucu, İngilizce kelime | Turkish clue, English word |
| 2 | Pick your wheel (category cards) | A1'den ana dile 6 seviye | 6 levels, A1 to native |
| 3 | Home with Daily Wheel + streak | Her gün yeni çark | A new wheel every day |
| 4 | End-of-game review + notebook | Hatalarını defterine ekle | Your mistakes become your notebook |
| 5 | Same-device duel | Arkadaşınla tek telefonda | Duel a friend on one phone |
| 6 | Stats | İlerlemeni gör | See your progress |

Use the current 1.1 screens (new Home and picker); the old v1.0 screenshots show removed UI.

## A/B plan after release

- Play store listing experiment (TR, 50/50, ≥ 7 days): short description above vs. the current one.
- Day 30: compare TR search installs before/after the title change (Play Console → Acquisition → search terms;
  App Store Connect → Sources → App Store Search). Roll back the title only if TR search installs drop > 15%.
- Apple: swap zero-impression keywords at day 30 using Search Ads popularity (free account, no spend needed).

## 1.2 preview — global EN page (do NOT submit with 1.1.6)

Submit only when EN→EN ships (Phase 6). Turkish disappears from the EN page; TR page keeps its texts.

**Superseded by `docs/store/listing-1.2-en.md`** (final 1.2 EN texts; the 1.2 name is "Lexi: English Vocabulary Game").

| Field | Draft | len |
|---|---|---|
| Name | Lexi: English Word Quiz A–Z | 27 |
| Subtitle | Guess words from clues, A1–C1 | 29 |
| Play short | Read an English clue, find the word, clear the A–Z wheel. Six levels, offline. | 78 |

Name candidates to test on Play first: "Lexi: English Word Quiz A–Z" vs. "Lexi: Vocabulary Word Game".
The clue-language line becomes "Clues in English (more languages coming)" only once a second language actually ships.

## Owner steps (store consoles)

1. App Store Connect → Lexi → 1.1.6 → App Information: TR name; version page: subtitle, keywords, promo text,
   description for tr and en-US (and en-GB if present).
2. Play Console → Store presence → Main store listing: tr-TR and en-US title, short, full description.
3. Upload the six new screenshots per language.
4. Name/title change is reviewed by Apple with the binary; Play applies it after its listing review (hours to days).
