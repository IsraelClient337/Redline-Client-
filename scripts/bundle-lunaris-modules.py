#!/usr/bin/env python3
from pathlib import Path
import glob
import sys
import zipfile

if len(sys.argv) != 3:
    raise SystemExit("usage: bundle-lunaris-modules.py <modules.jar> <fabric-language-kotlin.jar>")

modules = Path(sys.argv[1])
kotlin = Path(sys.argv[2])
jars = [Path(p) for p in glob.glob("build/libs/lunaris-client-*.jar")
        if not p.endswith("-sources.jar")]
if not jars:
    raise SystemExit("Lunaris client JAR not found")
target = jars[0]
if not modules.is_file() or not kotlin.is_file():
    raise SystemExit("Nested module JAR or Kotlin runtime is missing")

temporary = target.with_suffix(".bundled.jar")
with zipfile.ZipFile(target, "r") as source, zipfile.ZipFile(temporary, "w", zipfile.ZIP_DEFLATED) as out:
    for item in source.infolist():
        out.writestr(item, source.read(item.filename))
    out.write(modules, "META-INF/jars/lunaris-modules.jar")
    out.write(kotlin, "META-INF/jars/fabric-language-kotlin.jar")
temporary.replace(target)
print(f"Bundled all additional modules into {target}")
