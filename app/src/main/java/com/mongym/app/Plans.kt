package com.mongym.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun EcranPlans(profil: Profil, stockage: Stockage, modifierProfil: () -> Unit) {
    var onglet by rememberSaveable { mutableIntStateOf(0) }
    var perso by remember { mutableStateOf(stockage.lirePerso()) }
    // null = fermé ; -1 = nouvelle séance ; sinon index de la séance à compléter
    var dialogue by remember { mutableStateOf<Int?>(null) }
    fun changer(plan: List<Seance>) { perso = plan; stockage.sauverPerso(plan) }

    Column(Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = onglet) {
            listOf("Plan optimisé", "Mon plan perso").forEachIndexed { i, titre ->
                Tab(selected = onglet == i, onClick = { onglet = i }, text = { Text(titre) })
            }
        }
        key(onglet) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (onglet == 0) {
                    val plan = remember(profil) { genererPlan(profil) }
                    Text("${profil.jours} séances de ${profil.minutes} min par semaine")
                    Text(conseil(profil), style = MaterialTheme.typography.bodySmall)
                    plan.forEach { Carte(it) }
                    OutlinedButton(onClick = { changer(perso + plan); onglet = 1 }) { Text("Copier dans mon plan perso") }
                    TextButton(onClick = modifierProfil) { Text("Modifier mes informations") }
                } else {
                    if (perso.isEmpty()) Text("Ton plan est vide. Ajoute ta première séance.")
                    perso.forEachIndexed { i, seance ->
                        Carte(seance,
                            retirer = { j -> changer(perso.mapIndexed { k, s ->
                                if (k == i) s.copy(exercices = s.exercices.filterIndexed { n, _ -> n != j }) else s }) },
                            ajouter = { dialogue = i },
                            supprimer = { changer(perso.filterIndexed { k, _ -> k != i }) })
                    }
                    Button(onClick = { dialogue = -1 }) { Text("Ajouter une séance") }
                }
            }
        }
    }

    dialogue?.let { index ->
        var nom by remember { mutableStateOf("") }
        var detail by remember { mutableStateOf("3 × 10 rép.") }
        AlertDialog(
            onDismissRequest = { dialogue = null },
            title = { Text(if (index < 0) "Nouvelle séance" else "Nouvel exercice") },
            text = {
                Column {
                    OutlinedTextField(nom, { nom = it }, label = { Text("Nom") }, singleLine = true)
                    if (index >= 0) OutlinedTextField(detail, { detail = it }, label = { Text("Séries et répétitions") })
                }
            },
            confirmButton = {
                TextButton(enabled = nom.isNotBlank(), onClick = {
                    changer(if (index < 0) perso + Seance(nom, emptyList()) else perso.mapIndexed { k, s ->
                        if (k == index) s.copy(exercices = s.exercices + Exercice(nom, detail)) else s })
                    dialogue = null
                }) { Text("Ajouter") }
            },
            dismissButton = { TextButton(onClick = { dialogue = null }) { Text("Annuler") } })
    }
}

@Composable
fun Carte(seance: Seance, retirer: ((Int) -> Unit)? = null,
          ajouter: (() -> Unit)? = null, supprimer: (() -> Unit)? = null) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(seance.nom, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            seance.exercices.forEachIndexed { j, e ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(e.nom)
                        Text(e.detail, style = MaterialTheme.typography.bodySmall)
                    }
                    if (retirer != null) TextButton(onClick = { retirer(j) }) { Text("Retirer") }
                }
            }
            if (ajouter != null) Row {
                TextButton(onClick = ajouter) { Text("Ajouter un exercice") }
                TextButton(onClick = { supprimer?.invoke() }) { Text("Supprimer la séance") }
            }
        }
    }
}
