# -*- coding: utf-8 -*-
"""Génère les effets sonores du jeu dans app/src/main/res/raw/ (WAV 16 bits mono)."""
import math
import os
import struct
import wave

SR = 22050
OUT = os.path.join(os.path.dirname(__file__), "..", "app", "src", "main", "res", "raw")


def write_wav(name, samples):
    os.makedirs(OUT, exist_ok=True)
    path = os.path.join(OUT, name)
    with wave.open(path, "wb") as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(SR)
        frames = b"".join(
            struct.pack("<h", max(-32767, min(32767, int(s * 32767)))) for s in samples
        )
        w.writeframes(frames)
    print("%s (%.1f Ko)" % (path, os.path.getsize(path) / 1024))


def tone(freq, dur, vol=0.55, fade=0.006):
    n = int(SR * dur)
    out = []
    for i in range(n):
        t = i / SR
        env = 1.0
        if t < fade:
            env = t / fade
        if dur - t < fade:
            env = min(env, (dur - t) / fade)
        out.append(vol * env * math.sin(2 * math.pi * freq * t))
    return out


def sweep(f0, f1, dur, vol=0.45, fade=0.015):
    n = int(SR * dur)
    out = []
    phase = 0.0
    for i in range(n):
        t = i / (n - 1)
        f = f0 + (f1 - f0) * t
        phase += 2 * math.pi * f / SR
        env = min(1.0, t / fade, (1.0 - t) / fade)
        out.append(vol * env * math.sin(phase))
    return out


def concat(*parts):
    out = []
    for p in parts:
        out.extend(p)
    return out


if __name__ == "__main__":
    write_wav("correct.wav", concat(tone(523.25, 0.10), tone(783.99, 0.17)))
    write_wav("wrong.wav", sweep(220.0, 150.0, 0.35))
    write_wav(
        "win.wav",
        concat(
            tone(523.25, 0.12),
            tone(659.25, 0.12),
            tone(783.99, 0.12),
            tone(1046.50, 0.32, vol=0.6),
        ),
    )
