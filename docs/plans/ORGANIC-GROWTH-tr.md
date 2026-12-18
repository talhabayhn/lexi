# Ücretsiz büyüme planı (organik, 2026-12-17)

> `GLOBAL-PLAN-tr.md` §5'in uygulama planı. Ücretli reklam kapıları (§5.2) aynen geçerli; bu belge yalnızca bütçesiz
> kanalları sıralar. Veriler: App Store Connect (yayından 2026-12-07'ye, `docs/store/conversion-1.2.md` §1), Play Console
> 90 gün (2026-12-16), Firebase genel bakış (iki platform birlikte).

## 1. Durum

| | App Store | Google Play | Anlamı |
|---|---|---|---|
| Gösterim | 1.590 | 1.760 (Kasım'dan beri düşüyor) | Toplam ~3.350; iki mağazada da aramada neredeyse yokuz. 1.2.1 İngilizce sayfa + tüm ülkeler bu havuzu açar |
| Gösterim → sayfa | **%6** (95) | **%3** (53) | Asıl sızıntı iki platformda da burada: arama sonucunda tıklanmıyoruz (ikon, başlık, puan yok) |
| Sayfa → indirme | %29 (28) | %36 (19) | Sayfa iki mağazada da iyi |
| İndirme | 28 | 20, bunun 10'u Keşfet | iOS biraz önde (~%58). Google bizi Keşfet'te deniyor; kalite sinyali (tutma, puan) bu trafiği büyütür |
| 7. gün tutma | — | 16 ilk açılıştan 1 | Firebase iki platformda da günlük 0–3 aktif kullanıcı gösteriyor; örneklem küçük ama en büyük risk bu |
| Puan | Yok denecek kadar az | Yok denecek kadar az | Arama satırında yıldız yok, tıklama düşük |
| Bütçe / gelir | Yok / yok | | Her kanal emek ister; emek darboğaz |

Sonuç: İki platformun hunisi aynı şekli taşıyor (ilk tıklama zayıf, sayfa iyi, tutma belirsiz), o yüzden kanallar
ortak. iOS indirmelerin yarısından fazlası olduğu için App Store'a özgü ücretsiz araçlar (K1: In-App Event, Custom
Product Page, Featuring nomination) önceliklidir.

Elimizdeki kozlar:
- **Reklamsız, ücretsiz, internetsiz, üyeliksiz.** Kelime oyunu kategorisinde nadir; ebeveyn ve öğretmenin en sevdiği cümle.
- **Günün Çarkı herkes için aynı** ve paylaşım kartı var (Wordle mantığı: aynı bulmaca, karşılaştırılabilir skor).
- **LGS paketi** (297 kelime, ünite ünite, ücretsiz): Türkiye'de net bir kitle ve takvim (sınav Haziran 2027).
- **1.2 ile İngilizce ipucu:** Dünyadaki İngilizce öğrenenlere (A2+) hitap ediyoruz; kısa video dünyasında en büyük
  nişlerden biri ("guess the word", "#learnenglish").
- **Hazır üretim hattı:** `tools/store-graphics` gerçek oyun görüntüsünden görsel ve video üretiyor; 5.000 kartlık içerik
  veritabanı sınırsız soru demek.

## 2. İlkeler

1. **Tekrarlanabilir kanallar hemen, tek atımlık kanallar kapıdan sonra.** Kısa video, öğretmen ağı ve mağaza içi
   özellikler her gün tekrar denenebilir, şimdi başlar. Reddit'in büyük toplulukları, Product Hunt ve basın bir kez
   kullanılır; 1.2.1'in D1/D7 verisi gelmeden harcanmaz (§5 kapısı).
2. **Emek darboğaz, otomatikleştir.** Günlük içerik elle üretilirse 2 haftada biter. Soru videoları içerik
   veritabanından otomatik üretilir; sahibin işi paylaşmak ve yorumlara cevap vermek olur.
3. **Her kanal ayrı bağlantıyla ölçülür.** App Store kampanya bağlantısı (`ct=`), Play `referrer=utm_source…`.
   30 gün sonunda getirmeyen kanal kapanır.
4. **Politika güvenliği:** Sahte ya da ödüllü yorum yok (Play ve App Store hesap kapatma sebebi); 13 yaş altına doğrudan
   hitap yok (LGS'de muhatap öğretmen ve veli); başka markaların adları (Wordle, Pasapalabra, Duolingo) başlıkta
   kullanılmaz; videolarda yalnızca platformun telifsiz müzik kütüphanesi.

## 3. Kanal analizi

Puan: etki × uygunluk ÷ emek (1–5). Sıra puana göre.

| # | Kanal | Kitle uyumu | Sahip emeği | Beklenen etki | Zaman | Puan |
|---|---|---|---|---|---|---|
| K1 | **Mağaza içi ücretsiz araçlar** (App Store In-App Event, Featuring nomination, Custom Product Page; Play Tanıtım amaçlı içerik) | Mağazada zaten arayan kişi | 1–2 saat, bir kez | Orta; In-App Event aramada ve Bugün sekmesinde ayrı kart olarak görünür | Şimdi | 5 |
| K2 | **Otomatik kısa video** (TikTok, Reels, Shorts; "Can you guess the word?" oyna-izle formatı) | Çok yüksek; dünyanın en büyük öğrenme nişi | Günde 5–10 dk (paylaş, yorum) | Yüksek ama değişken; 30 videoda format bulunur | Ocak başı | 5 |
| K3 | **Öğretmen ağı + LGS** (İngilizce öğretmenleri Instagram/Facebook/Telegram grupları, okul) | Çok yüksek (TR) | Haftada 1–2 saat | Yüksek ve kalıcı: bir öğretmen bir sınıf getirir | Ocak (yarıyıl tatili), Şubat–Haziran yoğun | 5 |
| K4 | **Ürün içi paylaşım döngüsü** (Günün Çarkı için spoilersız emoji ızgarası + gün numarası + ölçülen bağlantı) | Mevcut kullanıcılar | Geliştirme (1.2.2), tasarım gerekir | Kullanıcı tabanıyla büyür; düşük başlar, bileşik etki | 1.2.2 | 4 |
| K5 | **Türk teknoloji basını** (Webtekno, ShiftDelete, DonanımHaber vb.; "yerli geliştiriciden reklamsız oyun" haberi) | Orta–yüksek (TR) | 1 e-posta seti | Tek seferlik sıçrama + geri bağlantı | Kapıdan sonra | 4 |
| K6 | **Küçük geri bildirim toplulukları** (r/playmygame, r/IndieDev, r/AndroidGaming geliştirici başlıkları) | Düşük (geliştiriciler) ama dürüst yorum verir | 1 saat | Düşük indirme, yüksek öğrenme | Şimdi | 3 |
| K7 | **Büyük öğrenen toplulukları** (r/EnglishLearning, r/ENGLISH, ESL Facebook grupları, Discord) | Çok yüksek | Paylaşım başına 1 saat + yorumlar | Yüksek ama tek atımlık; kurallar sıkı | Kapıdan sonra | 3 |
| K8 | **Product Hunt / Show HN** | Düşük (öğrenci değil teknoloji meraklısı) | 1 gün hazırlık | Geri bağlantı, az indirme | Sonra | 2 |
| K9 | **Web sitesi SEO** (kelime ve harf sayfaları, örn. "words that start with K") | Yüksek, uzun vadede | Geliştirme | Yavaş ama bileşik | Kelime listesi kaynağı netleşince (`WORDLIST-PROVENANCE.md` açık soruları) | 2 |
| — | Ücretli reklam | — | — | — | `GLOBAL-PLAN-tr.md` §5.2 kapıları | — |

### K1 — Mağaza içi ücretsiz araçlar (ayrıntı)
- **App Store In-App Event "English clues are here"** (tür: Major Update, 1–2 hafta). Aramada uygulamanın altında ve
  etkinlik kartı olarak görünür; ayrı onaylanır, sürüm gerektirmez. Görsel 1920×1080 + 1080×1920, kısa ad ≤30, kısa
  açıklama ≤50, uzun açıklama ≤120. Sonra tekrar eden etkinlik: "Weekly Challenge: C1 wheel" (tür: Challenge).
- **Featuring nomination** (App Store Connect → Featuring → Nominations): 1.2 güncellemesi için "Yeni içerik / güncelleme"
  adaylığı. Ücretsiz; seçilme şansı düşük ama bedava bilet.
- **Custom Product Page "LGS"** (TR): LGS'ye özel ekran görüntüleri; öğretmen ve veli bağlantılarında bu sayfa kullanılır.
- **Play Tanıtım amaçlı içerik:** "Yeni: İngilizce ipuçları" (1.2) ve LGS dönemi için "LGS hazırlık" etkinliği.

### K2 — Otomatik kısa video (ayrıntı)
- **Format A, oyna-izle (günlük, otomatik):** "Can you guess these 5 words?" Her soru 3 saniye ipucu ve harf sayısı,
  geri sayım, sonra cevap harf harf. Son 3 saniye gerçek oyun görüntüsü + "Lexi, free, no ads". 9:16, 15–25 sn, yazı
  ekranda (sessiz izlenir), seviye etiketi (A2/B1/C1), merak kancası ("Only 3% get the C1 one").
- **Format B, gerçek oyun (haftada 1–2, sahip kaydı):** Son saniye heyecanı, düello, "B2 çarkını 3 dakikada bitirebilir
  misin?".
- **Diller:** Ana hesap İngilizce (global). Aynı şablon Türkçe ipucuyla TR hesaba da üretilir; ek emek sıfıra yakın.
- **Üretim:** `tools/store-graphics/social_reels.py` (gerçek uygulama ekranları: `SocialFootageCapture` testleri + `reel_engine.py`; eski düz şablon `social_video.py`; bkz. `docs/social/reels.md`). Her gün 2 video, 30 günlük kuyruk ve
  başlık/hashtag dosyası. Sahip TikTok ve Meta Business Suite'in ücretsiz zamanlayıcısıyla haftada bir yükler.
- **Ölçüt (30 gün):** Ortalama izlenme, izlenme süresi, profil ziyareti → bağlantı tıklaması → kampanya bağlantısından
  edinme. En iyi 3 video ileride ücretli reklam adayı olur.

### K3 — Öğretmen ağı + LGS (ayrıntı)
- **Öğretmen kiti:** Tek sayfa görsel (TR): "Reklamsız, ücretsiz, internetsiz LGS İngilizce kelime oyunu: ünite ünite
  297 kelime", QR kod (LGS Custom Product Page / Play bağlantısı), sınıfta nasıl kullanılır (günün çarkı yarışması).
- **Dağıtım:** Sahip İngilizce öğretmeni Facebook/Telegram gruplarına ve 10–20 öğretmen Instagram hesabına kişisel
  mesaj atar (kopyala-yapıştır değil, kısa ve samimi). Önce tanıdık öğretmenler.
- **Takvim:** Ocak sonu yarıyıl tatili ve Şubat'tan Haziran'a LGS hazırlığı.
- **Not:** Öğrenciler 13–14 yaşında; muhatap öğretmen ve veli. Öğrencilere doğrudan reklam ya da DM yok.

### K4 — Paylaşım döngüsü (ürün, 1.2.2 adayı; tasarım ve sahip kararı gerekir)
- Bugün paylaşım kartı resim + site bağlantısı. Wordle'ı büyüten şey **metin olarak yapıştırılabilen, cevabı
  vermeyen ızgara** idi: "Lexi #42 · 21/26 🟩🟩🟥⬜…" + bağlantı. WhatsApp, X ve Threads'te resimden daha kolay yayılır.
- Bağlantıya kaynak etiketi (`?src=share`) eklenir, sitedeki mağaza düğmeleri bunu kampanya parametresine taşır.
- CLAUDE.md kural 3: yeni tasarım olmadan ekran değişmez → "needs design" olarak açılır.

## 4. Sıralı plan

| Zaman | Ne | Kim |
|---|---|---|
| Bu hafta (incelemeler sürerken) | Sosyal hesap adlarını al (B9: TikTok, Instagram, YouTube; "lexi" + ek). Kampanya bağlantılarını oluştur | Sahip; bağlantı listesi Claude |
| Onaydan sonra | K1: In-App Event metni ve görseli, Featuring nomination metni, Play tanıtım içeriği | Claude hazırlar, sahip yükler |
| Ocak 1. hafta | K2: video üreteci + 30 günlük kuyruk; K6: 2 küçük toplulukta geri bildirim gönderisi | Claude üretir, sahip paylaşır |
| Ocak 2.–4. hafta | K3: öğretmen kiti + LGS Custom Product Page; ilk 20 öğretmene ulaşma | Claude kit, sahip dağıtım |
| Gün 14 (~31 Aralık) | **Kapı ölçümü** (§5) | Birlikte |
| Kapı geçerse | K7 büyük topluluklar (her biri 1 kez), K5 basın, sonra K8 | Claude taslaklar, sahip gönderir |
| Kapı geçmezse | Önce tutma: ilk oturum ve onboarding düzeltmeleri (1.2.2), tek atımlıklar bekler | Claude plan + yerel ajan |
| 1.2.2 | K4 paylaşım döngüsü (tasarım + karar) | Tasarım → geliştirme |

## 5. Kapı (tek atımlık kanallardan önce)

1.2.1 yayında ~2 hafta sonra Firebase + mağaza verisiyle:
- D1 tutma ≳ %25, D7 ≳ %8 (İngilizce ve Türkçe ipucu ayrı bakılır, `clue_lang`).
- Çökme yaşamayan kullanıcı ≥ %99,5.
- Mağazada en az birkaç gerçek puan, ortalama ≥ 4,3.
Örneklem küçükse (D1 için < 100 yeni kullanıcı) kapı "yeterli veri yok" sayılır ve kısa video + öğretmen kanalıyla veri
büyütülmeye devam edilir.

## 6. Ölçüm

- **Bağlantılar:** Her kanal ve her hesap ayrı: `ct=tiktok_en`, `ct=reels_tr`, `ct=teacher_lgs`… (App Store);
  `referrer=utm_source%3Dtiktok%26utm_campaign%3Den` (Play). Biyografi bağlantısı siteye gider, site platforma göre mağazaya.
- **Haftalık tablo** (sahip 10 dk): kanal başına gönderi, izlenme, tıklama, edinme. Claude yorumlar, gelecek haftayı
  ayarlar.
- **30. gün kararı:** Edinme başına emek en kötü olan kanal kapanır, en iyisine iki kat emek.

## 7. Riskler

| Risk | Önlem |
|---|---|
| Tutma düşükse gelen trafik boşa gider, Keşfet bizi düşürür | Kapı; tek atımlıklar bekler; tutma işi öne alınır |
| Sahip zamanı tükenir | Otomatik video, haftalık toplu yükleme, kanal sayısı en fazla 3 |
| Reddit/Facebook'ta spam damgası | Kurallar okunur, her toplulukta 1 gönderi, önce katkı, yorumlara cevap |
| Çocuklara yönelik pazarlama kuralları | LGS'de muhatap öğretmen/veli; reklam SDK'sı yok |
| Kelime listesi kaynağı (SEO sayfalarında toplu yayın) | K9, `WORDLIST-PROVENANCE.md` açık soruları kapanınca |
