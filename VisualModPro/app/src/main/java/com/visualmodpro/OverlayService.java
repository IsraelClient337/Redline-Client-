package com.visualmodpro;

import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Button;
import android.widget.SeekBar;

public class OverlayService extends Service {
    private WindowManager wm;
    private View panel, crosshair, bubble;
    private WindowManager.LayoutParams panelParams;
    private boolean crossOn = true;
    private int crossColor = Color.GREEN;
    private int crossSize = 30;
    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }

    @Override public void onCreate() {
        super.onCreate();
        wm = (WindowManager)getSystemService(WINDOW_SERVICE);
        int type = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
        crosshair = new CrosshairView(this);
        WindowManager.LayoutParams cp = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT, type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE |
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN, PixelFormat.TRANSLUCENT);
        cp.gravity = Gravity.TOP | Gravity.START;
        wm.addView(crosshair, cp);
        buildPanel(type);
    }

    private void buildPanel(int type) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL); box.setPadding(dp(12),dp(10),dp(12),dp(10));
        box.setBackgroundColor(Color.argb(238,20,23,32));
        TextView header = new TextView(this);
        header.setText("VISUAL MOD PRO  •  перетащи");
        header.setTextColor(Color.rgb(255,75,88)); header.setTextSize(14);
        header.setTypeface(null, Typeface.BOLD); box.addView(header);
        Button cross = new Button(this); cross.setText("Прицел: ВКЛ / ВЫКЛ");
        cross.setOnClickListener(v -> { crossOn = !crossOn; crosshair.setVisibility(crossOn ? View.VISIBLE : View.GONE); });
        box.addView(cross);
        TextView sizeLabel = new TextView(this); sizeLabel.setText("Размер прицела"); sizeLabel.setTextColor(Color.WHITE); box.addView(sizeLabel);
        SeekBar size = new SeekBar(this); size.setMax(90); size.setProgress(30);
        size.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s,int p,boolean u){ crossSize=10+p; crosshair.invalidate(); }
            public void onStartTrackingTouch(SeekBar s){} public void onStopTrackingTouch(SeekBar s){}
        }); box.addView(size);
        Button color = new Button(this); color.setText("Цвет: переключить");
        color.setOnClickListener(v -> { crossColor = crossColor==Color.GREEN ? Color.RED : crossColor==Color.RED ? Color.CYAN : Color.GREEN; crosshair.invalidate(); });
        box.addView(color);
        Button hide = new Button(this); hide.setText("Свернуть меню");
        hide.setOnClickListener(v -> panel.setVisibility(View.GONE)); box.addView(hide);
        Button close = new Button(this); close.setText("Закрыть оверлей");
        close.setOnClickListener(v -> stopSelf()); box.addView(close);
        panel = box;
        panelParams = new WindowManager.LayoutParams(dp(245), WindowManager.LayoutParams.WRAP_CONTENT, type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT);
        panelParams.gravity = Gravity.TOP | Gravity.START; panelParams.x = dp(12); panelParams.y = dp(100);
        header.setOnTouchListener(new View.OnTouchListener() {
            int sx, sy; float tx, ty;
            public boolean onTouch(View v, MotionEvent e) {
                if(e.getAction()==MotionEvent.ACTION_DOWN){sx=panelParams.x;sy=panelParams.y;tx=e.getRawX();ty=e.getRawY();return true;}
                if(e.getAction()==MotionEvent.ACTION_MOVE){panelParams.x=sx+(int)(e.getRawX()-tx);panelParams.y=sy+(int)(e.getRawY()-ty);wm.updateViewLayout(panel,panelParams);return true;}
                return true;
            }
        });
        wm.addView(panel,panelParams);

        TextView dot = new TextView(this);
        dot.setText("VM"); dot.setTextColor(Color.WHITE); dot.setTextSize(13);
        dot.setTypeface(null, Typeface.BOLD); dot.setGravity(Gravity.CENTER);
        dot.setBackgroundColor(Color.rgb(210,35,52)); bubble = dot;
        WindowManager.LayoutParams bp = new WindowManager.LayoutParams(dp(48), dp(48), type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT);
        bp.gravity = Gravity.TOP | Gravity.END; bp.x = dp(12); bp.y = dp(180);
        dot.setOnClickListener(v -> panel.setVisibility(panel.getVisibility()==View.VISIBLE ? View.GONE : View.VISIBLE));
        dot.setOnTouchListener(new View.OnTouchListener() {
            float downX,downY; int startX,startY; boolean moved;
            public boolean onTouch(View v,MotionEvent e) {
                if(e.getAction()==MotionEvent.ACTION_DOWN){downX=e.getRawX();downY=e.getRawY();startX=bp.x;startY=bp.y;moved=false;return true;}
                if(e.getAction()==MotionEvent.ACTION_MOVE){
                    if(Math.abs(e.getRawX()-downX)>dp(5)||Math.abs(e.getRawY()-downY)>dp(5))moved=true;
                    if(moved){bp.x=startX+(int)(downX-e.getRawX());bp.y=startY+(int)(e.getRawY()-downY);wm.updateViewLayout(bubble,bp);} return true;
                }
                if(e.getAction()==MotionEvent.ACTION_UP){if(!moved)v.performClick();return true;}
                return true;
            }
        });
        wm.addView(bubble,bp);
    }

    @Override public void onDestroy() {
        super.onDestroy();
        try { if(panel!=null) wm.removeView(panel); } catch(Exception ignored){}
        try { if(bubble!=null) wm.removeView(bubble); } catch(Exception ignored){}
        try { if(crosshair!=null) wm.removeView(crosshair); } catch(Exception ignored){}
    }
    @Override public IBinder onBind(Intent i){ return null; }

    private class CrosshairView extends View {
        private android.graphics.Paint p = new android.graphics.Paint(3);
        CrosshairView(android.content.Context c){ super(c); setLayerType(View.LAYER_TYPE_SOFTWARE,null); }
        @Override protected void onDraw(android.graphics.Canvas c){
            super.onDraw(c); if(!crossOn)return;
            float cx=getWidth()/2f, cy=getHeight()/2f, r=dp(crossSize)/2f, gap=dp(5);
            p.setColor(crossColor); p.setStrokeWidth(dp(2)); p.setStyle(android.graphics.Paint.Style.STROKE);
            c.drawLine(cx-r,cy,cx-gap,cy,p); c.drawLine(cx+gap,cy,cx+r,cy,p);
            c.drawLine(cx,cy-r,cx,cy-gap,p); c.drawLine(cx,cy+gap,cx,cy+r,p);
            p.setStyle(android.graphics.Paint.Style.FILL); c.drawCircle(cx,cy,dp(1.5f),p);
        }
    }
}
