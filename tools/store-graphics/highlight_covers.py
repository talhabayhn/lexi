#!/usr/bin/env python3
"""Instagram highlight covers: docs/social/highlights/<name>.png (1080 x 1920, artwork in the centre circle that
Instagram crops to). python3 tools/store-graphics/highlight_covers.py"""
from __future__ import annotations

from PIL import Image, ImageDraw

from build import BLUE, CREAM, INK, RED, ROOT, WHITE, YELLOW, font

OUT = ROOT / "docs" / "social" / "highlights"
W, H, R = 1080, 1920, 300  # Instagram shows a circle of about the middle 1080 px width; keep art inside R


def base(fill) -> tuple[Image.Image, ImageDraw.ImageDraw]:
    s = 4
    img = Image.new("RGB", (W, H), CREAM)
    big = Image.new("L", (2 * R * s, 2 * R * s), 0)
    ImageDraw.Draw(big).ellipse((0, 0, 2 * R * s - 1, 2 * R * s - 1), fill=255)
    mask = big.resize((2 * R, 2 * R), Image.LANCZOS)
    img.paste(INK, (W // 2 - R - 8, H // 2 - R - 8), mask.resize((2 * R + 16, 2 * R + 16), Image.LANCZOS))
    img.paste(fill, (W // 2 - R, H // 2 - R), mask)
    return img, ImageDraw.Draw(img)


def download() -> Image.Image:
    img, d = base(RED)
    cx, cy = W // 2, H // 2
    d.rectangle((cx - 34, cy - 150, cx + 34, cy + 20), fill=WHITE)
    d.polygon([(cx - 120, cy + 0), (cx + 120, cy + 0), (cx, cy + 120)], fill=WHITE)
    d.rectangle((cx - 140, cy + 150, cx + 140, cy + 190), fill=WHITE)
    return img


def text_cover(fill, text: str, color) -> Image.Image:
    img, d = base(fill)
    size = 260
    while True:
        f = font("ExtraBold", size)
        b = d.textbbox((0, 0), text, font=f)
        if b[2] - b[0] <= 2 * R * 0.72:
            break
        size -= 10
    d.text((W / 2 - (b[2] - b[0]) / 2 - b[0], H / 2 - (b[3] - b[1]) / 2 - b[1]), text, font=f, fill=color)
    return img


def main() -> None:
    OUT.mkdir(parents=True, exist_ok=True)
    covers = {
        "download": download(),
        "how-to-play": text_cover(BLUE, "?", WHITE),
        "words": text_cover(YELLOW, "A-Z", INK),
    }
    for name, img in covers.items():
        img.save(OUT / f"{name}.png", optimize=True)
        print((OUT / f"{name}.png").relative_to(ROOT))


if __name__ == "__main__":
    main()
