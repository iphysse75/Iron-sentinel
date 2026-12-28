package fr.ironsentinel.app

import android.app.Activity
import android.os.Bundle
import android.os.CountDownTimer
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val yellow = Color.rgb(255, 215, 0)
    private val bg = Color.rgb(13, 16, 20)
    private val panel = Color.rgb(29, 34, 41)
    private lateinit var body: LinearLayout
    private var timer: CountDownTimer? = null
    private val prefs by lazy { getSharedPreferences("iron_sentinel", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showTab("Accueil")
    }

    private fun text(value: String, size: Float = 17f, accent: Boolean = false): TextView =
        TextView(this).apply {
            this.text = value
            textSize = size
            setTextColor(if (accent) yellow else Color.WHITE)
            setPadding(14, 15, 14, 15)
            if (accent) setTypeface(null, Typeface.BOLD)
        }

    private fun button(label: String, action: () -> Unit): Button =
        Button(this).apply {
            text = label
            setTextColor(Color.BLACK)
            setBackgroundColor(yellow)
            setOnClickListener { action() }
        }

    private fun section(title: String) {
        body.addView(text(title, 23f, true))
    }

    private fun showTab(tab: String) {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }
        root.addView(text("IRON SENTINEL", 28f, true))
        val nav = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        for (name in listOf("Accueil", "Séance", "Nutrition", "Suivi")) {
            nav.addView(Button(this).apply {
                text = name
                textSize = 10f
                setTextColor(if (name == tab) Color.BLACK else yellow)
                setBackgroundColor(if (name == tab) yellow else panel)
                setOnClickListener { showTab(name) }
            }, LinearLayout.LayoutParams(0, 60, 1f))
        }
        root.addView(nav)
        val scroll = ScrollView(this)
        body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 8, 16, 20)
        }
        scroll.addView(body)
        root.addView(scroll)
        setContentView(root)
        when (tab) {
            "Accueil" -> {
                section("Bienvenue, Sentinelle")
                body.addView(text("Ton espace d'entraînement et de nutrition."))
                body.addView(text("Objectif : progression régulière, technique contrôlée et récupération."))
                body.addView(button("Commencer une séance") { showTab("Séance") })
                body.addView(button("Ouvrir la nutrition") { showTab("Nutrition") })
            }
            "Séance" -> training()
            "Nutrition" -> nutrition()
            "Suivi" -> tracking()
        }
    }

    private fun training() {
        section("Push / Pull / Legs")
        val exercises = listOf(
            "PUSH" to listOf("Développé poitrine — 3 × 8–12", "Développé épaules — 3 × 8–12", "Élévations latérales — 3 × 12–15", "Extension triceps unilatérale légère — 2 × 12"),
            "PULL" to listOf("Tirage vertical — 3 × 8–12", "Rowing assis — 3 × 8–12", "Oiseau — 3 × 12–15", "Curl biceps — 3 × 10–12"),
            "LEGS" to listOf("Presse à cuisses — 3 × 8–12", "Leg curl — 3 × 10–12", "Leg extension — 3 × 10–12", "Mollets — 3 × 12–15")
        )
        body.addView(text("Échauffement cardio : 5 à 10 min. Repos indicatif : 90 s entre séries, 150 s entre exercices.", 15f))
        for ((group, moves) in exercises) {
            section(group)
            for (move in moves) {
                body.addView(text(move))
                body.addView(button("Série terminée ✓") {
                    prefs.edit().putInt("sets", prefs.getInt("sets", 0) + 1).apply()
                    Toast.makeText(this, "Série enregistrée", Toast.LENGTH_SHORT).show()
                })
                body.addView(button("Attendre 2 min") {
                    timer?.cancel()
                    val label = text("Repos : 02:00", 16f, true)
                    body.addView(label)
                    timer = object : CountDownTimer(120000, 1000) {
                        override fun onTick(ms: Long) {
                            label.text = "Repos : %02d:%02d".format(ms / 60000, (ms / 1000) % 60)
                        }
                        override fun onFinish() { label.text = "Repos terminé !" }
                    }.start()
                })
                body.addView(button("Machine occupée") {
                    Toast.makeText(this, "Passe à l'exercice suivant et reviens ensuite.", Toast.LENGTH_LONG).show()
                })
            }
        }
        body.addView(text("Fin de séance : marche inclinée selon ton énergie.", 15f))
    }

    private fun nutrition() {
        section("Nutrition quotidienne")
        body.addView(text("Repères alimentaires modifiables. Les calories automatiques seront ajoutées dans une prochaine version.", 15f))
        val entries = listOf(
            "Petit déjeuner" to "4 œufs, fromage blanc 0 %, flocons d'avoine, fruit",
            "Déjeuner" to "Poulet, riz basmati, légumes, huile d'olive",
            "Collation" to "Fruit ou whey selon journée et entraînement",
            "Dîner" to "Saumon ou viande blanche, féculents, légumes"
        )
        for ((name, default) in entries) {
            section(name)
            val field = EditText(this).apply {
                setText(prefs.getString("meal_$name", default))
                setTextColor(Color.WHITE)
                setHintTextColor(Color.LTGRAY)
                setBackgroundColor(panel)
                minLines = 2
            }
            body.addView(field)
            body.addView(button("Enregistrer") {
                prefs.edit().putString("meal_$name", field.text.toString()).apply()
                Toast.makeText(this, "Repas enregistré", Toast.LENGTH_SHORT).show()
            })
        }
    }

    private fun tracking() {
        section("Ton suivi")
        body.addView(text("Séries enregistrées : ${prefs.getInt("sets", 0)}", 22f))
        body.addView(text("Les séries sont sauvegardées localement sur ce téléphone.", 15f))
        body.addView(button("Remettre le compteur à zéro") {
            prefs.edit().putInt("sets", 0).apply()
            showTab("Suivi")
        })
    }

    override fun onDestroy() {
        timer?.cancel()
        super.onDestroy()
    }
}
