package com.mongym.app

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val titres = listOf("Quel est ton poids ?", "Quelle est ta grandeur ?", "Combien de fois par semaine ?",
    "Combien de temps par séance ?", "Quel est ton objectif ?", "Quel est ton niveau ?",
    "Tu t’entraînes seul ?", "Quelle zone veux-tu prioriser ?")

@Composable
fun Questionnaire(initial: Profil?, valider: (Profil) -> Unit) {
    var etape by rememberSaveable { mutableIntStateOf(0) }
    var poids by rememberSaveable { mutableStateOf(initial?.poidsKg?.toString() ?: "") }
    var taille by rememberSaveable { mutableStateOf(initial?.tailleCm?.toString() ?: "") }
    var jours by rememberSaveable { mutableStateOf(initial?.jours?.toString() ?: "3") }
    var minutes by rememberSaveable { mutableStateOf(initial?.minutes?.toString() ?: "60") }
    var objectif by rememberSaveable { mutableStateOf(initial?.objectif ?: "Muscle") }
    var niveau by rememberSaveable { mutableStateOf(initial?.niveau ?: "Débutant") }
    var seul by rememberSaveable { mutableStateOf(if (initial?.seul == false) "Non, avec quelqu’un" else "Oui, seul") }
    var priorite by rememberSaveable { mutableStateOf(initial?.priorite ?: "Équilibré") }
    val kg = poids.replace(',', '.').toDoubleOrNull()
    val cm = taille.replace(',', '.').toDoubleOrNull()
    val valide = when (etape) {
        0 -> kg != null && kg in 30.0..300.0
        1 -> cm != null && cm in 120.0..230.0
        else -> true
    }
    val progres by animateFloatAsState((etape + 1f) / titres.size, label = "progres")
    BackHandler(enabled = etape > 0) { etape-- }

    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        LinearProgressIndicator(progress = { progres }, modifier = Modifier.fillMaxWidth())
        AnimatedContent(etape, Modifier.weight(1f).fillMaxWidth(), label = "question", transitionSpec = {
            val sens = if (targetState > initialState) 1 else -1
            (slideInHorizontally { it * sens } + fadeIn()) togetherWith (slideOutHorizontally { -it * sens } + fadeOut())
        }) { page ->
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(titres[page], fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.Black)
                when (page) {
                    0 -> Nombre(poids, "Poids (kg), de 30 à 300") { poids = it }
                    1 -> Nombre(taille, "Grandeur (cm), de 120 à 230") { taille = it }
                    2 -> Reponses((1..6).map { "$it" }, jours, " fois") { jours = it }
                    3 -> Reponses(listOf("30", "45", "60", "75", "90"), minutes, " minutes") { minutes = it }
                    4 -> Reponses(listOf("Muscle", "Force", "Perte de poids"), objectif) { objectif = it }
                    5 -> Reponses(listOf("Débutant", "Intermédiaire", "Avancé"), niveau) { niveau = it }
                    6 -> Reponses(listOf("Oui, seul", "Non, avec quelqu’un"), seul) { seul = it }
                    else -> Reponses(listOf("Équilibré", "Pectoraux", "Dos", "Jambes", "Épaules", "Bras"), priorite) { priorite = it }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (etape > 0) OutlinedButton(onClick = { etape-- }) { Text("Retour") }
            Button(enabled = valide, modifier = Modifier.weight(1f), onClick = {
                if (etape < titres.lastIndex) etape++
                else if (kg != null && cm != null) valider(Profil(kg, cm, jours.toInt(), minutes.toInt(),
                    objectif, niveau, seul == "Oui, seul", priorite))
            }) { Text(if (etape < titres.lastIndex) "Continuer" else "Créer mon plan") }
        }
    }
}

@Composable
private fun Nombre(valeur: String, aide: String, changer: (String) -> Unit) {
    OutlinedTextField(valeur, changer, label = { Text(aide) }, singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
}

@Composable
private fun Reponses(options: List<String>, choisi: String, suffixe: String = "", surChoix: (String) -> Unit) {
    options.forEach {
        val modifier = Modifier.fillMaxWidth().height(56.dp)
        val forme = RoundedCornerShape(16.dp)
        if (it == choisi) Button({ surChoix(it) }, modifier, shape = forme) { Text("✓  $it$suffixe") }
        else OutlinedButton({ surChoix(it) }, modifier, shape = forme) { Text("$it$suffixe") }
    }
}
