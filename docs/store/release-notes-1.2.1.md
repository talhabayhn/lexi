# Release notes 1.2.1

Consolidated store release notes covering everything since **1.1.5** (the last version published to the stores; 1.2.0
was never published to production). The store blocks are the 1.2.0 ones, unchanged.
Limits: App Store What's New ≤ 4000, Promotional Text ≤ 170, Play release notes ≤ 500 characters per language
(`python docs/store/check-limits.py` checks every block below).
EN blocks follow `listing-1.2-en.md` "What's new 1.2" and never mention Turkish; TR blocks lead with the new clue language.

## What changed since 1.1.5
- English clues (ADR 0029): every card of all six levels (5,033 cards) has a short English definition, so the game can be
  played in English only. The clue language is chosen on onboarding step 1 (new installs: device language if it has
  clues, else English) and changed any time in Settings > Clue language. Existing players keep Turkish clues, their
  progress, notebook and saved game, and see no onboarding again.
- Long clues fit on small screens instead of being cut.
- Content: Turkish clue senses tidied, example sentences in US usage with neutral content, British-only senses labelled.
- English UI wording smoothed; the invite message and notebook search name the clue language in use.
- Small fixes: the open notebook follows a clue language change at once; onboarding shows an error instead of stopping
  silently when a choice can't be saved.

## What changed since 1.2.0 (internal, not store text)
- Streak reminders say "complete a wheel"; the bonus-day reminder says "today" instead of "tomorrow".
- EN in-game combo badge "×N COMBO" / result "best combo".
- `game_finish` analytics sends `end` (how the wheel ended).
- Home's exam tile and review count follow the clue language (no hidden LGS cards counted in English mode); the review
  reminder count does the same.
- Reminder word meanings are no longer cut mid-word.

## App Store: Promotional Text (≤ 170)

Same text as `listing-1.2-tr.md` / `listing-1.2-en.md` (one source; the store page sells, the notes tell what changed).

### TR
```
Türkçe ipucunu oku, İngilizce kelimeyi bul, A'dan Z'ye çarkı bitir. Reklam yok, üyelik yok. Yeni: istersen İngilizce ipuçlarıyla oyna.
```

### EN
```
Read a short clue, guess the English word, clear the A–Z wheel. Nearly 5,000 words from A1 to native, a new Daily Wheel every day and no ads.
```

## App Store: What's New (≤ 4000)

### TR
```
Lexi 1.2 ile İngilizce ipuçları geldi.

• Artık İngilizce ipuçlarıyla da oynayabilirsin (Ayarlar > İpucu dili). Altı seviyenin tamamında her kelimenin kısa bir İngilizce tanımı var; istersen yalnızca İngilizce oyna, istersen Türkçe ipuçlarıyla devam et.
• Uzun ipuçları küçük ekranlarda artık kesilmeden sığıyor.
• Daha net ipuçları ve örnek cümleler: Türkçe ipuçlarının anlamları toparlandı, birçok örnek cümle iyileştirildi.
• Arkadaşını davet et mesajı ve defterdeki arama, kullandığın ipucu dilini söylüyor.
• Küçük düzeltmeler: ipucu dilini değiştirdiğinde açık defter hemen güncelleniyor; ilk açılışta bir seçim kaydedilemezse uyarı görüyorsun.

İpucu dilin Türkçe kalır; ilerlemen, defterin, istatistiklerin ve kayıtlı oyunun aynen duruyor.
```

### EN
```
Lexi 1.2 lets you play in English only.

• Every word in all six levels, from A1 to native, now has a short English definition, so you need no other language. Choose your clue language in Settings.
• Long clues fit better on small phones instead of being cut off.
• Clearer clues and example sentences: many example sentences were improved.
• The invite message and the notebook search name your clue language.
• Small fixes: the notebook updates right away when you change the clue language, and first-run setup tells you when a choice could not be saved.

Your clue language, progress, notebook, stats and saved games stay as they are.
```

## Play Console release notes (≤ 500)

### tr-TR
```
Lexi 1.2 ile İngilizce ipuçları geldi:
• Artık İngilizce ipuçlarıyla da oynayabilirsin (Ayarlar > İpucu dili): altı seviyede her kelimenin kısa bir İngilizce tanımı var.
• Uzun ipuçları küçük ekranlarda kesilmeden sığıyor.
• Daha net ipuçları ve örnek cümleler.
• Küçük düzeltmeler.
İpucu dilin Türkçe kalır; ilerlemen ve defterin aynen duruyor.
```

### en-US
```
Play in English only: every word now has a short English definition, so you need no other language. Choose your clue language in Settings. Long clues fit better on small phones, and many example sentences were improved.
```
