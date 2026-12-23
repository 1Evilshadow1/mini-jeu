#!/usr/bin/env python3
"""Genere les ressources sonores du jeu (fichiers WAV 16 bits mono).

Usage : python3 tools/generate_sounds.py
Les fichiers sont ecrits dans src/main/resources/tn/client/space_invaders/sounds/.
"""

import math
import os
import random
import struct
import wave

SAMPLE_RATE = 22050
OUT_DIR = os.path.join(
    os.path.dirname(os.path.dirname(os.path.abspath(__file__))),
    "src", "main", "resources", "tn", "client", "space_invaders", "sounds",
)


def write_wav(name, samples):
    path = os.path.join(OUT_DIR, name)
    with wave.open(path, "w") as wav:
        wav.setnchannels(1)
        wav.setsampwidth(2)
        wav.setframerate(SAMPLE_RATE)
        frames = b"".join(struct.pack("<h", max(-32767, min(32767, int(s * 32767)))) for s in samples)
        wav.writeframes(frames)
    print("ecrit :", path)


def square(freq, duration, volume=0.5):
    """Signal carre (typique des jeux d'arcade)."""
    samples = []
    for i in range(int(SAMPLE_RATE * duration)):
        t = i / SAMPLE_RATE
        value = 1.0 if math.sin(2 * math.pi * freq * t) >= 0 else -1.0
        samples.append(value * volume)
    return samples


def sweep(freq_start, freq_end, duration, volume=0.5, kind="square"):
    """Frequence qui varie lineairement de start a end."""
    samples = []
    total = int(SAMPLE_RATE * duration)
    for i in range(total):
        t = i / SAMPLE_RATE
        freq = freq_start + (freq_end - freq_start) * (i / total)
        value = math.sin(2 * math.pi * freq * t)
        if kind == "square":
            value = 1.0 if value >= 0 else -1.0
        samples.append(value * volume)
    return samples


def noise(duration, volume=0.6, decay=6.0):
    """Bruit blanc avec attenuation exponentielle (explosion)."""
    samples = []
    for i in range(int(SAMPLE_RATE * duration)):
        t = i / SAMPLE_RATE
        samples.append(random.uniform(-1, 1) * volume * math.exp(-decay * t))
    return samples


def mix(*tracks):
    length = max(len(track) for track in tracks)
    result = [0.0] * length
    for track in tracks:
        for i, value in enumerate(track):
            result[i] += value
    return [max(-1.0, min(1.0, value)) for value in result]


def silence(duration):
    return [0.0] * int(SAMPLE_RATE * duration)


def main():
    os.makedirs(OUT_DIR, exist_ok=True)

    # Tir du joueur : bip descendant tres court.
    write_wav("shoot.wav", mix(sweep(900, 400, 0.12, 0.35), silence(0.02)))

    # Alien detruit : deux notes descendantes.
    write_wav("invaderkilled.wav",
              mix(square(660, 0.09, 0.4), silence(0.02), square(440, 0.12, 0.4), silence(0.04)))

    # Explosion du joueur : bruit attenué + basse.
    write_wav("explosion.wav", mix(noise(0.55, 0.7, 7.0), sweep(220, 60, 0.4, 0.35)))

    # Selection dans un menu : clic court.
    write_wav("select.wav", mix(square(1200, 0.05, 0.3), silence(0.02)))

    # Bonus ramasse : arpege montant.
    write_wav("powerup.wav",
              mix(square(523, 0.07, 0.35), silence(0.01),
                  square(659, 0.07, 0.35), silence(0.01),
                  square(784, 0.12, 0.35)))

    # Musique de fond : la descendinge en 4 notes du Space Invaders original,
    # jouee sur une boucle de 8 temps.
    notes = [110, 98, 87.31, 82.41]
    track = []
    for beat in range(16):
        track += square(notes[beat % 4], 0.16, 0.28)
        track += silence(0.04)
    write_wav("spaceinvaders1.wav", track)


if __name__ == "__main__":
    main()
