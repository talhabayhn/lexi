#!/usr/bin/env python3
"""Background music for the social reels: an original, light loop in C major made from the app's own instrument
recordings (tools/sound-gen/samples, VCSL CC0: marimba, kalimba, piano, vibes, wood) plus a synthesized kick and
bass. No third-party music, so the videos can also be boosted as ads.

    python3 tools/store-graphics/music.py --seconds 25 --out /tmp/bed.wav   # preview

Used by social_reels.py through `bed(seconds)`.
"""

from __future__ import annotations

import argparse
import wave
from functools import lru_cache
from pathlib import Path

import numpy as np

RATE = 48_000
SAMPLES = Path(__file__).resolve().parents[1] / "sound-gen" / "samples"
NOTE = {"C": 0, "C#": 1, "D": 2, "D#": 3, "E": 4, "F": 5, "F#": 6, "G": 7, "G#": 8, "A": 9, "A#": 10, "B": 11}
BPM = 112
BEAT = 60 / BPM
# C - Am - F - G, two bars each: (root midi, chord tones as midi).
PROGRESSION = [(48, (60, 64, 67, 72)), (45, (57, 60, 64, 69)), (41, (53, 57, 60, 65)), (43, (55, 59, 62, 67))]
HOOK = [76, 74, 72, 74, 76, 79, 76, 74]  # E D C D E G E D, C major pentatonic


def midi(name: str) -> int:
    pitch, octave = name[:-1], int(name[-1])
    return 12 * (octave + 1) + NOTE[pitch]


@lru_cache(maxsize=None)
def load(path: Path) -> np.ndarray:
    with wave.open(str(path)) as w:
        data = np.frombuffer(w.readframes(w.getnframes()), dtype=np.int16).astype(np.float32) / 32768
        if w.getnchannels() == 2:
            data = data.reshape(-1, 2).mean(axis=1)
        rate = w.getframerate()
    n = int(len(data) * RATE / rate)
    return np.interp(np.linspace(0, len(data) - 1, n), np.arange(len(data)), data).astype(np.float32)


@lru_cache(maxsize=None)
def note(instrument: str, pitch: int) -> np.ndarray:
    """The instrument's nearest recorded note, resampled to [pitch]."""
    files = {midi(f.stem): f for f in (SAMPLES / instrument).glob("*.wav")}
    base = min(files, key=lambda m: abs(m - pitch))
    data = load(files[base])
    ratio = 2 ** ((pitch - base) / 12)
    n = int(len(data) / ratio)
    return np.interp(np.arange(n) * ratio, np.arange(len(data)), data).astype(np.float32)


def kick() -> np.ndarray:
    """A soft kick with a short click, so it still reads on phone speakers that can't play the sub."""
    t = np.arange(int(0.22 * RATE)) / RATE
    freq = 55 + 110 * np.exp(-t * 30)
    phase = 2 * np.pi * np.cumsum(freq) / RATE
    body = np.sin(phase) * np.exp(-t * 14)
    rng = np.random.default_rng(7)
    click = np.diff(rng.standard_normal(len(t) + 1)) * np.exp(-t * 600) * 0.12
    return (body + click).astype(np.float32)


def shaker() -> np.ndarray:
    """A short noise hit band-limited to 3-9 kHz: the 16th-note "air" the mallet samples lack."""
    t = np.arange(int(0.06 * RATE)) / RATE
    spec = np.fft.rfft(np.random.default_rng(3).standard_normal(len(t)))
    f = np.fft.rfftfreq(len(t), 1 / RATE)
    noise = np.fft.irfft(spec * ((f > 3000) & (f < 9000)), n=len(t))
    env = np.minimum(1, t / 0.004) * np.exp(-t * 70)
    return (noise / np.abs(noise).max() * env).astype(np.float32)


def bass(pitch: int, seconds: float) -> np.ndarray:
    """A round bass with harmonics up to ~1 kHz, so the line is heard on phones too (not only the fundamental)."""
    t = np.arange(int(seconds * RATE)) / RATE
    f = 440 * 2 ** ((pitch - 69) / 12)
    tone = sum(np.sin(2 * np.pi * f * h * t) / h**1.6 for h in range(1, 9) if f * h < 1200)
    env = np.minimum(1, t / 0.01) * np.exp(-t * 3.2)
    return (tone * env * 0.8).astype(np.float32)


def eq(x: np.ndarray) -> np.ndarray:
    """Mastering EQ in the frequency domain: high-pass under ~45 Hz, low shelf and mud cut, presence and air lift."""
    spec = np.fft.rfft(x)
    f = np.fft.rfftfreq(len(x), 1 / RATE)
    db = np.zeros_like(f)
    db += -24 * np.clip((45 - f) / 25, 0, 1)  # high-pass slope under 45 Hz
    db += -4 / (1 + (f / 150) ** 2)  # low shelf
    db += -3 * np.exp(-((np.log2(np.maximum(f, 1) / 320)) ** 2) / 0.5)  # less mud around 320 Hz
    db += 6 * np.exp(-((np.log2(np.maximum(f, 1) / 3200)) ** 2) / 1.2)  # presence around 3 kHz
    db += 4 / (1 + (8000 / np.maximum(f, 1)) ** 2)  # air shelf above 8 kHz
    return np.fft.irfft(spec * 10 ** (db / 20), n=len(x)).astype(np.float32)


def add(track: np.ndarray, clip: np.ndarray, at: float, gain: float) -> None:
    start = int(at * RATE)
    if start >= len(track):
        return
    end = min(len(track), start + len(clip))
    track[start:end] += clip[: end - start] * gain


def bed(seconds: float, intro_bars: int = 1) -> np.ndarray:
    """Stereo int16 music bed of [seconds], fading in over the first beat and out over the last 1.5 s."""
    n = int(seconds * RATE)
    drums = np.zeros(n, np.float32)
    keys = np.zeros(n, np.float32)
    duck = np.ones(n, np.float32)
    bar = 4 * BEAT
    bars = int(seconds / bar) + 1
    k = kick()
    sh = shaker()
    for b in range(bars):
        root, chord = PROGRESSION[(b // 2) % len(PROGRESSION)]
        t0 = b * bar
        full = b >= intro_bars
        # Piano chord on the bar, vibes pad an octave up.
        for p in chord[:3]:
            add(keys, note("piano", p), t0, 0.16)
        if b % 2 == 0:
            add(keys, note("vibes", chord[1] + 12), t0, 0.07)
        # Marimba arpeggio in eighths.
        for i in range(8):
            p = chord[[0, 1, 2, 3, 2, 1, 2, 3][i]]
            add(keys, note("marimba", p + 12 if i % 4 == 3 else p), t0 + i * BEAT / 2, 0.22 if i % 2 == 0 else 0.15)
        if not full:
            continue
        # Kick on every beat with a ducking envelope, wood on the off-beats, claves on 2 and 4.
        for i in range(4):
            at = t0 + i * BEAT
            add(drums, k, at, 0.45)
            s = int(at * RATE)
            e = min(n, s + int(0.14 * RATE))
            if s < n:
                duck[s:e] = np.minimum(duck[s:e], np.linspace(0.82, 1, e - s))
            for q in range(4):  # shaker 16ths, accent on the off-beat
                add(drums, sh, at + q * BEAT / 4, 0.12 if q == 2 else 0.06)
            add(drums, load(SAMPLES / "wood" / "block_soft.wav"), at + BEAT / 2, 0.10)
            if i in (1, 3):
                add(drums, load(SAMPLES / "wood" / "claves.wav"), at, 0.08)
        add(drums, bass(root, BEAT * 1.5), t0, 0.32)
        add(drums, bass(root, BEAT), t0 + BEAT * 1.5, 0.24)
        add(drums, bass(root + 7 if b % 2 else root, BEAT * 2), t0 + BEAT * 2.5, 0.26)
        # Kalimba hook every second pair of bars.
        if (b // 2) % 2 == 1:
            for i, p in enumerate(HOOK if b % 2 == 0 else HOOK[::-1]):
                add(keys, note("kalimba", p), t0 + i * BEAT / 2, 0.20)
    keys = eq(keys)
    drums = eq(drums)
    mix = keys * duck + drums
    t = np.arange(n) / RATE
    fade = np.minimum(1, t / BEAT) * np.clip((seconds - t) / 1.5, 0, 1)
    mix *= fade
    left = mix + 0.12 * np.roll(keys, int(0.011 * RATE)) * fade
    right = mix + 0.12 * np.roll(keys, int(0.017 * RATE)) * fade
    stereo = np.stack([left, right], axis=1)
    stereo = np.tanh(stereo * 1.4) / np.tanh(1.4)
    peak = np.abs(stereo).max() or 1
    return (stereo / peak * 0.9 * 32767).astype(np.int16)


def main() -> None:
    p = argparse.ArgumentParser()
    p.add_argument("--seconds", type=float, default=25)
    p.add_argument("--out", type=Path, required=True)
    a = p.parse_args()
    with wave.open(str(a.out), "wb") as w:
        w.setnchannels(2)
        w.setsampwidth(2)
        w.setframerate(RATE)
        w.writeframes(bed(a.seconds).tobytes())
    print(a.out)


if __name__ == "__main__":
    main()
