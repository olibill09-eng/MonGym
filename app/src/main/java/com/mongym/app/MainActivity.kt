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

