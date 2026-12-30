#!/usr/bin/env python3
"""Generate loud, recognisable Snake animal sounds as bundled WAV files.

These are deliberately NOT pure-tone beeps:
- snake_hiss.wav     breathy filtered-noise hiss with a swell/flutter
- frog_croak.wav     two pulsed low croaks with audible throat formants
- mouse_squeak.wav   three noisy descending chirps
- insect_chirp.wav   grasshopper-style pulsed high chirps

Bundled WAV + SoundPool is used in the app because on-device synth
AudioTracks proved unreliable/inaudible on the user's phone.
All files: 44.1 kHz, stereo, 16-bit, peak-normalised to about -0.7 dB.
"""
import math
import os
import random
import struct
import wave

RATE = 44100
OUT = os.path.join(os.path.dirname(__file__), "..", "app", "src", "main",
                   "assets", "sounds")


def write_wav(name, left, right, drive=1.7):
    # gentle soft-clip compression so the calls stay clearly audible
    # on a phone speaker instead of only peaking for an instant
    left = [math.tanh(v * drive) for v in left]
    right = [math.tanh(v * drive) for v in right]
    peak = max(1e-9, max(max(abs(v) for v in left), max(abs(v) for v in right)))
    gain = 0.92 / peak
    frames = bytearray()
    for l, r in zip(left, right):
        frames += struct.pack("<hh",
                              int(max(-1, min(1, l * gain)) * 32767),
                              int(max(-1, min(1, r * gain)) * 32767))
    path = os.path.normpath(os.path.join(OUT, name))
    with wave.open(path, "wb") as w:
        w.setnchannels(2)
        w.setsampwidth(2)
        w.setframerate(RATE)
        w.writeframes(bytes(frames))
    rms = math.sqrt(sum((v * gain) ** 2 for v in left + right)
                    / (len(left) + len(right)))
    print(f"{name}: {len(left)/RATE:.2f}s peak=0.92 rms={rms:.3f}")


def env_smooth(u, attack=0.12, release=0.25):
    a = min(1.0, u / attack) if attack > 0 else 1.0
    r = min(1.0, (1.0 - u) / release) if release > 0 else 1.0
    return (a * a * (3 - 2 * a)) * (r * r * (3 - 2 * r))


def hiss():
    rng = random.Random(101)
    dur = 1.15
    n = int(RATE * dur)
    left, right = [], []
    lp_l = lp_r = bp_l = bp_r = prev_l = prev_r = 0.0
    for i in range(n):
        t, u = i / RATE, i / n
        swell = math.sin(math.pi * min(1.0, u)) ** 0.65
        flutter = 0.88 + 0.12 * math.sin(2 * math.pi * 11 * t
                                         + 1.6 * math.sin(2 * math.pi * 2.1 * t))
        vals = []
        for ch in range(2):
            white = rng.uniform(-1, 1)
            if ch == 0:
                lp_l += 0.10 * (white - lp_l)
                bp_l += 0.025 * (lp_l - bp_l)
                air = (white - lp_l) * 0.95 + (lp_l - bp_l) * 0.85 \
                    + (white - prev_l) * 0.35
                prev_l = white
            else:
                lp_r += 0.085 * (white - lp_r)
                bp_r += 0.02 * (lp_r - bp_r)
                air = (white - lp_r) * 0.95 + (lp_r - bp_r) * 0.85 \
                    + (white - prev_r) * 0.35
                prev_r = white
            vals.append(air * swell * flutter)
        left.append(vals[0]); right.append(vals[1])
    return left, right


def frog():
    rng = random.Random(202)
    dur = 1.05
    n = int(RATE * dur)
    left, right = [], []
    lp = 0.0
    phase = 0.0
    for i in range(n):
        t = i / RATE
        v = 0.0
        for start in (0.03, 0.52):
            lt = t - start
            if 0 <= lt < 0.42:
                u = lt / 0.42
                pulse = (0.55 + 0.45 * math.sin(2 * math.pi * 27 * lt)) ** 2
                f0 = 105 - 30 * u
                phase += 2 * math.pi * f0 / RATE
                body = (math.sin(phase) * 0.55
                        + math.sin(phase * 2.01) * 0.42
                        + math.sin(phase * 3.03) * 0.28
                        + math.sin(2 * math.pi * 430 * lt) * 0.38
                        + math.sin(2 * math.pi * 780 * lt) * 0.26
                        + math.sin(2 * math.pi * 1180 * lt) * 0.14)
                v += body * pulse * env_smooth(u, 0.10, 0.30)
        white = rng.uniform(-1, 1)
        lp += 0.06 * (white - lp)
        v += lp * 0.22 * env_smooth(t / dur, 0.08, 0.35)
        left.append(v); right.append(v * 0.96)
    return left, right


def mouse():
    rng = random.Random(303)
    dur = 0.85
    n = int(RATE * dur)
    left, right = [], []
    lp = 0.0
    for i in range(n):
        t = i / RATE
        v = 0.0
        for k, start in enumerate((0.03, 0.30, 0.57)):
            lt = t - start
            if 0 <= lt < 0.20:
                u = lt / 0.20
                # chirp up then down; integrated phase, plus breath noise
                f = 2900 + 2100 * math.sin(math.pi * u) - 500 * u + k * 180
                ph = 2 * math.pi * (2900 * lt
                                    + 2100 * 0.20 / math.pi * (1 - math.cos(math.pi * u))
                                    - 250 * lt * lt / 0.20)
                e = math.sin(math.pi * u) ** 1.3
                v += (math.sin(ph) * 0.78
                      + math.sin(ph * 1.5 + 0.4) * 0.24
                      + math.sin(ph * 0.5) * 0.18) * e
        white = rng.uniform(-1, 1)
        lp += 0.30 * (white - lp)
        v += (white - lp) * 0.16 * env_smooth(t / dur, 0.05, 0.30)
        left.append(v); right.append(v * 0.94)
    return left, right


def insect():
    rng = random.Random(404)
    dur = 0.95
    n = int(RATE * dur)
    left, right = [], []
    lp = 0.0
    for i in range(n):
        t = i / RATE
        v = 0.0
        for start, carrier in ((0.03, 5200), (0.34, 5800), (0.65, 6400)):
            lt = t - start
            if 0 <= lt < 0.26:
                u = lt / 0.26
                # grasshopper wing pulses: rapid amplitude gating
                gate = (0.5 + 0.5 * math.sin(2 * math.pi * 68 * lt)) ** 3
                f = carrier + 500 * math.sin(2 * math.pi * 9 * lt)
                v += (math.sin(2 * math.pi * f * lt) * 0.72
                      + math.sin(2 * math.pi * f * 1.34 * lt) * 0.26) \
                    * gate * env_smooth(u, 0.08, 0.25)
        white = rng.uniform(-1, 1)
        lp += 0.45 * (white - lp)
        v += (white - lp) * 0.20 * env_smooth(t / dur, 0.05, 0.30)
        left.append(v); right.append(v * 0.95)
    return left, right


if __name__ == "__main__":
    os.makedirs(OUT, exist_ok=True)
    write_wav("snake_hiss.wav", *hiss(), drive=0.85)
    write_wav("frog_croak.wav", *frog())
    write_wav("mouse_squeak.wav", *mouse())
    write_wav("insect_chirp.wav", *insect())
