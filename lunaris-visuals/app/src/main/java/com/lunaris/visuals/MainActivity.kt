package com.lunaris.visuals

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.animation.DecelerateInterpolator
import android.widget.*

class MainActivity : Activity() {
 private val prefs by lazy { getSharedPreferences("lunaris", MODE_PRIVATE) }
 private var color=Color.WHITE
 private val v=linkedMapOf("length" to 26,"thickness" to 2,"gap" to 7,"dot" to 0,"opacity" to 100,"offsetX" to 0,"offsetY" to 0,"rotation" to 0)
 private val bars=mutableMapOf<String,SeekBar>()
 private lateinit var status:TextView
 private lateinit var preview:Preview
 private val history=ArrayDeque<Map<String,Int>>()
 private val redo=ArrayDeque<Map<String,Int>>()
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);color=prefs.getInt("color",Color.WHITE);v.keys.forEach{v[it]=prefs.getInt(it,v[it]!!)};ui()}
 private fun ui(){
  window.statusBarColor=0xFF0A0C14.toInt();window.navigationBarColor=0xFF0A0C14.toInt()
  val root=LinearLayout(this).apply{orientation=1;setPadding(20,22,20,22);setBackgroundColor(0xFF0A0C14.toInt())}
  fun label(s:String,sp:Float=14f,col:Int=Color.WHITE)=TextView(this).apply{text=s;textSize=sp;setTextColor(col);setPadding(0,8,0,6)}
  root.addView(label("LUNARIS",28f));root.addView(label("VISUAL STUDIO  •  PIXEL CROSSHAIR EDITOR",11f,0xFF8493B2.toInt()))
  preview=Preview(this);preview.setBackgroundColor(0xFF171D2B.toInt());root.addView(preview,LinearLayout.LayoutParams(-1,165).apply{topMargin=12;bottomMargin=12})
  root.addView(label("ЦВЕТ",11f,0xFF8493B2.toInt()))
  val palette=LinearLayout(this).apply{orientation=0;gravity=Gravity.CENTER}
  listOf(Color.WHITE,0xFF54E6FF.toInt(),0xFF8BFF72.toInt(),0xFFFFD45C.toInt(),0xFFFF5D8F.toInt(),0xFFB28CFF.toInt()).forEach{c->palette.addView(Button(this).apply{text="●";textSize=22f;setTextColor(c);setOnClickListener{saveUndo();color=c;refresh()}},LinearLayout.LayoutParams(0,48,1f).apply{setMargins(3,0,3,0)})};root.addView(palette)
  val labels=linkedMapOf("length" to "Длина линий","thickness" to "Толщина линий","gap" to "Зазор от центра","dot" to "Центральная точка","opacity" to "Прозрачность","offsetX" to "Смещение X","offsetY" to "Смещение Y","rotation" to "Поворот")
  val ranges=mapOf("length" to (6..100),"thickness" to (1..12),"gap" to (0..40),"dot" to (0..16),"opacity" to (10..100),"offsetX" to (-150..150),"offsetY" to (-150..150),"rotation" to (-180..180))
  labels.forEach{(k,name)->val row=LinearLayout(this).apply{orientation=0;gravity=Gravity.CENTER_VERTICAL};val value=label(v[k].toString()+" px",12f,0xFF54DDF5.toInt());row.addView(label(name,13f),LinearLayout.LayoutParams(0,-2,1f));row.addView(value);root.addView(row)
   val range=ranges[k]!!;val seek=SeekBar(this).apply{max=range.last-range.first;progress=v[k]!!-range.first};seek.setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener{override fun onProgressChanged(s:SeekBar?,p:Int,user:Boolean){v[k]=p+range.first;value.text=v[k].toString()+" px";refresh(false)};override fun onStartTrackingTouch(s:SeekBar?){saveUndo()};override fun onStopTrackingTouch(s:SeekBar?){persist();sendUpdate()}});bars[k]=seek;root.addView(seek)
  }
  val actions=LinearLayout(this).apply{orientation=0}
  fun button(parent:LinearLayout,s:String,fn:()->Unit){parent.addView(Button(this).apply{text=s;setOnClickListener{fn()}},LinearLayout.LayoutParams(0,50,1f).apply{setMargins(2,3,2,3)})}
  button(actions,"UNDO"){if(history.isNotEmpty()){redo.addLast(v.toMap());apply(history.removeLast())}}
  button(actions,"REDO"){if(redo.isNotEmpty()){history.addLast(v.toMap());apply(redo.removeLast())}}
  button(actions,"ЦЕНТР"){saveUndo();v["offsetX"]=0;v["offsetY"]=0;sync()}
  button(actions,"RESET"){saveUndo();val d=mapOf("length" to 26,"thickness" to 2,"gap" to 7,"dot" to 0,"opacity" to 100,"offsetX" to 0,"offsetY" to 0,"rotation" to 0);d.forEach{(k,n)->v[k]=n};sync()}
  root.addView(actions)
  val preset=LinearLayout(this).apply{orientation=0}
  button(preset,"СОХРАНИТЬ ПРЕСЕТ"){persist();status.text="Пресет сохранён"}
  button(preset,"ЗАГРУЗИТЬ"){v.keys.forEach{v[it]=prefs.getInt(it,v[it]!!)};color=prefs.getInt("color",color);sync()}
  root.addView(preset)
  val controls=LinearLayout(this).apply{orientation=0}
  button(controls,"ВКЛЮЧИТЬ"){enable()}
  button(controls,"ВЫКЛЮЧИТЬ"){stopService(Intent(this@MainActivity,CrosshairService::class.java));status.text="Оверлей выключен"}
  root.addView(controls);status=label("Готово • настрой прицел и включи overlay",12f,0xFF83DDBB.toInt());root.addView(status)
  setContentView(ScrollView(this).apply{addView(root)});root.alpha=0f;root.translationY=20f;root.animate().alpha(1f).translationY(0f).setDuration(400).setInterpolator(DecelerateInterpolator()).start();refresh()
 }
 private fun saveUndo(){history.addLast(v.toMap());if(history.size>30)history.removeFirst();redo.clear()}
 private fun apply(m:Map<String,Int>){m.forEach{(k,n)->v[k]=n};sync()}
 private fun sync(){bars.forEach{(k,b)->val min=when(k){"length"->6;"thickness"->1;"opacity"->10;"offsetX","offsetY"->-150;"rotation"->-180;else->0};b.progress=(v[k]!!-min).coerceIn(0,b.max)};refresh()}
 private fun refresh(save:Boolean=true){preview.setConfig(v,color);if(save)persist()}
 private fun persist(){val e=prefs.edit().putInt("color",color);v.forEach{(k,n)->e.putInt(k,n)};e.apply()}
 private fun sendUpdate(){if(!Settings.canDrawOverlays(this))return;val i=Intent(this,CrosshairService::class.java).apply{action="UPDATE";putExtra("color",color);v.forEach{(k,n)->putExtra(k,n)}};if(Build.VERSION.SDK_INT>=26)startForegroundService(i)else startService(i)}
 private fun enable(){if(!Settings.canDrawOverlays(this)){startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+packageName)));status.text="Разреши показ поверх окон и вернись сюда";return};persist();sendUpdate();status.text="Lunaris активен • прицел включён"}
}
class Preview(c:android.content.Context):android.view.View(c){
 private val p=android.graphics.Paint(3);private var v=emptyMap<String,Int>();private var c=Color.WHITE
 fun setConfig(m:Map<String,Int>,color:Int){v=m.toMap();c=color;invalidate()}
 override fun onDraw(canvas:android.graphics.Canvas){super.onDraw(canvas);p.color=c;p.alpha=((v["opacity"]?:100)*2.55f).toInt();p.strokeWidth=(v["thickness"]?:2).toFloat();p.strokeCap=android.graphics.Paint.Cap.ROUND
 val x=width/2f+(v["offsetX"]?:0);val y=height/2f+(v["offsetY"]?:0);val l=(v["length"]?:26)/2f;val g=(v["gap"]?:7).toFloat();canvas.save();canvas.rotate((v["rotation"]?:0).toFloat(),x,y)
 canvas.drawLine(x-l,y,x-g,y,p);canvas.drawLine(x+g,y,x+l,y,p);canvas.drawLine(x,y-l,x,y-g,p);canvas.drawLine(x,y+g,x,y+l,p);val d=v["dot"]?:0;if(d>0){p.style=android.graphics.Paint.Style.FILL;canvas.drawCircle(x,y,d/2f,p);p.style=android.graphics.Paint.Style.STROKE};canvas.restore()
 }
}