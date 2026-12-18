"""Rendering engine for the social reels (social_reels.py holds the scripts).

Footage comes from the SocialFootageCapture tests (real app screens at 3x, 1170 x 2532): clips (`<lang>/<clip>/`
frames.mp4 + frames.txt "index durationMs" + marks.txt "ms label" + sounds.txt "ms sound") and stills
(`<lang>/<Name>.png`). A reel is a list of Scenes; each shows one source on a Bauhaus "device" card with a camera
(scale + focus point, eased between keyframes), a caption sticker, callouts (rings and taps) and sounds. Scenes are
joined by a brand-shape wipe; the reel ends on an animated logo card. Video: 1080 x 1920, 30 fps, H.264 + AAC.
"""

from __future__ import annotations

import math
import subprocess
import tempfile
import wave
from dataclasses import dataclass, field
from functools import lru_cache
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw

from build import BLUE, CREAM, INK, RED, WHITE, YELLOW, font, logo_tiles
from music import BEAT, RATE, bed
from video import load_wav

W, H = 1080, 1920
FPS = 30
SCREEN_W, SCREEN_H = 1170, 2532
RED_TEXT = (0xD4, 0x2D, 0x25)
COLORS = {"red": RED, "blue": BLUE, "yellow": YELLOW, "ink": INK, "white": WHITE, "cream": CREAM}
DEFAULT_CAM = (0.58, SCREEN_W / 2, SCREEN_H / 2, 1176)  # scale, focus x, focus y (screen px), focus y on canvas


def ease(t: float) -> float:
    """`mechanical`-like ease in-out."""
    t = min(1.0, max(0.0, t))
    return t * t * (3 - 2 * t)


def back_out(t: float, overshoot: float = 1.7) -> float:
    t = min(1.0, max(0.0, t)) - 1
    return t * t * ((overshoot + 1) * t + overshoot) + 1


# --- Sources -------------------------------------------------------------------------------------------------------


class Still:
    def __init__(self, path: Path):
        self.image = Image.open(path).convert("RGB")
        self.duration = 10**9
        self.marks: dict[str, int] = {}
        self.sounds: list[tuple[int, str]] = []

    def frame(self, ms: float) -> Image.Image:
        return self.image


class Clip:
    def __init__(self, folder: Path):
        rows = [ln.split() for ln in (folder / "frames.txt").read_text().splitlines() if ln.strip()]
        self.starts, t = [], 0
        for _, ms in rows:
            self.starts.append(t)
            t += int(ms)
        self.duration = t
        self.marks = {}
        for ln in (folder / "marks.txt").read_text().splitlines():
            if ln.strip():
                ms, label = ln.split()
                self.marks[label] = int(ms)
        self.sounds = [
            (int(a), b)
            for a, b in (ln.split() for ln in (folder / "sounds.txt").read_text().splitlines() if ln.strip())
        ]
        # Decoded to a temp file and memory-mapped: a clip is ~1-4 GB raw, too much to keep in RAM per reel.
        self._raw = tempfile.NamedTemporaryFile(suffix=".rgb")
        subprocess.run(
            [
                "ffmpeg",
                "-v",
                "error",
                "-y",
                "-i",
                str(folder / "frames.mp4"),
                "-f",
                "rawvideo",
                "-pix_fmt",
                "rgb24",
                self._raw.name,
            ],
            check=True,
        )
        size = SCREEN_W * SCREEN_H * 3
        n = Path(self._raw.name).stat().st_size // size
        self.frames = np.memmap(self._raw.name, np.uint8, "r", shape=(n, SCREEN_H, SCREEN_W, 3))

    def frame(self, ms: float) -> Image.Image:
        """The frame on screen at [ms] (the capture's own clock; frame N shows from starts[N-1] + its step)."""
        i = int(np.searchsorted(self.starts, ms, side="right")) - 1
        return Image.fromarray(self.frames[max(0, min(i, len(self.frames) - 1))])


class Footage:
    def __init__(self, root: Path, lang: str):
        self.root = root / lang
        self.cache: dict[str, Clip | Still] = {}

    def get(self, name: str) -> Clip | Still:
        if name not in self.cache:
            folder = self.root / name
            self.cache[name] = Clip(folder) if folder.is_dir() else Still(self.root / f"{name}.png")
        return self.cache[name]


# --- Script model --------------------------------------------------------------------------------------------------


@dataclass
class Cam:
    at: int  # ms from scene start
    scale: float = DEFAULT_CAM[0]
    fx: float = DEFAULT_CAM[1]
    fy: float = DEFAULT_CAM[2]
    ay: float = DEFAULT_CAM[3]
    ax: float = W / 2


@dataclass
class Caption:
    at: int
    text: str
    color: str = "ink"
    small: str | None = None  # second, smaller line


@dataclass
class Ring:
    at: int
    until: int
    box: tuple[int, int, int, int]  # screen px
    label: str | None = None
    color: str = "yellow"
    side: str = "auto"  # where the label goes: above, below, or auto (above unless that hits the caption)


@dataclass
class Tap:
    at: int
    x: int
    y: int


@dataclass
class Countdown:
    at: int
    seconds: int = 3


@dataclass
class Scene:
    source: str
    duration: int
    start: int = 0  # ms into the source
    cams: list[Cam] = field(default_factory=lambda: [Cam(0)])
    captions: list[Caption] = field(default_factory=list)
    rings: list[Ring] = field(default_factory=list)
    taps: list[Tap] = field(default_factory=list)
    countdowns: list[Countdown] = field(default_factory=list)
    sounds: list[tuple[int, str]] = field(default_factory=list)
    source_sounds: bool = True
    wipe: str = "yellow"  # brand colour of the wipe into this scene
    holds: list[tuple[int, int]] = field(default_factory=list)  # (scene ms, hold ms): the source pauses there

    def source_ms(self, t: int) -> int:
        s = t
        for at, ms in self.holds:
            if t > at:
                s -= min(ms, t - at)
        return self.start + s

    def scene_ms(self, source: int) -> int:
        """Inverse of source_ms for sound events (a sound at a hold point plays when the hold starts)."""
        t = source - self.start
        for at, ms in sorted(self.holds):
            if at < t:
                t += ms
        return t


@dataclass
class EndCard:
    title: str
    lines: list[str]
    cta: str
    duration: int = 3200


# --- Drawing -------------------------------------------------------------------------------------------------------


def camera(cams: list[Cam], t: int) -> Cam:
    if t <= cams[0].at:
        return cams[0]
    for a, b in zip(cams, cams[1:]):
        if a.at <= t < b.at:
            k = ease((t - a.at) / max(1, b.at - a.at))
            lerp = lambda p, q: p + (q - p) * k  # noqa: E731
            return Cam(
                t, lerp(a.scale, b.scale), lerp(a.fx, b.fx), lerp(a.fy, b.fy), lerp(a.ay, b.ay), lerp(a.ax, b.ax)
            )
    return cams[-1]


@lru_cache(maxsize=8)
def rounded_mask(w: int, h: int, radius: int) -> Image.Image:
    big = Image.new("L", (w * 2, h * 2), 0)
    ImageDraw.Draw(big).rounded_rectangle((0, 0, w * 2 - 1, h * 2 - 1), radius=radius * 2, fill=255)
    return big.resize((w, h), Image.LANCZOS)


def device(canvas: Image.Image, screen: Image.Image, cam: Cam) -> tuple[float, float, float]:
    """Draws the screen on a rounded ink card with a hard shadow; returns (scale, x, y) of the screen origin."""
    s = cam.scale
    w, h = int(screen.width * s), int(screen.height * s)
    x, y = cam.ax - cam.fx * s, cam.ay - cam.fy * s
    border = max(4, int(14 * s))
    radius = int(96 * s) if screen.size == (SCREEN_W, SCREEN_H) else int(30 * s)
    d = ImageDraw.Draw(canvas)
    shadow = int(26 * s)
    d.rounded_rectangle(
        (x - border + shadow, y - border + shadow, x + w + border + shadow, y + h + border + shadow),
        radius=radius + border,
        fill=INK,
    )
    d.rounded_rectangle((x - border, y - border, x + w + border, y + h + border), radius=radius + border, fill=INK)
    canvas.paste(screen.resize((w, h), Image.LANCZOS), (int(round(x)), int(round(y))), rounded_mask(w, h, radius))
    return s, x, y


@lru_cache(maxsize=64)
def caption_sticker(text: str, color: str, small: str | None) -> Image.Image:
    fill = COLORS[color]
    fg = INK if fill in (YELLOW, WHITE, CREAM) else WHITE
    big = font("ExtraBold", 74)
    lines = text.split("\n")
    tmp = ImageDraw.Draw(Image.new("RGB", (10, 10)))
    widths = [tmp.textlength(ln, font=big) for ln in lines]
    sf = font("Bold", 42)
    sw = tmp.textlength(small, font=sf) if small else 0
    pad_x, pad_y, gap = 44, 30, 10
    tw = int(max(widths + [sw])) + 2 * pad_x
    line_h = 82
    th = pad_y * 2 + line_h * len(lines) + (56 if small else 0)
    shadow = 12
    img = Image.new("RGBA", (tw + shadow + 8, th + shadow + 8), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.rectangle((shadow, shadow, tw + shadow, th + shadow), fill=INK)
    d.rectangle((0, 0, tw, th), fill=fill, outline=INK, width=6)
    y = pad_y - 4
    for ln, lw in zip(lines, widths):
        d.text(((tw - lw) / 2, y), ln, font=big, fill=fg)
        y += line_h
    if small:
        d.text(((tw - sw) / 2, y + gap - 6), small, font=sf, fill=fg)
    return img


def paste_center(canvas: Image.Image, img: Image.Image, cx: float, cy: float, scale: float = 1.0, angle: float = 0):
    if scale <= 0.01:
        return
    if scale != 1.0:
        img = img.resize((max(1, int(img.width * scale)), max(1, int(img.height * scale))), Image.BICUBIC)
    if angle:
        img = img.rotate(angle, resample=Image.BICUBIC, expand=True)
    canvas.paste(img, (int(cx - img.width / 2), int(cy - img.height / 2)), img)


def draw_caption(canvas: Image.Image, captions: list[Caption], t: int) -> None:
    current = [c for c in captions if c.at <= t]
    if not current:
        return
    c = current[-1]
    k = (t - c.at) / 300
    img = caption_sticker(c.text, c.color, c.small)
    scale = 0.6 + 0.4 * back_out(k) if k < 1 else 1.0
    angle = -6 * (1 - ease(k * 1.4)) if k < 1 else 0
    paste_center(canvas, img, W / 2, 250 + img.height / 2 - 60, scale, angle)


def to_canvas(s: float, x: float, y: float, px: float, py: float) -> tuple[float, float]:
    return x + px * s, y + py * s


def draw_rings(canvas: Image.Image, rings: list[Ring], t: int, geo) -> None:
    d = ImageDraw.Draw(canvas)
    for r in rings:
        if not (r.at <= t < r.until):
            continue
        k = back_out((t - r.at) / 260) if t - r.at < 260 else 1
        out = 1 - ease((t - (r.until - 160)) / 160) if t > r.until - 160 else 1
        x0, y0 = to_canvas(*geo, r.box[0], r.box[1])
        x1, y1 = to_canvas(*geo, r.box[2], r.box[3])
        grow = (1 - k) * 30
        pad = 10
        box = (x0 - pad - grow, y0 - pad - grow, x1 + pad + grow, y1 + pad + grow)
        if out <= 0:
            continue
        col = COLORS[r.color]
        d.rounded_rectangle((box[0] - 5, box[1] - 5, box[2] + 5, box[3] + 5), radius=26, outline=INK, width=16)
        d.rounded_rectangle(box, radius=22, outline=col, width=8)
        if r.label and k > 0.6:
            lf = font("ExtraBold", 40)
            tw = d.textlength(r.label, font=lf)
            lx = min(max(box[0], 40), W - tw - 80)
            ly = box[1] - 86 if (r.side == "above" or r.side == "auto" and box[1] > 420) else box[3] + 18
            d.rectangle((lx + 8, ly + 8, lx + tw + 48, ly + 72), fill=INK)
            d.rectangle((lx, ly, lx + tw + 40, ly + 64), fill=col, outline=INK, width=5)
            d.text((lx + 20, ly + 8), r.label, font=lf, fill=INK if col in (YELLOW, WHITE, CREAM) else WHITE)


def draw_taps(canvas: Image.Image, taps: list[Tap], t: int, geo) -> None:
    d = ImageDraw.Draw(canvas)
    for tap in taps:
        dt = t - tap.at
        if not (-250 <= dt < 650):
            continue
        cx, cy = to_canvas(*geo, tap.x, tap.y)
        if dt < 0:  # finger arrives
            k = ease((dt + 250) / 250)
            r = 40
            d.ellipse((cx - r, cy - r + (1 - k) * 60, cx + r, cy + r + (1 - k) * 60), fill=WHITE, outline=INK, width=6)
            continue
        press = 0.82 if dt < 120 else 1
        r = 40 * press
        ring = 40 + (dt / 650) * 110
        alpha = int(255 * (1 - dt / 650))
        overlay = Image.new("RGBA", canvas.size, (0, 0, 0, 0))
        od = ImageDraw.Draw(overlay)
        od.ellipse((cx - ring, cy - ring, cx + ring, cy + ring), outline=(*INK, alpha), width=8)
        canvas.paste(overlay, (0, 0), overlay)
        if dt < 400:
            d.ellipse((cx - r, cy - r, cx + r, cy + r), fill=WHITE, outline=INK, width=6)


def draw_countdowns(canvas: Image.Image, countdowns: list[Countdown], t: int) -> None:
    for c in countdowns:
        dt = t - c.at
        if not (0 <= dt < c.seconds * 1000):
            continue
        n = c.seconds - dt // 1000
        k = (dt % 1000) / 1000
        scale = 0.7 + 0.3 * back_out(k * 3) if k < 0.33 else 1.0
        img = countdown_badge(int(n))
        paste_center(canvas, img, W - 140, 300, scale, 0)


@lru_cache(maxsize=8)
def countdown_badge(n: int) -> Image.Image:
    size = 200
    img = Image.new("RGBA", (size + 16, size + 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.ellipse((14, 14, size + 14, size + 14), fill=INK)
    d.ellipse((0, 0, size, size), fill=YELLOW, outline=INK, width=8)
    f = font("ExtraBold", 120)
    tb = d.textbbox((0, 0), str(n), font=f)
    d.text(((size - (tb[2] - tb[0])) / 2 - tb[0], (size - (tb[3] - tb[1])) / 2 - tb[1]), str(n), font=f, fill=INK)
    return img


def background(t: int, seed: int) -> Image.Image:
    """Cream with slowly drifting Bauhaus shapes (yellow circle, blue square, red leaf) behind the device."""
    img = Image.new("RGB", (W, H), CREAM)
    d = ImageDraw.Draw(img)
    p = t / 1000
    rng = np.random.default_rng(seed)
    ox, oy = rng.uniform(-40, 40, 2)
    cx, cy = 90 + ox + 18 * math.sin(p * 0.9), 520 + oy + 22 * math.cos(p * 0.7)
    d.ellipse((cx - 210, cy - 210, cx + 210, cy + 210), fill=YELLOW)
    bx, by = 960 - ox + 16 * math.cos(p * 0.8), 1500 - oy + 20 * math.sin(p * 0.6)
    d.rectangle((bx - 170, by - 170, bx + 170, by + 170), fill=BLUE)
    rx, ry = 980 + 14 * math.sin(p * 1.1), 300 + 12 * math.cos(p)
    d.pieslice((rx - 120, ry - 120, rx + 120, ry + 120), 90, 360, fill=RED)
    return img


def wipe(canvas: Image.Image, color: str, k: float) -> None:
    """A brand circle grows from the bottom-left over the frame (k 0..1) and leaves through the top-right (1..2)."""
    if k <= 0 or k >= 2:
        return
    d = ImageDraw.Draw(canvas)
    big = math.hypot(W, H) * 1.05
    if k < 1:
        r = big * ease(k)
        d.ellipse((-r, H - r, r, H + r), fill=COLORS[color])
    else:
        r = big * ease(k - 1)
        mask = Image.new("L", (W, H), 255)
        ImageDraw.Draw(mask).ellipse((W - r, -r, W + r, r), fill=0)
        canvas.paste(Image.new("RGB", (W, H), COLORS[color]), (0, 0), mask)


def end_card(card: EndCard, t: int) -> Image.Image:
    """Motion #9 splash-like: shapes scale in, L E X I land one by one, then the lines rise in."""
    img = Image.new("RGB", (W, H), CREAM)
    d = ImageDraw.Draw(img)
    k = ease(t / 300)
    d.ellipse((-260 * k, -260 * k + 160, 260 * k, 260 * k + 160), fill=YELLOW)
    d.rectangle((W - 300 * k, H - 300 * k - 120, W + 40, H - 120 + 40 * k), fill=BLUE)
    tile, gap = 170, 22
    x0 = (W - 4 * tile - 3 * gap) // 2
    y0 = 640
    full = Image.new("RGBA", (W, tile + 40), (0, 0, 0, 0))
    logo_tiles(full, x0, 10, tile, gap)
    for i in range(4):
        lk = back_out((t - 120 - i * 90) / 300)
        if t - 120 - i * 90 <= 0:
            continue
        piece = full.crop((x0 + i * (tile + gap) - 6, 0, x0 + i * (tile + gap) + tile + 6, tile + 30))
        dy = (1 - lk) * (-140 if i % 2 else 140)
        img.paste(piece, (x0 + i * (tile + gap) - 6, int(y0 + dy)), piece)
    lines_at = 700
    if t > lines_at:
        a = ease((t - lines_at) / 300)
        off = (1 - a) * 24
        f = font("ExtraBold", 62)
        tw = d.textlength(card.title, font=f)
        d.text(((W - tw) / 2, 900 + off), card.title, font=f, fill=INK)
        y = 1000
        for ln in card.lines:
            lf = font("Bold", 46)
            lw = d.textlength(ln, font=lf)
            d.text(((W - lw) / 2, y + off), ln, font=lf, fill=INK)
            y += 66
        cf = font("ExtraBold", 56)
        cw = d.textlength(card.cta, font=cf)
        bx0, by0 = (W - cw) / 2 - 44, y + 40 + off
        d.rectangle((bx0 + 10, by0 + 10, bx0 + cw + 98, by0 + 110), fill=INK)
        d.rectangle((bx0, by0, bx0 + cw + 88, by0 + 100), fill=RED, outline=INK, width=6)
        d.text((bx0 + 44, by0 + 16), card.cta, font=cf, fill=WHITE)
    return img


# --- Rendering -----------------------------------------------------------------------------------------------------

WIPE_MS = 420


def render(scenes: list[Scene], card: EndCard, footage: Footage, out: Path, seed: int = 1) -> None:
    out.parent.mkdir(parents=True, exist_ok=True)
    tmp_video = out.with_suffix(".video.mp4")
    ff = subprocess.Popen(
        [
            "ffmpeg",
            "-v",
            "error",
            "-y",
            "-f",
            "rawvideo",
            "-pix_fmt",
            "rgb24",
            "-s",
            f"{W}x{H}",
            "-r",
            str(FPS),
            "-i",
            "-",
            "-c:v",
            "libx264",
            "-profile:v",
            "high",
            "-pix_fmt",
            "yuv420p",
            "-crf",
            "17",
            "-preset",
            "slow",
            str(tmp_video),
        ],
        stdin=subprocess.PIPE,
    )
    events: list[tuple[float, str, float]] = []
    # Cut on the beat: every scene ends on the music's beat grid (the source holds its last frame for the extra ms).
    beat, bounds = BEAT * 1000, [0]
    for scene in scenes:
        bounds.append(round(math.ceil((bounds[-1] / FPS * 1000 + scene.duration) / beat - 0.05) * beat * FPS / 1000))
    t0 = 0.0
    for si, scene in enumerate(scenes):
        src = footage.get(scene.source)
        frames = bounds[si + 1] - bounds[si]  # in frames
        duration = frames * 1000 / FPS
        if scene.source_sounds:
            for ms, name in src.sounds:
                at = scene.scene_ms(ms)
                if ms >= scene.start and at < duration:
                    events.append(((t0 + at) / 1000, name, 0.8))
        for ms, name in scene.sounds:
            events.append(((t0 + ms) / 1000, name, 0.8))
        for tap in scene.taps:
            events.append(((t0 + tap.at) / 1000, "tap", 0.7))
        for c in scene.captions:
            events.append(((t0 + c.at) / 1000, "button", 0.35))
        for c in scene.countdowns:
            for i in range(c.seconds):
                events.append(((t0 + c.at + i * 1000) / 1000, "tick", 0.6))
        if si > 0:
            events.append((t0 / 1000 - WIPE_MS / 2000, "dialog_open", 0.4))
        cams = scene.cams
        if len(cams) == 1:  # never a dead still: a slow 3 % push-in over the scene
            c = cams[0]
            cams = [c, Cam(int(duration), c.scale * 1.03, c.fx, c.fy, c.ay, c.ax)]
        for f in range(frames):
            t = int(f * 1000 / FPS)
            canvas = background(t0 + t, seed)
            cam = camera(cams, t)
            geo = device(canvas, src.frame(scene.source_ms(t)), cam)
            draw_rings(canvas, scene.rings, t, geo)
            draw_taps(canvas, scene.taps, t, geo)
            draw_countdowns(canvas, scene.countdowns, t)
            draw_caption(canvas, scene.captions, t)
            # Wipe: second half at the start of this scene, first half at the end of it (into the next).
            if si > 0 and t < WIPE_MS / 2:
                wipe(canvas, scene.wipe, 1 + t / (WIPE_MS / 2))
            nxt = scenes[si + 1].wipe if si + 1 < len(scenes) else "ink"
            if duration - t <= WIPE_MS / 2:
                wipe(canvas, nxt, 1 - (duration - t) / (WIPE_MS / 2))
            ff.stdin.write(canvas.tobytes())
        t0 += frames * 1000 / FPS
    events.append((t0 / 1000 + 0.12, "win", 0.6))
    for f in range(int(card.duration * FPS / 1000)):
        t = int(f * 1000 / FPS)
        frame = end_card(card, t)
        if t < WIPE_MS / 2:
            wipe(frame, "ink", 1 + t / (WIPE_MS / 2))
        ff.stdin.write(frame.tobytes())
    ff.stdin.close()
    if ff.wait() != 0:
        raise SystemExit("ffmpeg failed")
    seconds = t0 / 1000 + card.duration / 1000
    audio = mix(events, seconds)
    tmp_audio = out.with_suffix(".wav")
    with wave.open(str(tmp_audio), "wb") as w:
        w.setnchannels(2)
        w.setsampwidth(2)
        w.setframerate(RATE)
        w.writeframes(audio.tobytes())
    subprocess.run(
        [
            "ffmpeg",
            "-v",
            "error",
            "-y",
            "-i",
            str(tmp_video),
            "-i",
            str(tmp_audio),
            "-c:v",
            "copy",
            "-af",
            "loudnorm=I=-14:TP=-1.5:LRA=11",  # the -14 LUFS that Instagram, TikTok and YouTube play at
            "-ar",
            str(RATE),
            "-c:a",
            "aac",
            "-b:a",
            "192k",
            "-shortest",
            "-movflags",
            "+faststart",
            str(out),
        ],
        check=True,
    )
    tmp_video.unlink()
    tmp_audio.unlink()
    print(out.name, f"{seconds:.1f}s")


def mix(events: list[tuple[float, str, float]], seconds: float) -> np.ndarray:
    n = int(seconds * RATE)
    music = bed(seconds).astype(np.float32) / 32768 * 0.42
    sfx = np.zeros(n, np.float32)
    cache: dict[str, np.ndarray] = {}
    for at, name, gain in events:
        clip = cache.setdefault(name, load_wav(name).astype(np.float32))
        start = int(max(0, at) * RATE)
        end = min(n, start + len(clip))
        if start < n:
            sfx[start:end] += clip[: end - start] * gain
    out = music[:n] + np.stack([sfx, sfx], axis=1)
    out = np.tanh(out * 1.2) / np.tanh(1.2)
    return (out * 0.95 * 32767).astype(np.int16)
