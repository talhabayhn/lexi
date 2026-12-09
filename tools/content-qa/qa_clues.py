"""Clue loading per clue language for the content-qa scripts (docs/CONTENT.md §1, ADR 0029). Stdlib only.

The embedded language keeps its clues in the card CSVs (`clue_tr`, `example_tr`); every other language lives in
`content/clues/<lang>/<LEVEL>/*.csv` with `id,clue,example_translation`, like the content compiler reads them.
Reports of the embedded language keep their historical file names; other languages get a `-<lang>` suffix.
"""
import csv
from pathlib import Path

EMBEDDED = "tr"


def load(cards_dir, lang, level):
    """{card id: (clue, example_translation)} of one level; the card CSVs for the embedded language."""
    cards_dir = Path(cards_dir)
    out = {}
    if lang == EMBEDDED:
        for f in sorted((cards_dir / level).glob("*.csv")):
            with open(f, encoding="utf-8-sig", newline="") as fh:
                for r in csv.DictReader(fh):
                    out[r["id"]] = (r["clue_tr"], r["example_tr"])
        return out
    for f in sorted((cards_dir.parent / "clues" / lang / level).glob("*.csv")):
        with open(f, encoding="utf-8-sig", newline="") as fh:
            for r in csv.DictReader(fh):
                out[r["id"]] = (r["clue"], r["example_translation"])
    return out


def attach(rows, cards_dir, lang):
    """Sets row["clue"] and row["example_translation"] in [lang] and returns only the rows that have a clue in it."""
    cache = {}
    out = []
    for r in rows:
        if r["level"] not in cache:
            cache[r["level"]] = load(cards_dir, lang, r["level"])
        clue = cache[r["level"]].get(r["id"])
        if clue is not None:
            r["clue"], r["example_translation"] = clue
            out.append(r)
    return out


def report_path(path, lang):
    """`docs/content-review/CLUE-SCAN.csv` → `…/CLUE-SCAN-en.csv` for a language other than the embedded one."""
    if lang == EMBEDDED:
        return Path(path)
    p = Path(path)
    return p.with_name(f"{p.stem}-{lang}{p.suffix}")
