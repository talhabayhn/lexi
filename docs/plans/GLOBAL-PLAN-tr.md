# Lexi Global Planı: İngilizce ipucu modu ve küresel büyüme

Taslak rev 3, 9 Aralık 2026. Sahibin kararları işlendi (§10), bağımsız gözden geçirme bulguları uygulandı (§11). Onaylanınca İngilizce ADR, ROADMAP ve CONTENT.md'ye
işlenecek.

---

## 0. Özet

**Tez:** Lexi'nin oyun motoru, veri modeli ve arayüzü dile bağlı değil. Türkçe bağımlılığı yalnızca **içerik**
(`clue_tr`, `example_tr`) ile bir avuç sabitlenmiş kod noktasında. Veritabanı ipuçlarını en baştan dile göre
tutuyor (`clue(card_id, lang, …)`). Yani bu bir yeniden yazım değil: **içerik + ayar + birkaç ekran** işi.

**Yapılacak sıra:**
1. **EN→EN modu**: İpucu İngilizce tanım, cevap İngilizce, **6 seviyenin hepsinde**. Türkçe bilmeyen biri uygulamayı
   baştan sona kullanabilecek. Türk kullanıcıya da "İngilizce ipucu" seçeneği olarak sunulacak.
2. **Global lansman ve büyüme**: Organik (TikTok/Reels/Shorts) + reklam ile kullanıcı tabanı büyütülür.
3. **Gelir modeli sonra** (sahibin kararı): Vergi/ödeme konusu bu geliştirme bitene kadar park halinde. Gelir modeli,
   mevcut ve yeni kullanıcılara bir güncellemeyle gelecek. Bu yüzden bugünden "sonradan gelir eklemeye hazır" tasarlanır (K6).
4. **Yeni ipucu dilleri** (İspanyolca, Portekizce… ipucu → İngilizce kelime): Lansman verisine göre sıra belirlenir.
   Arayüz ve mağaza çevirisi bundan **önce ve ayrı** gelebilir, çünkü çok daha ucuz (§11, B1).
5. **Yeni öğrenilen diller** (ör. İngilizce ipucu → Fransızca kelime, Fransızca → Fransızca): Aynı uygulamada, aynı kurs
   modeliyle (K4). Ama alfabe, klavye ve kelime listesi işi büyük. EN modu kanıtlanmadan başlanmaz.

**Gösterim:** Bu planda "A→B" her zaman **ipucu dili → kelime (öğrenilen) dili** demektir. TR→EN bugünkü oyun,
EN→EN İngilizce tanımlı mod, FR→FR Fransızca öğrenen bir Fransız.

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

### K1. Sıra: önce EN→EN, sonra yeni ipucu dilleri
ADR 0022 önce yeni ipucu dillerini (X→EN) koyuyordu. **Değiştirelim.** EN→EN tek bir içerik setiyle *bütün* yabancı pazarı açar ve
Türk kullanıcıya ileri seviye mod olarak da değer katar. X→EN dilleri ise tek tek pazar açar ve her biri için
o dilde ayrı bir çift kontrol hattı gerekir. Hangi dilin önce geleceğine lansman verisi (ülke dağılımı) karar versin.

### K2. Kapsam: 6 seviyenin hepsi (A1 dahil)
Önceki önerimde "sadece B1+" demiştim. Global büyüme hedefi için **bunu geri alıyorum**:
- Reklamla gelen bir kullanıcının A1 seçip "bu seviye senin dilinde yok" görmesi, ürünün eksik olduğunu düşündürür.
- Öğrenici sözlükleri (learner's dictionary) A1 kelimelerini zaten basit İngilizceyle tanımlıyor.
  Kural şu olacak: **A1–A2 tanımları sadece A1 seviyesinde kelimelerle yazılır** (tanımlama sözlüğü, aşağıda §4.2).
- Hedef kitle mesajı ise dürüst olacak: pazarlama **A2+ öğrencileri** hedefler. Hiç İngilizce bilmeyen biri zaten
  İngilizce arayüzlü bir uygulama kullanamaz. O kitleyi X→EN adımı kapsayacak.
- Mevcut kural korunur: Bir ipucu dili ancak **gönderilen her seviyede kapsama testini geçince** yayına çıkar.

### K3. İçerik kaynağı: kendi yazdığımız tanımlar, insan kontrolcü yerine çift yapay zekâ kontrolü
- Oxford, Cambridge, Merriam-Webster, Collins, Longman tanımları **kopyalanmaz** (telif hakkı).
- Wiktionary (CC BY-SA, paylaşım zorunluluğu getirir) ve WordNet (stil ve kalite uygun değil) de kullanılmaz.
- **Sahibin kararı:** Kontrolcü bütçesi yok. Kontrolü Claude, yüksek efor ve maliyetle, **birbirinden bağımsız iki ayrı
  geçişle (double check)** yapar. Ayrıntılı hat §3 Faz 3'te. Her ipucu en az: üretim + otomatik kontroller + bağımsız
  kalite incelemesi + kör çözücü testinden geçer. Anlaşmazlık olan kartlar üçüncü bir hakem geçişine gider.
- Sahip haftalık küçük bir örneklemi oyun içinde oynayarak kontrol eder (zorunlu değil, önerilir).

### K4. Kurs modeli: hiçbir dil özel değil (sahibin 9 Aralık uyarısıyla revize)
- **Kurs = (öğrenilen dil, ipucu dili).** Bugün öğrenilen dil yalnızca İngilizce. İngilizce→İngilizce, Fransızca→İngilizce,
  ileride Fransızca→Fransızca hepsi aynı modelin örnekleri. Türkçe sadece listedeki dillerden biri.
- **Türkçe bilmeyen bir kullanıcı Türkçeyi hiçbir yerde görmez:** Onboarding'de sadece "ilgili" diller kart olarak
  çıkar: cihaz dili (o dilde ipucu varsa) + öğrenilen dilin kendisi. İngiliz kullanıcı tek kart görür (English).
  Fransız kullanıcı bugün tek kart (English), Fransızca ipuçları çıkınca iki kart (Français + English) görür.
  Diğer bütün diller "Başka bir dil seç" listesinde, alfabetik ve eşit.
- Seçilebilir diller listesi içerikten okunur: Bir dil, her seviyede kapsama testini geçince listeye kendiliğinden girer.
  Önizleme metni de içerikten (aynı örnek kartın o dildeki ipucu) gelir. Yeni dil = yeni içerik, tasarım veya kod değişmez.
- Arayüz dili ve ipucu dili birbirinden bağımsız. İpucu dilini değiştirmek bir sonraki çarktan itibaren geçerli.
- **Kodda kural:** "Türkçe mi?" kontrolü yasak. Ülkeye/dile bağlı içerik (LGS gibi) kendi meta verisindeki
  `clue_languages` listesiyle süzülür. Faz 2'deki işler bu kurala göre yazılır.
- Öğrenilen dil satırı Ayarlar'da şimdiden görünür ama pasif. İkinci bir hedef dil gelince seçiciye dönüşür ve
  onboarding'e "ne öğrenmek istiyorsun?" adımı eklenir (o zaman tasarlanır).
- Tasarım: `docs/design/clue-language-notes.md` (rev 2) ve ekranlar 25, 25b, 26, 26b.

### K5. Ülkeye özel özellikler meta veriyle süzülür
- LGS paketi meta verisinde `clue_languages = [tr]` taşır. İpucu dili Türkçe değilse görünmez. YDS, YÖKDİL, YKS-DİL
  "Yakında" satırları da aynı kuralla süzülür. TOEFL ve IELTS her dilde görünür.
- İpucu dili öğrenilen dille aynıysa (İngilizce→İngilizce) örnek cümle çevirisi satırı gösterilmez. Defterde anlam
  yerine o dildeki ipucu/tanım görünür.

### K6. Gelir modeli sonra gelir, ama bugünden ona hazır tasarlanır (sahibin kararı)
Önce büyüme, sonra bir güncellemeyle gelir. Bu kararın iki riski var ve ikisi de bugünden yönetilebilir:
- **Reklam harcaması geri dönmez:** Gelir modeli gelene kadar ücretli reklamla gelen her indirme maliyettir. Önlem:
  Küçük, tavanlı test bütçeleri; sadece tutundurma iyi olan ülke/kanallara devam (§5.2). Organik içerik önce gelir.
- **Sonradan kısıtlama kötü yorum getirir:** Kullanıcıya bugün ücretsiz verilen bir şeyi yarın kilitlemek 1 yıldızlık
  yorumların en yaygın sebebidir. Önlem: **Gelir modeli yalnızca yeni değer ekler, mevcut ücretsiz özellik kilitlenmez.**
  Planlanan Pro içeriği zaten buna uygun: TOEFL/IELTS paketleri (henüz yok), sınırsız tekrar çarkı ve ekstra joker.
  Ödüllü reklam isteğe bağlıdır (+1 joker), zorunlu reklam yok. Bu ilke ADR'ye yazılır.
- Hazırlık: Ayarlar'daki Pro kartı "YAKINDA" olarak kalır. Analytics'te ileride ödeme duvarını ölçecek olaylar
  (`paywall_view`, `purchase`) zaten rezerve.
- Vergi/ödeme konusu bu geliştirme bitene kadar **park halinde**.

### K7. Marka ve yasal konular
- Ön marka araması yapıldı (§10 MARKA). Sahibin kararı: Lexi ile devam, tescile şimdilik girilmez. LEXILE ve
  TÜRKPATENT kontrolü açık. 1.2 ile EN mağaza adı "Lexi: English Vocabulary Game" (2026-12-14, `docs/store/conversion-1.2.md`).
- Gizlilik politikası İngilizce sürümüyle global için yeterli. GDPR (AB) için Firebase izin akışı zaten var.
- Kod tarafı yeni bir SDK eklemiyor. Bu yüzden Play Data safety ve App Privacy beyanları değişmiyor.
  Ama ileride reklam SDK'sı eklenirse (K6) beyanlar güncellenmeli (CLAUDE.md kural 11).
- **Sahibin kararı (9 Aralık):** "Lexi" adıyla devam. Başlık, alt başlık, açıklama ve anahtar kelimeler (ASO)
  iyileştirilecek (Faz 4, istenirse daha önce 1.1.6 ile).

### K8. Yazım farkı (ABD/İngiltere)
Cevaplar ABD yazımında kalır. Hücre sayısı ve klavye zaten doğru yazımı dayatıyor (COLOR 5 hücre).
Sadece mağaza açıklamasına ve SSS'ye "American spelling" notu eklenir. Alternatif yazım kabulü (COLOUR) motor
değişikliği gerektirir, ilk sürümde yapılmaz.

---

## 3. Fazlar ve iş kırılımı

Kademe (tier) etiketleri CLAUDE.md'deki efor kademeleridir.

### Faz 0: Bugün ve 1.1.5 süreci (paralel, 1–2 gün)
- 1.1.5 mağaza onayları ve aşamalı yayın.
- **ASO hızlı kazanım (sürümsüz: Play listesi ve App Store tanıtım metni şimdi, App Store adı/alt başlığı 1.2 ile; sahibin "Lexi'de kal, ASO'yu iyileştir" kararı):** TR ve EN başlık, alt başlık,
  anahtar kelimeler ve açıklama yeniden yazılır. Arama ana kaynak ve gösterimden sayfaya geçiş %6, en ucuz kaldıraç bu.
  EN sayfa bugün dürüst olmalı ("Turkish clues" açıkça yazılır). 1.2'de EN modu gelince EN sayfa yeniden yazılır.
- Sosyal medya hesap adları **şimdi** ayrılır (ücretsiz, paylaşım sonra başlar): §11 B9.
- Firebase'de ülke filtresiyle yabancı kullanıcıların `game_start` olayı tetikleyip tetiklemediğine bakılır (sinyal).

### Faz 1: Karar ve dokümanlar (Tiny, ~1 gün)
- **ADR 0029 "English clue language"**: K1–K8, ADR 0022'yi günceller (sıra değişikliği).
- `ROADMAP.md`: Yeni milestone "1.2 Global: English clues" ve bu planın fazları (onay kriterleriyle).
- `CONTENT.md`: **İngilizce ipucu standardı** (§4.2), `content/clues/en/` formatı, çift kontrol hattı.
- `ANALYTICS.md`: Olaylara `clue_lang` parametresi ve kullanıcı özelliği eklenmesi (yeni veri türü değil, beyan değişmez).
- **Tasarım (hazır):** `docs/design/clue-language-notes.md` + ekranlar 25, 25b, 26, 26b (§10).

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
| 2.9 | Ayarlar seçici + onboarding varsayılanı (cihaz diline göre). Tasarım: `clue-language-notes.md`, ekranlar 25–26b | feature:settings, onboarding | Tasarımla birebir |
| 2.10 | Analytics `clue_lang` | core:data analytics | Olay testleri |
| 2.12 | Dil adları tek tabloda (`LanguageNames`: endonim + arayüz dilindeki adı). Seçilebilir ipucu dilleri listesi içerikten okunur | core:domain, core:data | Yeni bir dilin içerik dosyası eklenince kod değişmeden listede çıkar (test) |
| 2.13 | Sınav paketlerine `clue_languages` meta verisi; süzme bununla. Kodda "Türkçe mi?" kontrolü kalmaz | compiler, feature:exams | grep testi + paket görünürlük testleri |
| 2.14 | Örnek kart (`a1-kitchen`) her ipucu dilinin kapsama testine dahil (önizleme bunu okur) | compiler | Eksikse build kırılır |
| 2.16 | Kategori adları ve sınav paketi adları/açıklamaları dil tablosuna taşınır (`category_name(category_id, lang, name)`); bugünkü `name_tr`/`name_en` sütunları kalkar | compiler, core:data, feature:levels | Yeni dil için kod değişmez; TR/EN ekran görüntüleri aynı kalır |
| 2.17 | **Mevcut kullanıcılar:** Güncellemeden sonra `clueLanguage` kayıtlı değilse TR atanır, onboarding tekrar gösterilmez | core:data settings | Migrasyon testi: eski ayar dosyası → TR, yeni kurulum → cihaz diline göre |
| 2.18 | `tools/content-qa` betikleri (clue_scan, level_audit) dil parametresi alır; Türkçeye özel kontroller sadece `tr` için çalışır | tools | Mevcut TR raporları birebir aynı |
| 2.15 | **Determinizm kanıtı**: Motor golden snapshot'ları değişmez | core:domain | `jvmTest` yeşil, snapshot farkı yok |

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
     Yanlış tahmin gelmesi her zaman hata değildir. Hakem geçişine "bu belirsiz olabilir" listesi olarak gider.
3. **Çift kontrol (double check), insan kontrolcü yerine** (sahibin kararı; yüksek efor, Opus):
   - **Geçiş A, kalite editörü:** Taslağı yazan ajandan **ayrı** bir oturum, tanım kurallarını (§4.2) ve kartın
     anlamını (TR ipucu + örnek cümle) görerek her kartı inceler: doğru anlam mı, doğal İngilizce mi, seviyeye uygun mu,
     ipucu cevabı ele veriyor mu, kültürel olarak nötr mü. Kart başına "onay / düzelt (öneriyle) / ret" verir.
   - **Geçiş B, kör çözücü:** Taslağı ve cevabı **hiç görmemiş** bir oturuma sadece ipucu + harf + harf sayısı verilir.
     Tercihen **farklı model ailesi** (agy'deki Gemini) ile çalıştırılır, hatalar daha az ilişkili olur (§11 B3).
     Çözücü cevabı bulamıyorsa ipucu fazla zor ya da yanlış. Başka geçerli bir kelime buluyorsa ipucu belirsiz.
   - **Hakem geçişi:** A ve B'nin anlaşmadığı ya da düzeltme önerdiği kartlar üçüncü bir oturuma gider. Hakem
     son metni yazar, gerekçe ile kaydeder (`docs/content-review/EN-*.md`).
   - **Kabul kriteri (parti başına):** Otomatik kontrollerin hepsi geçer + A onaylar + B doğru cevabı bulur.
     Kör çözücünün başarısız olduğu kart oranı %10'u geçerse parti yeniden yazılır.
   - Sahip haftalık örneklemle doğal mı, oyunda adil mi diye bakar (opsiyonel).
4. **Oyun testi (Claude):** Her seviyede debug build'de EN modunda tam çarklar oynanır. Ekran görüntüsü + uzun ipucu
   satır kırılması + 320×568 ve %200 font ölçeği kontrol edilir (Roborazzi).

**Pilot:** İlk 100 B1 kartı, §11 B4'teki ölçütleri geçmeden seri üretime geçilmez.

**Seviye sırası:** B1 → A2 → B2 → A1 → C1 → NAT. Önce en büyük kitlenin seviyeleri, NAT (deyimler) en zor olduğu için en son.

**NAT özel durumu:** Deyimler ve phrasal verb'ler İngilizce tanımlanınca kendini ele verme riski en yüksek seviye.
Sızıntı kontrolü phrasal verb parçalarını da kapsamalı ("give up" için "give" ve "up").

**Maliyet:** Dış ödeme yok. Maliyet, Claude kullanım limitinden gelir. Her kart üç-dört geçişten geçtiği için
içerik fazı, kod fazından daha çok kullanım harcar. Parti boyutu (100) bunu yönetilebilir tutar.

**Bilinen sınır:** Yapay zekâ kontrolü ana dili İngilizce olan insanın yerini tamamen tutmaz. Asıl ölçüt beta ve
lansman sonrası veri olur: Kart bazında yanlış/pas oranı TR moduna göre belirgin yüksekse o kart yeniden yazılır
(Firebase olayı kart id'si içermiyor; bunu kişisel veri eklemeden yerel istatistikten ya da ileride anonim bir
"kötü ipucu bildir" özelliğinden almak gerekir).

### Faz 4: Global UX ve mağaza (Normal, ~1 hafta)
- İngilizce arayüz metinlerinin Claude tarafından ayrı bir geçişle gözden geçirilmesi (doğallık ve ton).
- Onboarding akışı: EN kullanıcı için seviye testi EN ipuçlarıyla.
- Mağaza (EN): Açıklamadan "Turkish clues" çıkar, "English definitions" ve "American spelling" notu eklenir.
  **Yeni ekran görüntüleri EN modunda çekilir** (sayfa görüntüleme oranı zaten %6'da, en büyük kaldıraç bu).
- ASO anahtar kelimeleri: vocabulary, word game, spelling, ESL, English practice, alphabet quiz, word wheel.
  Mevcut `docs/research/ASO.md` genişletilir.
- Opsiyonel ve düşük öncelikli: Türk isim ve yer adı geçen 162 örnek cümle nötrleştirilebilir.

### Faz 5: Beta (~2 hafta)
- Bütçe yok: Asıl test Claude tarafından yapılır (Faz 3 adım 4: tüm seviyelerde oyun testi, ekran ve erişilebilirlik
  kontrolleri). Ek olarak ücretsiz: TestFlight harici test + Play kapalı test, Türkçe bilmeyen tanıdıklar ve
  ESL topluluklarından gönüllüler (sayı şart değil).
- **Kalite kapısı:** Kart başına "kötü ipucu" bildirimi. Bunun için hafif bir uygulama içi "Bu ipucunu bildir"
  özelliği değerlendirilmeli (opsiyonel; tasarım ve ADR gerekir).
- Firebase metrikleri (`clue_lang = en`): çark bitirme oranı, doğru oranı (TR ile karşılaştırma), D1 ve D7 tutundurma,
  seviye testi sonuç dağılımı (§11 B5). Not: Analytics izinli kullanıcılardan gelir, örneklem eğilimli olabilir.

### Faz 6: Global lansman ve büyüme (sürekli)
Ayrıntılar §5'te.

### Faz 7: Yeni ipucu dilleri (X→EN; veriye göre, her dil ~3–4 hafta içerik)
Önce arayüz + mağaza çevirisi (ucuz), ipucu dili sonra (§11 B1).
Aday sırası ADR 0022'de ES, PT-BR, DE, ID. Asıl sırayı lansman sonrası ülke dağılımı belirler.
Kod tarafı Faz 2'den sonra neredeyse sıfır: yeni `content/clues/<lang>/`, arayüz çevirisi, mağaza lokalizasyonu.
Sağdan sola yazılan diller (AR, FA, HE) ayrı bir RTL düzen çalışması gerektirir.

### Faz 8: Yeni öğrenilen diller (ör. EN→FR, FR→FR)
Alfabe, klavye, harf kuralları, aksan normalizasyonu, telaffuz sesi, seviyeli kelime listeleri ve oyun motoru kuralları
değişir. Ayrı ADR gerekir. Ürün olarak **aynı uygulama, kurs modeliyle** (K4: Ayarlar'daki "Öğrendiğin dil" satırı
seçiciye dönüşür). Mağaza başlığı ("English Alphabet Quiz") o zaman yeniden düşünülür. **EN modunun başarısı
kanıtlanmadan başlanmamalı.** Bugünden tek hazırlık: ADR'de kart kimliği kuralı (§11 B6).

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
Gelir modeli sonra geleceği için (K6) "gelir canlı" kapısı yok. Onun yerine her test bütçesi **önceden belirlenmiş bir
tavanla** harcanır ve sonuç bu kapılara göre okunur.

| Kapı | Ölçüt (kaba sektör referansı, kendi verimizle güncellenir) |
|---|---|
| Bütçe tavanı | Kanal başına küçük deneme bütçesi, kapılar geçmeden artırılmaz |
| D1 tutundurma (EN modu) | ≳ %25–30 |
| D7 tutundurma | ≳ %8–10 |
| Çökme yok | Crashlytics çökme yaşamayan kullanıcı ≥ %99,5 |
| Mağaza puanı | ≥ 4,3 ve en az ~30 yorum |
| Birim maliyet | İndirme başına maliyet kanallar arasında karşılaştırılır, pahalı kanal kapatılır |

Tutundurma eşikleri eğitim ve kelime oyunu kategorisi için kaba referanslar. Kesin rakam olarak alınmamalı,
kendi beta verimizle kalibre edilmeli.

---

## 6. Riskler ve önlemler

| # | Risk | Etki | Önlem |
|---|---|---|---|
| R1 | İngilizce ipuçları belirsiz ya da çok zor (özellikle A1–A2) | Kullanıcı kaybı, kötü yorum | Tanımlama sözlüğü kontrolü, rakip çözücü testi, beta'da "kötü ipucu" bildirimi |
| R2 | Kelime ailesi sızıntısı ("teacher" → "teach") | Oyun kolaylaşır | Kök eşleşmeli sızıntı kontrolü (2.2) |
| R3 | Yapay zekâ kontrolü, ana dili İngilizce olan insanın yakalayacağı doğallık hatalarını kaçırır | Garip ipuçları, güven kaybı | Bağımsız çift geçiş + kör çözücü + hakem. Lansman sonrası kart bazlı zorluk verisiyle düzeltme |
| R4 | Gelir modeli gelmeden reklam harcaması | Geri dönmeyen maliyet | Tavanlı test bütçesi, organik öncelik, kapılar (§5.2) |
| R4b | Sonradan gelir eklenince kullanıcı tepkisi | Kötü yorumlar | Mevcut ücretsiz özellik asla kilitlenmez, Pro sadece yeni değer ekler (K6) |
| R5 | Marka çakışması ("Lexi") | Mağazadan kaldırılma, isim değişikliği | Ön arama yapıldı (§10): orta risk. Logo/renk LEXIA ve LEXI LOOT'a benzemez. Marka adı kodda tek noktada (`AppInfo.NAME`) |
| R6 | Dil değişimi yarım kalan oyunu bozar | Çökme veya karışık dil | 2.3'te kayıtlı oyunun dili saklanır. Değişiklik sonraki çarkta geçerli olur. Test edilir |
| R7 | `content.db` boyutu büyür | Uygulama boyutu | EN ipuçları ~5.000 × ~50 bayt ≈ 250 KB, ihmal edilebilir. Çok dilde bölünmüş DB'ye ADR 0022'deki gibi sonra karar verilir |
| R8 | Xcode 27 SDK zorunluluğu (Nisan 2027) | iOS yayınları durur | Global planla çakışmasın: Mart'ta ayrı iş olarak planlanır |
| R9 | ABD yazımı tartışması (İngiltere, Avustralya kullanıcıları) | Kötü yorum | Mağazada açık not. Talep olursa alternatif yazım kabulü ayrı ADR ile |

---

## 7. Takvim (tahmini, ajan destekli geliştirme + sahibin haftalık kontrol saatleri varsayımıyla)

| Hafta | İş |
|---|---|
| 0 (bu hafta) | 1.1.5 yayın. Faz 1 dokümanları. Sosyal medya hesap adlarını ayırma. B12 kararı |
| 1 | Sürümsüz mağaza işleri: Play listesi (TR/EN) + App Store tanıtım metni + Apple yaş derecelendirmesi (son tarih 15 Ocak 2027). 1.2'ye kadar mağazaya yeni build yok (sahibin 9 Aralık kararı) |
| 1–3 | Faz 2 (compiler + data önce). Faz 3 B1 pilotu ve kabul ölçütleri (§11 B4). Tatil dönemi payı |
| 3–6 | Faz 3 içerik üretimi (seviye sırasıyla). Faz 2'nin UI kısmı |
| 6–7 | Faz 4: mağaza, ekran görüntüleri, onboarding |
| 7–9 | Faz 5: beta. Organik video hesapları açılır ve paylaşım başlar |
| ~9–12 | 1.2 global sürüm (EN modu), üst sınır Mart sonu. Mart'ta Xcode 27 geçişi ayrı iş (Nisan zorunluluğu) |
| Sonra | Geliştirme bitince: vergi/ödeme → RevenueCat + ödüllü reklam (kendi ADR'leri ve beyan güncellemeleriyle) |

---

## 8. Sahibin kararları ve sorumlulukları

| # | Konu | Durum |
|---|---|---|
| S1 | Planın sırası ve kapsamı (EN→EN, 6 seviye) | Onaylandı |
| S2 | İpucu dili seçici tasarımı | Claude'a bırakıldı → **hazır** (§10) |
| S3 | İçerik kontrolü | İnsan kontrolcü yok → Claude çift kontrol hattı (Faz 3) |
| S4 | Vergi/ödeme ve gelir modeli | Park halinde, geliştirme bitince. Gelir sonradan güncellemeyle (K6) |
| S5 | Marka araması | Claude ön araması yaptı (§10). Hukuki tescil kararı sahipte |
| S6 | Geçici App Store alt başlığı ("Turkish clues, English words") | Öneri: bir sonraki sürümde |
| S7 | Sosyal medya hesap adları | Sahip şimdi ayırır (§11 B9) |
| S8 | Değişikliklerin `main`'e alınması | **Karar gerekli** (§11 B12) |

## 9. Onaydan sonra ilk adım

1. Faz 1: ADR 0029, ROADMAP milestone'u, CONTENT.md EN standardı ve ANALYTICS.md güncellemesi (İngilizce, repo kurallarına uygun).
2. Faz 2.1–2.2 (compiler) için Claude Code / agy promptu (Risky kademe, plan + `code-reviewer`).
3. Faz 3 için B1 deneme partisi (100 kart) promptu ve çift kontrol hattının (editör, kör çözücü, hakem) yönergeleri.

---

## 10. Sahibin 9 Aralık kararları ve yapılanlar

- **Gelir:** Önce büyüme (güncelleme + reklam), gelir modeli sonra bir güncellemeyle. Vergi/ödeme park halinde. → K6.
- **İçerik kalitesi:** Ekstra dikkat, gerekirse çift kontrol. → Faz 3 çift kontrol hattı + hakem geçişi.
- **Test:** Bütçe yok, Claude yüksek eforla test eder. → Faz 3 adım 4, Faz 5.
- **Tasarım (yapıldı, rev 2):** `docs/design/clue-language-notes.md` + `screens/25`, `25b`, `26`, `26b`. Sahibin uyarısıyla
  dilden bağımsız: Onboarding sadece ilgili dilleri (cihaz dili + öğrenilen dil) kart olarak gösterir. İngiliz kullanıcı
  tek kart (English) görür, Türkçe ile hiç karşılaşmaz. Diğer diller "Başka bir dil seç" listesinde. Ayarlar'da
  "Öğrendiğin dil" (şimdilik pasif) + "İpucu dili" satırı, tam liste ve önizleme içeren bir alt sayfa açar.
- **Marka:** Lexi ile devam, ASO iyileştirmesi yapılacak (K7).
- **Marka araması:** Sonuç aşağıda (MARKA bölümü).

### MARKA: ön arama sonucu (9 Aralık 2026, hukuki görüş değildir)
ABD kayıtları USPTO'nun resmi TSDR sayfalarından doğrulandı. AB, WIPO ve İngiltere resmi aramaları bu ortamdan
açılamadı, oradaki bilgiler arama motoru sonuçlarına dayanıyor.

| Marka | Sahibi | Durum | Sınıf / kapsam | Önemi |
|---|---|---|---|---|
| LEXI LOOT (SN 99606385, Reg 8378945) | Bright & Epic USA | Canlı, 2026-08 tescil | 9, 41: kelime, bulmaca ve kategori oyunu uygulaması | **En yakın çakışma**, aynı ürün türü |
| LEXIA (SN 97166927, Reg 6948389) | Lexia Learning Systems | Canlı | 9, 41, 42: okuma, kelime ve yabancı dil eğitim yazılımı | **Yüksek**, tek harf fark, güçlü eğitim markası |
| LEXI (Reg 7781416) | Access Innovation (Avustralya) | Canlı | 9, 42: konuşmadan yazıya | Düşük, farklı ürün |
| LEXI (SN 79402841) | aynı sahip | Nihai ret (2026-08) | 9, 38, 41, 42 | Düşük |
| LEXI (Lexi Devices) | | İptal edildi. Yeni başvuru IoT alanında | 9, 11, 42 | Yok |

- Oyun ve eğitim alanında (sınıf 41 ve 28) canlı, tek başına "LEXI" kelime markası bulunamadı. Arama tam değil.
- App Store'da en az 4–5 başka "Lexi" kelime uygulaması var. Bunların sahiplerine ait bir LEXI tescili bulunamadı.
  Kalabalık ve zayıf bir isim: Birinin dava açma ihtimali düşük, ama bizim tek başına "LEXI"yi tescil ettirmemiz zor.
- **Risk:** ABD'de kullanım için orta, "LEXI"yi tek başına tescil ettirmek için orta-yüksek. AB doğrulanamadı, orta
  sayılmalı. "Lexi: English Alphabet Quiz" adı riski pek değiştirmiyor, çünkü "English Alphabet Quiz" tanımlayıcı.
- **Seçenekler:** (1) Global reklam ve sosyal medya hesaplarından **önce** ayırt edici bir isim seçmek. Marka kodda tek
  noktada (`AppInfo.NAME`) olduğu için kod tarafı ucuz. Asıl maliyet mağaza sıralaması, kullanıcı alışkanlığı ve
  açılmış hesaplar. (2) Lexi'de kalıp avukatla tam tescil araması yaptırmak ve dar kapsamlı ("vocabulary quiz game
  app") kendi başvurumuzu yapmak. (3) Lexi'de kalıp tescile girmemek (kalabalık isim, düşük takip riski, ama koruma yok).
- Ek kontrol: LEXILE (MetaMetrics, bilinen okuma seviyesi markası) bakılmadı. TÜRKPATENT kontrolü hâlâ açık.

---

## 11. Bağımsız gözden geçirme (rev 3)

Plan, sahibin istekleriyle tek tek karşılaştırıldı, sonra eksik, tutarsız ve iyileştirilebilir noktalar arandı.

### 11.1 İsterlerin karşılanması
| İster | Karşılanıyor mu | Not |
|---|---|---|
| Türkçe bilmeyen biri oyunu baştan sona oynayabilsin | **Evet, bir şartla** | İpucu ve içerik tarafı tam. Arayüz yalnızca TR/EN; İngilizce bilmeyen A2 öğrencisi için arayüz dili engel olabilir → B1 |
| Türkçe hiçbir bağlamda görünmesin | Evet | K4 + tasarım rev 2. Kodda "Türkçe mi?" yasağı (2.13) |
| Farklı dil → İngilizce, İngilizce → farklı dil, Fransızca → Fransızca | **Evet, mimari olarak** | Kurs modeli (K4). Yeni öğrenilen dil Faz 8, büyük iş; bugünden tek hazırlık kart kimliği kuralı → B6 |
| İçerikte ekstra dikkat, çift kontrol | Evet, güçlendirildi | Çift geçiş + kör çözücü + hakem. Farklı model ailesi önerisi → B3 |
| Test bütçesi yok, Claude test etsin | Evet | Faz 3 adım 4, Faz 5. Pilot kabul ölçütleri → B4 |
| Gelir sonra, vergi park | Evet | K6: ücretsizi asla kilitleme ilkesi |
| Lexi'de kal, ASO iyileştir | Evet, öne çekildi | Faz 0'a taşındı (1.1.6) |
| Instagram/TikTok ile global büyüme | Kısmen → B9 | Hesaplar şimdi ayrılmalı, içerik üretimi kimde belli değildi |

### 11.2 Bulgular ve iyileştirmeler (plana işlendi)
- **B1. Arayüz/mağaza çevirisi ile ipucu dilini ayırın.** Arayüz çevirisi birkaç yüz metin satırı, ipucu dili ise ~5.000
  kart. EN→EN modu dünyaya İngilizce arayüzle açılır. Ama İspanyolca, Portekizce gibi büyük pazarlarda **arayüz ve
  mağaza sayfası çevirisi** dönüşümü ve App Store aramasını ciddi etkiler ve ucuzdur. Öneri: 1.2'den sonra veriye göre
  ilk 2–3 dil için önce arayüz + mağaza çevirisi, ipucu dili sonra. (Arayüz metinleri de çift kontrol hattından geçer.)
- **B2. Gösterim tutarsızlığı düzeltildi.** "EN→X" bazen "İngilizce ipucu → X kelime", bazen "X öğretmek" anlamında
  kullanılıyordu. Artık her yerde "ipucu dili → kelime dili" (§0). Faz 8'deki "muhtemelen ayrı uygulama" ifadesi kurs
  modeliyle çelişiyordu: aynı uygulama olarak düzeltildi.
- **B3. Çift kontrolde gerçek bağımsızlık: farklı model ailesi.** Aynı modelin iki oturumu benzer hatalar yapar.
  Taslak ve hakem Claude ile, **kör çözücü agy'deki Gemini ile** çalıştırılırsa hatalar daha az ilişkili olur ve ek
  bütçe gerekmez (sahip zaten iki aracı kullanıyor).
- **B4. B1 pilotu için ölçülebilir başarı ölçütü.** 100 kartlık pilot ancak şunlarla geçer: kör çözücü doğru cevap
  ≥ %90, editör reddi ≤ %10, sızıntı 0, sahibin 20 kartlık örnekleminde "garip" bulunan ≤ 2. Geçmezse kurallar
  (§4.2) düzeltilip pilot tekrarlanır, seri üretime geçilmez. Ayrıca 50 kartlık sabit bir "altın set" tutulur: kurallar
  her değiştiğinde hattın bu sette kötüleşmediği kontrol edilir.
- **B5. Seviye testi kalibrasyonu.** Seviye testi Türkçe ipuçlarıyla ayarlandı. İngilizce tanımlar özellikle düşük
  seviyede daha zor olabilir ve kullanıcıyı olduğundan düşük seviyeye yerleştirebilir. Beta'da EN modunda seviye testi
  dağılımı TR ile karşılaştırılır. Fark büyükse EN için eşikler ayrı ayarlanır (`GameConfig`, motor değişmez).
- **B6. Kart kimliği kuralı (gelecek için bugün, kod yok).** Bugünkü kimlikler (`a1-apple`) öğrenilen dili içermiyor.
  ADR'de kural: Kimliği öneksiz kartlar İngilizce hedeflidir; ileride başka hedef dil gelirse `fr:` gibi önek alır.
  Kullanıcı verisi (defter, SRS) kimliğe bağlı olduğu için bu kural şimdi yazılırsa ileride migrasyon gerekmez.
- **B7. Kategori ve paket adları iki sütunla sınırlı.** `name_tr`/`name_en` yapısı 3. dili kaldırmaz. Dil tablosuna
  taşınması Faz 2'ye eklendi (2.16).
- **B8. Mevcut kullanıcılar.** Güncellemeden sonra Türk kullanıcılar Türkçe ipucuyla devam etmeli, onboarding tekrar
  çıkmamalı (2.17). Yeni modu tanıtmak için "Yenilikler" metni ve Ayarlar yeterli. Ana ekranda tanıtım kartı istenirse
  ayrı tasarım gerekir.
- **B9. Sosyal medya: hesapları şimdi ayırın, içerik hattını tanımlayın.** Hesap adları (TikTok, Instagram, YouTube)
  ücretsiz ve kapılabilir, şimdi alınmalı. Bütçe olmadığı için içerik hattı: Claude 30 günlük içerik takvimi ve video
  senaryoları yazar, sahip telefonda ekran kaydı alır, kısa düzenleme yapar. Paylaşım Faz 5'te başlar.
  13 yaş altını hedefleyen reklam yapılmaz (COPPA/GDPR çocuk kuralları, ileride reklam SDK'sı da gelecek).
- **B10. Takvim gerçekçiliği.** Aralık sonu ve Ocak başı tatil dönemi, Apple ve Google inceleme süreleri uzayabilir.
  Ayrıca bu dönemde iki dış zorunluluk var: **Apple yaş derecelendirmesi güncellemesi (15 Ocak 2027'ye kadar)** ve
  **Xcode 27 SDK geçişi (Nisan 2027)**. İkisi takvime eklendi. 8–10 hafta tahmini korunuyor ama Mart sonu daha
  gerçekçi üst sınır.
- **B11. İçerik QA betikleri Türkçeye özel.** `tools/content-qa` altındaki taramalar dil parametresi almalı (2.18).
- **B12. Değişikliklerin `main`'e alınması (karar gerekli).** CLAUDE.md trunk tabanlı çalışmayı (`main`) söylüyor.
  Bu bulut oturumu ise yalnızca `claude/…` dalına push edebiliyor. Seçenekler: (a) Sahip bu dalı kendi makinesinde
  `main`'e birleştirir; (b) sahip bu oturuma `main`'e push izni verir; (c) Faz 1'den itibaren işler sahibin makinesinde
  (Claude Code / agy) yapılır, bu oturum plan ve prompt hazırlar. Öneri: (c), mevcut çalışma düzeninize uygun ve
  build/test sahibin makinesinde koşuyor.

### 11.3 Bilinçli olarak plana alınmayanlar
- Uzaktan özellik bayrağı (Remote Config): Yeni SDK ve beyan gerektirir. Bayraklar derleme zamanında kalır.
- Alternatif İngiliz yazımı (COLOUR): Talep görülmeden yapılmaz (K8).
- Ana ekranda yeni mod tanıtım kartı: Tasarım ve fayda belirsiz, veri görülünce değerlendirilir.
