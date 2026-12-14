#!/usr/bin/env python3
"""Store graphics for Google Play and the App Store, regenerated from the app's real screens.

    pip install pillow numpy
    python3 tools/store-graphics/build.py                    # images -> docs/store/graphics/**
    python3 tools/store-graphics/video.py                    # videos (needs ffmpeg + footage, see video.py)
    python3 tools/store-graphics/build.py --screens-dir DIR  # prefer PNGs from DIR (e.g. `gh run download`)
    python3 tools/store-graphics/build.py --out docs/store/graphics-1.2  # the 1.2 set; docs/store/graphics is 1.1.5

The normal way is CI: Actions -> store-graphics -> Run workflow. It re-records every Roborazzi screenshot with the
current theme, captures the gameplay footage (StoreFootageCapture), runs both scripts and uploads everything as the
`store-graphics` artifact (docs/RELEASE.md §9). Output is deterministic for the same inputs.

High-resolution sources: feature/*/StoreHiResCapture.kt re-renders every screen used here at xxxhdpi (4x, 1560 x 3376)
into feature/<module>/build/store-hires/<lang>/, so every store size is a downsample (nothing is upscaled). The 2x
goldens below are only a fallback for local runs without the capture. The feature graphic is drawn at 2x and
downsampled with Lanczos.

Sources (never invented UI):
  * Roborazzi screenshots under feature/*/src/androidHostTest/screenshots, rendered from the app's Compose code at
    390x844 dp @2x with LexiTheme (so they carry the current palette once re-recorded).
  * build/store-footage/<lang>/frame_*.png from StoreFootageCapture, and feature/*/build/store-screens/en/*.png from
    the StoreScreensCapture tests (owner's decision 2026-10-17: store images show real app states). Since 1.2 the
    English set is an English course: English UI and English clues (docs/store/listing-1.2-en.md "Screenshots").
  * The launcher icon geometry (androidApp/src/main/res/drawable/ic_launcher_*.xml, design 13-logo-and-icon
    option 1) in the current LexiColors, drawn here so the store icon always matches the app.

Required sizes, verified 2026-10 (Play Console help "Add preview assets", App Store Connect "Screenshot
specifications" / "App preview specifications"):
  Google Play
    - App icon: 512 x 512, 32-bit PNG, <= 1 MB, full square (Play applies the mask; no own rounding/shadow).
    - Feature graphic: 1024 x 500, JPEG or 24-bit PNG (no alpha). Required to publish; also the video cover.
    - Phone screenshots: 2-8, PNG/JPEG no alpha, <= 8 MB, each side 320-3840 px, long side <= 2x short side;
      2160 x 3840 (9:16) here, the largest allowed, so the Play web page stays sharp.
    - Preview video: a YouTube URL only (public or unlisted, ads off) -> play/promo-video-*.mp4 to upload there.
  App Store (iPhone only: TARGETED_DEVICE_FAMILY = 1, so no iPad set is needed)
    - 6.9" display: 1320 x 2868 portrait (primary; Apple scales it down for smaller iPhones).
    - 6.3" display: 1206 x 2622 portrait (the set App Store Connect's single iPhone slot accepts; upload this one).
    - 6.5" display: 1284 x 2778 portrait (only needed if 6.9" is missing; generated as a fallback).
    - 1-10 per localization, PNG/JPEG, RGB, no alpha.
    - App preview: 886 x 1920 portrait, 15-30 s, <= 30 fps, H.264 .mp4, <= 500 MB, up to 3 per localization.
    - App icon 1024 x 1024 comes from the build's asset catalog; appstore/app-icon-1024.png is the same art.
"""
from __future__ import annotations

import argparse
from pathlib import Path

from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parents[2]
OUT = ROOT / "docs" / "store" / "graphics"
FONTS = ROOT / "docs" / "design" / "fonts"
FOOTAGE = ROOT / "feature" / "game" / "build" / "store-footage"

# LexiColors (core/designsystem .../theme/LexiColors.kt, docs/design/tokens.md). Keep in sync when the theme changes.
CREAM = (0xF7, 0xF4, 0xEE)
INK = (0x1F, 0x24, 0x2D)
RED = (0xE0, 0x53, 0x4C)
BLUE = (0x3D, 0x68, 0xB2)
YELLOW = (0xE2, 0x9E, 0x2E)
WHITE = (0xFF, 0xFF, 0xFF)

SIZES = {
    "play/phone": (2160, 3840),
    "appstore/iphone-6.9": (1320, 2868),
    "appstore/iphone-6.5": (1284, 2778),
    "appstore/iphone-6.3": (1206, 2622),
}

# (source, band colour, headline[, layout]). "feature/<module>/<file>" = Roborazzi shot, "footage:<frame>" = footage
# frame, "footage:combo" = the footage frame at the combo burst (falls back to the second entry when the footage was
# not captured). Layout "hero" = the first image: the game board zoomed (HERO_CROP of the screen) plus the BADGE strip.
# Order and captions: docs/store/conversion-1.2.md (search results show the first three images, so each of them
# sells a different thing: the mechanic, the size of the course, the learning loop).
SCREENS = {
    "tr": [
        ("feature/game/GameScreen.png", RED, "Türkçe ipucunu oku,\nİngilizce kelimeyi bul", "hero"),
        ("feature/levels/CategoryPicker.png", INK, "5.000'e yakın kelime,\nA1'den ana dile"),
        ("feature/game/ResultScreen.png", BLUE, "Bilemediğin kelime\ndefterine eklenir"),
        ("feature/game/GameMotionComboBurst.png", YELLOW, "Seri yap,\npuanı katla"),
        # Onboarding step 1 on a Turkish device (feature/onboarding StoreHiResCapture): the clue language is a choice.
        ("store:onboarding/ClueLanguage.png", RED, "İpucu dilini sen seç:\nTürkçe ya da İngilizce"),
        ("feature/notebook/Notebook.png", BLUE, "Aralıklı tekrarla\nkalıcı öğren"),
        ("feature/stats/Stats.png", YELLOW, "İlerlemeni\nadım adım gör"),
        ("feature/game/JokerSheet.png", INK, "Takıldın mı?\nJoker kullan"),
    ],
    "en": [
        # English UI and clue language English (1.2, docs/store/listing-1.2-en.md "Screenshots").
        ("store:game/Game.png", RED, "Read the clue.\nGuess the word.", "hero"),
        ("feature/levels/CategoryPickerEn.png", INK, "Nearly 5,000 words,\nA1 to native"),
        ("store:game/Result.png", BLUE, "Every missed word\ngoes to your notebook"),
        ("footage:combo", YELLOW, "Build streaks,\nscore more"),
        ("store:notebook/Notebook.png", RED, "Spaced repetition\nmakes words stick"),
        ("store:home/Home.png", BLUE, "A daily wheel and\nduels with friends"),
        ("feature/stats/StatsEn.png", YELLOW, "Watch your\nprogress grow"),
        ("feature/game/JokerSheetEnglish.png", INK, "Stuck?\nUse a joker"),
    ],
}

# Facts of the release build (no ads, no account, all content on the device): docs/store/listing-*.md. No price
# words ("free"): App Store guideline 2.3.7 and Play's metadata policy keep pricing out of images and titles.
BADGE = {
    "tr": "REKLAMSIZ  ·  İNTERNETSİZ  ·  ÜYELİKSİZ",
    "en": "NO ADS  ·  WORKS OFFLINE  ·  NO SIGN-UP",
}

# Part of the game screen the hero image shows (fractions of its height): wheel, clue, answer and keyboard; not the
# timer row and the bottom buttons, so the board is as large as the image allows.
HERO_CROP = (0.088, 0.84)

FEATURE = {
    "tr": ("A'dan Z'ye İngilizce", "Türkçe ipucu, İngilizce kelime. Reklamsız, internetsiz."),
    "en": ("From A to Z in English", "Short clues, nearly 5,000 words. No ads."),
}


def font(weight: str, size: int) -> ImageFont.FreeTypeFont:
    return ImageFont.truetype(str(FONTS / f"Jost-{weight}.ttf"), size)


def hires_path(option: str, lang: str) -> Path | None:
    """The 4x capture of a source (StoreHiResCapture), or None for sources without one."""
    if option == "footage:combo":
        stem, module = "GameMotionComboBurst", "game"
    elif option.startswith("store:"):
        module, file = option.removeprefix("store:").split("/")
        stem = file.removesuffix(".png")
    elif option.startswith("feature/"):
        module, file = option.removeprefix("feature/").split("/")
        stem = file.removesuffix(".png")
    else:
        return None
    return ROOT / "feature" / module / "build" / "store-hires" / lang / f"{stem}.png"


def resolve(name: str, screens_dir: Path | None, lang: str = "tr") -> Path:
    """Path of a source screen (the 4x capture when present); `a|b` tries a first."""
    for option in name.split("|"):
        hi = hires_path(option, lang)
        if hi is not None and hi.exists():
            return hi
        if hi is not None:
            print(f"warning: no 4x capture for {option} ({lang}); falling back to the 2x source")
        if option == "footage:combo":
            path = combo_frame(lang)
        elif option.startswith("footage:"):
            path = FOOTAGE / lang / option.removeprefix("footage:")
        elif option.startswith("store:"):
            module, file = option.removeprefix("store:").split("/")
            path = ROOT / "feature" / module / "build" / "store-screens" / lang / file
        else:
            module, file = option.removeprefix("feature/").split("/")
            path = ROOT / "feature" / module / "src" / "androidHostTest" / "screenshots" / file
            if screens_dir is not None:
                path = next(iter(sorted(screens_dir.rglob(file))), path)
        if path.exists():
            return path
    raise SystemExit(f"missing source screen: {name}")


def combo_frame(lang: str) -> Path:
    """Footage frame with the combo burst at its middle keyframe (timeline.txt "combo" + 210 ms, motion.md #7)."""
    timeline = FOOTAGE / lang / "timeline.txt"
    if not timeline.exists():
        return FOOTAGE / lang / "missing"
    ms = next(int(line.split()[0]) for line in timeline.read_text().splitlines() if line.endswith(" combo"))
    return FOOTAGE / lang / f"frame_{(ms + 210) // 33:04d}.png"


def source(name: str, screens_dir: Path | None, lang: str = "tr") -> Image.Image:
    return Image.open(resolve(name, screens_dir, lang)).convert("RGB")


def app_icon(size: int) -> Image.Image:
    """Launcher icon (design 180 px units): cream, red left half, ink-ringed yellow disc, "L" outline from Jost."""
    ss = 4
    s = size * ss / 180
    img = Image.new("RGB", (size * ss, size * ss), CREAM)
    d = ImageDraw.Draw(img)
    d.rectangle((0, 0, 90 * s - 1, size * ss), fill=RED)
    d.ellipse((40 * s, 40 * s, 140 * s, 140 * s), fill=INK)
    d.ellipse((45 * s, 45 * s, 135 * s, 135 * s), fill=YELLOW)
    ell = [(76.976, 67.2), (76.976, 112), (107.504, 112), (107.504, 101.44), (89.392, 101.44), (89.392, 67.2)]
    d.polygon([(x * s, y * s) for x, y in ell], fill=INK)
    return img.resize((size, size), Image.LANCZOS)


def icon_wheel(size: int) -> Image.Image:
    """Play icon experiment B (conversion-1.2.md §5): design 13-logo-and-icon option 2 "Mini çark" in LexiColors,
    180 px units: blue field, cream ring, ink-bordered yellow square on the ring (the current letter), cream "L"."""
    ss = 4
    s = size * ss / 180
    img = Image.new("RGB", (size * ss, size * ss), BLUE)
    d = ImageDraw.Draw(img)
    d.ellipse((28 * s, 28 * s, 152 * s, 152 * s), outline=CREAM, width=int(6 * s))
    d.rectangle((76 * s, 20 * s, 104 * s, 48 * s), fill=INK)
    d.rectangle((79 * s, 23 * s, 101 * s, 45 * s), fill=YELLOW)
    f = font("ExtraBold", int(72 * s))
    tb = d.textbbox((0, 0), "L", font=f)
    d.text(((size * ss - (tb[2] - tb[0])) / 2 - tb[0], (size * ss - (tb[3] - tb[1])) / 2 - tb[1]), "L", font=f,
           fill=CREAM)
    return img.resize((size, size), Image.LANCZOS)


def fit_text(draw: ImageDraw.ImageDraw, text: str, max_w: int, max_h: int, start: int) -> ImageFont.FreeTypeFont:
    size = start
    while size > 12:
        f = font("ExtraBold", size)
        box = draw.multiline_textbbox((0, 0), text, font=f, spacing=int(size * 0.12))
        if box[2] - box[0] <= max_w and box[3] - box[1] <= max_h:
            return f
        size -= 2
    return font("ExtraBold", size)


def on_color(band: tuple[int, int, int]) -> tuple[int, int, int]:
    """tokens.md: text on yellow/white/cream is ink, on red/blue/ink white."""
    return INK if band in (YELLOW, WHITE, CREAM) else WHITE


def headline_band(img: Image.Image, box: tuple[int, int, int, int], band, text: str, u: float) -> None:
    d = ImageDraw.Draw(img)
    x0, y0, x1, y1 = box
    d.rectangle(box, fill=band)
    pad = int(72 * u)
    f = fit_text(d, text, x1 - x0 - 2 * pad, y1 - y0 - 2 * pad, int(104 * u))
    spacing = int(f.size * 0.12)
    tb = d.multiline_textbbox((0, 0), text, font=f, spacing=spacing)
    d.multiline_text((x0 + pad, y0 + (y1 - y0 - (tb[3] - tb[1])) // 2 - tb[1]), text, font=f, fill=on_color(band),
                     spacing=spacing)


def phone_layout(size: tuple[int, int], src_size: tuple[int, int]) -> tuple[int, int, int, int, int]:
    """(band_h, x, top, screen_w, screen_h) of the portrait frame; shared with video.py."""
    w, h = size
    u = w / 1080
    band_h = int(h * 0.22)
    top = band_h + int(64 * u)
    screen_h = h - top - int(64 * u)
    screen_w = int(screen_h * src_size[0] / src_size[1])
    if screen_w > int(w * 0.80):
        screen_w = int(w * 0.80)
        screen_h = int(screen_w * src_size[1] / src_size[0])
    return band_h, (w - screen_w) // 2, top, screen_w, screen_h


def aa_ellipse(img: Image.Image, box: tuple[int, int, int, int], fill) -> None:
    """Ellipse with smooth edges (4x supersampled mask)."""
    x0, y0, x1, y1 = box
    w, h = x1 - x0, y1 - y0
    mask = Image.new("L", (w * 4, h * 4), 0)
    ImageDraw.Draw(mask).ellipse((0, 0, w * 4 - 1, h * 4 - 1), fill=255)
    img.paste(fill, (x0, y0), mask.resize((w, h), Image.LANCZOS))


def portrait_background(size: tuple[int, int], band, headline: str, src_size=(780, 1688)) -> Image.Image:
    """Cream canvas, headline band and Bauhaus accents (circle, square) behind the screen slot."""
    w, h = size
    u = w / 1080
    img = Image.new("RGB", size, CREAM)
    d = ImageDraw.Draw(img)
    band_h, x, top, screen_w, screen_h = phone_layout(size, src_size)
    r = int(170 * u)
    aa_ellipse(img, (w - r - int(40 * u), band_h + int(120 * u), w + r - int(40 * u), band_h + int(120 * u) + 2 * r),
               YELLOW if band != YELLOW else BLUE)
    d.rectangle((-int(60 * u), h - int(520 * u), int(150 * u), h - int(310 * u)), fill=BLUE if band != BLUE else RED)
    headline_band(img, (0, 0, w, band_h), band, headline, u)
    d.rectangle((0, band_h, w, band_h + int(8 * u)), fill=INK)
    border = max(4, int(8 * u))
    shadow = int(18 * u)
    d.rectangle((x + shadow, top + shadow, x + screen_w + shadow, top + screen_h + shadow), fill=INK)
    d.rectangle((x - border, top - border, x + screen_w + border - 1, top + screen_h + border - 1), fill=INK)
    return img


def screenshot(src: Image.Image, size: tuple[int, int], band, headline: str) -> Image.Image:
    img = portrait_background(size, band, headline, src.size)
    _, x, top, screen_w, screen_h = phone_layout(size, src.size)
    img.paste(src.resize((screen_w, screen_h), Image.LANCZOS), (x, top))
    return img


def hero(src: Image.Image, size: tuple[int, int], band, headline: str, badge: str) -> Image.Image:
    """First image: shorter band, the HERO_CROP part of the game screen as large as it fits, and an ink BADGE strip."""
    w, h = size
    u = w / 1080
    img = Image.new("RGB", size, CREAM)
    d = ImageDraw.Draw(img)
    band_h = int(h * 0.19)
    badge_h = int(h * 0.065)
    crop = src.crop((0, int(src.height * HERO_CROP[0]), src.width, int(src.height * HERO_CROP[1])))
    gap = int(44 * u)
    avail_h = h - band_h - badge_h - 2 * gap
    screen_w = min(int(w * 0.92), int(avail_h * crop.width / crop.height))
    screen_h = int(screen_w * crop.height / crop.width)
    x = (w - screen_w) // 2
    top = band_h + gap + (avail_h - screen_h) // 2
    r = int(190 * u)
    aa_ellipse(img, (w - r, top + int(80 * u), w + r, top + int(80 * u) + 2 * r), YELLOW)
    d.rectangle((-int(60 * u), top + screen_h - int(420 * u), int(130 * u), top + screen_h - int(200 * u)), fill=BLUE)
    headline_band(img, (0, 0, w, band_h), band, headline, u)
    d.rectangle((0, band_h, w, band_h + int(8 * u)), fill=INK)
    border = max(4, int(8 * u))
    shadow = int(18 * u)
    d.rectangle((x + shadow, top + shadow, x + screen_w + shadow, top + screen_h + shadow), fill=INK)
    d.rectangle((x - border, top - border, x + screen_w + border - 1, top + screen_h + border - 1), fill=INK)
    img.paste(crop.resize((screen_w, screen_h), Image.LANCZOS), (x, top))
    d.rectangle((0, h - badge_h, w, h), fill=INK)
    f = fit_text(d, badge, w - int(120 * u), int(badge_h * 0.46), int(64 * u))
    tb = d.textbbox((0, 0), badge, font=f)
    d.text(((w - (tb[2] - tb[0])) / 2 - tb[0], h - badge_h + (badge_h - (tb[3] - tb[1])) / 2 - tb[1]), badge,
           font=f, fill=YELLOW)
    return img


def logo_tiles(img: Image.Image, x0: int, y0: int, tile: int, gap: int) -> None:
    """Wordmark L E X I (13-logo-and-icon): square, circle, leaf, ink block."""
    d = ImageDraw.Draw(img)
    border = max(3, tile // 24)
    shapes = [("sq", RED, WHITE, "L"), ("ci", YELLOW, INK, "E"), ("lf", BLUE, WHITE, "X"), ("bk", INK, CREAM, "I")]
    letter_font = font("ExtraBold", int(tile * 0.69))
    for i, (shape, fill, fg, ch) in enumerate(shapes):
        x = x0 + i * (tile + gap)
        box = (x, y0, x + tile - 1, y0 + tile - 1)
        if shape == "ci":
            d.ellipse(box, fill=fill, outline=INK, width=border)
        elif shape == "lf":
            big = tile * 4
            mask = Image.new("L", (big, big), 0)
            ImageDraw.Draw(mask).rounded_rectangle((0, 0, big - 1, big - 1), radius=big // 2, fill=255,
                                                   corners=(True, False, True, False))
            img.paste(INK, (x, y0), mask.resize((tile, tile), Image.LANCZOS))
            inner = tile - 2 * border
            img.paste(fill, (x + border, y0 + border), mask.resize((inner, inner), Image.LANCZOS))
        elif shape == "bk":
            d.rectangle(box, fill=fill)
        else:
            d.rectangle(box, fill=fill, outline=INK, width=border)
        tb = d.textbbox((0, 0), ch, font=letter_font)
        d.text((x + (tile - (tb[2] - tb[0])) / 2 - tb[0], y0 + (tile - (tb[3] - tb[1])) / 2 - tb[1]), ch,
               font=letter_font, fill=fg)


def feature_graphic(lang: str, s: int = 2) -> Image.Image:
    """Drawn at s x 1024 x 500 and downsampled with Lanczos, so text and shapes are anti-aliased."""
    w, h = 1024 * s, 500 * s
    img = Image.new("RGB", (w, h), CREAM)
    d = ImageDraw.Draw(img)
    # Left part echoes the app icon: red field with the yellow "L" disc on the seam.
    d.rectangle((0, 0, 300 * s - 1, h), fill=RED)
    img.paste(app_icon(260 * s), (170 * s, 120 * s))
    logo_tiles(img, 490 * s, 92 * s, 96 * s, 12 * s)
    title, sub = FEATURE[lang]
    d.text((490 * s, 236 * s), title.upper(), font=fit_text(d, title.upper(), w - 530 * s, 50 * s, 34 * s), fill=INK)
    sub_font = fit_text(d, sub, w - 530 * s, 120 * s, 30 * s)
    d.multiline_text((490 * s, 296 * s), wrap(d, sub, sub_font, w - 530 * s), font=sub_font, fill=INK, spacing=8 * s)
    d.rectangle((490 * s, 420 * s, 610 * s, 432 * s), fill=INK)
    return img.resize((1024, 500), Image.LANCZOS)


def wrap(d: ImageDraw.ImageDraw, text: str, f: ImageFont.FreeTypeFont, max_w: int) -> str:
    lines, cur = [], ""
    for word in text.split():
        trial = f"{cur} {word}".strip()
        if d.textlength(trial, font=f) <= max_w:
            cur = trial
        else:
            lines.append(cur)
            cur = word
    return "\n".join([*lines, cur])


def save(img: Image.Image, path: Path) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    img = img.convert("RGB")  # stores reject alpha on screenshots and the feature graphic
    img.save(path, optimize=True)
    print(path.relative_to(ROOT), img.size)


def main() -> None:
    ap = argparse.ArgumentParser(description="Generate store images into docs/store/graphics")
    ap.add_argument("--screens-dir", type=Path, help="folder with fresher Roborazzi PNGs (same file names)")
    ap.add_argument("--out", type=Path, default=OUT, help="output folder (default docs/store/graphics)")
    args = ap.parse_args()
    out = args.out.resolve()

    save(app_icon(512), out / "play" / "icon-512.png")
    save(icon_wheel(512), out / "play" / "icon-test-wheel-512.png")  # store listing experiment only, not the app icon
    save(app_icon(1024), out / "appstore" / "app-icon-1024.png")
    # The iOS app icon is the same art, so iOS and Android show the same icon in the current palette (default run only).
    if out == OUT:
        ios_icon = ROOT / "iosApp" / "iosApp" / "Assets.xcassets" / "AppIcon.appiconset" / "app-icon-1024.png"
        save(app_icon(1024), ios_icon)
    for lang in ("tr", "en"):
        save(feature_graphic(lang), out / "play" / f"feature-graphic-{lang}.png")
        for i, (name, band, headline, *layout) in enumerate(SCREENS[lang], start=1):
            src = source(name, args.screens_dir, lang)
            for folder, size in SIZES.items():
                if layout == ["hero"]:
                    img = hero(src, size, band, headline, BADGE[lang])
                else:
                    img = screenshot(src, size, band, headline)
                save(img, out / folder / f"{lang}-{i:02d}.png")


if __name__ == "__main__":
    main()
