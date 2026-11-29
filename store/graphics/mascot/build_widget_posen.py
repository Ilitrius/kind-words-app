# Erzeugt die vier Widget-Posen von Kiko (Platzhalter) aus einer gemeinsamen Formenliste:
#   store/graphics/mascot/widget/kiko_widget_poseN.svg          (Vorlage, im Browser prüfbar)
#   app/src/main/res/drawable/widget_kiko_poseN.xml             (Android VectorDrawable, im Widget genutzt)
# Aufruf (im Repo-Wurzelordner): python store/graphics/mascot/build_widget_posen.py
# Die Posen unterscheiden sich nur dezent (Haltung, Arm, Herz, Augen), damit das Widget ruhig bleibt.
import pathlib, math

ROOT = pathlib.Path(__file__).resolve().parents[3]
SVG_DIR = pathlib.Path(__file__).resolve().parent / "widget"
XML_DIR = ROOT / "app/src/main/res/drawable"

LINE, BODY, BELLY, PINK, TEAL = "#7A2A3D", "#FFC27A", "#FFF1DC", "#F28CA5", "#6EC9D6"
EYE, RING, ROSE, WHITE = "#3A0A1A", "#F2C94C", "#DE1E5A", "#FFFFFF"
OW = 2.0  # Kontur im 100er-Raster


def ellipse(cx, cy, rx, ry):
    return f"M{cx - rx},{cy} a{rx},{ry} 0 1,0 {2 * rx},0 a{rx},{ry} 0 1,0 {-2 * rx},0 z"


def shape(d, fill=None, stroke=None, sw=0, alpha=1.0, cap="round"):
    return dict(d=d, fill=fill, stroke=stroke, sw=sw, alpha=alpha, cap=cap)


def blob(cx, cy, rx, ry, fill, outline=True):
    return shape(ellipse(cx, cy, rx, ry), fill=fill, stroke=LINE if outline else None, sw=OW if outline else 0)


def limb(d, w):
    """Dicke Linie mit Kontur (erst dunkel, dann Körperfarbe)."""
    return [shape(d, stroke=LINE, sw=w + 2 * OW), shape(d, stroke=BODY, sw=w)]


def eyes_open():
    out = []
    for x in (38, 62):
        out += [shape(ellipse(x, 34, 8.5, 8.5), fill=RING), shape(ellipse(x, 34, 6.3, 6.3), fill=EYE),
                shape(ellipse(x - 2, 31.6, 2.3, 2.3), fill=WHITE), shape(ellipse(x + 2.4, 36.4, 1.1, 1.1), fill=WHITE)]
    return out


def eyes_closed():
    return [shape("M30,35 Q38,41 46,35", stroke=EYE, sw=2.6), shape("M54,35 Q62,41 70,35", stroke=EYE, sw=2.6)]


def base(eyes):
    s = []
    s += limb("M62,84 C80,93 97,80 91,60", 9)                       # Schwanz
    s += [blob(34, 88, 8, 5, BODY), blob(66, 88, 8, 5, BODY)]         # Füße
    s += [blob(50, 68, 24, 22, BODY), blob(50, 75, 14, 12.5, BELLY, outline=False)]  # Körper, Bauch
    s += [blob(50, 38, 25, 21, BODY)]                                 # Kopf
    s += [shape(ellipse(30, 46, 4.4, 4.4), fill=PINK, alpha=0.7), shape(ellipse(70, 46, 4.4, 4.4), fill=PINK, alpha=0.7)]
    s += [shape(ellipse(36, 22.5, 1.8, 1.8), fill=TEAL), shape(ellipse(64, 22.5, 1.8, 1.8), fill=TEAL)]
    s += eyes()
    s += [shape("M42,48 Q50,54 58,48", stroke=LINE, sw=2.2)]          # Lächeln
    return s


def hands_rest():
    return [blob(31, 77, 6.5, 5, BODY), blob(69, 77, 6.5, 5, BODY)]


def pose1():   # sitzt, schaut freundlich
    return base(eyes_open) + hands_rest()


def pose2():   # winkt dezent mit der rechten Hand
    return base(eyes_open) + [blob(31, 77, 6.5, 5, BODY)] + limb("M68,72 Q82,66 82,50", 7) + [blob(82, 46, 6.2, 6.2, BODY)]


def pose3():   # hält ein kleines Herz
    heart = "M50,87 C38,78 38,66 46,67 C48,67.4 49.4,68.8 50,70.4 C50.6,68.8 52,67.4 54,67 C62,66 62,78 50,87 Z"
    return base(eyes_open) + [shape(heart, fill=ROSE, stroke=LINE, sw=OW)] + [blob(37, 79, 6, 4.8, BODY), blob(63, 79, 6, 4.8, BODY)]


def pose4():   # blinzelt, ruht
    return base(eyes_closed) + hands_rest()


POSES = [pose1, pose2, pose3, pose4]


def svg(shapes):
    parts = []
    for s in shapes:
        a = [f'd="{s["d"]}"', f'fill="{s["fill"] or "none"}"']
        if s["stroke"]:
            a += [f'stroke="{s["stroke"]}"', f'stroke-width="{s["sw"]}"', f'stroke-linecap="{s["cap"]}"', 'stroke-linejoin="round"']
        if s["alpha"] < 1:
            a.append(f'fill-opacity="{s["alpha"]}"')
        parts.append("  <path " + " ".join(a) + "/>")
    return '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100" width="512" height="512">\n' + "\n".join(parts) + "\n</svg>\n"


def argb(hex_color, alpha=1.0):
    return "#%02X%s" % (round(alpha * 255), hex_color[1:].upper())


def vector(shapes):
    out = ['<?xml version="1.0" encoding="utf-8"?>',
           '<!-- Platzhalter: erzeugt von store/graphics/mascot/build_widget_posen.py, nicht von Hand ändern. -->',
           '<vector xmlns:android="http://schemas.android.com/apk/res/android"',
           '    android:width="96dp" android:height="96dp" android:viewportWidth="100" android:viewportHeight="100">']
    for s in shapes:
        a = [f'android:pathData="{s["d"]}"']
        if s["fill"]:
            a.append(f'android:fillColor="{argb(s["fill"], s["alpha"])}"')
        if s["stroke"]:
            a += [f'android:strokeColor="{argb(s["stroke"])}"', f'android:strokeWidth="{s["sw"]}"',
                  f'android:strokeLineCap="{s["cap"]}"', 'android:strokeLineJoin="round"']
        out.append("    <path\n        " + "\n        ".join(a) + " />")
    out.append("</vector>\n")
    return "\n".join(out)


if __name__ == "__main__":
    SVG_DIR.mkdir(parents=True, exist_ok=True)
    for i, fn in enumerate(POSES, 1):
        shapes = fn()
        (SVG_DIR / f"kiko_widget_pose{i}.svg").write_text(svg(shapes), encoding="utf-8")
        (XML_DIR / f"widget_kiko_pose{i}.xml").write_text(vector(shapes), encoding="utf-8")
        print("pose", i, len(shapes), "Formen")
