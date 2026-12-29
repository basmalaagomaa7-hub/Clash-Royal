"""Synthesizes original sound effects + a looping music track (WAV, 22050 Hz, 16-bit mono).
Run: python3 make_sounds.py OUTDIR
"""
import os, sys, wave
import numpy as np

OUT = sys.argv[1]
os.makedirs(OUT, exist_ok=True)
SR = 22050
rng = np.random.default_rng(3)


def t(sec):
    return np.arange(int(sec * SR)) / SR


def env(n, attack=0.005, decay=None, sec=None):
    """attack ramp then exponential decay (decay = time constant in s)"""
    x = np.arange(n) / SR
    a = np.clip(x / max(attack, 1e-4), 0, 1)
    d = np.exp(-x / decay) if decay else np.ones(n)
    return a * d


def noise(sec):
    return rng.uniform(-1, 1, int(sec * SR))


def lowpass(x, cutoff):
    # simple one-pole filter
    a = np.exp(-2 * np.pi * cutoff / SR)
    y = np.zeros_like(x)
    prev = 0.0
    for i, v in enumerate(x):
        prev = (1 - a) * v + a * prev
        y[i] = prev
    return y


def highpass(x, cutoff):
    return x - lowpass(x, cutoff)


def sweep_sine(f0, f1, sec):
    n = int(sec * SR)
    f = np.geomspace(f0, f1, n)
    return np.sin(2 * np.pi * np.cumsum(f) / SR)


def write(name, x, vol=0.8):
    x = np.asarray(x, dtype=np.float64)
    peak = np.max(np.abs(x)) or 1.0
    x = x / peak * vol
    fade = min(len(x), int(0.01 * SR))
    x[-fade:] *= np.linspace(1, 0, fade)
    data = (x * 32767).astype(np.int16)
    with wave.open(os.path.join(OUT, name + ".wav"), "wb") as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR)
        w.writeframes(data.tobytes())


def pad(x, sec):
    n = int(sec * SR)
    return np.pad(x, (0, max(0, n - len(x))))[:n]


# ---------------------------------------------------------------- effects
def deploy():
    s = 0.28
    thump = sweep_sine(180, 60, s) * env(int(s * SR), 0.002, 0.06)
    whoosh = lowpass(noise(s), 2500) * env(int(s * SR), 0.03, 0.08)
    write("deploy", thump * 0.9 + whoosh * 0.6, 0.6)


def sword():
    s = 0.22
    tt = t(s)
    ring = sum(np.sin(2 * np.pi * f * tt) * a for f, a in ((820, 1), (1330, 0.7), (2170, 0.45), (3100, 0.25)))
    ring *= env(len(tt), 0.001, 0.05)
    click = highpass(noise(s), 1500) * env(len(tt), 0.0005, 0.012)
    write("sword", ring * 0.6 + click, 0.5)


def arrow():
    s = 0.16
    n = noise(s)
    sig = highpass(n, 2500) * env(len(n), 0.002, 0.04)
    twang = np.sin(2 * np.pi * 330 * t(s)) * env(len(n), 0.001, 0.03)
    write("arrow", sig + twang * 0.5, 0.45)


def musket():
    s = 0.45
    n = noise(s)
    crack = n * env(len(n), 0.0005, 0.03)
    boom = sweep_sine(120, 45, s) * env(len(n), 0.001, 0.12)
    tail = lowpass(n, 900) * env(len(n), 0.01, 0.15)
    write("musket", crack * 0.8 + boom + tail * 0.7, 0.55)


def tower_shot():
    # plucked bow (Karplus-Strong)
    s = 0.25
    period = int(SR / 196)
    buf = rng.uniform(-1, 1, period)
    out = np.zeros(int(s * SR))
    for i in range(len(out)):
        out[i] = buf[i % period]
        buf[i % period] = 0.5 * (buf[i % period] + buf[(i + 1) % period]) * 0.996
    write("tower_shot", out * env(len(out), 0.001, 0.08), 0.35)


def cannon():
    s = 0.7
    n = noise(s)
    boom = sweep_sine(110, 35, s) * env(len(n), 0.001, 0.18)
    blast = lowpass(n, 1200) * env(len(n), 0.001, 0.1)
    write("cannon", boom + blast * 0.8, 0.6)


def fireball():
    s = 1.1
    n = noise(s)
    rise = int(0.35 * SR)
    whoosh = lowpass(n[:rise], 3000) * np.linspace(0, 1, rise) ** 2
    exp_n = n[rise:]
    k = len(exp_n)
    blast = lowpass(exp_n, 1400) * env(k, 0.002, 0.22)
    rumble = sweep_sine(90, 30, k / SR) * env(k, 0.002, 0.3)
    crackle = highpass(exp_n, 3000) * env(k, 0.002, 0.08)
    out = np.concatenate([whoosh * 0.6, blast + rumble + crackle * 0.5])
    write("fireball", out, 0.75)


def tower_destroyed():
    s = 1.4
    n = noise(s)
    rumble = lowpass(n, 300) * env(len(n), 0.01, 0.5) * 3
    debris = np.zeros(len(n))
    for _ in range(26):
        at = rng.integers(0, int(1.0 * SR))
        ln = int(rng.uniform(0.02, 0.06) * SR)
        chunk = lowpass(rng.uniform(-1, 1, ln), rng.uniform(800, 2500)) * env(ln, 0.001, 0.015)
        debris[at:at + ln] += chunk[:len(debris[at:at + ln])] * rng.uniform(0.4, 1)
    write("tower_destroyed", rumble + debris * 1.5, 0.8)


def square(f, sec, duty=0.5):
    ph = (f * t(sec)) % 1.0
    return np.where(ph < duty, 1.0, -1.0)


def triangle(f, sec):
    ph = (f * t(sec)) % 1.0
    return 4 * np.abs(ph - 0.5) - 1


def invalid():
    a = square(150, 0.1) * env(int(0.1 * SR), 0.002, 0.08)
    gap = np.zeros(int(0.04 * SR))
    write("invalid", np.concatenate([a, gap, a]) * 0.6, 0.35)


def note(f, sec, wave_fn=square, decay=0.25, duty=0.5):
    if wave_fn is square:
        x = square(f, sec, duty)
    else:
        x = wave_fn(f, sec)
    return x * env(len(x), 0.004, decay)


def midi(n):
    return 440.0 * 2 ** ((n - 69) / 12)


def jingle(notes, name, vol=0.5):
    parts = []
    for (m, d) in notes:
        x = note(midi(m), d, square, decay=d * 0.8, duty=0.25) * 0.5
        x += note(midi(m - 12), d, triangle, decay=d) * 0.6
        parts.append(x)
    write(name, np.concatenate(parts + [np.zeros(int(0.2 * SR))]), vol)


def victory():
    jingle([(67, 0.12), (72, 0.12), (76, 0.12), (79, 0.24), (76, 0.12), (79, 0.6)], "victory")


def defeat():
    jingle([(67, 0.25), (66, 0.25), (65, 0.25), (62, 0.8)], "defeat")


def overtime():
    jingle([(72, 0.12), (72, 0.12), (79, 0.45)], "overtime", 0.45)


# ---------------------------------------------------------------- music loop
def music():
    bpm = 132
    beat = 60 / bpm
    bars = 8
    total = int(bars * 4 * beat * SR)
    out = np.zeros(total)

    def add(x, start_beat, gain):
        i = int(start_beat * beat * SR)
        j = min(total, i + len(x))
        out[i:j] += x[:j - i] * gain

    # D dorian, 8 bars: chords Dm  C  Dm  Am | Dm  F  C  Dm  (roots)
    roots = [50, 48, 50, 45, 50, 53, 48, 50]
    for b, r in enumerate(roots):
        for k in range(4):
            add(note(midi(r - 12 if k % 2 == 0 else r - 5), beat * 0.9, triangle, decay=0.25), b * 4 + k, 0.55)
    melody = [
        (74, 1), (77, 0.5), (76, 0.5), (74, 1), (72, 1),
        (72, 1), (74, 0.5), (72, 0.5), (69, 2),
        (74, 1), (77, 0.5), (79, 0.5), (81, 1), (79, 1),
        (77, 0.5), (76, 0.5), (74, 1), (76, 2),
        (81, 1), (79, 0.5), (77, 0.5), (79, 1), (81, 1),
        (77, 1), (76, 0.5), (74, 0.5), (72, 2),
        (72, 1), (74, 0.5), (76, 0.5), (77, 1), (76, 1),
        (74, 3), (None, 1),
    ]
    pos = 0.0
    for (m, d) in melody:
        if m is not None:
            add(note(midi(m), d * beat * 0.95, square, decay=0.3, duty=0.25), pos, 0.22)
        pos += d
    # drums
    for b in range(bars * 4):
        kick = sweep_sine(140, 45, 0.15) * env(int(0.15 * SR), 0.001, 0.05)
        if b % 2 == 0:
            add(kick, b, 0.7)
        hat = highpass(noise(0.05), 6000) * env(int(0.05 * SR), 0.001, 0.01)
        add(hat, b + 0.5, 0.25)
        if b % 4 == 2:
            snare = lowpass(noise(0.15), 4000) * env(int(0.15 * SR), 0.001, 0.04)
            add(snare, b, 0.45)
    write("music", out, 0.5)


if __name__ == "__main__":
    deploy(); sword(); arrow(); musket(); tower_shot(); cannon(); fireball()
    tower_destroyed(); invalid(); victory(); defeat(); overtime(); music()
    print("sounds done:", sorted(os.listdir(OUT)))
