#!/usr/bin/env python3
"""English clue pilot tooling (docs/plans/PHASE3-PILOT-KIT.md §4–§5, docs/CONTENT.md §2 "Clue standard (EN)").
Stdlib only; same style as qa.py / qa_clues.py. Paths are relative to the repo root.

Subcommands (all take --content content and --pilot docs/content-review/en/B1-pilot; check, apply-editor,
solver-pack, score and sample also take --batch <LEVEL-nn> instead, docs/plans/PHASE3-BATCH.md):
  select-batch --level B1 --n 100 --batch B1-01
      The next base cards of the level without an EN clue (and not in another batch's selection) → selection.csv +
      drafter-input.csv in docs/content-review/en/<batch>/; letters, categories, CONTAINS and POS in proportion to
      what is left, deterministic (seed = batch number). The drafter writes content/clues/en/<LEVEL>/<batch>.csv.
  select --level B1 --n 100 --seed 1 [--extra a1-kitchen] [--stress A1:5,C1:5,NAT:5]
      Deterministic card selection → selection.csv + drafter-input.csv. Never exam-pack-only cards (they live under
      content/exam-packs/, which is not read).
  check --lang en --ids selection.csv [--core content/defining-core-en.txt]
      Automated clue checks → auto-checks.csv. Severity `error`: missing, length, leak, duplicate; `flag`:
      vocabulary, pos, spelling. Exit 1 on any error (also when the core list is malformed).
  apply-editor [--lang en]
      Copies suggested_clue of every `fix` row of editor.csv into content/clues/<lang>/<LEVEL>/*.csv; lists `reject`.
  solver-pack [--only ids.csv] --out <dir> [--seed 1] [--round 1]
      <dir>/solver-input.csv (shuffled, opaque n) + <pilot>/solver-key.csv (round 2: solver-key-r2.csv). <dir> must
      be outside the repository, so no agent working in the repo can find the solver's input next to the key.
  score --solver <file> [--round 2]
      G1, G2, G6 → appended to gates.md; referee-queue.csv (round 2: referee-queue-r2.csv). A UK/US spelling
      variant of the answer in also_fits is not an ambiguity (CONTENT.md rule) and does not queue the card.
  sample --n 20 --seed <yyyymmdd>
      Random final B1 cards → owner table appended to gates.md.
  golden --seed <yyyymmdd> --polysemous id,id,...
      Kit §8 golden set (changed, contains, synonym, hard-letter, polysemous, random, stress) → golden-set.csv.

Design choices not fixed by the spec (kept here so the next session does not re-derive them):
- "hard" card: its answer is also an answer at another level, or one of its clue_tr head words (last word of each
  comma/semicolon part) is shared with 1–3 other cards of the level (bigger groups are generic words like "kişi").
- Leak parts: a phrasal verb's particle counts ("give up": neither "give" nor "up", CONTENT.md), an idiom's or
  phrase's function words do not ("piece of cake": "of" is free).
- Compound leak: a stem of ≥ 4 letters that starts or ends the other word with ≥ 3 letters left ("young" in YOUNGSTER).
- Solver: `length` and `position` count letters only (AnswerRules.letterCount, spaces are fixed gaps); `position` is
  the first occurrence after the first letter; `words` is the letters per word ("3+2+2+3+3"), because the game shows
  the gaps. G1/G6 use guess1 (top-1). G6 counts every answered card (stress cards too), as the kit measures it on
  the final clues; G1/G2 are the level's cards only.
- Batch selection balances letters/categories/CONTAINS/POS against their share of the cards still without a clue,
  so every batch of a level looks alike and the last one is not all leftovers; a remainder under BATCH_TAIL joins
  the batch before it.
- Irregular forms (went → go, children → child) come from data/irregular_forms_en.txt and count as a word's family
  in both the vocabulary and the leak check.
- Defining vocabulary = answers of the DEFINING_LEVELS + core words (content/defining-core-en.txt) tagged with one
  of those levels (A1 core for every card, A2 core from B1 up) + defining-exempt.txt.
- Golden "changed" = editor `fix` rows + referee-changed.csv: both change the draft the golden re-run is compared to.
"""
import argparse
import csv
import random
import re
import sys
from collections import Counter, defaultdict
from datetime import date
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import qa_clues  # noqa: E402

LEVELS = ["A1", "A2", "B1", "B2", "C1", "NAT"]
MAX_CLUE_LENGTH = 60
MAX_SYNONYM_GROUP = 4
MIN_HARD = 10
MIN_PER_LETTER = 3
PHRASAL = "phrasal"
MULTI_POS = {"phrasal", "idiom", "phrase"}
VERB_POS = {"verb", "phrasal"}
# Defining vocabulary: the levels whose answers a clue of the card's level may use (CONTENT.md §2).
DEFINING_LEVELS = {
    "A1": ["A1"], "A2": ["A1"], "B1": ["A1", "A2"], "B2": ["A1", "A2", "B1"],
    "C1": ["A1", "A2", "B1", "B2"], "NAT": ["A1", "A2", "B1", "B2"],
}
SUFFIXES = ("ness", "tion", "ment", "ing", "ed", "es", "er", "ly", "s")
WORD = re.compile(r"[a-z]+(?:-[a-z]+)*")
HERE = Path(__file__).resolve().parent
FUNCTION_WORDS_FILE = HERE / "data" / "function_words_en.txt"
IRREGULAR_FILE = HERE / "data" / "irregular_forms_en.txt"
REPO = HERE.parents[1]
REVIEW_ROOT = Path("docs/content-review/en")
BATCH_NAME = re.compile(r"(A1|A2|B1|B2|C1|NAT)-(\d{2})")
BATCH_TAIL = 25
CORE_FILE_NAME = "defining-core-en.txt"  # under --content
CORE_LEVELS = ("A1", "A2")
CORE_LINE = re.compile(r"([a-z]+)\t(A1|A2)(?:  # .+)?")

SELECTION_COLUMNS = ["id", "level", "answer", "letter", "rule", "pos", "category", "why"]
DRAFTER_COLUMNS = ["id", "level", "answer", "pos", "letter", "rule", "example_en", "clue_tr"]
CHECK_COLUMNS = ["id", "check", "severity", "detail"]
SOLVER_COLUMNS = ["n", "clue", "letter", "rule", "position", "length", "words"]
KEY_COLUMNS = ["n", "id", "answer"]


# ---------------------------------------------------------------------------------------------------------- io

def read_csv(path):
    with open(path, encoding="utf-8-sig", newline="") as fh:
        return list(csv.DictReader(fh))


def write_csv(path, columns, rows):
    path = Path(path)
    path.parent.mkdir(parents=True, exist_ok=True)
    with open(path, "w", encoding="utf-8", newline="") as fh:
        w = csv.DictWriter(fh, fieldnames=columns, lineterminator="\n", extrasaction="ignore")
        w.writeheader()
        w.writerows(rows)


def read_word_list(path):
    """One word per line, '#' comments; a missing file is an empty list. `word  # reason` keeps only the word."""
    if not Path(path).is_file():
        return set()
    out = set()
    for line in Path(path).read_text(encoding="utf-8-sig").splitlines():
        word = line.split("#")[0].strip().lower()
        if word:
            out.add(word)
    return out


def read_core_list(path, required=False):
    """{word: level} from the core defining-word list; a missing file is empty unless [required] (a path the user
    named). ValueError on a missing required file or a bad, duplicate or unsorted line, so a broken list never
    silently allows or blocks words."""
    if not Path(path).is_file():
        if required:
            raise ValueError(f"{path}: no such core list")
        return {}
    out, prev = {}, ""
    for n, line in enumerate(Path(path).read_text(encoding="utf-8-sig").splitlines(), 1):
        if not line.strip() or line.startswith("#"):
            continue
        m = CORE_LINE.fullmatch(line)
        if m is None:
            raise ValueError(f"{path}:{n}: expected 'word<TAB>A1|A2[  # note]': {line!r}")
        word, level = m.groups()
        if word in out:
            raise ValueError(f"{path}:{n}: duplicate word {word!r}")
        if word < prev:
            raise ValueError(f"{path}:{n}: not sorted: {word!r} after {prev!r}")
        out[word], prev = level, word
    return out


def read_irregular(path=IRREGULAR_FILE):
    """({form: {base, …}}, {form: {base, …}} for leaks) from the irregular-forms table: a form marked `vocab` (also a
    word of its own, like "lives") is left out of the leak map. ValueError on a malformed line."""
    vocab, leak = defaultdict(set), defaultdict(set)
    for n, line in enumerate(Path(path).read_text(encoding="utf-8-sig").splitlines(), 1):
        if not line.strip() or line.startswith("#"):
            continue
        m = re.fullmatch(r"([a-z]+)\t([a-z]+)(\tvocab)?", line)
        if m is None:
            raise ValueError(f"{path}:{n}: expected 'form<TAB>base[<TAB>vocab]': {line!r}")
        vocab[m.group(1)].add(m.group(2))
        if not m.group(3):
            leak[m.group(1)].add(m.group(2))
    return dict(vocab), dict(leak)


IRREGULAR, IRREGULAR_LEAK = read_irregular()


def load_cards(content):
    """{level: [card dict with "level"]} from content/cards/<LEVEL>/*.csv (level cards only, never pack-only)."""
    out = {}
    for level in LEVELS:
        rows = []
        for f in sorted((Path(content) / "cards" / level).glob("*.csv")):
            for r in read_csv(f):
                r["level"] = level
                rows.append(r)
        out[level] = sorted(rows, key=lambda r: r["id"])
    return out


def card_index(cards_by_level):
    return {c["id"]: c for cards in cards_by_level.values() for c in cards}


def read_ids(path):
    return [r["id"] for r in read_csv(path)]


# ---------------------------------------------------------------------------------------------------- select

def head_words(clue_tr):
    """Last word of each comma/semicolon part of a Turkish clue, lowercase, brackets dropped."""
    clue = re.sub(r"\([^)]*\)", " ", clue_tr.lower())
    heads = set()
    for part in re.split(r"[,;]", clue):
        words = re.findall(r"[^\W\d_]+", part)
        if words:
            heads.add(words[-1])
    return heads


def hard_reasons(cards, other_answers):
    """{card id: reason} of cards with a near-synonym in the level or an answer used at another level."""
    by_head = defaultdict(set)
    for c in cards:
        for h in head_words(c["clue_tr"]):
            by_head[h].add(c["id"])
    out = {}
    for c in cards:
        levels = sorted(other_answers.get(c["answer"], set()) - {c["level"]}, key=LEVELS.index)
        if levels:
            out[c["id"]] = "multi-level(" + "|".join(levels) + ")"
            continue
        shared = sorted(h for h in head_words(c["clue_tr"]) if 2 <= len(by_head[h]) <= MAX_SYNONYM_GROUP)
        if shared:
            out[c["id"]] = "synonym(" + shared[0] + ")"
    return out


def select_level(cards, n, seed, other_answers):
    """Deterministic pick of [n] cards of one level → [(card, why)]. Quotas in order: hard (≥ MIN_HARD), letters
    (≥ MIN_PER_LETTER where the level has them, round by round), fill. Every pick prefers a CONTAINS/POS deficit, then
    the least-used category (round-robin), then the least-used letter; ties fall to the seeded shuffle."""
    rng = random.Random(seed)
    pool = sorted(cards, key=lambda c: c["id"])
    rng.shuffle(pool)
    rank = {c["id"]: i for i, c in enumerate(pool)}
    total = len(pool)
    rule_target = {k: round(n * v / total) for k, v in Counter(c["rule"] for c in pool).items()}
    pos_target = {k: round(n * v / total) for k, v in Counter(c["pos"] for c in pool).items()}
    hard = hard_reasons(pool, other_answers)
    rule_cnt, pos_cnt, cat_cnt, letter_cnt = Counter(), Counter(), Counter(), Counter()
    chosen, taken = [], set()

    def score(c):
        rule_def = rule_target[c["rule"]] - rule_cnt[c["rule"]]
        pos_def = pos_target[c["pos"]] - pos_cnt[c["pos"]]
        return (rule_def > 0, pos_def > 0, -cat_cnt[c["category"]], -letter_cnt[c["letter"]],
                rule_def + pos_def, -rank[c["id"]])

    def take(cands, why):
        c = max(cands, key=score)
        taken.add(c["id"])
        rule_cnt[c["rule"]] += 1
        pos_cnt[c["pos"]] += 1
        cat_cnt[c["category"]] += 1
        letter_cnt[c["letter"]] += 1
        chosen.append((c, why if why != "hard" else "hard:" + hard[c["id"]]))

    def free(pred=lambda c: True):
        return [c for c in pool if c["id"] not in taken and pred(c)]

    for _ in range(min(MIN_HARD, len(hard), n)):
        take(free(lambda c: c["id"] in hard), "hard")
    for rnd in range(1, MIN_PER_LETTER + 1):
        for letter in sorted({c["letter"] for c in pool}):
            if len(chosen) >= n or letter_cnt[letter] >= rnd:
                continue
            cands = free(lambda c, l=letter: c["letter"] == l)
            if cands:
                take(cands, "letter")
    while len(chosen) < n and free():
        take(free(), "fill")
    return chosen


def select_stress(cards, level, k, seed, used_answers):
    """[k] cards of a stress level: NAT puts phrasal verbs/idioms first; distinct letters preferred."""
    rng = random.Random(seed)
    pool = sorted(cards, key=lambda c: c["id"])
    rng.shuffle(pool)
    pool = [c for c in pool if c["answer"] not in used_answers]
    nat = level == "NAT"
    groups = [[c for c in pool if c["pos"] in ("phrasal", "idiom")], [c for c in pool if c["pos"] not in ("phrasal", "idiom")]] if nat else [pool]
    out, letters = [], set()
    for group, distinct in ((g, d) for g in groups for d in (True, False)):
        for c in group:
            if len(out) >= k:
                break
            if c in (x for x, _ in out) or (distinct and c["letter"] in letters):
                continue
            letters.add(c["letter"])
            why = "stress:" + c["pos"] if nat and c["pos"] in ("phrasal", "idiom") else "stress"
            out.append((c, why))
    return out


def parse_stress(spec):
    out = []
    for part in filter(None, (spec or "").split(",")):
        level, k = part.split(":")
        if level not in LEVELS:
            raise SystemExit(f"unknown stress level {level}")
        out.append((level, int(k)))
    return out


def select(cards_by_level, level, n, seed, extra=(), stress=()):
    """The whole pilot selection → [(card, why)], sorted by level, letter, id."""
    other_answers = defaultdict(set)
    for lvl, cards in cards_by_level.items():
        for c in cards:
            other_answers[c["answer"]].add(lvl)
    picked = select_level(cards_by_level[level], n, seed, other_answers)
    index = card_index(cards_by_level)
    for cid in extra:
        if cid not in index:
            raise SystemExit(f"extra card {cid} not found")
        if cid not in {c["id"] for c, _ in picked}:
            picked.append((index[cid], "extra"))
    for lvl, k in stress:
        used = {c["answer"] for c, _ in picked if c["level"] == lvl}
        taken = {c["id"] for c, _ in picked}
        picked += select_stress([c for c in cards_by_level[lvl] if c["id"] not in taken], lvl, k, seed, used)
    return sorted(picked, key=lambda p: (LEVELS.index(p[0]["level"]), p[0]["letter"], p[0]["id"]))


def summary(picked, level):
    own = [c for c, _ in picked if c["level"] == level]
    letters = Counter(c["letter"] for c in own)
    contains = sum(c["rule"] == "CONTAINS" for c in own)
    pos = Counter(c["pos"] for c in own)
    hard = sum(w.startswith("hard") for c, w in picked if c["level"] == level)
    lines = [
        f"{level}: {len(own)} cards, {len(letters)} letters (min {min(letters.values(), default=0)} per letter), "
        f"CONTAINS {contains} ({100 * contains / max(len(own), 1):.0f} %), hard quota {hard}",
        "POS: " + ", ".join(f"{k} {v}" for k, v in pos.most_common()),
        "other: " + ", ".join(f"{c['id']} ({w})" for c, w in picked if c["level"] != level),
    ]
    return "\n".join(lines)


def parse_batch(name):
    """(level, number) of a batch name like B1-01; SystemExit on anything else."""
    m = BATCH_NAME.fullmatch(name or "")
    if m is None:
        raise SystemExit(f"bad batch name {name!r}: expected <LEVEL>-<nn>, e.g. B1-01")
    return m.group(1), int(m.group(2))


def batch_taken(review_root, level, batch):
    """Ids of [level] already in another folder's selection.csv (an earlier batch still in progress, or the pilot)."""
    out = set()
    for f in sorted(Path(review_root).glob("*/selection.csv")):
        if f.parent.name != batch:
            out |= {r["id"] for r in read_csv(f) if r.get("level", level) == level}
    return out


def select_batch(cards, n, seed):
    """Deterministic pick of [n] of [cards] (the ones still without a clue). Every pick serves the letter, category,
    CONTAINS and POS that are furthest below their share of [cards]; ties fall to the seeded shuffle. A remainder of
    fewer than BATCH_TAIL cards is taken too, so no level ends with a tiny batch."""
    pool = sorted(cards, key=lambda c: c["id"])
    random.Random(seed).shuffle(pool)
    if len(pool) - n < BATCH_TAIL:
        return sorted(pool, key=lambda c: (c["letter"], c["id"]))
    total = len(pool)
    keys = (("letter", 1.0), ("category", 1.0), ("rule", 1.0), ("pos", 0.5))
    target = {k: {v: n * m / total for v, m in Counter(c[k] for c in pool).items()} for k, _ in keys}
    count = {k: Counter() for k, _ in keys}
    rank = {c["id"]: i for i, c in enumerate(pool)}
    left, chosen = list(pool), []
    for _ in range(n):
        c = max(left, key=lambda c: (sum(w * (target[k][c[k]] - count[k][c[k]]) for k, w in keys), -rank[c["id"]]))
        left.remove(c)
        chosen.append(c)
        for k, _ in keys:
            count[k][c[k]] += 1
    return sorted(chosen, key=lambda c: (c["letter"], c["id"]))


def cmd_select_batch(a):
    level, number = parse_batch(a.batch)
    if a.level and a.level != level:
        raise SystemExit(f"--level {a.level} does not match batch {a.batch}")
    folder = Path(a.review) / a.batch
    if (folder / "selection.csv").is_file() and not a.force:
        print(f"{folder / 'selection.csv'} exists; the batch is resumed from it (--force to select again)")
        return 0
    if a.n < 1:
        raise SystemExit("--n must be at least 1")
    cards = load_cards(a.content)[level]
    with_clue = set()  # this batch's own clue file does not count, so --force after drafting picks the same cards
    for f in sorted((Path(a.content) / "clues" / a.lang / level).glob("*.csv")):
        if f.stem != a.batch:
            with_clue |= set(read_ids(f))
    taken = batch_taken(a.review, level, a.batch)
    left = [c for c in cards if c["id"] not in with_clue and c["id"] not in taken]
    if not left:
        print(f"{level}: every base card has an {a.lang} clue or is in a batch; nothing to select")
        return 2
    picked = select_batch(left, a.n, number)
    write_csv(folder / "selection.csv", SELECTION_COLUMNS, [dict(c, why="batch") for c in picked])
    write_csv(folder / "drafter-input.csv", DRAFTER_COLUMNS, picked)
    letters = Counter(c["letter"] for c in picked)
    print(f"{a.batch}: {len(picked)} of {len(left)} {level} cards without a clue, {len(letters)} letters "
          f"(min {min(letters.values())}, max {max(letters.values())}), "
          f"CONTAINS {sum(c['rule'] == 'CONTAINS' for c in picked)}, "
          f"categories {len({c['category'] for c in picked})}; left after: {len(left) - len(picked)}")
    print(f"wrote {folder / 'selection.csv'} and {folder / 'drafter-input.csv'}; "
          f"clue file: content/clues/{a.lang}/{level}/{a.batch}.csv")
    return 0


def cmd_select(a):
    cards = load_cards(a.content)
    picked = select(cards, a.level, a.n, a.seed, [x for x in (a.extra or "").split(",") if x], parse_stress(a.stress))
    pilot = Path(a.pilot)
    write_csv(pilot / "selection.csv", SELECTION_COLUMNS, [dict(c, why=w) for c, w in picked])
    write_csv(pilot / "drafter-input.csv", DRAFTER_COLUMNS, [c for c, _ in picked])
    print(summary(picked, a.level))
    print(f"wrote {pilot / 'selection.csv'} and {pilot / 'drafter-input.csv'} ({len(picked)} cards)")
    return 0


# ----------------------------------------------------------------------------------------------------- check

def words(text):
    """Lowercase word tokens; possessive 's dropped, hyphenated words also split into their parts."""
    out = []
    for w in WORD.findall(re.sub(r"'[a-z]*", "", text.lower().replace("’", "'"))):
        out.append(w)
        if "-" in w:
            out += w.split("-")
    return out


def stems(word, irregular=None):
    """The word, its simple inflection/derivation bases (-s/-es/-ed/-ing/-er/-ly/-ness/-tion/-ment) and the base of an
    irregular form (went → go; [irregular] defaults to IRREGULAR, the leak check passes IRREGULAR_LEAK)."""
    out = {word} | (IRREGULAR if irregular is None else irregular).get(word, set())
    for suf in SUFFIXES:
        if not word.endswith(suf):
            continue
        base = word[:-len(suf)]
        if suf == "tion":
            out |= {base + "t", base + "te"}  # action → act, creation → create
        if len(base) < 3:
            continue
        out |= {base, base + "e"}
        if base[-1] == base[-2] and base[-1] not in "aeiou":
            out.add(base[:-1])  # running → run
        if base.endswith("i"):
            out.add(base[:-1] + "y")  # happiness → happy, studied → study
        if suf == "ly" and word.endswith(("bly", "ply", "tly")):
            out.add(word[:-1] + "e")  # simply → simple, gently → gentle
    return out


# Copied from tools/content-compiler/.../ClueLeak.kt (PARTICLES, FUNCTION_WORDS); keep in step with it.
COMPILER_PARTICLES = {
    "a", "an", "the", "of", "to", "in", "on", "at", "by", "for", "with", "from", "as", "and", "or", "up", "down",
    "out", "off", "over", "away", "back", "about", "around", "through", "along", "across", "into", "onto",
    "after", "upon", "one", "oneself", "someone", "something", "it", "be", "is",
}
COMPILER_CLUE_FREE = COMPILER_PARTICLES | {
    "but", "not", "are", "was", "were", "has", "had", "have", "can", "will", "his", "her", "its", "our", "you",
    "your", "who", "what", "that", "this", "these", "those", "when", "where", "which", "there", "than", "then",
    "some", "any", "all", "each", "very", "too", "more", "most",
}


def _compound(a, b):
    """True when the ≥ 4-letter [a] starts or ends [b] with ≥ 3 letters left over."""
    return len(a) >= 4 and len(b) - len(a) >= 3 and (b.startswith(a) or b.endswith(a))


def leaks(answer, pos, clue, function_words):
    """Leak details of [clue] for [answer]: the answer, its family or compound parts; for multi-word answers every
    part (a phrasal verb's particle too, an idiom's particles not). Particles and the clue words that never leak
    mirror the content compiler (ClueLeak.kt), so check fails on everything the compiler fails on."""
    parts = answer.lower().split()
    if len(parts) > 1:
        parts = [p for p in parts if pos == PHRASAL or p not in COMPILER_PARTICLES]
    found = []
    multi_idiom = len(answer.split()) > 1 and pos != PHRASAL
    clue_words = [w for w in words(clue) if not multi_idiom or w not in COMPILER_CLUE_FREE]
    for part in parts:
        part_stems = stems(part, IRREGULAR_LEAK)
        for w in clue_words:
            w_stems = stems(w, IRREGULAR_LEAK)
            if part in function_words or len(part) < 3:
                hit = w == part or part in IRREGULAR_LEAK.get(w, ())  # "gone" ~ GO
            else:
                hit = bool(part_stems & w_stems) or any(
                    _compound(s, t) or _compound(t, s) for s in part_stems for t in w_stems)
            if hit:
                found.append(f"'{w}' ~ {part.upper()}")
    return sorted(set(found))


UK_EXCEPT = {
    "our": {"our", "your", "four", "hour", "pour", "tour", "flour", "sour", "detour", "devour", "scour", "contour",
            "dour", "amour", "velour", "downpour"},
    "ise": {"rise", "wise", "otherwise", "likewise", "clockwise", "advise", "advertise", "exercise", "surprise",
            "promise", "compromise", "premise", "enterprise", "revise", "supervise", "televise", "devise", "despise",
            "disguise", "expertise", "franchise", "merchandise", "noise", "poise", "praise", "raise", "arise",
            "cruise", "bruise", "concise", "precise", "paradise", "chastise", "excise", "demise", "anise", "porpoise",
            "tortoise", "turquoise", "guise", "comprise", "improvise", "sunrise", "moonrise", "incise", "treatise",
            "fundraise", "uprise", "malaise", "reprise", "chemise", "circumcise", "valise"},
    "ogue": {"vogue", "rogue", "brogue", "synagogue", "demagogue"},
}


# Whole-word UK -> US pairs the suffix rules below cannot derive (GREY/GRAY, PRACTISE is not PRACTIZE).
UK_US_WORDS = {
    "grey": "gray", "greys": "grays", "practise": "practice", "practised": "practiced", "practising": "practicing",
    "programme": "program", "programmes": "programs", "jewellery": "jewelry", "pyjamas": "pajamas",
    "moustache": "mustache", "plough": "plow", "cheque": "check", "cheques": "checks", "kerb": "curb",
    "travelled": "traveled", "travelling": "traveling", "traveller": "traveler", "travellers": "travelers",
    "cancelled": "canceled", "cancelling": "canceling", "licence": "license", "defence": "defense",
    "offence": "offense", "judgement": "judgment", "ageing": "aging", "sceptical": "skeptical",
    "aluminium": "aluminum", "woollen": "woolen", "manoeuvre": "maneuver", "enrol": "enroll", "fulfil": "fulfill",
    "labelled": "labeled", "labelling": "labeling", "modelled": "modeled", "modelling": "modeling",
    "fuelled": "fueled", "fuelling": "fueling", "levelled": "leveled", "signalled": "signaled",
    "jeweller": "jeweler", "licenced": "licensed", "lasagne": "lasagna", "tyre": "tire", "tyres": "tires",
}


def _our_ise_to_us(cand):
    """US form of one -our / -ise candidate, or None (common US exceptions kept)."""
    if cand.endswith("our") and cand not in UK_EXCEPT["our"] and len(cand) > 4:
        return cand[:-3] + "or"
    if cand.endswith("ise") and cand not in UK_EXCEPT["ise"] and len(cand) > 5:
        return cand[:-3] + "ize"
    return None


def to_us(word):
    """US spelling of one lower-case word under the spelling check's UK -> US rules; unchanged if none applies.

    Rules: the UK_US_WORDS pairs, -our -> -or, -ise -> -ize, -isation -> -ization, -yse -> -yze, -tre -> -ter,
    -ogue -> -og; -our/-ise also behind a -s/-ed/-ing/-ite/-able/-er ending (COLOURS, ORGANISED, FAVOURITE).
    """
    word = word.lower()
    if word in UK_US_WORDS:
        return UK_US_WORDS[word]
    base = re.sub(r"(s|ed|ing|ite|able|er)$", "", word) if len(word) > 5 else word
    tail = word[len(base):]
    cands = [(word, "", False), (base, tail, False)]
    if tail in ("ed", "ing", "er", "able"):  # ORGANISED -> organise+d; not DISMISS, OASIS, EXQUISITE
        cands.append((base + "e", tail, True))
    for cand, rest, drop_e in cands:
        us = _our_ise_to_us(cand)
        if us is not None:
            return (us[:-1] if drop_e else us) + rest
    if "isation" in word:
        return word.replace("isation", "ization")
    if re.search(r"yse[sd]?$|ysing$", word) and word not in {"analyses", "paralyses"}:
        return re.sub(r"ys(e[sd]?|ing)$", r"yz\1", word)
    if re.search(r"tres?$", word):
        return re.sub(r"tre(s?)$", r"ter\1", word)
    stem = word.rstrip("s")
    if stem.endswith("ogue") and stem not in UK_EXCEPT["ogue"]:
        return stem[:-2] + word[len(stem):]
    return word


def uk_spelling(word):
    """True when the word has a UK spelling under to_us's rules (COLOUR, ORGANISED, GREY)."""
    return to_us(word) != word.lower()


def us_answer(text):
    """An answer or guess with every word in US spelling, so GREY and GRAY compare equal."""
    return re.sub(r"[A-Za-z]+", lambda m: to_us(m.group(0)), text or "")


def norm_clue(clue):
    return re.sub(r"\s+", " ", clue.lower()).strip().rstrip(".")


def check_card(card, clue, *, vocab, function_words, exempt, duplicates):
    """[(check, severity, detail)] for one card's clue."""
    if clue is None or not clue.strip():
        return [("missing", "error", "no clue")]
    out = []
    if len(clue) > MAX_CLUE_LENGTH:
        out.append(("length", "error", f"{len(clue)} > {MAX_CLUE_LENGTH}"))
    for d in leaks(card["answer"], card["pos"], clue, function_words):
        out.append(("leak", "error", d))
    others = sorted(duplicates.get(norm_clue(clue), set()) - {card["id"]})
    if others:
        out.append(("duplicate", "error", "same clue as " + "|".join(others)))
    unknown = []
    for w in words(clue):
        if "-" in w or w in function_words or w in exempt or w in unknown:
            continue
        if not stems(w) & vocab:
            unknown.append(w)
    if unknown:
        allowed = "|".join(DEFINING_LEVELS[card["level"]])
        out.append(("vocabulary", "flag", f"not in {allowed} answers or core: " + " ".join(unknown)))
    starts_to = clue.lower().startswith("to ")
    # A leading "to " would leak the particle of an answer like STICK TO or LIVE UP TO, so those may start bare.
    to_in_answer = "to" in card["answer"].lower().split()
    if card["pos"] in VERB_POS and not starts_to and not to_in_answer:
        out.append(("pos", "flag", "verb clue must start with 'to '"))
    if card["pos"] == "noun" and starts_to:
        out.append(("pos", "flag", "noun clue must not start with 'to '"))
    uk = sorted({w for w in words(clue) if uk_spelling(w)})
    if uk:
        out.append(("spelling", "flag", "UK spelling: " + " ".join(uk)))
    return out


def vocabulary(cards_by_level, level, core=None):
    """Words a clue of [level] may use: answers of its DEFINING_LEVELS + core words tagged with one of them."""
    out = set()
    for lvl in DEFINING_LEVELS[level]:
        for c in cards_by_level[lvl]:
            out |= set(c["answer"].lower().split())
    out |= {w for w, lvl in (core or {}).items() if lvl in DEFINING_LEVELS[level]}
    return out


def cmd_check(a):
    cards = load_cards(a.content)
    index = card_index(cards)
    function_words = read_word_list(FUNCTION_WORDS_FILE)
    exempt = read_word_list(a.exempt)
    try:
        core = read_core_list(a.core, required=True) if a.core else read_core_list(Path(a.content) / CORE_FILE_NAME)
    except ValueError as e:
        print(f"error: {e}", file=sys.stderr)
        return 1
    clues = {lvl: qa_clues.load(Path(a.content) / "cards", a.lang, lvl) for lvl in LEVELS}
    dup = {}
    for lvl in LEVELS:
        groups = defaultdict(set)
        for cid, (clue, _) in clues[lvl].items():
            groups[norm_clue(clue)].add(cid)
        dup[lvl] = groups
    vocab = {lvl: vocabulary(cards, lvl, core) for lvl in LEVELS}
    rows, errors = [], 0
    for cid in read_ids(a.ids or Path(a.pilot) / "selection.csv"):
        card = index.get(cid)
        if card is None:
            rows.append(dict(id=cid, check="missing", severity="error", detail="no such card"))
            errors += 1
            continue
        clue = clues[card["level"]].get(cid, (None, None))[0]
        for check, sev, detail in check_card(card, clue, vocab=vocab[card["level"]], function_words=function_words,
                                             exempt=exempt, duplicates=dup[card["level"]]):
            rows.append(dict(id=cid, check=check, severity=sev, detail=detail))
            errors += sev == "error"
    out = Path(a.pilot) / "auto-checks.csv"
    write_csv(out, CHECK_COLUMNS, rows)
    counts = Counter((r["severity"], r["check"]) for r in rows)
    print(", ".join(f"{s} {c}: {n}" for (s, c), n in sorted(counts.items())) or "no findings")
    print(f"wrote {out}")
    return 1 if errors else 0


# ---------------------------------------------------------------------------------------------- apply-editor

def cmd_apply_editor(a):
    rows = read_csv(Path(a.pilot) / "editor.csv")
    fixes = {r["id"]: r["suggested_clue"].strip() for r in rows if r["verdict"].strip() == "fix"}
    rejects = [r for r in rows if r["verdict"].strip() == "reject"]
    bad = [cid for cid, clue in fixes.items() if not clue]
    applied = set()
    for f in sorted((Path(a.content) / "clues" / a.lang).glob("*/*.csv")):
        with open(f, encoding="utf-8-sig", newline="") as fh:
            reader = csv.DictReader(fh)
            columns, clue_rows = reader.fieldnames, list(reader)
        changed = False
        for r in clue_rows:
            if fixes.get(r["id"]) and r["clue"] != fixes[r["id"]]:
                r["clue"] = fixes[r["id"]]
                changed = True
            if r["id"] in fixes:
                applied.add(r["id"])
        if changed:
            write_csv(f, columns, clue_rows)
    missing = sorted(set(fixes) - applied)
    print(f"applied {len(applied - set(bad))} fix(es)")
    for cid in bad:
        print(f"error: {cid}: fix without suggested_clue")
    for cid in missing:
        print(f"error: {cid}: no clue row in content/clues/{a.lang}")
    print(f"reject ({len(rejects)}) -> redraft:")  # ASCII: Windows consoles are cp125x
    for r in rejects:
        print(f"  {r['id']}: {r['reason']} {r['note']}".rstrip())
    return 1 if bad or missing else 0


# ----------------------------------------------------------------------------------------------- solver-pack

def letter_count(answer):
    return sum(ch != " " for ch in answer)


def word_lengths(answer):
    """Letters per word joined by "+": "GIVE UP" -> "4+2", "JOB" -> "3"."""
    return "+".join(str(len(w)) for w in answer.split())


def contains_position(answer, letter):
    letters = answer.replace(" ", "")
    return next(i + 1 for i in range(1, len(letters)) if letters[i] == letter)


def solver_pack(cards, clues, seed):
    """(solver-input rows, solver-key rows): shuffled with [seed], `n` is the opaque 1-based shuffled index."""
    items = sorted(cards, key=lambda c: c["id"])
    random.Random(seed).shuffle(items)
    inputs, keys = [], []
    for n, c in enumerate(items, start=1):
        position = contains_position(c["answer"], c["letter"]) if c["rule"] == "CONTAINS" else ""
        inputs.append(dict(n=n, clue=clues[c["id"]], letter=c["letter"], rule=c["rule"], position=position,
                           length=letter_count(c["answer"]), words=word_lengths(c["answer"])))
        keys.append(dict(n=n, id=c["id"], answer=c["answer"]))
    return inputs, keys


def key_path(pilot, rnd):
    return Path(pilot) / ("solver-key.csv" if rnd == 1 else f"solver-key-r{rnd}.csv")


def load_clues(content, lang, cards):
    out = {}
    for lvl in {c["level"] for c in cards}:
        for cid, (clue, _) in qa_clues.load(Path(content) / "cards", lang, lvl).items():
            out[cid] = clue
    return out


def inside(path, folder):
    """True when [path] is [folder] or below it (symlinks and .. resolved)."""
    path, folder = Path(path).resolve(), Path(folder).resolve()
    return path == folder or folder in path.parents


def cmd_solver_pack(a):
    index = card_index(load_cards(a.content))
    ids = read_ids(a.only or Path(a.pilot) / "selection.csv")
    cards = [index[cid] for cid in ids]
    clues = load_clues(a.content, a.lang, cards)
    missing = [c["id"] for c in cards if not clues.get(c["id"], "").strip()]
    if missing:
        print("error: no clue for " + " ".join(missing))
        return 1
    inputs, keys = solver_pack(cards, clues, a.seed)
    out = Path(a.out) / "solver-input.csv"
    if inside(out, REPO) or inside(out, Path(a.pilot)):
        print("error: --out must be outside the repository (the solver must not find the key or the cards)")
        return 1
    write_csv(out, SOLVER_COLUMNS, inputs)
    write_csv(key_path(a.pilot, a.round), KEY_COLUMNS, keys)
    print(f"wrote {out} ({len(inputs)} clues) and {key_path(a.pilot, a.round)}")
    return 0


# ----------------------------------------------------------------------------------------------------- score

def norm_answer(text):
    """Like AnswerRules on input: case, spaces and hyphens do not matter."""
    return re.sub(r"[\s\-]+", "", (text or "").upper())


def same_word(guess, answer):
    """True when [guess] is [answer] up to case, spaces, hyphens and UK/US spelling (GREY = GRAY)."""
    return norm_answer(us_answer(guess)) == norm_answer(us_answer(answer))


def rivals(also_fits, answer):
    """The also_fits entries (comma, semicolon or slash separated) that are real rivals: a UK/US spelling variant of
    the answer is the same word, not an ambiguity (CONTENT.md §2 "Spelling variants are not ambiguity")."""
    return [w.strip() for w in re.split(r"[,;/|]", also_fits or "") if w.strip() and not same_word(w, answer)]


def solved(key_rows, output_rows):
    """{card id: (guess1 correct, also_fits has a rival)} for the cards the output answers.

    A guess that differs from the answer only by UK/US spelling is correct: in the game the keys force the answer's
    spelling (PHASE3-PILOT-KIT.md §3); for the same reason such a variant in also_fits is no rival.
    """
    by_n = {r["n"].strip(): r for r in output_rows}
    out = {}
    for k in key_rows:
        r = by_n.get(k["n"])
        if r is not None:
            out[k["id"]] = (same_word(r["guess1"], k["answer"]), bool(rivals(r["also_fits"], k["answer"])))
    return out


def cmd_score(a):
    pilot = Path(a.pilot)
    index = card_index(load_cards(a.content))
    keys = read_csv(key_path(pilot, a.round))
    this = solved(keys, read_csv(a.solver))
    rounds = {a.round: this}
    for rnd in range(1, a.round):  # every earlier round counts for G6, not only round 1
        out = pilot / ("solver-output.csv" if rnd == 1 else f"solver-output-r{rnd}.csv")
        if out.is_file() and key_path(pilot, rnd).is_file():
            rounds[rnd] = solved(read_csv(key_path(pilot, rnd)), read_csv(out))
    editor = {r["id"]: r for r in read_csv(pilot / "editor.csv")} if (pilot / "editor.csv").is_file() else {}
    flags = defaultdict(set)
    if (pilot / "auto-checks.csv").is_file():
        for r in read_csv(pilot / "auto-checks.csv"):
            if r["severity"] == "flag":
                flags[r["id"]].add(r["check"])
    selection = read_ids(pilot / "selection.csv")
    b1 = [cid for cid in selection if index[cid]["level"] == a.level]

    g1_cards = [cid for cid in b1 if cid in this]
    g1 = sum(this[cid][0] for cid in g1_cards)
    g2 = sum(editor.get(cid, {}).get("verdict", "").strip() == "reject" for cid in b1)
    ever = {cid for res in rounds.values() for cid, (ok, _) in res.items() if ok}
    answered = {cid for res in rounds.values() for cid in res}
    g6 = sorted(answered - ever)

    queue = []
    for k in keys:
        cid = k["id"]
        reasons = []
        verdict = editor.get(cid, {}).get("verdict", "").strip()
        if verdict and verdict != "approve":
            reasons.append("editor:" + verdict)
        if cid in this and not this[cid][0]:
            reasons.append("solver:wrong")
        if cid in this and this[cid][1]:
            reasons.append("solver:also_fits")
        reasons += ["flag:" + f for f in sorted(flags[cid])]
        if reasons:
            queue.append(dict(id=cid, reasons="|".join(reasons)))
    queue_file = pilot / ("referee-queue.csv" if a.round == 1 else f"referee-queue-r{a.round}.csv")
    write_csv(queue_file, ["id", "reasons"], sorted(queue, key=lambda r: r["id"]))

    lines = [f"\n## Score round {a.round} ({date.today().isoformat()})\n",
             f"- G1 blind solver top-1 correct ({a.level}, round {a.round}): {g1}/{len(g1_cards)}"
             + ("" if a.round == 1 else " (G1 is measured on round 1)"),
             f"- G2 editor rejects ({a.level}): {g2}/{len(b1)}",
             f"- G6 not solved in any round so far (referee exceptions needed): {len(g6)}"
             + (": " + " ".join(g6) if g6 else ""),
             f"- referee queue: {len(queue)} card(s) -> {queue_file.name}"]  # ASCII: cp125x consoles
    with open(pilot / "gates.md", "a", encoding="utf-8", newline="\n") as fh:
        fh.write("\n".join(lines) + "\n")
    print("\n".join(lines).strip())
    return 0


# ---------------------------------------------------------------------------------------------------- sample

def cmd_sample(a):
    pilot = Path(a.pilot)
    index = card_index(load_cards(a.content))
    clues = qa_clues.load(Path(a.content) / "cards", a.lang, a.level)
    ids = sorted(cid for cid in read_ids(pilot / "selection.csv") if index[cid]["level"] == a.level and cid in clues)
    picked = random.Random(a.seed).sample(ids, min(a.n, len(ids)))
    lines = [f"\n## Owner sample ({a.n} random final {a.level} cards, seed {a.seed})\n",
             "| # | clue | letter | answer | odd? |", "|---|---|---|---|---|"]
    for i, cid in enumerate(picked, start=1):
        c = index[cid]
        letter = c["letter"] if c["rule"] == "STARTS" else f"contains {c['letter']}"
        clue = clues[cid][0].replace("|", "\\|")
        lines.append(f"| {i} | {clue} | {letter} | {c['answer']} |  |")
    with open(pilot / "gates.md", "a", encoding="utf-8", newline="\n") as fh:
        fh.write("\n".join(lines) + "\n")
    print(f"appended {len(picked)} rows to {pilot / 'gates.md'}")
    return 0


# ---------------------------------------------------------------------------------------------------- golden

GOLDEN_COLUMNS = ["id", "level", "clue", "kind"]
GOLDEN_KIND_SIZE = 5
GOLDEN_FROM_LEVEL = 35
HARD_LETTERS = set("QXZYJK")


def golden(selection, cards_by_level, changed, polysemous, seed, level="B1"):
    """Kit §8 golden set → [(card, kind)]. [selection] = selection.csv rows (with "level"), [changed] = ids whose clue
    the editor or referee changed (all kept, any level, as long as they fit the [level] quota of 35), [polysemous] =
    hand-picked ids in priority order (no tool can tell senses apart). The other kinds are seeded picks among
    [level] cards not taken yet; every stress card follows as stress-<LEVEL> unless it is already in as changed."""
    rng = random.Random(seed)
    index = card_index(cards_by_level)
    own = [r["id"] for r in selection if r["level"] == level]
    stress = [r["id"] for r in selection if r["why"].startswith("stress")]
    other_answers = defaultdict(set)
    for lvl, cards in cards_by_level.items():
        for c in cards:
            other_answers[c["answer"]].add(lvl)
    synonym = {cid for cid, why in hard_reasons(cards_by_level[level], other_answers).items()
               if why.startswith("synonym")}
    out, taken = [], set()

    def add(cid, kind):
        out.append((index[cid], kind))
        taken.add(cid)

    pilot_ids = set(own) | set(stress)
    for cid in sorted(set(changed) & pilot_ids, key=lambda i: (i not in own, i))[:15]:
        add(cid, "changed")
    kinds = [
        ("contains", lambda cid: index[cid]["rule"] == "CONTAINS"),
        ("synonym", lambda cid: cid in synonym),
        ("hard-letter", lambda cid: index[cid]["letter"] in HARD_LETTERS),
    ]
    for kind, fits in kinds:
        pool = [cid for cid in own if cid not in taken and fits(cid)]
        for cid in rng.sample(pool, min(GOLDEN_KIND_SIZE, len(pool))):
            add(cid, kind)
    for cid in polysemous:
        if cid not in own:
            print(f"warning: --polysemous {cid} is not a {level} pilot card, skipped")
    for cid in [cid for cid in polysemous if cid in own and cid not in taken][:GOLDEN_KIND_SIZE]:
        add(cid, "polysemous")
    rest = [cid for cid in own if cid not in taken]
    need = GOLDEN_FROM_LEVEL - sum(c["id"] in own for c, _ in out)
    for cid in rng.sample(rest, max(0, min(need, len(rest)))):
        add(cid, "random")
    for cid in stress:
        if cid not in taken:
            add(cid, "stress-" + index[cid]["level"])
    return out


def cmd_golden(a):
    pilot = Path(a.pilot)
    cards = load_cards(a.content)
    changed = set(read_ids(pilot / "referee-changed.csv")) if (pilot / "referee-changed.csv").is_file() else set()
    if (pilot / "editor.csv").is_file():
        changed |= {r["id"] for r in read_csv(pilot / "editor.csv") if r["verdict"].strip() == "fix"}
    selection = read_csv(pilot / "selection.csv")
    picked = golden(selection, cards, changed, [x for x in a.polysemous.split(",") if x], a.seed, a.level)
    clues = load_clues(a.content, a.lang, [c for c, _ in picked])
    missing = [c["id"] for c, _ in picked if c["id"] not in clues]
    if missing:
        raise SystemExit("no final clue for " + " ".join(missing))
    rows = [dict(id=c["id"], level=c["level"], clue=clues[c["id"]], kind=k) for c, k in picked]
    write_csv(Path(a.out), GOLDEN_COLUMNS, rows)
    print(", ".join(f"{k} {v}" for k, v in Counter(k for _, k in picked).items()) + f" -> {a.out} ({len(rows)} cards)")
    return 0


# ------------------------------------------------------------------------------------------------------ main

def parser():
    p = argparse.ArgumentParser(description=__doc__.split("\n")[0])
    p.add_argument("--content", default="content")
    p.add_argument("--pilot", default=str(REVIEW_ROOT / "B1-pilot"))
    p.add_argument("--review", default=str(REVIEW_ROOT), help="folder of the pilot and batch folders")
    sub = p.add_subparsers(dest="cmd", required=True)

    s = sub.add_parser("select-batch")
    s.add_argument("--lang", default="en")
    s.add_argument("--level", choices=LEVELS)
    s.add_argument("--n", type=int, default=100)
    s.add_argument("--batch", required=True)
    s.add_argument("--force", action="store_true", help="select again although selection.csv exists")
    s.set_defaults(fn=cmd_select_batch)

    s = sub.add_parser("select")
    s.add_argument("--level", default="B1", choices=LEVELS)
    s.add_argument("--n", type=int, default=100)
    s.add_argument("--seed", type=int, default=1)
    s.add_argument("--extra", default="")
    s.add_argument("--stress", default="")
    s.set_defaults(fn=cmd_select)

    s = sub.add_parser("check")
    s.add_argument("--lang", default="en")
    s.add_argument("--ids", help="ids to check (default <pilot or batch folder>/selection.csv)")
    s.add_argument("--exempt", default="docs/content-review/en/defining-exempt.txt")
    s.add_argument("--core", help=f"core defining-word list (default <content>/{CORE_FILE_NAME})")
    s.add_argument("--batch")
    s.set_defaults(fn=cmd_check)

    s = sub.add_parser("apply-editor")
    s.add_argument("--lang", default="en")
    s.add_argument("--batch")
    s.set_defaults(fn=cmd_apply_editor)

    s = sub.add_parser("solver-pack")
    s.add_argument("--lang", default="en")
    s.add_argument("--only")
    s.add_argument("--out", required=True)
    s.add_argument("--seed", type=int, default=1)
    s.add_argument("--round", type=int, default=1)
    s.add_argument("--batch")
    s.set_defaults(fn=cmd_solver_pack)

    s = sub.add_parser("score")
    s.add_argument("--solver", required=True)
    s.add_argument("--round", type=int, default=1)
    s.add_argument("--level", default="B1", choices=LEVELS)
    s.add_argument("--batch")
    s.set_defaults(fn=cmd_score)

    s = sub.add_parser("sample")
    s.add_argument("--lang", default="en")
    s.add_argument("--level", default="B1", choices=LEVELS)
    s.add_argument("--n", type=int, default=20)
    s.add_argument("--seed", type=int, required=True)
    s.add_argument("--batch")
    s.set_defaults(fn=cmd_sample)

    s = sub.add_parser("golden")
    s.add_argument("--lang", default="en")
    s.add_argument("--level", default="B1", choices=LEVELS)
    s.add_argument("--seed", type=int, required=True)
    s.add_argument("--polysemous", default="", help="comma-separated ids in priority order (hand-picked)")
    s.add_argument("--out", default="docs/content-review/en/golden-set.csv")
    s.set_defaults(fn=cmd_golden)
    return p


BATCH_COMMANDS = ("check", "apply-editor", "solver-pack", "score", "sample")


def apply_batch(a):
    """--batch <LEVEL-nn>: the folder becomes <review>/<batch> and --level the batch's level."""
    if getattr(a, "batch", None) is None or a.cmd not in BATCH_COMMANDS:
        return a
    level, _ = parse_batch(a.batch)
    if Path(a.pilot) != REVIEW_ROOT / "B1-pilot":
        raise SystemExit("give --batch or --pilot, not both")
    a.pilot = str(Path(a.review) / a.batch)
    if hasattr(a, "level"):
        a.level = level
    if not (Path(a.pilot) / "selection.csv").is_file():
        raise SystemExit(f"{a.pilot}/selection.csv not found: run select-batch --batch {a.batch} first")
    return a


def main(argv=None):
    p = parser()
    a = p.parse_args(argv)
    return a.fn(apply_batch(a))


if __name__ == "__main__":
    sys.exit(main())
