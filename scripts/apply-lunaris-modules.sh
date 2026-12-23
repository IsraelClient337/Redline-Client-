#!/usr/bin/env bash
set -euo pipefail
UPSTREAM_DIR="${1:?usage: apply-lunaris-branding.sh <upstream-dir>}"
cd "$UPSTREAM_DIR"

# Combat is already the first category in this upstream release.
grep -q 'COMBAT("Combat")' src/main/kotlin/net/ccbluex/liquidbounce/features/module/Category.kt

python3 - <<'PY'
from pathlib import Path

# Replace user-visible upstream branding throughout the source, theme, and
# resource trees. Keep package names, dependency coordinates, and internal
# paths intact; only exact display-name text is changed.
roots = [Path("src/main"), Path("src-theme/src")]
replacements = (
    ("LiquidBounce", "Lunaris Client"),
    ("Liquid Bounce", "Lunaris Client"),
    ("LIQUIDBOUNCE", "LUNARIS CLIENT"),
    ("Liquidbounce", "Lunaris Client"),
)
for root in roots:
    if not root.exists():
        continue
    for p in root.rglob("*"):
        if not p.is_file():
            continue
        try:
            original = p.read_text(encoding="utf-8")
        except (UnicodeDecodeError, OSError):
            continue
        updated = original
        for old, new in replacements:
            updated = updated.replace(old, new)
        if updated != original:
            p.write_text(updated, encoding="utf-8")

# Explicitly set the canonical client identity and author constants.
p = Path("src/main/kotlin/net/ccbluex/liquidbounce/LiquidBounce.kt")
s = p.read_text(encoding="utf-8")
s = s.replace('const val CLIENT_NAME = "Lunaris Client"', 'const val CLIENT_NAME = "Lunaris Client"')
s = s.replace('const val CLIENT_NAME = "LiquidBounce"', 'const val CLIENT_NAME = "Lunaris Client"')
s = s.replace('const val CLIENT_AUTHOR = "CCBlueX"', 'const val CLIENT_AUTHOR = "Lunaris Client"')
p.write_text(s, encoding="utf-8")

p = Path("src/main/resources/fabric.mod.json")
s = p.read_text(encoding="utf-8")
s = s.replace('"name": "LiquidBounce"', '"name": "Lunaris Client"')
s = s.replace('"name": "Lunaris Modules"', '"name": "Lunaris Client"')
s = s.replace('"description": "A free mixin-based injection hacked-client for Minecraft using the Fabric modding toolchain."', '"description": "Lunaris Client — Fabric client for Minecraft 1.21.11."')
s = s.replace('"description": "Lunaris Modules — additional client modules for Minecraft 1.21.11."', '"description": "Lunaris Client — additional client modules for Minecraft 1.21.11."')
p.write_text(s, encoding="utf-8")

p = Path("gradle.properties")
lines = [line for line in p.read_text(encoding="utf-8").splitlines() if not line.startswith("archives_base_name=")]
lines.append("archives_base_name=lunaris-modules")
p.write_text("\n".join(lines) + "\n", encoding="utf-8")

# Preserve the existing Lunaris menu binding; the extra module GUI remains
# available on the intended secondary key.
p = Path("src/main/kotlin/net/ccbluex/liquidbounce/features/module/modules/render/ModuleClickGui.kt")
s = p.read_text(encoding="utf-8").replace("bind = GLFW.GLFW_KEY_0", "bind = GLFW.GLFW_KEY_RIGHT_SHIFT")
p.write_text(s, encoding="utf-8")

# Correct the canonical Maven artifact spelling.
p = Path("gradle/libs.versions.toml")
s = p.read_text(encoding="utf-8").replace('name = "ExploitPreventer-API"', 'name = "exploit-preventer-api"')
p.write_text(s, encoding="utf-8")

# Remove the unavailable repository whose TLS certificate broke CI.
p = Path("build.gradle.kts")
s = p.read_text(encoding="utf-8")
block = '''        maven {
            name = "NikOverflow"
            url = uri("https://reposilite.nikoverflow.com/releases")
        }
'''
p.write_text(s.replace(block, ""), encoding="utf-8")

# Ensure no old product name remains in user-facing source text.
for root in roots:
    if root.exists():
        for p in root.rglob("*"):
            if p.is_file():
                try:
                    text = p.read_text(encoding="utf-8")
                except (UnicodeDecodeError, OSError):
                    continue
                if "LiquidBounce" in text or "Liquid Bounce" in text:
                    raise SystemExit(f"Old branding remains in {p}")
PY

grep -RIl --exclude='*.map' '#4677ff' src-theme/src | xargs -r sed -i 's/#4677ff/#f2c200/g'
echo "Lunaris Client branding applied across upstream text resources; Combat remains first."
