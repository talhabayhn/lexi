#!/usr/bin/env python3
"""Short "Guess the word" videos for Reels, TikTok and Shorts (docs/plans/ORGANIC-GROWTH-tr.md, K2).

    pip install pillow numpy      # + ffmpeg on PATH
    python3 tools/store-graphics/social_video.py                 # videos 1-3, EN and TR
    python3 tools/store-graphics/social_video.py --from 4 --count 30

Each video: five words from A2 up to Native, one per level. The clue and the starting letter show, a timer bar runs
out, then the answer fills in. The same words go to both accounts: the EN video uses the English clue, the TR video
the Turkish clue. Ends on the logo, the store line and "link in bio". 1080 x 1920, 30 fps, about 23 s; text stays out of the
areas the Reels/TikTok buttons and caption cover (top 220 px, bottom 360 px, right 120 px).

Outputs: docs/social/videos/<lang>-guess-<n>.mp4 and docs/social/videos/<lang>-guess-<n>.txt (answers, for the
caption and to check the words before posting).

Also: --promo makes the 1.2 App Store preview into a 1080 x 1920 Reel (docs/social/videos/<lang>-promo.mp4).
"""
from __future__ import annotations

import argparse
import csv
import random
import subprocess
import tempfile
import wave
from pathlib import Path

from PIL import Image, ImageDraw

from build import BLUE, CREAM, INK, RED, ROOT, WHITE, YELLOW, font, logo_tiles, wrap
from video import FPS, RATE, ease_out, mix

OUT = ROOT / "docs" / "social" / "videos"
CONTENT = ROOT / "content"
W, H = 1080, 1920
RED_TEXT = (0xD4, 0x2D, 0x25)  # tokens.md redText: red text on cream
LEVELS = ("A2", "B1", "B2", "C1", "NAT")
THINK_S = 2.8
REVEAL_S = 1.3
OUTRO_S = 3.2
LETTER_S = 0.08

TEXT = {
    "en": {
        "headline": "5 words, A2 to Native.\nHow far can you get?",
        "outro": "How many\ndid you get?",
        "comment": "Write your score in the comments",
        "store": "Free · No ads · Works offline",
        "stores": "App Store & Google Play",
        "link": "Link in bio",
    },
    "tr": {
        "headline": "5 kelime, A2'den ana dile.\nNereye kadar gidebilirsin?",
        "outro": "Kaç tanesini\nbildin?",
        "comment": "Skorunu yorumlara yaz",
        "store": "Ücretsiz · Reklamsız · İnternetsiz",
        "stores": "App Store ve Google Play",
        "link": "Link profilde",
    },
}


def load_cards() -> dict[str, list[dict]]:
    blocked = {ln.strip().lower() for ln in (CONTENT / "blocklist.txt").read_text().splitlines()
               if ln.strip() and not ln.startswith(("#", "["))}
    en: dict[str, str] = {}
    for f in (CONTENT / "clues" / "en").glob("*/*.csv"):
        for r in csv.DictReader(f.open(encoding="utf-8")):
            en[r["id"]] = r["clue"].strip()
    by_level: dict[str, list[dict]] = {lv: [] for lv in LEVELS}
    for lv in LEVELS:
        for f in sorted((CONTENT / "cards" / lv).glob("*.csv")):
            for r in csv.DictReader(f.open(encoding="utf-8")):
                ans = r["answer"].strip().upper()
                clue_en = en.get(r["id"], "")
                if (r["rule"] == "STARTS" and 4 <= len(ans) <= 9 and ans.isalpha() and clue_en
                        and ans.lower() not in blocked and ans.lower() not in clue_en.lower()
                        and len(clue_en) <= 70 and len(r["clue_tr"]) <= 70):
                    by_level[lv].append({"id": r["id"], "answer": ans, "en": clue_en, "tr": r["clue_tr"].strip(),
                                         "level": lv})
    return by_level


def pick(by_level: dict[str, list[dict]], n: int) -> list[dict]:
    rng = random.Random(f"lexi-guess-{n}")
    words, letters = [], set()
    for lv in LEVELS:
        pool = [c for c in by_level[lv] if c["answer"][0] not in letters]
        card = rng.choice(pool)
        letters.add(card["answer"][0])
        words.append(card)
    return words


def centered(d: ImageDraw.ImageDraw, y: int, text: str, f, fill, spacing: int = 0) -> int:
    tb = d.multiline_textbbox((0, 0), text, font=f, spacing=spacing, align="center")
    d.multiline_text(((W - (tb[2] - tb[0])) / 2 - tb[0], y - tb[1]), text, font=f, fill=fill, spacing=spacing,
                     align="center")
    return y + tb[3] - tb[1]


def card_box(d: ImageDraw.ImageDraw, box, fill, shadow: int = 10, width: int = 5) -> None:
    x0, y0, x1, y1 = box
    d.rectangle((x0 + shadow, y0 + shadow, x1 + shadow, y1 + shadow), fill=INK)
    d.rectangle(box, fill=fill, outline=INK, width=width)


def clue_font(d: ImageDraw.ImageDraw, text: str, max_w: int, max_h: int):
    for size in range(68, 36, -2):
        f = font("ExtraBold", size)
        body = wrap(d, text, f, max_w)
        tb = d.multiline_textbbox((0, 0), body, font=f, spacing=int(size * 0.15))
        if tb[3] - tb[1] <= max_h:
            return f, body
    return f, body


def frame(lang: str, words: list[dict], index: int, t_think: float, shown: int, solved: bool) -> Image.Image:
    """One question: index = word 0-4, t_think = 0..1 of the timer used, shown = answer letters visible."""
    img = Image.new("RGB", (W, H), CREAM)
    d = ImageDraw.Draw(img)
    text = TEXT[lang]
    centered(d, 250, text["headline"], font("ExtraBold", 60), INK, spacing=10)

    # Level row: done = blue circle, current = ink square, todo = cream square (tokens.md states).
    pill, gap = 150, 18
    x = (W - 5 * pill - 4 * gap) // 2
    pf = font("ExtraBold", 40)
    for i, lv in enumerate(LEVELS):
        box = (x, 440, x + pill, 520)
        done = i < index or (i == index and solved)
        if done:
            d.rounded_rectangle(box, radius=40, fill=BLUE, outline=INK, width=4)
            fg = WHITE
        elif i == index:
            d.rectangle(box, fill=INK)
            fg = CREAM
        else:
            d.rectangle(box, fill=CREAM, outline=INK, width=4)
            fg = INK
        tb = d.textbbox((0, 0), lv, font=pf)
        d.text((x + (pill - (tb[2] - tb[0])) / 2 - tb[0], 480 - (tb[3] - tb[1]) / 2 - tb[1]), lv, font=pf, fill=fg)
        x += pill + gap

    word = words[index]
    ans = word["answer"]
    # Starting letter: the wheel's current letter, a black square.
    tile = 190
    tx = (W - tile) // 2
    d.rectangle((tx, 590, tx + tile, 590 + tile), fill=INK)
    lf = font("ExtraBold", 140)
    tb = d.textbbox((0, 0), ans[0], font=lf)
    d.text((tx + (tile - (tb[2] - tb[0])) / 2 - tb[0], 590 + (tile - (tb[3] - tb[1])) / 2 - tb[1]), ans[0], font=lf,
           fill=CREAM)

    # Clue card.
    box = (90, 850, 990 - 10, 1230)
    card_box(d, box, WHITE)
    f, body = clue_font(d, word[lang], box[2] - box[0] - 100, box[3] - box[1] - 80)
    spacing = int(f.size * 0.15)
    tb = d.multiline_textbbox((0, 0), body, font=f, spacing=spacing, align="center")
    d.multiline_text(((box[0] + box[2] - (tb[2] - tb[0])) / 2 - tb[0], (box[1] + box[3] - (tb[3] - tb[1])) / 2 - tb[1]),
                     body, font=f, fill=INK, spacing=spacing, align="center")

    # Answer slots: first letter given, the rest fill in on reveal; all blue once solved.
    n = len(ans)
    sgap = 12
    size = min(100, (880 - sgap * (n - 1)) // n)
    sx = (W - n * size - (n - 1) * sgap) // 2
    af = font("ExtraBold", int(size * 0.62))
    for i, ch in enumerate(ans):
        box = (sx, 1300, sx + size, 1300 + size)
        visible = i == 0 or i < shown
        if solved:
            d.rectangle(box, fill=BLUE, outline=INK, width=4)
        else:
            d.rectangle(box, fill=WHITE, outline=RED if i == max(1, shown) and t_think < 1 else INK, width=4)
        if visible:
            tb = d.textbbox((0, 0), ch, font=af)
            d.text((sx + (size - (tb[2] - tb[0])) / 2 - tb[0], 1300 + (size - (tb[3] - tb[1])) / 2 - tb[1]), ch,
                   font=af, fill=WHITE if solved else INK)
        sx += size + sgap

    # Timer bar (yellow, runs out).
    bar = (140, 1470, 940, 1510)
    d.rectangle(bar, fill=WHITE, outline=INK, width=4)
    fill_w = int((bar[2] - bar[0] - 8) * (1 - t_think))
    if fill_w > 0:
        d.rectangle((bar[0] + 4, bar[1] + 4, bar[0] + 4 + fill_w, bar[3] - 4), fill=YELLOW)
    return img


def outro(lang: str, t: float) -> Image.Image:
    img = Image.new("RGB", (W, H), CREAM)
    d = ImageDraw.Draw(img)
    text = TEXT[lang]
    k = ease_out(min(1.0, t / 0.35))
    band_h = int(560 * k)
    d.rectangle((0, 230, W, 230 + band_h), fill=RED)
    if k >= 1:
        centered(d, 330, text["outro"], font("ExtraBold", 110), WHITE, spacing=14)
    if t > 0.5:
        centered(d, 860, text["comment"], font("Bold", 50), INK)
        tile, gap = 150, 22
        logo_tiles(img, (W - 4 * tile - 3 * gap) // 2, 1010, tile, gap)
        centered(d, 1240, text["store"], font("ExtraBold", 52), INK)
        centered(d, 1320, text["stores"], font("Medium", 46), INK)
        centered(d, 1410, text["link"], font("ExtraBold", 64), RED_TEXT)
    return img


def timeline(lang: str, words: list[dict]):
    """Yields (frame, sounds starting on it)."""
    t0 = 0.0
    step = 1 / FPS
    for index, word in enumerate(words):
        n = len(word["answer"])
        think = int(THINK_S * FPS)
        for f in range(think):
            sounds = [(t0 + f * step, "timer_tick")] if f % FPS == 0 else []
            yield frame(lang, words, index, f / think, 1, False), sounds
        t0 += think * step
        reveal = int(REVEAL_S * FPS)
        fill_frames = (n - 1) * LETTER_S * FPS
        for f in range(reveal):
            shown = min(n, 1 + int(f / (LETTER_S * FPS)) + 1) if f < fill_frames else n
            sounds = []
            if f < fill_frames and f % round(LETTER_S * FPS) == 0:
                sounds.append((t0 + f * step, "place"))
            solved = f >= fill_frames + 3
            if solved and f == int(fill_frames) + 3:
                sounds.append((t0 + f * step, "correct"))
            yield frame(lang, words, index, 1.0, shown, solved), sounds
        t0 += reveal * step
    for f in range(int(OUTRO_S * FPS)):
        yield outro(lang, f / FPS), ([(t0, "win")] if f == 0 else [])


def render(lang: str, n: int, words: list[dict], tmp: Path) -> None:
    OUT.mkdir(parents=True, exist_ok=True)
    out = OUT / f"{lang}-guess-{n}.mp4"
    video = tmp / f"{out.stem}.h264.mp4"
    ff = subprocess.Popen(
        ["ffmpeg", "-y", "-loglevel", "error", "-f", "rawvideo", "-pix_fmt", "rgb24", "-s", f"{W}x{H}", "-r", str(FPS),
         "-i", "-", "-c:v", "libx264", "-profile:v", "high", "-pix_fmt", "yuv420p", "-crf", "20", "-preset", "medium",
         str(video)],
        stdin=subprocess.PIPE,
    )
    events, count = [], 0
    for image, sounds in timeline(lang, words):
        events += sounds
        ff.stdin.write(image.tobytes())
        count += 1
    ff.stdin.close()
    if ff.wait() != 0:
        raise SystemExit("ffmpeg failed")
    seconds = count / FPS
    audio = tmp / f"{out.stem}.wav"
    with wave.open(str(audio), "wb") as w:
        w.setnchannels(2)
        w.setsampwidth(2)
        w.setframerate(RATE)
        w.writeframes(mix(events, seconds).tobytes())
    subprocess.run(
        ["ffmpeg", "-y", "-loglevel", "error", "-i", str(video), "-i", str(audio), "-c:v", "copy", "-c:a", "aac",
         "-b:a", "192k", "-shortest", "-movflags", "+faststart", str(out)],
        check=True,
    )
    lines = [f"{w['level']}: {w['answer']}  ({w[lang]})" for w in words]
    out.with_suffix(".txt").write_text("\n".join(lines) + "\n", encoding="utf-8")
    print(out.relative_to(ROOT), f"{seconds:.1f}s", " ".join(w["answer"] for w in words))


def promo(lang: str) -> None:
    """The App Store preview (886 x 1920) centred on cream at 1080 x 1920 for Reels/TikTok."""
    src = ROOT / "docs" / "store" / "graphics-1.2" / "appstore" / "preview" / f"{lang}-886x1920.mp4"
    out = OUT / f"{lang}-promo.mp4"
    OUT.mkdir(parents=True, exist_ok=True)
    subprocess.run(
        ["ffmpeg", "-y", "-loglevel", "error", "-i", str(src), "-vf", "pad=1080:1920:97:0:0xF7F4EE",
         "-c:v", "libx264", "-profile:v", "high", "-pix_fmt", "yuv420p", "-crf", "18", "-c:a", "copy",
         "-movflags", "+faststart", str(out)],
        check=True,
    )
    print(out.relative_to(ROOT))


def main() -> None:
    p = argparse.ArgumentParser()
    p.add_argument("--from", dest="start", type=int, default=1)
    p.add_argument("--count", type=int, default=3)
    p.add_argument("--lang", choices=("en", "tr", "both"), default="both")
    p.add_argument("--promo", action="store_true")
    a = p.parse_args()
    langs = ("en", "tr") if a.lang == "both" else (a.lang,)
    if a.promo:
        for lang in langs:
            promo(lang)
        return
    by_level = load_cards()
    with tempfile.TemporaryDirectory() as tmp:
        for n in range(a.start, a.start + a.count):
            words = pick(by_level, n)
            for lang in langs:
                render(lang, n, words, Path(tmp))


if __name__ == "__main__":
    main()
