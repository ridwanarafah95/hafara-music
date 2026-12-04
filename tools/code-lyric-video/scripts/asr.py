# Word timestamps for a vocal clip with faster-whisper.
# usage: python3 asr.py <model_dir> <clip.wav (16 kHz mono)> <offset_seconds> <lyrics.txt> <out.json>
# offset_seconds = where the clip starts in the song, so the output is in song time.
# lyrics.txt is passed as the initial prompt, which steers Whisper towards the right words.
import sys, json, wave
import numpy as np
from faster_whisper import WhisperModel

model_dir, wav_path, offset, lyrics_path, out_path = sys.argv[1], sys.argv[2], float(sys.argv[3]), sys.argv[4], sys.argv[5]
m = WhisperModel(model_dir, device="cpu", compute_type="int8", cpu_threads=4)
prompt = " ".join(open(lyrics_path, encoding="utf-8").read().split())
w = wave.open(wav_path)  # read samples ourselves: faster-whisper's own decoder breaks with newer PyAV
audio = np.frombuffer(w.readframes(w.getnframes()), np.int16).astype(np.float32) / 32768
segs, _ = m.transcribe(audio, language="id", word_timestamps=True, initial_prompt=prompt,
                       vad_filter=False, beam_size=5, condition_on_previous_text=False)
out = []
for s in segs:
    print(f"[{s.start+offset:.2f}-{s.end+offset:.2f}] {s.text}")
    for wd in s.words:
        out.append([round(wd.start+offset, 2), round(wd.end+offset, 2), wd.word.strip(), round(wd.probability, 2)])
json.dump(out, open(out_path, "w"), ensure_ascii=False, indent=0)
