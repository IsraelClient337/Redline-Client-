from PIL import Image, ImageDraw, ImageFilter
from pathlib import Path
import random, zipfile, json

ROOT = Path("resource-packs/REDLINE_Resource_Pack")
OUT = Path("dist/REDLINE_Resource_Pack.zip")
random.seed(51)

def panorama(face):
    w = h = 512
    im = Image.new("RGB", (w,h))
    px = im.load()
    for y in range(h):
        t = y / h
        c = (int(7+10*t), int(4+3*t), int(18+14*t))
        for x in range(w):
            n = random.randrange(4)
            px[x,y] = tuple(min(255,v+n) for v in c)
    d = ImageDraw.Draw(im, "RGBA")
    for _ in range(180):
        x,y = random.randrange(w),random.randrange(340)
        d.ellipse((x,y,x+2,y+2), fill=(255,190,190,random.randrange(90,230)))
    # crimson moon
    mx,my = (350,155) if face in (0,1,5) else (170,145)
    r = 82
    d.ellipse((mx-r-12,my-r-12,mx+r+12,my+r+12), fill=(180,12,36,45))
    d.ellipse((mx-r,my-r,mx+r,my+r), fill=(173,22,43,255))
    d.ellipse((mx-r+10,my-r+8,mx+r-10,my+r-8), fill=(213,49,58,255))
    for _ in range(18):
        x=random.randint(mx-r+12,mx+r-12); y=random.randint(my-r+12,my+r-12)
        if (x-mx)**2+(y-my)**2 < (r-12)**2:
            q=random.randint(3,10)
            d.ellipse((x-q,y-q,x+q,y+q), fill=(115,15,35,65))
    # distant mountains and pagoda
    d.polygon([(0,380),(80,345),(160,390),(255,340),(360,390),(512,350),(512,512),(0,512)], fill=(9,6,18,255))
    cx = 90 if face in (0,1,2) else 420
    d.rectangle((cx-5,355,cx+5,512), fill=(3,3,10,255))
    for yy,ww in [(330,90),(365,72),(400,54)]:
        d.polygon([(cx-ww//2,yy+15),(cx+ww//2,yy+15),(cx+ww//2-10,yy+24),(cx-ww//2+10,yy+24)], fill=(3,3,10,255))
        d.rectangle((cx-ww//3,yy+22,cx+ww//3,yy+47), fill=(3,3,10,255))
    d.line((cx-48,345,cx,318,cx+48,345), fill=(3,3,10,255), width=6)
    # anime-inspired girl silhouette in foreground, kept stylized and non-photoreal
    if face in (0,1,5):
        gx,gy = (350,365)
        d.ellipse((gx-30,gy-95,gx+30,gy-35), fill=(5,4,13,255))
        d.polygon([(gx-30,gy-80),(gx-55,gy-25),(gx-43,gy+25),(gx-18,gy-28)], fill=(5,4,13,255))
        d.polygon([(gx+27,gy-82),(gx+54,gy-15),(gx+42,gy+36),(gx+18,gy-25)], fill=(5,4,13,255))
        d.polygon([(gx-25,gy-38),(gx+25,gy-38),(gx+47,gy+100),(gx-52,gy+100)], fill=(5,4,13,255))
        d.polygon([(gx-22,gy+95),(gx-10,gy+95),(gx-20,gy+145),(gx-37,gy+145)], fill=(5,4,13,255))
        d.polygon([(gx+10,gy+95),(gx+24,gy+95),(gx+39,gy+145),(gx+20,gy+145)], fill=(5,4,13,255))
    return im

def main():
    (ROOT/"assets/minecraft/textures/gui/title/background").mkdir(parents=True, exist_ok=True)
    (ROOT/"assets/minecraft/textures/environment").mkdir(parents=True, exist_ok=True)
    for i in range(6):
        panorama(i).save(ROOT/f"assets/minecraft/textures/gui/title/background/panorama_{i}.png")
    # red-tinted moon atlas, 4 columns x 2 rows
    moon = Image.new("RGBA",(256,128),(0,0,0,0))
    md=ImageDraw.Draw(moon)
    for i in range(8):
        x=(i%4)*64; y=(i//4)*64
        md.ellipse((x+7,y+7,x+57,y+57), fill=(190,30,48,255))
        phase=i
        if phase in (1,2,3):
            md.ellipse((x+7+phase*5,y+7,x+57,y+57), fill=(10,7,18,255))
        elif phase in (5,6,7):
            md.ellipse((x+7,y+7,x+57-(phase-4)*5,y+57), fill=(10,7,18,255))
        elif phase==4:
            md.rectangle((x+7,y+7,x+57,y+57), fill=(10,7,18,255))
    moon.save(ROOT/"assets/minecraft/textures/environment/moon_phases.png")
    (ROOT/"pack.mcmeta").write_text(json.dumps({"pack":{"pack_format":75,"description":"REDLINE • Crimson Moon"}},ensure_ascii=False,indent=2)+"\n",encoding="utf-8")
    (ROOT/"INSTALL.txt").write_text("REDLINE RESOURCE PACK — Minecraft Java 1.21.11\n\n1. Put REDLINE_Resource_Pack.zip into .minecraft/resourcepacks.\n2. Open Options → Resource Packs and enable it.\n\nIncludes a custom crimson Japanese-night panorama for the title screen and a red moon texture in the normal game sky. A full custom 3D skybox with a character requires a compatible sky-rendering mod; vanilla resource packs cannot replace the entire world sky.\n",encoding="utf-8")
    OUT.parent.mkdir(parents=True,exist_ok=True)
    with zipfile.ZipFile(OUT,"w",zipfile.ZIP_DEFLATED) as z:
        for p in ROOT.rglob("*"):
            if p.is_file():
                z.write(p,p.relative_to(ROOT))
    print(f"Built {OUT} ({OUT.stat().st_size} bytes)")

if __name__ == "__main__":
    main()
