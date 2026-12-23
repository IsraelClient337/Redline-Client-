#!/usr/bin/env bash
set -euo pipefail
UPSTREAM_DIR="${1:?usage: apply-lunaris-branding.sh <upstream-dir>}"
cd "$UPSTREAM_DIR"

# The upstream 1.21.11 release already orders Combat first in Category.kt.
grep -q 'COMBAT("Combat")' src/main/kotlin/net/ccbluex/liquidbounce/features/module/Category.kt

# Apply Lunaris identity and yellow/black accent without changing module logic.
python3 - <<'PY'
from pathlib import Path
p = Path("src/main/kotlin/net/ccbluex/liquidbounce/LiquidBounce.kt")
s = p.read_text()
s = s.replace('const val CLIENT_NAME = "LiquidBounce"', 'const val CLIENT_NAME = "Lunaris"')
s = s.replace('const val CLIENT_AUTHOR = "CCBlueX"', 'const val CLIENT_AUTHOR = "Lunaris"')
p.write_text(s)

p = Path("src/main/resources/fabric.mod.json")
s = p.read_text()
s = s.replace('"name": "LiquidBounce"', '"name": "Lunaris Client"')
s = s.replace('"description": "A free mixin-based injection hacked-client for Minecraft using the Fabric modding toolchain."', '"description": "Lunaris Client — yellow and black Fabric client based on LiquidBounce."')
p.write_text(s)

p = Path("gradle.properties")
lines = [line for line in p.read_text().splitlines() if not line.startswith("archives_base_name=")]
lines.append("archives_base_name=lunaris-client")
p.write_text("\n".join(lines) + "\n")

p = Path("src-theme/src/colors.scss")
s = p.read_text().replace("$accent-color: #4677ff;", "$accent-color: #f2c200;")
p.write_text(s)
PY

# Also replace any remaining hard-coded default accent in the bundled theme.
grep -RIl --exclude='*.map' '#4677ff' src-theme/src | xargs -r sed -i 's/#4677ff/#f2c200/g'

echo "Lunaris branding applied; Combat category remains first."
