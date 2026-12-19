package com.pofo.os4
import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.widget.*
import android.view.ViewGroup
import android.view.Gravity
import android.net.Uri

class MainActivity: Activity() {
 private val prefs by lazy { getSharedPreferences("pofo",0) }
 private lateinit var root: LinearLayout
 private val names = arrayOf("Glass","Cyber","Minimal","Future")
 private val backgrounds = intArrayOf(0xff263e65.toInt(),0xff100c20.toInt(),0xffeeeeee.toInt(),0xff06272d.toInt())
 private val accents = intArrayOf(0xff9edaff.toInt(),0xfff04aff.toInt(),0xff444444.toInt(),0xff54ffe1.toInt())
 private var theme = 0
 private val fg get() = if(theme==2) Color.BLACK else Color.WHITE
 override fun onCreate(b:Bundle?) { super.onCreate(b); theme=prefs.getInt("theme",0); home() }
 private fun dp(n:Int)=(n*resources.displayMetrics.density).toInt()
 private fun page(title:String) {
  val scroll=ScrollView(this); scroll.setBackgroundColor(backgrounds[theme]); scroll.fitsSystemWindows=true
  root=LinearLayout(this); root.orientation=LinearLayout.VERTICAL; root.setPadding(dp(20),dp(48),dp(20),dp(40)); scroll.addView(root); setContentView(scroll)
  label(title,30); if(title!="POFO OS 4") button("‹ Рабочий стол"){home()}
 }
 private fun label(s:String,size:Int=18):TextView=TextView(this).also{it.text=s;it.textSize=size.toFloat();it.setTextColor(fg);it.setPadding(0,dp(12),0,dp(12));root.addView(it)}
 private fun button(s:String,action:()->Unit){val b=Button(this);b.text=s;b.isAllCaps=false;b.setTextColor(fg);b.background=GradientDrawable().apply{cornerRadius=dp(18).toFloat();setColor(if(theme==2) Color.WHITE else 0xff35465a.toInt());setStroke(dp(1),accents[theme])};val p=LinearLayout.LayoutParams(-1,dp(56));p.bottomMargin=dp(9);root.addView(b,p);b.setOnClickListener{action()}}
 private fun home(){page("POFO OS 4");label(java.text.SimpleDateFormat("HH:mm",java.util.Locale.getDefault()).format(java.util.Date()),48);label("Android 16 • ${names[theme]}");button("Настройки"){settings()};button("POFO Notes"){notes()};button("Калькулятор"){calc()};button("POFO Games • Реакция"){game()};button("POFO Play • Приложения телефона"){apps()};button("Браузер"){launch(Intent(Intent.ACTION_VIEW,Uri.parse("https://www.google.com")))};button("Камера"){launch(Intent(android.provider.MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA))};button("Файлы"){launch(Intent(Intent.ACTION_OPEN_DOCUMENT).apply{type="*/*";addCategory(Intent.CATEGORY_OPENABLE)})}}
 private fun launch(i:Intent){try{startActivity(i)}catch(e:Exception){Toast.makeText(this,"Нет подходящего приложения",Toast.LENGTH_SHORT).show()}}
 private fun settings(){page("Настройки");names.forEachIndexed{i,n->button(n){theme=i;prefs.edit().putInt("theme",i).apply();settings()}};label("POFO OS 4.0 Alpha • Native Kotlin")}
 private fun notes(){page("POFO Notes");val e=EditText(this);e.setTextColor(fg);e.setText(prefs.getString("note",""));e.minLines=6;root.addView(e);button("Сохранить"){prefs.edit().putString("note",e.text.toString()).apply();Toast.makeText(this,"Сохранено",0).show()}}
 private fun calc(){page("Калькулятор");val a=EditText(this);val b=EditText(this);for(e in listOf(a,b)){e.inputType=8194;e.setTextColor(fg);root.addView(e)};val result=label("Результат");for(op in listOf("+","−","×","÷")){button(op){val x=a.text.toString().toDoubleOrNull();val y=b.text.toString().toDoubleOrNull();result.text=if(x==null||y==null) "Введите числа" else when(op){"+"->(x+y).toString();"−"->(x-y).toString();"×"->(x*y).toString();else->if(y==0.0) "Деление на ноль" else (x/y).toString()}}}}
 private fun game(){page("POFO Games");var score=0;var start=0L;val status=label("Нажми Старт");button("Старт"){score=0;start=android.os.SystemClock.elapsedRealtime();status.text="Нажимай 10 секунд!"};button("Тап!"){if(start>0 && android.os.SystemClock.elapsedRealtime()-start<10000){score++;status.text="Очки: $score"}else{status.text="Итог: $score. Нажми Старт"}}}
 private fun apps(){page("POFO Play");label("Локальные установленные приложения");val pm=packageManager;val query=Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);pm.queryIntentActivities(query,0).sortedBy{it.loadLabel(pm).toString()}.forEach{r->button(r.loadLabel(pm).toString()){launch(Intent().setClassName(r.activityInfo.packageName,r.activityInfo.name))}}}
}
