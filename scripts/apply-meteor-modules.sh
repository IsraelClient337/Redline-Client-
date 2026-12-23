#!/usr/bin/env bash
set -euo pipefail
UPSTREAM_DIR="${1:?usage: apply-meteor-modules.sh <meteor-source-dir>}"
cd "$UPSTREAM_DIR"

# Keep the native Minecraft ClickGUI, but avoid colliding with Lunaris' Right Shift menu.
python3 - <<'PY'
from pathlib import Path

p = Path("src/main/java/meteordevelopment/meteorclient/utils/misc/input/KeyBinds.java")
s = p.read_text()
old = "GLFW.GLFW_KEY_RIGHT_SHIFT"
if old not in s:
    raise SystemExit("Could not locate Meteor ClickGUI default key")
p.write_text(s.replace(old, "GLFW.GLFW_KEY_F10"))

p = Path("src/main/java/meteordevelopment/meteorclient/gui/themes/meteor/MeteorGuiTheme.java")
s = p.read_text()
s = s.replace("new SettingColor(145, 61, 226)", "new SettingColor(242, 194, 0)")
s = s.replace("new SettingColor(130, 0, 255)", "new SettingColor(220, 165, 0)")
s = s.replace("new SettingColor(140, 30, 255)", "new SettingColor(242, 194, 0)")
s = s.replace("new SettingColor(150, 60, 255)", "new SettingColor(255, 215, 60)")
s = s.replace("new SettingColor(100,35,170)", "new SettingColor(242, 194, 0)")
p.write_text(s)

p = Path("src/main/resources/fabric.mod.json")
s = p.read_text().replace('"name": "Meteor Client"', '"name": "Lunaris Modules"')
s = s.replace('"description": "Based utility mod."', '"description": "Lunaris Modules — additional native Fabric modules for Minecraft 1.21.11."')
s = s.replace('"meteor-client:color": "145,61,226"', '"meteor-client:color": "242,194,0"')
p.write_text(s)
PY

grep -q 'GLFW_KEY_F10' src/main/java/meteordevelopment/meteorclient/utils/misc/input/KeyBinds.java
grep -q 'Modules.registerCategory(Combat)' src/main/java/meteordevelopment/meteorclient/systems/modules/Categories.java
python3 - <<'PY'
from pathlib import Path

p = Path("src/main/java/meteordevelopment/meteorclient/systems/modules/Modules.java")
s = p.read_text()
marker = "    private void initCombat() {"
helper = """    // Do not register modules that already exist in the original Lunaris client.
    private static final Set<String> LUNARIS_EXISTING_MODULES = Set.of(
        "KillAura", "AutoTotem", "AutoWeapon", "Criticals",
        "Step", "Parkour", "Speed", "ElytraFly", "NoSlow", "SafeWalk",
        "AutoJump", "Jesus", "AirJump", "Spider", "Sprint", "NoFall",
        "AutoRespawn", "Xray", "Fullbright", "Tracers"
    );

    private void addLunaris(Module module) {
        if (!LUNARIS_EXISTING_MODULES.contains(module.getClass().getSimpleName())) add(module);
    }

"""
if marker not in s:
    raise SystemExit("Could not find module registration section")
s = s.replace(marker, helper + marker, 1)
s = s.replace("add(new ", "addLunaris(new ")
p.write_text(s)
PY

echo "Lunaris module branding applied; Combat remains first; native ClickGUI uses F10; existing Lunaris modules are deduplicated."
