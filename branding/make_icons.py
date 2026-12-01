"""Hafara Music launcher icons, logo E "Gelombang H" (letter H whose crossbar is a sound wave).
Run: python branding/make_icons.py  (then branding/in_app_images.py)"""
from pathlib import Path
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
RES = ROOT / "composeApp/src/androidMain/res"
IOS = ROOT / "iosApp/iosApp/Assets.xcassets/AppIcon.appiconset"
S = 1024
K = 3
B = S * K
MINT_TOP, MINT_BOT = (46, 230, 214), (20, 184, 166)
INK = (15, 11, 34, 255)
NIGHT_TOP, NIGHT_BOT = (32, 26, 64), (12, 9, 26)


def vgrad(c1, c2):
    small = Image.new("RGB", (4, 256))
    sp = small.load()
    for y in range(256):
        t = y / 255
        for x in range(4):
            sp[x, y] = tuple(int(c1[i] * (1 - t) + c2[i] * t) for i in range(3))
    return small.resize((B, B), Image.BICUBIC).convert("RGBA")


def glyph(scale=1.0, color=INK):
    """The H + wave mark, drawn on a 200-unit grid centred in the canvas."""
    fx = Image.new("RGBA", (B, B), (0, 0, 0, 0))
    d = ImageDraw.Draw(fx)
    u = B / 200 * scale
    o = B / 2 - 100 * u

    def rr(x, y, w, h):
        d.rounded_rectangle([o + x * u, o + y * u, o + (x + w) * u, o + (y + h) * u], radius=min(w, h) * u / 2, fill=color)

    rr(46, 44, 24, 112)
    rr(130, 44, 24, 112)
    for x, y, h in ((78, 88, 24), (90, 72, 56), (102, 80, 40), (114, 92, 16)):
        rr(x, y, 8, h)
    return fx


def shape(img, kind):
    m = Image.new("L", (B, B), 0)
    md = ImageDraw.Draw(m)
    if kind == "circle":
        md.ellipse([0, 0, B - 1, B - 1], fill=255)
    elif kind == "square":
        md.rounded_rectangle([0, 0, B - 1, B - 1], radius=int(B * 0.23), fill=255)
    else:
        md.rectangle([0, 0, B - 1, B - 1], fill=255)
    out = Image.new("RGBA", (B, B), (0, 0, 0, 0))
    out.paste(img, (0, 0), m)
    return out


def save(img, path, px, rgb=False):
    path.parent.mkdir(parents=True, exist_ok=True)
    im = img.resize((px, px), Image.LANCZOS)
    (im.convert("RGB") if rgb else im).save(path)


white = (255, 255, 255, 255)
mint = vgrad(MINT_TOP, MINT_BOT)
full = Image.alpha_composite(mint, glyph(1.0))
fg = glyph(0.66)                       # adaptive: inside the 66/108 safe zone
mono = glyph(0.66, white)
sq, rd = shape(full, "square"), shape(full, "circle")
stat = glyph(1.25, white)
dens = {"mdpi": 1, "hdpi": 1.5, "xhdpi": 2, "xxhdpi": 3, "xxxhdpi": 4}
for name, k in dens.items():
    m = RES / f"mipmap-{name}"
    save(fg, m / "ic_launcher_foreground.png", int(108 * k))
    save(mono, m / "ic_launcher_monochrome.png", int(108 * k))
    save(sq, m / "ic_launcher.png", int(48 * k))
    save(rd, m / "ic_launcher_round.png", int(48 * k))
    save(stat, RES / f"drawable-{name}" / "ic_stat_hafara.png", int(24 * k))
save(sq, ROOT / "branding/hafara-music-logo.png", S)

# iOS: full-bleed (iOS rounds the corners itself); dark + tinted variants.
save(full, IOS / "app-icon-1024.png", S, rgb=True)
dark = Image.alpha_composite(vgrad(NIGHT_TOP, NIGHT_BOT), glyph(1.0, (46, 230, 214, 255)))
save(dark, IOS / "app-icon-1024-dark.png", S, rgb=True)
tinted = Image.alpha_composite(Image.new("RGBA", (B, B), (0, 0, 0, 255)), glyph(1.0, white))
save(tinted, IOS / "app-icon-1024-tinted.png", S, rgb=True)

# Desktop (Windows / Linux / macOS packages): rounded square with a small margin.
DESK = ROOT / "composeApp/icons/stable"
desk = Image.new("RGBA", (B, B), (0, 0, 0, 0))
inset = int(B * 0.06)
desk.paste(sq.resize((B - 2 * inset, B - 2 * inset), Image.LANCZOS), (inset, inset))
d512 = desk.resize((512, 512), Image.LANCZOS)
d512.save(DESK / "icon.png")
desk.resize((256, 256), Image.LANCZOS).save(DESK / "icon.ico", sizes=[(16, 16), (24, 24), (32, 32), (48, 48), (64, 64), (128, 128), (256, 256)])
desk.resize((1024, 1024), Image.LANCZOS).save(DESK / "icon.icns")

# Android TV launcher banner (320x180 dp, drawn at xhdpi 640x360): dark card, logo + name.
from PIL import ImageFont
bw, bh = 640, 360
banner = Image.new("RGBA", (bw, bh), (15, 21, 25, 255))
logo = sq.resize((200, 200), Image.LANCZOS)
banner.paste(logo, (60, 80), logo)
bd = ImageDraw.Draw(banner)
font_path = ROOT / "composeApp/src/commonMain/composeResources/font"
fonts = sorted(font_path.glob("*Bold*.ttf")) if font_path.exists() else []
font = ImageFont.truetype(str(fonts[0]), 96) if fonts else ImageFont.load_default()
bd.text((290, 180), "hafara", font=font, fill=(232, 238, 242, 255), anchor="lm")
banner.save(RES / "drawable-xhdpi" / "hafara_tv_banner.png")
print("ok")
