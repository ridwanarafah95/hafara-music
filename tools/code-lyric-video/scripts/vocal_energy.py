# Plot the loudness of a vocal stem over the whole song (5 rows of 60 s) to find sung sections.
# usage: python3 vocal_energy.py <vocals.wav> <out.npy> <out.png>
import numpy as np, sys, subprocess, matplotlib; matplotlib.use('Agg'); import matplotlib.pyplot as plt
raw = subprocess.run(['ffmpeg','-v','error','-i',sys.argv[1],'-ac','1','-ar','16000','-f','f32le','-'],capture_output=True).stdout
x = np.frombuffer(raw, np.float32); hop=320
fr = np.lib.stride_tricks.sliding_window_view(x, 640)[::hop]
e = 10*np.log10((fr**2).mean(1)+1e-10); t = np.arange(len(e))*0.02
es = np.convolve(e, np.ones(5)/5, 'same')
np.save(sys.argv[2], es)
fig, ax = plt.subplots(5,1,figsize=(22,16))
for i in range(5):
    m=(t>=i*60)&(t<(i+1)*60); ax[i].plot(t[m], es[m], lw=.7); ax[i].set_xlim(i*60,(i+1)*60)
    ax[i].set_xticks(np.arange(i*60,(i+1)*60+1,2)); ax[i].grid(alpha=.3); ax[i].set_ylim(-70,-5)
plt.tight_layout(); plt.savefig(sys.argv[3], dpi=70)
