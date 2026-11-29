"""Setzt die rohen Emulator-Screenshots in moderne Store-Bilder (Verlauf, Headline, Geraeterahmen-Schatten).

Aufruf:  python -I store/tools/frame_screenshots.py   (nach capture_screenshots.py)
Foldable: FOLD=square|43|outer setzen -> Ausgabe play-screenshots-fold/<modus>/<lang>:
  square = aufgeklappt 1:1 (2400x2400), 43 = aufgeklappt 4:3 (2400x1800), outer = zugeklappt Aussendisplay 10:16 (1500x2400).
  Eingabe: screenshots-fold (aufgeklappt) bzw. screenshots-fold-outer.
Eingabe: store/graphics/screenshots/<lang>_<n>_<name>.png  (1b_kiko und 1c_widget: von Hand aufnehmen, fehlende Rohbilder werden uebersprungen)
Ausgabe: store/graphics/play-screenshots/<lang>/<n>_<name>.png  (1350x2400, 9:16 wie von Play verlangt)
"""
import os

import numpy as np
from PIL import Image, ImageDraw, ImageFilter, ImageFont

BASE = os.path.join(os.path.dirname(__file__), "..", "graphics")
FOLD = os.environ.get("FOLD", "")
# Modus: (Quellordner, Breite, Hoehe, Screenshot-Breite, Oberkante, Eckenradius)
MODES = {
    "": ("screenshots", 1350, 2400, 880, 470, 80),
    "square": ("screenshots-fold", 2400, 2400, 2000, 420, 60),
    "43": ("screenshots-fold", 2400, 1800, 1650, 380, 60),
    "outer": ("screenshots-fold-outer", 1500, 2400, 960, 450, 80),
}
SRC_DIR, W, H, PW, TOP, RAD = MODES[FOLD]
SRC = os.path.join(BASE, SRC_DIR)
SS = 2

CAPTIONS = {
    "en": {
        "1_home": "Kind words,\none tap away",
        "1b_kiko": "Kiko grows\nwith you",
        "1c_widget": "Kind word of the day\non your home screen",
        "2_emoji": "12 categories,\nalso emoji & symbols",
        "3_share": "Share in any\nmessenger",
        "4_favorites": "Keep your\nfavorites",
        "5_mine": "Add your\nown words",
        "6_settings": "Gentle reminders,\nyour way",
    },
    "de": {
        "1_home": "Nette Worte,\nein Tipp entfernt",
        "1b_kiko": "Kiko wächst\nmit dir",
        "1c_widget": "Dein Wort des Tages\nim Widget",
        "2_emoji": "12 Kategorien,\nauch Emoji & Symbole",
        "3_share": "In jedem Messenger\nteilen",
        "4_favorites": "Behalte deine\nFavoriten",
        "5_mine": "Schreibe deine\neigenen Worte",
        "6_settings": "Sanfte Erinnerungen,\nnach deinem Takt",
    },
}


def gradient(w, h, c_a, c_b):
    ys = np.linspace(0, 1, h)[:, None, None]
    xs = np.linspace(0, 1, w)[None, :, None]
    t = np.clip(0.65 * ys + 0.35 * xs, 0, 1)
    arr = np.array(c_a)[None, None, :] * (1 - t) + np.array(c_b)[None, None, :] * t
    return Image.fromarray(arr.astype("uint8"), "RGB")


def font(size):
    path = os.path.join(os.environ.get("WINDIR", "C:/Windows"), "Fonts")
    for n in ("segoeuib.ttf", "arialbd.ttf"):
        try:
            return ImageFont.truetype(os.path.join(path, n), size)
        except OSError:
            pass
    return ImageFont.load_default()


def frame(shot_path, caption, out_path):
    w, h = W * SS, H * SS
    img = gradient(w, h, (255, 150, 60), (240, 40, 105))
    d = ImageDraw.Draw(img)
    d.multiline_text((90 * SS, 120 * SS), caption, font=font(96 * SS), fill=(255, 255, 255), spacing=14 * SS)
    shot = Image.open(shot_path).convert("RGB")
    pw = PW * SS
    ph = int(shot.height * pw / shot.width)
    shot = shot.resize((pw, ph), Image.LANCZOS)
    mask = Image.new("L", (pw, ph), 0)
    ImageDraw.Draw(mask).rounded_rectangle((0, 0, pw - 1, ph - 1), radius=RAD * SS, fill=255)
    x, y = (w - pw) // 2, TOP * SS
    sh = Image.new("L", (w, h), 0)
    sh.paste(mask.point(lambda v: int(v * 0.45)), (x, y + 30 * SS))
    sh = sh.filter(ImageFilter.GaussianBlur(40 * SS))
    img.paste(Image.new("RGB", (w, h), (90, 10, 40)), (0, 0), sh)
    # heller Rand wie Geraetekante
    edge = Image.new("L", (pw, ph), 0)
    ImageDraw.Draw(edge).rounded_rectangle((0, 0, pw - 1, ph - 1), radius=RAD * SS, outline=255, width=6 * SS)
    img.paste(Image.new("RGB", (pw, ph), (40, 20, 20)), (x, y), edge)
    img.paste(shot, (x, y), mask)
    img.resize((W, H), Image.LANCZOS).save(out_path)


for lang, caps in CAPTIONS.items():
    out_dir = os.path.join(BASE, "play-screenshots-fold" if FOLD else "play-screenshots", *([FOLD] if FOLD else []), lang)
    os.makedirs(out_dir, exist_ok=True)
    for key, cap in caps.items():
        src = os.path.join(SRC, f"{lang}_{key}.png")
        if not os.path.exists(src):  # z. B. 1b_kiko und 1c_widget: von Hand aufgenommen (siehe store/SCREENSHOTS-1.2.1.md)
            print("uebersprungen (Rohbild fehlt):", src)
            continue
        frame(src, cap, os.path.join(out_dir, f"{key}.png"))
print("ok")
