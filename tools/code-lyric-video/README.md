# Code lyric video

Lyrics typed out as syntax-highlighted code in sync with the song, with a tilted 3D camera
that cuts and pans between angles. `index.html` currently holds the chorus of "Abadi";
`demo-code-lyric.mp4` is an early 13 s demo with placeholder lyrics.

See `NOTES.md` (Indonesian) for the full workflow: vocal separation, word timing with
Whisper, the `SCRIPT`/`SHOTS` format, rendering and the cloud environment's limits.

Quick render:

```sh
node render.js frames 0-1994 1.5     # 1080x1920 PNG frames (split the range across processes)
ffmpeg -framerate 30 -i frames/f%04d.png -i clip.wav -c:v libx264 -crf 21 -maxrate 8M -bufsize 16M \
  -pix_fmt yuv420p -c:a aac -shortest out.mp4
```

Needs Playwright (Chromium), the JetBrains Mono font, Python with numpy, and ffmpeg.
