#!/usr/bin/env python3
"""Apply the REDLINE entry screen to the upstream Java runtime build tree."""
from pathlib import Path
import re
import sys

root = Path(sys.argv[1])
src = root / "app_pojavlauncher/src/main/java/net/kdt/pojavlaunch"
test_storage = src / "TestStorageActivity.java"
text = test_storage.read_text()
old = "Intent intent =  new Intent(this, LauncherActivity.class);"
if old not in text:
    raise SystemExit("Storage handoff anchor not found; refusing to patch")
text = text.replace(old, "Intent intent = new Intent(this, RedlineHomeActivity.class);", 1)
test_storage.write_text(text)

main = src / "MainActivity.java"
game = main.read_text()
game = game.replace("        createRedlineOverlay();\n", "")
game = re.sub(
    r"\n\s*private void createRedlineOverlay\(\) \{.*?\n\s*private void loadControls\(",
    "\n    private void loadControls(",
    game,
    count=1,
    flags=re.S,
)
if "createRedlineOverlay()" in game or "showRedlineClickGui()" in game:
    raise SystemExit("Could not safely remove old ClickGUI overlay")
main.write_text(game)

home = r'''package net.kdt.pojavlaunch;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/** REDLINE's own front screen; the upstream runtime remains responsible for Minecraft. */
public final class RedlineHomeActivity extends Activity {
    private final int red = Color.rgb(242, 13, 58);
    private final int white = Color.rgb(248, 239, 244);

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(8, 7, 12));
        getWindow().setNavigationBarColor(Color.rgb(8, 7, 12));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_VERTICAL);
        root.setPadding(dp(26), dp(24), dp(26), dp(24));
        GradientDrawable bg = new GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{Color.rgb(8,7,13), Color.rgb(48,13,31), Color.rgb(8,7,12)});
        root.setBackground(bg);

        TextView brand = new TextView(this);
        brand.setText("REDLINE");
        brand.setTextColor(white);
        brand.setTextSize(32);
        brand.setLetterSpacing(0.16f);
        brand.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(brand);

        TextView subtitle = new TextView(this);
        subtitle.setText("MINECRAFT JAVA EDITION  •  1.21.11");
        subtitle.setTextColor(0xFFD6A9B8);
        subtitle.setTextSize(11);
        subtitle.setLetterSpacing(0.08f);
        LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(-1, -2);
        subParams.topMargin = dp(8);
        root.addView(subtitle, subParams);

        TextView note = new TextView(this);
        note.setText("Оригинальная Java-игра запускается через встроенный Android runtime.");
        note.setTextColor(white);
        note.setTextSize(13);
        LinearLayout.LayoutParams noteParams = new LinearLayout.LayoutParams(-1, -2);
        noteParams.topMargin = dp(28);
        noteParams.bottomMargin = dp(22);
        root.addView(note, noteParams);

        Button play = new Button(this);
        play.setText("ИГРАТЬ  •  ИГРОВОЙ ЦЕНТР");
        play.setTextColor(Color.WHITE);
        play.setAllCaps(false);
        GradientDrawable buttonBg = new GradientDrawable();
        buttonBg.setColor(red);
        buttonBg.setCornerRadius(dp(8));
        play.setBackground(buttonBg);
        play.setOnClickListener(v -> startActivity(new Intent(this, LauncherActivity.class)));
        root.addView(play, new LinearLayout.LayoutParams(-1, dp(54)));

        TextView footer = new TextView(this);
        footer.setText("В игровом центре: Microsoft — лицензия; Local — офлайн-профиль для игры без сети после добавления лицензионного аккаунта.");
        footer.setTextColor(0xFFBDAAB4);
        footer.setTextSize(11);
        LinearLayout.LayoutParams footerParams = new LinearLayout.LayoutParams(-1, -2);
        footerParams.topMargin = dp(16);
        root.addView(footer, footerParams);

        setContentView(root);
    }

    private int dp(float value) {
        return (int)(value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
'''
(src / "RedlineHomeActivity.java").write_text(home)

manifest = root / "app_pojavlauncher/src/main/AndroidManifest.xml"
m = manifest.read_text()
anchor = '        <activity\n            android:name=".MissingStorageActivity"'
decl = '''        <activity
            android:name=".RedlineHomeActivity"
            android:exported="false"
            android:screenOrientation="unspecified" />
'''
if "android:name=\".RedlineHomeActivity\"" not in m:
    if anchor not in m:
        raise SystemExit("Manifest activity insertion anchor not found")
    m = m.replace(anchor, decl + anchor, 1)
manifest.write_text(m)

# Make the two supported account modes explicit without replacing upstream auth.
auth_layout = root / "app_pojavlauncher/src/main/res/layout/fragment_select_auth_method.xml"
auth_xml = auth_layout.read_text()
auth_xml = auth_xml.replace('android:text="Microsoft Account"', 'android:text="Microsoft — ЛИЦЕНЗИЯ"')
auth_xml = auth_xml.replace('android:text="Local account"', 'android:text="Local — ОФЛАЙН-ПРОФИЛЬ"')
if 'Microsoft — ЛИЦЕНЗИЯ' not in auth_xml or 'Local — ОФЛАЙН-ПРОФИЛЬ' not in auth_xml:
    raise SystemExit("Could not label both supported account modes")
auth_layout.write_text(auth_xml)

# Keep the upstream safety gate: local profiles are available after a licensed
# online account has been added; this does not bypass Minecraft ownership checks.
local_login = src / "fragments/LocalLoginFragment.java"
local_text = local_login.read_text()
if "if (!hasOnlineProfile())" not in local_text:
    raise SystemExit("Expected licensed-account prerequisite was not found")
print("REDLINE home screen integrated; Microsoft license and Local offline profile choices labelled; upstream auth checks preserved; old ClickGUI overlay removed.")
