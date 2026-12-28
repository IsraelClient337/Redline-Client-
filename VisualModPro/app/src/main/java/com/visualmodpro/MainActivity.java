package com.visualmodpro;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;

public class MainActivity extends Activity {
    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(1); layout.setPadding(dp(22),dp(28),dp(22),dp(20));
        layout.setBackgroundColor(Color.rgb(14,16,23));
        TextView title = new TextView(this);
        title.setText("VISUAL MOD PRO"); title.setTextColor(Color.rgb(255,65,78));
        title.setTextSize(26); title.setGravity(Gravity.CENTER); title.setPadding(0,0,0,dp(14));
        layout.addView(title);
        TextView desc = new TextView(this);
        desc.setText("Внешний экранный оверлей • без изменения Standoff 2");
        desc.setTextColor(Color.LTGRAY); desc.setTextSize(14); desc.setPadding(0,0,0,dp(18));
        layout.addView(desc);
        Button permission = new Button(this); permission.setText("Разрешить показ поверх окон");
        permission.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:"+getPackageName()));
                startActivity(i);
            } else startOverlay();
        });
        layout.addView(permission);
        Button start = new Button(this); start.setText("Запустить плавающее меню");
        start.setOnClickListener(v -> {
            if (Settings.canDrawOverlays(this)) startOverlay();
            else startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:"+getPackageName())));
        });
        layout.addView(start);
        Button stop = new Button(this); stop.setText("Остановить оверлей");
        stop.setOnClickListener(v -> stopService(new Intent(this, OverlayService.class)));
        layout.addView(stop);
        TextView note = new TextView(this);
        note.setText("\nПрицел и панель рисуются поверх экрана. Приложение не получает данные об игроках и не меняет игровые файлы, память или настройки графики.");
        note.setTextColor(Color.GRAY); note.setTextSize(12); layout.addView(note);
        setContentView(layout);
    }
    private void startOverlay() {
        if (Settings.canDrawOverlays(this)) startService(new Intent(this, OverlayService.class));
    }
}
