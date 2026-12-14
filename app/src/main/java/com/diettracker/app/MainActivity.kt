package com.diettracker.app

import android.os.Bundle
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.diettracker.app.ui.theme.DietTrackerTheme
import com.diettracker.app.accueil.AccueilViewModel
import com.diettracker.app.accueil.EcranAccueil
import com.diettracker.app.produits.EcranProduits
import com.diettracker.app.profil.EcranProfil
import com.diettracker.app.progression.EcranProgression
import io.github.jan.supabase.auth.handleDeeplinks

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        supabase.handleDeeplinks(intent)

        enableEdgeToEdge()

        setContent {
            DietTrackerTheme {
                ApplicationDietTracker()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)

        setIntent(intent)

        supabase.handleDeeplinks(intent)
    }
}

@Composable
fun ApplicationDietTracker() {

    var pageActuelle by rememberSaveable {
        mutableStateOf("Accueil")
    }

    val accueilViewModel: AccueilViewModel = viewModel()

    val uiState = accueilViewModel.uiState

    Scaffold(
        modifier = Modifier.fillMaxSize(),

        bottomBar = {

            BarreNavigation(
                pageActuelle = pageActuelle,
                changerPage = {
                    pageActuelle = it
                }
            )
        }

    ) { innerPadding ->

        when (pageActuelle) {

            "Accueil" -> EcranAccueil(
                viewModel = accueilViewModel,
                modifier = Modifier.padding(innerPadding)
            )

            "Produits" -> EcranProduits(
                ajouterAliment = { nouvelAliment ->
                    accueilViewModel.ajouterAliment(nouvelAliment)
                },
                modifier = Modifier.padding(innerPadding)
            )

            "Progression" -> EcranProgression(
                allerAuProfil = { pageActuelle = "Profil" },
                modifier = Modifier.padding(innerPadding)
            )

            "Profil" -> EcranProfil(
                objectif = uiState.objectif,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}