#!/usr/bin/env python3
"""Download a compatible, released Custom Skies Fabric mod and stage it as a nested jar."""
import json
import shutil
import urllib.parse
import urllib.request
import zipfile
from pathlib import Path

GAME_VERSION = "1.21.11"
PROJECT = "custom-skies"
OUTPUT = Path("build/generated/sky-mods/META-INF/jars/custom-skies.jar")
USER_AGENT = "IsraelClient/1.0 (Fabric nested mod resolver)"

def get_json(url):
    request = urllib.request.Request(url, headers={"User-Agent": USER_AGENT, "Accept": "application/json"})
    with urllib.request.urlopen(request, timeout=60) as response:
        return json.loads(response.read().decode("utf-8"))

def main():
    query = urllib.parse.urlencode({
        "game_versions": json.dumps([GAME_VERSION]),
        "loaders": json.dumps(["fabric"]),
        "version_type": "release",
    })
    versions = get_json(f"https://api.modrinth.com/v2/project/{PROJECT}/version?{query}")
    if not versions:
        raise RuntimeError(f"No released Fabric build of {PROJECT} supports Minecraft {GAME_VERSION}.")
    versions.sort(key=lambda item: item.get("date_published", ""), reverse=True)
    version = versions[0]
    files = [item for item in version.get("files", []) if item.get("primary")] or version.get("files", [])
    if not files:
        raise RuntimeError("Modrinth returned no downloadable Custom Skies file.")
    selected = files[0]
    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    request = urllib.request.Request(selected["url"], headers={"User-Agent": USER_AGENT})
    temporary = OUTPUT.with_suffix(".jar.tmp")
    with urllib.request.urlopen(request, timeout=180) as response, temporary.open("wb") as target:
        shutil.copyfileobj(response, target)
    with zipfile.ZipFile(temporary) as jar:
        if jar.testzip() is not None or "fabric.mod.json" not in jar.namelist():
            raise RuntimeError("Downloaded Custom Skies file is not a valid Fabric mod jar.")
    temporary.replace(OUTPUT)
    print(f"Bundled Custom Skies {version.get('version_number', 'unknown')} for Minecraft {GAME_VERSION}: {OUTPUT}")

if __name__ == "__main__":
    main()
