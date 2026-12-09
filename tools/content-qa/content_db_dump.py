#!/usr/bin/env python3
"""Canonical text dump of the content a content.db shows in one clue language (docs/plans/PHASE2-PLAN.md, "TR output
unchanged"). Stdlib only, read-only. Understands both schemas: before content 42 (category.name_tr/name_en,
exam_pack.name/description/title_*/description_tr) and after (category_name, exam_pack_text).

Usage (repo root):
  python3 tools/content-qa/content_db_dump.py OLD.db [--lang tr] > old.txt
  python3 tools/content-qa/content_db_dump.py NEW.db [--lang tr] > new.txt
  python3 tools/content-qa/content_db_dump.py --diff OLD.db NEW.db [--lang tr]   # exit 0 = identical, 1 = differs
Dumped: every card row (all columns), the clue and example translation in --lang, every category with its tr/en
names, every exam pack with its tr/en titles, descriptions and settings, every pack membership row with its unit.
"""
import argparse
import difflib
import sqlite3
import sys

UI_LANGS = ("tr", "en")


def columns(db, table):
    return [r[1] for r in db.execute(f"PRAGMA table_info({table})")]


def dump(path, lang):
    db = sqlite3.connect(f"file:{path}?mode=ro", uri=True)
    out = []
    card_cols = [c for c in columns(db, "card")]
    for row in db.execute(f"SELECT {', '.join(card_cols)} FROM card ORDER BY id"):
        out.append("card\t" + "\t".join(f"{c}={v}" for c, v in zip(card_cols, row)))
    for card_id, clue, example in db.execute(
        "SELECT card_id, clue, example_translation FROM clue WHERE lang = ? ORDER BY card_id", (lang,)
    ):
        out.append(f"clue\t{card_id}\t{clue}\t{example}")

    category_cols = columns(db, "category")
    for cid, levels, sort, is_pro in db.execute("SELECT id, levels, sort, is_pro FROM category ORDER BY id"):
        if "name_tr" in category_cols:
            names = dict(zip(UI_LANGS, db.execute("SELECT name_tr, name_en FROM category WHERE id = ?", (cid,)).fetchone()))
        else:
            names = dict(db.execute("SELECT lang, name FROM category_name WHERE category_id = ?", (cid,)).fetchall())
        out.append(f"category\t{cid}\t{levels}\t{sort}\t{is_pro}\t" + "\t".join(f"{l}={names.get(l)}" for l in UI_LANGS))

    pack_cols = columns(db, "exam_pack")
    for pid, is_pro, sort, level_range, card_target, preview in db.execute(
        "SELECT id, is_pro, sort, level_range, card_target, free_preview_letters FROM exam_pack ORDER BY id"
    ):
        if "title_tr" in pack_cols:
            name, description, title_tr, title_en, description_tr = db.execute(
                "SELECT name, description, title_tr, title_en, description_tr FROM exam_pack WHERE id = ?", (pid,)
            ).fetchone()
            # Old schema: name/description were exact copies of title_tr/description_tr; dump them to prove it.
            texts = {"tr": (title_tr, description_tr), "en": (title_en, "")}
            out.append(f"pack-legacy\t{pid}\tname={name}\tdescription={description}")
        else:
            texts = {l: (t, d) for l, t, d in db.execute(
                "SELECT lang, title, description FROM exam_pack_text WHERE pack_id = ?", (pid,))}
            tr_title, tr_description = texts.get("tr", (None, None))
            out.append(f"pack-legacy\t{pid}\tname={tr_title}\tdescription={tr_description}")
        out.append(f"pack\t{pid}\t{is_pro}\t{sort}\t{level_range}\t{card_target}\t{preview}\t"
                   + "\t".join(f"{l}={texts.get(l)}" for l in UI_LANGS))
    for row in db.execute("SELECT pack_id, card_id, unit FROM exam_pack_card ORDER BY pack_id, card_id"):
        out.append("pack-card\t" + "\t".join(str(v) for v in row))
    db.close()
    return out


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("db", nargs="+", help="one content.db to dump, or OLD NEW with --diff")
    ap.add_argument("--lang", default="tr", help="clue language to dump (default tr)")
    ap.add_argument("--diff", action="store_true", help="compare two content.db files")
    a = ap.parse_args()
    sys.stdout.reconfigure(encoding="utf-8")
    if not a.diff:
        print("\n".join(dump(a.db[0], a.lang)))
        return 0
    old, new = (dump(p, a.lang) for p in a.db[:2])
    diff = list(difflib.unified_diff(old, new, "old", "new", lineterm="", n=0))
    if diff:
        print("\n".join(diff[:200]))
        return 1
    print(f"identical: {len(old)} rows ({a.lang})")
    return 0


if __name__ == "__main__":
    sys.exit(main())
