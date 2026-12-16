#!/usr/bin/env python3
"""Prepare the upstream Android Java runtime with REDLINE branding and entry screen."""
from pathlib import Path
import base64
import re
import subprocess
import sys

runtime = Path(sys.argv[1]).resolve()
source = Path(sys.argv[2]).resolve()

app_gradle = runtime / "app_pojavlauncher/build.gradle"
s = app_gradle.read_text()
# Android launcher label shown after installation/unpacking.
s = s.replace('"Amethyst (Debug)"', '"Redline"')
s = s.replace('"Amethyst"', '"Redline"')
app_gradle.write_text(s)

colors = runtime / "app_pojavlauncher/src/main/res/values/colors.xml"
c = colors.read_text()
for old, new in {
    "#9649b8": "#F20D3A",
    "#181818": "#08070C",
    "#464646": "#32101B",
    "#242424": "#08070C",
    "#232323": "#100B14",
}.items():
    c = c.replace(old, new)
colors.write_text(c)

styles = runtime / "app_pojavlauncher/src/main/res/values/styles.xml"
st = styles.read_text()
st = st.replace(
    '<item name="preferenceTheme">',
    '<item name="colorAccent">#F20D3A</item>\n'
    '        <item name="android:colorAccent">#F20D3A</item>\n'
    '        <item name="colorControlActivated">#F20D3A</item>\n'
    '        <item name="colorControlHighlight">#66F20D3A</item>\n'
    '        <item name="preferenceTheme">',
)
st = st.replace(
    '<item name="android:background">?android:attr/selectableItemBackground</item>',
    '<item name="android:background">@drawable/redline_menu_button</item>',
)
styles.write_text(st)

button = runtime / "app_pojavlauncher/src/main/res/drawable/redline_menu_button.xml"
button.write_text("""<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_pressed="true">
        <shape android:shape="rectangle">
            <corners android:radius="6dp"/>
            <solid android:color="#A80025"/>
            <stroke android:width="1dp" android:color="#F20D3A"/>
        </shape>
    </item>
    <item>
        <shape android:shape="rectangle">
            <corners android:radius="6dp"/>
            <solid android:color="#C81035"/>
            <stroke android:width="1dp" android:color="#F20D3A"/>
        </shape>
    </item>
</selector>
""")

avatar = base64.b64decode((source / "assets/redline-avatar.webp.b64").read_text())
drawable = runtime / "app_pojavlauncher/src/main/res/drawable-nodpi/redline_avatar.webp"
drawable.parent.mkdir(parents=True, exist_ok=True)
drawable.write_bytes(avatar)
for density in ("mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi"):
    target = runtime / f"app_pojavlauncher/src/main/res/mipmap-{density}"
    target.mkdir(parents=True, exist_ok=True)
    for name in ("ic_launcher.webp", "ic_launcher_round.webp", "ic_launcher_foreground.webp"):
        (target / name).write_bytes(avatar)

version_file = runtime / "app_pojavlauncher/src/main/java/net/kdt/pojavlaunch/profiles/VersionListAdapter.java"
v = version_file.read_text()
start = v.index("        List<JMinecraftVersionList.Version> releaseList =")
end = v.index("\n    }\n\n    @Override", start)
replacement = """        List<JMinecraftVersionList.Version> releaseList = new FilteredSubList<>(versionList, item -> item.type.equals("release") && item.id.equals("1.21.11"));

        // REDLINE exposes only the requested Minecraft release in the selector.
        String[] installed = new File(Tools.DIR_GAME_NEW + "/versions").list();
        if (installed == null) installed = new String[0];
        mInstalledVersions = Arrays.stream(installed).filter("1.21.11"::equals).toArray(String[]::new);

        if (!areInstalledVersionsAvailable()) {
            mGroups = new String[]{"Minecraft 1.21.11"};
            mData = new List[]{releaseList};
        } else {
            mGroups = new String[]{ctx.getString(R.string.mcl_setting_veroption_installed), "Minecraft 1.21.11"};
            mData = new List[]{Arrays.asList(mInstalledVersions), releaseList};
        }
        mSnapshotListPosition = -1;"""
v = v[:start] + replacement + v[end:]
version_file.write_text(v)

subprocess.run(
    [sys.executable, str(source / "android-launcher/scripts/integrate_runtime.py"), str(runtime)],
    check=True,
)
print("REDLINE runtime preparation completed.")
