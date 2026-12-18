"""Feature and guess reels built from real app footage (see reel_engine.py for the renderer).

    python3 social_reels.py --footage <dir with en/ and tr/> [--only duel] [--lang tr]

Writes docs/social/reels/<lang>-<name>.mp4. Footage comes from the SocialFootageCapture tests via the
social-footage workflow (draft release `social-footage-raw`). Coordinates are screen px of the 1170 x 2532 captures.
"""

from __future__ import annotations

import argparse
from pathlib import Path

from build import ROOT
from reel_engine import Cam, Caption, Countdown, EndCard, Footage, Ring, Scene, Tap, render

OUT = ROOT / "docs/social/reels"

END = {
    "en": EndCard(
        "Lexi: English Vocabulary Game", ["Free · No ads · Works offline", "iPhone & Android"], "Link in bio"
    ),
    "tr": EndCard(
        "Lexi: İngilizce Kelime Oyunu", ["Ücretsiz · Reklamsız · İnternetsiz", "iPhone ve Android"], "Link profilde"
    ),
}


def t(lang: str, en: str, tr: str) -> str:
    return en if lang == "en" else tr


def L(lang: str, tr, en):  # noqa: N802 - a layout value that differs between the TR and EN screens
    return tr if lang == "tr" else en


def full(at: int = 0) -> Cam:
    return Cam(at)


def zoom(at: int, scale: float, fy: float, ay: float = 1150, fx: float = 585) -> Cam:
    return Cam(at, scale, fx, fy, ay)


GAME_TOP, GAME_SCALE = 440, 0.70  # the game screen with its HUD just below the caption, keys at the bottom


def answer(at: int, scale: float = 0.76) -> Cam:
    """The game screen framed on clue, answer cells and keys, high enough to clear the app's bottom overlay."""
    return Cam(at, scale, 585, 1600, 1250)


def game(at: int, scale: float = GAME_SCALE, anchor: float = 1300) -> Cam:
    """The game screen zoomed about screen y [anchor], which stays where the base framing puts it."""
    return Cam(at, scale, 585, anchor, GAME_TOP + anchor * GAME_SCALE)


# --- Game screen landmarks (screen px) -------------------------------------------------------------------------------

HUD = (40, 50, 1130, 200)
WHEEL = (90, 270, 1080, 1200)
CLUE = (60, 1260, 1110, 1490)
CELLS = (60, 1545, 1110, 1700)
KEYS = (60, 1740, 1110, 2080)
BOTTOM = (60, 2280, 1110, 2450)


# --- Guess the word --------------------------------------------------------------------------------------------------

LEVEL_NOTE = {
    "en": {0: "A2 · warm-up", 1: "B1 · getting there", 2: "B2 · tricky", 3: "C1 · hard", 4: "NAT · good luck"},
    "tr": {0: "A2 · ısınma", 1: "B1 · orta", 2: "B2 · zorlaşıyor", 3: "C1 · zor", 4: "NAT · bol şans"},
}


def guess(lang: str, n: int, footage: Footage) -> tuple[list[Scene], EndCard]:
    clip = footage.get(f"guess{n}")
    m = clip.marks
    intro, extra, reveal, outro = 1400, 800, 700, 1300  # holds: opening, thinking, the typed answer, the end
    scene = Scene(f"guess{n}", 0, holds=[(0, intro)])
    for i in range(5):
        scene.holds.append((scene.scene_ms(m[f"think{i}"] + 900), extra))  # 3.4 s to think in all
        scene.holds.append((scene.scene_ms(m[f"correct{i}"] - 30), reveal))  # the answer stays readable
    scene.holds.append((scene.scene_ms(clip.duration - 40), outro))
    scene.duration = scene.scene_ms(clip.duration)
    cams = [game(0)]
    caps = [
        Caption(
            0,
            t(lang, "Guess the word\nbefore the clock", "Süre bitmeden\nkelimeyi bul"),
            "yellow",
            t(lang, "A2 to Native · how far do you get?", "A2'den ana dile · nereye kadar gidersin?"),
        )
    ]
    downs = []
    rings = [Ring(250, intro - 100, CLUE, t(lang, "The clue", "İpucu"), "yellow")]
    for i in range(5):
        think = scene.scene_ms(m[f"think{i}"]) if i else intro
        typing = scene.scene_ms(m[f"type{i}"])
        correct = scene.scene_ms(m[f"correct{i}"])
        caps.append(Caption(think, f"{i + 1} / 5", "white" if i < 4 else "red", LEVEL_NOTE[lang][i]))
        downs.append(Countdown(typing - 3000, 3))
        cams += [game(think), game(typing - 400, 0.73, 1350), answer(typing + 100)]
        if i < 4:
            cams.append(answer(correct + 250))
    end = scene.duration
    caps.append(
        Caption(
            end - 2300,
            t(lang, "How many did you get?", "Kaç tanesini bildin?"),
            "red",
            t(lang, "Drop your score in the comments", "Skorunu yorumlara yaz"),
        )
    )
    scene.cams, scene.captions, scene.countdowns, scene.rings = sorted(cams, key=lambda c: c.at), caps, downs, rings
    return [scene], END[lang]


# --- Play together ---------------------------------------------------------------------------------------------------

P1_HUD = (225, 50, 662, 252)
P2_HUD = (672, 50, 1118, 252)


def duel(lang: str, footage: Footage) -> tuple[list[Scene], EndCard]:
    a, b = ("Emma", "Leo") if lang == "en" else ("Ayşe", "Can")
    clip = footage.get("duel")
    p1, hand, p2 = clip.marks["p1"], clip.marks["handover"], clip.marks["p2"]
    correct = next(ms for ms, name in clip.sounds if name == "correct")
    return [
        Scene(
            "Home",
            2400,
            cams=[full(), zoom(1000, 0.72, 1130, 1150)],
            captions=[
                Caption(
                    0,
                    t(lang, "Play with a friend", "Arkadaşınla oyna"),
                    "red",
                    t(lang, "One phone · no internet", "Tek telefon · internet yok"),
                )
            ],
            rings=[
                Ring(
                    500,
                    2400,
                    L(lang, (60, 1010, 1110, 1255), (60, 1075, 1110, 1305)),
                    t(lang, "Two players, one phone", "İki kişi, tek telefon"),
                    "red",
                    "below",
                )
            ],
            taps=[Tap(1800, 585, L(lang, 1130, 1190))],
        ),
        Scene(
            "DuelSetup",
            3800,
            wipe="red",
            cams=[zoom(0, 0.70, 830, 1150), zoom(1600, 0.70, 1400, 1250), zoom(2800, 0.66, 1800, 1250)],
            captions=[
                Caption(0, t(lang, "Type your names", "İsimlerinizi yazın"), "yellow"),
                Caption(1600, t(lang, "Pick a level and a time", "Seviye ve süre seçin"), "yellow"),
            ],
            rings=[Ring(200, 1500, (60, 595, 1110, 1070)), Ring(1700, 3000, (60, 1190, 1110, 1640))],
            taps=[Tap(3250, 585, 2340)],
        ),
        Scene(
            "duel",
            correct + 900 - p1,
            start=p1,
            wipe="blue",
            cams=[game(0), answer(correct - p1 - 1400)],
            captions=[
                Caption(
                    0,
                    t(lang, f"{a}'s turn", f"Sıra {a}'da"),
                    "red",
                    t(lang, "Her own wheel, her own clock", "Kendi çarkı, kendi süresi"),
                ),
                Caption(
                    correct - p1,
                    t(lang, "Right answer?", "Doğru mu?"),
                    "blue",
                    t(lang, "Then you keep playing", "Sıra sende kalır"),
                ),
            ],
            rings=[Ring(200, 1500, P1_HUD, None, "red")],
        ),
        Scene(
            "duel",
            p2 - hand,
            start=hand,
            wipe="ink",
            cams=[zoom(0, 0.62, 1266, 1150)],
            captions=[
                Caption(
                    0,
                    t(lang, "Wrong or pass?", "Yanlış ya da pas?"),
                    "yellow",
                    t(lang, "Hand the phone over", "Telefonu arkadaşına ver"),
                )
            ],
            taps=[Tap(p2 - hand - 600, 585, 2240)],
        ),
        Scene(
            "duel",
            clip.duration - p2,
            start=p2,
            wipe="blue",
            cams=[game(0), answer(1700)],
            captions=[
                Caption(
                    0,
                    t(lang, f"Now {b}'s clock runs", f"Şimdi {b}'ın süresi akıyor"),
                    "blue",
                    t(lang, f"{a}'s clock waits", f"{a}'nin süresi bekler"),
                )
            ],
            rings=[Ring(200, 1700, P2_HUD, None, "blue")],
        ),
        Scene(
            "DuelResult",
            3800,
            wipe="yellow",
            cams=[zoom(0, 0.66, 1150, 1200), zoom(1900, 0.70, 700, 1000)],
            captions=[
                Caption(0, t(lang, "Most correct wins", "En çok doğru kazanır"), "yellow"),
                Caption(
                    1900,
                    t(lang, "A tie?", "Eşitlik mi?"),
                    "red",
                    t(lang, "Fewer mistakes wins", "Yanlışı az olan kazanır"),
                ),
            ],
            rings=[
                Ring(300, 1800, L(lang, (60, 610, 1110, 1085), (60, 480, 1110, 975)), None, "yellow"),
                Ring(2100, 3800, L(lang, (50, 425, 1110, 575), (50, 285, 1110, 430)), None, "red"),
            ],
        ),
    ], END[lang]


# --- Missed words go to the notebook ---------------------------------------------------------------------------------


def notebook(lang: str, footage: Footage) -> tuple[list[Scene], EndCard]:
    w = footage.get("wrong")
    nb = footage.get("notebook")
    wrong_at = w.marks["wrong"]
    browse = 1500  # extra time on the list before the word card opens
    detail = nb.marks["state1"] + browse
    return [
        Scene(
            "wrong",
            w.duration,
            cams=[game(0), answer(wrong_at - 200)],
            captions=[
                Caption(0, t(lang, "Don't know a word?", "Kelimeyi bilemedin mi?"), "yellow"),
                Caption(wrong_at + 150, t(lang, "You see the answer", "Doğrusunu görürsün"), "red"),
            ],
            rings=[Ring(wrong_at + 300, w.duration, CELLS, t(lang, "The answer", "Doğru cevap"), "red", "below")],
        ),
        Scene(
            "Result",
            4000,
            wipe="blue",
            cams=[zoom(0, 0.68, 900, 1150), zoom(1800, 0.74, 1530, 1250)],
            captions=[
                Caption(
                    0,
                    t(lang, "It goes into your notebook", "Kelime defterine yazılır"),
                    "blue",
                    t(lang, "Automatically", "Otomatik olarak"),
                )
            ],
            rings=[
                Ring(
                    300,
                    1800,
                    L(lang, (625, 880, 1125, 962), (510, 878, 1125, 958)),
                    t(lang, "Saved", "Kaydedildi"),
                    "blue",
                ),
                Ring(
                    2000,
                    4000,
                    L(lang, (60, 1425, 1110, 1650), (60, 1480, 1110, 1740)),
                    t(lang, "Meaning + example", "Anlam + örnek cümle"),
                    "yellow",
                ),
            ],
        ),
        Scene(
            "notebook",
            nb.duration + browse + 500,
            wipe="yellow",
            holds=[(400, browse)],
            cams=[zoom(0, 0.68, 1150, 1150), zoom(detail, 0.68, 1750, 1150)],
            captions=[
                Caption(
                    0,
                    t(lang, "Your word notebook", "Kelime defterin"),
                    "yellow",
                    t(lang, "Every missed word in one place", "Bilemediğin her kelime burada"),
                ),
                Caption(
                    detail + 300,
                    t(lang, "Learn it for good", "Kalıcı öğren"),
                    "red",
                    t(lang, "It comes back at the right time", "Doğru zamanda tekrar karşına çıkar"),
                ),
            ],
            rings=[
                Ring(
                    150,
                    detail - 350,
                    L(lang, (720, 860, 925, 1990), (720, 855, 925, 2255)),
                    t(lang, "Progress", "İlerleme"),
                    "blue",
                    "below",
                ),
                Ring(
                    detail + 700,
                    nb.duration + browse + 500,
                    (40, 1900, 1130, 2095),
                    None,
                    "yellow",
                ),
            ],
            taps=[Tap(detail - 280, 300, L(lang, 1320, 1430))],
        ),
        Scene(
            "NotebookHard",
            3200,
            wipe="red",
            cams=[zoom(0, 0.70, 700, 1000)],
            captions=[
                Caption(
                    0,
                    t(lang, "Review wheel", "Tekrar çarkı"),
                    "blue",
                    t(lang, "A game made of your own words", "Kendi kelimelerinden bir oyun"),
                )
            ],
            rings=[Ring(300, 3200, L(lang, (55, 775, 1115, 975), (55, 835, 1115, 1010)), None, "yellow")],
            taps=[Tap(2300, 400, L(lang, 876, 925))],
        ),
    ], END[lang]


# --- End-of-game review ----------------------------------------------------------------------------------------------


def review(lang: str, footage: Footage) -> tuple[list[Scene], EndCard]:
    g = footage.get("guess1")
    start = g.marks["type4"] + 400
    return [
        Scene(
            "guess1",
            g.duration - start,
            start=start,
            cams=[answer(0)],
            captions=[Caption(0, t(lang, "Last letter…", "Son harf…"), "yellow")],
        ),
        Scene(
            "Result",
            2600,
            wipe="yellow",
            cams=[zoom(0, 0.72, 450, 760), zoom(1400, 0.72, 520, 760)],
            captions=[
                Caption(
                    0,
                    t(lang, "Then a full review", "Ardından detaylı sonuç"),
                    "red",
                    t(lang, "Score, best streak, time left", "Puan, en iyi seri, kalan süre"),
                )
            ],
            rings=[
                Ring(
                    400,
                    2600,
                    (40, 455, 1130, 830),
                    t(lang, "Correct · wrong · pass", "Doğru · yanlış · pas"),
                    "yellow",
                    "below",
                )
            ],
        ),
        Scene(
            "Result",
            5400,
            wipe="blue",
            cams=[zoom(0, 0.80, 1200, 1100), zoom(1800, 0.80, 1550, 1100), zoom(3500, 0.80, 1900, 1150)],
            captions=[
                Caption(
                    0,
                    t(lang, "Every word, explained", "Her kelime tek tek"),
                    "blue",
                    t(lang, "Meaning + example sentence", "Türkçe anlamı + örnek cümle"),
                ),
                Caption(3500, t(lang, "Hear how it sounds", "Telaffuzunu dinle"), "yellow"),
            ],
            rings=[
                Ring(
                    200,
                    1700,
                    L(lang, (60, 1075, 1110, 1295), (60, 1078, 1110, 1342)),
                    t(lang, "Correct", "Doğru"),
                    "blue",
                ),
                Ring(
                    1900,
                    3400,
                    L(lang, (60, 1428, 1110, 1648), (60, 1480, 1110, 1740)),
                    t(lang, "Wrong", "Yanlış"),
                    "red",
                ),
                Ring(3700, 5400, L(lang, (920, 1822, 1075, 1962), (920, 1935, 1075, 2075)), None, "yellow"),
            ],
            taps=[Tap(4300, 997, L(lang, 1893, 2005))],
        ),
        Scene(
            "Result",
            2800,
            wipe="red",
            cams=[zoom(0, 0.74, 2200, 1350)],
            captions=[
                Caption(
                    0,
                    t(lang, "Play again or share", "Tekrar oyna ya da paylaş"),
                    "red",
                    t(lang, "Missed words wait in your notebook", "Kaçanlar defterinde seni bekler"),
                )
            ],
            rings=[Ring(300, 2800, (45, 2105, 1125, 2315))],
        ),
    ], END[lang]


# --- Daily wheel -----------------------------------------------------------------------------------------------------


def daily(lang: str, footage: Footage) -> tuple[list[Scene], EndCard]:
    g = footage.get("guess2")
    start = g.marks["type1"] - 900
    return [
        Scene(
            "Home",
            2600,
            cams=[full(), zoom(1000, 0.76, 870, 1150)],
            captions=[
                Caption(
                    0,
                    t(lang, "Daily Wheel", "Günün Çarkı"),
                    "yellow",
                    t(lang, "The same 26 words for everyone", "Herkese aynı 26 kelime"),
                )
            ],
            rings=[Ring(400, 2600, L(lang, (60, 765, 1110, 972), (60, 828, 1110, 1045)), None, "yellow")],
            taps=[Tap(2050, L(lang, 930, 915), L(lang, 862, 918))],
        ),
        Scene(
            "guess2",
            g.marks["correct1"] + 900 - start,
            start=start,
            wipe="yellow",
            cams=[game(0), answer(600)],
            captions=[
                Caption(
                    0,
                    t(lang, "One try a day", "Günde tek hak"),
                    "red",
                    t(lang, "Mixed levels, from A1 to Native", "Karışık seviye, A1'den ana dile"),
                )
            ],
        ),
        Scene(
            "ResultDaily",
            2600,
            wipe="blue",
            cams=[zoom(0, 0.72, 450, 760)],
            captions=[Caption(0, t(lang, "Who scored more today?", "Bugün kim daha çok yaptı?"), "blue")],
            rings=[Ring(300, 2600, (40, 60, 1130, 425), None, "yellow")],
        ),
        Scene(
            "ShareCardDaily",
            3000,
            wipe="red",
            cams=[Cam(0, 0.64, 648, 810, 1180), Cam(3000, 0.68, 648, 810, 1180)],
            captions=[
                Caption(
                    0,
                    t(lang, "Share your card", "Kartını paylaş"),
                    "red",
                    t(lang, "No spoilers: the words stay hidden", "Kelimeler gizli, kopya yok"),
                )
            ],
        ),
        Scene(
            "HomeDailyPlayed",
            2600,
            wipe="yellow",
            cams=[zoom(0, 0.76, 870, 1150)],
            captions=[
                Caption(
                    0,
                    t(lang, "A new wheel every day", "Her gün yeni çark"),
                    "yellow",
                    t(lang, "Come back tomorrow", "Yarın yine gel"),
                )
            ],
            rings=[Ring(300, 2600, L(lang, (60, 765, 1110, 972), (60, 828, 1110, 1045)), None, "yellow")],
        ),
        Scene(
            "Stats",
            3000,
            wipe="blue",
            cams=[zoom(0, 0.66, 1200, 1250), zoom(1500, 0.66, 1900, 1150)],
            captions=[
                Caption(
                    0,
                    t(lang, "Keep your streak", "Serini bozma"),
                    "blue",
                    t(lang, "Words learned, accuracy, hard letters", "Öğrenilen kelime, doğruluk, zor harfler"),
                )
            ],
            rings=[
                Ring(300, 1600, (55, 545, 590, 845), None, "yellow"),
                Ring(
                    1600, 3000, (40, 1955, 1130, 2225), t(lang, "Your hardest letters", "En zorlandığın harfler"), "red"
                ),
            ],
        ),
    ], END[lang]


# --- Settings --------------------------------------------------------------------------------------------------------


def settings(lang: str, footage: Footage) -> tuple[list[Scene], EndCard]:
    clue = footage.get("clue")
    rem = footage.get("reminder")
    sheet, other = clue.marks["state1"], clue.marks["state2"]
    rsheet = rem.marks["state1"]
    return [
        Scene(
            "Settings",
            3000,
            cams=[zoom(0, 0.72, 900, 1150)],
            captions=[
                Caption(
                    0,
                    t(lang, "Make it yours", "Sana göre ayarla"),
                    "yellow",
                    t(lang, "Sound · vibration · pronunciation", "Ses · titreşim · telaffuz"),
                )
            ],
            rings=[Ring(300, 3000, L(lang, (40, 640, 1130, 1140), (40, 580, 1130, 1085)), None, "yellow")],
        ),
        Scene(
            "clue",
            clue.duration,
            wipe="blue",
            cams=[zoom(0, 0.70, 1750, 1250)],
            captions=[
                Caption(
                    0,
                    t(lang, "Clues in English or Turkish", "İpucu Türkçe ya da İngilizce"),
                    "blue",
                    t(lang, "Switch any time", "İstediğin an değiştir"),
                )
            ],
            rings=[
                Ring(
                    sheet + 300,
                    clue.duration,
                    L(lang, (55, 1605, 1115, 1810), (55, 1660, 1115, 1865)),
                    t(lang, "Live preview", "Canlı önizleme"),
                    "yellow",
                    "below",
                )
            ],
            taps=[Tap(sheet - 250, 585, L(lang, 2115, 2055)), Tap(other - 250, 585, L(lang, 2010, 2250))],
        ),
        Scene(
            "reminder",
            rem.duration + 600,
            wipe="red",
            cams=[zoom(0, 0.70, 1600, 1250)],
            captions=[
                Caption(
                    0,
                    t(lang, "Daily reminder", "Günlük hatırlatma"),
                    "red",
                    t(lang, "At the time you pick", "Senin seçtiğin saatte"),
                )
            ],
            rings=[
                Ring(
                    rsheet + 400,
                    rsheet + 1800,
                    (55, 1535, 1115, 1700),
                    t(lang, "With a word to learn", "Bildirimde bir kelime"),
                    "yellow",
                    "below",
                ),
                Ring(rsheet + 1800, rem.duration + 600, (55, 1885, 1115, 2065), None, "blue"),
            ],
            taps=[Tap(rsheet - 250, 585, L(lang, 1340, 1282))],
        ),
        Scene(
            "Settings",
            3200,
            wipe="yellow",
            cams=[zoom(0, 0.66, 1900, 1250), zoom(1500, 0.66, 2250, 1250)],
            captions=[
                Caption(
                    0,
                    t(lang, "Your goal, your accent", "Hedefin, aksanın"),
                    "yellow",
                    t(lang, "US or UK pronunciation", "US ya da UK telaffuz"),
                )
            ],
            rings=[
                Ring(
                    200,
                    1600,
                    L(lang, (40, 1415, 1130, 1585), (40, 1360, 1130, 1530)),
                    t(lang, "Daily goal", "Günlük hedef"),
                    "yellow",
                ),
                Ring(
                    1600,
                    3200,
                    L(lang, (40, 2355, 1130, 2525), (40, 2295, 1130, 2465)),
                    t(lang, "Accent", "Aksan"),
                    "blue",
                ),
            ],
        ),
    ], END[lang]


# --- Levels and modes ------------------------------------------------------------------------------------------------


def levels(lang: str, footage: Footage) -> tuple[list[Scene], EndCard]:
    p = footage.get("picker")
    classic, extra = p.marks["state1"], 1200  # extra: more time to read the Classic dialog
    hardcore = p.marks["state2"] + extra
    return [
        Scene(
            "picker",
            classic + 1600,
            holds=[(600, 1600)],
            cams=[zoom(0, 0.62, 1100, 1150)],
            captions=[
                Caption(
                    0,
                    t(lang, "6 levels, many topics", "6 seviye, onlarca konu"),
                    "yellow",
                    t(lang, "From A1 to Native", "A1'den ana dile"),
                )
            ],
            rings=[Ring(300, classic + 1400, (40, 272, 1130, 402), None, "yellow")],
        ),
        Scene(
            "picker",
            p.duration - classic + extra + 600,
            start=classic,
            wipe="red",
            holds=[(900, extra)],
            cams=[zoom(0, 0.72, 1300, 1150)],
            captions=[
                Caption(0, t(lang, "Classic", "Klasik"), "blue", t(lang, "3, 5 or 7 minutes", "3, 5 ya da 7 dakika")),
                Caption(
                    hardcore - classic,
                    "Hardcore",
                    "red",
                    t(lang, "One mistake and it's over", "Tek yanlışta oyun biter"),
                ),
            ],
            rings=[
                Ring(
                    900, hardcore - classic - 300, L(lang, (55, 1385, 1115, 1560), (55, 1420, 1115, 1595)), None, "blue"
                ),
                Ring(
                    hardcore - classic,
                    p.duration - classic + extra + 600,
                    L(lang, (55, 1025, 1115, 1195), (55, 1000, 1115, 1165)),
                    None,
                    "red",
                ),
            ],
            taps=[Tap(hardcore - classic - 250, L(lang, 900, 890), L(lang, 1110, 1080))],
        ),
        Scene(
            "PickerNat",
            2800,
            wipe="ink",
            cams=[zoom(0, 0.62, 1100, 1150)],
            captions=[
                Caption(
                    0,
                    t(lang, "NAT: native level", "NAT: ana dil seviyesi"),
                    "ink",
                    t(lang, "Hard even for native speakers", "Ana dili İngilizce olanları bile zorlar"),
                )
            ],
            rings=[Ring(300, 2800, (925, 268, 1125, 405), None, "red")],
        ),
        Scene(
            "LevelTest",
            3000,
            wipe="blue",
            cams=[game(0)],
            captions=[
                Caption(
                    0,
                    t(lang, "Not sure where to start?", "Nereden başlasam?"),
                    "blue",
                    t(lang, "Take the level test", "Seviye testini çöz"),
                )
            ],
            rings=[Ring(400, 3000, (885, 1255, 1125, 1495), t(lang, "Level test", "Seviye testi"), "yellow")],
        ),
        Scene(
            "LevelTestResult",
            2800,
            wipe="yellow",
            cams=[zoom(0, 0.62, 1266, 1200)],
            captions=[Caption(0, t(lang, "Start at your level", "Seviyenden başla"), "yellow")],
            rings=[Ring(300, 2800, (40, 60, 620, 470), None, "blue")],
            taps=[Tap(2100, 585, 2150)],
        ),
    ], END[lang]


# --- Jokers ----------------------------------------------------------------------------------------------------------


def jokers(lang: str, footage: Footage) -> tuple[list[Scene], EndCard]:
    j = footage.get("joker")
    opened = j.marks["open"]
    step = 1400
    rows = [(40, 1095, 1130, 1365), (40, 1395, 1130, 1612), (40, 1635, 1130, 1912)]  # the cards name themselves
    rings = [
        Ring(opened + 500 + i * step, opened + 500 + (i + 1) * step, r, None, c)
        for i, (r, c) in enumerate(zip(rows, ["blue", "red", "yellow"]))
    ]
    return [
        Scene(
            "joker",
            opened + 500 + 3 * step + 300,
            holds=[(opened + 500, 3 * step)],
            cams=[game(0), game(opened - 700, 0.74, 2300), zoom(opened, 0.72, 1650, 1150)],
            captions=[
                Caption(0, t(lang, "Stuck on a word?", "Takıldın mı?"), "yellow"),
                Caption(
                    opened,
                    t(lang, "Use a joker", "Joker kullan"),
                    "red",
                    t(lang, "It costs a few seconds or points", "Bedeli birkaç saniye ya da puan"),
                ),
            ],
            rings=rings,
            taps=[Tap(opened - 280, 140, 2362)],
        ),
        Scene(
            "ExampleJoker",
            3000,
            wipe="yellow",
            cams=[game(0, 0.76, 1380)],
            captions=[
                Caption(
                    0,
                    t(lang, "Example sentence", "Örnek cümle"),
                    "yellow",
                    t(lang, "A hint, not the answer", "İpucu verir, cevabı söylemez"),
                )
            ],
            rings=[Ring(300, 3000, CLUE, None, "yellow")],
        ),
    ], END[lang]


# --- Exam packs (Turkish only) ---------------------------------------------------------------------------------------


def exams(lang: str, footage: Footage) -> tuple[list[Scene], EndCard]:
    return [
        Scene(
            "Home",
            2400,
            cams=[zoom(0, 0.70, 2000, 1350)],
            captions=[Caption(0, "LGS'ye hazırlık", "blue", "Sınav kelimeleri cebinde")],
            rings=[Ring(300, 2400, (595, 1975, 1120, 2240), None, "yellow")],
            taps=[Tap(1800, 850, 2100)],
        ),
        Scene(
            "ExamPacks",
            3400,
            wipe="blue",
            cams=[zoom(0, 0.70, 800, 1050)],
            captions=[Caption(0, "LGS İngilizce", "yellow", "8. sınıf, ünite ünite")],
            rings=[Ring(300, 3400, (40, 660, 1130, 905), None, "red")],
        ),
    ], END[lang]


REELS = {
    "guess-1": lambda lang, f: guess(lang, 1, f),
    "guess-2": lambda lang, f: guess(lang, 2, f),
    "guess-3": lambda lang, f: guess(lang, 3, f),
    "duel": duel,
    "notebook": notebook,
    "review": review,
    "daily": daily,
    "settings": settings,
    "levels": levels,
    "jokers": jokers,
    "exams": exams,
}
ONLY_TR = {"exams"}


def main() -> None:
    ap = argparse.ArgumentParser()
    ap.add_argument("--footage", type=Path, required=True)
    ap.add_argument("--only", nargs="*")
    ap.add_argument("--lang", choices=["en", "tr"])
    ap.add_argument("--out", type=Path, default=OUT)
    args = ap.parse_args()
    for lang in [args.lang] if args.lang else ["en", "tr"]:
        for i, (name, make) in enumerate(REELS.items()):
            if args.only and name not in args.only or name in ONLY_TR and lang != "tr":
                continue
            footage = Footage(args.footage, lang)  # one per reel: decoded clips take ~1 GB each
            scenes, card = make(lang, footage)
            render(scenes, card, footage, args.out / f"{lang}-{name}.mp4", seed=i + 1)


if __name__ == "__main__":
    main()
