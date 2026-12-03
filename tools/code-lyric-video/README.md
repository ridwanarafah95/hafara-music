# Code lyric video (demo)

Lyrics typed out as syntax-highlighted code, with a tilted 3D camera following the cursor.
`demo-code-lyric.mp4` is a 13 s, 720x1280 demo with placeholder lyrics.

Edit `SCRIPT` in `index.html` to set each line as `[text, startSeconds, endSeconds]`, then:

```sh
node render.js frames                          # PNG frames + frames/chars.json (keystroke times)
python3 audio.py frames/chars.json audio.wav   # placeholder music + key clicks (or use your own track)
ffmpeg -framerate 30 -i frames/f%04d.png -i audio.wav -c:v libx264 -crf 18 -pix_fmt yuv420p -c:a aac -shortest out.mp4
```

Needs Playwright (Chromium), the JetBrains Mono font, Python with numpy, and ffmpeg.
