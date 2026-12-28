package com.lunaris.visuals
import android.app.*
import android.content.Intent
import android.graphics.*
import android.os.Build
import android.os.IBinder
import android.view.*

class CrosshairService:Service(){
 private var wm:WindowManager?=null;private var overlay:View?=null;private var color=Color.WHITE
 private val v=mutableMapOf("length" to 26,"thickness" to 2,"gap" to 7,"dot" to 0,"opacity" to 100,"offsetX" to 0,"offsetY" to 0,"rotation" to 0)
 override fun onCreate(){super.onCreate();wm=getSystemService(WINDOW_SERVICE) as WindowManager;val id="lunaris_overlay";if(Build.VERSION.SDK_INT>=26)getSystemService(NotificationManager::class.java).createNotificationChannel(NotificationChannel(id,"Lunaris overlay",NotificationManager.IMPORTANCE_LOW));val n=if(Build.VERSION.SDK_INT>=26)Notification.Builder(this,id).setContentTitle("Lunaris активен").setContentText("Визуальный прицел включён").setSmallIcon(android.R.drawable.ic_menu_view).build()else Notification.Builder(this).setContentTitle("Lunaris активен").setSmallIcon(android.R.drawable.ic_menu_view).build();startForeground(7,n)}
 override fun onStartCommand(i:Intent?,f:Int,id:Int):Int{i?.let{color=it.getIntExtra("color",color);v.keys.forEach{k->v[k]=it.getIntExtra(k,v[k]!!)}};if(overlay==null)show()else overlay?.invalidate();return START_STICKY}
 private fun show(){val view=object:View(this){val p=Paint(3);override fun onDraw(c:Canvas){super.onDraw(c);p.color=color;p.alpha=((v["opacity"]?:100)*2.55f).toInt().coerceIn(0,255);p.strokeWidth=(v["thickness"]?:2).toFloat();p.strokeCap=Paint.Cap.ROUND;p.style=Paint.Style.STROKE
 val x=width/2f+(v["offsetX"]?:0);val y=height/2f+(v["offsetY"]?:0);val l=(v["length"]?:26)/2f;val g=(v["gap"]?:7).toFloat();c.save();c.rotate((v["rotation"]?:0).toFloat(),x,y);c.drawLine(x-l,y,x-g,y,p);c.drawLine(x+g,y,x+l,y,p);c.drawLine(x,y-l,x,y-g,p);c.drawLine(x,y+g,x,y+l,p);val d=v["dot"]?:0;if(d>0){p.style=Paint.Style.FILL;c.drawCircle(x,y,d/2f,p)};c.restore()}}}
 val params=WindowManager.LayoutParams(-1,-1,if(Build.VERSION.SDK_INT>=26)WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT).apply{gravity=Gravity.TOP or Gravity.START};wm?.addView(view,params);overlay=view}
 override fun onDestroy(){overlay?.let{wm?.removeView(it)};overlay=null;super.onDestroy()}
 override fun onBind(i:Intent?):IBinder?=null
}