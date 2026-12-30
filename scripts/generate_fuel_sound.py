#!/usr/bin/env python3
"""Generate fuel_fill.wav: realistic fuel pouring into a car tank.

Liquid stream (band-filtered noise with glug pulsing), rising-pitch
bubbles as the tank fills (resonance rises), low glug thumps,
splash, and a nozzle click at the end. Stereo 44.1 kHz.
"""
import wave
from pathlib import Path

import numpy as np

SR = 44100
DUR = 1.9
rng = np.random.default_rng(20261230)
n = int(SR * DUR)
t = np.arange(n) / SR
out = np.zeros(n)


def bandpass(x, lo, hi):
    spec = np.fft.rfft(x)
    freqs = np.fft.rfftfreq(len(x), 1 / SR)
    mask = (freqs >= lo) & (freqs <= hi)
    # soft edges
    edge = np.ones_like(freqs)
    edge = np.where(freqs < lo, np.exp(-((lo - freqs) / (lo * 0.5)) ** 2), edge)
    edge = np.where(freqs > hi, np.exp(-((freqs - hi) / (hi * 0.5)) ** 2), edge)
    return np.fft.irfft(spec * edge, len(x))


# --- liquid stream: filtered noise, glug-pulsed, pitch centre rises
noise = rng.standard_normal(n)
stream = bandpass(noise, 500, 3800)
stream /= np.max(np.abs(stream)) + 1e-9
# glug pulsing slows slightly as flow settles; envelope in/out
glug_rate = 8.5 - 2.5 * (t / DUR)
glug_phase = np.cumsum(glug_rate) / SR
pulse = 0.62 + 0.38 * np.sin(2 * np.pi * glug_phase) ** 3
env = np.minimum(1, t / 0.09) * np.minimum(1, np.maximum(0, (1.55 - t) / 0.25))
env = np.where(t > 1.55, 0, env)
out += stream * pulse * env * 0.55

# high splash hiss on top of the stream
splash = bandpass(rng.standard_normal(n), 3500, 9000)
splash /= np.max(np.abs(splash)) + 1e-9
out += splash * pulse * env * 0.16

# --- bubbles: short rising chirps, base pitch rises as tank fills
for _ in range(90):
    start = rng.uniform(0.05, 1.45)
    frac = start / 1.55
    f0 = rng.uniform(280, 520) * (1 + 0.9 * frac)  # resonance rises
    f1 = f0 * rng.uniform(1.5, 2.1)
    length = rng.uniform(0.03, 0.09)
    idx = int(start * SR)
    m = int(length * SR)
    if idx + m > n:
        continue
    bt = np.arange(m) / SR
    freq = f0 + (f1 - f0) * (bt / length)
    phase = 2 * np.pi * np.cumsum(freq) / SR
    amp = rng.uniform(0.05, 0.20) * np.sin(np.pi * bt / length) ** 1.5
    out[idx:idx + m] += np.sin(phase) * amp

# --- low glug thumps synced roughly with the pulse
gt = 0.12
while gt < 1.45:
    idx = int(gt * SR)
    m = int(0.11 * SR)
    bt = np.arange(m) / SR
    f = 150 - 55 * (gt / 1.55)
    freq = f * (1 - 0.35 * bt / 0.11)
    phase = 2 * np.pi * np.cumsum(freq) / SR
    out[idx:idx + m] += np.sin(phase) * 0.34 * np.exp(-bt * 26) * np.minimum(1, bt / 0.012)
    gt += rng.uniform(0.11, 0.17)

# --- nozzle/cap clunk at start, click + settle at end
for start, freq, amp, decay in [(0.0, 210, 0.5, 60), (1.56, 340, 0.45, 70),
                                (1.64, 520, 0.30, 80)]:
    idx = int(start * SR)
    m = int(0.09 * SR)
    bt = np.arange(m) / SR
    metallic = (np.sin(2 * np.pi * freq * bt) + 0.5 * np.sin(2 * np.pi * freq * 2.76 * bt)
                + 0.25 * np.sin(2 * np.pi * freq * 5.4 * bt))
    out[idx:idx + m] += metallic * amp * np.exp(-bt * decay)
# final settling bubbles after click
for start in (1.60, 1.70, 1.80):
    idx = int(start * SR)
    m = int(0.07 * SR)
    bt = np.arange(m) / SR
    freq = 700 + 500 * (bt / 0.07)
    phase = 2 * np.pi * np.cumsum(freq) / SR
    out[idx:idx + m] += np.sin(phase) * 0.14 * np.sin(np.pi * bt / 0.07)

# soft clip + normalize to peak 0.92
out = np.tanh(out * 1.15)
out *= 0.92 / (np.max(np.abs(out)) + 1e-9)

# gentle stereo width: right channel slightly delayed/attenuated stream
right = np.roll(out, 28) * 0.94
right[:28] = 0
stereo = np.stack([out, right], axis=1)
pcm = (np.clip(stereo, -1, 1) * 32767).astype(np.int16)

dest = Path(__file__).resolve().parent.parent / "app/src/main/assets/sounds/fuel_fill.wav"
with wave.open(str(dest), "wb") as wf:
    wf.setnchannels(2)
    wf.setsampwidth(2)
    wf.setframerate(SR)
    wf.writeframes(pcm.tobytes())
rms = float(np.sqrt(np.mean(out ** 2)))
print(f"{dest} dur={DUR}s peak={np.max(np.abs(out)):.3f} rms={rms:.3f}")
