#!/usr/bin/env python3
"""Pinned intro posts for the Instagram accounts (3 per language, 1080 x 1440, the 3:4 profile grid).

    python3 tools/store-graphics/social_posts.py --out docs/store/graphics-1.2

Input: <out>/appstore/iphone-6.9/<lang>-01.png (the finished hero), so only real game UI is shown.
Output: docs/social/posts/<lang>-pin-1..3.png. Captions: docs/social/pinned-posts.md.
--ratio 4x5 makes 1080 x 1350 copies (<lang>-pin-<n>-4x5.png) for accounts whose iPhone feed still crops 3:4
posts to 4:5; the 3:4 grid then trims only the side margins.
"""
from __future__ import annotations

import argparse
from pathlib import Path

from PIL import Image, ImageDraw

from build import (BADGE, BLUE, CREAM, INK, RED, ROOT, WHITE, YELLOW, aa_ellipse, fit_text, font, headline_band,
                   logo_tiles, save)
from creative_assets import BACKDROP_SHAPES, CLUE, HERO_SCREEN, WHEEL, framed, hero_headline

SIZE = (1080, 1440)
BAND_H = 330
STRIP_H = 100

TEXT = {
    "en": {
        "how": "26 letters.\nOne clock.",
        "steps": ["Read a short clue", "Type the word for the letter", "Clear A to Z before time runs out"],
        "why": "Nearly 5,000 words\nfrom A1 to native",
        "points": ["Daily Wheel: the same puzzle for everyone", "Words you miss come back for review",
                   "No ads. No account. Works offline."],
        "find": "Lexi: English Vocabulary Game\nApp Store and Google Play",
    },
    "tr": {
        "how": "26 harf.\nTek süre.",
        "steps": ["Türkçe ipucunu oku", "O harfin İngilizce kelimesini yaz", "Süre bitmeden çarkı bitir"],
        "why": "5.000'e yakın kelime,\nA1'den ana dile",
        "points": ["LGS kelimeleri, ünite ünite", "Bilemediğin kelimeler defterine eklenir",
                   "Reklam yok. Üyelik yok. İnternet gerekmez."],
        "find": "Lexi: İngilizce Kelime Oyunu\nApp Store ve Google Play",
    },
}


def badge_strip(img: Image.Image, lang: str) -> None:
    w, h = img.size
    d = ImageDraw.Draw(img)
    d.rectangle((0, h - STRIP_H, w, h), fill=INK)
    text = BADGE[lang]
    f = fit_text(d, text, w - 120, int(STRIP_H * 0.42), 44)
    tb = d.textbbox((0, 0), text, font=f)
    d.text(((w - (tb[2] - tb[0])) / 2 - tb[0], h - STRIP_H + (STRIP_H - (tb[3] - tb[1])) / 2 - tb[1]), text, font=f,
           fill=YELLOW)


def base(lang: str, band, headline: str, circle: bool = True) -> Image.Image:
    img = Image.new("RGB", SIZE, CREAM)
    w, h = SIZE
    if circle:
        aa_ellipse(img, (w - 150, 520, w + 150, 820), YELLOW)
    ImageDraw.Draw(img).rectangle((-40, h - STRIP_H - 330, 70, h - STRIP_H - 190), fill=BLUE)
    headline_band(img, (0, 0, w, BAND_H), band, headline, 1.0)
    ImageDraw.Draw(img).rectangle((0, BAND_H, w, BAND_H + 8), fill=INK)
    badge_strip(img, lang)
    return img


def plain_screen(screen: Image.Image) -> Image.Image:
    plain = screen.copy()
    for point in BACKDROP_SHAPES:
        ImageDraw.floodfill(plain, point, CREAM, thresh=160)
    return plain


def post_board(lang: str, screen: Image.Image) -> Image.Image:
    """1: the headline and the real board (wheel, clue, answer)."""
    img = base(lang, RED, hero_headline(lang))
    board = screen.crop((0, 0, screen.width, CLUE[3]))
    top, bottom = BAND_H + 8 + 56, SIZE[1] - STRIP_H - 64
    bh = bottom - top
    bw = int(bh * board.width / board.height)
    framed(img, board.resize((bw, bh), Image.LANCZOS), (SIZE[0] - bw) // 2, top, 8, 18)
    return img


def numbered(img: Image.Image, x: int, y: int, size: int, n: int, fill) -> None:
    aa_ellipse(img, (x, y, x + size, y + size), fill)
    d = ImageDraw.Draw(img)
    f = font("ExtraBold", int(size * 0.6))
    tb = d.textbbox((0, 0), str(n), font=f)
    d.text((x + (size - (tb[2] - tb[0])) / 2 - tb[0], y + (size - (tb[3] - tb[1])) / 2 - tb[1]), str(n), font=f,
           fill=WHITE)


def post_how(lang: str, screen: Image.Image) -> Image.Image:
    """2: the wheel close-up and three numbered steps."""
    t = TEXT[lang]
    img = base(lang, BLUE, t["how"])
    side = 560 - (1440 - SIZE[1])  # 470 on 4:5 so the steps clear the strip
    wheel = plain_screen(screen).crop(WHEEL).resize((side, side), Image.LANCZOS)
    img.paste(wheel, ((SIZE[0] - side) // 2, BAND_H + 50))
    d = ImageDraw.Draw(img)
    f = font("Bold", 50)
    y = BAND_H + 50 + side + 50
    for i, (step, fill) in enumerate(zip(t["steps"], (RED, BLUE, YELLOW)), start=1):
        numbered(img, 110, y, 72, i, fill)
        tb = d.textbbox((0, 0), step, font=f)
        d.text((210 - tb[0], y + (72 - (tb[3] - tb[1])) / 2 - tb[1]), step, font=f, fill=INK)
        y += 108
    return img


def post_why(lang: str) -> Image.Image:
    """3: what is inside, and how to find it in the stores (no store badges, no links in the image)."""
    t = TEXT[lang]
    img = base(lang, YELLOW, t["why"], circle=False)
    d = ImageDraw.Draw(img)
    size = 46
    while any(d.textlength(p, font=font("SemiBold", size)) > SIZE[0] - 180 - 90 for p in t["points"]):
        size -= 2
    f = font("SemiBold", size)
    y = BAND_H + 110
    for point, fill in zip(t["points"], (RED, BLUE, INK)):
        d.rectangle((110, y + 8, 146, y + 44), fill=fill)
        tb = d.textbbox((0, 0), point, font=f)
        d.text((180 - tb[0], y + 26 - (tb[3] - tb[1]) / 2 - tb[1]), point, font=f, fill=INK)
        y += 110
    tile, gap = 150, 22
    logo_tiles(img, (SIZE[0] - (4 * tile + 3 * gap)) // 2, y + 70, tile, gap)
    ff = fit_text(d, t["find"], SIZE[0] - 220, 160, 56)
    spacing = int(ff.size * 0.2)
    tb = d.multiline_textbbox((0, 0), t["find"], font=ff, spacing=spacing, align="center")
    d.multiline_text(((SIZE[0] - (tb[2] - tb[0])) / 2 - tb[0], y + 70 + tile + 70 - tb[1]), t["find"], font=ff,
                     fill=INK, spacing=spacing, align="center")
    return img


def main() -> None:
    ap = argparse.ArgumentParser(description="Instagram pinned intro posts")
    ap.add_argument("--out", type=Path, default=ROOT / "docs" / "store" / "graphics-1.2")
    ap.add_argument("--ratio", choices=("3x4", "4x5"), default="3x4")
    args = ap.parse_args()
    global SIZE
    suffix = ""
    if args.ratio == "4x5":
        SIZE = (1080, 1350)
        suffix = "-4x5"
    dest = ROOT / "docs" / "social" / "posts"
    for lang in ("en", "tr"):
        hero = Image.open(args.out.resolve() / "appstore" / "iphone-6.9" / f"{lang}-01.png").convert("RGB")
        screen = hero.crop(HERO_SCREEN)
        save(post_board(lang, screen), dest / f"{lang}-pin-1{suffix}.png")
        save(post_how(lang, screen), dest / f"{lang}-pin-2{suffix}.png")
        save(post_why(lang), dest / f"{lang}-pin-3{suffix}.png")


if __name__ == "__main__":
    main()
