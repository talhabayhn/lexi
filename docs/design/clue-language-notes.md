# Clue language picker: onboarding step 1 + settings sheet

Status: **DESIGN rev 3 (2026-12-09), owner delegated the design; implemented in Phase 2C-2, shipping in 1.2.** Part of the "English clues"
milestone (`docs/plans/GLOBAL-PLAN-tr.md`, ADR to follow).

| File | What |
|---|---|
| `screens/25-onboarding-clue-language` | onboarding step 1, device language Turkish: two relevant clue languages |
| `screens/25b-onboarding-clue-language-en` | onboarding step 1, device language English (or any language without clues): one card |
| `screens/26-settings-clue-language-sheet` (TR UI) / `26b-…-en` (EN UI) | `11-settings` DİL section + the clue language sheet (full list) |
| `source/25-26-clue-language.gen.py` | generator of the four HTML files; re-run, then render the PNGs (2×, 390×844) |

Colors in these HTML files are the `LexiTheme` token hex values (`tokens.md`), not the older canvas export hex.

## 0. Model: no language is special
- A **course** is *(target language, clue language)*. The target is the language of the answers (today only English);
  the clue language is the language the clue is written in. "Same language" (English clue → English word) is a normal
  course, not a special mode.
- **Turkish is not special anywhere in this UI.** It is one clue language among the available ones, chosen by the
  same rules as French or Spanish will be.
- **Available clue languages** for a target = the languages whose content passed the compiler coverage check for every
  shipped level (`CONTENT.md`). The UI reads this list from content; adding a language needs no design change.
- **Relevant clue languages** (shown as cards in onboarding), in this order:
  1. the device language, if it is available as a clue language for the target;
  2. the target language itself (monolingual).
  Duplicates collapse (an English device sees one card). Everything else is only in the full list.

  | Device language | Cards in onboarding (today: target English, clues TR + EN) |
  |---|---|
  | Turkish | Türkçe (selected), English |
  | English | English (single card, no radio) |
  | French, today | English (single card); French appears once French clues ship |
  | French, after French clues ship | Français (selected), English |

- The target-language row ("Öğrendiğin dil" / "Learning") is shown muted and not tappable while English is the only
  target. When a second target exists it becomes a picker and onboarding gets a "what do you want to learn" step before
  this one (design then; the model already fits, e.g. French clue → French word).

## 1. Component: `ClueLanguageOption` (onboarding card)
- Card: `white`, border 3 `ink`, padding 14, column gap 12. **Selected:** `s4` hard shadow; unselected flat.
  Pressed: the standard pressed motion (`motion.md`).
- Top row (gap 12): **radio** 28 circle, border 3 `ink`; selected = `blue` fill + 12 `yellow` dot with 2 `ink` border
  (the settings switch knob). **Single-card layout: no radio**, the card is shown selected (shadow) and is not a control.
  Text column (gap 2): endonym 20/800 line 1.2, description 14/500 line 1.4 `inkMuted` (UI language).
- `CluePreview` inside: `cream`, border 2 `ink`, padding 10×12, gap 12; letter chip 36 `ink` square, `cream` "K"
  18/800; label 11/700 0.14em (UI language, from strings, uppercase in the resource) + clue 17/800 line 1.15.
- **The preview text is read from content.db**: the clue of card `a1-kitchen` in that clue language. No per-language
  strings in the app, so a new clue language shows its own preview automatically. If the card is missing in a
  language, the compiler fails (the sample card is part of the coverage check).
- Screen reader: one node, role RadioButton (none in the single-card layout), label "<endonym>. <description>";
  the preview is hidden.

## 2. Onboarding step 1 (`25`, `25b`)
- Header as today (step indicator 1/3, Atla/Skip). Title `display` 34/800, body 16/500.
  - Two cards: TR "İpucun hangi dilde olsun?" / EN "Choose your clue language".
  - One card: TR "İpuçların böyle görünecek" / EN "Here's how your clues look".
- Illustration (compact, height 112) **only in the one-card layout**; the two-card layout has no illustration.
- Under the cards: text link "Başka bir dil seç ›" / "Choose another clue language ›" (15/700 underlined, 44 high),
  shown only when the full list has a language that is not on screen. It opens the same sheet as settings (§3); the
  choice made there replaces the cards' selection (if it is not one of the cards, it is shown as the single card).
- Primary button pinned at the bottom (Devam / Continue). Atla/Skip and back keep the shown selection; the selection is
  stored as `Settings.clueLanguage` when the step is left.
- Small screens / large fonts: content scrolls between header and pinned button; at 320×568 the illustration is hidden.
- Implementation thresholds (not in the design, chosen so the cards, link and pinned button always fit; `ClueStepDefaults`):
  the illustration is hidden below a page height of **680dp** (this also hides it on 360×640, not only 320×568) and
  above a font scale of **1.3**. Move them into designsystem tokens if a second screen needs them.
- The old step-1 copy "Türkçe ipucu, İngilizce kelime" is retired (it names a language).

## 3. Settings: DİL section + sheet (`26`, `26b`)
- DİL section order: **Öğrendiğin dil** (muted, no chevron, today always "İngilizce"/"English"), **İpucu dili**
  (value = endonym, chevron), Arayüz dili, Aksan. The old caption "Yakında başka diller" is removed.
  The accent row is renamed "Aksan" / "Accent" (it belongs to the target language, not to English specifically).
- Sheet (`BottomSheet`: cream, 4 top border, scrim 55 %, padding 20/20/28, gap 14): title 24/800 + close 44;
  **preview** of the selected language (`CluePreview`, white, border 3, `s3`); label "MEVCUT DİLLER" /
  "AVAILABLE LANGUAGES"; **language list** (`ListCard` rows, min 60, padding 8×14): endonym 17/800 + the language name
  in the UI language 13/500 `inkMuted` (hidden when equal to the endonym); selected row = `ink` fill, `yellow` name,
  `cream` subtitle, yellow check (the reminder-sheet time list look). Rows sorted: device language, target language,
  then alphabetical by endonym. The list scrolls inside the sheet when long.
- Selecting a row stores the setting immediately, updates the preview, keeps the sheet open.
- The list shows available languages only: no "coming soon" languages anywhere (onboarding, settings, sheet).
- Stored language not available (a release build without it): the same sheet opens over Home, not the whole
  onboarding, with one extra note line between the title row and the preview: `bodyStrong15` `ink`, `white` box,
  border 2 `ink`, padding 10×12 (copy `clue_lang_unavailable_note` in §5). Closed without a choice, the app stores the
  relevant-language pick (device language if available, else the target language, else the first available;
  `resolveClueLanguage`).
- Note `caption13` `inkMuted`: "Bir sonraki çarktan itibaren geçerli." / "Applies from your next wheel." plus, only when
  the content has a pack restricted to one clue language (today LGS → Turkish) **and** the UI language is that
  language, the pack line ("LGS paketi Türkçe ipuçlarıyla oynanır."). Players outside Turkey never see it.

## 4. Language-specific features (rule, not only LGS)
Exam packs and other content tied to a country are filtered by their own `clue_languages` metadata, never by
"is Turkish". LGS lists `tr`; TOEFL/IELTS (future) list every clue language they ship with.

## 5. Copy (string resources)
| Key (proposal) | TR | EN |
|---|---|---|
| `onboarding_clue_title_choice` | İpucun hangi dilde olsun? | Choose your clue language |
| `onboarding_clue_title_single` | İpuçların böyle görünecek | Here's how your clues look |
| `onboarding_clue_body` | Kelimeyi bu ipucundan bulacaksın. İstediğin zaman değiştirebilirsin. | You'll find each English word from a short definition. You can change this any time. (one-card EN layout; two-card: "You'll find each English word from this clue. You can change it any time.") |
| `clue_lang_desc_same` (target = clue) | Kelimeyi İngilizce tanımından bul. | Find each word from a short English definition. |
| `clue_lang_desc_other` (`%1$s` = language name in UI language) | Kelimeyi %1$s ipucundan bul. | Find each word from a %1$s clue. |
| `clue_lang_other` | Başka bir dil seç | Choose another clue language |
| `clue_preview_label` | İPUCU · İSİM | CLUE · NOUN |
| `settings_target_language` | Öğrendiğin dil | Learning |
| `settings_clue_sheet_title` / `settings_clue_available` | İpucu dili / MEVCUT DİLLER | Clue language / AVAILABLE LANGUAGES |
| `settings_clue_sheet_note` | Bir sonraki çarktan itibaren geçerli. | Applies from your next wheel. |
| `settings_accent` | Aksan | Accent |
| `clue_lang_unavailable_note` | İpucu dilin bu sürümde yok. Oynamaya devam etmek için bir dil seç. | Your clue language isn't in this version. Pick one to keep playing. |
| `clue_sheet_note_pack` (`%1$s` pack title, `%2$s` language name in UI language; the whole note, one resource, never two sentences joined in code) | Bir sonraki çarktan itibaren geçerli. %1$s paketi %2$s ipuçlarıyla oynanır. | Applies from your next wheel. The %1$s pack is played with %2$s clues. |

Language endonyms come from one table in code (`LanguageNames`, `core:domain`: codes and endonyms only, proper names,
not translations). The name in the UI language ("İngilizce", "Turkish") is a string resource `language_name_<code>`
(TR + EN) in the UI layer; a code without one shows the endonym only. Turkish grammar note: `%1$s ipucundan` needs the name in the right form ("Türkçe ipucundan", "Fransızca ipucundan" works for
every "-ca/-ce" name; check each new language).

## 6. Release gating
Until a second clue language passes coverage for every shipped level, release builds keep today's settings row and
onboarding step 1; the new UI shows only when the build offers at least two clue languages (no flag; dev languages come from
`FeatureFlags.devClueLanguages`). From 1.2 Turkish and English both ship (`content/meta.json`), so release builds show
the picker; `ShippedClueLanguagesTest` pins that to the content.
