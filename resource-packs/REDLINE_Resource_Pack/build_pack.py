from PIL import Image, ImageDraw, ImageOps
from pathlib import Path
import random, zipfile, json, urllib.request, io, math

ROOT = Path("resource-packs/REDLINE_Resource_Pack")
OUT = Path("dist/REDLINE_Resource_Pack.zip")
WALLPAPER_URL = "https://www.pixiewall.com/content/wallpapers/medium/51/pixiewall-56jydo.jpg"

def load_wallpaper():
    request = urllib.request.Request(WALLPAPER_URL, headers={"User-Agent": "Mozilla/5.0", "Referer": "https://www.pixiewall.com/wallpaper/anime-girl-with-red-dragon-wings-4k-22552", "Accept": "image/avif,image/webp,image/apng,image/*,*/*;q=0.8"})
    with urllib.request.urlopen(request, timeout=45) as response:
        image = Image.open(io.BytesIO(response.read())).convert("RGB")
    # Selected red dragon-girl wallpaper from PixieWall (artist: mizuiro shodo).
    # Fit without stretching so the character and wings keep their proportions.
    return ImageOps.fit(image, (2048, 1024), method=Image.Resampling.LANCZOS, centering=(0.5, 0.5))

def cube_face(source, face, size=512):
    sw, sh = source.size
    out = Image.new("RGB", (size, size))
    src = source.load()
    dst = out.load()
    # Minecraft title panorama cube faces; each face samples the selected wallpaper.
    for y in range(size):
        v = (2.0 * (y + 0.5) / size) - 1.0
        for x in range(size):
            u = (2.0 * (x + 0.5) / size) - 1.0
            if face == 0: dx, dy, dz = (1, -v, -u)
            elif face == 1: dx, dy, dz = (-1, -v, u)
            elif face == 2: dx, dy, dz = (u, 1, v)
            elif face == 3: dx, dy, dz = (u, -1, -v)
            elif face == 4: dx, dy, dz = (u, -v, 1)
            else: dx, dy, dz = (-u, -v, -1)
            length = math.sqrt(dx*dx + dy*dy + dz*dz)
            dx, dy, dz = dx/length, dy/length, dz/length
            lon = math.atan2(dx, dz)
            lat = math.asin(max(-1.0, min(1.0, dy)))
            sx = int(((lon / (2*math.pi)) + 0.5) * (sw-1)) % sw
            sy = int((0.5 - lat / math.pi) * (sh-1))
            dst[x, y] = src[sx, max(0, min(sh-1, sy))]
    return out

def main():
    title = ROOT / "assets/minecraft/textures/gui/title/background"
    environment = ROOT / "assets/minecraft/textures/environment"
    title.mkdir(parents=True, exist_ok=True)
    environment.mkdir(parents=True, exist_ok=True)

    wallpaper = load_wallpaper()
    for i in range(6):
        cube_face(wallpaper, i).save(title / f"panorama_{i}.png")

    moon = Image.new("RGBA", (256, 128), (0, 0, 0, 0))
    md = ImageDraw.Draw(moon)
    for i in range(8):
        x, y = (i % 4) * 64, (i // 4) * 64
        md.ellipse((x+7,y+7,x+57,y+57), fill=(190,30,48,255))
        if i in (1,2,3):
            md.ellipse((x+7+i*5,y+7,x+57,y+57), fill=(10,7,18,255))
        elif i in (5,6,7):
            md.ellipse((x+7,y+7,x+57-(i-4)*5,y+57), fill=(10,7,18,255))
        elif i == 4:
            md.rectangle((x+7,y+7,x+57,y+57), fill=(10,7,18,255))
    moon.save(environment / "moon_phases.png")

    metadata = {"pack": {"pack_format": 75, "description": "REDLINE • Crimson Dragon • pack-v3"}}
    (ROOT / "pack.mcmeta").write_text(json.dumps(metadata, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    (ROOT / "INSTALL.txt").write_text(
        "REDLINE RESOURCE PACK — Minecraft Java 1.21.11\n"
        "This pack is downloaded and enabled automatically by REDLINE Client.\n"
        "Pack version: v3.\nWallpaper: Anime Girl With Red Dragon Wings 4k — mizuiro shodo (PixieWall).\nSource: https://www.pixiewall.com/wallpaper/anime-girl-with-red-dragon-wings-4k-22552\n\n",
        encoding="utf-8"
    )

    OUT.parent.mkdir(parents=True, exist_ok=True)
    with zipfile.ZipFile(OUT, "w", zipfile.ZIP_DEFLATED) as archive:
        archive.write(ROOT / "pack.mcmeta", "pack.mcmeta")
        archive.write(ROOT / "INSTALL.txt", "INSTALL.txt")
        for file in (ROOT / "assets").rglob("*"):
            if file.is_file():
                archive.write(file, file.relative_to(ROOT))
    print(f"Built {OUT} ({OUT.stat().st_size} bytes)")

if __name__ == "__main__":
    main()
