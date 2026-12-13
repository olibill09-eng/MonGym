package com.mongym.app

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.LocalDate

// Chaque fichier contient les deux positions du mouvement côte à côte.
@Composable
fun Demo(nom: String, modifier: Modifier, anime: Boolean = true) {
    val id = catalogue[nom] ?: return
    val context = LocalContext.current
    val images: List<Bitmap> = remember(id) {
        val b = context.assets.open("ex/$id.jpg").use { BitmapFactory.decodeStream(it) }
        List(2) { Bitmap.createBitmap(b, it * b.width / 2, 0, b.width / 2, b.height) }
    }
    var position by remember(id) { mutableIntStateOf(0) }
    if (anime) LaunchedEffect(id) { while (true) { delay(900); position = 1 - position } }
    Image(images[position].asImageBitmap(), "Démonstration : $nom", modifier, contentScale = ContentScale.Crop)
}

private val jourSemaine = listOf("Lundi", "Mardi", "Mercredi", "Jeudi", "Vendredi", "Samedi", "Dimanche")
private fun horaire(n: Int) = when (n) {
    1 -> listOf(0); 2 -> listOf(0, 3); 3 -> listOf(0, 2, 4); 4 -> listOf(0, 1, 3, 4)
    else -> List(n) { it }
}

@Composable
fun GrandeCarte(seance: Seance, jour: String?, ouvrir: () -> Unit) {
    Box(Modifier.fillMaxWidth().height(340.dp).clip(RoundedCornerShape(28.dp))
        .background(Color(0xFF17171B)).clickable(onClick = ouvrir)) {
        seance.exercices.firstOrNull()?.let { Demo(it.nom, Modifier.fillMaxSize(), anime = false) }
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0x33000000), Color(0xF2000000)))))
        if (jour != null) Text(jour, Modifier.padding(16.dp), fontWeight = FontWeight.Bold)
        Column(Modifier.align(Alignment.BottomStart).padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(seance.nom.uppercase(), fontSize = 32.sp, lineHeight = 34.sp, fontWeight = FontWeight.Black)
            Text("${seance.exercices.size} exercices", color = Color(0xFFB8B8C0))
            Button(onClick = ouvrir, modifier = Modifier.fillMaxWidth()) { Text("▶  Voir la séance") }
        }
    }
}

@Composable
fun LigneExercice(e: Exercice, retirer: (() -> Unit)?) {
    var grand by rememberSaveable(e.nom) { mutableStateOf(false) }
    Card(onClick = { grand = !grand }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
        if (grand) Demo(e.nom, Modifier.fillMaxWidth().aspectRatio(1.5f))
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (!grand) Demo(e.nom, Modifier.size(72.dp).clip(RoundedCornerShape(12.dp)))
            Column(Modifier.weight(1f)) {
                Text(e.nom, fontWeight = FontWeight.Bold)
                if (e.nom in avecPareur) Text("⚠ Avec pareur ou barres de sécurité", color = Color(0xFFFFB74D), fontSize = 12.sp)
                else if (e.nom in catalogue) Text("✓ Faisable seul", color = Color(0xFF81C784), fontSize = 12.sp)
                Text(e.detail, style = MaterialTheme.typography.bodySmall, color = Color(0xFFB8B8C0))
            }
            if (retirer != null) TextButton(onClick = retirer) { Text("Retirer") }
        }
    }
}

@Composable
fun EcranPlans(profil: Profil, stockage: Stockage, sauver: (Profil) -> Unit) {
    var onglet by rememberSaveable { mutableIntStateOf(0) }
    var ouverte by rememberSaveable { mutableStateOf<Int?>(null) }
    var perso by remember { mutableStateOf(stockage.lirePerso()) }
    var dialogue by remember { mutableStateOf<Int?>(null) } // -1 = nouvelle séance
    fun changer(plan: List<Seance>) { perso = plan; stockage.sauverPerso(plan) }
    val auto = remember(profil) { genererPlan(profil) }
    val plan = if (onglet == 0) auto else perso
    val index = ouverte?.takeIf { onglet < 2 && it < plan.size }
    BackHandler(enabled = index != null) { ouverte = null }

    Scaffold(bottomBar = {
        NavigationBar {
            listOf("🏋️" to "Programme", "📝" to "Mon plan", "👤" to "Profil").forEachIndexed { i, (icone, titre) ->
                NavigationBarItem(selected = onglet == i, onClick = { onglet = i; ouverte = null },
                    icon = { Text(icone) }, label = { Text(titre) })
            }
        }
    }) { marges ->
        Box(Modifier.padding(marges)) {
            if (onglet == 2) Questionnaire(profil) { sauver(it); onglet = 0 }
            else key(onglet, index) {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (index == null) {
                        Text("MONGYM", fontWeight = FontWeight.Black, letterSpacing = 3.sp)
                        Text(if (onglet == 0) "Ton plan" else "Mon plan perso", fontSize = 30.sp, fontWeight = FontWeight.Bold)
                        val aujourdhui = LocalDate.now().dayOfWeek.value - 1
                        plan.forEachIndexed { i, s ->
                            val j = if (onglet == 0) horaire(profil.jours)[i] else null
                            GrandeCarte(s, j?.let { if (it == aujourdhui) "Aujourd’hui" else jourSemaine[it] }) { ouverte = i }
                        }
                        if (onglet == 0) {
                            Text(conseil(profil), style = MaterialTheme.typography.bodySmall)
                            OutlinedButton(onClick = { changer(perso + auto); onglet = 1 }) { Text("Copier dans mon plan perso") }
                        } else {
                            if (perso.isEmpty()) Text("Ton plan est vide. Ajoute ta première séance.")
                            Button(onClick = { dialogue = -1 }) { Text("Ajouter une séance") }
                        }
                    } else {
                        TextButton(onClick = { ouverte = null }) { Text("‹ Retour") }
                        Text(plan[index].nom.uppercase(), fontSize = 26.sp, fontWeight = FontWeight.Black)
                        Text("Touche un exercice pour agrandir la démonstration.", style = MaterialTheme.typography.bodySmall)
                        plan[index].exercices.forEachIndexed { n, e ->
                            LigneExercice(e, if (onglet == 0) null else ({
                                changer(perso.mapIndexed { k, s ->
                                    if (k == index) s.copy(exercices = s.exercices.filterIndexed { x, _ -> x != n }) else s })
                            }))
                        }
                        if (onglet == 1) {
                            Button(onClick = { dialogue = index }) { Text("Ajouter un exercice") }
                            TextButton(onClick = { ouverte = null; changer(perso.filterIndexed { k, _ -> k != index }) }) {
                                Text("Supprimer la séance")
                            }
                        }
                    }
                }
            }
        }
    }

    dialogue?.let { cible ->
        var nom by remember { mutableStateOf("") }
        var detail by remember { mutableStateOf("3 × 10 rép.") }
        AlertDialog(
            onDismissRequest = { dialogue = null },
            title = { Text(if (cible < 0) "Nouvelle séance" else "Nouvel exercice") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    OutlinedTextField(nom, { nom = it }, label = { Text("Nom") }, singleLine = true)
                    if (cible >= 0) {
                        OutlinedTextField(detail, { detail = it }, label = { Text("Séries et répétitions") })
                        Text("Ou choisis avec démonstration :", Modifier.padding(top = 12.dp))
                        catalogue.keys.forEach { TextButton(onClick = { nom = it }) { Text(it) } }
                    }
                }
            },
            confirmButton = {
                TextButton(enabled = nom.isNotBlank(), onClick = {
                    changer(if (cible < 0) perso + Seance(nom, emptyList()) else perso.mapIndexed { k, s ->
                        if (k == cible) s.copy(exercices = s.exercices + Exercice(nom, detail)) else s })
                    dialogue = null
                }) { Text("Ajouter") }
            },
            dismissButton = { TextButton(onClick = { dialogue = null }) { Text("Annuler") } })
    }
}
