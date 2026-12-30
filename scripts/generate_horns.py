#!/usr/bin/env python3
"""Realistic vehicle horn synthesis (v7.3).

The old horns were a few sine harmonics -> they sounded like an organ /
beeper, not a horn.  A real horn (research: vehicle-horn references and
digital-horn papers) is:
  * a steel diaphragm chopped by contact points hundreds of times a
    second -> a harsh, buzzy, sawtooth-like reed waveform, NOT a sine;
  * usually a PAIR of horns a minor third apart (typical car pair
    405-420 Hz + 500 Hz; disc pair 340-370 + 420-440 Hz);
  * a tone disc / trumpet that boosts overtones around 1.8-3.5 kHz,
    where the ear is most sensitive -> the piercing part;
  * slight pitch spin-up when pressed, roughness/beating between the
    two diaphragms, breath/air noise, and a fast click attack.

So each horn here is built from detuned reed oscillators (harmonic
series to ~8 kHz with formant weighting), pitch envelope, amplitude
roughness, filtered air noise, tanh saturation (diaphragm/trumpet
non-linearity) and peaking filters at the tone-disc resonances.
"""
import math, os, random, struct, wave

SR = 44100
OUT = 'app/src/main/assets/sounds'
random.seed(73)

# ---------- biquad filters (RBJ cookbook) ----------
class Biquad:
    def __init__(self, kind, freq, q, gain_db=0.0):
        A = 10 ** (gain_db / 40.0)
        w = 2 * math.pi * freq / SR
        alpha = math.sin(w) / (2 * q)
        cw = math.cos(w)
        if kind == 'lowpass':
            b0, b1, b2 = (1 - cw) / 2, 1 - cw, (1 - cw) / 2
            a0, a1, a2 = 1 + alpha, -2 * cw, 1 - alpha
        elif kind == 'highpass':
            b0, b1, b2 = (1 + cw) / 2, -(1 + cw), (1 + cw) / 2
            a0, a1, a2 = 1 + alpha, -2 * cw, 1 - alpha
        elif kind == 'bandpass':  # constant 0 dB peak gain
            b0, b1, b2 = alpha, 0.0, -alpha
            a0, a1, a2 = 1 + alpha, -2 * cw, 1 - alpha
        elif kind == 'peak':
            b0 = 1 + alpha * A; b1 = -2 * cw; b2 = 1 - alpha * A
            a0 = 1 + alpha / A; a1 = -2 * cw; a2 = 1 - alpha / A
        else:
            raise ValueError(kind)
        self.b = [b0 / a0, b1 / a0, b2 / a0]
        self.a = [a1 / a0, a2 / a0]
        self.x1 = self.x2 = self.y1 = self.y2 = 0.0

    def run(self, xs):
        b0, b1, b2 = self.b
        a1, a2 = self.a
        x1, x2, y1, y2 = self.x1, self.x2, self.y1, self.y2
        out = []
        for x in xs:
            y = b0 * x + b1 * x1 + b2 * x2 - a1 * y1 - a2 * y2
            out.append(y)
            x2, x1 = x1, x
            y2, y1 = y1, y
        self.x1, self.x2, self.y1, self.y2 = x1, x2, y1, y2
        return out

def chain(xs, specs):
    for spec in specs:
        xs = Biquad(*spec).run(xs)
    return xs

# ---------- one reed/diaphragm oscillator ----------
def reed(freq, dur, brightness=1.0, detune_cents=0.0, phase0=0.0):
    """Buzzy diaphragm tone: harmonic series with formant weighting,
    pitch spin-up, roughness. Returns mono samples."""
    n = int(SR * dur)
    out = [0.0] * n
    f0 = freq * (2 ** (detune_cents / 1200.0))
    # harmonics up to ~8 kHz; amplitude ~1/k^0.75 with tone-disc formants
    harmonics = []
    k = 1
    while f0 * k < 8200 and k <= 28:
        fk = f0 * k
        amp = 1.0 / (k ** 0.75)
        # tone-disc / trumpet resonances ~950 Hz and ~2.4 kHz
        for centre, width, boost in ((950, 650, 1.5), (2400, 900, 1.9), (3800, 1200, 0.9)):
            amp *= 1.0 + boost * math.exp(-((fk - centre) / width) ** 2)
        amp *= brightness ** (k - 1) if k > 1 else 1.0
        harmonics.append((k, amp))
        k += 1
    norm = sum(a for _, a in harmonics)
    phase = phase0
    rough_phase = random.uniform(0, 6.28)
    for i in range(n):
        t = i / SR
        # pitch: starts ~1.6% flat, spins up in ~35 ms, tiny sag after
        spin = 1.0 - 0.016 * math.exp(-t / 0.012)
        wobble = 1.0 + 0.0016 * math.sin(2 * math.pi * 13.0 * t + rough_phase)
        f = f0 * spin * wobble
        phase += 2 * math.pi * f / SR
        v = 0.0
        for k, amp in harmonics:
            # slight phase offset per harmonic = diaphragm asymmetry
            v += amp * math.sin(k * phase + 0.35 * math.sin(k * 1.7))
        v /= norm
        # amplitude roughness: contact-point chatter ~29 Hz + jitter
        rough = 1.0 + 0.07 * math.sin(2 * math.pi * 29.0 * t + rough_phase) \
                      + 0.03 * math.sin(2 * math.pi * 47.0 * t)
        out[i] = v * rough
    return out

def envelope(dur, attack=0.008, release=0.045):
    n = int(SR * dur)
    env = []
    for i in range(n):
        t = i / SR
        if t < attack:
            e = (t / attack) ** 0.6 * 1.12          # click + overshoot
        elif t < attack + 0.05:
            e = 1.12 - 0.12 * (t - attack) / 0.05   # settle to sustain
        else:
            e = 1.0
        remain = dur - t
        if remain < release:
            e *= max(0.0, remain / release) ** 1.4
        env.append(e)
    return env

def blast(freqs, dur, brightness=1.0, noise=0.10, attack=0.008,
          formants=((950, 0.9, 4.0), (2400, 1.1, 5.0)), drive=1.9):
    """One horn blast: detuned reed pair per fundamental + air noise,
    saturation and trumpet formants. Returns (left, right)."""
    n = int(SR * dur)
    env = envelope(dur, attack)
    chans = []
    for ch in range(2):
        mix = [0.0] * n
        for fi, f in enumerate(freqs):
            # two diaphragms per tone, a few cents apart -> beating
            for det in (-4.0, 5.0):
                r = reed(f, dur, brightness,
                         detune_cents=det + (3.0 if ch else -3.0),
                         phase0=random.uniform(0, 6.28))
                g = 1.0 / (len(freqs) * 2)
                for i in range(n):
                    mix[i] += r[i] * g
        # breath / air noise, band-passed where a trumpet hisses
        nz = [random.uniform(-1, 1) for _ in range(n)]
        nz = chain(nz, [('bandpass', 2100, 0.7), ('highpass', 900, 0.7)])
        for i in range(n):
            # noise is loudest at the attack, then settles under the tone
            t = i / SR
            na = noise * (0.45 + 0.9 * math.exp(-t / 0.03))
            mix[i] = (mix[i] + nz[i] * na) * env[i]
        # diaphragm + trumpet non-linearity
        mix = [math.tanh(drive * x) / math.tanh(drive * 0.72) * 0.72 for x in mix]
        specs = [('highpass', 170, 0.7)]
        specs += [('peak', c, q, g) for c, q, g in formants]
        specs += [('lowpass', 6800, 0.7)]
        chans.append(chain(mix, specs))
    return chans

def render(dur, blasts):
    """blasts: list of (start, blast_kwargs) -> stereo mix."""
    n = int(SR * dur)
    left, right = [0.0] * n, [0.0] * n
    for start, kw in blasts:
        l, r = blast(**kw)
        off = int(SR * start)
        for i in range(len(l)):
            if off + i < n:
                left[off + i] += l[i]
                right[off + i] += r[i]
    return left, right

def save(name, left, right):
    peak = max(max(abs(x) for x in left), max(abs(x) for x in right)) or 1
    scale = 0.92 / peak
    os.makedirs(OUT, exist_ok=True)
    with wave.open(os.path.join(OUT, name), 'wb') as w:
        w.setnchannels(2); w.setsampwidth(2); w.setframerate(SR)
        frames = b''.join(
            struct.pack('<hh',
                        int(max(-1, min(1, l * scale)) * 32767),
                        int(max(-1, min(1, r * scale)) * 32767))
            for l, r in zip(left, right))
        w.writeframes(frames)
    rms = math.sqrt(sum(x * x for x in left) / len(left)) * scale
    print(name, round(len(left) / SR, 2), 's  rms', round(rms, 3))

# Classic car: the textbook dual pair 410 + 500 Hz, one firm blast.
save('horn.wav', *render(1.15, [
    (0, dict(freqs=[410, 500], dur=1.05, brightness=0.94, noise=0.09)),
]))
# Truck: deep dual air horn (349 + 415), breathier, slower attack, two blasts.
save('horn_truck.wav', *render(1.5, [
    (0,    dict(freqs=[349, 415], dur=0.55, brightness=0.90, noise=0.20,
                attack=0.020, drive=2.2,
                formants=((750, 0.9, 4.0), (1900, 1.1, 4.0)))),
    (0.68, dict(freqs=[349, 415], dur=0.72, brightness=0.90, noise=0.20,
                attack=0.020, drive=2.2,
                formants=((750, 0.9, 4.0), (1900, 1.1, 4.0)))),
]))
# Sports: brighter, sharper pair 440 + 554, quick double beep.
save('horn_sports.wav', *render(1.0, [
    (0,    dict(freqs=[440, 554], dur=0.26, brightness=1.0, noise=0.07,
                attack=0.005, drive=1.7,
                formants=((1100, 0.9, 4.0), (2800, 1.1, 6.0)))),
    (0.36, dict(freqs=[440, 554], dur=0.52, brightness=1.0, noise=0.07,
                attack=0.005, drive=1.7,
                formants=((1100, 0.9, 4.0), (2800, 1.1, 6.0)))),
]))
# Musical: 5-note melody, each note a real trumpet-horn timbre (+fifth).
notes = [523, 659, 784, 659, 1047]
save('horn_musical.wav', *render(1.3, [
    (i * 0.18, dict(freqs=[f, f * 1.5], dur=0.30 if i == 4 else 0.21,
                    brightness=0.95, noise=0.08, attack=0.007))
    for i, f in enumerate(notes)
]))
# Train: Nathan-style multi-chime chord, long and breathy.
save('horn_train.wav', *render(1.95, [
    (0, dict(freqs=[277, 311, 370, 466], dur=1.85, brightness=0.88,
             noise=0.22, attack=0.035, drive=2.3,
             formants=((650, 0.9, 4.0), (1600, 1.1, 4.0)))),
]))
# Royal: rising dual-tone fanfare blasts.
save('horn_royal.wav', *render(1.7, [
    (0,    dict(freqs=[392, 494], dur=0.30, brightness=0.96, noise=0.08)),
    (0.37, dict(freqs=[523, 659], dur=0.30, brightness=0.96, noise=0.08)),
    (0.74, dict(freqs=[659, 784], dur=0.82, brightness=0.96, noise=0.08)),
]))
print('done')
