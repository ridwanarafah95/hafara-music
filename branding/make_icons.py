"""Hafara Music launcher icons, logo C "Vinyl Play". Run: python branding/make_icons.py"""
from pathlib import Path
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
RES = ROOT / "composeApp/src/androidMain/res"
S = 1024
K = 3
B = S * K
BG1, BG2 = (10, 10, 18), (30, 24, 54)


def grad(c1, c2):
    small = Image.new("RGB", (256, 256))
    sp = small.load()
    for y in range(256):
        for x in range(256):
            t = (x + y) / 510
            sp[x, y] = tuple(int(c1[i] * (1 - t) + c2[i] * t) for i in range(3))
    return small.resize((B, B), Image.BICUBIC).convert("RGBA")


def glyph(scale=1.0, mono=False):
    fx = Image.new("RGBA", (B, B), (0, 0, 0, 0))
    d = ImageDraw.Draw(fx)
    c = B / 2
    sc = scale
    off = -B * 0.03 * sc  # shift left so waves stay centred
    cx = c + off
    r = B * 0.33 * sc
    white = (255, 255, 255, 255)
    if not mono:
        d.ellipse([cx - r, c - r, cx + r, c + r], fill=(24, 24, 32, 255))
        for k in range(6):
            rr = r * (0.92 - k * 0.09)
            d.ellipse([cx - rr, c - rr, cx + rr, c + rr], outline=(55, 55, 75, 255), width=max(1, int(B * 0.004 * sc)))
    m = Image.new("L", (B, B), 0)
    md = ImageDraw.Draw(m)
    md.ellipse([cx - r, c - r, cx + r, c + r], fill=255)
    md.ellipse([cx - r * 0.45, c - r * 1.15, cx + r * 1.55, c + r * 0.85], fill=0)
    lab = Image.new("RGBA", (B, B), white) if mono else grad((0, 220, 200), (150, 70, 255))
    fx.paste(lab, (0, 0), m)
    t = B * 0.12 * sc
    px, py = cx + B * 0.02 * sc, c + B * 0.02 * sc
    d.polygon([(px - t * 0.6, py - t), (px - t * 0.6, py + t), (px + t, py)], fill=white)
    for k, a in enumerate((0.42, 0.50)):
        rr = B * a * sc
        col = white if mono else (0, 220, 200, 255 - k * 80)
        d.arc([cx - rr, c - rr, cx + rr, c + rr], -40, 40, fill=col, width=int(B * 0.022 * sc))
    return fx


def shape(img, kind):
    m = Image.new("L", (B, B), 0)
    md = ImageDraw.Draw(m)
    if kind == "circle":
        md.ellipse([0, 0, B - 1, B - 1], fill=255)
    else:
        md.rounded_rectangle([0, 0, B - 1, B - 1], radius=int(B * 0.23), fill=255)
    out = Image.new("RGBA", (B, B), (0, 0, 0, 0))
    out.paste(img, (0, 0), m)
    return out


def save(img, path, px):
    path.parent.mkdir(parents=True, exist_ok=True)
    img.resize((px, px), Image.LANCZOS).save(path)


bg = grad(BG1, BG2)
fg = glyph(0.62)                 # adaptive: keep inside 66/108 safe zone
mono = glyph(0.62, mono=True)
full = Image.alpha_composite(bg, glyph(0.98))
sq, rd = shape(full, "square"), shape(full, "circle")
stat = glyph(1.15, mono=True)
dens = {"mdpi": 1, "hdpi": 1.5, "xhdpi": 2, "xxhdpi": 3, "xxxhdpi": 4}
for name, k in dens.items():
    m = RES / f"mipmap-{name}"
    save(fg, m / "ic_launcher_foreground.png", int(108 * k))
    save(mono, m / "ic_launcher_monochrome.png", int(108 * k))
    save(sq, m / "ic_launcher.png", int(48 * k))
    save(rd, m / "ic_launcher_round.png", int(48 * k))
    save(stat, RES / f"drawable-{name}" / "ic_stat_spotube.png", int(24 * k))
save(sq, ROOT / "branding/hafara-music-logo.png", S)
print("ok")
