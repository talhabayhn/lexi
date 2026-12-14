# Lexi — copy deck (TR primary, EN secondary)

> DRAFT for owner review. Only §1 (reminders) is wired (M7, ADR 0021); the rest is not. Keys follow the existing
> resource naming (`feature_screen_element`); rename freely when wiring. Budget = max characters, **both languages**
> (verified by script; Turkish runs ~15 % longer, so write it first). `{n}` / `{name}` are placeholders.
> Exam names appear only where marked **(EXAM)** — see `DECISIONS.md` → Open decisions before shipping them in store text.

**Tone:** warm, short, plain. We invite, we never scold: no "you'll lose", no "we miss you", no guilt, no shouting, no
emoji spam (max one, only in notifications, optional). Address the player as *sen* (informal, matches the app).
Numbers and facts over adjectives. Bauhaus-clean = few words, one idea per line.

## 1. Reminder notifications

Rules: **max 1 per day**, only when the user enabled the reminder (off until the pre-prompt), never inside **quiet
hours** (22:00–08:00; the time list stops at 21:30, so quiet hours can't be hit),
never twice for the same reason in a row, stop the comeback series after the 14-day message (no more after that
until the user returns). Title = app name by default on iOS; the title below is the Android/iOS title.

**Wired (M7, ADR 0021):** time options 08:00–21:30 in 30-min steps, default 20:00, reminder off by default. Quiet-hours
row (`reminder_quiet_hours_*`) deferred until it has a design. Planner: play = completed wheel or streak day; from 3 days
without play only comeback 3/7/14, then stop; daily priority streak > review > daily (`epochDay % 3`); no same key on
consecutive days; never-played user treated as played yesterday; `notif_goal` not used yet. Streak copy says
"complete" (tamamla): only a completed wheel (every letter answered) keeps the streak, a time-up doesn't (`GAME_RULES.md` §11).

**Language (ADR 0029, 2C):** the copy is in the player's clue language, not the UI language. It lives in
`shared/src/commonMain/composeResources/files/reminders/<code>.txt` (`key=value` lines, the keys below); a new clue
language adds its file, a language or key without one uses `en.txt`. Only the channel name (`notif_channel_name`) stays a
string resource (UI language).

| Key | Trigger | TR title | TR body | EN title | EN body | Budget (title/body) |
|---|---|---|---|---|---|---|
| `notif_daily_1_title/_body` | Daily wheel not played, usual hour | Günün Çarkı hazır | Bugünün 26 harfi seni bekliyor. 3 dakikan var mı? | Today's wheel is ready | 26 letters for today. Got 3 minutes? | 30 / 70 |
| `notif_daily_2_title/_body` | Daily wheel not played (alternate) | Bugünkü çark | Herkesle aynı çark, senin hızın. Hadi bir bak. | Today's wheel | Same wheel for everyone, at your pace. | 30 / 70 |
| `notif_daily_3_title/_body` | Daily wheel not played (alternate) | A'dan Z'ye, bir tur | Günlük çarkın hazır; tek deneme hakkın var. | A to Z, one lap | Your daily wheel is ready — one try today. | 30 / 70 |
| `notif_streak_1_title/_body` | Streak ≥ 2, today no completed wheel yet | {n} günlük serin sürüyor | Bugün bir çark tamamla, serin devam etsin. | Your {n}-day streak is on | Complete a wheel today to keep it going. | 40 / 70 |
| `notif_streak_2_title/_body` | Streak ≥ 2 (alternates with `_1` by day) | Seriyi korumak için bir çark | Gece yarısına kadar bir çarkı tamamlaman yeter. | One wheel keeps your streak | Complete any wheel before midnight. | 40 / 70 |
| `notif_streak_3_title/_body` | Streak + today = a multiple of 7 (the bonus day) | Bugün {n}. gün | Bir çark tamamla, bonus jokerin yolda. | Today is day {n} | Complete a wheel and a bonus joker is yours. | 40 / 70 |
| `notif_review_1_title/_body` | ≥ 5 notebook cards due | {n} kelime tekrar bekliyor | Defterindeki kelimeler tazelenmeye hazır. | {n} words ready to review | Your notebook words are due for a refresher. | 40 / 70 |
| `notif_review_2_title/_body` | ≥ 10 cards due | Tekrar Çarkı hazır | Unutmadan pekiştir: {n} kelime sırada. | Review wheel is ready | Lock them in before they fade: {n} words. | 40 / 70 |
| `notif_comeback_3d_title/_body` | 3 days without play | Küçük bir mola mı? | Hazır olduğunda 5 dakikalık bir çark seni bekliyor. | Taking a short break? | A 5-minute wheel is here when you are. | 40 / 70 |
| `notif_comeback_7d_title/_body` | 7 days without play | Çark yerinde duruyor | Yeni bir Günün Çarkı var. Kaldığın yerden devam et. | The wheel is still here | There's a fresh daily wheel. Pick up where you left off. | 40 / 70 |
| `notif_comeback_14d_title/_body` | 14 days without play (last one) | Tekrar görüşmek güzel olur | Kelimelerin defterinde saklı; istediğinde devam. | Come back whenever | Your words are safe in your notebook. | 40 / 70 |
| `notif_goal_title/_body` | Daily goal 1 step left (optional) | Hedefe az kaldı | Bugünkü hedefin için {n} doğru cevap yeter. | Almost at your goal | {n} more correct answers hit today's goal. | 40 / 70 |

**Word in the reminder** (wired; setting `Settings.reminderShowWord`, default on, switch "Hatırlatmada kelime göster" in the
reminder sheet). Daily/review reminders of the next 7 days show one word instead of their text: a due notebook word, else
a word the player already answered, seeded per day, never repeated in the window, cards tagged `sensitive`/`mature` left
out (content.db is already blocklist-checked at build). Streak/comeback texts are unchanged. Body is the same in all
variants, `{word}` = lowercase English answer, `{meaning}` = clue in the clue language, cut to 60 chars after a whole
word with "…" (content clues are ≤ 60, so normally whole); the title rotates.

| Key | TR | EN | Budget |
|---|---|---|---|
| `notif_word_1_title` | Günün kelimesi | Word of the day | 40 |
| `notif_word_2_title` | Küçük bir tekrar | A quick refresher | 40 |
| `notif_word_3_title` | Bunu hatırlıyor musun? | Remember this one? | 40 |
| `notif_word_body` | {word} — {meaning} | {word} — {meaning} | 70 |
| `settings_reminder_show_word` | Hatırlatmada kelime göster | Show a word in the reminder | 40 |

Pre-prompt (before the OS permission dialog, onboarding layout — design debt). Shown on Home after returning from the
**2nd completed real game** (never the 1st; level test and duel don't count, never during onboarding). "Şimdi değil" (or
closing it) allows **one more** ask 7 days later, only while the OS dialog can still be shown; **max two in total**
(`ReminderPrePromptPolicy`):

| Key | TR | EN | Budget |
|---|---|---|---|
| `reminder_preprompt_title` | Hatırlatıcı ister misin? | Want a reminder? | 30 |
| `reminder_preprompt_body` | Günde en fazla bir bildirim göndeririz. İstediğin saati sen seçersin. | At most one a day, at the time you choose. | 80 |
| `reminder_preprompt_yes` | Evet, hatırlat | Yes, remind me | 18 |
| `reminder_preprompt_no` | Şimdi değil | Not now | 18 |
| `settings_reminder_denied_hint` | Bildirimler kapalı. Ayarlar'dan açabilirsin. | Notifications are off. You can turn them on in Settings. | 70 |
| `reminder_quiet_hours_label` | Sessiz saatler | Quiet hours | 24 |
| `reminder_quiet_hours_hint` | Bu saatlerde bildirim göndermeyiz. | We won't send notifications during these hours. | 60 |

## 2. Paywall (Lexi Pro) — prices are placeholders, never hardcoded

| Key | TR | EN | Budget |
|---|---|---|---|
| `paywall_title` | Lexi Pro | Lexi Pro | 12 |
| `paywall_headline` | Reklamsız, sınırsız öğren | Learn without limits or ads | 36 |
| `paywall_benefit_1` | Reklam yok, kesintisiz oyun | No ads, uninterrupted play | 40 |
| `paywall_benefit_2` | Sınav paketleri (YDS/YÖKDİL ve fazlası) **(EXAM)** | Exam packs (YDS/YÖKDİL and more) **(EXAM)** | 48 |
| `paywall_benefit_3` | Her gün +3 joker, sınırsız Tekrar Çarkı | +3 jokers daily, unlimited Review Wheels | 48 |
| `paywall_plan_monthly` | Aylık · {price} | Monthly · {price} | 24 |
| `paywall_plan_yearly` | Yıllık · {price} | Yearly · {price} | 24 |
| `paywall_plan_yearly_note` | Aylık {price} · %{n} tasarruf | {price}/month · save {n}% | 32 |
| `paywall_plan_lifetime` | Ömür boyu · {price} | Lifetime · {price} | 24 |
| `paywall_plan_lifetime_note` | Tek seferlik ödeme | One-time payment | 24 |
| `paywall_best_value` | EN AVANTAJLI | BEST VALUE | 14 |
| `paywall_cta` | Pro'ya geç | Go Pro | 16 |
| `paywall_cta_trial` | {n} gün ücretsiz dene | Try free for {n} days | 28 |
| `paywall_trial_note` | {n} gün ücretsiz, sonra {price}. İstediğin zaman iptal et. | Free for {n} days, then {price}. Cancel anytime. | 64 |
| `paywall_restore` | Satın alımları geri yükle | Restore purchases | 28 |
| `paywall_restore_ok` | Satın alımların geri yüklendi. | Your purchases were restored. | 40 |
| `paywall_restore_none` | Geri yüklenecek satın alım bulunamadı. | No purchases found to restore. | 48 |
| `paywall_legal` | Abonelikler, dönem bitiminden en az 24 saat önce mağaza hesabından iptal edilmedikçe otomatik yenilenir. Ödeme, satın alma onayında hesabından tahsil edilir. Ömür boyu seçeneği tek seferliktir. | Subscriptions renew automatically unless cancelled in your store account at least 24 hours before the period ends. Payment is charged to your account at purchase confirmation. Lifetime is a one-time purchase. | 240 |
| `paywall_terms_link` | Kullanım Koşulları | Terms of Use | 20 |
| `paywall_privacy_link` | Gizlilik Politikası | Privacy Policy | 20 |
| `paywall_close` | Kapat | Close | 10 |
| `paywall_error` | Satın alma tamamlanamadı. Tekrar dene. | The purchase didn't go through. Please try again. | 56 |
| `paywall_offline` | Fiyatlar yüklenemedi. Bağlantını kontrol et. | Couldn't load prices. Check your connection. | 56 |
| `paywall_success` | Pro aktif. Hoş geldin! | Pro is active. Welcome! | 30 |
| `pro_locked_pack` | Bu paket Lexi Pro ile açılır. | This pack comes with Lexi Pro. | 40 |
| `pro_preview_note` | A–E harflerini ücretsiz deneyebilirsin. | Try letters A–E for free. | 44 |

## 3. Onboarding (3 steps)

| Key | TR | EN | Budget |
|---|---|---|---|
| `onboarding_step_counter` | {n}/3 | {n}/3 | 5 |
| `onboarding_1_title` | Türkçe ipucu, İngilizce kelime | A Turkish clue, an English word | 34 |
| `onboarding_1_body` | İpucunu oku, harfle başlayan (ya da harfi içeren) kelimeyi bul. | Read the clue and find the word that starts with — or contains — the letter. | 80 |
| `onboarding_2_title` | A'dan Z'ye bir çark | A wheel from A to Z | 30 |
| `onboarding_2_body` | Emin değilsen pas geç; çark dönünce geri gelirsin. | Not sure? Pass — the wheel brings you back around. | 70 |
| `onboarding_3_title` | Her gün biraz | A little every day | 30 |
| `onboarding_3_body` | Günün Çarkı, seri ve kelime defterinle ilerlemeni görürsün. | Track progress with the daily wheel, your streak and your notebook. | 76 |
| `onboarding_next` | Devam | Next | 14 |
| `onboarding_skip` | Atla | Skip | 10 |
| `onboarding_start` | Başlayalım | Let's start | 16 |

## 4. Level test

| Key | TR | EN | Budget |
|---|---|---|---|
| `leveltest_choice_title` | Seviyeni bulalım | Let's find your level | 30 |
| `leveltest_choice_body` | 2 dakikalık kısa bir test ya da seviyeni kendin seç. | A quick 2-minute test, or pick your level yourself. | 64 |
| `leveltest_choice_test` | SEVİYE TESTİNE BAŞLA *(design `01-onboarding`)* | START THE LEVEL TEST | 20 |
| `leveltest_choice_pick` | YA DA SEVİYENİ SEÇ *(label over the level chips)* | OR PICK YOUR LEVEL | 22 |
| `leveltest_choice_chip` | {level}, {name} *(screen reader label of a chip)* | {level}, {name} | — |
| `leveltest_intro_title` | Seviye testi | Level test | 20 |
| `leveltest_intro_body` | En fazla 14 soru. Joker yok, doğru ya da yanlış puanı etkilemez. Kolay başlar, cevapladıkça zorlaşır. | Up to 14 questions. No jokers, and nothing counts toward your score. It starts easy and adapts as you go. | 110 |
| `leveltest_intro_hint` | Bilmediğini pas geçebilirsin. | You can pass on anything you don't know. | 44 |
| `leveltest_intro_cta` | Başla | Start | 12 |
| `leveltest_result_label` | SEVİYEN | YOUR LEVEL | 16 |
| `leveltest_result_level` | Seviyen: {level} | Your level: {level} | 24 |
| `leveltest_result_body` | Bu seviyeden başlamanı öneriyoruz. İstediğin zaman değiştirebilirsin. | We suggest starting here. You can change it any time. | 76 |
| `leveltest_result_cta` | {level} ile başla | Start at {level} | 24 |
| `leveltest_result_change` | Seviyeyi değiştir | Change level | 22 |
| `leveltest_result_a1` | Temelden başlıyoruz; güzel bir yol seni bekliyor. | We'll start with the basics. A good road ahead. | 60 |
| `leveltest_result_high` | Güçlü bir başlangıç! Zorlu kelimeler seni bekliyor. | A strong start! Tougher words await. | 60 |
| `leveltest_error` | Test başlatılamadı. Seviyeni elle seçebilirsin. | The test couldn't start. You can pick a level manually. | 64 |
| `leveltest_badge` | TEST | TEST | 4 |

## 5. Empty and error states (use with `EmptyState`)

| Key | TR | EN | Budget |
|---|---|---|---|
| `error_generic` | Bir şeyler ters gitti. | Something went wrong. | 30 |
| `error_retry` | Tekrar dene | Try again | 16 |
| `error_back` | Geri dön | Go back | 14 |
| `error_content_unreadable` | Kelimeler okunamadı. Tekrar dene. | Couldn't read the words. Try again. | 44 |
| `error_offline_feature` | Bu özellik için internet gerekir. | This feature needs an internet connection. | 48 |
| `empty_notebook_title` | Defterin boş | Your notebook is empty | 24 |
| `empty_notebook_body` | Kaçırdığın kelimeler burada toplanır. | Words you miss are collected here. | 44 |
| `empty_notebook_search` | Eşleşen kelime yok. | No matching words. | 30 |
| `empty_review_none` | Şu an tekrar edilecek kelime yok. | Nothing to review right now. | 44 |
| `empty_stats` | Henüz istatistik yok. Bir çark oyna. | No stats yet. Play a wheel to begin. | 50 |
| `empty_stats_letters` | En zor harfler için 5 cevap gerekir. | Hardest letters need 5 answers first. | 50 |
| `empty_no_words` | Bu seçimde kelime yok. | No words for this choice. | 36 |
| `empty_result_no_misses` | Hiç kelime kaçırmadın. Harika! | You didn't miss a single word. Great! | 44 |
| `empty_category_none` | Bu seviyede kategori yok. | This level has no categories. | 40 |
| `daily_already_played` | Bugünkü çarkı oynadın. Yarın yenisi geliyor. | You've played today's wheel. A new one arrives tomorrow. | 64 |
| `daily_next_in` | Yeni çark: {time} | Next wheel in {time} | 28 |
| `coming_soon` | YAKINDA | SOON | 10 |

## 6. Rewarded-ad prompts (opt-in only; never interrupt a wheel)

| Key | TR | EN | Budget |
|---|---|---|---|
| `ad_joker_button` | Kısa reklam izle · +1 joker | Watch a short ad · +1 joker | 34 |
| `ad_joker_title` | Joker kazan | Earn a joker | 20 |
| `ad_joker_body` | Kısa bir reklam izle, 1 joker senin. | Watch a short ad and get 1 joker. | 48 |
| `ad_joker_confirm` | Reklamı izle | Watch ad | 16 |
| `ad_joker_cancel` | Vazgeç | Not now | 14 |
| `ad_reward_granted` | +1 joker eklendi. | +1 joker added. | 28 |
| `ad_not_ready` | Reklam şu an hazır değil. Biraz sonra dene. | No ad available right now. Try again soon. | 56 |
| `ad_failed` | Reklam yüklenemedi. Joker eklenmedi. | The ad failed to load. No joker was added. | 50 |
| `ad_cap_reached` | Bu joker için üst sınıra ulaştın (5). | You're at the cap for this joker (5). | 48 |
| `ad_pro_hint` | Reklam istemiyorsan Lexi Pro'ya göz at. | Prefer no ads? Take a look at Lexi Pro. | 52 |
| `consent_title` | Reklam tercihlerin | Your ad choices | 24 |
| `consent_body` | Ödüllü reklamlar için tercihini sorarız. Ayarlar'dan değiştirebilirsin. | We ask your preference for rewarded ads. You can change it in Settings. | 90 |

## 7. Share-card captions (432×540 card)

The share text sent with the card image: caption (`ShareCaption` from `ShareCardBuilder`) + new line + message;
`share_message_link` takes `AppLinks.landing` in the UI language (`share_message` without a link is for tests and previews only). `{n}` of `share_caption_time` is the seconds left
on the clock (what the card shows), not the playing time.

| Key | TR | EN | Budget |
|---|---|---|---|
| `share_caption_time` | A'dan Z'ye {n} sn kala bitirdim. Yenebilir misin? | A to Z with {n}s to spare. Can you beat it? | 52 |
| `share_caption_daily` | Günün Çarkı: {correct}/{total} doğru. Sen kaç yaparsın? | Today's wheel: {correct}/{total}. What's your score? | 56 |
| `share_caption_streak` | {n} gündür her gün bir çark. Sen de dene. | A wheel a day for {n} days. Join in. | 52 |
| `share_caption_score` | A'dan Z'ye {correct}/{total} doğru. Sen kaç yaparsın? | {correct}/{total} on the A to Z wheel. What's your score? | 56 |
| `share_message` | Lexi'de oynuyorum. | Playing on Lexi. | 60 |
| `share_message_link` | Lexi'de oynuyorum: {link} | Playing on Lexi: {link} | 60 |
| `share_cta` | Paylaş | Share | 14 |
| `share_error` | Paylaşım başlatılamadı. | Couldn't open sharing. | 34 |

## 8. Rating request

No app copy: the store shows its own review prompt (`docs/GAME_RULES.md` §14, ADR 0024). The old pre-question dialog
("Enjoying Lexi?", `rate_*`) is gone because both stores forbid gating a review request on sentiment. The only copy is the
About row `about_link_rate` (TR "Uygulamayı puanla", EN "Rate the app"), which opens the store listing (needs design).

## 9. Streak and daily vocabulary (reference)

| Key | TR | EN | Budget |
|---|---|---|---|
| `home_streak_badge` | {n} gün seri | {n}-day streak | 14 |
| `home_daily_goal_progress` | Bugün {done}/{goal} | Today {done}/{goal} | 16 |
| `home_daily_goal_reached` | Hedefe ulaşıldı | Goal reached | 20 |
| `game_combo_badge` | x{n} SERİ | x{n} COMBO | 10 |
| `result_best_streak` | en iyi serin ×{n} | best combo ×{n} | 24 |
| `home_joker_gift_daily` | Günün hediyesi: +{n} joker | Daily gift: +{n} joker | 36 |
| `home_joker_gift_streak` | 7 günlük seri bonusu: +{n} joker | 7-day streak bonus: +{n} joker | 42 |
| `home_joker_gift_combined` | Günün hediyesi ve seri bonusu: +{n} joker | Daily gift & streak bonus: +{n} jokers | 48 |

Home badge hidden at 0; distinct from the in-game combo (see `DECISIONS.md`).

