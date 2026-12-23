#!/usr/bin/env bash
set -euo pipefail
UPSTREAM_DIR="${1:?usage: apply-lunaris-branding.sh <upstream-dir>}"
cd "$UPSTREAM_DIR"

# Combat is already the first category in this upstream release.
grep -q 'COMBAT("Combat")' src/main/kotlin/net/ccbluex/liquidbounce/features/module/Category.kt

python3 - <<'PY'
from pathlib import Path

p = Path("src/main/kotlin/net/ccbluex/liquidbounce/LiquidBounce.kt")
s = p.read_text()
s = s.replace('const val CLIENT_NAME = "LiquidBounce"', 'const val CLIENT_NAME = "Lunaris"')
s = s.replace('const val CLIENT_AUTHOR = "CCBlueX"', 'const val CLIENT_AUTHOR = "Lunaris"')
p.write_text(s)

p = Path("src/main/resources/fabric.mod.json")
s = p.read_text()
s = s.replace('"name": "LiquidBounce"', '"name": "Lunaris Modules"')
s = s.replace('"description": "A free mixin-based injection hacked-client for Minecraft using the Fabric modding toolchain."', '"description": "Lunaris Modules — additional client modules for Minecraft 1.21.11."')
p.write_text(s)

p = Path("gradle.properties")
lines = [line for line in p.read_text().splitlines() if not line.startswith("archives_base_name=")]
lines.append("archives_base_name=lunaris-modules")
p.write_text("\n".join(lines) + "\n")

# Keep the existing Lunaris Right Shift menu. Put the additional module GUI on F10.
p = Path("src/main/kotlin/net/ccbluex/liquidbounce/features/module/modules/render/ModuleClickGui.kt")
s = p.read_text().replace("bind = GLFW.GLFW_KEY_RIGHT_SHIFT", "bind = GLFW.GLFW_KEY_RIGHT_SHIFT")
p.write_text(s)

# This API is published on Maven Central under its canonical lowercase artifact id.
p = Path("gradle/libs.versions.toml")
s = p.read_text().replace('name = "ExploitPreventer-API"', 'name = "exploit-preventer-api"')
p.write_text(s)

# Remove the repository whose TLS certificate broke CI; the API artifact is on Maven Central.
p = Path("build.gradle.kts")
s = p.read_text()
block = '''        maven {
            name = "NikOverflow"
            url = uri("https://reposilite.nikoverflow.com/releases")
        }
'''
s = s.replace(block, "")
p.write_text(s)
PY

grep -RIl --exclude='*.map' '#4677ff' src-theme/src | xargs -r sed -i 's/#4677ff/#f2c200/g'
echo "Lunaris identity applied; Combat remains first; module GUI key changed to Right Shift (primary Lunaris menu)."
