package com.diettracker.app.progression

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.io.File

@Composable
fun EcranProgression(modifier: Modifier = Modifier) {
    val modele: ProgressionViewModel = viewModel()
    val etat = modele.uiState
    val contexte = LocalContext.current
    var cheminPhoto by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(Unit) {
        modele.chargerPhotos(contexte)
    }

    val camera = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { resultat ->
        if (cheminPhoto.isNotEmpty()) {
            modele.traiterResultatCamera(contexte, File(cheminPhoto), resultat)
            cheminPhoto = ""
        }
    }

    fun prendrePhoto() {
        try {
            val fichier = creerFichierPhoto(contexte)
            cheminPhoto = fichier.absolutePath
            camera.launch(obtenirUriPhoto(contexte, fichier))
        } catch (e: Exception) {
            if (cheminPhoto.isNotEmpty()) {
                File(cheminPhoto).delete()
                cheminPhoto = ""
            }
            modele.afficherErreur("Impossible d’ouvrir la caméra")
        }
    }

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Ma progression", style = MaterialTheme.typography.headlineMedium)
        Button(
            onClick = { prendrePhoto() },
            enabled = !etat.chargement,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF206B47), contentColor = Color.White)
        ) {
            Text("Prendre une photo")
        }

        if (etat.erreur.isNotEmpty()) {
            Text(etat.erreur, color = MaterialTheme.colorScheme.error)
        } else if (etat.message.isNotEmpty()) {
            Text(etat.message, color = MaterialTheme.colorScheme.primary)
        }

        Text(
            text = "Historique · ${etat.nombrePhotos} " + if (etat.nombrePhotos > 1) "photos" else "photo",
            style = MaterialTheme.typography.titleMedium
        )
        when {
            etat.chargement -> CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
            etat.echecChargement -> {
                Button(onClick = { modele.chargerPhotos(contexte) }) {
                    Text("Réessayer")
                }
            }
            etat.galerieVide -> Text("Aucune photo pour le moment.")
            else -> GalerieProgression(etat.listePhotos, modele::selectionnerPhoto)
        }
    }

    val photo = etat.photoSelectionnee
    if (photo != null) {
        DialoguePhotoProgression(
            fichier = photo,
            fermer = modele::fermerPhoto,
            supprimer = { modele.supprimerPhoto(contexte, photo) }
        )
    }
}
