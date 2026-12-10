import contextlib
import csv
import io
import types
import sys
import tempfile
import unittest
from collections import Counter
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import en_pilot as p  # noqa: E402

FUNCTION_WORDS = p.read_word_list(p.FUNCTION_WORDS_FILE)
LETTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
OWNER_LISTED_CORE = {"law", "crime"}  # B1 answers the owner put in the core list (2026-12-10)


def card(cid, answer, level="B1", pos="noun", rule="STARTS", letter=None, category="daily-life", clue_tr="bir şey"):
    return dict(id=cid, answer=answer, level=level, pos=pos, rule=rule, letter=letter or answer[0],
                category=category, clue_tr=clue_tr, example_en=f"An example with {answer.lower()}.")


def fixture_cards():
    """A synthetic content set: 6 B1 cards per letter in 4 categories, one CONTAINS each, one synonym pair."""
    levels = {lvl: [] for lvl in p.LEVELS}
    for i, letter in enumerate(LETTERS):
        for j in range(6):
            rule = "CONTAINS" if j == 5 else "STARTS"
            ans = ("Q" if rule == "CONTAINS" else "") + letter + "WORD" + "X" * j
            levels["B1"].append(card(f"b1-{ans.lower()}", ans, rule=rule, letter=letter,
                                     pos=["noun", "verb", "adj", "noun"][j % 4],
                                     category=["home", "food-drink", "daily-life", "school-work"][(i + j) % 4],
                                     clue_tr=f"tanım {letter} {j}, kelime{i}{j}"))
    for c in levels["B1"]:
        if c["id"] in ("b1-aword", "b1-dword"):
            c["clue_tr"] = c["id"] + " şey, yetenek"
    for lvl in ("A1", "C1", "NAT"):
        for i, letter in enumerate(LETTERS[:10]):
            levels[lvl].append(card(f"{lvl.lower()}-{letter.lower()}word", letter + "WORD", level=lvl,
                                    pos="phrasal" if lvl == "NAT" and i % 3 == 0 else "noun"))
    levels["A1"].append(card("a1-kitchen", "KITCHEN", level="A1"))
    for lvl in levels:
        levels[lvl].sort(key=lambda c: c["id"])
    return levels


class Leaks(unittest.TestCase):
    def leaks(self, answer, clue, pos="noun"):
        return p.leaks(answer, pos, clue, FUNCTION_WORDS)

    def test_family_teach_in_teacher(self):
        self.assertTrue(self.leaks("TEACHER", "a person who helps students teach themselves"))

    def test_compound_young_in_youngster(self):
        self.assertTrue(self.leaks("YOUNGSTER", "a young person"))

    def test_phrasal_parts_give_and_up(self):
        self.assertTrue(self.leaks("GIVE UP", "to give something away", pos="phrasal"))
        self.assertTrue(self.leaks("GIVE UP", "to stop; to put up with nothing", pos="phrasal"))

    def test_clean_clues_pass(self):
        self.assertEqual(self.leaks("YOUNGSTER", "a child or teenager"), [])
        self.assertEqual(self.leaks("GIVE UP", "to stop trying", pos="phrasal"), [])
        self.assertEqual(self.leaks("UNDERSTANDING", "kind and ready to listen when others have a problem"), [])

    def test_family_suffixes(self):
        self.assertTrue(self.leaks("UNDERSTANDING", "able to understand others"))
        self.assertTrue(self.leaks("FRIGHTENED", "frightened and scared"))
        self.assertTrue(self.leaks("HAPPY", "full of happiness"))
        self.assertTrue(self.leaks("CREATE", "the creation of something"))

    def test_idiom_function_words_are_free(self):
        self.assertEqual(self.leaks("PIECE OF CAKE", "something that is very easy to do", pos="idiom"), [])
        self.assertTrue(self.leaks("PIECE OF CAKE", "a sweet cake", pos="idiom"))

    def test_function_word_parts_match_the_compiler(self):
        # Regression (B2-04): the compiler (ClueLeak.kt) checks every answer word but its particles, so "no" in a
        # NO MATTER clue failed the build although check passed. Clue words the compiler skips stay free.
        self.assertTrue(self.leaks("NO MATTER", "said when it makes no difference", pos="phrase"))
        self.assertEqual(self.leaks("MAKE UP YOUR MIND", "to decide, after thinking about your choices",
                                    pos="idiom"), [])


class Checks(unittest.TestCase):
    def check(self, c, clue, vocab=("person", "work", "kind", "make", "plan"), dup=None):
        return {(k, s) for k, s, _ in p.check_card(c, clue, vocab=set(vocab), function_words=FUNCTION_WORDS,
                                                    exempt=set(), duplicates=dup or {})}

    def test_errors(self):
        c = card("b1-occupation", "OCCUPATION")
        self.assertIn(("missing", "error"), self.check(c, ""))
        self.assertIn(("length", "error"), self.check(c, "the kind of work " * 5))
        self.assertIn(("duplicate", "error"),
                      self.check(c, "the kind of work", dup={"the kind of work": {"b1-occupation", "b1-job"}}))

    def test_flags(self):
        self.assertEqual(self.check(card("b1-occupation", "OCCUPATION"), "the kind of work a person does"), set())
        self.assertIn(("vocabulary", "flag"), self.check(card("b1-smooth", "SMOOTH", pos="adj"), "having an even surface"))
        self.assertIn(("pos", "flag"), self.check(card("b1-arrange", "ARRANGE", pos="verb"), "plan something"))
        self.assertIn(("pos", "flag"), self.check(card("b1-job", "JOB"), "to work"))
        self.assertIn(("spelling", "flag"), self.check(card("b1-arrange", "ARRANGE", pos="verb"), "to organise"))

    def test_verb_with_to_in_the_answer_may_skip_the_to_head(self):
        # Regression (B2-06): a leading "to " leaks the particle of STICK TO, so the pos rule cannot ask for it.
        c = card("b2-stick-to", "STICK TO", pos="phrasal")
        self.assertNotIn(("pos", "flag"), self.check(c, "keep following a plan", vocab=("keep", "follow", "plan")))
        self.assertIn(("pos", "flag"), self.check(card("b2-give-up", "GIVE UP", pos="phrasal"), "stop trying",
                                                  vocab=("stop", "try")))

    def test_uk_spelling(self):
        for w in ("colour", "favourite", "organised", "analyse", "centre", "catalogue", "realisation"):
            self.assertTrue(p.uk_spelling(w), w)
        for w in ("your", "hours", "exercise", "surprised", "otherwise", "rogue", "analyses", "street", "gray",
                  "dismiss", "oasis", "exquisite", "uprising", "downpour", "reprise"):
            self.assertFalse(p.uk_spelling(w), w)
        self.assertTrue(p.uk_spelling("grey"))

    def test_to_us(self):
        pairs = {"colour": "color", "colours": "colors", "favourite": "favorite", "organised": "organized",
                 "organising": "organizing", "realisation": "realization", "analyse": "analyze", "centre": "center",
                 "catalogue": "catalog", "grey": "gray", "labelled": "labeled", "practise": "practice", "your": "your", "street": "street"}
        for uk, us in pairs.items():
            self.assertEqual(p.to_us(uk), us, uk)


class Selection(unittest.TestCase):
    def pick(self, seed=1):
        return p.select(fixture_cards(), "B1", 60, seed, ["a1-kitchen"], [("A1", 5), ("C1", 5), ("NAT", 5)])

    def test_same_seed_same_selection(self):
        a = [(c["id"], w) for c, w in self.pick()]
        b = [(c["id"], w) for c, w in self.pick()]
        self.assertEqual(a, b)
        self.assertNotEqual(a, [(c["id"], w) for c, w in self.pick(seed=2)])

    def test_quotas(self):
        picked = self.pick()
        b1 = [c for c, _ in picked if c["level"] == "B1"]
        self.assertEqual(len(b1), 60)
        letters = {letter: sum(c["letter"] == letter for c in b1) for letter in LETTERS}
        self.assertGreaterEqual(min(letters.values()), 2)  # 60 cards over 26 letters
        self.assertIn("a1-kitchen", [c["id"] for c, _ in picked])
        for lvl in ("A1", "C1", "NAT"):
            self.assertEqual(sum(c["level"] == lvl and w.startswith("stress") for c, w in picked), 5, lvl)
        self.assertEqual(sum(c["level"] == "NAT" and c["pos"] == "phrasal" for c, _ in picked), 4)  # all of them
        self.assertEqual(len({c["id"] for c, _ in picked}), len(picked))

    def test_hard_reasons(self):
        cards = fixture_cards()
        hard = p.hard_reasons(cards["B1"], {"BWORD": {"A1", "B1"}})
        self.assertEqual(hard["b1-aword"], "synonym(yetenek)")
        self.assertEqual(hard["b1-dword"], "synonym(yetenek)")
        self.assertEqual(hard["b1-bword"], "multi-level(A1)")
        self.assertNotIn("b1-cword", hard)


class SolverPack(unittest.TestCase):
    def test_input_never_contains_id_or_answer(self):
        cards = [card("b1-occupation", "OCCUPATION", letter="O"),
                 card("b1-arrange", "ARRANGE", pos="verb", rule="CONTAINS", letter="R"),
                 card("nat-give-up", "GIVE UP", level="NAT", pos="phrasal")]
        clues = {"b1-occupation": "the kind of work a person does",
                 "b1-arrange": "to plan and prepare something, like a meeting",
                 "nat-give-up": "to stop trying"}
        inputs, keys = p.solver_pack(cards, clues, seed=1)
        with tempfile.TemporaryDirectory() as tmp:
            out = Path(tmp) / "solver-input.csv"
            p.write_csv(out, p.SOLVER_COLUMNS, inputs)
            text = out.read_text(encoding="utf-8")
            with open(out, encoding="utf-8", newline="") as fh:
                self.assertEqual(next(csv.reader(fh)), p.SOLVER_COLUMNS)
        for c in cards:
            self.assertNotIn(c["id"], text)
            self.assertNotIn(c["answer"].lower(), text.lower())
            self.assertNotIn(c["answer"].replace(" ", "").lower(), text.lower())
        by_id = {k["id"]: next(i for i in inputs if i["n"] == k["n"]) for k in keys}
        self.assertEqual(by_id["b1-arrange"]["position"], 2)
        self.assertEqual(by_id["b1-occupation"]["position"], "")
        self.assertEqual(by_id["nat-give-up"]["length"], 6)
        self.assertEqual(by_id["nat-give-up"]["words"], "4+2")
        self.assertEqual(by_id["b1-occupation"]["words"], "10")
        self.assertEqual(inputs, p.solver_pack(cards, clues, seed=1)[0])

    def test_score_normalises_like_answer_rules(self):
        keys = [dict(n="1", id="nat-give-up", answer="GIVE UP"), dict(n="2", id="b1-job", answer="JOB")]
        out = [dict(n="1", guess1="give-up", also_fits=""), dict(n="2", guess1="work", also_fits="occupation")]
        self.assertEqual(p.solved(keys, out), {"nat-give-up": (True, False), "b1-job": (False, True)})

    def test_score_accepts_uk_us_spelling_variants(self):
        keys = [dict(n="1", id="b1-grey", answer="GREY"), dict(n="2", id="b1-colour", answer="COLOUR"),
                dict(n="3", id="b1-organize", answer="ORGANIZE"), dict(n="4", id="nat-theatre", answer="THEATRE GOER"),
                dict(n="5", id="b1-great", answer="GREAT")]
        out = [dict(n="1", guess1="GRAY", also_fits=""), dict(n="2", guess1="color", also_fits=""),
               dict(n="3", guess1="ORGANISE", also_fits=""), dict(n="4", guess1="theater-goer", also_fits=""),
               dict(n="5", guess1="GRATE", also_fits="")]
        self.assertEqual(p.solved(keys, out), {"b1-grey": (True, False), "b1-colour": (True, False),
                                               "b1-organize": (True, False), "nat-theatre": (True, False),
                                               "b1-great": (False, False)})


class Score(unittest.TestCase):
    def test_runs_on_a_non_utf8_console(self):
        with tempfile.TemporaryDirectory() as tmp:
            pilot, content = Path(tmp) / "pilot", Path(tmp) / "content"
            pilot.mkdir()
            cards = content / "cards" / "B1"
            cards.mkdir(parents=True)
            cols = ["id", "answer", "level", "pos", "rule", "letter", "category", "clue_tr", "example_en"]
            p.write_csv(cards / "x.csv", cols, [card("b1-grey", "GREY"), card("b1-job", "JOB")])
            p.write_csv(pilot / "selection.csv", ["id"], [dict(id="b1-grey"), dict(id="b1-job")])
            p.write_csv(pilot / "solver-key.csv", ["n", "id", "answer"],
                        [dict(n="1", id="b1-grey", answer="GREY"), dict(n="2", id="b1-job", answer="JOB")])
            p.write_csv(pilot / "out.csv", ["n", "guess1", "guess2", "guess3", "confidence", "also_fits"],
                        [dict(n="1", guess1="GRAY", guess2="", guess3="", confidence="high", also_fits=""),
                         dict(n="2", guess1="WORK", guess2="", guess3="", confidence="low", also_fits="")])
            out = io.TextIOWrapper(io.BytesIO(), encoding="cp1254")
            with contextlib.redirect_stdout(out):
                code = p.cmd_score(types.SimpleNamespace(pilot=pilot, content=content, solver=pilot / "out.csv",
                                                         round=1, level="B1"))
            self.assertEqual(code, 0)
            self.assertIn("G1 blind solver top-1 correct (B1, round 1): 1/2", (pilot / "gates.md").read_text("utf-8"))
            self.assertEqual(p.read_csv(pilot / "referee-queue.csv"), [dict(id="b1-job", reasons="solver:wrong")])

    def test_g6_counts_a_card_solved_in_a_middle_round(self):
        # Regression (A2-08): round 3 scoring ignored round 2, so a card missed in round 1 and solved in round 2
        # was still listed as "not solved in any round".
        cols = ["n", "guess1", "guess2", "guess3", "confidence", "also_fits"]

        def guess(n, word):
            return dict(n=n, guess1=word, guess2="", guess3="", confidence="high", also_fits="")

        with tempfile.TemporaryDirectory() as tmp:
            pilot, content = Path(tmp) / "pilot", Path(tmp) / "content"
            pilot.mkdir()
            cards = content / "cards" / "B1"
            cards.mkdir(parents=True)
            cols_c = ["id", "answer", "level", "pos", "rule", "letter", "category", "clue_tr", "example_en"]
            p.write_csv(cards / "x.csv", cols_c, [card("b1-job", "JOB"), card("b1-kid", "KID")])
            p.write_csv(pilot / "selection.csv", ["id"], [dict(id="b1-job"), dict(id="b1-kid")])
            key = ["n", "id", "answer"]
            p.write_csv(pilot / "solver-key.csv", key,
                        [dict(n="1", id="b1-job", answer="JOB"), dict(n="2", id="b1-kid", answer="KID")])
            p.write_csv(pilot / "solver-output.csv", cols, [guess("1", "WORK"), guess("2", "KIN")])
            p.write_csv(pilot / "solver-key-r2.csv", key,
                        [dict(n="1", id="b1-job", answer="JOB"), dict(n="2", id="b1-kid", answer="KID")])
            p.write_csv(pilot / "solver-output-r2.csv", cols, [guess("1", "JOB"), guess("2", "KIN")])
            p.write_csv(pilot / "solver-key-r3.csv", key, [dict(n="1", id="b1-kid", answer="KID")])
            p.write_csv(pilot / "out3.csv", cols, [guess("1", "KIN")])
            with contextlib.redirect_stdout(io.StringIO()):
                p.cmd_score(types.SimpleNamespace(pilot=pilot, content=content, solver=pilot / "out3.csv",
                                                  round=3, level="B1"))
            self.assertIn("(referee exceptions needed): 1: b1-kid", (pilot / "gates.md").read_text("utf-8"))


class Golden(unittest.TestCase):
    def build(self, seed=1, changed=("b1-bword", "c1-aword"), polysemous=("b1-cword", "b1-zzz")):
        cards = fixture_cards()
        for c in cards["B1"]:
            if c["id"] in ("b1-mword", "b1-pword"):  # a synonym pair on answers no other level uses
                c["clue_tr"] = c["id"] + " şey, yetenek"
        selection = [dict(c, why="letter") for c in cards["B1"]] + [dict(cards["A1"][-1], why="extra")]
        selection += [dict(c, why="stress") for lvl in ("A1", "C1", "NAT") for c in cards[lvl][:5]]
        with contextlib.redirect_stdout(io.StringIO()):  # the unknown polysemous id prints a warning
            return selection, p.golden(selection, cards, set(changed), list(polysemous), seed)

    def test_kit_quotas(self):
        selection, out = self.build()
        kinds = [k for _, k in out]
        self.assertEqual(len(out), 50)
        self.assertEqual(len({c["id"] for c, _ in out}), 50)
        self.assertEqual(sum(c["level"] == "B1" for c, _ in out), 35)
        for kind in ("contains", "hard-letter", "random"):
            self.assertGreater(kinds.count(kind), 0, kind)
        self.assertEqual({c["id"] for c, k in out if k == "synonym"}, {"b1-mword", "b1-pword"})
        self.assertEqual([c["id"] for c, k in out if k == "polysemous"], ["b1-cword"])  # unknown id ignored
        self.assertEqual({c["id"] for c, k in out if k == "changed"}, {"b1-bword", "c1-aword"})
        stress = {r["id"] for r in selection if r["why"].startswith("stress")}
        self.assertEqual({c["id"] for c, k in out if k.startswith("stress")}, stress - {"c1-aword"})
        self.assertNotIn("a1-kitchen", [c["id"] for c, _ in out])
        for c, k in out:
            if k == "contains":
                self.assertEqual(c["rule"], "CONTAINS")
            if k == "hard-letter":
                self.assertIn(c["letter"], p.HARD_LETTERS)

    def test_same_seed_same_set(self):
        self.assertEqual([(c["id"], k) for c, k in self.build()[1]], [(c["id"], k) for c, k in self.build()[1]])


class ApplyEditor(unittest.TestCase):
    def test_runs_on_a_non_utf8_console(self):
        with tempfile.TemporaryDirectory() as tmp:
            pilot, clues = Path(tmp) / "pilot", Path(tmp) / "content" / "clues" / "en" / "B1"
            pilot.mkdir()
            clues.mkdir(parents=True)
            p.write_csv(clues / "pilot.csv", ["id", "clue", "example_translation"],
                        [dict(id="b1-job", clue="old", example_translation=""),
                         dict(id="b1-arrange", clue="bad", example_translation="")])
            p.write_csv(pilot / "editor.csv", ["id", "verdict", "suggested_clue", "reason", "note"],
                        [dict(id="b1-job", verdict="fix", suggested_clue="new", reason="AMBIG", note=""),
                         dict(id="b1-arrange", verdict="reject", suggested_clue="", reason="SENSE", note="x")])
            out = io.TextIOWrapper(io.BytesIO(), encoding="cp1254")
            with contextlib.redirect_stdout(out):
                code = p.cmd_apply_editor(types.SimpleNamespace(pilot=pilot, content=Path(tmp) / "content", lang="en"))
            self.assertEqual(code, 0)
            self.assertEqual(p.read_csv(clues / "pilot.csv")[0]["clue"], "new")


class CoreList(unittest.TestCase):
    def write(self, text):
        tmp = tempfile.NamedTemporaryFile("w", suffix=".txt", delete=False, encoding="utf-8", newline="\n")
        tmp.write(text)
        tmp.close()
        self.addCleanup(Path(tmp.name).unlink)
        return tmp.name

    def test_reads_words_levels_and_notes(self):
        path = self.write("# header\n\narea\tA2\nsee\tA1  # irregular forms are not derived\nway\tA1\n")
        self.assertEqual(p.read_core_list(path), {"area": "A2", "see": "A1", "way": "A1"})
        self.assertEqual(p.read_core_list(Path(path).with_name("missing-core.txt")), {})
        with self.assertRaises(ValueError):
            p.read_core_list(Path(path).with_name("missing-core.txt"), required=True)

    def test_rejects_bad_lines(self):
        for text in ("see A1\n", "see\tB1\n", "See\tA1\n", "see\tA1 # one space\n",
                     "way\tA1\nsee\tA1\n", "see\tA1\nsee\tA2\n"):
            with self.assertRaises(ValueError, msg=repr(text)):
                p.read_core_list(self.write(text))

    def test_a1_core_for_every_card_a2_core_from_b1(self):
        levels = {lvl: [] for lvl in p.LEVELS}
        levels["A1"].append(card("a1-shop", "SHOP", level="A1"))
        core = {"see": "A1", "area": "A2"}
        for lvl in ("A1", "A2"):
            self.assertEqual(p.vocabulary(levels, lvl, core), {"shop", "see"}, lvl)
        for lvl in ("B1", "B2", "C1", "NAT"):
            self.assertEqual(p.vocabulary(levels, lvl, core), {"shop", "see", "area"}, lvl)

    def test_core_word_passes_the_vocabulary_check(self):
        levels = {lvl: [] for lvl in p.LEVELS}
        core = {"area": "A2", "see": "A1"}
        b1 = card("b1-zone", "ZONE")
        a2 = card("a2-view", "VIEW", level="A2")

        def flags(c, clue):
            return {k for k, _, _ in p.check_card(c, clue, vocab=p.vocabulary(levels, c["level"], core),
                                                     function_words=FUNCTION_WORDS, exempt=set(), duplicates={})}
        self.assertNotIn("vocabulary", flags(b1, "an area you can see"))
        self.assertNotIn("vocabulary", flags(a2, "what you see"))
        self.assertIn("vocabulary", flags(a2, "an area you can see"))  # A2 core is not for A1-A2 clues

    def test_real_list_is_valid_and_disjoint_from_a1_a2_answers(self):
        repo = Path(__file__).resolve().parents[2]
        core = p.read_core_list(repo / "content" / p.CORE_FILE_NAME)
        self.assertGreater(len(core), 100)
        self.assertEqual(set(core.values()), {"A1", "A2"})
        cards = p.load_cards(repo / "content")
        answers = {w for lvl in ("A1", "A2") for c in cards[lvl] for w in c["answer"].lower().split()}
        self.assertEqual(sorted(set(core) & answers), [])
        self.assertEqual(sorted(set(core) & FUNCTION_WORDS), [])
        self.assertEqual(sorted(w for w in core if p.uk_spelling(w)), [])
        higher = {c["answer"].lower() for lvl in ("B1", "B2", "C1", "NAT") for c in cards[lvl]}
        self.assertEqual(sorted(set(core) & higher - OWNER_LISTED_CORE), [])  # phrasal parts (DIE OUT) are fine
        exempt = p.read_word_list(repo / "docs" / "content-review" / "en" / "defining-exempt.txt")
        self.assertEqual(sorted(set(core) & exempt), [])


class SpellingVariantRivals(unittest.TestCase):
    def test_variant_of_the_answer_is_not_a_rival(self):
        self.assertEqual(p.rivals("GRAY", "GRAY"), [])
        self.assertEqual(p.rivals("grey", "GRAY"), [])
        self.assertEqual(p.rivals("LASAGNE", "LASAGNA"), [])
        self.assertEqual(p.rivals("colour, HUE", "COLOR"), ["HUE"])
        self.assertEqual(p.rivals("DISTORTED", "DECEPTIVE"), ["DISTORTED"])
        self.assertEqual(p.rivals("", "GRAY"), [])
        self.assertEqual(p.rivals("TYRE", "TIRE"), [])

    def test_score_does_not_queue_a_spelling_variant(self):
        keys = [dict(n="1", id="a1-grey", answer="GRAY"), dict(n="2", id="b1-lasagna", answer="LASAGNA"),
                dict(n="3", id="c1-deceptive", answer="DECEPTIVE")]
        out = [dict(n="1", guess1="GREY", also_fits="GRAY"), dict(n="2", guess1="LASAGNA", also_fits="LASAGNE"),
               dict(n="3", guess1="DECEPTIVE", also_fits="DISTORTED")]
        self.assertEqual(p.solved(keys, out), {"a1-grey": (True, False), "b1-lasagna": (True, False),
                                               "c1-deceptive": (True, True)})


class IrregularForms(unittest.TestCase):
    def test_table_is_valid(self):
        lines = [x for x in p.IRREGULAR_FILE.read_text("utf-8").splitlines() if x and not x.startswith("#")]
        self.assertLess(set(p.IRREGULAR_LEAK), set(p.IRREGULAR))
        self.assertEqual(lines, sorted(lines))
        self.assertGreaterEqual(len(lines), 80)
        for form, bases in p.IRREGULAR.items():
            self.assertNotIn(form, bases)
            self.assertNotIn(form, FUNCTION_WORDS)

    def test_rejects_a_bad_line(self):
        with tempfile.TemporaryDirectory() as tmp:
            f = Path(tmp) / "irr.txt"
            for text in ("went go\n", "went\tgo\tleak\n"):
                f.write_text(text, encoding="utf-8")
                with self.assertRaises(ValueError, msg=text):
                    p.read_irregular(f)

    def test_irregular_form_is_in_the_vocabulary(self):
        c = card("b1-journey", "JOURNEY")
        for clue in ("a trip that people made", "where children went", "where people are going"):
            found = {k for k, _, _ in p.check_card(c, clue, vocab={"trip", "where", "person", "make", "child", "go"},
                                                    function_words=FUNCTION_WORDS, exempt=set(), duplicates={})}
            self.assertNotIn("vocabulary", found, clue)

    def test_irregular_form_leaks(self):
        self.assertTrue(p.leaks("CHILD", "noun", "one of the children", FUNCTION_WORDS))
        self.assertTrue(p.leaks("GO OUT", "phrasal", "to have gone to a party", FUNCTION_WORDS))
        self.assertEqual(p.leaks("WORSE", "adj", "more bad than before", FUNCTION_WORDS), [])
        self.assertEqual(p.leaks("LIFE", "noun", "the time during which someone lives", FUNCTION_WORDS), [])
        self.assertEqual(p.leaks("LEAVE", "verb", "to go away, not right or left", FUNCTION_WORDS), [])
        self.assertEqual(p.leaks("LEAF", "noun", "a tree drops it; it leaves the branch", FUNCTION_WORDS), [])
        self.assertIn("left", p.IRREGULAR)  # still counts for the vocabulary


class Batch(unittest.TestCase):
    def setUp(self):
        tmp = tempfile.TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        self.root = Path(tmp.name)
        self.content, self.review = self.root / "content", self.root / "review"
        cols = ["id", "answer", "letter", "rule", "pos", "clue_tr", "example_en", "category"]
        p.write_csv(self.content / "cards" / "B1" / "x.csv", cols, fixture_cards()["B1"])  # 156 cards
        p.write_csv(self.content / "clues" / "en" / "B1" / "pilot.csv", ["id", "clue", "example_translation"],
                    [dict(id="b1-aword", clue="a clue", example_translation="")])
        p.write_csv(self.review / "B1-pilot" / "selection.csv", ["id", "level"],
                    [dict(id="b1-bword", level="B1"), dict(id="a1-aword", level="A1")])

    def run_cmd(self, *argv):
        with contextlib.redirect_stdout(io.StringIO()) as out:
            code = p.main(["--content", str(self.content), "--review", str(self.review), *argv])
        return code, out.getvalue()

    def ids(self, batch):
        return p.read_ids(self.review / batch / "selection.csv")

    def test_selects_cards_without_clue_and_not_in_another_batch(self):
        self.assertEqual(self.run_cmd("select-batch", "--level", "B1", "--n", "40", "--batch", "B1-01")[0], 0)
        first = self.ids("B1-01")
        self.assertEqual(len(first), 40)
        self.assertNotIn("b1-aword", first)  # has a clue
        self.assertNotIn("b1-bword", first)  # in the pilot selection
        self.assertTrue((self.review / "B1-01" / "drafter-input.csv").is_file())
        self.run_cmd("select-batch", "--n", "40", "--batch", "B1-02")
        self.assertEqual(set(first) & set(self.ids("B1-02")), set())

    def test_deterministic_and_resumable(self):
        self.run_cmd("select-batch", "--n", "40", "--batch", "B1-01")
        first = self.ids("B1-01")
        self.run_cmd("select-batch", "--n", "40", "--batch", "B1-01")  # exists: kept as it is
        self.assertEqual(self.ids("B1-01"), first)
        self.run_cmd("select-batch", "--n", "40", "--batch", "B1-01", "--force")
        self.assertEqual(self.ids("B1-01"), first)
        p.write_csv(self.content / "clues" / "en" / "B1" / "B1-01.csv", ["id", "clue", "example_translation"],
                    [dict(id=cid, clue="drafted", example_translation="") for cid in first])
        self.run_cmd("select-batch", "--n", "40", "--batch", "B1-01", "--force")  # after drafting: same cards
        self.assertEqual(self.ids("B1-01"), first)

    def test_balanced_letters_categories_and_rules(self):
        cards = fixture_cards()["B1"]
        picked = p.select_batch(cards, 52, seed=1)
        letters = Counter(c["letter"] for c in picked)
        self.assertEqual(set(letters.values()), {2})  # 6 per letter in the pool → 2 of each in a third
        cats = Counter(c["category"] for c in picked)
        self.assertLessEqual(max(cats.values()) - min(cats.values()), 2)
        self.assertAlmostEqual(sum(c["rule"] == "CONTAINS" for c in picked), 52 / 6, delta=2)
        self.assertEqual([c["id"] for c in picked], [c["id"] for c in p.select_batch(cards, 52, seed=1)])

    def test_small_remainder_joins_the_batch(self):
        cards = fixture_cards()["B1"][:110]
        self.assertEqual(len(p.select_batch(cards, 100, seed=1)), 110)
        self.assertEqual(len(p.select_batch(cards, 80, seed=1)), 80)

    def test_level_and_name_are_checked(self):
        for argv in (["--batch", "B1-1"], ["--batch", "X1-01"], ["--level", "A2", "--batch", "B1-01"],
                     ["--n", "0", "--batch", "B1-01"]):
            with self.assertRaises(SystemExit, msg=argv):
                self.run_cmd("select-batch", *argv)

    def test_batch_sets_folder_and_level(self):
        self.run_cmd("select-batch", "--n", "40", "--batch", "B1-01")
        a = p.apply_batch(p.parser().parse_args(["--review", str(self.review), "score", "--solver", "x",
                                                 "--batch", "B1-01"]))
        self.assertEqual((Path(a.pilot), a.level), (self.review / "B1-01", "B1"))
        with self.assertRaises(SystemExit):  # no selection yet
            p.apply_batch(p.parser().parse_args(["--review", str(self.review), "check", "--batch", "B1-07"]))
        with self.assertRaises(SystemExit):  # --pilot and --batch together
            p.apply_batch(p.parser().parse_args(["--review", str(self.review), "--pilot", "x", "check",
                                                 "--batch", "B1-01"]))
        pilot = p.apply_batch(p.parser().parse_args(["check"]))
        self.assertEqual(Path(pilot.pilot), p.REVIEW_ROOT / "B1-pilot")  # the pilot keeps working

    def test_solver_pack_refuses_a_folder_in_the_repo(self):
        self.assertTrue(p.inside(p.REPO / "build" / "x" / "solver-input.csv", p.REPO))
        self.assertFalse(p.inside(Path(tempfile.gettempdir()) / "lexi-blind" / "solver-input.csv", p.REPO))
        with contextlib.redirect_stdout(io.StringIO()) as out:
            code = p.main(["solver-pack", "--out", str(p.REPO / "build" / "lexi-blind")])
        self.assertEqual(code, 1)
        self.assertIn("outside the repository", out.getvalue())
        self.assertFalse((p.REPO / "build" / "lexi-blind").exists())


if __name__ == "__main__":
    unittest.main()
