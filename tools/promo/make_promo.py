#!/usr/bin/env python3
"""Kind Words promo (15 s, 1080x1920, 30 fps). Usage: python3 make_promo.py [outdir]
Needs: Pillow, numpy, ffmpeg. Output: <outdir>/kindwords-promo-15s.mp4"""
import math, subprocess, sys, os, wave
import numpy as np
from PIL import Image, ImageDraw, ImageFont, ImageFilter

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, "../../app/src/main/res/drawable-nodpi")
OUT = sys.argv[1] if len(sys.argv) > 1 else os.path.join(HERE, "../../dist")
os.makedirs(OUT, exist_ok=True)
W, H, FPS, DUR = 1080, 1920, 30, 15
N = FPS * DUR
ROSE, ORANGE, CREAM, DARK = (214, 36, 95), (232, 89, 12), (255, 248, 245), (43, 26, 23)
PINK_C, ORANGE_C = (255, 221, 228), (255, 226, 208)
FB = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
FR = "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"
EMO = "/usr/share/fonts/truetype/noto/NotoColorEmoji.ttf"
_fc = {}
def font(p, s):
    if (p, s) not in _fc: _fc[(p, s)] = ImageFont.truetype(p, s)
    return _fc[(p, s)]
def clamp(x, a=0.0, b=1.0): return max(a, min(b, x))
def ease(x): x = clamp(x); return 1 - (1 - x) ** 3
def back(x):
    x = clamp(x); c = 1.70158; return 1 + (c + 1) * (x - 1) ** 3 + c * (x - 1) ** 2
def seg(t, a, b): return clamp((t - a) / (b - a))

_ec = {}
def emoji(ch, size):
    if (ch, size) not in _ec:
        im = Image.new("RGBA", (136, 128), (0, 0, 0, 0))
        ImageDraw.Draw(im).text((0, 0), ch, font=ImageFont.truetype(EMO, 109), embedded_color=True)
        _ec[(ch, size)] = im.resize((int(136 * size / 128), size), Image.LANCZOS)
    return _ec[(ch, size)]
KIKO = {k: Image.open(os.path.join(RES, f)).convert("RGBA") for k, f in
        [(1, "kiko_pose1_winken.webp"), (2, "kiko_pose2_herz.webp"), (3, "kiko_pose3_kante.webp"), (4, "kiko_pose4_stift.webp")]}
def kiko(pose, size, bob=0.0, angle=0.0):
    im = KIKO[pose].resize((size, size), Image.LANCZOS)
    return im.rotate(angle, resample=Image.BICUBIC) if angle else im

def paste(base, im, xy, alpha=1.0):
    if alpha < 1:
        im = im.copy(); a = im.getchannel("A").point(lambda v: int(v * alpha)); im.putalpha(a)
    base.alpha_composite(im, (int(xy[0]), int(xy[1]))) if xy[0] >= 0 and xy[1] >= 0 else base.paste(im, (int(xy[0]), int(xy[1])), im)

def text_c(d, cx, y, s, f, fill): 
    w = d.textlength(s, font=f); d.text((cx - w / 2, y), s, font=f, fill=fill)
def wrap(d, s, f, maxw):
    lines, cur = [], ""
    for w in s.split():
        t = (cur + " " + w).strip()
        if d.textlength(t, font=f) <= maxw: cur = t
        else: lines.append(cur); cur = w
    return lines + [cur]
def rr(d, box, r, fill, outline=None, width=2): d.rounded_rectangle(box, r, fill=fill, outline=outline, width=width)

_bg = None
def background(t):
    global _bg
    if _bg is None:
        y = np.linspace(0, 1, H)[:, None, None]; x = np.linspace(0, 1, W)[None, :, None]
        g = (y * 0.75 + x * 0.25)
        a, b = np.array(ROSE, float), np.array(ORANGE, float)
        _bg = (a + (b - a) * g).astype(np.float32)
    shift = math.sin(t * 0.8) * 12
    arr = np.clip(_bg + shift, 0, 255).astype(np.uint8)
    im = Image.fromarray(np.concatenate([arr, np.full((H, W, 1), 255, np.uint8)], 2), "RGBA")
    d = ImageDraw.Draw(im, "RGBA")
    for i in range(7):  # floating soft hearts
        px = (i * 173 + 80) % W; py = H - ((t * (60 + i * 17) + i * 300) % (H + 200)) + 100
        im.alpha_composite(emoji("❤️" if False else "♥", 1) if False else Image.new("RGBA", (1, 1)), (0, 0))
        s = 50 + (i % 3) * 25
        paste(im, emoji("\U0001F497", s), (px, py), 0.18)
    return im

# ---------- phone ----------
PX, PY, PW, PH = 170, 430, 740, 1240
SW, SH = 660, 1160
def phone(t_in, screen):
    sc = ease(t_in)
    lay = Image.new("RGBA", (PW, PH), (0, 0, 0, 0)); d = ImageDraw.Draw(lay)
    rr(d, (0, 0, PW - 1, PH - 1), 90, (30, 20, 22, 255))
    lay.paste(screen, (40, 40), screen)
    sh = Image.new("RGBA", (PW + 120, PH + 120), (0, 0, 0, 0))
    ImageDraw.Draw(sh).rounded_rectangle((60, 90, PW + 60, PH + 90), 90, fill=(0, 0, 0, 90))
    sh = sh.filter(ImageFilter.GaussianBlur(30))
    return lay, sh

def screen_base(title="Kind Words"):
    s = Image.new("RGBA", (SW, SH), CREAM + (255,)); d = ImageDraw.Draw(s)
    d.text((34, 40), title, font=font(FB, 40), fill=ROSE)
    return s, d
def mask_round(s):
    m = Image.new("L", s.size, 0); ImageDraw.Draw(m).rounded_rectangle((0, 0, s.size[0] - 1, s.size[1] - 1), 56, fill=255)
    s.putalpha(m); return s
def button(d, cx, y, label, w=420, press=0.0, fill=ROSE):
    sc = 1 - 0.06 * press; ww = int(w * sc)
    rr(d, (cx - ww // 2, y, cx + ww // 2, y + 90), 45, fill)
    text_c(d, cx, y + 22, label, font(FB, 34), (255, 255, 255))
def chip(d, x, y, label, sel=False, f=None):
    f = f or font(FB, 28); w = d.textlength(label, font=f) + 44
    rr(d, (x, y, x + w, y + 60), 30, ROSE if sel else (255, 255, 255), None if sel else (230, 200, 205), 2)
    d.text((x + 22, y + 13), label, font=f, fill=(255, 255, 255) if sel else DARK); return x + w + 12
def card(s, d, y, h, sentence, alpha=1.0, f=None):
    f = f or font(FB, 44)
    rr(d, (30, y, SW - 30, y + h), 40, PINK_C)
    lines = wrap(d, sentence, f, SW - 140)
    ty = y + (h - len(lines) * 62) // 2
    for ln in lines: text_c(d, SW // 2, ty, ln, f, DARK); ty += 62

S1, S2 = "Ich hab dich lieb, und heute sogar noch ein bisschen mehr als gestern.", "Guten Morgen! Meinen ersten Kaffee trinke ich heute auf dich."

def scene_home(u, t):  # u 0..1
    s, d = screen_base(); x = 34
    for i, c in enumerate(["Alle", "Liebe", "Morgen", "Humor"]): x = chip(d, x, 110, c, sel=(i == 0 if u < .5 else i == 2))
    sw = u > 0.55
    card(s, d, 230, 520, S2 if sw else S1)
    if sw:  # fresh sentence pops in
        k = back(seg(u, .55, .75)); 
    d.text((SW // 2 - 150, 790), "Vorschlag des Tages", font=font(FR, 28), fill=(140, 100, 100))
    press = math.sin(clamp(seg(u, .42, .58)) * math.pi)
    button(d, SW // 2, 860, "Neuer Vorschlag", press=press)
    return s

def scene_share(u, t):
    s, d = screen_base(); 
    card(s, d, 150, 430, S2)
    pop = back(seg(u, .35, .6))
    y = 620
    for i, (lab, fill) in enumerate([("Teilen", ROSE), ("Kopieren", (255, 255, 255)), ("", (255, 255, 255))]):
        x0 = 30 + i * 210
        rr(d, (x0, y, x0 + 190, y + 90), 45, fill, None if fill == ROSE else (230, 200, 205), 2)
        if lab: text_c(d, x0 + 95, y + 24, lab, font(FB, 30), (255, 255, 255) if fill == ROSE else DARK)
    h = emoji("❤️" if u > .4 else "\U0001F90D", int(52 + 24 * math.sin(pop * math.pi) * (1 if u > .4 else 0)))
    s.alpha_composite(h, (30 + 2 * 210 + 95 - h.width // 2, y + 45 - h.height // 2))
    # share sheet
    sy = int(SH - 420 * ease(seg(u, .12, .38)) * (1 - ease(seg(u, .85, 1))))
    if sy < SH:
        rr(d, (0, sy, SW, SH + 60), 44, (255, 255, 255), (230, 215, 215), 2)
        d.text((40, sy + 28), "Teilen mit", font=font(FB, 32), fill=DARK)
        for i, (c, n) in enumerate([((37, 211, 102), "Chat"), ((0, 136, 204), "Messenger"), ((233, 30, 99), "SMS"), ((120, 120, 120), "Mail")]):
            cx = 100 + i * 150; d.ellipse((cx - 50, sy + 100, cx + 50, sy + 200), fill=c)
            text_c(d, cx, sy + 215, n, font(FR, 22), DARK)
    return s

def scene_remind(u, t):
    s, d = screen_base("Erinnerungen")
    d.text((34, 120), "Modus", font=font(FB, 30), fill=DARK)
    x = chip(d, 34, 170, "Zufällig", sel=u < .55); chip(d, x, 170, "Feste Uhrzeiten", sel=u >= .55)
    d.text((34, 270), "Wochentage", font=font(FB, 30), fill=DARK)
    for i, dd in enumerate(["Mo", "Di", "Mi", "Do", "Fr", "Sa", "So"]):
        sel = i < int(1 + u * 7)
        cx = 34 + i * 88; d.ellipse((cx, 330, cx + 76, 406), fill=ROSE if sel else (255, 255, 255), outline=(230, 200, 205), width=2)
        text_c(d, cx + 38, 351, dd, font(FB, 26), (255, 255, 255) if sel else DARK)
    d.text((34, 450), "Zeitfenster  09:00 – 20:00", font=font(FR, 30), fill=DARK)
    d.text((34, 500), "1–3× pro Tag", font=font(FR, 30), fill=(140, 100, 100))
    ny = int(-260 + 330 * back(seg(u, .2, .5)))
    rr(d, (20, ny, SW - 20, ny + 230), 36, (255, 255, 255), (225, 205, 210), 3)
    s.alpha_composite(kiko(1, 80), (44, ny + 20))
    d.text((140, ny + 24), "Kind Words · jetzt", font=font(FB, 26), fill=ROSE)
    d.text((140, ny + 62), "Zeit für ein nettes Wort 💛" if False else "Zeit für ein nettes Wort", font=font(FB, 30), fill=DARK)
    d.text((44, ny + 118), "Du bist mein Lieblingsmensch.", font=font(FR, 28), fill=DARK)
    rr(d, (44, ny + 166, 44 + 170, ny + 214), 24, PINK_C); text_c(d, 44 + 85, ny + 175, "Teilen", font(FB, 26), ROSE)
    return s

def scene_own(u, t):
    s, d = screen_base("Eigene Sätze")
    txt = "Du bringst mich zum Lachen."
    n = int(len(txt) * seg(u, .1, .6))
    rr(d, (30, 120, SW - 30, 260), 30, (255, 255, 255), ROSE, 3)
    d.text((60, 160), txt[:n] + ("|" if int(t * 3) % 2 == 0 and u < .65 else ""), font=font(FR, 34), fill=DARK)
    button(d, SW // 2, 290, "Speichern", w=300, press=math.sin(seg(u, .62, .72) * math.pi))
    items = ["Du bringst mich zum Lachen.", "Danke, dass es dich gibt.", "Ich vermisse dich heute besonders."]
    for i, it in enumerate(items):
        if i == 0 and u < .72: continue
        k = ease(seg(u, .72 + i * .05, .9)) if i == 0 else 1
        yy = 440 + i * 150 + (0 if i else int(30 * (1 - k)))
        rr(d, (30, yy, SW - 30, yy + 124), 30, PINK_C if i == 0 else (255, 255, 255), None if i == 0 else (235, 215, 218), 2)
        lines = wrap(d, it, font(FR, 30), SW - 150)
        d.text((60, yy + 30), lines[0], font=font(FR, 30), fill=DARK)
        d.text((SW - 100, yy + 36), "✎", font=font(FB, 36), fill=ROSE)
    return s

def scene_kiko(u, t):
    s, d = screen_base("Kiko")
    bob = math.sin(t * 5) * 10
    pose = 2 if u > .5 else 1
    s.alpha_composite(kiko(pose, 380), (SW // 2 - 190, int(110 + bob)))
    text_c(d, SW // 2, 520, "Stufe 3 · Kiko", font(FB, 38), DARK)
    xp = 60 + 90 * ease(u); 
    rr(d, (60, 590, SW - 60, 630), 20, (240, 220, 222)); rr(d, (60, 590, 60 + int((SW - 120) * (xp / 150)), 630), 20, ORANGE)
    text_c(d, SW // 2, 645, f"{int(xp)} XP", font(FR, 28), (140, 100, 100))
    fl = emoji("\U0001F525", 70); s.alpha_composite(fl, (SW // 2 - 150, 730))
    d.text((SW // 2 - 60, 735), "5 Tage in Folge", font=font(FB, 34), fill=DARK)
    # widget
    wy = int(880 + 40 * (1 - ease(seg(u, .3, .6))))
    if u > .25:
        rr(d, (60, wy, SW - 60, wy + 220), 40, PINK_C)
        s.alpha_composite(kiko(1, 130), (80, wy + 45))
        d.text((240, wy + 40), "Nettes Wort des Tages", font=font(FB, 26), fill=ROSE)
        d.text((240, wy + 82), "Heute auf dem Startbildschirm", font=font(FR, 24), fill=DARK)
        for i, e in enumerate(["\U0001F504", "\U0001F4E4", "❤️"]): s.alpha_composite(emoji(e, 44), (240 + i * 80, wy + 140))
    return s

SCENES = [  # (start, end, fn, caption lines)
    (1.7, 4.2, scene_home, ("Jeden Tag", "ein nettes Wort")),
    (4.2, 6.4, scene_share, ("Teilen, Kopieren,", "Favoriten")),
    (6.4, 8.6, scene_remind, ("Sanfte", "Erinnerungen")),
    (8.6, 10.7, scene_own, ("Eigene", "Sätze")),
    (10.7, 12.7, scene_kiko, ("Kiko &", "Widget")),
]

def caption(im, lines, u):
    d = ImageDraw.Draw(im); f = font(FB, 92)
    a = ease(seg(u, 0, .18)) * (1 - ease(seg(u, .88, 1)))
    ov = Image.new("RGBA", (W, 300), (0, 0, 0, 0)); od = ImageDraw.Draw(ov)
    for i, ln in enumerate(lines): text_c(od, W // 2, i * 110, ln, f, (255, 255, 255))
    off = int(40 * (1 - ease(seg(u, 0, .2))))
    paste(im, ov, (0, 150 + off), a)

def intro(im, t):
    d = ImageDraw.Draw(im); a = ease(seg(t, 0, .5)) * (1 - ease(seg(t, 1.4, 1.8)))
    k = back(seg(t, 0, .7)); sz = int(520 * k)
    if sz > 10: paste(im, kiko(1, sz, angle=math.sin(t * 8) * 6), (W // 2 - sz // 2, 520 - (sz - 520) // 2), a)
    ov = Image.new("RGBA", (W, 400), (0, 0, 0, 0)); od = ImageDraw.Draw(ov)
    text_c(od, W // 2, 0, "Kind Words", font(FB, 130), (255, 255, 255))
    text_c(od, W // 2, 170, "Sag es mit lieben Worten", font(FR, 50), (255, 235, 240))
    paste(im, ov, (0, 1120 + int(40 * (1 - ease(seg(t, .3, .9))))), a * ease(seg(t, .3, .8)))

def outro(im, t):  # t local 0..2.3
    d = ImageDraw.Draw(im); a = ease(seg(t, 0, .4))
    paste(im, kiko(2, 460, angle=math.sin(t * 6) * 4), (W // 2 - 230, 230 + int(math.sin(t * 5) * 10)), a)
    ov = Image.new("RGBA", (W, 1200), (0, 0, 0, 0)); od = ImageDraw.Draw(ov)
    text_c(od, W // 2, 0, "Kind Words", font(FB, 124), (255, 255, 255))
    feats = ["Deutsch & English", "Vorlesen & Übersetzen", "Ohne Konto, ohne Tracking", "Kostenlos für Android"]
    for i, ft in enumerate(feats):
        k = ease(seg(t, .3 + i * .2, .7 + i * .2)); f = font(FB, 44)
        w = od.textlength(ft, font=f) + 90; y = 190 + i * 110
        pill = Image.new("RGBA", (int(w), 90), (0, 0, 0, 0)); pd = ImageDraw.Draw(pill)
        rr(pd, (0, 0, w - 1, 89), 45, (255, 255, 255, 255)); pd.text((45, 17), ft, font=f, fill=ROSE)
        paste(od if False else ov, pill, (W // 2 - w / 2 + (1 - k) * 80, y), k)
    k = back(seg(t, 1.2, 1.7)); pulse = 1 + .03 * math.sin(t * 9) * seg(t, 1.7, 3)
    cw, ch = int(840 * pulse), int(130 * pulse)
    cta = Image.new("RGBA", (860, 150), (0, 0, 0, 0)); cd = ImageDraw.Draw(cta)
    rr(cd, (430 - cw // 2, 75 - ch // 2, 430 + cw // 2, 75 + ch // 2), 65, (20, 20, 20, 255), (255, 255, 255, 255), 4)
    pd = [(150, 40), (150, 110), (212, 75)]; cd.polygon(pd, fill=(52, 200, 120))
    cd.text((250, 28), "JETZT BEI", font=font(FR, 26), fill=(220, 220, 220)); cd.text((250, 58), "Google Play", font=font(FB, 54), fill=(255, 255, 255))
    paste(ov, cta, (110, 770 + int(50 * (1 - k))), clamp(k))
    ud = ImageDraw.Draw(ov); text_c(ud, W // 2, 940, "play.google.com/store/apps/details?id=app.rpkindwords", font(FR, 29), (255, 235, 240))
    paste(im, ov, (0, 780), a)

def frame(i):
    t = i / FPS; im = background(t)
    if t < 1.8: intro(im, t)
    active = [(a, b, f, c) for a, b, f, c in SCENES if a <= t < b + 0.0001]
    if 1.5 < t < 12.9:
        pin = ease(seg(t, 1.5, 2.2)) * (1 - ease(seg(t, 12.4, 12.9)))
        scr = None; cap = None
        for a, b, f, c in SCENES:
            if a <= t < b:
                u = (t - a) / (b - a); scr = f(u, t); cap = (c, u); break
        if scr is None: scr = Image.new("RGBA", (SW, SH), CREAM + (255,))
        scr = mask_round(scr)
        lay, sh = phone(1, scr)
        ox = int((1 - pin) * 0); oy = int((1 - pin) * 300)
        paste(im, sh, (PX - 60 + 0, PY - 60 + oy), pin * .6)
        paste(im, lay, (PX, PY + oy), pin)
        if cap and t > 1.9: caption(im, cap[0], cap[1])
    if t >= 12.5: outro(im, t - 12.5)
    return im.convert("RGB")

# ---------- music ----------
def music(path):
    sr = 44100; T = DUR; n = sr * T; bpm = 120; beat = 60 / bpm
    L = np.zeros(n); R = np.zeros(n)
    tt = np.arange(n) / sr
    def mix(sig, pan=0.5, g=1.0):
        L[:len(sig)] += sig[:n] * g * (1 - pan) * 2 * .5; R[:len(sig)] += sig[:n] * g * pan * 2 * .5
    nf = lambda m: 440 * 2 ** ((m - 69) / 12)
    chords = [(60, 64, 67), (55, 59, 62), (57, 60, 64), (53, 57, 60)]  # C G Am F
    bass = [36, 43, 45, 41]
    def env(l, a=.01, r=.2):
        e = np.ones(l); na = int(a * sr); nr = int(r * sr)
        e[:na] = np.linspace(0, 1, na); e[-nr:] *= np.linspace(1, 0, nr); return e
    for bar in range(8):
        c = chords[bar % 4]; t0 = bar * 2 * beat
        l = int(2 * beat * sr); idx = int(t0 * sr)
        if idx >= n: break
        l = min(l, n - idx); x = np.arange(l) / sr
        pad = sum(np.sin(2 * np.pi * nf(m) * x) + .5 * np.sin(2 * np.pi * nf(m) * 2 * x + 1) for m in c) * .06
        pad *= env(l, .08, .3); mix_ = np.zeros(n); mix_[idx:idx + l] = pad; mix(mix_, .5)
        bs = np.sin(2 * np.pi * nf(bass[bar % 4]) * x) * env(l, .01, .15) * .30
        for q in range(4):  # offbeat pulse
            lo = int(q * .5 * beat * sr); seg_ = np.zeros(l); hl = int(.4 * beat * sr); seg_[lo:lo + hl] = bs[lo:lo + hl] * np.linspace(1, .2, len(bs[lo:lo + hl]))
            m2 = np.zeros(n); m2[idx:idx + l] = seg_; mix(m2, .5)
        for k in range(8):  # arpeggio 8th notes, pluck
            m = c[k % 3] + (12 if k % 6 >= 3 else 24) ; p = int((t0 + k * beat / 2) * sr)
            if p >= n: break
            ln = int(.45 * sr); ln = min(ln, n - p); xx = np.arange(ln) / sr
            pl = (np.sin(2 * np.pi * nf(m) * xx) + .3 * np.sin(2 * np.pi * nf(m) * 2 * xx)) * np.exp(-xx * 9) * .18
            m3 = np.zeros(n); m3[p:p + ln] = pl; mix(m3, .25 + .5 * (k % 2))
    rng = np.random.default_rng(1)
    for b in range(int(T / beat)):
        p = int(b * beat * sr)
        if b >= 2:
            ln = int(.25 * sr); xx = np.arange(min(ln, n - p)) / sr
            kick = np.sin(2 * np.pi * (50 + 110 * np.exp(-xx * 30)) * xx) * np.exp(-xx * 11) * .6
            k_ = np.zeros(n); k_[p:p + len(kick)] = kick; mix(k_, .5)
        for off in (0, .5):
            p2 = int((b + off) * beat * sr); ln = int(.05 * sr)
            if p2 + ln >= n: continue
            hh = rng.standard_normal(ln) * np.exp(-np.arange(ln) / sr * 80) * (.07 if off else .04)
            h_ = np.zeros(n); h_[p2:p2 + ln] = np.diff(np.concatenate([[0], hh])) * 3; mix(h_, .6)
        if b % 2 == 1 and b >= 4:
            ln = int(.18 * sr); xx = np.arange(min(ln, n - p)) / sr
            cl = rng.standard_normal(len(xx)) * np.exp(-xx * 22) * .22
            c_ = np.zeros(n); c_[p:p + len(cl)] = cl; mix(c_, .5)
    # fade in/out, normalise
    fade = np.minimum(1, tt / .4) * np.minimum(1, (T - tt) / 1.2)
    L *= fade; R *= fade
    pk = max(np.abs(L).max(), np.abs(R).max()); L, R = L / pk * .85, R / pk * .85
    st = (np.stack([L, R], 1) * 32767).astype(np.int16)
    with wave.open(path, "wb") as w: w.setnchannels(2); w.setsampwidth(2); w.setframerate(sr); w.writeframes(st.tobytes())

if __name__ == "__main__":
    wav = os.path.join(OUT, "_music.wav"); music(wav)
    mp4 = os.path.join(OUT, "kindwords-promo-15s.mp4")
    ff = subprocess.Popen(["ffmpeg", "-y", "-loglevel", "error", "-f", "rawvideo", "-pix_fmt", "rgb24", "-s", f"{W}x{H}", "-r", str(FPS),
        "-i", "-", "-i", wav, "-c:v", "libx264", "-pix_fmt", "yuv420p", "-crf", "18", "-preset", "medium", "-c:a", "aac", "-b:a", "192k",
        "-t", str(DUR), "-movflags", "+faststart", mp4], stdin=subprocess.PIPE)
    only = os.environ.get("PREVIEW")
    for i in range(N):
        im = frame(i)
        if only and i in [int(float(x) * FPS) for x in only.split(",")]: im.save(f"/tmp/prev_{i / FPS:.1f}.png")
        ff.stdin.write(im.tobytes())
    ff.stdin.close(); ff.wait(); os.remove(wav); print("OK", mp4)
