package com.visualmodpro;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;

public class MainActivity extends Activity {
    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(22),dp(26),dp(22),dp(20));root.setBackgroundColor(Color.rgb(14,16,23));
        TextView title=new TextView(this);title.setText("VISUAL MOD PRO");title.setTextColor(Color.rgb(255,65,78));title.setTextSize(26);title.setGravity(Gravity.CENTER);root.addView(title);
        TextView info=new TextView(this);info.setText("\nВизуальный HUD поверх приложений\nCrosshair PRO • RGB • 20 форм • 10 профилей\nЭкранные фильтры • таймер • HUD • Potato Mode\nБез root и без изменения файлов Standoff 2");info.setTextColor(Color.LTGRAY);info.setTextSize(14);root.addView(info);
        Button start=new Button(this);start.setText("ЗАПУСТИТЬ VISUAL MOD");start.setOnClickListener(v->{if(Settings.canDrawOverlays(this))startService(new Intent(this,OverlayService.class));else startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:"+getPackageName())));});root.addView(start);
        Button stop=new Button(this);stop.setText("Остановить оверлей");stop.setOnClickListener(v->stopService(new Intent(this,OverlayService.class)));root.addView(stop);
        TextView note=new TextView(this);note.setText("\nВажно: внешний APK не может менять внутреннюю графику игры или измерять её настоящий FPS. Индикатор показывает частоту обновления экрана. Для касаний в других приложениях нужна отдельная служба специальных возможностей.");note.setTextColor(Color.GRAY);note.setTextSize(12);root.addView(note);
        setContentView(root);
    }
}