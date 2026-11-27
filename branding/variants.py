"""Three Hafara Music logo concepts -> branding/logo-variants.png (and each 1024px PNG)."""
import math
from pathlib import Path
from PIL import Image, ImageDraw, ImageFilter, ImageFont

OUT = Path(__file__).resolve().parent
S = 1024
K = 3  # supersample
B = S * K


def grad(c1, c2, diag=True):
    g = Image.new("RGB", (B, B))
    px = g.load()
    small = Image.new("RGB", (256, 256))
    sp = small.load()
    for y in range(256):
        for x in range(256):
            t = ((x + y) / 510) if diag else y / 255
            sp[x, y] = tuple(int(c1[i] * (1 - t) + c2[i] * t) for i in range(3))
    return small.resize((B, B), Image.BICUBIC).convert("RGBA")


def squircle_mask():
    m = Image.new("L", (B, B), 0)
    ImageDraw.Draw(m).rounded_rectangle([0, 0, B - 1, B - 1], radius=int(B * 0.23), fill=255)
    return m


def crescent(d, cx, cy, r, color, cut=(0.55, -0.22, 0.86), bg=None, layer=None):
    m = Image.new("L", (B, B), 0)
    md = ImageDraw.Draw(m)
    md.ellipse([cx - r, cy - r, cx + r, cy + r], fill=255)
    ox, oy, orr = cx + r * cut[0], cy + r * cut[1], r * cut[2]
    md.ellipse([ox - orr, oy - orr, ox + orr, oy + orr], fill=0)
    layer.paste(Image.new("RGBA", (B, B), color), (0, 0), m)
    return m


def glow(layer, radius, alpha=0.8):
    a = layer.split()[3].filter(ImageFilter.GaussianBlur(radius))
    a = a.point(lambda v: int(v * alpha))
    g = Image.new("RGBA", layer.size, layer.getpixel((layer.width // 2, layer.height // 2)))
    return a


def star(d, x, y, r, col):
    pts = []
    for i in range(8):
        ang = math.pi / 4 * i - math.pi / 2
        rr = r if i % 2 == 0 else r * 0.28
        pts.append((x + rr * math.cos(ang), y + rr * math.sin(ang)))
    d.polygon(pts, fill=col)


def finish(img):
    out = Image.new("RGBA", (B, B), (0, 0, 0, 0))
    out.paste(img, (0, 0), squircle_mask())
    return out.resize((S, S), Image.LANCZOS)


# ---------- A: Neon Equalizer Moon ----------
def variant_a():
    bg = grad((88, 28, 200), (255, 70, 140))
    fx = Image.new("RGBA", (B, B), (0, 0, 0, 0))
    d = ImageDraw.Draw(fx)
    c = B / 2
    r = B * 0.30
    crescent(d, c - B * 0.06, c, r, (255, 214, 80, 255), layer=fx)
    # equalizer bars inside opening
    hs = [0.16, 0.30, 0.22, 0.36, 0.18]
    bw = B * 0.045
    x0 = c - B * 0.02
    for i, h in enumerate(hs):
        x = x0 + i * bw * 1.55
        top, bot = c - B * h / 2, c + B * h / 2
        d.rounded_rectangle([x, top, x + bw, bot], radius=bw / 2, fill=(255, 255, 255, 255))
    for (sx, sy, sr) in [(0.22, 0.20, 0.035), (0.80, 0.24, 0.025), (0.76, 0.80, 0.03), (0.30, 0.82, 0.018)]:
        star(d, B * sx, B * sy, B * sr, (255, 255, 255, 230))
    halo = fx.split()[3].filter(ImageFilter.GaussianBlur(B * 0.03))
    glowl = Image.new("RGBA", (B, B), (255, 230, 150, 0))
    glowl.putalpha(halo.point(lambda v: int(v * 0.55)))
    img = Image.alpha_composite(Image.alpha_composite(bg, glowl), fx)
    return finish(img)


# ---------- B: Kawaii Moon with Headphones ----------
def variant_b():
    bg = grad((32, 40, 120), (20, 16, 60), diag=False)
    fx = Image.new("RGBA", (B, B), (0, 0, 0, 0))
    d = ImageDraw.Draw(fx)
    c = B / 2
    for (sx, sy, sr) in [(0.18, 0.18, 0.03), (0.84, 0.16, 0.022), (0.86, 0.70, 0.028), (0.14, 0.76, 0.02), (0.62, 0.12, 0.015)]:
        star(d, B * sx, B * sy, B * sr, (255, 240, 180, 255))
    r = B * 0.29
    cx, cy = c, c + B * 0.03
    # full round moon face
    d.ellipse([cx - r, cy - r, cx + r, cy + r], fill=(255, 214, 90, 255))
    # craters
    for (dx, dy, rr) in [(-0.13, -0.14, 0.035), (0.15, 0.12, 0.028), (-0.16, 0.13, 0.02)]:
        d.ellipse([cx + B * dx - B * rr, cy + B * dy - B * rr, cx + B * dx + B * rr, cy + B * dy + B * rr], fill=(240, 190, 70, 255))
    # headphone band
    bw = B * 0.045
    d.arc([cx - r * 1.12, cy - r * 1.22, cx + r * 1.12, cy + r * 1.0], 195, 345, fill=(255, 90, 150, 255), width=int(bw))
    # ear cups
    for sgn in (-1, 1):
        ex = cx + sgn * r * 1.02
        d.rounded_rectangle([ex - B * 0.06, cy - B * 0.11, ex + B * 0.06, cy + B * 0.09], radius=B * 0.05, fill=(255, 90, 150, 255))
        d.rounded_rectangle([ex - B * 0.035, cy - B * 0.08, ex + B * 0.035, cy + B * 0.06], radius=B * 0.03, fill=(255, 150, 190, 255))
    # happy closed eyes
    ew = B * 0.018
    for sgn in (-1, 1):
        ex = cx + sgn * B * 0.09
        d.arc([ex - B * 0.045, cy - B * 0.05, ex + B * 0.045, cy + B * 0.02], 200, 340, fill=(70, 40, 40, 255), width=int(ew))
    # smile + blush
    d.arc([cx - B * 0.06, cy + B * 0.02, cx + B * 0.06, cy + B * 0.11], 20, 160, fill=(70, 40, 40, 255), width=int(ew))
    for sgn in (-1, 1):
        bx = cx + sgn * B * 0.16
        d.ellipse([bx - B * 0.035, cy + B * 0.02, bx + B * 0.035, cy + B * 0.055], fill=(255, 140, 130, 200))
    # floating note
    nx, ny = c + B * 0.30, c - B * 0.30
    d.ellipse([nx - B * 0.045, ny + B * 0.05, nx + B * 0.025, ny + B * 0.1], fill=(255, 255, 255, 255))
    d.rectangle([nx + B * 0.008, ny - B * 0.07, nx + B * 0.025, ny + B * 0.075], fill=(255, 255, 255, 255))
    d.polygon([(nx + B * 0.025, ny - B * 0.07), (nx + B * 0.075, ny - B * 0.04), (nx + B * 0.075, ny - B * 0.015), (nx + B * 0.025, ny - B * 0.04)], fill=(255, 255, 255, 255))
    img = Image.alpha_composite(bg, fx)
    return finish(img)


# ---------- C: Vinyl Crescent Play ----------
def variant_c():
    bg = grad((10, 10, 18), (30, 24, 54))
    fx = Image.new("RGBA", (B, B), (0, 0, 0, 0))
    d = ImageDraw.Draw(fx)
    c = B / 2
    r = B * 0.33
    # vinyl disc
    d.ellipse([c - r, c - r, c + r, c + r], fill=(24, 24, 32, 255))
    for k in range(6):
        rr = r * (0.92 - k * 0.09)
        d.ellipse([c - rr, c - rr, c + rr, c + rr], outline=(55, 55, 75, 255), width=int(B * 0.004))
    # crescent label gradient (cyan->violet) carved from disc
    lab = grad((0, 220, 200), (150, 70, 255))
    m = Image.new("L", (B, B), 0)
    md = ImageDraw.Draw(m)
    md.ellipse([c - r, c - r, c + r, c + r], fill=255)
    md.ellipse([c - r * 0.45, c - r * 1.15, c + r * 1.55, c + r * 0.85], fill=0)
    fx.paste(lab, (0, 0), m)
    # play triangle
    t = B * 0.12
    px, py = c + B * 0.02, c + B * 0.02
    d.polygon([(px - t * 0.6, py - t), (px - t * 0.6, py + t), (px + t, py)], fill=(255, 255, 255, 255))
    # sound waves
    for k, a in enumerate((0.42, 0.50)):
        rr = B * a
        d.arc([c - rr, c - rr, c + rr, c + rr], -40, 40, fill=(0, 220, 200, 255 - k * 80), width=int(B * 0.022))
    img = Image.alpha_composite(bg, fx)
    return finish(img)


vs = [("A  Neon Equalizer", variant_a()), ("B  Bulan Kawaii", variant_b()), ("C  Vinyl Play", variant_c())]
for i, (_, im) in enumerate(vs):
    im.save(OUT / f"logo-{'abc'[i]}.png")
T = 360
sheet = Image.new("RGB", (T * 3 + 80, T + 120), (245, 245, 250))
dr = ImageDraw.Draw(sheet)
try:
    f = ImageFont.truetype("arialbd.ttf", 26)
except OSError:
    f = ImageFont.load_default()
for i, (name, im) in enumerate(vs):
    x = 20 + i * (T + 20)
    sheet.paste(im.resize((T, T), Image.LANCZOS), (x, 20), im.resize((T, T), Image.LANCZOS))
    dr.text((x + 10, T + 40), name, fill=(40, 30, 80), font=f)
sheet.save(OUT / "logo-variants.png")
print("ok")
