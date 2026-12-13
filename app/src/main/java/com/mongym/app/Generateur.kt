package com.mongym.app

// Chaque liste est classée par priorité : les séances courtes gardent les premiers exercices.
private fun liste(texte: String) = texte.split(";")

private val completA = liste("Squat;Développé couché;Tirage vertical;Soulevé de terre roumain;Développé épaules haltères;Planche;Curl biceps;Extension triceps")
private val completB = liste("Presse à cuisses;Développé incliné haltères;Rowing assis;Hip thrust;Élévations latérales;Relevés de genoux;Curl marteau;Mollets debout")
private val completC = liste("Soulevé de terre;Pompes;Tractions;Fentes marchées;Développé militaire;Crunch à la poulie;Face pull;Mollets assis")
private val hautA = liste("Développé couché;Rowing barre;Développé épaules haltères;Tirage vertical;Curl biceps;Extension triceps;Élévations latérales;Face pull")
private val basA = liste("Squat;Soulevé de terre roumain;Presse à cuisses;Leg curl;Mollets debout;Planche;Leg extension;Relevés de genoux")
private val hautB = liste("Développé incliné haltères;Tractions;Développé militaire;Rowing assis;Dips;Curl marteau;Oiseau haltères;Écarté à la poulie")
private val basB = liste("Soulevé de terre;Fentes marchées;Hip thrust;Leg extension;Leg curl;Mollets assis;Crunch à la poulie;Planche latérale")
private val pousser = liste("Développé couché;Développé épaules haltères;Développé incliné haltères;Élévations latérales;Extension triceps;Dips;Écarté à la poulie;Barre au front")
private val tirer = liste("Tractions;Rowing barre;Tirage vertical;Face pull;Curl biceps;Rowing assis;Curl marteau;Oiseau haltères")

fun genererPlan(p: Profil): List<Seance> {
    val jambes = basA
    val programme = when (p.jours) {
        1 -> listOf("Corps complet" to completA)
        2 -> listOf("Corps complet A" to completA, "Corps complet B" to completB)
        3 -> listOf("Corps complet A" to completA, "Corps complet B" to completB, "Corps complet C" to completC)
        4 -> listOf("Haut du corps A" to hautA, "Bas du corps A" to basA, "Haut du corps B" to hautB, "Bas du corps B" to basB)
        5 -> listOf("Haut du corps" to hautA, "Bas du corps" to basB, "Pousser" to pousser, "Tirer" to tirer, "Jambes" to jambes)
        else -> listOf("Pousser A" to pousser, "Tirer A" to tirer, "Jambes A" to basA,
            "Pousser B" to pousser, "Tirer B" to tirer, "Jambes B" to basB)
    }
    val nombre = ((p.minutes - 8) / 7).coerceIn(3, 8)
    return programme.mapIndexed { i, (nom, exercices) ->
        Seance("Jour ${i + 1} : $nom", exercices.take(nombre).mapIndexed { rang, ex ->
            // Variante assistée pour les mouvements au poids du corps si l'IMC est élevé
            val adapte = if (p.imc >= 30 && ex in listOf("Tractions", "Dips", "Pompes")) "$ex (avec assistance)" else ex
            val detail = when {
                ex.startsWith("Planche") -> "3 × 20 à 45 s, repos 60 s"
                rang < 2 -> "3 × 6 à 10 rép., repos 2 min"
                else -> "3 × 10 à 15 rép., repos 75 s"
            }
            Exercice(adapte, detail)
        })
    }
}

fun conseil(p: Profil): String = "Commence par 5 à 8 min d’échauffement et garde 1 à 3 répétitions en réserve. " + when {
    p.imc < 18.5 -> "Priorité à la force, avec peu de cardio."
    p.imc >= 30 -> "Pour le cardio, choisis le vélo, l’elliptique ou la marche : c’est doux pour les articulations."
    else -> "Ajoute 1 ou 2 séances de cardio léger par semaine si tu le souhaites."
}
