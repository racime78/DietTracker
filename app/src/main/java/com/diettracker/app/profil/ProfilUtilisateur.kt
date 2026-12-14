package com.diettracker.app.profil

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp

@Composable
fun ProfilUtilisateur(
    etat: ProfilUiState,
    objectif: Int,
    modifierPhoto: () -> Unit,
    modifierInformations: () -> Unit,
    deconnecter: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Mon profil", style = MaterialTheme.typography.headlineMedium)

        val photo = etat.photoTelechargee
        when {
            etat.chargementPhoto -> CircularProgressIndicator()
            photo == null -> Text("Aucune photo de profil")
            else -> Image(
                bitmap = photo,
                contentDescription = "Photo de profil",
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(112.dp).clip(CircleShape)
            )
        }
        TextButton(
            onClick = modifierPhoto,
            enabled = !etat.chargement && !etat.chargementPhoto
        ) {
            Text("Modifier la photo")
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Informations personnelles", style = MaterialTheme.typography.titleMedium)
                Text("Prénom : ${etat.prenomUtilisateur}")
                Text("Nom : ${etat.nomUtilisateur}")
                Text("Adresse e-mail : ${etat.mailUtilisateur}")
                Button(
                    onClick = modifierInformations,
                    enabled = !etat.chargement,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF206B47),
                        contentColor = Color.White
                    )
                ) {
                    Text("Modifier mes informations")
                }
            }
        }

        Text("Objectif quotidien · $objectif kcal", style = MaterialTheme.typography.titleMedium)
        if (etat.chargement) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }
        TextButton(onClick = deconnecter, enabled = !etat.chargement) {
            Text("Se déconnecter", color = MaterialTheme.colorScheme.error)
        }
    }
}
