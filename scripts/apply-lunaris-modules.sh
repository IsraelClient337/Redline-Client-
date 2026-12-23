#!/usr/bin/env bash
set -euo pipefail
UPSTREAM_DIR="${1:?usage: apply-lunaris-branding.sh <upstream-dir>}"
cd "$UPSTREAM_DIR"

# Combat is already the first category in this upstream release.
grep -q 'COMBAT("Combat")' src/main/kotlin/net/ccbluex/liquidbounce/features/module/Category.kt

python3 - <<'PY'
from pathlib import Path

# Replace user-visible upstream branding while preserving upstream license
# headers and copyright notices verbatim.
roots = [Path("src/main"), Path("src-theme/src"), Path("src-theme/public")]
replacements = (
    ("LiquidBounce", "Lunaris Client"),
    ("Liquid Bounce", "Lunaris Client"),
    ("LIQUIDBOUNCE", "LUNARIS CLIENT"),
    ("Liquidbounce", "Lunaris Client"),
)
def is_comment_or_license(line):
    stripped = line.lstrip()
    return stripped.startswith(("//", "/*", "*", "<!--", "-->", "#"))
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
        updated_lines = []
        changed = False
        for line in original.splitlines(keepends=True):
            updated = line
            if not is_comment_or_license(line):
                for old, new in replacements:
                    updated = updated.replace(old, new)
            changed |= updated != line
            updated_lines.append(updated)
        if changed:
            p.write_text("".join(updated_lines), encoding="utf-8")
# Disable the upstream custom loading-overlay mixin. It hooks every loading
# frame and dispatches client render events while resource packs are reloading;
# keep Minecraft's vanilla loading overlay as a safe fallback during startup.
python3 - <<'PY'
import json
from pathlib import Path
mixins = Path("src/main/resources/liquidbounce.mixins.json")
if mixins.exists():
    data = json.loads(mixins.read_text(encoding="utf-8"))
    client = data.get("client", [])
    data["client"] = [name for name in client if name != "minecraft.gui.MixinLoadingOverlay"]
    mixins.write_text(json.dumps(data, indent=2) + "\\n", encoding="utf-8")
PY

# Replace the upstream splash logo with a native Minecraft text title so the
# loading screen itself displays the Lunaris Client name, not the old bitmap.
loading = Path("src/main/java/net/ccbluex/liquidbounce/injection/mixins/minecraft/gui/MixinLoadingOverlay.java")
if loading.exists():
    import re
    s = loading.read_text(encoding="utf-8")
    if "import net.minecraft.client.Minecraft;" not in s:
        s = s.replace("import net.minecraft.client.gui.GuiGraphics;", "import net.minecraft.client.Minecraft;\nimport net.minecraft.client.gui.GuiGraphics;")
    pattern = r"        int screenWidth = context\.guiWidth\(\);.*?\n        \);"
    replacement = '        int screenWidth = context.guiWidth();\n        int screenHeight = context.guiHeight();\n        context.drawCenteredString(Minecraft.getInstance().font, "Lunaris Client", screenWidth / 2, screenHeight / 2, color);'
    s, count = re.subn(pattern, replacement, s, count=1, flags=re.S)
    if count != 1:
        raise SystemExit("Could not safely replace the LiquidBounce splash logo renderer")
    loading.write_text(s, encoding="utf-8")

# Replace the LiquidBounce wordmark asset used by the upstream ClickGUI/menu.
logo = Path("src-theme/public/img/lb-logo.svg")
if logo.parent.exists():
    logo.write_text("""<svg xmlns="http://www.w3.org/2000/svg" width="460" height="100" viewBox="0 0 460 100">
  <circle cx="48" cy="50" r="34" fill="none" stroke="#f2c200" stroke-width="8"/>
  <path d="M48 16 A34 34 0 1 0 82 50 A27 27 0 1 1 48 16" fill="#f2c200"/>
  <text x="105" y="61" fill="#ffffff" font-family="Arial, sans-serif" font-size="43" font-weight="800" letter-spacing="2">LUNARIS</text>
  <text x="318" y="61" fill="#f2c200" font-family="Arial, sans-serif" font-size="26" font-weight="700" letter-spacing="1">CLIENT</text>
</svg>
""", encoding="utf-8")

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

# Verify no old product name remains in non-comment user-facing source lines.
for root in roots:
    if root.exists():
        for p in root.rglob("*"):
            if p.is_file():
                try:
                    lines = p.read_text(encoding="utf-8").splitlines()
                except (UnicodeDecodeError, OSError):
                    continue
                for line in lines:
                    if not is_comment_or_license(line) and ("LiquidBounce" in line or "Liquid Bounce" in line):
                        raise SystemExit(f"Old branding remains in {p}")
PY

grep -RIl --exclude='*.map' '#4677ff' src-theme/src | xargs -r sed -i 's/#4677ff/#f2c200/g'
echo "Lunaris Client branding applied across upstream text resources; Combat remains first."
