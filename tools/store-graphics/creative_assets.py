#!/usr/bin/env python3
"""App Store product page creative assets (iOS 27 "Header and Search Results"), built from the finished 1.2 hero.

    python3 tools/store-graphics/creative_assets.py --out docs/store/graphics-1.2

Input: <out>/appstore/iphone-6.9/<lang>-01.png (the hero screenshot that build.py writes), so the real game screen
inside it is reused as is (never invented UI). Output: <out>/appstore/creative/<lang>-header-3840x1646.png and
<lang>-search-3840x2560.png.

Specs (developer.apple.com "Creative assets specifications" and "Asset best practices", read 2026-12-17):
  - Header image 3840 x 1646 (21:9), PNG, no alpha; art safe area 1646 x 661 at x 1097, y 493.
  - Search results image 3840 x 2560 (3:2), PNG/JPEG, no alpha; art safe area 2168 x 1030 at x 836, y 765.
  - Everything that must be read stays inside the safe area; outside it only decoration (cropped per device).
  - No price, discounts, URLs or copyright symbols; 4+; localized; the core experience in focus.
"""
from __future__ import annotations

import argparse
from pathlib import Path

from PIL import Image, ImageDraw

from build import BADGE, BLUE, CREAM, INK, RED, ROOT, SCREENS, WHITE, YELLOW, aa_ellipse, fit_text, save

HEADER = (3840, 1646)
HEADER_SAFE = (1097, 493, 1097 + 1646, 493 + 661)
SEARCH = (3840, 2560)
SEARCH_SAFE = (836, 765, 836 + 2168, 765 + 1030)

# The game screen inside the 1320 x 2868 hero (build.hero geometry), and two parts of it in screen coordinates.
HERO_SCREEN = (53, 625, 1267, 2600)
WHEEL = (114, 37, 1099, 1022)
CLUE = (64, 1078, 1176, 1548)
# Points inside the game screen's own background shapes (red top right, blue left), cleared for the wheel close-up.
BACKDROP_SHAPES = ((1187, 315), (27, 935))


def hero_headline(lang: str) -> str:
    return next(headline for _, _, headline, *layout in SCREENS[lang] if layout == ["hero"])


def framed(img: Image.Image, part: Image.Image, x: int, y: int, border: int, shadow: int) -> None:
    """Pastes [part] with the app's ink border and hard offset shadow (16-components card)."""
    d = ImageDraw.Draw(img)
    w, h = part.size
    d.rectangle((x + shadow, y + shadow, x + w + shadow, y + h + shadow), fill=INK)
    d.rectangle((x - border, y - border, x + w + border - 1, y + h + border - 1), fill=INK)
    img.paste(part, (x, y))


def text_block(img: Image.Image, box: tuple[int, int, int, int], headline: str, badge: str, start: int) -> None:
    """Headline (ink) on top, a short ink bar and the badge line under it, vertically centred in [box]."""
    d = ImageDraw.Draw(img)
    x0, y0, x1, y1 = box
    w = x1 - x0
    head_font = fit_text(d, headline, w, int((y1 - y0) * 0.62), start)
    spacing = int(head_font.size * 0.12)
    hb = d.multiline_textbbox((0, 0), headline, font=head_font, spacing=spacing)
    badge_font = fit_text(d, badge, w, int(head_font.size * 0.42), int(head_font.size * 0.42))
    bb = d.textbbox((0, 0), badge, font=badge_font)
    bar_gap = int(head_font.size * 0.35)
    bar_h = max(8, int(head_font.size * 0.09))
    total = (hb[3] - hb[1]) + bar_gap + bar_h + bar_gap + (bb[3] - bb[1])
    y = y0 + (y1 - y0 - total) // 2
    d.multiline_text((x0 - hb[0], y - hb[1]), headline, font=head_font, fill=INK, spacing=spacing)
    y += hb[3] - hb[1] + bar_gap
    d.rectangle((x0, y, x0 + int(w * 0.12), y + bar_h), fill=INK)
    y += bar_h + bar_gap
    d.text((x0 - bb[0], y - bb[1]), badge, font=badge_font, fill=RED)


def decorate(img: Image.Image, safe: tuple[int, int, int, int]) -> None:
    """Brand shapes (13-logo-and-icon: circle, square, leaf colours) outside the safe area only."""
    w, h = img.size
    d = ImageDraw.Draw(img)
    sx0, sy0, sx1, sy1 = safe
    r = int(h * 0.42)
    aa_ellipse(img, (w - r, -int(r * 0.55), w + r, int(r * 1.45)), YELLOW)
    aa_ellipse(img, (-int(r * 0.9), h - int(r * 1.1), int(r * 0.9), h + int(r * 0.7)), BLUE)
    sq = int(h * 0.16)
    d.rectangle((sx0 - int(sq * 1.6), sy0 - int(sq * 1.4), sx0 - int(sq * 0.6), sy0 - int(sq * 0.4)), fill=RED)
    d.rectangle((sx1 + int(sq * 0.5), sy1 + int(sq * 0.3), sx1 + int(sq * 1.1), sy1 + int(sq * 0.9)), fill=INK)


def header(lang: str, screen: Image.Image) -> Image.Image:
    img = Image.new("RGB", HEADER, CREAM)
    decorate(img, HEADER_SAFE)
    x0, y0, x1, y1 = HEADER_SAFE
    side = y1 - y0
    plain = screen.copy()
    for point in BACKDROP_SHAPES:  # a half shape cut by the crop edge reads as a glitch at header size
        ImageDraw.floodfill(plain, point, CREAM, thresh=160)
    wheel = plain.crop(WHEEL).resize((side, side), Image.LANCZOS)
    img.paste(wheel, (x0, y0))
    gap = int(side * 0.1)
    text_block(img, (x0 + side + gap, y0, x1, y1), hero_headline(lang), BADGE[lang].replace("  ", " "), 150)
    return img


def search(lang: str, screen: Image.Image) -> Image.Image:
    img = Image.new("RGB", SEARCH, CREAM)
    decorate(img, SEARCH_SAFE)
    x0, y0, x1, y1 = SEARCH_SAFE
    border, shadow = 10, 22
    inner_h = y1 - y0 - 2 * border - shadow
    board_w = int(inner_h * screen.width / screen.height)
    framed(img, screen.resize((board_w, inner_h), Image.LANCZOS), x0 + border, y0 + border, border, shadow)
    col_x = x0 + board_w + 2 * border + shadow + 90
    col_w = x1 - col_x
    clue = screen.crop(CLUE)
    clue_h = int(col_w * clue.height / clue.width)
    clue_y = y1 - clue_h
    img.paste(clue.resize((col_w, clue_h), Image.LANCZOS), (col_x, clue_y))
    text_block(img, (col_x, y0, x1, clue_y - 60), hero_headline(lang), BADGE[lang].replace("  ", " "), 170)
    return img


def main() -> None:
    ap = argparse.ArgumentParser(description="App Store header and search results assets")
    ap.add_argument("--out", type=Path, default=ROOT / "docs" / "store" / "graphics-1.2")
    args = ap.parse_args()
    out = args.out.resolve()
    for lang in ("tr", "en"):
        hero = Image.open(out / "appstore" / "iphone-6.9" / f"{lang}-01.png").convert("RGB")
        if hero.size != (1320, 2868):
            raise SystemExit(f"unexpected hero size {hero.size}")
        screen = hero.crop(HERO_SCREEN)
        save(header(lang, screen), out / "appstore" / "creative" / f"{lang}-header-3840x1646.png")
        save(search(lang, screen), out / "appstore" / "creative" / f"{lang}-search-3840x2560.png")


if __name__ == "__main__":
    main()
