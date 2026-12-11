#!/usr/bin/env python3
"""Verify store field limits: python3 docs/store/check-limits.py

listing-*.md / aso-*.md: a bold field name with its limit, then a code block (`**Title (≤30)**`).
release-notes-*.md: a `## Section (≤ N)` heading, then one `### <language>` code block per language.
"""
import re, sys, pathlib
LIM = {"Title": 30, "Short description": 80, "Full description": 4000, "Name": 30, "Subtitle": 30,
       "Promotional text": 170, "Keywords": 100, "Başlık": 30, "Kısa açıklama": 80, "Tam açıklama": 4000,
       "Ad": 30, "Alt başlık": 30, "Tanıtım metni": 170, "Anahtar kelimeler": 100}
bad = 0
here = pathlib.Path(__file__).parent


def report(f, name, body, lim):
    global bad
    n = len(body)
    ok = n <= lim
    bad += not ok
    print(f"{'OK ' if ok else 'BAD'} {f:24} {name:36} {n:5}/{lim}")


for f in sorted(p.name for p in here.glob("listing-*.md")) + sorted(p.name for p in here.glob("aso-*.md")):
    t = (here / f).read_text(encoding="utf-8")
    for m in re.finditer(r"\*\*([^*(]+?) \(≤(\d+)[^)]*\)\*\*\n```\n(.*?)\n```", t, re.S):
        report(f, m.group(1), m.group(3), int(m.group(2)))

for f in sorted(p.name for p in here.glob("release-notes-*.md")):
    t = (here / f).read_text(encoding="utf-8")
    # Each "## … (≤ N…)" section up to the next "## " heading; sections without a limit are skipped.
    for s in re.finditer(r"^## ([^\n]*?)\(≤ ?(\d+)[^)\n]*\)[^\n]*\n(.*?)(?=^## |\Z)", t, re.S | re.M):
        title, lim, section = s.group(1).strip(), int(s.group(2)), s.group(3)
        for m in re.finditer(r"^### ([^\n]+)\n```\n(.*?)\n```", section, re.S | re.M):
            report(f, f"{title} / {m.group(1).strip()}", m.group(2), lim)
sys.exit(1 if bad else 0)
