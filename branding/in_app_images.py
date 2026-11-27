"""In-app images: welcome logo (spotube_logo.png slot) and liked-tracks cover. Run after make_icons.py."""
from pathlib import Path
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
DR = ROOT / "composeApp/src/commonMain/composeResources/drawable"

logo = Image.open(ROOT / "branding/hafara-music-logo.png").convert("RGBA").resize((509, 509), Image.LANCZOS)
logo.save(DR / "spotube_logo.png")

# Liked tracks: cyan -> violet diagonal gradient with a white heart
S, K = 300, 4
B = S * K
small = Image.new("RGB", (64, 64))
px = small.load()
c1, c2 = (34, 211, 197), (139, 92, 246)
for y in range(64):
    for x in range(64):
        t = (x + (63 - y)) / 126
        px[x, y] = tuple(int(c1[i] * (1 - t) + c2[i] * t) for i in range(3))
img = small.resize((B, B), Image.BICUBIC)
d = ImageDraw.Draw(img)
cx, cy, r = B / 2, B / 2 + B * 0.03, B * 0.11
d.ellipse([cx - 2 * r, cy - 1.6 * r, cx, cy + 0.4 * r], fill="white")
d.ellipse([cx, cy - 1.6 * r, cx + 2 * r, cy + 0.4 * r], fill="white")
d.polygon([(cx - 1.95 * r, cy - 0.35 * r), (cx + 1.95 * r, cy - 0.35 * r), (cx, cy + 1.9 * r)], fill="white")
img.resize((S, S), Image.LANCZOS).save(DR / "liked_tracks.jpg", quality=92)
print("ok")
