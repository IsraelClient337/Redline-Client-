#!/usr/bin/env python3
"""Generate small original REDLINE hit sounds for the client JAR."""
import json, math, os, struct, subprocess, wave
from pathlib import Path

ROOT = Path("src/main/resources/assets/redlineclient")
OUT = ROOT / "sounds" / "hit"
OUT.mkdir(parents=True, exist_ok=True)
SR = 44100
DURATION = 0.72
N = int(SR * DURATION)
TAU = 2.0 * math.pi

def render(name, fn):
    path_wav = OUT / (name + ".wav")
    path_ogg = OUT / (name + ".ogg")
    frames = bytearray()
    for i in range(N):
        t = i / SR
        sample = max(-1.0, min(1.0, fn(t)))
        sample = math.tanh(sample * 1.7) * 0.82
        frames.extend(struct.pack("<h", int(sample * 32767)))
    with wave.open(str(path_wav), "wb") as wav:
        wav.setnchannels(1)
        wav.setsampwidth(2)
        wav.setframerate(SR)
        wav.writeframes(frames)
    subprocess.run(["ffmpeg", "-hide_banner", "-loglevel", "error", "-y",
                    "-i", str(path_wav), "-c:a", "libvorbis", "-q:a", "3", str(path_ogg)],
                   check=True)
    path_wav.unlink()

def env(t, decay):
    return math.exp(-t / decay)

def tone(t, freqs, amps, decay):
    return sum(a * math.sin(TAU * f * t) for f, a in zip(freqs, amps)) * env(t, decay)

render("apple_pay", lambda t: (tone(t, [880, 1320, 1760], [.34,.4,.26], .23)
       + tone(max(0,t-.17), [1175,1760,2349], [.2,.45,.35], .25) * math.exp(-((t-.17)/.12)**2)) * min(1,t/.01))
render("uwu", lambda t: (math.sin(TAU*(620+520*t)*t)+.35*math.sin(TAU*(1240+900*t)*t))*env(t,.42))
render("metal_hit", lambda t: tone(t,[185,421,713,1080],[.42,.28,.18,.12],.56))
render("vine_boom", lambda t: tone(t,[52,78,104],[.6,.28,.12],.48))
render("bruh", lambda t: math.sin(TAU*(180-95*t)*t)*env(t,.48)+.2*math.sin(TAU*90*t)*env(t,.3))
render("metal_pipe", lambda t: tone(t,[330,660,990,1480],[.3,.25,.25,.2],.62))
render("windows_error", lambda t: (math.sin(TAU*440*t) if t<.22 else (math.sin(TAU*330*t) if .27<t<.55 else 0))*env(t,.6))
render("oof", lambda t: tone(t,[95,145,210],[.55,.3,.15],.38))
render("discord", lambda t: tone(t,[784,988,1175],[.35,.35,.3],.3)
       + .4*math.sin(TAU*1568*t)*math.exp(-((t-.23)/.16)**2))
render("alarm", lambda t: math.sin(TAU*(740+180*math.sin(TAU*3*t))*t)
       * (.5+.5*math.sin(TAU*3*t))*env(t,.8))

events = ["apple_pay","uwu","metal_hit","vine_boom","bruh","metal_pipe",
          "windows_error","oof","discord","alarm"]
sounds = {}
for event in events:
    sounds["hit." + event] = {"sounds":[{"name":"redlineclient:hit/" + event, "volume":1.0}]}
(ROOT / "sounds.json").write_text(json.dumps(sounds, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
print("Generated 10 REDLINE OGG hit sounds.")
