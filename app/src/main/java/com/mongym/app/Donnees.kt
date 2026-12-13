package com.mongym.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class Profil(val poidsKg: Double, val tailleCm: Double, val jours: Int, val minutes: Int) {
    val imc get() = poidsKg / ((tailleCm / 100) * (tailleCm / 100))
}
data class Exercice(val nom: String, val detail: String)
data class Seance(val nom: String, val exercices: List<Exercice>)

class Stockage(context: Context) {
    private val prefs = context.getSharedPreferences("mongym", Context.MODE_PRIVATE)

    fun lireProfil(): Profil? = prefs.getString("profil", null)?.let {
        val o = JSONObject(it)
        Profil(o.getDouble("poids"), o.getDouble("taille"), o.getInt("jours"), o.getInt("minutes"))
    }
    fun sauverProfil(p: Profil) = prefs.edit().putString("profil", JSONObject()
        .put("poids", p.poidsKg).put("taille", p.tailleCm)
        .put("jours", p.jours).put("minutes", p.minutes).toString()).apply()

    fun lirePerso(): List<Seance> {
        val a = JSONArray(prefs.getString("perso", "[]"))
        return List(a.length()) { i ->
            val s = a.getJSONObject(i)
            val e = s.getJSONArray("exercices")
            Seance(s.getString("nom"), List(e.length()) { j ->
                e.getJSONObject(j).let { Exercice(it.getString("nom"), it.getString("detail")) }
            })
        }
    }
    fun sauverPerso(plan: List<Seance>) {
        val a = JSONArray()
        plan.forEach { s ->
            val e = JSONArray()
            s.exercices.forEach { e.put(JSONObject().put("nom", it.nom).put("detail", it.detail)) }
            a.put(JSONObject().put("nom", s.nom).put("exercices", e))
        }
        prefs.edit().putString("perso", a.toString()).apply()
    }
}
