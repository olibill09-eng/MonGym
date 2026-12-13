package com.mongym.app

val avecPareur = setOf("Développé couché", "Squat", "Développé militaire")
private val variantes = mapOf("Développé couché" to "Développé couché haltères", "Squat" to "Squat goblet",
    "Développé militaire" to "Développé épaules haltères")
private val priorites = mapOf("Pectoraux" to "Pec deck;Écarté à la poulie", "Dos" to "Rowing assis;Tirage vertical",
    "Jambes" to "Leg extension;Leg curl", "Épaules" to "Élévations latérales;Oiseau haltères",
    "Bras" to "Curl marteau;Extension triceps à la poulie")

val catalogue = linkedMapOf(
    "Développé couché haltères" to "Dumbbell_Bench_Press",
    "Squat goblet" to "Goblet_Squat",
    "Développé couché" to "Barbell_Bench_Press_-_Medium_Grip",
    "Développé incliné haltères" to "Incline_Dumbbell_Press",
    "Écarté à la poulie" to "Cable_Crossover",
    "Pec deck" to "Butterfly",
    "Pompes" to "Pushups",
    "Extension triceps à la poulie" to "Triceps_Pushdown",
    "Dips" to "Dips_-_Triceps_Version",
    "Tirage vertical" to "Wide-Grip_Lat_Pulldown",
    "Rowing assis" to "Seated_Cable_Rows",
    "Rowing barre" to "Bent_Over_Barbell_Row",
    "Tractions" to "Pullups",
    "Curl barre" to "Barbell_Curl",
    "Curl marteau" to "Hammer_Curls",
    "Face pull" to "Face_Pull",
    "Squat" to "Barbell_Squat",
    "Presse à cuisses" to "Leg_Press",
    "Leg extension" to "Leg_Extensions",
    "Leg curl" to "Lying_Leg_Curls",
    "Soulevé de terre roumain" to "Romanian_Deadlift",
    "Hip thrust" to "Barbell_Hip_Thrust",
    "Mollets debout" to "Standing_Calf_Raises",
    "Développé épaules haltères" to "Dumbbell_Shoulder_Press",
    "Développé militaire" to "Standing_Military_Press",
    "Élévations latérales" to "Side_Lateral_Raise",
    "Oiseau haltères" to "Reverse_Flyes",
    "Planche" to "Plank",
    "Crunch à la poulie" to "Cable_Crunch",
    "Relevés de jambes" to "Hanging_Leg_Raise",
)

private fun l(t: String) = t.split(";")
private val pecs = l("Développé couché;Développé incliné haltères;Extension triceps à la poulie;Pec deck;Dips;Écarté à la poulie;Pompes;Planche")
private val dos = l("Tirage vertical;Rowing assis;Curl barre;Rowing barre;Curl marteau;Tractions;Face pull;Relevés de jambes")
private val jambesEpaules = l("Squat;Développé épaules haltères;Presse à cuisses;Élévations latérales;Leg curl;Oiseau haltères;Mollets debout;Leg extension")
private val jambes = l("Squat;Soulevé de terre roumain;Presse à cuisses;Leg curl;Leg extension;Mollets debout;Hip thrust;Planche")
private val epaules = l("Développé militaire;Élévations latérales;Développé épaules haltères;Oiseau haltères;Face pull;Crunch à la poulie;Planche;Relevés de jambes")
private val bras = l("Curl barre;Extension triceps à la poulie;Curl marteau;Dips;Crunch à la poulie;Relevés de jambes;Planche;Pompes")
private val corps = l("Squat;Développé couché;Tirage vertical;Soulevé de terre roumain;Développé épaules haltères;Curl barre;Extension triceps à la poulie;Planche")
private val haut = l("Développé couché;Tirage vertical;Développé épaules haltères;Rowing assis;Développé incliné haltères;Curl barre;Extension triceps à la poulie;Élévations latérales")

private val pt = "Pectoraux et triceps" to pecs
private val db = "Dos et biceps" to dos

fun genererPlan(p: Profil): List<Seance> {
    val programme = when (p.jours) {
        1 -> listOf("Corps complet" to corps)
        2 -> listOf("Haut du corps" to haut, "Jambes" to jambes)
        3 -> listOf(pt, db, "Jambes et épaules" to jambesEpaules)
        4 -> listOf(pt, db, "Jambes" to jambes, "Épaules et abdos" to epaules)
        5 -> listOf("Pectoraux" to pecs, "Dos" to dos, "Jambes" to jambes, "Épaules" to epaules, "Bras et abdos" to bras)
        else -> listOf(pt, db, "Jambes et épaules" to jambesEpaules, pt, db, "Jambes et épaules" to jambesEpaules)
    }
    val series = when (p.niveau) { "Débutant" -> 2; "Avancé" -> 4; else -> 3 }
    val nombre = ((p.minutes - 8) / (series * 2 + 1)).coerceIn(3, 8)
    val cibles = priorites[p.priorite]?.split(";") ?: emptyList()
    return programme.map { (nom, base) ->
        val choisis = base.take(nombre).toMutableList()
        // Ajoute un exercice prioritaire aux séances qui travaillent déjà cette zone
        if (base.take(4).any { it in cibles } || (p.priorite == "Pectoraux" && "Développé couché" in base.take(2)))
            cibles.firstOrNull { it !in choisis }?.let { choisis.add(it) }
        val exercices = choisis.map { if (p.seul) variantes[it] ?: it else it }.distinct()
        Seance(nom, exercices.mapIndexed { rang, ex ->
            val assiste = (p.imc >= 30 || p.niveau == "Débutant") && ex in listOf("Tractions", "Dips", "Pompes")
            val effort = when {
                ex == "Planche" -> "20 à 45 s, repos 60 s"
                p.objectif == "Force" && rang < 2 -> "4 à 6 rép., repos 3 min"
                p.objectif == "Perte de poids" -> "12 à 15 rép., repos 45 s"
                else -> "8 à 12 rép., repos 90 s"
            }
            Exercice(ex, "$series × $effort" + if (assiste) " (avec assistance)" else "")
        })
    }
}

fun conseil(p: Profil): String = "Commence par 5 à 8 min d’échauffement et garde 1 à 3 répétitions en réserve. " + when {
    p.imc < 18.5 -> "Priorité à la force, avec peu de cardio."
    p.imc >= 30 -> "Pour le cardio, choisis le vélo, l’elliptique ou la marche : c’est doux pour les articulations."
    else -> "Ajoute 1 ou 2 séances de cardio léger par semaine si tu le souhaites."
}
