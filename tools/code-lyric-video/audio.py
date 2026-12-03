# Original lo-fi backing + keyboard clicks synced to the typed characters.
import json, sys, wave
import numpy as np

SR, DUR = 44100, 13.0
t = np.arange(int(SR * DUR)) / SR
mix = np.zeros_like(t)
rng = np.random.default_rng(7)

def note(f): return 440 * 2 ** ((f - 69) / 12)
def env(start, length, a=0.02, r=0.6):
    e = np.zeros_like(t); i0, i1 = int(start * SR), int(min(DUR, start + length + r) * SR)
    x = t[i0:i1] - start
    e[i0:i1] = np.clip(x / a, 0, 1) * np.where(x > length, np.exp(-(x - length) / (r / 4)), 1)
    return e

bpm = 76; beat = 60 / bpm; bar = beat * 4
chords = [[57, 60, 64, 67], [53, 57, 60, 64], [48, 52, 55, 59], [55, 59, 62, 65]]  # Am7 Fmaj7 Cmaj7 G7
for b in range(int(DUR / bar) + 1):
    ch = chords[b % 4]; s = b * bar
    for m in ch:  # warm pad
        f = note(m)
        tone = np.sin(2*np.pi*f*t) + 0.3*np.sin(2*np.pi*2*f*t + 0.5) + 0.1*np.sin(2*np.pi*3*f*t)
        mix += 0.045 * tone * env(s, bar - 0.1, a=0.6, r=1.2) * (1 + 0.15*np.sin(2*np.pi*0.3*t))
    mix += 0.12 * np.sin(2*np.pi*note(ch[0]-12)*t) * env(s, bar*0.9, a=0.05, r=0.5)  # bass
    for k, m in enumerate([ch[1]+12, ch[2]+12, ch[3]+12, ch[2]+12, ch[1]+12, ch[3]+12, ch[2]+12, ch[0]+24]):  # plucks
        st = s + k * beat / 2; f = note(m)
        e = np.where(t >= st, np.exp(-(t - st) * 5), 0)
        mix += 0.05 * (np.sin(2*np.pi*f*t) + 0.4*np.sin(2*np.pi*2*f*t)) * e

# soft kick + hat
for k in range(int(DUR / beat)):
    st = k * beat; x = t - st; m = (x >= 0) & (x < 0.4)
    if k % 2 == 0:
        mix[m] += 0.35 * np.sin(2*np.pi*(50 + 90*np.exp(-x[m]*30))*x[m]) * np.exp(-x[m]*9)
    hs = st + beat/2; xh = t - hs; mh = (xh >= 0) & (xh < 0.08)
    mix[mh] += 0.03 * rng.standard_normal(mh.sum()) * np.exp(-xh[mh]*60)

# keyboard clicks
for ct in json.load(open(sys.argv[1])):
    i0 = int(ct * SR); n = int(0.035 * SR)
    if i0 + n >= len(mix): continue
    x = np.arange(n) / SR
    click = rng.standard_normal(n) * np.exp(-x * 220) * 0.18 + np.sin(2*np.pi*(1800 + rng.uniform(-300, 300))*x) * np.exp(-x*300) * 0.06
    mix[i0:i0+n] += click

fade = np.clip((DUR - t) / 1.5, 0, 1) * np.clip(t / 0.3, 0, 1)
mix *= fade
mix = np.tanh(mix * 1.4) * 0.8
stereo = np.stack([mix, np.roll(mix, 220)], axis=1)
with wave.open(sys.argv[2], 'wb') as w:
    w.setnchannels(2); w.setsampwidth(2); w.setframerate(SR)
    w.writeframes((stereo * 32767).astype(np.int16).tobytes())
