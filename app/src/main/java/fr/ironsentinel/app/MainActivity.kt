package fr.ironsentinel.app
import android.app.Activity
import android.os.Bundle
import android.os.CountDownTimer
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.content.Context
import android.view.*
import android.widget.*
import java.util.Date
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.roundToInt

class MainActivity:Activity(){
 val yellow=Color.rgb(255,211,0); val dark=Color.rgb(3,5,8); val surface=Color.rgb(16,19,24); val grey=Color.rgb(186,190,199)
 val pref by lazy{getSharedPreferences("sentinel_v2",Context.MODE_PRIVATE)}
 lateinit var body:LinearLayout
 var timer:CountDownTimer?=null
 var remain=120000L
 val programs=linkedMapOf(
  "PUSH" to listOf("Développé poitrine guidé","Développé couché barre","Développé incliné haltères","Développé incliné guidé","Chest press convergente","Pec deck","Écartés poulie vis-à-vis","Pompes","Développé épaules machine","Développé épaules haltères","Élévations latérales","Élévations latérales poulie","Dips assistés","Extension triceps unilatérale","Extension triceps poulie corde","Barre au front"),
  "PULL" to listOf("Tirage vertical","Tirage vertical prise neutre","Tractions assistées","Tractions pronation","Rowing assis","Rowing convergent machine","Rowing barre","Rowing haltère unilatéral","Tirage horizontal poulie","Pullover poulie","Oiseau","Reverse pec deck","Face pull","Curl biceps","Curl pupitre machine","Curl marteau","Curl poulie basse"),
  "LEGS" to listOf("Presse à cuisses","Hack squat","Squat guidé Smith","Squat libre","Fentes marchées","Fentes bulgares","Leg curl","Leg curl assis","Leg curl allongé","Leg extension","Soulevé de terre roumain","Hip thrust machine","Hip thrust barre","Abducteurs machine","Adducteurs machine","Mollets","Mollets à la presse","Crunch machine","Gainage")
 )
 val alternatives=mapOf(
  "Développé poitrine guidé" to listOf("Chest press convergente","Développé couché barre","Développé incliné haltères"),
  "Développé couché barre" to listOf("Développé poitrine guidé","Développé incliné haltères","Pompes"),
  "Développé incliné haltères" to listOf("Développé incliné guidé","Développé poitrine guidé"),
  "Chest press convergente" to listOf("Développé poitrine guidé","Développé couché barre"),
  "Pec deck" to listOf("Écartés poulie vis-à-vis","Pompes"),
  "Développé épaules machine" to listOf("Développé épaules haltères","Élévations latérales"),
  "Élévations latérales" to listOf("Élévations latérales poulie","Développé épaules haltères"),
  "Dips assistés" to listOf("Extension triceps poulie corde","Pompes"),
  "Extension triceps unilatérale" to listOf("Extension triceps poulie corde","Barre au front"),
  "Tirage vertical" to listOf("Tirage vertical prise neutre","Tractions assistées","Rowing assis"),
  "Tractions assistées" to listOf("Tirage vertical","Tirage vertical prise neutre"),
  "Rowing assis" to listOf("Rowing convergent machine","Tirage horizontal poulie","Rowing haltère unilatéral"),
  "Rowing convergent machine" to listOf("Rowing assis","Rowing haltère unilatéral"),
  "Oiseau" to listOf("Reverse pec deck","Face pull"),
  "Reverse pec deck" to listOf("Oiseau","Face pull"),
  "Curl biceps" to listOf("Curl pupitre machine","Curl marteau","Curl poulie basse"),
  "Presse à cuisses" to listOf("Hack squat","Squat guidé Smith","Fentes bulgares"),
  "Hack squat" to listOf("Presse à cuisses","Squat guidé Smith"),
  "Squat guidé Smith" to listOf("Hack squat","Presse à cuisses"),
  "Leg curl" to listOf("Leg curl assis","Leg curl allongé","Soulevé de terre roumain"),
  "Leg curl assis" to listOf("Leg curl allongé","Leg curl"),
  "Leg extension" to listOf("Presse à cuisses","Fentes bulgares"),
  "Hip thrust machine" to listOf("Hip thrust barre","Soulevé de terre roumain"),
  "Mollets" to listOf("Mollets à la presse","Mollets debout")
 )
 data class Food(val name:String,val qty:Double,val unit:String,val kcal:Double,val protein:Double,val carbs:Double,val fat:Double)
 val foods=listOf(Food("Œufs",4.0,"pièces",72.0,6.3,0.4,4.8),Food("Fromage blanc 0 %",200.0,"g",0.46,0.08,0.04,0.0),Food("Flocons d’avoine",60.0,"g",3.7,0.13,0.6,0.07),Food("Pomme",1.0,"pièce",95.0,0.5,25.0,0.3),Food("Poulet cuit",200.0,"g",1.65,0.31,0.0,0.036),Food("Riz basmati cuit",200.0,"g",1.3,0.027,0.28,0.003),Food("Légumes",200.0,"g",0.35,0.02,0.06,0.003),Food("Huile d’olive",10.0,"g",8.84,0.0,0.0,1.0),Food("Whey",30.0,"g",4.0,0.8,0.07,0.06),Food("Saumon cru",150.0,"g",2.08,0.2,0.0,0.13),Food("Pommes de terre crues",200.0,"g",0.77,0.02,0.17,0.001),Food("Banane",1.0,"pièce",105.0,1.3,27.0,0.4))
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);window.statusBarColor=dark;window.navigationBarColor=dark;show("Accueil")}
 fun dp(n:Int)=(n*resources.displayMetrics.density).roundToInt()
 fun bg(c:Int=surface,border:Int=Color.rgb(53,58,66)):GradientDrawable=GradientDrawable().apply{setColor(c);cornerRadius=dp(13).toFloat();setStroke(dp(1),border)}
 fun text(t:String,size:Float=16f,color:Int=Color.WHITE,bold:Boolean=false)=TextView(this).apply{this.text=t;textSize=size;setTextColor(color);setPadding(dp(6),dp(8),dp(6),dp(8));if(bold)setTypeface(null,Typeface.BOLD)}
 fun col()=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL}
 fun row()=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL}
 fun put(target:LinearLayout,v:View,m:Int=5){target.addView(v,LinearLayout.LayoutParams(-1,-2).apply{setMargins(0,dp(m),0,dp(m))})}
 fun card(content:LinearLayout.()->Unit)=col().apply{background=bg();setPadding(dp(13),dp(10),dp(13),dp(10));content()}
 fun button(t:String,primary:Boolean=true,click:()->Unit)=Button(this).apply{text=t;textSize=14f;isAllCaps=false;setTypeface(null,Typeface.BOLD);setTextColor(if(primary)Color.BLACK else Color.WHITE);background=if(primary) GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,intArrayOf(Color.rgb(255,230,38),Color.rgb(246,180,0))).apply{cornerRadius=dp(12).toFloat();setStroke(dp(1),Color.rgb(255,233,80))} else bg(surface,Color.rgb(80,85,92));setOnClickListener{click()}}
 fun title(t:String,subtitle:String=""){put(body,text(t,25f,Color.WHITE,true),9);if(subtitle.isNotEmpty())put(body,text(subtitle,13f,grey))}
 fun notify(t:String){Toast.makeText(this,t,Toast.LENGTH_SHORT).show()}
 fun show(tab:String){
  val root=col().apply{setBackgroundColor(dark)}
  val head=row().apply{setPadding(dp(14),dp(5),dp(14),dp(5))}
  head.addView(Helmet(this),LinearLayout.LayoutParams(dp(70),dp(74)))
  val brand=col();brand.addView(text("STEEL AVENGER",23f,Color.WHITE,true));brand.addView(text("ON AIR VANVES",11f,yellow,true))
  head.addView(brand,LinearLayout.LayoutParams(0,-2,1f));root.addView(head)
  val scroll=ScrollView(this);body=col().apply{setPadding(dp(16),dp(5),dp(16),dp(22))};scroll.addView(body);root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
  val nav=row().apply{setBackgroundColor(Color.rgb(17,20,25))}
  for((n,icon) in listOf("Accueil" to "⌂","Séance" to "♧","Nutrition" to "♜","Suivi" to "◉","Profil" to "♙")){
   val item=col().apply{gravity=Gravity.CENTER};item.addView(text(icon,22f,if(n==tab)yellow else grey,true));item.addView(text(n,11f,if(n==tab)yellow else grey));item.setOnClickListener{show(n)}
   nav.addView(item,LinearLayout.LayoutParams(0,-2,1f))
  }
  root.addView(nav);setContentView(root)
  when(tab){"Accueil"->home();"Séance"->sessions();"Nutrition"->nutrition();"Suivi"->tracking();"Profil"->profile()}
 }
 fun home(){
  val art=Helmet(this)
  body.addView(art,LinearLayout.LayoutParams(-1,dp(120)))
  title("Bonjour !","Prêt pour ta séance ?")
  val tiles=listOf(Triple("✦  Ma séance","Push / Pull / Legs","Séance"),Triple("♜  Nutrition","Repas, calories, macros","Nutrition"),Triple("↗  Progression","Charges, mensurations, évolution","Suivi"),Triple("▦  Planning","Travail, sport, repos","Profil"))
  for(i in 0 until 2){
   val r=row()
   for(j in 0 until 2){
    val (name,sub,tab)=tiles[i*2+j]
    val tile=col().apply{
     gravity=Gravity.CENTER;setPadding(dp(8),dp(15),dp(8),dp(15))
     background=GradientDrawable(GradientDrawable.Orientation.TL_BR,intArrayOf(Color.rgb(42,38,19),surface,Color.rgb(7,9,13))).apply{cornerRadius=dp(14).toFloat();setStroke(dp(1),Color.rgb(75,77,77))}
     addView(text(name,17f,yellow,true).apply{gravity=Gravity.CENTER})
     addView(text(sub,11f,Color.WHITE).apply{gravity=Gravity.CENTER})
     setOnClickListener{show(tab)}
    }
    r.addView(tile,LinearLayout.LayoutParams(0,dp(140),1f).apply{setMargins(dp(4),dp(4),dp(4),dp(4))})
   }
   put(body,r,2)
  }
  put(body,button("Démarrer ma séance"){show("Séance")},12)
 }
 fun profile(){
  title("Mon profil","STEEL AVENGER · ON AIR VANVES")
  put(body,card{put(this,text("Bienvenue, Sentinelle",21f,yellow,true));put(this,text("Tes entraînements et repas sont enregistrés localement sur ce téléphone.",14f))})
  put(body,button("Voir ma progression"){show("Suivi")})
 }
 fun sessions(){
  body.addView(Helmet(this),LinearLayout.LayoutParams(-1,dp(120)))
  title("Mon programme","Push / Pull / Legs")
  val split=pref.getString("split","PUSH")?:"PUSH"
  for((name,desc) in listOf("PUSH" to "Poitrine · Épaules · Triceps","PULL" to "Dos · Biceps","LEGS" to "Jambes · Fessiers · Mollets")){
   val c=card{put(this,text(name.lowercase().replaceFirstChar{it.uppercase()},20f,if(name==split)yellow else Color.WHITE,true));put(this,text(desc,13f,grey));setOnClickListener{pref.edit().putString("split",name).apply();show("Séance")}}
   if(name==split)c.background=bg(surface,yellow);put(body,c)
  }
  put(body,card{put(this,text("PROCHAINE SÉANCE",13f,grey,true));put(this,text(split,26f,yellow,true));put(this,button("Commencer"){exerciseList(split)})},12)
  put(body,text("Catalogue indicatif : vérifie la présence des machines à ON AIR Vanves.",12f,grey))
  put(body,text("Échauffement : 5–10 min · 2 séries d’échauffement au premier exercice principal · 2–3 séries de travail · 8–12 répétitions · 1–3 reps en réserve.",13f,grey))
 }
 fun exerciseList(split:String){
  body.removeAllViews();title("Séance "+split,"Catalogue des exercices · "+programs[split].orEmpty().size+" mouvements")
  for(name in programs[split].orEmpty())put(body,card{put(this,text(name,18f,Color.WHITE,true));put(this,text("3 séries · 8–12 reps · repos 90 s",12f,grey));put(this,button("Ouvrir"){exercise(name)})})
  put(body,button("← Retour",false){show("Séance")})
 }
 fun muscles(name:String):String=when{
  name.contains("poitrine",true)||name.contains("Pec",true)->"Grand pectoral · Deltoïde antérieur · Triceps"
  name.contains("Tirage",true)||name.contains("Rowing",true)->"Grand dorsal · Biceps · Rhomboïdes"
  name.contains("épaules",true)||name.contains("latérales",true)->"Deltoïdes"
  name.contains("triceps",true)->"Triceps brachial"
  name.contains("Curl",true)->"Biceps brachial"
  else->"Muscles principaux du mouvement"
 }
 fun instructions(name:String):String=when{
  name.contains("poitrine",true)->"1. Règle la hauteur du siège.\n2. Plaque le dos contre le dossier.\n3. Pousse de façon contrôlée.\n4. Reviens lentement, sans à-coups."
  name.contains("Tirage",true)->"1. Ajuste le siège.\n2. Stabilise le buste.\n3. Tire les coudes vers le bas.\n4. Contrôle le retour."
  else->"1. Ajuste la machine et la charge.\n2. Stabilise ta posture.\n3. Exécute sans élan.\n4. Contrôle le retour."
 }
 fun exercise(name:String){
  body.removeAllViews();body.addView(Helmet(this),LinearLayout.LayoutParams(-1,dp(115)));title(name)
  val tabs=row();for(label in listOf("Exercice","Alternatives","Historique"))tabs.addView(button(label,label=="Exercice"){when(label){"Alternatives"->alternatives(name);"Historique"->tracking();else->exercise(name)}},LinearLayout.LayoutParams(0,dp(48),1f));put(body,tabs)
  put(body,card{put(this,text("MUSCLES SOLLICITÉS",13f,yellow,true));put(this,Anatomy(this@MainActivity,name));put(this,text(muscles(name),15f));put(this,text("Schéma anatomique simplifié original — pas une planche de Delavier.",11f,grey))})
  put(body,card{put(this,text("EXÉCUTION",17f,yellow,true));put(this,text(instructions(name),15f));put(this,text("ERREURS À ÉVITER",13f,yellow,true));put(this,text("Éviter les à-coups, les amplitudes douloureuses et une charge qui dégrade la posture.",13f));put(this,text("Repos 90 s · 2–3 séries de travail · 1–3 reps en réserve.",13f,grey))})
  put(body,card{put(this,text("La machine est-elle disponible ?",18f,Color.WHITE,true));put(this,button("✓ Je suis sur la machine"){workout(name)});put(this,button("⌛ Attendre 2 min",false){waiting(name,120000L)});put(this,button("↔ Machine occupée",false){alternatives(name)})})
  put(body,button("← Exercices",false){exerciseList(pref.getString("split","PUSH")?:"PUSH")})
 }
 fun alternatives(name:String){
  body.removeAllViews();body.addView(Helmet(this),LinearLayout.LayoutParams(-1,dp(115)));title(name,"Alternatives")
  put(body,text("La machine est-elle disponible ?",18f,Color.WHITE,true));put(body,button("✓ Je suis sur la machine"){workout(name)});put(body,button("⌛ Attendre 2 min",false){waiting(name,120000L)})
  put(body,text("Alternatives rapides",19f,yellow,true))
  put(body,text("Choisis une alternative. Vérifie le matériel réellement présent à la salle.",13f,grey))
  for(alt in alternatives[name]?:listOf("Variante haltères","Autre machine pour le même muscle"))put(body,card{put(this,text(alt,18f,Color.WHITE,true));put(this,text(muscles(name),13f,grey));put(this,button("Choisir"){workout(alt)})})
  put(body,button("Attendre 2 min",false){waiting(name,120000L)})
  put(body,button("← Retour",false){exercise(name)})
 }
 fun waiting(name:String,millis:Long){
  timer?.cancel();remain=millis;body.removeAllViews();body.addView(Helmet(this),LinearLayout.LayoutParams(-1,dp(125)));title("Attente de la machine",name)
  val clock=Clock(this);put(body,clock,15);clock.update(remain)
  fun start(){timer?.cancel();timer=object:CountDownTimer(remain,1000){override fun onTick(m:Long){remain=m;clock.update(m)};override fun onFinish(){remain=0;clock.update(0);notify("Attente terminée")}}.start()}
  start()
  put(body,button("+ 2 minutes"){remain+=120000L;start()})
  put(body,button("Pause",false){timer?.cancel()})
  put(body,button("Reprendre",false){start()})
  put(body,button("Alternative",false){timer?.cancel();alternatives(name)})
  put(body,button("Annuler",false){timer?.cancel();exercise(name)})
 }
 fun workout(name:String){
  body.removeAllViews();title(name,"Enregistre ta série")
  val load=EditText(this).apply{setText(pref.getString("last_"+name,""));hint="Charge en kg";inputType=8194;setTextColor(Color.WHITE);setHintTextColor(grey);background=bg()}
  val reps=EditText(this).apply{setText("10");hint="Répétitions";inputType=2;setTextColor(Color.WHITE);setHintTextColor(grey);background=bg()}
  put(body,text("Charge (kg)",15f,yellow,true));put(body,load);put(body,text("Répétitions",15f,yellow,true));put(body,reps)
  put(body,button("✓ Série terminée"){
   val kg=load.text.toString().toDoubleOrNull();val n=reps.text.toString().toIntOrNull()
   if(kg==null||kg<0||n==null||n<1)notify("Saisis une charge et des répétitions valides")
   else{
    val stamp=SimpleDateFormat("dd/MM HH:mm",Locale.FRANCE).format(Date())
    val entry=stamp+" · "+name+" · "+n+" × "+kg+" kg"
    pref.edit().putString("history",entry+"\n"+(pref.getString("history","")?:"")).putString("last_"+name,kg.toString()).putInt("sets",pref.getInt("sets",0)+1).apply()
    rest(name)
   }
  })
  put(body,button("← Retour à l'exercice",false){exercise(name)})
 }
 fun rest(name:String){
  body.removeAllViews();title("Récupération","Série enregistrée · "+name)
  val clock=Clock(this);put(body,clock,15);clock.update(90000L)
  timer?.cancel();timer=object:CountDownTimer(90000L,1000){override fun onTick(m:Long){clock.update(m)};override fun onFinish(){clock.update(0);notify("Repos terminé")}}.start()
  put(body,button("Série suivante"){timer?.cancel();workout(name)})
  put(body,button("Fin de l'exercice",false){timer?.cancel();exerciseList(pref.getString("split","PUSH")?:"PUSH")})
 }
 fun qty(i:Int)=pref.getString("food_"+i,null)?.toDoubleOrNull()?:foods[i].qty
 fun nutrition(){
  body.addView(Helmet(this),LinearLayout.LayoutParams(-1,dp(105)));title("Nutrition")
  val sport=pref.getBoolean("sport",true);val toggle=row()
  toggle.addView(button("Avec sport",sport){pref.edit().putBoolean("sport",true).apply();show("Nutrition")},LinearLayout.LayoutParams(0,dp(54),1f))
  toggle.addView(button("Sans sport",!sport){pref.edit().putBoolean("sport",false).apply();show("Nutrition")},LinearLayout.LayoutParams(0,dp(54),1f));put(body,toggle)
  val total=DoubleArray(4)
  for(i in foods.indices){val f=foods[i];val q=qty(i);total[0]+=f.kcal*q;total[1]+=f.protein*q;total[2]+=f.carbs*q;total[3]+=f.fat*q}
  val goal=if(sport)2500 else 2300
  put(body,card{
   put(this,text("TOTAL DE LA JOURNÉE",13f,grey,true))
   put(this,text(total[0].roundToInt().toString()+" / "+goal+" kcal",28f,yellow,true))
   val bar=ProgressBar(this@MainActivity,null,android.R.attr.progressBarStyleHorizontal).apply{max=goal;progress=total[0].roundToInt().coerceAtMost(goal);progressTintList=android.content.res.ColorStateList.valueOf(yellow)}
   put(this,bar)
   put(this,text("Protéines "+total[1].roundToInt()+" g  ·  Glucides "+total[2].roundToInt()+" g  ·  Lipides "+total[3].roundToInt()+" g",13f))
  },10)
  val sections=listOf("Petit-déjeuner" to listOf(0,1,2),"Déjeuner" to listOf(4,5,6,7),"Collation" to listOf(3,8,11),"Dîner" to listOf(9,10))
  for((section,indices) in sections){
   put(body,text(section,20f,yellow,true),12)
   for(i in indices){
    val f=foods[i];val q=qty(i)
    put(body,card{
     put(this,text(f.name+"  ·  "+(q*f.kcal).roundToInt()+" kcal",15f,Color.WHITE,true))
     val r=row()
     val edit=EditText(this@MainActivity).apply{setText(q.toString());inputType=8194;textSize=16f;setTextColor(Color.WHITE);background=bg(Color.rgb(40,44,51));setPadding(dp(9),dp(6),dp(9),dp(6))}
     r.addView(edit,LinearLayout.LayoutParams(0,dp(48),1f));r.addView(text(f.unit,13f,grey))
     r.addView(button("✓"){val n=edit.text.toString().toDoubleOrNull();if(n==null||n<0)notify("Quantité invalide")else{pref.edit().putString("food_"+i,n.toString()).apply();show("Nutrition")}})
     put(this,r)
    },3)
   }
  }
  put(body,text("Valeurs nutritionnelles indicatives. Les noms précisent cru ou cuit lorsqu'applicable. Vérifie les étiquettes de tes aliments.",12f,grey))
 }
 fun tracking(){
  body.addView(Helmet(this),LinearLayout.LayoutParams(-1,dp(105)));title("Ma progression","Charges · Poids · Mensurations")
  put(body,card{put(this,text("Développé poitrine",18f,Color.WHITE,true));put(this,ProgressGraph(this@MainActivity),0)})
  put(body,card{put(this,text("CHARGE MAX",13f,grey,true));put(this,text("110 kg",28f,yellow,true));put(this,text("Exemple de présentation · données à personnaliser",11f,grey))})
  put(body,card{put(this,text("SÉRIES ENREGISTRÉES",13f,grey,true));put(this,text(pref.getInt("sets",0).toString(),35f,yellow,true))})
  put(body,text("Dernières séries",20f,yellow,true),12)
  val history=pref.getString("history","")?:""
  if(history.isBlank())put(body,text("Aucune série enregistrée. Commence une séance pour créer ton historique.",14f,grey))
  else for(line in history.lines().filter{it.isNotBlank()}.take(35))put(body,card{put(this,text(line,14f))},3)
  put(body,text("Le graphique est une démonstration visuelle. Les séries ci-dessus reflètent les données réellement enregistrées.",12f,grey))
 }
 override fun onDestroy(){timer?.cancel();super.onDestroy()}
 inner class Anatomy(context:Context,val exerciseName:String):View(context){
  val p=Paint(3)
  override fun onMeasure(w:Int,h:Int){setMeasuredDimension(resolveSize(dp(310),w),dp(245))}
  override fun onDraw(c:Canvas){
   val cx=width/2f;val u=dp(1).toFloat();val top=dp(13).toFloat()
   val chest=exerciseName.contains("poitrine",true)||exerciseName.contains("développé couché",true)||exerciseName.contains("pec",true)||exerciseName.contains("chest",true)||exerciseName.contains("pompes",true)||exerciseName.contains("écartés",true)
   val back=exerciseName.contains("tirage",true)||exerciseName.contains("rowing",true)||exerciseName.contains("tractions",true)||exerciseName.contains("pullover",true)||exerciseName.contains("face pull",true)
   val leg=exerciseName.contains("presse",true)||exerciseName.contains("squat",true)||exerciseName.contains("fentes",true)||exerciseName.contains("leg ",true)||exerciseName.contains("mollets",true)||exerciseName.contains("hack",true)
   val shoulder=exerciseName.contains("épaule",true)||exerciseName.contains("latérales",true)||exerciseName.contains("oiseau",true)
   val arms=exerciseName.contains("curl",true)||exerciseName.contains("triceps",true)||exerciseName.contains("dips",true)
   fun oval(x:Float,y:Float,rx:Float,ry:Float,color:Int){
    p.color=color;p.style=Paint.Style.FILL;c.drawOval(cx+(x-rx)*u,top+(y-ry)*u,cx+(x+rx)*u,top+(y+ry)*u,p)
    p.style=Paint.Style.STROKE;p.strokeWidth=1.5f*u;p.color=Color.rgb(122,130,140);c.drawOval(cx+(x-rx)*u,top+(y-ry)*u,cx+(x+rx)*u,top+(y+ry)*u,p);p.style=Paint.Style.FILL
   }
   val steel=Color.rgb(82,91,101);val active=yellow
   oval(0f,20f,17f,19f,steel)
   oval(0f,54f,9f,15f,steel)
   oval(0f,100f,45f,38f,steel)
   oval(0f,153f,31f,26f,steel)
   oval(-55f,91f,13f,24f,if(shoulder||arms)active else steel)
   oval(55f,91f,13f,24f,if(shoulder||arms)active else steel)
   oval(-64f,137f,10f,27f,if(arms)active else steel)
   oval(64f,137f,10f,27f,if(arms)active else steel)
   oval(-19f,190f,15f,29f,if(leg)active else steel)
   oval(19f,190f,15f,29f,if(leg)active else steel)
   if(chest){oval(-21f,91f,22f,15f,active);oval(21f,91f,22f,15f,active)}
   if(back){oval(-21f,110f,21f,28f,active);oval(21f,110f,21f,28f,active)}
   if(!chest&&!back&&!leg&&!shoulder&&!arms){oval(-20f,104f,18f,24f,active);oval(20f,104f,18f,24f,active)}
   p.color=Color.WHITE;p.textSize=12f*u;p.typeface=Typeface.DEFAULT_BOLD
   c.drawText("ZONE PRINCIPALE",dp(8).toFloat(),height-dp(18).toFloat(),p)
   p.color=active;c.drawCircle(dp(139).toFloat(),height-dp(22).toFloat(),dp(5).toFloat(),p)
   p.color=grey;p.typeface=Typeface.DEFAULT;p.textSize=11f*u;c.drawText("en jaune",dp(151).toFloat(),height-dp(18).toFloat(),p)
  }
 }
 inner class ProgressGraph(context:Context):View(context){
  val paint=Paint(3)
  override fun onMeasure(w:Int,h:Int){setMeasuredDimension(resolveSize(dp(310),w),dp(170))}
  override fun onDraw(canvas:Canvas){
   val left=dp(38).toFloat();val right=width-dp(13).toFloat();val top=dp(15).toFloat();val bottom=height-dp(28).toFloat()
   paint.style=Paint.Style.STROKE;paint.strokeWidth=dp(1).toFloat();paint.color=Color.rgb(49,54,60)
   for(i in 0..4){val y=top+(bottom-top)*i/4;canvas.drawLine(left,y,right,y,paint)}
   paint.style=Paint.Style.FILL;paint.textSize=dp(10).toFloat();paint.color=grey
   for(i in 0..4)canvas.drawText((120-i*10).toString()+" kg",dp(1).toFloat(),top+(bottom-top)*i/4+dp(4),paint)
   val values=listOf(88f,94f,100f,105f,110f);val path=Path()
   for(i in values.indices){val x=left+(right-left)*i/4;val y=bottom-(values[i]-80f)/40f*(bottom-top);if(i==0)path.moveTo(x,y)else path.lineTo(x,y)}
   paint.style=Paint.Style.STROKE;paint.strokeWidth=dp(3).toFloat();paint.color=yellow;canvas.drawPath(path,paint)
   paint.style=Paint.Style.FILL
   for(i in values.indices){val x=left+(right-left)*i/4;val y=bottom-(values[i]-80f)/40f*(bottom-top);canvas.drawCircle(x,y,dp(4).toFloat(),paint)}
   paint.color=grey;paint.textSize=dp(10).toFloat()
   for(i in 0..4)canvas.drawText(listOf("01/02","15/02","01/03","15/03","01/04")[i],left+(right-left)*i/4-dp(11),height-dp(7).toFloat(),paint)
  }
 }
 inner class Clock(context:Context):View(context){
  var value=120000L;val p=Paint(3)
  fun update(ms:Long){value=ms;invalidate()}
  override fun onMeasure(w:Int,h:Int){setMeasuredDimension(resolveSize(dp(270),w),dp(265))}
  override fun onDraw(c:Canvas){
   val x=width/2f;val y=height/2f;val r=dp(103).toFloat()
   p.style=Paint.Style.STROKE;p.strokeWidth=dp(10).toFloat();p.color=Color.rgb(55,59,65);c.drawCircle(x,y,r,p)
   p.color=yellow;p.strokeCap=Paint.Cap.ROUND;c.drawArc(x-r,y-r,x+r,y+r,-90f,(value/120000f*360).coerceIn(0f,360f),false,p)
   p.style=Paint.Style.FILL;p.textAlign=Paint.Align.CENTER;p.typeface=Typeface.DEFAULT_BOLD;p.textSize=dp(47).toFloat();p.color=Color.WHITE
   c.drawText(String.format(Locale.FRANCE,"%02d:%02d",value/60000,(value/1000)%60),x,y+dp(14),p)
   p.textSize=dp(13).toFloat();p.color=yellow;c.drawText("IRON SENTINEL",x,y+dp(46),p)
  }
 }
 inner class Helmet(context:Context):View(context){
  val p=Paint(3)
  override fun onDraw(c:Canvas){
   val w=width.toFloat();val h=height.toFloat();val x=w/2f
   val s=minOf(w*.26f,h*.65f)
   p.style=Paint.Style.FILL
   p.shader=LinearGradient(0f,0f,w,h,Color.rgb(26,31,38),Color.rgb(2,4,7),Shader.TileMode.CLAMP)
   c.drawRoundRect(0f,0f,w,h,dp(13).toFloat(),dp(13).toFloat(),p);p.shader=null
   val smoke=Paint(3).apply{color=Color.rgb(31,39,49);maskFilter=BlurMaskFilter(dp(24).toFloat(),BlurMaskFilter.Blur.NORMAL)}
   c.drawCircle(x-s*.9f,h*.38f,s*.7f,smoke);c.drawCircle(x+s*.95f,h*.5f,s*.75f,smoke)
   p.style=Paint.Style.STROKE;p.strokeWidth=dp(3).toFloat();p.color=Color.rgb(172,121,0)
   val lightning=Path().apply{moveTo(0f,h*.8f);lineTo(w*.18f,h*.44f);lineTo(w*.12f,h*.57f);lineTo(w*.31f,h*.24f)}
   p.setShadowLayer(dp(9).toFloat(),0f,0f,yellow);c.drawPath(lightning,p)
   val lightning2=Path().apply{moveTo(w,h*.85f);lineTo(w*.83f,h*.45f);lineTo(w*.89f,h*.56f);lineTo(w*.7f,h*.19f)}
   c.drawPath(lightning2,p);p.clearShadowLayer()
   p.style=Paint.Style.FILL
   val shoulder=Path().apply{moveTo(x-s*1.6f,h);lineTo(x-s*1.47f,h*.73f);quadTo(x-s*.9f,h*.53f,x-s*.37f,h*.69f);lineTo(x+s*.37f,h*.69f);quadTo(x+s*.9f,h*.53f,x+s*1.47f,h*.73f);lineTo(x+s*1.6f,h);close()}
   p.shader=LinearGradient(0f,h*.6f,w,h,Color.rgb(98,109,122),Color.rgb(8,11,16),Shader.TileMode.CLAMP);c.drawPath(shoulder,p);p.shader=null
   p.style=Paint.Style.STROKE;p.color=Color.rgb(91,101,114);p.strokeWidth=dp(2).toFloat();c.drawPath(shoulder,p)
   p.style=Paint.Style.FILL
   val helm=Path().apply{moveTo(x,h*.035f);cubicTo(x-s*.88f,h*.06f,x-s*.98f,h*.32f,x-s*.76f,h*.63f);lineTo(x-s*.31f,h*.89f);lineTo(x+s*.31f,h*.89f);lineTo(x+s*.76f,h*.63f);cubicTo(x+s*.98f,h*.32f,x+s*.88f,h*.06f,x,h*.035f);close()}
   p.shader=LinearGradient(x-s,0f,x+s,h,Color.rgb(148,157,167),Color.rgb(8,12,19),Shader.TileMode.CLAMP);c.drawPath(helm,p);p.shader=null
   p.style=Paint.Style.STROKE;p.strokeWidth=dp(2).toFloat();p.color=Color.rgb(178,184,190);c.drawPath(helm,p)
   p.color=Color.rgb(22,27,34);p.strokeWidth=dp(3).toFloat();c.drawLine(x,h*.07f,x,h*.88f,p)
   val visor=Path().apply{moveTo(x-s*.69f,h*.39f);lineTo(x-s*.2f,h*.46f);lineTo(x,h*.6f);lineTo(x+s*.2f,h*.46f);lineTo(x+s*.69f,h*.39f)}
   p.color=yellow;p.strokeWidth=dp(5).toFloat();p.strokeCap=Paint.Cap.ROUND;p.setShadowLayer(dp(12).toFloat(),0f,0f,yellow);c.drawPath(visor,p);p.clearShadowLayer()
   p.style=Paint.Style.FILL
  }
 }

}
