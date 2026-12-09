import pathlib
OUT = pathlib.Path("/home/user/lexi/docs/design/screens")
# Token hex values from docs/design/tokens.md (LexiColors)
CREAM, WHITE, INK, RED, BLUE, YELLOW, MUTED = "#F7F4EE", "#FFFFFF", "#1F242D", "#E0534C", "#3D68B2", "#E29E2E", "#606673"

HEAD = """<!doctype html>
<html lang="{lang}"><head>
<meta charset="utf-8">
<title>Lexi – {title}</title>
<!-- Values are LexiTheme tokens (docs/design/tokens.md): cream {CREAM}, white, ink {INK}, red {RED}, blue {BLUE},
     yellow {YELLOW}, inkMuted {MUTED}; shadows s3/s4/s6; borders thin 2 / regular 3 / thick 4. 1 CSS px = 1 dp. -->
<style>
@font-face{{font-family:Jost;font-weight:500;src:url(../fonts/Jost-Medium.ttf)}}
@font-face{{font-family:Jost;font-weight:600;src:url(../fonts/Jost-SemiBold.ttf)}}
@font-face{{font-family:Jost;font-weight:700;src:url(../fonts/Jost-Bold.ttf)}}
@font-face{{font-family:Jost;font-weight:800;src:url(../fonts/Jost-ExtraBold.ttf)}}
body{{margin:0}}
*{{box-sizing:border-box}}
.frame{{position:relative;width:390px;height:844px;background:{CREAM};color:{INK};font-family:Jost,sans-serif;overflow:hidden}}
/* ClueLanguageOption: the shared option card (onboarding step 1 and the settings sheet) */
.opt{{display:flex;flex-direction:column;gap:12px;padding:14px;border:3px solid {INK};background:{WHITE};text-align:left}}
.opt.sel{{box-shadow:4px 4px 0 {INK}}}
.opt .top{{display:flex;align-items:flex-start;gap:12px}}
.radio{{width:28px;height:28px;flex-shrink:0;margin-top:1px;border:3px solid {INK};border-radius:50%;background:{WHITE};display:flex;align-items:center;justify-content:center}}
.opt.sel .radio{{background:{BLUE}}}
.opt.sel .radio::after{{content:"";width:12px;height:12px;border-radius:50%;background:{YELLOW};border:2px solid {INK}}}
.opt .txt{{flex:1;display:flex;flex-direction:column;gap:2px}}
.opt .name{{font-weight:800;font-size:20px;line-height:1.2}}
.opt .desc{{font-weight:500;font-size:14px;line-height:1.4;color:{MUTED}}}
.prev{{display:flex;align-items:center;gap:12px;padding:10px 12px;border:2px solid {INK};background:{CREAM}}}
.chip{{width:36px;height:36px;flex-shrink:0;background:{INK};color:{CREAM};display:flex;align-items:center;justify-content:center;font-weight:800;font-size:18px}}
.prev .col{{flex:1;display:flex;flex-direction:column;gap:2px}}
.lbl{{font-weight:700;font-size:11px;letter-spacing:.14em}}
.clue{{font-weight:800;font-size:17px;line-height:1.15}}
.note{{font-weight:500;font-size:13px;line-height:1.45;color:{MUTED}}}
.btn-red{{height:64px;width:100%;background:{RED};color:{WHITE};border:3px solid {INK};box-shadow:6px 6px 0 {INK};font-family:Jost,sans-serif;font-weight:800;font-size:24px;letter-spacing:.06em}}
.icon-btn{{width:44px;height:44px;border:3px solid {INK};background:{WHITE};display:flex;align-items:center;justify-content:center;padding:0}}
.row{{display:flex;align-items:center;gap:10px;min-height:52px;padding:0 12px}}
.row+.row{{border-top:2px solid {INK}}}
.row .l{{flex:1;font-weight:600;font-size:16px}}
.row .v{{font-weight:800;font-size:15px;display:flex;align-items:center;gap:6px}}
.sec{{font-weight:700;font-size:12px;letter-spacing:.14em}}
</style>
</head>
<body>
"""
CHEV = f'<svg aria-hidden="true" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="{INK}" stroke-width="3" stroke-linecap="square"><path d="M9 5l7 7-7 7"></path></svg>'
CLOSE = f'<svg aria-hidden="true" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="{INK}" stroke-width="3" stroke-linecap="square"><path d="M6 6l12 12M18 6L6 18"></path></svg>'
BACK = f'<svg aria-hidden="true" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="{INK}" stroke-width="3" stroke-linecap="square"><path d="M15 5l-7 7 7 7"></path></svg>'

def opt(name, desc, label, clue, selected, a11y):
    cls = "opt sel" if selected else "opt"
    return f'''<div class="{cls}" role="radio" aria-checked="{str(selected).lower()}" aria-label="{a11y}">
      <div class="top"><div class="radio" aria-hidden="true"></div>
        <div class="txt"><span class="name">{name}</span><span class="desc">{desc}</span></div></div>
      <div class="prev" aria-hidden="true"><div class="chip">K</div>
        <div class="col"><span class="lbl">{label}</span><span class="clue">{clue}</span></div></div>
    </div>'''

COPY = {
  "tr": dict(
    tr_desc="İngilizce kelimeyi Türkçe ipucundan bul.",
    en_desc="İngilizce tanımdan bul. Orta seviye ve üstü için ideal.",
    label="İPUCU · İSİM",
    ob_title="İpucun hangi dilde olsun?", ob_body="Kelimeyi bu ipucundan bulacaksın. Ayarlar'dan istediğin zaman değiştirebilirsin.",
    step="Adım 1/3", skip="Atla", next="Devam",
    sheet_title="İpucu dili",
    sheet_note="Bir sonraki çarktan itibaren geçerli. LGS paketi yalnızca Türkçe ipuçlarıyla oynanır.",
    settings="Ayarlar", sec_lang="DİL", ui_lang="Arayüz dili", ui_val="Sistem", clue_lang="İpucu dili", accent="İngilizce aksanı",
    sec_learn="ÖĞRENME", reminder="Günlük hatırlatma", goal="Günlük hedef", goal_val="1 çark", close="Kapat", back="Geri",
    tr_a11y="Türkçe. İngilizce kelimeyi Türkçe ipucundan bul.", en_a11y="English. İngilizce tanımdan bul.",
  ),
  "en": dict(
    tr_desc="Turkish clues, for Turkish speakers.",
    en_desc="Find the word from a short English definition.",
    label="CLUE · NOUN",
    ob_title="Pick your clue language", ob_body="You'll find each word from this clue. You can change it any time in Settings.",
    step="Step 1/3", skip="Skip", next="Continue",
    sheet_title="Clue language",
    sheet_note="Applies from your next wheel. The LGS pack is available with Turkish clues only.",
    settings="Settings", sec_lang="LANGUAGE", ui_lang="App language", ui_val="System", clue_lang="Clue language", accent="English accent",
    sec_learn="LEARNING", reminder="Daily reminder", goal="Daily goal", goal_val="1 wheel", close="Close", back="Back",
    tr_a11y="Türkçe. Turkish clues, for Turkish speakers.", en_a11y="English. Find the word from a short English definition.",
  ),
}
TR_CLUE, EN_CLUE = "yemek pişirilen ev bölümü", "the room where you cook food"

def options(lang, sel):
    c = COPY[lang]
    tr = opt("Türkçe", c["tr_desc"], c["label"], TR_CLUE, sel == "tr", c["tr_a11y"])
    en = opt("English", c["en_desc"], c["label"], EN_CLUE, sel == "en", c["en_a11y"])
    # The device-locale language is listed first (TR UI: Türkçe first; any other UI: English first).
    return (tr, en) if lang == "tr" else (en, tr)

def onboarding(lang, sel, fname):
    c = COPY[lang]; a, b = options(lang, sel)
    html = HEAD.format(lang=lang, title="Onboarding – ipucu dili" if lang=="tr" else "Onboarding – clue language", CREAM=CREAM, INK=INK, RED=RED, BLUE=BLUE, YELLOW=YELLOW, MUTED=MUTED, WHITE=WHITE)
    html += f'''<div class="frame" style="padding:24px 20px 28px;display:flex;flex-direction:column;gap:20px">
  <div style="display:flex;align-items:center;justify-content:space-between">
    <div style="display:flex;gap:6px" aria-label="{c["step"]}">
      <div style="width:28px;height:8px;background:{INK}"></div>
      <div style="width:28px;height:8px;border:2px solid {INK}"></div>
      <div style="width:28px;height:8px;border:2px solid {INK}"></div>
    </div>
    <button style="height:44px;padding:0 8px;border:none;background:transparent;color:{INK};font-family:Jost,sans-serif;font-weight:700;font-size:15px;text-decoration:underline">{c["skip"]}</button>
  </div>
  <!-- compact version of the step-1 illustration (onboarding shapes at 0.5 scale) -->
  <div aria-hidden="true" style="position:relative;height:112px">
    <div style="position:absolute;left:0;top:0;width:100px;height:100px;border-radius:50%;background:{BLUE};border:3px solid {INK}"></div>
    <div style="position:absolute;left:70px;top:25px;width:75px;height:75px;background:{RED};border:3px solid {INK}"></div>
    <div style="position:absolute;left:45px;top:50px;width:56px;height:56px;background:{YELLOW};border:3px solid {INK};border-radius:50% 0 50% 0;display:flex;align-items:center;justify-content:center;font-weight:800;font-size:28px">A</div>
  </div>
  <div style="display:flex;flex-direction:column;gap:10px">
    <span style="font-weight:800;font-size:34px;line-height:1.05">{c["ob_title"]}</span>
    <span style="font-weight:500;font-size:16px;line-height:1.5">{c["ob_body"]}</span>
  </div>
  <div role="radiogroup" style="display:flex;flex-direction:column;gap:14px">
    {a}
    {b}
  </div>
  <div style="margin-top:auto"><button class="btn-red">{c["next"]}</button></div>
</div>
</body></html>
'''
    (OUT / fname).write_text(html)

def sheet(lang, sel, fname):
    c = COPY[lang]; a, b = options(lang, sel)
    val = "Türkçe" if sel == "tr" else "English"
    html = HEAD.format(lang=lang, title="Ayarlar – ipucu dili" if lang=="tr" else "Settings – clue language", CREAM=CREAM, INK=INK, RED=RED, BLUE=BLUE, YELLOW=YELLOW, MUTED=MUTED, WHITE=WHITE)
    html += f'''<div class="frame">
  <!-- page behind the sheet: 11-settings scrolled so the DİL section sits under the title; the İpucu dili row now has a chevron and no caption -->
  <div style="padding:24px 20px 20px;display:flex;flex-direction:column;gap:14px">
    <div style="display:flex;align-items:center;gap:12px"><div class="icon-btn" aria-label="{c["back"]}">{BACK}</div><span style="font-weight:800;font-size:28px">{c["settings"]}</span></div>
    <div style="display:flex;flex-direction:column;gap:6px"><span class="sec">{c["sec_lang"]}</span>
      <div style="border:3px solid {INK};background:{WHITE}">
        <div class="row"><span class="l">{c["ui_lang"]}</span><span class="v">{c["ui_val"]}{CHEV}</span></div>
        <div class="row"><span class="l">{c["clue_lang"]}</span><span class="v">{val}{CHEV}</span></div>
        <div class="row"><span class="l">{c["accent"]}</span><span class="v">US{CHEV}</span></div>
      </div></div>
  </div>
  <div style="position:absolute;inset:0;background:rgba(31,36,45,.55)"></div>
  <div role="dialog" aria-label="{c["sheet_title"]}" style="position:absolute;left:0;right:0;bottom:0;padding:20px 20px 28px;background:{CREAM};border-top:4px solid {INK};display:flex;flex-direction:column;gap:14px">
    <div style="display:flex;align-items:center;justify-content:space-between">
      <span style="font-weight:800;font-size:24px">{c["sheet_title"]}</span>
      <button class="icon-btn" aria-label="{c["close"]}">{CLOSE}</button>
    </div>
    <div role="radiogroup" style="display:flex;flex-direction:column;gap:14px">
      {a}
      {b}
    </div>
    <span class="note">{c["sheet_note"]}</span>
  </div>
</div>
</body></html>
'''
    (OUT / fname).write_text(html)

onboarding("tr", "tr", "25-onboarding-clue-language.html")
onboarding("en", "en", "25b-onboarding-clue-language-en.html")
sheet("tr", "en", "26-settings-clue-language-sheet.html")
sheet("en", "en", "26b-settings-clue-language-sheet-en.html")
print("ok")
