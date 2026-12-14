# Store listing 1.2 — Turkish (tr / tr-TR)

> Submit with 1.2. Replaces the TR texts of `aso-1.1.6.md`. Why these texts: `conversion-1.2.md`.
> Counts are verified by `check-limits.py`. Facts on main 2026-12-14: nearly 5,000 unique words in six levels,
> Turkish and English clues (Settings > İpucu dili), modes Classic/Practice/Hardcore (3, 5, 7 min), Daily Wheel,
> Review Wheel, same-device duel, placement test, free LGS pack; no ads, no in-app purchases, no account.
> Never put price words ("ücretsiz", "bedava") in the name, subtitle, keywords or images (App Store guideline 2.3.7,
> Play metadata policy); the description may say it.

## App Store — Turkish (tr)

**Ad (≤30)**
```
Lexi: İngilizce Kelime Oyunu
```

**Alt başlık (≤30)**
```
Reklamsız kelime ezberleme
```

**Anahtar kelimeler (≤100, virgüller dahil)**
```
öğren,oyun,çark,quiz,test,seviye,a1,a2,b1,b2,c1,lgs,sözcük,alfabe,bulmaca,deyim,tekrar,ezber,sınav
```

**Tanıtım metni (≤170)**
```
Türkçe ipucunu oku, İngilizce kelimeyi bul, A'dan Z'ye çarkı bitir. Reklam yok, üyelik yok. Yeni: istersen İngilizce ipuçlarıyla oyna.
```

**Açıklama**: the Play full description below; replace its last two lines with the privacy/terms URL lines of
`listing-tr.md` (App Store section).

## Google Play — Turkish (tr-TR)

**Başlık (≤30)**
```
Lexi: İngilizce Kelime Oyunu
```

**Kısa açıklama (≤80)**
```
Türkçe ipucu, İngilizce kelime: A–Z çarkıyla ezberle. Reklamsız, internetsiz.
```

**Tam açıklama (≤4000)**
```
Lexi, İngilizce kelime ezberlemeyi her gün açmak isteyeceğin bir kelime oyununa dönüştürür. Reklam yok, üyelik yok, internet gerekmez.

NASIL OYNANIR?
Alfabenin her harfi bir soru. Türkçe ipucunu okursun, o harfle başlayan (ya da o harfi içeren) İngilizce kelimeyi bulursun ve harf tuşlarıyla yazarsın. Emin değil misin? Pas geç, bir sonraki turda geri dön. Süre dolmadan A'dan Z'ye çarkı bitir!

SEVİYENİ SEÇ: A1'DEN ANA DİLE
• A1, A2, B1, B2, C1 ve Native (deyimler, phrasal verb'ler): 5.000'e yakın İngilizce kelime
• Her seviyede resimli kategori kartları ve karışık çark; her kartta ilerlemen
• Kısa İngilizce seviye testi başlangıç seviyeni bulur
• Yeni: istersen İngilizce ipuçlarıyla oyna (Ayarlar > İpucu dili); her kelimenin kısa bir İngilizce tanımı var

OYUN MODLARI
• Klasik – zamana karşı yarış (3, 5 ya da 7 dakika)
• Pratik – süresiz, baskısız
• Hardcore – tek hatada oyun biter
• Günün Çarkı – her gün yeni çark, herkes için aynı
• Tekrar Çarkı – zorlandığın kelimeleri yeniden oyna
• Aynı cihazda düello – arkadaşınla tek telefonda sırayla oyna

KELİME EZBERLEMENİN OYUNLU YOLU
• Bilemediğin her kelime, kişisel kelime defterine eklenir
• Aralıklı tekrar: kelimeler, kalıcı olana kadar doğru zamanda geri gelir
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

## Screenshots (TR set, Turkish clues on screen)

`tools/store-graphics/build.py` SCREENS["tr"]; the first three show in search results, so each sells one thing.

| # | Screen | Caption |
|---|---|---|
| 1 | Game board, zoomed, + badge "REKLAMSIZ · İNTERNETSİZ · ÜYELİKSİZ" | Türkçe ipucunu oku,\nİngilizce kelimeyi bul |
| 2 | Category picker | 5.000'e yakın kelime,\nA1'den ana dile |
| 3 | Result (missed words added to the notebook) | Bilemediğin kelime\ndefterine eklenir |
| 4 | Combo burst | Seri yap,\npuanı katla |
| 5 | Clue language step (Türkçe / English cards with sample clues) | İpucu dilini sen seç:\nTürkçe ya da İngilizce |
| 6 | Notebook | Aralıklı tekrarla\nkalıcı öğren |
| 7 | Stats | İlerlemeni\nadım adım gör |
| 8 | Joker sheet | Takıldın mı?\nJoker kullan |

Feature graphic (Play): "A'DAN Z'YE İNGİLİZCE" / "Türkçe ipucu, İngilizce kelime. Reklamsız, internetsiz."
