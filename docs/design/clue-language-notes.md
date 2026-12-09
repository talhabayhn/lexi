# Clue language picker: onboarding step 1 + settings sheet

Status: **DESIGN, approved by owner delegation (2026-12), not implemented.** Part of the "English clues" milestone
(`docs/plans/GLOBAL-PLAN-tr.md`, ADR to follow). Screens:

| File | What |
|---|---|
| `screens/25-onboarding-clue-language` (TR UI) / `25b-…-en` (EN UI) | onboarding step 1 of 3, replaces the old step 1 "Türkçe ipucu, İngilizce kelime" |
| `screens/26-settings-clue-language-sheet` (TR UI, English selected) / `26b-…-en` (EN UI) | bottom sheet opened by the `11-settings` "İpucu dili" row |
| `source/25-26-clue-language.gen.py` | generator of the four HTML files (copy table, option-card markup); re-run it, then render the PNGs (2×, 390×844) |

Colors in these HTML files are already the `LexiTheme` token hex values (`tokens.md`), not the older canvas export hex.

## 1. Component: `ClueLanguageOption` (new, `core:designsystem` or `feature:settings` shared UI)
One card per clue language, used in both places. Radio-group semantics (one selected).

- Card: `white`, border `regular` 3 `ink`, padding 14, column gap 12. **Selected:** `s4` hard shadow. Unselected: flat.
  Pressed: the standard pressed motion (translate by the shadow offset, `motion.md`); unselected cards press without shadow.
- Top row (gap 12, top-aligned): **radio** 28 circle, 3 `ink` border, `white`; selected = `blue` fill with a 12 `yellow`
  dot, 2 `ink` border (the switch-knob look of `11-settings`). Text column (gap 2): name `heading20` (20/800, line 1.2),
  description `caption14` (14/500, line 1.4) `inkMuted`.
- Preview box: `cream`, border `thin` 2 `ink`, padding 10×12, row gap 12. Letter chip 36 square `ink` fill, `cream`
  letter 18/800 (the wheel's "current letter" look). Column gap 2: label `label` 11/700 0.14em uppercase (from the string
  resource, never `uppercase()`), clue 17/800 line 1.15.
- The preview is **always the same card** (`a1-kitchen`, letter K): TR clue "yemek pişirilen ev bölümü", EN clue
  "the room where you cook food". Hardcoded preview strings live in string resources (they are copy, not content).
  The label reads in the **UI language** (İPUCU · İSİM / CLUE · NOUN), as in the game.
- Language names are endonyms and are not translated: "Türkçe", "English". Descriptions are in the UI language.
- Screen reader: the whole card is one node, role RadioButton, `selected` state, label "<name>. <description>"; the
  preview is hidden (`aria-hidden`), it only illustrates.

## 2. Onboarding step 1 (`25`, `25b`)
Layout from top: step indicator (step 1 filled) + Atla/Skip (unchanged from the current step 1); compact illustration
(height 112: circle 100 `blue`, square 75 `red`, leaf 56 `yellow` with "A" 28/800, borders 3, positions in the HTML);
gap 20; title `display` 34/800 line 1.05; gap 10; body 16/500 line 1.5; gap 20; radio group (gap 14); primary button
pinned at the bottom (same `Devam` button as today: 64 high, `red`, `s6`).

Behavior:
- **Order and default** follow the device locale on first launch: `tr` → Türkçe first and selected; any other → English
  first and selected. Nothing is stored until the player leaves the step (Devam, Atla, or back), then the shown
  selection is stored as `Settings.clueLanguage`. Atla keeps the shown selection.
- Tapping a card selects it (no auto-advance). Selection change: radio fill 120 ms, shadow appears with the pressed
  motion reversed; reduced motion → instant.
- Step 2 and 3 are unchanged. The step-1 copy "Türkçe ipucu, İngilizce kelime" is retired; its "ipucunu oku…" rule line
  moves to step 2's body if the owner wants it kept (copy decision, default: drop it, the game teaches it).
- Small screens / large fonts: the body between the header and the pinned button scrolls (the 1.0.13 "pinned primary
  actions" rule); at 320×568 the illustration is hidden (height 0) before anything else shrinks.
- Tablet (≥ 600 dp): content column max width as the other onboarding steps; the two cards stay stacked.
- Analytics: no new event; `onboarding_complete` gets the `clue_lang` parameter (`ANALYTICS.md`).

## 3. Settings: "İpucu dili" row + sheet (`26`, `26b`)
- Row (`11-settings`, DİL section): the caption "Yakında başka diller" and the non-clickable state are removed. The row
  is a normal value row with chevron: value "Türkçe" / "English" (endonyms, like the cards). Screen reader:
  "İpucu dili: English, düğme".
- Tapping opens a `BottomSheet` (`components.md`: cream, 4 top border `ink`, scrim `ink` 55 %, padding 20/20/28,
  gap 14): title `heading24` + close `IconButton` 44 (×), the radio group (same cards, same order rule: UI-language
  language first), then a note `caption13` `inkMuted`:
  - TR: "Bir sonraki çarktan itibaren geçerli. LGS paketi yalnızca Türkçe ipuçlarıyla oynanır."
  - EN: "Applies from your next wheel. The LGS pack is available with Turkish clues only."
- Selecting a card stores the setting **immediately** and keeps the sheet open (the radio moves), so the player sees
  the result; close via ×, scrim tap or back. A game in progress (paused, opened from the pause menu → Ayarlar) keeps
  its language until it ends (`GAME_RULES.md` addition with the ADR).
- The sheet scrolls if it does not fit (font scale 200 %); it never covers the status bar.

## 4. Copy (string resources)
| Key (proposal) | TR | EN |
|---|---|---|
| `onboarding_clue_title` | İpucun hangi dilde olsun? | Pick your clue language |
| `onboarding_clue_body` | Kelimeyi bu ipucundan bulacaksın. Ayarlar'dan istediğin zaman değiştirebilirsin. | You'll find each word from this clue. You can change it any time in Settings. |
| `clue_lang_tr_desc` | İngilizce kelimeyi Türkçe ipucundan bul. | Turkish clues, for Turkish speakers. |
| `clue_lang_en_desc` | İngilizce tanımdan bul. Orta seviye ve üstü için ideal. | Find the word from a short English definition. |
| `clue_preview_label` | İPUCU · İSİM | CLUE · NOUN |
| `clue_preview_tr` | yemek pişirilen ev bölümü | (same, it is the Turkish clue) |
| `clue_preview_en` | the room where you cook food | (same) |
| `settings_clue_sheet_title` | İpucu dili | Clue language |
| `settings_clue_sheet_note` | Bir sonraki çarktan itibaren geçerli. LGS paketi yalnızca Türkçe ipuçlarıyla oynanır. | Applies from your next wheel. The LGS pack is available with Turkish clues only. |
| `clue_lang_name_tr` / `_en` | Türkçe / English | Türkçe / English |

## 5. Release gating
Until the English content passes its coverage check for every shipped level, release builds keep today's row
(Türkçe, no chevron) and today's onboarding step 1; the new UI is behind a feature flag, on in debug builds.
