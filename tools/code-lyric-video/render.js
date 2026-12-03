// usage: node render.js <outDir> [from-to | f1,f2,...] [scale]
// Renders 720x1280 CSS at `scale` (default 1.5 -> 1080x1920). Run several ranges in parallel for speed.
const { chromium } = require('playwright');
const fs = require('fs'), path = require('path');
(async () => {
  const out = process.argv[2]; fs.mkdirSync(out, { recursive: true });
  const scale = Number(process.argv[4] || 1.5);
  const browser = await chromium.launch();
  const page = await browser.newPage({ viewport: { width: 720, height: 1280 }, deviceScaleFactor: scale });
  await page.goto('file://' + path.join(__dirname, 'index.html'));
  await page.waitForFunction('window.ready === true');
  const { FPS, TOTAL } = await page.evaluate('window.meta');
  fs.writeFileSync(path.join(out, 'chars.json'), JSON.stringify(await page.evaluate('getCharTimes()')));
  let frames = [...Array(Math.round(FPS * TOTAL)).keys()];
  const sel = process.argv[3];
  if (sel && sel.includes('-')) { const [a, b] = sel.split('-').map(Number); frames = frames.filter(f => f >= a && f <= b); }
  else if (sel) frames = sel.split(',').map(Number);
  for (const f of frames) {
    await page.evaluate(f => renderFrame(f), f);
    await page.screenshot({ path: path.join(out, `f${String(f).padStart(4, '0')}.png`) });
  }
  await browser.close();
})();
