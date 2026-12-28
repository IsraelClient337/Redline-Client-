package com.visualmodpro;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class OverlayService extends Service {
    private WindowManager wm;
    private View panel, crosshair, bubble, filterView, hud;
    private WindowManager.LayoutParams panelParams, bubbleParams;
    private boolean crossOn=true, hudOn=true, filterOn=false, compact=false, autoHide=false, rgb=false;
    private int crossColor=Color.GREEN, crossSize=30, crossStyle=0, crossAlpha=255, crossThickness=2, crossGap=5, filterMode=0;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private long startedAt;
    private int profile=0, potatoMode=0;
    private final Runnable ticker=new Runnable(){ public void run(){ updateHud(); if(rgb && crosshair!=null) crosshair.invalidate(); handler.postDelayed(this,potatoMode==2?5000:1000); }};
    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
    @Override public void onCreate(){
        super.onCreate(); wm=(WindowManager)getSystemService(WINDOW_SERVICE); startedAt=System.currentTimeMillis(); potatoMode=getSharedPreferences("visual",0).getInt("potatoMode",0);
        int type=WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
        crosshair=new CrosshairView(this);
        WindowManager.LayoutParams cp=new WindowManager.LayoutParams(-1,-1,type,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT);
        cp.gravity=Gravity.TOP|Gravity.START; wm.addView(crosshair,cp);
        buildFilter(type); buildHud(type); buildPanel(type); handler.post(ticker);
    }
    private WindowManager.LayoutParams overlayParams(int w,int h,int flags){
        return new WindowManager.LayoutParams(w,h,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,flags|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT);
    }
    private void buildFilter(int type){
        filterView=new View(this); filterView.setVisibility(View.GONE);
        WindowManager.LayoutParams p=overlayParams(-1,-1,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
        wm.addView(filterView,p); applyFilter();
    }
    private void applyFilter(){
        int[] colors={0x00000000,0x3320A0FF,0x33FFB000,0x3300FF70,0x33FF3030,0x44000000};
        filterView.setBackgroundColor(colors[filterMode%colors.length]); filterView.setVisibility(filterOn?View.VISIBLE:View.GONE);
    }
    private void buildHud(int type){
        TextView t=new TextView(this); t.setTextColor(Color.WHITE); t.setTextSize(12); t.setPadding(dp(8),dp(5),dp(8),dp(5));
        t.setBackgroundColor(0x99000000); t.setText("VISUAL HUD"); hud=t;
        WindowManager.LayoutParams p=overlayParams(-2,-2,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
        p.gravity=Gravity.TOP|Gravity.END; p.x=dp(12); p.y=dp(70); wm.addView(hud,p); hud.setVisibility(hudOn?View.VISIBLE:View.GONE);
    }
    private void updateHud(){
        if(hud==null)return;
        float hz=0; try{ if(android.os.Build.VERSION.SDK_INT>=30) hz=getDisplay().getRefreshRate(); else hz=((android.view.WindowManager)getSystemService(WINDOW_SERVICE)).getDefaultDisplay().getRefreshRate(); }catch(Exception ignored){}
        long sec=(System.currentTimeMillis()-startedAt)/1000;
        String timer=String.format(Locale.getDefault(),"%02d:%02d",sec/60,sec%60);
        Intent battery=registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        int level=battery==null? -1 : battery.getIntExtra("level",-1);
        String clock=new SimpleDateFormat("HH:mm",Locale.getDefault()).format(new Date());
        ((TextView)hud).setText("ЭКРАН "+String.format(Locale.US,"%.0f",hz)+" Гц  •  "+(level<0?"—":level+"%")+"\n"+clock+"  •  "+timer);
    }
    private TextView label(String s){ TextView t=new TextView(this); t.setText(s); t.setTextColor(Color.WHITE); t.setTextSize(13); t.setPadding(dp(3),dp(7),dp(3),dp(3)); return t; }
    private Button btn(LinearLayout box,String s,Runnable r){ Button b=new Button(this); b.setText(s); b.setAllCaps(false); b.setOnClickListener(v->r.run()); box.addView(b); return b; }
    private SeekBar seek(LinearLayout box,String title,int max,int value,java.util.function.IntConsumer action){
        box.addView(label(title)); SeekBar s=new SeekBar(this); s.setMax(max); s.setProgress(value); s.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar b,int p,boolean u){action.accept(p);} public void onStartTrackingTouch(SeekBar b){} public void onStopTrackingTouch(SeekBar b){}}); box.addView(s); return s;
    }
    private void buildPanel(int type){
        LinearLayout root=new LinearLayout(this); root.setOrientation(1); root.setPadding(dp(10),dp(8),dp(10),dp(8)); root.setBackgroundColor(0xF21A1E29);
        TextView head=label("VISUAL MOD PRO  •  перетащи"); head.setTextColor(0xFFFF5968); head.setTypeface(null,1); root.addView(head);
        ScrollView scroll=new ScrollView(this); LinearLayout content=new LinearLayout(this); content.setOrientation(1); scroll.addView(content); root.addView(scroll);\n        btn(root,"Компактный / расширенный режим",()->{compact=!compact;scroll.setVisibility(compact?View.GONE:View.VISIBLE);});
        btn(content,"Прицел: ВКЛ / ВЫКЛ",()->{crossOn=!crossOn;crosshair.setVisibility(crossOn?View.VISIBLE:View.GONE);});
        btn(content,"Форма прицела: "+(crossStyle+1)+" / 20",()->{crossStyle=(crossStyle+1)%20;crosshair.invalidate();});
        btn(content,"Цвет: следующий",()->{int[] c={Color.GREEN,Color.RED,Color.CYAN,Color.YELLOW,Color.MAGENTA,Color.WHITE,Color.BLUE};crossColor=c[(Arrays.asList(0).size()+colorIndex++)%c.length];rgb=false;crosshair.invalidate();});
        btn(content,"RGB Crosshair: "+(rgb?"ВКЛ":"ВЫКЛ"),()->{rgb=!rgb;crosshair.invalidate();});
        seek(content,"Размер прицела",100,crossSize-10,p->{crossSize=p+10;crosshair.invalidate();});
        seek(content,"Толщина",12,crossThickness-1,p->{crossThickness=p+1;crosshair.invalidate();});
        seek(content,"Прозрачность прицела",255,crossAlpha,p->{crossAlpha=p;crosshair.invalidate();});
        seek(content,"Зазор прицела",30,crossGap,p->{crossGap=p;crosshair.invalidate();});
        btn(content,"Профили прицела (10): следующий",()->{profile=(profile+1)%10;crossStyle=profile*2;crossSize=24+profile*5;crosshair.invalidate();});
        content.addView(label("FLAT / POTATO GRAPHICS"));
        btn(content,"FLAT ULTRA — плоский режим",()->applyPotatoProfile(2));
        btn(content,"POTATO LOW — лёгкий режим",()->applyPotatoProfile(1));
        btn(content,"Обычный режим оверлея",()->applyPotatoProfile(0));
        btn(content,"Что меняет FLAT ULTRA?",()->new AlertDialog.Builder(this).setTitle("FLAT ULTRA").setMessage("Этот режим упрощает только VisualModPro: убирает HUD и экранные эффекты, отключает RGB и снижает частоту обновления оверлея. Он НЕ удаляет текстуры и графику Standoff 2 — для плоских стен и пола нужна поддержка самой игры.").setPositiveButton("Понятно",null).show());
        content.addView(label("HUD И ИНДИКАТОРЫ"));
        btn(content,"HUD: "+(hudOn?"ВКЛ":"ВЫКЛ"),()->{hudOn=!hudOn;hud.setVisibility(hudOn?View.VISIBLE:View.GONE);});
        btn(content,"Экранный фильтр: "+(filterOn?"ВКЛ":"ВЫКЛ"),()->{filterOn=!filterOn;applyFilter();});
        btn(content,"Фильтр: сменить оттенок",()->{filterMode=(filterMode+1)%6;applyFilter();});
        btn(content,"Игровой таймер: сбросить",()->{startedAt=System.currentTimeMillis();updateHud();});
        btn(content,"Touch Indicator",()->Toast.makeText(this,"Для отображения касаний в других приложениях нужна отдельная служба специальных возможностей; она не включена автоматически.",Toast.LENGTH_LONG).show());
        btn(content,"Potato Mode — подсказки",()->new AlertDialog.Builder(this).setTitle("POTATO MODE").setMessage("Профиль не меняет графику Standoff 2 автоматически. В настройках игры вручную выставь минимальное качество графики, отключи тени и эффекты (если доступны), выбери комфортную частоту кадров и закрой фоновые приложения. Здесь Potato Mode также отключает декоративные эффекты самого HUD.").setPositiveButton("Включить минимальный HUD",(d,w)->{compact=true;rgb=false;filterOn=false;applyFilter();crossAlpha=210;crosshair.invalidate();}).setNegativeButton("Закрыть",null).show());
        content.addView(label("БЫСТРЫЕ НАСТРОЙКИ"));
        btn(content,"Компактный / расширенный режим",()->{compact=!compact;scroll.setVisibility(compact?View.GONE:View.VISIBLE);});
        btn(content,"Автоскрытие меню: "+(autoHide?"ВКЛ":"ВЫКЛ"),()->{autoHide=!autoHide;Toast.makeText(this,autoHide?"Меню скрывается кнопкой VM":"Автоскрытие выключено",Toast.LENGTH_SHORT).show();});
        btn(content,"Сохранить пресет №"+(profile+1),()->{getSharedPreferences("visual",0).edit().putInt("size"+profile,crossSize).putInt("style"+profile,crossStyle).putInt("color"+profile,crossColor).putInt("alpha"+profile,crossAlpha).putInt("thick"+profile,crossThickness).putInt("gap"+profile,crossGap).apply();Toast.makeText(this,"Пресет сохранён",Toast.LENGTH_SHORT).show();});
        btn(content,"Загрузить сохранённый пресет",()->{android.content.SharedPreferences p=getSharedPreferences("visual",0);crossSize=p.getInt("size"+profile,30);crossStyle=p.getInt("style"+profile,0);crossColor=p.getInt("color"+profile,Color.GREEN);crossAlpha=p.getInt("alpha"+profile,255);crossThickness=p.getInt("thick"+profile,2);crossGap=p.getInt("gap"+profile,5);crosshair.invalidate();});
        btn(content,"Скрыть меню",()->panel.setVisibility(View.GONE));
        btn(content,"Закрыть оверлей",()->stopSelf());
        panel=root; panelParams=overlayParams(dp(270),-2,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE);
        panelParams.gravity=Gravity.TOP|Gravity.START;panelParams.x=dp(10);panelParams.y=dp(90);wm.addView(panel,panelParams);
        head.setOnTouchListener(new View.OnTouchListener(){int sx,sy;float tx,ty;public boolean onTouch(View v,MotionEvent e){if(e.getAction()==0){sx=panelParams.x;sy=panelParams.y;tx=e.getRawX();ty=e.getRawY();return true;}if(e.getAction()==2){panelParams.x=sx+(int)(e.getRawX()-tx);panelParams.y=sy+(int)(e.getRawY()-ty);wm.updateViewLayout(panel,panelParams);return true;}return true;}});
        TextView dot=new TextView(this);dot.setText("VM");dot.setTextColor(Color.WHITE);dot.setTextSize(13);dot.setTypeface(null,1);dot.setGravity(Gravity.CENTER);dot.setBackgroundColor(0xFFD5233D);bubble=dot;
        bubbleParams=overlayParams(dp(48),dp(48),WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE);
        bubbleParams.gravity=Gravity.TOP|Gravity.END;bubbleParams.x=dp(12);bubbleParams.y=dp(180);
        dot.setOnClickListener(v->{panel.setVisibility(panel.getVisibility()==View.VISIBLE?View.GONE:View.VISIBLE);});
        dot.setOnTouchListener(new View.OnTouchListener(){float dx,dy;int bx,by;boolean moved;public boolean onTouch(View v,MotionEvent e){if(e.getAction()==0){dx=e.getRawX();dy=e.getRawY();bx=bubbleParams.x;by=bubbleParams.y;moved=false;return true;}if(e.getAction()==2){if(Math.abs(e.getRawX()-dx)>dp(5)||Math.abs(e.getRawY()-dy)>dp(5))moved=true;if(moved){bubbleParams.x=bx+(int)(dx-e.getRawX());bubbleParams.y=by+(int)(e.getRawY()-dy);wm.updateViewLayout(bubble,bubbleParams);}return true;}if(e.getAction()==1){if(!moved)v.performClick();return true;}return true;}});
        wm.addView(bubble,bubbleParams);
    }
    private void applyPotatoProfile(int mode){
        potatoMode=mode;
        rgb=false;
        filterOn=false;
        applyFilter();
        crossOn=true;
        crossAlpha=mode==2?235:(mode==1?220:255);
        if(mode==2){
            hudOn=false;
            compact=true;
            if(panel!=null) panel.setVisibility(View.GONE);
        }else if(mode==1){
            hudOn=true;
            compact=false;
        }else{
            hudOn=true;
            compact=false;
        }
        if(hud!=null) hud.setVisibility(hudOn?View.VISIBLE:View.GONE);
        crosshair.invalidate();
        getSharedPreferences("visual",0).edit().putInt("potatoMode",mode).apply();
        Toast.makeText(this,mode==2?"FLAT ULTRA включён (только оверлей)":(mode==1?"POTATO LOW включён":"Обычный режим включён"),Toast.LENGTH_LONG).show();
    }
    private int colorIndex=0;
    @Override public void onDestroy(){handler.removeCallbacks(ticker);super.onDestroy();for(View v:new View[]{panel,bubble,crosshair,filterView,hud})try{if(v!=null)wm.removeView(v);}catch(Exception ignored){}}
    @Override public IBinder onBind(Intent i){return null;}
    private class CrosshairView extends View{
        Paint p=new Paint(3);CrosshairView(Context c){super(c);}
        @Override protected void onDraw(Canvas c){super.onDraw(c);if(!crossOn)return;float x=getWidth()/2f,y=getHeight()/2f,r=dp(crossSize)/2f,g=dp(crossGap);int col=rgb?Color.HSVToColor(new float[]{(System.currentTimeMillis()/12)%360,1,1}):crossColor;p.setColor(col);p.setAlpha(crossAlpha);p.setStrokeWidth(dp(crossThickness));p.setStyle(Paint.Style.STROKE);
            switch(crossStyle%20){
            case 0: case 1: c.drawLine(x-r,y,x-g,y,p);c.drawLine(x+g,y,x+r,y,p);c.drawLine(x,y-r,x,y-g,p);c.drawLine(x,y+g,x,y+r,p);break;
            case 2: c.drawCircle(x,y,r,p);break;
            case 3: c.drawCircle(x,y,r,p);c.drawCircle(x,y,dp(2),p);break;
            case 4: c.drawRect(x-r,y-r,x+r,y+r,p);break;
            case 5: c.drawLine(x-r,y-r,x+r,y+r,p);c.drawLine(x-r,y+r,x+r,y-r,p);break;
            case 6: c.drawLine(x-r,y,x+r,y,p);c.drawLine(x,y-r,x,y+r,p);break;
            case 7: c.drawCircle(x,y,dp(3),p);break;
            case 8: c.drawArc(x-r,y-r,x+r,y+r,200,140,false,p);c.drawArc(x-r,y-r,x+r,y+r,20,140,false,p);break;
            case 9: c.drawRect(x-r,y-r/3,x+r,y+r/3,p);break;
            case 10: c.drawLine(x-r,y,x-r/2,y,p);c.drawLine(x+r/2,y,x+r,y,p);c.drawLine(x,y-r,x,y-r/2,p);c.drawLine(x,y+r/2,x,y+r,p);break;
            case 11: c.drawCircle(x,y,r,p);p.setStyle(Paint.Style.FILL);c.drawCircle(x,y,dp(2),p);break;
            case 12: c.drawLine(x-r,y-r,x-r/2,y-r/2,p);c.drawLine(x+r,y-r,x+r/2,y-r/2,p);c.drawLine(x-r,y+r,x-r/2,y+r/2,p);c.drawLine(x+r,y+r,x+r/2,y+r/2,p);break;
            case 13: c.drawOval(x-r,y-r/2,x+r,y+r/2,p);break;
            case 14: c.drawLine(x,y-r,x+r,y,p);c.drawLine(x+r,y,x,y+r,p);c.drawLine(x,y+r,x-r,y,p);c.drawLine(x-r,y,x,y-r,p);break;
            case 15: c.drawCircle(x,y,r,p);c.drawLine(x-r,y,x+r,y,p);break;
            case 16: c.drawLine(x-r,y-r,x+r,y+r,p);c.drawLine(x-r,y+r,x+r,y-r,p);c.drawCircle(x,y,dp(5),p);break;
            case 17: c.drawRoundRect(x-r,y-r,x+r,y+r,dp(5),dp(5),p);break;
            case 18: c.drawLine(x-r,y,x-g,y,p);c.drawLine(x+g,y,x+r,y,p);c.drawCircle(x,y,dp(2),p);break;
            default: c.drawCircle(x,y,r,p);c.drawLine(x-r,y,x+r,y,p);c.drawLine(x,y-r,x,y+r,p);break;
            }p.setStyle(Paint.Style.FILL);if(rgb)postInvalidateDelayed(80);
        }
    }
}