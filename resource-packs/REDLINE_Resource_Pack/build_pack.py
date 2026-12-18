from pathlib import Path
from urllib.request import Request, urlopen
from zipfile import ZipFile, ZIP_DEFLATED
import json
import shutil
import tempfile

PROJECT_ID = "kX2JyPnN"
MINECRAFT_VERSION = "1.21.11"
PROJECT_URL = "https://modrinth.com/mod/cpvp-miku-nakano-anime-sky"
LICENSE_URL = "https://creativecommons.org/licenses/by/4.0/"
AUTHOR = "Shymaa"
OUT = Path("dist/REDLINE_Resource_Pack.zip")
USER_AGENT = "ChineClient/1.0 (resource-pack build)"

def get_json(url):
    request = Request(url, headers={"User-Agent": USER_AGENT, "Accept": "application/json"})
    with urlopen(request, timeout=60) as response:
        return json.loads(response.read().decode("utf-8"))

def download_file(url, destination):
    request = Request(url, headers={"User-Agent": USER_AGENT})
    with urlopen(request, timeout=180) as response, destination.open("wb") as output:
        shutil.copyfileobj(response, output)

def main():
    versions = get_json(f"https://api.modrinth.com/v2/project/{PROJECT_ID}/version")
    compatible = [v for v in versions if MINECRAFT_VERSION in v.get("game_versions", []) and v.get("version_type") == "release"]
    if not compatible:
        compatible = [v for v in versions if any(x.startswith("1.21.") for x in v.get("game_versions", [])) and v.get("version_type") == "release"]
    if not compatible:
        raise RuntimeError(f"No released Miku Nakano pack supports Minecraft {MINECRAFT_VERSION}.")
    compatible.sort(key=lambda v: v.get("date_published", ""), reverse=True)
    version = compatible[0]
    files = [f for f in version.get("files", []) if f.get("primary")] or version.get("files", [])
    if not files:
        raise RuntimeError("Modrinth returned a version without downloadable files.")
    selected = files[0]
    OUT.parent.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory(prefix="chine-miku-") as temp_dir:
        downloaded = Path(temp_dir) / "miku-pack.zip"
        download_file(selected["url"], downloaded)
        if downloaded.stat().st_size < 1024:
            raise RuntimeError("Downloaded Miku resource pack is unexpectedly small.")
        with ZipFile(downloaded, "r") as source:
            names = set(source.namelist())
            if "pack.mcmeta" not in names or not any(n.startswith("assets/") for n in names):
                raise RuntimeError("Downloaded archive is not a valid Minecraft resource pack root.")
            if source.testzip() is not None:
                raise RuntimeError("Downloaded Miku resource pack failed ZIP integrity validation.")
            attribution = (
                "Chine Client — bundled resource pack attribution\n"
                f"Pack: {version.get('name', selected.get('filename', 'Miku Nakano + Anime Sky'))}\n"
                f"Creator: {AUTHOR}\nSource: {PROJECT_URL}\n"
                f"License: Creative Commons Attribution 4.0 International (CC BY 4.0)\n"
                f"License text: {LICENSE_URL}\n\n"
                "Original resource-pack files are included unmodified.\n"
                "Bundled by Chine Client; not an official Minecraft or Modrinth product.\n"
            )
            with ZipFile(OUT, "w", ZIP_DEFLATED) as target:
                for info in source.infolist():
                    target.writestr(info, source.read(info.filename))
                target.writestr("CHINE_CLIENT_ATTRIBUTION.txt", attribution)
    print(f"Built {OUT} from Modrinth {version.get('version_number', 'unknown')} ({selected.get('filename', 'pack.zip')}) — {OUT.stat().st_size} bytes")

if __name__ == "__main__":
    main()
