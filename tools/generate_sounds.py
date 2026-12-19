#!/usr/bin/env python3
"""Download and package the nineteen approved original hit sounds for Israel Client."""
import json
import shutil
import subprocess
import urllib.request
from pathlib import Path

ROOT = Path("src/main/resources/assets/redlineclient")
OUT = ROOT / "sounds" / "hit"
OUT.mkdir(parents=True, exist_ok=True)

# Original meme/UI sound effects from the 3kh0 soundboard repository.
# The repository is distributed under Apache-2.0; its license is bundled below.
SOUNDBOARD = "https://raw.githubusercontent.com/3kh0/soundboard/main/sounds/"
DOWNLOADS = {
    "uwu": SOUNDBOARD + "uwu.mp3",
    "vine_boom": SOUNDBOARD + "vine-boom.mp3",
    "bruh": SOUNDBOARD + "bruh.mp3",
    "metal_pipe": SOUNDBOARD + "metalpipe.mp3",
    "windows_error": SOUNDBOARD + "WinError.mp3",
    "oof": SOUNDBOARD + "oof.mp3",
    "discord": SOUNDBOARD + "discord-notification.mp3",
    "amongus": SOUNDBOARD + "amongus.mp3",
    "emotional_damage": SOUNDBOARD + "emotional-damage.mp3",
    "airhorn": SOUNDBOARD + "airhorn.mp3",
    "bonk": SOUNDBOARD + "bonk.mp3",
    "gta_wasted": SOUNDBOARD + "gta5-wasted.mp3",
    "fart": SOUNDBOARD + "fart.mp3",
    "anime_wow": SOUNDBOARD + "anime-wow.mp3",
    "to_be_continued": SOUNDBOARD + "to-be-continued.mp3",
    "triple": SOUNDBOARD + "oh-baby-a-triple.mp3",
    "sad_violin": SOUNDBOARD + "sad-violin.mp3",
    "john_cena": SOUNDBOARD + "john-cena-intro.mp3",
}

def download(url):
    request = urllib.request.Request(url, headers={"User-Agent": "IsraelClient-SoundAssets/1.0"})
    with urllib.request.urlopen(request, timeout=60) as response:
        return response.read()

def convert_mp3(name, url):
    mp3_path = OUT / (name + ".mp3")
    ogg_path = OUT / (name + ".ogg")
    mp3_path.write_bytes(download(url))
    subprocess.run([
        "ffmpeg", "-hide_banner", "-loglevel", "error", "-y",
        "-i", str(mp3_path), "-vn", "-c:a", "libvorbis", "-q:a", "4",
        str(ogg_path)
    ], check=True)
    mp3_path.unlink()

for name, url in DOWNLOADS.items():
    convert_mp3(name, url)

# Metal Hit: original Kenney Impact Sounds OGG mirrored in an open-source
# project. The source pack is CC0 1.0; download the OGG directly rather than
# relying on Kenney's ZIP endpoint (which may return an HTML challenge page).
kenney_metal_url = (
    "https://raw.githubusercontent.com/drwhut/tabletop-club/"
    "84bf0000798312ae1a88cca91cdf97b3688c05f9/"
    "game/Sounds/MetalLight/impactMetal_light_000.ogg"
)
metal_data = download(kenney_metal_url)
if not metal_data.startswith(b"OggS"):
    raise RuntimeError("Metal Hit download is not a valid OGG file")
(OUT / "metal_hit.ogg").write_bytes(metal_data)

# Keep the source license and provenance alongside the bundled audio.
license_text = download("https://raw.githubusercontent.com/3kh0/soundboard/main/LICENSE").decode("utf-8")
(ROOT / "sounds" / "THIRD_PARTY_NOTICES.txt").write_text(
    "Israel Client hit sounds\n\n"
    "UwU, Vine Boom, Bruh, Metal Pipe, Windows XP Error, Roblox Oof, and Discord Ping: "
    "3kh0/soundboard, distributed under the Apache License 2.0.\n\n"
    "Metal Hit: Kenney Impact Sounds (original OGG mirrored by drwhut/tabletop-club), CC0 1.0.\n\n"
    "Apache License 2.0 text follows:\n\n" + license_text,
    encoding="utf-8"
)

events = ["uwu", "metal_hit", "vine_boom", "bruh",
          "metal_pipe", "windows_error", "oof", "discord", "amongus",
          "emotional_damage", "airhorn", "bonk", "gta_wasted", "fart",
          "anime_wow", "to_be_continued", "triple", "sad_violin", "john_cena"]
sounds = {
    "hit." + event: {"sounds": [{"name": "redlineclient:hit/" + event, "volume": 1.0}]}
    for event in events
}
(ROOT / "sounds.json").write_text(
    json.dumps(sounds, ensure_ascii=False, indent=2) + "\n", encoding="utf-8"
)
print("Downloaded and packaged 19 original REDLINE Client hit sounds.")
