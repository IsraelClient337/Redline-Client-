#!/usr/bin/env python3
"""Fetch the pinned Modrinth .mrpack and bundle its client mod JARs into APK assets."""
import hashlib
import json
import pathlib
import urllib.request
import zipfile
import io

VERSION_ID = "Ul6L0cRc"
OUT = pathlib.Path("android-launcher/app/src/main/assets/mods")
USER_AGENT = "REDLINE-Client/0.2.0 (modpack bundler)"

def get_json(url):
    req = urllib.request.Request(url, headers={"User-Agent": USER_AGENT})
    with urllib.request.urlopen(req, timeout=60) as response:
        return json.load(response)

def download(url):
    req = urllib.request.Request(url, headers={"User-Agent": USER_AGENT})
    with urllib.request.urlopen(req, timeout=120) as response:
        return response.read()

def main():
    OUT.mkdir(parents=True, exist_ok=True)
    version = get_json(f"https://api.modrinth.com/v2/version/{VERSION_ID}")
    pack_file = next((f for f in version["files"] if f.get("filename", "").endswith(".mrpack")), None)
    if not pack_file:
        raise RuntimeError("Pinned Modrinth version has no .mrpack file")
    archive = zipfile.ZipFile(io.BytesIO(download(pack_file["url"])))
    index = json.loads(archive.read("modrinth.index.json"))
    bundled = []
    for entry in index.get("files", []):
        path = entry.get("path", "")
        if not path.startswith("mods/") or not path.lower().endswith(".jar"):
            continue
        if entry.get("env", {}).get("client") == "unsupported":
            continue
        urls = entry.get("downloads", [])
        if not urls:
            continue
        data = download(urls[0])
        expected = entry.get("hashes", {}).get("sha512")
        if expected and hashlib.sha512(data).hexdigest() != expected:
            raise RuntimeError(f"SHA-512 mismatch for {path}")
        filename = pathlib.PurePosixPath(path).name
        (OUT / filename).write_bytes(data)
        bundled.append(filename)
    if not bundled:
        raise RuntimeError("No client mod JARs were found in the selected pack")
    (OUT / "manifest.json").write_text(
        json.dumps({"source": "Modrinth", "versionId": VERSION_ID,
                    "minecraftVersion": "1.21.11", "loader": "neoforge",
                    "files": bundled}, indent=2),
        encoding="utf-8"
    )
    print(f"Bundled {len(bundled)} client mod JARs: {', '.join(bundled)}")

if __name__ == "__main__":
    main()
