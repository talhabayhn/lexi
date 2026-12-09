# Lexi Global Planı: İngilizce ipucu modu ve küresel büyüme

Taslak, 9 Aralık 2026. Sahibin onayını bekliyor. Onaylanınca İngilizce ADR, ROADMAP ve CONTENT.md'ye işlenecek.

---

## 0. Özet

**Tez:** Lexi'nin oyun motoru, veri modeli ve arayüzü dile bağlı değil. Türkçe bağımlılığı yalnızca **içerik**
(`clue_tr`, `example_tr`) ile bir avuç sabitlenmiş kod noktasında. Veritabanı ipuçlarını en baştan dile göre
tutuyor (`clue(card_id, lang, …)`). Yani bu bir yeniden yazım değil: **içerik + ayar + birkaç ekran** işi.

**Yapılacak sıra:**
1. **EN→EN modu**: İpucu İngilizce tanım, cevap İngilizce, **6 seviyenin hepsinde**. Türkçe bilmeyen biri uygulamayı
   baştan sona kullanabilecek. Türk kullanıcıya da "İngilizce ipucu" seçeneği olarak sunulacak.
2. **Gelir modeli**: Ücretli reklamdan **önce** canlıda olmalı (Pro abonelik ve/veya ödüllü reklam).
3. **Global lansman**: Önce organik (TikTok/Reels/Shorts), sonra veriye göre ölçülü ücretli reklam.
4. **X→EN** (İspanyolca, Portekizce… ipucu): Lansman verisine göre hangi dil önce gelecek, ona karar verilir.
5. **EN→X** (İngilizce dışındaki dilleri öğretmek): Ayrı ürün sayılacak büyüklükte bir iş. En az 6 ay sonra
   ayrıca değerlendirilir.

**Tahmini süre:** EN→EN modunun mağazaya çıkması **8–10 hafta** (Şubat–Mart 2027). Belirleyici olan kod değil,
içerik kalitesi (~4.990 kart).

---

## 1. Mevcut durum (ölçülen gerçekler)

| Konu | Durum |
|---|---|
| İndirme (App Store, ~5 Kasım'dan beri) | 28 ilk indirme. **%18'i yurt dışından** (AU, CA, FR, DE, US), hiç tanıtım yapılmadan |
| Kaynak | En büyük kaynak App Store araması, ardından App Referrer (paylaşımlar) |
| Huni | 1.590 gösterim → 95 sayfa görüntüleme (**%6, zayıf**) → 28 indirme (sayfa açanların ~%30'u, iyi) |
| İçerik | A1 865 · A2 940 · B1 1.050 · B2 842 · C1 683 · NAT 611 = **4.991 kart**. Her kartta `example_en` var |
| Mimari hazırlık | `clue` tablosu dile göre anahtarlanmış. `ClueLanguage` enum'u var ama sadece `TR` |
| Bilinen Türkçe bağımlılıkları | ADR 0022'de listelenmiş: compiler (`clue_tr`, `CLUE_LANG_TR`, Türkçe blocklist, `TextMatch` Türkçe locale), `ContentRepositories` varsayılan TR, `Card` dokümanı, `category.name_tr/en` + `Locale == "tr"` dalı (Kategoriler ve Defter), Defter aramasında Türkçe i/ı katlaması, Ayarlar'da sabit "Türkçe" satırı, `AppLanguage` TR/EN |
| Türkiye'ye özel özellikler | LGS paketi. "Yakında" listesi: YDS, YÖKDİL, YKS-DİL (Türkiye) ve TOEFL, IELTS (global) |
| Gelir | **Yok.** Reklam yok, satın alma yok. RevenueCat, AdMob ve Global diller Kasım'da "ödeme/vergi durumu netleşene kadar" ertelendi |
| Ölçüm | Firebase Analytics (izinli). Olaylarda **ipucu dili boyutu yok**. Ülke bilgisini Firebase kendisi ekliyor |
| Yazım | Cevaplar ABD yazımında (COLOR, FAVORITE, CENTER) |
| Kültürel bağlam | 162 örnek cümlede (%3) Ankara, Ali gibi Türk isim ve yer adları geçiyor |

---

## 2. Stratejik kararlar (önerimle birlikte)

### K1. Sıra: önce EN→EN, sonra X→EN
ADR 0022 önce X→EN diyordu. **Değiştirelim.** EN→EN tek bir içerik setiyle *bütün* yabancı pazarı açar ve
Türk kullanıcıya ileri seviye mod olarak da değer katar. X→EN dilleri ise tek tek pazar açar ve her biri için
ana dili o olan bir kontrolcü gerekir. Hangi dilin önce geleceğine lansman verisi (ülke dağılımı) karar versin.

### K2. Kapsam: 6 seviyenin hepsi (A1 dahil)
Önceki önerimde "sadece B1+" demiştim. Global büyüme hedefi için **bunu geri alıyorum**:
- Reklamla gelen bir kullanıcının A1 seçip "bu seviye senin dilinde yok" görmesi, ürünün eksik olduğunu düşündürür.
- Öğrenici sözlükleri (learner's dictionary) A1 kelimelerini zaten basit İngilizceyle tanımlıyor.
  Kural şu olacak: **A1–A2 tanımları sadece A1 seviyesinde kelimelerle yazılır** (tanımlama sözlüğü, aşağıda §4.2).
- Hedef kitle mesajı ise dürüst olacak: pazarlama **A2+ öğrencileri** hedefler. Hiç İngilizce bilmeyen biri zaten
  İngilizce arayüzlü bir uygulama kullanamaz. O kitleyi X→EN adımı kapsayacak.
- Mevcut kural korunur: Bir ipucu dili ancak **gönderilen her seviyede kapsama testini geçince** yayına çıkar.

### K3. İçerik kaynağı: kendi yazdığımız tanımlar
- Oxford, Cambridge, Merriam-Webster, Collins, Longman tanımları **kopyalanmaz** (telif hakkı).
- Wiktionary (CC BY-SA, paylaşım zorunluluğu getirir) ve WordNet (stil ve kalite uygun değil) de kullanılmaz.
- Yöntem: Yapay zekâ taslak yazar → otomatik kalite kontrol → **ana dili İngilizce olan kontrolcü** + sahibin
  örneklem kontrolü. Bu şekilde içerik tamamen bize ait olur ve ileride savunulabilir.

### K4. İki ayrı dil ayarı: arayüz dili ve ipucu dili
- **İlk açılış:** Cihaz dili `tr` ise arayüz TR, ipucu TR. Değilse arayüz EN, ipucu EN.
- İki ayar birbirinden bağımsız. Türk kullanıcı arayüz TR + ipucu EN seçebilir (ileri seviye modu).
- İpucu dilini değiştirmek **bir sonraki çarktan** itibaren geçerli olur. Yarım kalan oyun kendi diliyle devam eder.
  Bunu kodda doğrulamak gerekiyor (bkz. R6).

### K5. Türkiye'ye özel özellikler dile göre gizlenir
- İpucu dili TR değilse **LGS paketi ve YDS, YÖKDİL, YKS-DİL "Yakında" satırları** görünmez.
  TOEFL ve IELTS satırları görünür.
- İngilizce modda `example_translation` boştur: Örnek cümlenin çeviri satırı gösterilmez.
  Defterde Türkçe anlamın yerine İngilizce tanım görünür.

### K6. Gelir modeli, ücretli reklamdan önce canlıda olmalı (kritik yol)
Uygulama tamamen ücretsiz, reklamsız ve satın alma yok. Bu durumda ücretli reklamla gelen **her indirme net zarar**.
Ödeme/vergi engelinin (Kasım'da ertelenmişti) çözülmesi artık global planın **kritik yolunda**. Öneri:
- **Pro abonelik** (RevenueCat, ROADMAP'te zaten tanımlı): sınırsız tekrar çarkı, +3 joker, TOEFL/IELTS paketleri.
- **Ödüllü reklam** (+1 joker, UMP onayı ile): Abonelik almayanlardan da gelir sağlar.
- Ücretsiz deneyim bozulmamalı. Tutundurma (retention) ilk sırada.

Organik büyüme (TikTok/Reels) ise gelir modeli olmadan da başlayabilir; ödemeye bağlı değil.

### K7. Marka ve yasal konular
- "Lexi" adıyla çok sayıda uygulama var. Global lansmandan önce **ABD (USPTO) ve AB (EUIPO) marka araması** yapılmalı.
  TÜRKPATENT kontrolü zaten beklemede. Mağaza adı ("Lexi: English Alphabet Quiz") kalabilir.
- Gizlilik politikası İngilizce sürümüyle global için yeterli. GDPR (AB) için Firebase izin akışı zaten var.
- Kod tarafı yeni bir SDK eklemiyor. Bu yüzden Play Data safety ve App Privacy beyanları değişmiyor.
  Ama ileride reklam SDK'sı eklenirse (K6) beyanlar güncellenmeli (CLAUDE.md kural 11).

### K8. Yazım farkı (ABD/İngiltere)
Cevaplar ABD yazımında kalır. Hücre sayısı ve klavye zaten doğru yazımı dayatıyor (COLOR 5 hücre).
Sadece mağaza açıklamasına ve SSS'ye "American spelling" notu eklenir. Alternatif yazım kabulü (COLOUR) motor
değişikliği gerektirir, ilk sürümde yapılmaz.

---

## 3. Fazlar ve iş kırılımı

Kademe (tier) etiketleri CLAUDE.md'deki efor kademeleridir.

### Faz 0: Bugün ve 1.1.5 süreci (paralel, 1–2 gün)
- 1.1.5 mağaza onayları ve aşamalı yayın.
- App Store İngilizce alt başlığı bir sonraki sürümde geçici olarak "Turkish clues, English words" olabilir.
  (EN modu ~8 hafta uzakta, puanları korumak için.) Play'in kısa açıklamasında "Turkish clues" zaten yazıyor.
- Firebase'de ülke filtresiyle yabancı kullanıcıların `game_start` olayı tetikleyip tetiklemediğine bakılır (sinyal).

### Faz 1: Karar ve dokümanlar (Tiny, ~1 gün)
- **ADR 0029 "English clue language"**: K1–K8, ADR 0022'yi günceller (sıra değişikliği).
- `ROADMAP.md`: Yeni milestone "1.2 Global: English clues" ve bu planın fazları (onay kriterleriyle).
- `CONTENT.md`: **İngilizce ipucu standardı** (§4.2), `content/clues/en/` formatı, kontrolcü süreci.
- `ANALYTICS.md`: Olaylara `clue_lang` parametresi ve kullanıcı özelliği eklenmesi (yeni veri türü değil, beyan değişmez).
- **Tasarım talebi**: Ayarlar'da ipucu dili seçici + onboarding'de dil adımı. Kural 3 gereği tasarım yoksa uygulanmaz.

### Faz 2: Koddaki Türkçe bağımlılıklarını kaldırmak (Risky, ~1,5–2 hafta, motor değişmez)
Birden fazla modüle dokunduğu için Risky kademe: önce plan, `code-reviewer` onayı şart.

| # | İş | Modül | Kabul kriteri |
|---|---|---|---|
| 2.1 | `content/clues/<lang>/*.csv` okuma, dil bazında kapsama, uzunluk, sızıntı ve blocklist kontrolü | tools:content-compiler | `en` için eksik kart varsa ve dil gönderilecekse build kırılır. TR davranışı bit bit aynı kalır |
| 2.2 | **İngilizce sızıntı kontrolü**: kelime ailesi/kök eşleşmesi (-s, -es, -ed, -ing, -er, -ly, -ness, -tion, birleşik kelimeler, phrasal verb parçaları) | compiler | Test fixture'ları: "teacher" ipucunda "teach" geçerse hata verir |
| 2.3 | `ClueLanguage.EN`, ayarlardan okunan dil. Release build'de **TR'ye sessiz geri düşüş yok** | core:domain, core:data | Repository testleri: EN kartı EN ipucuyla gelir; eksik dil release'de hata verir |
| 2.4 | `exampleTranslation` nullable/boş olabilir. UI'da çeviri satırı koşullu | core:domain, feature:game, notebook | Roborazzi: EN modunda çeviri satırı yok |
| 2.5 | Kategori adı ve Defter: `Locale == "tr"` dalı yerine dil bazlı seçim. Defter aramasında dil bazlı katlama | feature:levels, notebook | TR araması (i/ı) aynı çalışır, EN araması doğru çalışır |
| 2.6 | Hatırlatma bildirim metni ipucu dilinde | shared/reminder | Birim testi |
| 2.7 | Sınav paketleri ve "Yakında" listesi ipucu diline göre filtrelenir | feature:exams | TR'de LGS görünür, EN'de görünmez |
| 2.8 | Seviye testi ipucu dilinde çalışır | feature:onboarding | Testler |
| 2.9 | Ayarlar seçici + onboarding varsayılanı (cihaz diline göre). **Tasarım gelince** yapılır | feature:settings, onboarding | Tasarımla birebir |
| 2.10 | Analytics `clue_lang` | core:data analytics | Olay testleri |
| 2.11 | **Determinizm kanıtı**: Motor golden snapshot'ları değişmez | core:domain | `jvmTest` yeşil, snapshot farkı yok |

Not: İçerik henüz hazır değilken geliştirme ve test için `en` dili **debug build'de** açılır. Release'de içerik tamamlanana
kadar seçici gizli kalır (özellik bayrağı). Böylece kod `main`'e erken girebilir ve 1.1.x sürümlerini bloklamaz.

### Faz 3: İngilizce içerik (en uzun faz, ~3–5 hafta, Faz 2 ile paralel)
**Üretim hattı (her partide ~100 kart, toplam ~50 parti):**
1. **Taslak** (`content-curator`): Girdi cevap + POS + `example_en` + **`clue_tr` (sadece anlam ayrımı için)**.
   *Neden TR ipucu da giriyor?* Kartın hangi anlamı kastettiğini TR ipucu belirliyor. "bank" kelimesi para bankası mı,
   nehir kıyısı mı? Örnek cümle bu anlamla uyuşmalı. CONTENT.md'deki "TR'den çevirme" kuralı çeviri kaymasını önlemek
   içindir. Burada çeviri yapılmıyor, sadece anlam sabitleniyor. Bu istisna ADR'de belirtilir.
2. **Otomatik kontroller** (compiler + `tools/content-qa`):
   - Uzunluk ≤ 60 karakter (mevcut `MAX_CLUE_LENGTH`, ekran zaten buna göre tasarlandı).
   - Sızıntı (2.2).
   - **Tanımlama sözlüğü kontrolü:** İpucundaki içerik kelimeleri, kartın seviyesinden *düşük* seviyede bizim
     listemizde olmalı (A1–A2 kartları için sadece A1). Fonksiyon kelimeleri serbest. Kendi listemizi kullandığımız için
     lisans sorunu yok.
   - Tekrar: Aynı seviyede iki kart aynı ipucunu taşıyamaz.
   - **Rakip çözücü testi** (en değerli kontrol): Ayrı bir model sadece ipucu + harf + uzunluk ile cevabı tahmin eder.
     Yanlış ama geçerli bir kelime çıkıyorsa (eş anlamlı, aynı harf ve uzunlukta) kart işaretlenir.
     Yanlış tahmin gelmesi her zaman hata değildir. Kontrolcüye "bu belirsiz olabilir" listesi olarak gider.
3. **İnsan kontrolü:** Ana dili İngilizce olan serbest çalışan kontrolcü. İşaretli kartların hepsi + her partiden
   %15 rastgele örneklem. Örneklemde hata oranı %5'i geçerse partinin tamamı kontrol edilir.
   Sahip haftalık örneklemle doğal mı, oyunda adil mi diye bakar.
4. **Oyun testi:** Her seviyede birkaç çark (debug build, EN modu).

**Seviye sırası:** B1 → A2 → B2 → A1 → C1 → NAT. Önce en büyük kitlenin seviyeleri, NAT (deyimler) en zor olduğu için en son.

**NAT özel durumu:** Deyimler ve phrasal verb'ler İngilizce tanımlanınca kendini ele verme riski en yüksek seviye.
Sızıntı kontrolü phrasal verb parçalarını da kapsamalı ("give up" için "give" ve "up").

**Maliyet:** Kontrolcü ücreti piyasaya göre değişiyor, ben doğrulayamıyorum. Tahminen birkaç yüz dolar aralığında
bir bütçe ayrılmalı (~1.500 kartlık örneklem + işaretliler). Sahip birkaç teklif alarak netleştirir.

### Faz 4: Global UX ve mağaza (Normal, ~1 hafta)
- İngilizce arayüz metinlerinin ana dili İngilizce biri tarafından gözden geçirilmesi (aynı kontrolcü).
- Onboarding akışı: EN kullanıcı için seviye testi EN ipuçlarıyla.
- Mağaza (EN): Açıklamadan "Turkish clues" çıkar, "English definitions" ve "American spelling" notu eklenir.
  **Yeni ekran görüntüleri EN modunda çekilir** (sayfa görüntüleme oranı zaten %6'da, en büyük kaldıraç bu).
- ASO anahtar kelimeleri: vocabulary, word game, spelling, ESL, English practice, alphabet quiz, word wheel.
  Mevcut `docs/research/ASO.md` genişletilir.
- Opsiyonel ve düşük öncelikli: Türk isim ve yer adı geçen 162 örnek cümle nötrleştirilebilir.

### Faz 5: Beta (~2 hafta)
- TestFlight harici test + Play kapalı test. **Türkçe bilmeyen 15–30 gerçek öğrenci**
  (ESL toplulukları, tanıdık çevresi).
- **Kalite kapısı:** Kart başına "kötü ipucu" bildirimi. Bunun için hafif bir uygulama içi "Bu ipucunu bildir"
  özelliği değerlendirilmeli (opsiyonel; tasarım ve ADR gerekir).
- Firebase metrikleri (`clue_lang = en`): çark bitirme oranı, doğru oranı (TR ile karşılaştırma), D1 ve D7 tutundurma.

### Faz 6: Global lansman ve büyüme (sürekli)
Ayrıntılar §5'te.

### Faz 7: X→EN dilleri (veriye göre, her dil ~3–4 hafta içerik)
Aday sırası ADR 0022'de ES, PT-BR, DE, ID. Asıl sırayı lansman sonrası ülke dağılımı belirler.
Kod tarafı Faz 2'den sonra neredeyse sıfır: yeni `content/clues/<lang>/`, arayüz çevirisi, mağaza lokalizasyonu.
Sağdan sola yazılan diller (AR, FA, HE) ayrı bir RTL düzen çalışması gerektirir.

### Faz 8: EN→X (başka dillerin öğretilmesi)
Alfabe, klavye, harf kuralları, aksan normalizasyonu, telaffuz sesi, seviyeli kelime listeleri ve oyun motoru kuralları
değişir. Ayrı ADR ve muhtemelen ayrı uygulama gerekir. **EN modunun başarısı kanıtlanmadan başlanmamalı.**

---

## 4. İçerik standardı (EN)

### 4.1 Format
`content/clues/en/<level>/*.csv`: `id,clue,example_translation` (EN'de `example_translation` boş). Kart id ile eşleşir.

### 4.2 İpucu kuralları (taslak)
- Öğrenici sözlüğü üslubu, ≤ 60 karakter, cümle değil tanım ("a large animal with a trunk").
- POS ipucu: Fiil tanımı "to …" ile başlar. İsim tanımı "a/an/the …" veya sayılamayanda doğrudan başlar.
  Sıfat tanımı "…ing / having …" gibi.
- **Cevabı ve kelime ailesini içermez.** Phrasal verb'de parçaları da içermez.
- **Tanımlama sözlüğü:** A1–A2 kartlarında sadece A1 kelimeleri. B1–B2'de kartın seviyesinden düşük kelimeler.
  C1–NAT'ta B2'ye kadar kelimeler.
- Kartın anlamı TR ipucundaki anlamla ve örnek cümleyle aynı olmalı.
- Kültürel olarak nötr. Marka adı, kişi adı, siyaset ve din içermez (mevcut TR kuralları geçerli).
- ABD yazımı ve ABD kullanımı (cevaplarla tutarlı).

---

## 5. Büyüme planı (senior bakış: önce ölç, sonra harca)

### 5.1 Sıra
1. **Önce ölçüm altyapısı** (ücretsiz, gelirden önce):
   - App Store: Ürün sayfası varyantları (custom product pages) + kampanya bağlantıları (ASC → Analytics → Campaigns).
     Her sosyal medya kanalına ayrı bağlantı verilir.
   - Play: UTM parametreli mağaza bağlantıları (Play Console edinme raporları kampanyaları gösterir).
   - **Meta/TikTok SDK'sı eklenmez** (ADR, ATT izin ekranı ve gizlilik beyanları gerektirir). Kampanya bağlantıları
     ilk aşamada yeterli.
2. **Organik kısa video** (ücretsiz, gelir modeli beklenmeden başlar, Faz 5 ile paralel):
   - Oyun formatı kısa videoya çok uygun: geri sayan çark, harf harf gelen cevaplar, son saniye heyecanı.
   - İçerik fikirleri: "B2 çarkını 3 dakikada bitirebilir misin?", günün çarkı meydan okuması, "Bu 5 C1 kelimesini
     bilen %1'lik dilimdesin", ikili düello videoları, yanlış bilinen kelimeler.
   - Sıklık: Günde 1 video, TikTok + Instagram Reels + YouTube Shorts aynı içerikle. 30 gün sonra hangi format
     tutuyor diye bakılır.
   - Hesap adları: Platformlarda "lexi…" uygunluğu ve marka kontrolüyle birlikte alınır.
3. **Ücretli reklam** (yalnızca kapılar geçilince):
   - İlk kanal **Apple Search Ads**: Kullanıcı zaten arıyor, ölçümü kolay, bütçesi küçük başlar.
   - Sonra TikTok / Meta: Küçük test bütçesi, en iyi performans gösteren organik videolar reklam olarak kullanılır.
   - Ülke seçimi: Önce birim maliyeti düşük ama İngilizce öğrenme talebi yüksek pazarlar test edilir.
     Tier-1 (ABD, İngiltere) pahalıdır.

### 5.2 Ücretli reklam kapıları (hepsi geçmeden bütçe artırılmaz)
| Kapı | Ölçüt (kaba sektör referansı, kendi verimizle güncellenir) |
|---|---|
| Gelir modeli canlı | Pro ve/veya ödüllü reklam yayında |
| D1 tutundurma (EN modu) | ≳ %25–30 |
| D7 tutundurma | ≳ %8–10 |
| Çökme yok | Crashlytics çökme yaşamayan kullanıcı ≥ %99,5 |
| Mağaza puanı | ≥ 4,3 ve en az ~30 yorum |
| Birim ekonomi | Kullanıcı başına beklenen gelir > edinme maliyeti (ya da bilinçli kabul edilen kayıp bütçesi) |

Tutundurma eşikleri eğitim ve kelime oyunu kategorisi için kaba referanslar. Kesin rakam olarak alınmamalı,
kendi beta verimizle kalibre edilmeli.

---

## 6. Riskler ve önlemler

| # | Risk | Etki | Önlem |
|---|---|---|---|
| R1 | İngilizce ipuçları belirsiz ya da çok zor (özellikle A1–A2) | Kullanıcı kaybı, kötü yorum | Tanımlama sözlüğü kontrolü, rakip çözücü testi, beta'da "kötü ipucu" bildirimi |
| R2 | Kelime ailesi sızıntısı ("teacher" → "teach") | Oyun kolaylaşır | Kök eşleşmeli sızıntı kontrolü (2.2) |
| R3 | Kontrolcü bulunamaması veya kalitesiz olması | Gecikme | 2 kontrolcüyle deneme partisi, iyi olanla devam |
| R4 | Gelir modeli gecikir (vergi/ödeme) | Ücretli büyüme başlayamaz | Organik büyüme ve EN modu bundan bağımsız ilerler. Vergi ve ödeme işi ayrı yürür |
| R5 | Marka çakışması ("Lexi") | Mağazadan kaldırılma, isim değişikliği | Lansmandan önce USPTO/EUIPO araması. Marka adı kodda tek noktada (`AppInfo.NAME`) |
| R6 | Dil değişimi yarım kalan oyunu bozar | Çökme veya karışık dil | 2.3'te kayıtlı oyunun dili saklanır. Değişiklik sonraki çarkta geçerli olur. Test edilir |
| R7 | `content.db` boyutu büyür | Uygulama boyutu | EN ipuçları ~5.000 × ~50 bayt ≈ 250 KB, ihmal edilebilir. Çok dilde bölünmüş DB'ye ADR 0022'deki gibi sonra karar verilir |
| R8 | Xcode 27 SDK zorunluluğu (Nisan 2027) | iOS yayınları durur | Global planla çakışmasın: Mart'ta ayrı iş olarak planlanır |
| R9 | ABD yazımı tartışması (İngiltere, Avustralya kullanıcıları) | Kötü yorum | Mağazada açık not. Talep olursa alternatif yazım kabulü ayrı ADR ile |

---

## 7. Takvim (tahmini, ajan destekli geliştirme + sahibin haftalık kontrol saatleri varsayımıyla)

| Hafta | İş |
|---|---|
| 0 (bu hafta) | 1.1.5 yayın. Faz 1 dokümanları. Tasarım talebi. Kontrolcü arayışı. Marka araması |
| 1–2 | Faz 2 (compiler + data önce). Faz 3 B1 deneme partisi + kontrolcü testi |
| 3–6 | Faz 3 içerik üretimi (seviye sırasıyla). Faz 2'nin UI kısmı (tasarım gelince) |
| 6–7 | Faz 4: mağaza, ekran görüntüleri, onboarding |
| 7–9 | Faz 5: beta. Organik video hesapları açılır ve paylaşım başlar |
| ~9–10 | 1.2 global sürüm (EN modu). Mart'ta Xcode 27 geçişi ayrı iş |
| Paralel | Vergi/ödeme çözümü → RevenueCat + ödüllü reklam (kendi ADR'leri ve beyan güncellemeleriyle) |

---

## 8. Sahibin kararları ve sorumlulukları

| # | Karar / iş | Önerim |
|---|---|---|
| S1 | Planın sırası ve kapsamı (EN→EN, 6 seviye) | Bu plandaki gibi |
| S2 | Ayarlar ve onboarding ipucu dili seçici tasarımı | Mevcut tasarım sürecinizle hazırlanır, ben gereksinim listesi yazarım |
| S3 | İngilizce kontrolcü (serbest çalışan) bütçesi | Önce deneme partisiyle iki aday |
| S4 | Vergi/ödeme sorunu (gelir modelinin önündeki engel) | Global plandan bağımsız ama kritik yol. Hemen başlanmalı |
| S5 | Marka araması (USPTO/EUIPO) ve sosyal medya hesap adları | Lansmandan önce |
| S6 | Geçici App Store alt başlığı ("Turkish clues, English words") | Bir sonraki sürümde |

---

## 9. Onaydan sonra ilk adım

1. Faz 1: ADR 0029, ROADMAP milestone'u, CONTENT.md EN standardı ve ANALYTICS.md güncellemesi (İngilizce, repo kurallarına uygun).
2. Faz 2.1–2.2 (compiler) için Claude Code / agy promptu (Risky kademe, plan + `code-reviewer`).
3. Faz 3 için B1 deneme partisi (100 kart) promptu ve kontrolcü yönergesi.
