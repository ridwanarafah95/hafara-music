# Catatan serah terima: video lirik "kode"

Catatan ini untuk melanjutkan pekerjaan dari akun atau sesi Claude yang baru. Semua yang
dibutuhkan ada di folder ini; file lagu (mp3) dan video hasil render sengaja tidak di-commit
karena lagunya berhak cipta.

## Apa ini

Video lirik vertikal (1080x1920) yang meniru gaya "lirik sebagai kode": lirik lagu ditulis
sebagai kode TypeScript yang diketik huruf per huruf, sinkron dengan nyanyian, di editor gelap
dengan glow, kamera 3D miring yang mengikuti kursor, depth of field, pantulan, bokeh dan grain.

Hasil yang sudah jadi: reff lagu "Abadi" (Dendi Nata feat. Hendra Kumbara), 66,5 detik,
dari detik 63,0 sampai 129,5 di lagu. Pengguna menyetujui hasil versi 2 (sinkron per kata).

## File

| File | Isi |
| --- | --- |
| `index.html` | Halaman yang menggambar setiap frame. `SCRIPT` = baris kode + waktu per segmen, `SHOTS` = daftar bidikan kamera, `PUNCH` = zoom kecil di kata penting, `TOTAL` = durasi. |
| `render.js` | Merender frame PNG dengan Playwright. Argumen: folder keluaran, rentang frame (`0-498`), skala (1.5 = 1080x1920). |
| `audio.py` | Musik pengganti + suara ketikan, hanya untuk demo tanpa lagu asli. |
| `sync.html` | Halaman "tap untuk sinkron": pengguna memutar mp3 dan menekan tombol tiap baris mulai. Cadangan kalau sinkron otomatis gagal. |
| `scripts/get_whisper_model.sh` | Mengunduh model Whisper small (format faster-whisper) dari npm. |
| `scripts/asr.py` | Mencari waktu setiap kata di klip vokal dengan faster-whisper. |
| `scripts/vocal_energy.py` | Grafik kekerasan vokal sepanjang lagu, untuk menemukan bagian yang dinyanyikan. |
| `demo-code-lyric.mp4` | Demo awal 13 detik dengan lirik contoh. |

## Format `SCRIPT`

Setiap baris kode adalah daftar segmen `[teks, mulai, selesai]` dalam detik video. Satu baris
bisa punya beberapa segmen supaya tiap kata diketik saat kata itu dinyanyikan:

```js
[['  while (bulan.', 2.98, 3.44], ['pun.', 3.44, 3.76], ['berganti) {', 3.76, 4.7]],
```

Spasi indentasi di awal baris muncul seketika. Baris kosong: `[['', t, t]]`.
Waktu video = waktu lagu - awal potongan (untuk Abadi: 63,0).

## Alur kerja untuk lagu baru

1. **Pisahkan vokal** (model diunduh otomatis dari GitHub):
   ```sh
   pip install "audio-separator[cpu]" audioread standard-aifc standard-sunau
   audio-separator lagu.mp3 --model_filename UVR_MDXNET_KARA_2.onnx --output_format WAV --single_stem Vocals
   ```
2. **Cari bagian yang dinyanyikan**: `python3 scripts/vocal_energy.py vokal.wav energi.npy energi.png`
   lalu lihat gambarnya. Grafik saja tidak cukup untuk waktu per baris (versi 1 meleset sampai 6 detik).
3. **Waktu per kata dengan Whisper**:
   ```sh
   pip install faster-whisper
   scripts/get_whisper_model.sh /tmp/whisper-small
   ffmpeg -ss 60 -t 68 -i vokal.wav -ac 1 -ar 16000 klip.wav
   python3 scripts/asr.py /tmp/whisper-small klip.wav 60 lirik.txt kata.json
   ```
   Whisper sering salah dengar kata Jawa (misalnya "ora iso lali" jadi "orang solari"), tapi
   waktunya tetap bisa dipakai. Kata yang tidak terdengar sama sekali diambil dari grafik vokal.
4. **Isi `SCRIPT` dan `SHOTS`** di `index.html`, lalu cek beberapa frame:
   `node render.js /tmp/prev 100,500,900 1`
5. **Render penuh** (4 proses paralel, sekitar 8 menit untuk 66 detik):
   ```sh
   for r in 0-498 499-997 998-1496 1497-1994; do node render.js /tmp/frames $r 1.5 & done; wait
   ffmpeg -ss 63.0 -t 66.5 -i lagu.mp3 -af "afade=t=in:d=0.4,afade=t=out:st=64.5:d=2" klip.wav
   ffmpeg -framerate 30 -i /tmp/frames/f%04d.png -i klip.wav -c:v libx264 -preset slow -crf 21 \
     -maxrate 8M -bufsize 16M -pix_fmt yuv420p -c:a aac -b:a 256k -shortest -movflags +faststart hasil.mp4
   ```
   Tanpa `-maxrate`, efek grain membuat file membengkak (225 MB untuk 67 detik).

## Batasan environment cloud

- Diblokir: youtube.com (audio tidak bisa diunduh dari link; minta pengguna upload mp3),
  huggingface.co dan mirror-nya, lrclib.net, situs model lainnya.
- Bisa: registry npm, PyPI, github.com (termasuk release dan LFS).
- Sudah terpasang: Chromium + Playwright, ffmpeg, font JetBrains Mono, Python 3.13 + numpy.

## Ide lanjutan yang sudah ditawarkan

- Video full lagu Abadi (bait awal "aku terdiam ..." mulai sekitar 10,8 detik, reff kedua
  mulai sekitar 149,7 detik).
- Video untuk lagu lain dengan alur di atas.

## Proyek lain yang dibicarakan: HafaraCode

Pengguna ingin aplikasi asisten AI sendiri bernama HafaraCode, tanpa API key. Yang sudah
disepakati: tidak meniru tampilan, logo atau merek Claude, dan tidak menyambung ke claude.ai lewat
cookie atau login tiruan (melanggar ketentuan Anthropic). Dua jalur resmi yang ditawarkan,
belum dipilih:

1. Antarmuka HafaraCode yang menjalankan Claude Code (`claude`) di komputer pengguna, memakai
   langganan Claude miliknya sendiri. Hanya untuk dipakai sendiri.
2. Model AI lokal (misalnya lewat Ollama), tanpa internet dan tanpa API, tapi bukan Claude.

Platform (web, desktop atau HP) dan fiturnya juga belum ditentukan.
