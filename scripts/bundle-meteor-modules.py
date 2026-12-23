#!/usr/bin/env python3
from pathlib import Path
import glob
import sys
import zipfile

if len(sys.argv) != 2:
    raise SystemExit("usage: bundle-meteor-modules.py <meteor-modules.jar>")

modules = Path(sys.argv[1])
jars = [Path(p) for p in glob.glob("build/libs/lunaris-client-*.jar")
        if not p.endswith("-sources.jar")]
if not jars:
    raise SystemExit("Existing Lunaris client JAR not found")
target = jars[0]
if not modules.is_file():
    raise SystemExit("Native module JAR is missing")

temporary = target.with_suffix(".bundled.jar")
with zipfile.ZipFile(target, "r") as source, zipfile.ZipFile(temporary, "w", zipfile.ZIP_DEFLATED) as out:
    for item in source.infolist():
        out.writestr(item, source.read(item.filename))
    out.write(modules, "META-INF/jars/meteor-modules.jar")
temporary.replace(target)
print(f"Bundled native module package into unchanged Lunaris JAR: {target}")
