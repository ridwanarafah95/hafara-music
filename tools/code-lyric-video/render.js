// usage: node render.js <outDir> [frame,frame,...]
const { chromium } = require('playwright');
const fs = require('fs'), path = require('path');
(async () => {
  const out = process.argv[2]; fs.mkdirSync(out, { recursive: true });
  const browser = await chromium.launch();
  const page = await browser.newPage({ viewport: { width: 720, height: 1280 }, deviceScaleFactor: 1 });
  await page.goto('file://' + path.join(__dirname, 'index.html'));
  await page.waitForFunction('window.ready === true');
  const { FPS, TOTAL } = await page.evaluate('window.meta');
  fs.writeFileSync(path.join(out, 'chars.json'), JSON.stringify(await page.evaluate('getCharTimes()')));
  const frames = process.argv[3] ? process.argv[3].split(',').map(Number) : [...Array(FPS * TOTAL).keys()];
  for (const f of frames) {
    await page.evaluate(f => renderFrame(f), f);
    await page.screenshot({ path: path.join(out, `f${String(f).padStart(4, '0')}.png`) });
  }
  await browser.close();
})();
