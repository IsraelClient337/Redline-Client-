#!/usr/bin/env python3
"""Build the Israel Client flag resource pack without external image dependencies."""
from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED
import json, struct, zlib

OUT = Path("dist/Israel_Flag_Resource_Pack.zip")
SIZE = 256
BLUE = (0, 56, 184)
WHITE = (255, 255, 255)

def png_bytes(width, height, pixels):
    raw = bytearray()
    for y in range(height):
        raw.append(0)
        for x in range(width):
            raw.extend(pixels[y * width + x])
    def chunk(kind, data):
        return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind + data) & 0xffffffff)
    return (b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", width, height, 8, 2, 0, 0, 0))
            + chunk(b"IDAT", zlib.compress(bytes(raw), 9)) + chunk(b"IEND", b""))

def paint_line(pixels, width, height, a, b, color, thickness=4):
    x0, y0 = a; x1, y1 = b
    steps = max(abs(x1 - x0), abs(y1 - y0), 1)
    radius = max(1, thickness // 2)
    for step in range(steps + 1):
        x = round(x0 + (x1 - x0) * step / steps)
        y = round(y0 + (y1 - y0) * step / steps)
        for oy in range(-radius, radius + 1):
            for ox in range(-radius, radius + 1):
                px, py = x + ox, y + oy
                if 0 <= px < width and 0 <= py < height:
                    pixels[py * width + px] = color

def make_flag(width=SIZE, height=SIZE):
    pixels = [WHITE] * (width * height)
    stripe = max(12, height // 10)
    for y in list(range(stripe, stripe * 2)) + list(range(height - stripe * 2, height - stripe)):
        for x in range(width):
            pixels[y * width + x] = BLUE
    cx, cy = width // 2, height // 2
    radius = min(width, height) * 0.22
    triangles = [
        [(cx, round(cy-radius)), (round(cx-radius*0.866), round(cy+radius*0.5)), (round(cx+radius*0.866), round(cy+radius*0.5))],
        [(cx, round(cy+radius)), (round(cx-radius*0.866), round(cy-radius*0.5)), (round(cx+radius*0.866), round(cy-radius*0.5))]
    ]
    for triangle in triangles:
        for i in range(3):
            paint_line(pixels, width, height, triangle[i], triangle[(i+1)%3], BLUE, max(4, width//64))
    return png_bytes(width, height, pixels)

def main():
    OUT.parent.mkdir(parents=True, exist_ok=True)
    flag = make_flag()
    atlas = make_flag(SIZE * 6, SIZE)
    with ZipFile(OUT, "w", ZIP_DEFLATED) as pack:
        pack.writestr("pack.mcmeta", json.dumps({"pack":{"description":"Israel Client — Israeli flag menu and skybox","min_format":75,"max_format":75}}, ensure_ascii=False, indent=2))
        for face in range(6):
            pack.writestr(f"assets/minecraft/textures/gui/title/background/panorama_{face}.png", flag)
        pack.writestr("optifine/sky/world0/israel_sky.png", atlas)
        pack.writestr("optifine/sky/world0/sky1.properties",
            "source=./israel_sky.png\nstartFadeIn=0:00\nendFadeIn=0:01\n"
            "startFadeOut=23:59\nendFadeOut=24:00\nrotate=false\n"
            "axis=0.0 1.0 0.0\nblend=replace\nweather=clear rain thunder\n")
        pack.writestr("ISRAEL_CLIENT.txt", "Israel Client original Israeli flag panorama and Skyboxify-compatible skybox.\n")
    print(f"Built {OUT} ({OUT.stat().st_size} bytes)")

if __name__ == "__main__":
    main()
