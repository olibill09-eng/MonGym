package com.mongym.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

private val couleurs = darkColorScheme(
    primary = Color.White, onPrimary = Color.Black,
    background = Color.Black, surface = Color.Black, surfaceContainer = Color(0xFF111114),
    surfaceContainerHighest = Color(0xFF17171B), secondaryContainer = Color(0xFF2C2C33),
    onSecondaryContainer = Color.White, onBackground = Color.White, onSurface = Color.White,
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val barres = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        enableEdgeToEdge(barres, barres)
        val stockage = Stockage(this)
        setContent {
            MaterialTheme(colorScheme = couleurs) {
                Surface(Modifier.fillMaxSize()) { Application(stockage) }
            }
        }
    }
}

@Composable
fun Application(stockage: Stockage) {
    var profil by remember { mutableStateOf(stockage.lireProfil()) }
    val sauver: (Profil) -> Unit = { stockage.sauverProfil(it); profil = it }
    val actuel = profil
    if (actuel == null) Box(Modifier.safeDrawingPadding()) { Questionnaire(null, sauver) }
    else EcranPlans(actuel, stockage, sauver)
}

@Composable
fun Questionnaire(initial: Profil?, valider: (Profil) -> Unit) {
    var poids by rememberSaveable { mutableStateOf(initial?.poidsKg?.toString() ?: "") }
    var taille by rememberSaveable { mutableStateOf(initial?.tailleCm?.toString() ?: "") }
    var jours by rememberSaveable { mutableIntStateOf(initial?.jours ?: 3) }
    var minutes by rememberSaveable { mutableIntStateOf(initial?.minutes ?: 60) }
    var objectif by rememberSaveable { mutableStateOf(initial?.objectif ?: "Muscle") }
    var niveau by rememberSaveable { mutableStateOf(initial?.niveau ?: "Débutant") }
    val kg = poids.replace(',', '.').toDoubleOrNull()
    val cm = taille.replace(',', '.').toDoubleOrNull()
    val valide = kg != null && kg in 30.0..300.0 && cm != null && cm in 120.0..230.0
    val clavier = KeyboardOptions(keyboardType = KeyboardType.Decimal)

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Bâtissons ton programme", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
        OutlinedTextField(poids, { poids = it }, label = { Text("Ton poids (kg)") },
            keyboardOptions = clavier, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(taille, { taille = it }, label = { Text("Ta grandeur (cm)") },
            keyboardOptions = clavier, singleLine = true, modifier = Modifier.fillMaxWidth())
        Text("Combien de fois par semaine ?")
        Choix((1..6).toList(), jours, "×") { jours = it }
        Text("Durée d’une séance (minutes)")
        Choix(listOf(30, 45, 60, 75, 90), minutes, "") { minutes = it }
        Text("Ton objectif")
        Mots(listOf("Muscle", "Force", "Perte de poids"), objectif) { objectif = it }
        Text("Ton niveau")
        Mots(listOf("Débutant", "Intermédiaire", "Avancé"), niveau) { niveau = it }
        if (!valide) Text("Entre un poids de 30 à 300 kg et une grandeur de 120 à 230 cm.",
            style = MaterialTheme.typography.bodySmall)
        Button(onClick = { valider(Profil(kg!!, cm!!, jours, minutes, objectif, niveau)) }, enabled = valide,
            modifier = Modifier.fillMaxWidth()) { Text("Créer mon plan") }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Choix(options: List<Int>, choisi: Int, suffixe: String, surChoix: (Int) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach {
            FilterChip(selected = it == choisi, onClick = { surChoix(it) }, label = { Text("$it$suffixe") })
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Mots(options: List<String>, choisi: String, surChoix: (String) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach {
            FilterChip(selected = it == choisi, onClick = { surChoix(it) }, label = { Text(it) })
        }
    }
}
